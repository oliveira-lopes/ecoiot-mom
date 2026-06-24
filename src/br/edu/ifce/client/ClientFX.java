package br.edu.ifce.client;

import br.edu.ifce.common.MqttConfig;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

import java.util.concurrent.ConcurrentHashMap;

public class ClientFX extends Application {

    private MqttClient mqttClient;
    private final String clientId = "eco-client-" + System.currentTimeMillis();

    // Mapas para gerenciar os tópicos descobertos e os checkboxes criados dinamicamente
    private final ConcurrentHashMap<String, String> topicosDescobertos = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, CheckBox> checkBoxesTopicos = new ConcurrentHashMap<>();

    // Elementos da Interface Gráfica
    private VBox containerTopicos;
    private TextArea areaLogs;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("EcoIoT - Central de Monitoramento");

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #2e3440;");

        // Painel Esquerdo: Lista de Tópicos para Assinar
        VBox painelEsquerdo = new VBox(10);
        painelEsquerdo.setPadding(new Insets(15));
        painelEsquerdo.setPrefWidth(280);
        painelEsquerdo.setStyle("-fx-background-color: #3b4252; -fx-border-color: #4c566a; -fx-border-width: 0 1px 0 0;");

        Label lblTopicos = new Label("Tópicos Disponíveis no Broker");
        lblTopicos.setStyle("-fx-text-fill: #88c0d0; -fx-font-weight: bold; -fx-font-size: 13px;");

        ScrollPane scrollTopicos = new ScrollPane();
        scrollTopicos.setFitToWidth(true);
        scrollTopicos.setStyle("-fx-background: #3b4252; -fx-border-color: transparent;");

        containerTopicos = new VBox(8);
        scrollTopicos.setContent(containerTopicos);

        painelEsquerdo.getChildren().addAll(lblTopicos, scrollTopicos);
        root.setLeft(painelEsquerdo);

        // Painel Central: Monitor de Alertas em Tempo Real
        VBox painelCentral = new VBox(10);
        painelCentral.setPadding(new Insets(15));

        Label lblLogs = new Label("Painel de Alertas de Segurança (MOM)");
        lblLogs.setStyle("-fx-text-fill: #a3be8c; -fx-font-weight: bold; -fx-font-size: 13px;");

        areaLogs = new TextArea();
        areaLogs.setEditable(false);
        areaLogs.setStyle("-fx-control-inner-background: #1e222a; -fx-text-fill: #d8dee9; -fx-font-family: 'Courier New';");
        VBox.setVgrow(areaLogs, Priority.ALWAYS);

        painelCentral.getChildren().addAll(lblLogs, areaLogs);
        root.setCenter(painelCentral);

        Scene scene = new Scene(root, 750, 450);
        primaryStage.setScene(scene);
        primaryStage.show();

        // Conecta ao Broker e inicia o processo de escuta
        conectarEouvirBroker();

        // Garante a desconexão limpa do cliente MQTT ao fechar a janela do JavaFX
        primaryStage.setOnCloseRequest(e -> {
            try {
                if (mqttClient != null && mqttClient.isConnected()) {
                    mqttClient.disconnect();
                }
            } catch (MqttException ex) {
                ex.printStackTrace();
            }
        });
    }

    /**
     * Inicializa o cliente MQTT, conecta ao Mosquitto e assina o canal de descoberta automática
     */
    private void conectarEouvirBroker() {
        try {
            mqttClient = new MqttClient(MqttConfig.BROKER_URL, clientId, new MemoryPersistence());
            MqttConnectOptions options = new MqttConnectOptions();
            options.setCleanSession(true);
            options.setAutomaticReconnect(true);

            mqttClient.setCallback(new MqttCallback() {
                @Override
                public void connectionLost(Throwable cause) {
                    Platform.runLater(() -> registrarLog("⚠️ Conexão perdida com o Broker MQTT! Tentando reconectar..."));
                }

                @Override
                public void messageArrived(String topic, MqttMessage message) throws Exception {
                    String payload = new String(message.getPayload());

                    // Caso 1: Mensagem recebida no canal de Descoberta automática de sensores
                    if (topic.equals(MqttConfig.DISCOVERY_TOPIC)) {
                        String[] dados = payload.split(";");
                        if (dados.length >= 3) {
                            String idSensor = dados[1];
                            String topicoSensor = dados[2];
                            
                            if (!topicosDescobertos.containsKey(topicoSensor)) {
                                topicosDescobertos.put(topicoSensor, idSensor);
                                // Modifica a Interface Gráfica de forma segura fora da Thread de Rede
                                Platform.runLater(() -> adicionarCheckboxTopico(idSensor, topicoSensor));
                            }
                        }
                    } 
                    // Caso 2: Alerta de limite violado vindo de algum sensor assinado
                    else if (payload.startsWith("ALERTA")) {
                        String[] partes = payload.split(";");
                        String id = partes[1];
                        String valor = partes[2];
                        String limites = partes[3];

                        Platform.runLater(() -> registrarLog(
                            String.format("🚨 Alerta em [%s] -> Sensor: %s | Valor Atual: %s | %s", 
                            topic.replaceAll("iot/sensores/", ""), id, valor, limites)
                        ));
                    }
                }

                @Override
                public void deliveryComplete(IMqttDeliveryToken token) {}
            });

            mqttClient.connect(options);
            registrarLog("✅ Conectado com sucesso ao Broker MQTT em: " + MqttConfig.BROKER_URL);

            // Assina imediatamente o canal de descoberta para mapear os sensores online
            mqttClient.subscribe(MqttConfig.DISCOVERY_TOPIC, 1);

        } catch (MqttException e) {
            registrarLog("❌ Falha crítica ao conectar ao Broker: " + e.getMessage());
        }
    }

    /**
     * Adiciona dinamicamente um Checkbox na tela para permitir a assinatura do tópico
     */
    private void adicionarCheckboxTopico(String idSensor, String topicoSensor) {
        if (checkBoxesTopicos.containsKey(topicoSensor)) return;

        CheckBox cb = new CheckBox(idSensor + " (" + topicoSensor.split("/")[2] + ")");
        cb.setStyle("-fx-text-fill: #e5e9f0; -fx-font-size: 12px;");
        
        // Listener que intercepta a ação de marcar/desmarcar do usuário
        cb.selectedProperty().addListener((obs, antigo, marcado) -> {
            try {
                if (marcado) {
                    mqttClient.subscribe(topicoSensor, 1);
                    registrarLog("📡 Inscrito com sucesso no tópico: " + topicoSensor);
                } else {
                    mqttClient.unsubscribe(topicoSensor);
                    registrarLog("🔇 Cancelada a assinatura do tópico: " + topicoSensor);
                }
            } catch (MqttException e) {
                registrarLog("❌ Erro ao alterar assinatura do tópico: " + e.getMessage());
            }
        });

        checkBoxesTopicos.put(topicoSensor, cb);
        containerTopicos.getChildren().add(cb);
    }

    private void registrarLog(String mensagem) {
        areaLogs.appendText(mensagem + "\n");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
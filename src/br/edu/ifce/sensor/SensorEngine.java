package br.edu.ifce.sensor;

import br.edu.ifce.common.MqttConfig;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;

public class SensorEngine {
    private final String id;
    private final String tipo; // "temperatura", "umidade" ou "velocidade"
    private double valorAtual;
    private double limiteMinimo;
    private double limiteMaximo;
    
    private MqttClient mqttClient;
    private final String topicoPublicacao;

    public SensorEngine(String id, String tipo, double valorInicial, double min, double max) {
        this.id = id;
        this.tipo = tipo.toLowerCase();
        this.valorAtual = valorInicial;
        this.limiteMinimo = min;
        this.limiteMaximo = max;
        this.topicoPublicacao = MqttConfig.obterTopico(this.tipo, this.id);
        
        conectarBroker();
    }

    private void conectarBroker() {
        try {
            // MemoryPersistence evita a criação de arquivos temporários no disco do Linux/Windows
            this.mqttClient = new MqttClient(MqttConfig.BROKER_URL, this.id, new MemoryPersistence());
            MqttConnectOptions options = new MqttConnectOptions();
            options.setCleanSession(true);
            options.setAutomaticReconnect(true);
            
            this.mqttClient.connect(options);
            
            // Anuncia a existência deste sensor para o tópico de descoberta do Cliente
            publicarDescoberta();
            
        } catch (Exception e) {
            System.err.println("Erro ao conectar sensor " + id + " ao Broker MQTT: " + e.getMessage());
        }
    }

    /**
     * Envia os metadados do sensor para que o cliente saiba que este tópico existe
     */
    public void publicarDescoberta() {
        try {
            if (mqttClient != null && mqttClient.isConnected()) {
                String payload = this.tipo + ";" + this.id + ";" + this.topicoPublicacao;
                MqttMessage msg = new MqttMessage(payload.getBytes());
                msg.setQos(1); // Garante a entrega pelo menos uma vez
                msg.setRetained(true); // O Broker guarda a mensagem para novos clientes lerem imediatamente
                
                mqttClient.publish(MqttConfig.DISCOVERY_TOPIC, msg);
            }
        } catch (Exception e) {
            System.err.println("Erro no anúncio de descoberta: " + e.getMessage());
        }
    }

    /**
     * Modifica a leitura atual e verifica se violou as margens de segurança
     */
    public synchronized void atualizarLeitura(double novoValor) {
        this.valorAtual = novoValor; // [cite: 11]
        
        // Critério do Enunciado: Só envia mensagem se atingir ou passar dos limites [cite: 13]
        if (valorAtual <= limiteMinimo || valorAtual >= limiteMaximo) {
            dispararAlerta();
        }
    }

    private void dispararAlerta() {
        try {
            if (mqttClient != null && mqttClient.isConnected()) {
                // Conteúdo da mensagem estruturado de forma fácil para o Cliente fazer o parsing [cite: 16]
                String payload = String.format("ALERTA;%s;%.2f;limites[%.2f - %.2f]", 
                        this.id, this.valorAtual, this.limiteMinimo, this.limiteMaximo);
                
                MqttMessage message = new MqttMessage(payload.getBytes());
                message.setQos(1); // QoS 1 garante a entrega da notificação de risco
                
                mqttClient.publish(this.topicoPublicacao, message);
                System.out.println(" Alerta enviado no tópico [" + topicoPublicacao + "]: " + payload);
            }
        } catch (Exception e) {
            System.err.println("Falha ao publicar alerta MQTT: " + e.getMessage());
        }
    }

    // Getters e Setters para manipulação via Interface Gráfica [cite: 11, 12]
    public synchronized double getValorAtual() { return valorAtual; }
    public synchronized double getLimiteMinimo() { return limiteMinimo; }
    public synchronized void setLimiteMinimo(double min) { this.limiteMinimo = min; }
    public synchronized double getLimiteMaximo() { return limiteMaximo; }
    public synchronized void setLimiteMaximo(double max) { this.limiteMaximo = max; }
    public String getId() { return id; }
    public String getTipo() { return tipo; }
    public String getTopicoPublicacao() { return topicoPublicacao; }
}
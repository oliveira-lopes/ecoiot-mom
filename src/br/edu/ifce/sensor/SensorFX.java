package br.edu.ifce.sensor;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class SensorFX extends Application {

    private SensorEngine engine;
    private boolean sensorInicializado = false;

    // Elementos da tela de controle
    private Label lblValorAtual;
    private Slider sliderValor;
    private TextField txtMin;
    private TextField txtMax;
    private Label lblStatus;

    @Override
    public void start(Stage primaryStage) {
        if (!sensorInicializado) {
            exibirTelaSetup(primaryStage);
        } else {
            exibirTelaControle(primaryStage);
        }
    }

    /**
     * Tela inicial para escolher a identidade e parâmetro do sensor antes de conectar
     */
    private void exibirTelaSetup(Stage stage) {
        stage.setTitle("EcoIoT - Setup do Sensor");

        VBox layout = new VBox(12);
        layout.setPadding(new Insets(20));
        layout.setAlignment(Pos.CENTER);
        layout.setStyle("-fx-background-color: #2e3440;");

        Label title = new Label("Configuração do Novo Sensor");
        title.setStyle("-fx-text-fill: #eceff4; -fx-font-size: 16px; -fx-font-weight: bold;");

        TextField txtId = new TextField("sensor-01");
        txtId.setPromptText("ID Único do Sensor");

        ComboBox<String> comboTipo = new ComboBox<>();
        comboTipo.getItems().addAll("Temperatura", "Umidade", "Velocidade");
        comboTipo.setValue("Temperatura");
        comboTipo.setMaxWidth(Double.MAX_VALUE);

        Button btnIniciar = new Button("Inicializar e Conectar");
        btnIniciar.setMaxWidth(Double.MAX_VALUE);
        btnIniciar.setStyle("-fx-background-color: #88c0d0; -fx-text-fill: #2e3440; -fx-font-weight: bold;");

        layout.getChildren().addAll(title, new Label("ID do Sensor:"), txtId, new Label("Tipo de Parâmetro:"), comboTipo, btnIniciar);

        // Estilização rápida para os labels fixos do setup
        layout.getChildren().stream()
              .filter(node -> node instanceof Label && node != title)
              .forEach(node -> node.setStyle("-fx-text-fill: #d8dee9;"));

        btnIniciar.setOnAction(e -> {
            String id = txtId.getText().trim();
            String tipo = comboTipo.getValue();
            
            if (id.isEmpty()) {
                mostrarAlerta("Erro", "O ID do sensor não pode ser vazio.");
                return;
            }

            // Inicializa o motor com valores padrão baseados no tipo
            double valorInicial = 25.0;
            double min = 10.0;
            double max = 40.0;

            if (tipo.equals("Umidade")) {
                valorInicial = 50.0; min = 30.0; max = 80.0;
            } else if (tipo.equals("Velocidade")) {
                valorInicial = 60.0; min = 20.0; max = 110.0;
            }

            // Instancia o motor lógico MQTT que criamos anteriormente
            engine = new SensorEngine(id, tipo, valorInicial, min, max);
            sensorInicializado = true;
            
            // Transiciona para a tela de monitoramento
            exibirTelaControle(stage);
        });

        Scene scene = new Scene(layout, 320, 280);
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Tela de controle com Sliders e Inputs para alterar os valores em tempo real
     */
    private void exibirTelaControle(Stage stage) {
        stage.setTitle("EcoIoT Sensor - [" + engine.getId().toUpperCase() + "]");

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setStyle("-fx-background-color: #2e3440;");

        // Cabeçalho informando o tópico
        Label lblInfo = new Label("Tópico: " + engine.getTopicoPublicacao());
        lblInfo.setStyle("-fx-text-fill: #81a1c1; -fx-font-family: 'Courier New'; -fx-font-weight: bold;");
        grid.add(lblInfo, 0, 0, 2, 1);

        // Mostrador do valor atual
        Label lblTxtValor = new Label("Leitura Atual:");
        lblTxtValor.setStyle("-fx-text-fill: #d8dee9;");
        lblValorAtual = new Label(String.format("%.2f", engine.getValorAtual()));
        lblValorAtual.setStyle("-fx-text-fill: #a3be8c; -fx-font-size: 24px; -fx-font-weight: bold;");
        grid.add(lblTxtValor, 0, 1);
        grid.add(lblValorAtual, 1, 1);

        // Slider para modificação analógica da leitura atual
        sliderValor = new Slider(0, 150, engine.getValorAtual());
        sliderValor.setBlockIncrement(1);
        grid.add(new Label("Modificar Leitura:"), 0, 2);
        grid.add(sliderValor, 1, 2);

        // Inputs para limites mínimo e máximo
        txtMin = new TextField(String.valueOf(engine.getLimiteMinimo()));
        txtMax = new TextField(String.valueOf(engine.getLimiteMaximo()));
        
        grid.add(new Label("Limite Mínimo:"), 0, 3);
        grid.add(txtMin, 1, 3);
        grid.add(new Label("Limite Máximo:"), 0, 4);
        grid.add(txtMax, 1, 4);

        Button btnSalvarLimites = new Button("Atualizar Limites");
        btnSalvarLimites.setMaxWidth(Double.MAX_VALUE);
        btnSalvarLimites.setStyle("-fx-background-color: #4c566a; -fx-text-fill: #eceff4;");
        grid.add(btnSalvarLimites, 1, 5);

        // Label de status para avisar quando um alerta foi disparado
        lblStatus = new Label("Status: Monitorando...");
        lblStatus.setStyle("-fx-text-fill: #ebcb8b;");
        grid.add(lblStatus, 0, 6, 2, 1);

        // Estilização genérica dos labels do grid
        grid.getChildren().stream()
            .filter(n -> n instanceof Label && n != lblValorAtual && n != lblStatus && n != lblInfo)
            .forEach(n -> n.setStyle("-fx-text-fill: #e5e9f0;"));

        // Evento do Slider: Altera o valor atual dinamicamente
        sliderValor.valueProperty().addListener((obs, oldVal, newVal) -> {
            double valor = newVal.doubleValue();
            lblValorAtual.setText(String.format("%.2f", valor));
            
            // Atualiza no motor. Se quebrar o limite, o motor dispara o alerta MQTT!
            engine.atualizarLeitura(valor);
            
            if (valor <= engine.getLimiteMinimo() || valor >= engine.getLimiteMaximo()) {
                lblStatus.setText("Status: Alerta Emitido! (Limite violado)");
                lblStatus.setStyle("-fx-text-fill: #bf616a; -fx-font-weight: bold;"); // Vermelho
            } else {
                lblStatus.setText("Status: Monitorando...");
                lblStatus.setStyle("-fx-text-fill: #ebcb8b;"); // Amarelo normal
            }
        });

        // Evento do Botão: Atualiza os limites de corte no motor
        btnSalvarLimites.setOnAction(e -> {
            try {
                double min = Double.parseDouble(txtMin.getText());
                double max = Double.parseDouble(txtMax.getText());
                
                if (min >= max) {
                    mostrarAlerta("Erro", "O limite mínimo deve ser menor que o máximo.");
                    return;
                }

                engine.setLimiteMinimo(min);
                engine.setLimiteMaximo(max);
                
                // Força o reanúncio para atualizar possíveis novos limites
                engine.publicarDescoberta();
                
                // Força uma checagem com os novos limites configurados
                engine.atualizarLeitura(engine.getValorAtual());
                
                mostrarAlerta("Sucesso", "Limites atualizados com sucesso!");
            } catch (NumberFormatException ex) {
                mostrarAlerta("Erro", "Insira valores numéricos válidos para os limites.");
            }
        });

        Scene scene = new Scene(grid, 400, 320);
        stage.setScene(scene);
    }

    private void mostrarAlerta(String titulo, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
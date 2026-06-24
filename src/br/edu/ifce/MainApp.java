package br.edu.ifce;

import br.edu.ifce.client.ClientFX;
import br.edu.ifce.sensor.SensorFX;
import javafx.application.Application;

public class MainApp {
    public static void main(String[] args) {
        if (args.length > 0) {
            String modo = args[0].toLowerCase();
            
            if (modo.equals("--sensor")) {
                System.out.println("🚀 Inicializando módulo: SENSOR (Publisher)");
                Application.launch(SensorFX.class, args);
                return;
            } else if (modo.equals("--client")) {
                System.out.println("📡 Inicializando módulo: CENTRAL DE MONITORAMENTO (Subscriber)");
                Application.launch(ClientFX.class, args);
                return;
            }
        }
        
        // Caso nenhum argumento ou um argumento inválido seja passado, exibe o manual de uso no console
        System.out.println("=================================================");
        System.out.println("       EcoIoT-MOM - Seletor de Inicialização      ");
        System.out.println("=================================================");
        System.out.println("Por favor, execute o programa passando um dos parâmetros:");
        System.out.println("  --sensor  : Para instanciar um novo Nó Sensor");
        System.out.println("  --client  : Para abrir a Central de Monitoramento");
        System.out.println("=================================================");
    }
}
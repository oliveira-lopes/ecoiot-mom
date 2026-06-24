package br.edu.ifce.common;

public class MqttConfig {
    // Endereço do Broker Mosquitto local
    public static final String BROKER_URL = "tcp://localhost:1883";
    
    // Prefixo base para a árvore de tópicos
    public static final String TOPIC_PREFIX = "iot/sensores/";
    
    // Tópico especial que usaremos para anunciar a existência de um sensor (Descoberta Dinâmica)
    public static final String DISCOVERY_TOPIC = "iot/discovery";

    /**
     * Auxiliar para gerar o caminho do tópico com base no tipo e ID do sensor
     */
    public static String obterTopico(String tipo, String sensorId) {
        return TOPIC_PREFIX + tipo.toLowerCase() + "/" + sensorId;
    }
}
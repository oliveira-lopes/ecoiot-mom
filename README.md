# EcoIoT-MOM

## Ecossistema IoT Baseado em Middleware Orientado a Mensagens (MOM)

### Disciplina: Programação Paralela e Distribuída

### Período: 2026.1

### Instituição: Instituto Federal de Educação, Ciência e Tecnologia do Ceará (IFCE)

---

# 1. Visão Geral do Sistema

O **EcoIoT-MOM** é um simulador de ecossistema IoT baseado no paradigma arquitetural **Publish-Subscribe (Pub/Sub)**, utilizando o protocolo **MQTT** através do middleware **Eclipse Mosquitto**.

O projeto foi desenvolvido para demonstrar a comunicação assíncrona entre dispositivos IoT e aplicações monitoradoras por meio de um broker de mensagens, simulando sensores distribuídos capazes de publicar eventos em tempo real.

O sistema é composto por três elementos principais:

## 1.1 Broker MQTT (Mosquitto)

Responsável por:

* Receber mensagens dos sensores;
* Filtrar mensagens por tópicos;
* Distribuir mensagens aos clientes inscritos;
* Centralizar a comunicação entre os nós do ecossistema.

## 1.2 Nós Sensores (Publishers)

Aplicações gráficas independentes responsáveis por monitorar um único parâmetro:

* Temperatura;
* Umidade;
* Velocidade.

Cada sensor publica alertas somente quando os valores monitorados ultrapassam os limites mínimos ou máximos definidos pelo usuário.

## 1.3 Nós Clientes (Subscribers)

Aplicações responsáveis por:

* Descobrir sensores ativos;
* Assinar tópicos dinamicamente;
* Receber notificações em tempo real;
* Exibir alertas em uma central de monitoramento.

---

# 2. Arquitetura de Comunicação

O sistema implementa o padrão **Publish-Subscribe**, desacoplando produtores e consumidores de mensagens.

```text
+----------------+
|   Sensores     |
|  (Publishers)  |
+--------+-------+
         |
         | MQTT Publish
         v
+----------------+
|    Mosquitto   |
|     Broker     |
+--------+-------+
         |
         | MQTT Subscribe
         v
+----------------+
|   Clientes     |
| (Subscribers)  |
+----------------+
```

---

# 3. Arquitetura de Tópicos MQTT

Para permitir a descoberta automática dos sensores disponíveis, o sistema adota uma convenção padronizada de tópicos MQTT.

## 3.1 Canal de Descoberta

Todos os sensores anunciam sua existência através do tópico:

```text
iot/discovery
```

A mensagem é publicada utilizando o mecanismo **Retained Message**, permitindo que novos clientes descubram sensores já conectados ao broker.

---

## 3.2 Estrutura dos Tópicos de Sensores

```text
iot/sensores/{tipo}/{id_sensor}
```

Onde:

* `{tipo}` representa a categoria do sensor;
* `{id_sensor}` identifica unicamente cada dispositivo.

### Exemplos

```text
iot/sensores/temperatura/sensor-temp-01

iot/sensores/umidade/sensor-umi-02

iot/sensores/velocidade/sensor-vel-01
```

Essa estrutura permite assinaturas específicas ou genéricas utilizando curingas MQTT.

---

# 4. Funcionalidades Implementadas

## Sensores

Cada instância de sensor permite:

* Monitorar um único parâmetro;
* Alterar valores manualmente através de controles deslizantes (*Sliders*);
* Definir limites mínimos e máximos de segurança;
* Publicar alertas automaticamente quando houver violação dos limites;
* Registrar-se automaticamente no canal de descoberta.

## Clientes

Cada cliente permite:

* Descobrir sensores dinamicamente;
* Visualizar sensores disponíveis em tempo real;
* Assinar e cancelar assinaturas de tópicos;
* Receber alertas instantaneamente;
* Monitorar múltiplos sensores simultaneamente.

---

# 5. Tecnologias Utilizadas

* Java 11+
* JavaFX
* Eclipse Mosquitto
* Eclipse Paho MQTT Client 1.2.5
* MQTT 3.1.1
* Sistemas Distribuídos
* Middleware Orientado a Mensagens (MOM)
* Programação Concorrente

---

# 6. Pré-requisitos

Antes da execução do sistema, é necessário possuir:

* JDK 11 ou superior;
* JavaFX SDK;
* Eclipse Mosquitto;
* Biblioteca Eclipse Paho MQTT Client.

---

# 7. Estrutura do Projeto

```text
EcoIoT-MOM/
├── lib/
│   └── org.eclipse.paho.client.mqttv3-1.2.5.jar
│
├── bin/
│
└── src/
    └── br/
        └── edu/
            └── ifce/
                ├── common/
                ├── sensor/
                ├── client/
                └── ...
```

---

# 8. Inicialização do Broker

## Linux

```bash
sudo systemctl start mosquitto
```

Verificar status:

```bash
sudo systemctl status mosquitto
```

---

## Windows

Abra o Prompt de Comando como Administrador:

```cmd
cd "C:\Program Files\mosquitto"
mosquitto.exe -v
```

O broker ficará disponível na porta padrão:

```text
1883
```

---

# 9. Execução no Linux

## Baixar Dependência MQTT

```bash
mkdir -p lib bin

wget -O lib/org.eclipse.paho.client.mqttv3-1.2.5.jar \
https://repo1.maven.org/maven2/org/eclipse/paho/org.eclipse.paho.client.mqttv3/1.2.5/org.eclipse.paho.client.mqttv3-1.2.5.jar
```

---

## Compilar o Projeto

```bash
javac -encoding UTF-8 \
-cp "bin:lib/org.eclipse.paho.client.mqttv3-1.2.5.jar:/usr/share/java/*" \
-d bin \
src/br/edu/ifce/common/*.java \
src/br/edu/ifce/sensor/*.java \
src/br/edu/ifce/client/*.java \
src/br/edu/ifce/*.java
```

---

## Executar Cliente

```bash
java -cp "bin:lib/org.eclipse.paho.client.mqttv3-1.2.5.jar:/usr/share/java/*" \
br.edu.ifce.MainApp --client
```

---

## Executar Sensor

```bash
java -cp "bin:lib/org.eclipse.paho.client.mqttv3-1.2.5.jar:/usr/share/java/*" \
br.edu.ifce.MainApp --sensor
```

---

# 10. Execução no Windows

## Instalação do JavaFX

Extraia o SDK para:

```text
C:\javafx-sdk\
```

---

## Compilação

```powershell
javac -cp "lib/*" `
--module-path "C:\javafx-sdk\lib" `
--add-modules javafx.controls,javafx.fxml `
-d bin `
src/br/edu/ifce/**/*.java
```

---

## Executar Cliente

```powershell
java -cp "bin;lib/*" `
--module-path "C:\javafx-sdk\lib" `
--add-modules javafx.controls `
br.edu.ifce.MainApp --client
```

---

## Executar Sensor

```powershell
java -cp "bin;lib/*" `
--module-path "C:\javafx-sdk\lib" `
--add-modules javafx.controls `
br.edu.ifce.MainApp --sensor
```

---

# 11. Fluxo de Operação

1. O broker Mosquitto é iniciado;
2. Os sensores conectam-se ao broker;
3. Cada sensor registra-se no canal `iot/discovery`;
4. Os clientes conectam-se ao broker;
5. Os clientes descobrem sensores automaticamente;
6. O usuário seleciona quais tópicos deseja monitorar;
7. Os sensores publicam alertas quando limites são excedidos;
8. O broker distribui as mensagens aos clientes inscritos;
9. Os alertas são exibidos em tempo real na interface gráfica.

---

# 12. Critérios do Enunciado Atendidos

* Individualidade do parâmetro monitorado por sensor;
* Modificação analógica/manual por meio de sliders;
* Configuração dinâmica de limites mínimos e máximos;
* Publicação automática de alertas;
* Descoberta dinâmica de sensores através do broker;
* Assinatura e cancelamento de tópicos sob demanda;
* Comunicação assíncrona baseada em MQTT;
* Utilização do paradigma Publish-Subscribe;
* Uso de middleware orientado a mensagens.

---

# 13. Objetivos Acadêmicos

Este projeto demonstra conceitos fundamentais relacionados a:

* Internet das Coisas (IoT);
* Middleware MQTT;
* Eclipse Mosquitto;
* Eclipse Paho MQTT Client;
* Comunicação assíncrona;
* Sistemas Distribuídos;
* Arquitetura Publish-Subscribe;
* Middleware Orientado a Mensagens (MOM);
* Programação Concorrente;
* Desenvolvimento de Interfaces Gráficas com JavaFX.

---

# 14. Licença

Projeto desenvolvido exclusivamente para fins acadêmicos na disciplina de Programação Paralela e Distribuída.

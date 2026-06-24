# EcoIoT-MOM

## Manual de Documentação e Execução

---

# 1. Visão Geral do Sistema

O **EcoIoT-MOM** é um simulador de ecossistema IoT baseado no paradigma arquitetural **Publish-Subscribe (Pub/Sub)**, utilizando o protocolo **MQTT** através do middleware **Eclipse Mosquitto**.

O sistema foi projetado para demonstrar a comunicação assíncrona entre dispositivos IoT e aplicações monitoradoras, simulando sensores distribuídos que publicam eventos em um broker MQTT e clientes que recebem esses eventos em tempo real.

A arquitetura é composta por três elementos principais:

## 1.1 Broker MQTT (Mosquitto)

Responsável por:

* Receber mensagens dos sensores;
* Filtrar mensagens por tópico;
* Distribuir mensagens aos clientes inscritos;
* Centralizar a comunicação entre os nós do sistema.

## 1.2 Nós Sensores (Publishers)

Instâncias gráficas que monitoram um parâmetro específico:

* Temperatura;
* Umidade;
* Velocidade.

Os sensores publicam alertas apenas quando os valores observados ultrapassam os limites mínimos ou máximos configurados.

## 1.3 Nós Clientes (Subscribers)

Instâncias gráficas responsáveis por:

* Descobrir sensores ativos;
* Assinar tópicos dinamicamente;
* Receber notificações em tempo real;
* Exibir alertas de monitoramento ao usuário.

---

# 2. Arquitetura de Tópicos MQTT

Para permitir a descoberta dinâmica dos sensores disponíveis no ecossistema, o sistema utiliza uma convenção padronizada para os tópicos MQTT.

## Estrutura Geral

```text
iot/sensores/{tipo}/{id_sensor}
```

Onde:

* `{tipo}` representa a categoria do sensor;
* `{id_sensor}` identifica unicamente cada instância.

## Exemplos

```text
iot/sensores/temperatura/sensor-temp-01

iot/sensores/umidade/sensor-umi-02

iot/sensores/velocidade/sensor-vel-01
```

Essa organização permite que os clientes realizem assinaturas específicas ou genéricas utilizando curingas MQTT.

---

# 3. Arquitetura do Sistema

O fluxo de comunicação ocorre conforme o modelo abaixo:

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

# 4. Tecnologias Utilizadas

* Java 11+
* JavaFX
* Eclipse Mosquitto
* Eclipse Paho MQTT Client
* MQTT v3.1.1
* Programação Concorrente
* Sistemas Distribuídos
* Arquitetura Publish-Subscribe

---

# 5. Pré-requisitos

Antes da execução, certifique-se de possuir:

* JDK 11 ou superior;
* JavaFX SDK compatível com a versão do JDK;
* Eclipse Mosquitto instalado;
* Biblioteca Eclipse Paho MQTT Client.

---

# 6. Configuração do Ambiente Windows

## 6.1 Instalação do JDK

Instale o JDK 11 ou superior e configure corretamente:

```text
JAVA_HOME
PATH
```

---

## 6.2 Instalação do JavaFX

Baixe o SDK correspondente à sua versão do Java.

Estrutura recomendada:

```text
C:\javafx-sdk\
```

---

## 6.3 Instalação do Mosquitto

Baixe o instalador oficial:

https://mosquitto.org/download/

Realize a instalação padrão do broker MQTT.

---

# 7. Inicialização do Broker MQTT

Abra o Prompt de Comando (CMD) como Administrador.

Navegue até o diretório do Mosquitto:

```cmd
cd "C:\Program Files\mosquitto"
```

Inicie o broker:

```cmd
mosquitto.exe -v
```

O parâmetro `-v` habilita o modo verboso, exibindo logs em tempo real.

Ao iniciar corretamente, o broker ficará escutando na porta padrão:

```text
1883
```

---

# 8. Estrutura do Projeto

A organização recomendada do projeto é:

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
                └── ...
```

---

# 9. Compilação

Abra o PowerShell na raiz do projeto.

Execute o comando de compilação:

```powershell
javac -cp "lib/*" `
--module-path "C:\javafx-sdk\lib" `
--add-modules javafx.controls,javafx.fxml `
-d bin `
src/br/edu/ifce/**/*.java
```

Após a compilação, os arquivos `.class` serão gerados na pasta `bin`.

---

# 10. Execução das Aplicações

O sistema utiliza uma única aplicação principal. O comportamento é definido através dos argumentos passados na inicialização.

---

## 10.1 Executando um Sensor (Publisher)

Abra um terminal para cada sensor desejado.

```powershell
java -cp "bin;lib/*" `
--module-path "C:\javafx-sdk\lib" `
--add-modules javafx.controls `
br.edu.ifce.MainApp --sensor
```

É possível executar múltiplas instâncias simultaneamente para simular diferentes sensores.

---

## 10.2 Executando um Cliente Monitorador (Subscriber)

Abra um novo terminal para cada cliente.

```powershell
java -cp "bin;lib/*" `
--module-path "C:\javafx-sdk\lib" `
--add-modules javafx.controls `
br.edu.ifce.MainApp --client
```

Os clientes poderão descobrir sensores ativos e assinar seus respectivos tópicos.

---

# 11. Fluxo de Operação

1. O broker Mosquitto é iniciado;
2. Os sensores conectam-se ao broker;
3. Os sensores publicam eventos em seus tópicos;
4. Os clientes consultam os tópicos disponíveis;
5. Os clientes realizam inscrições (*subscriptions*);
6. O broker distribui as mensagens para os clientes interessados;
7. Os alertas são exibidos em tempo real na interface gráfica.

---

# 12. Objetivos Acadêmicos

Este projeto demonstra conceitos fundamentais relacionados a:

* Internet das Coisas (IoT);
* Comunicação assíncrona;
* Middleware MQTT;
* Arquitetura Publish-Subscribe;
* Sistemas Distribuídos;
* Programação Concorrente;
* Desenvolvimento de Interfaces Gráficas com JavaFX;
* Integração de aplicações utilizando brokers de mensagens.

---

# 13. Licença

Projeto desenvolvido exclusivamente para fins acadêmicos na disciplina de Programação Paralela e Distribuída.

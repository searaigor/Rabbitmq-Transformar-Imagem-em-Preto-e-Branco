# 🐇 Pipeline de Processamento de Imagens com RabbitMQ

Sistema desenvolvido para simular um **pipeline distribuído de processamento de imagens**, utilizando mensageria com RabbitMQ, processamento assíncrono e paralelismo com múltiplas threads.

---

## 🚀 Objetivo do Projeto

Este projeto foi desenvolvido com o objetivo de praticar conceitos fundamentais de **mensageria e sistemas distribuídos**, simulando um fluxo real de processamento de dados:

* Envio de imagens para uma fila
* Processamento assíncrono
* Distribuição de mensagens entre consumidores
* Conversão de imagens para escala de cinza
* Reencaminhamento dos dados processados
* Persistência final em múltiplos consumidores

A proposta foi reproduzir um cenário próximo ao mercado, onde tarefas pesadas são desacopladas e processadas de forma escalável.

---

## 🧠 Principais Skills Demonstradas

* 🐇 **Mensageria com RabbitMQ**
* 🔄 **Processamento assíncrono**
* ⚡ **Concorrência com múltiplas threads**
* 🧩 **Desacoplamento de sistemas via filas**
* 📡 **Uso de Exchange do tipo FANOUT (broadcast)**
* 📦 **Manipulação de arquivos binários (imagens em byte[])**
* 🖼️ **Processamento de imagem em Java (conversão para grayscale)**
* 🧱 **Arquitetura baseada em pipeline de processamento**
* 🔁 **Comunicação entre múltiplos produtores e consumidores**

---

## 🏗️ Arquitetura do Sistema

O sistema é dividido em três etapas principais:

### 📤 1. Producer (Sender)

* Lê imagens do projeto
* Converte para byte[]
* Envia mensagens para a fila `fila_teste`
* Utiliza múltiplas threads para envio paralelo

---

### ⚙️ 2. Processor (Receiver)

* Consome mensagens da fila
* Converte imagens para preto e branco (grayscale)
* Publica o resultado em uma **exchange do tipo FANOUT**
* Utiliza múltiplas threads para processamento paralelo

---

### 📥 3. Consumers (ExchangeReceiver)

* Consomem as mensagens da exchange
* Cada fila recebe uma cópia da imagem (broadcast)
* Salvam as imagens processadas no disco

---

## 🔄 Fluxo do Pipeline

```text
[Sender] → [Fila RabbitMQ] → [Receiver (processamento)] → [Exchange FANOUT] → [Múltiplos Consumers]
```

---

## 🧵 Concorrência e Paralelismo

O sistema foi projetado para simular um ambiente concorrente:

* Múltiplas threads enviando mensagens
* Múltiplas threads consumindo e processando
* Processamento paralelo de imagens

Isso demonstra como o sistema pode ser escalado horizontalmente apenas adicionando novos consumidores.

---

## 🐇 RabbitMQ

O projeto utiliza:

* **Queue:** `fila_teste`
* **Exchange:** `exchange_destino`
* **Tipo de Exchange:** `FANOUT` (distribuição para múltiplos consumidores)

Essa abordagem permite:

* Desacoplamento entre processamento e consumo final
* Distribuição de carga
* Facilidade de escalabilidade

---

## 🖼️ Processamento de Imagem

* Conversão de imagens para escala de cinza
* Utilização da biblioteca `imgscalr`
* Manipulação direta de `BufferedImage`
* Transformação para e de `byte[]` para envio na fila

---

## 🛠️ Tecnologias Utilizadas

* **Java**
* **RabbitMQ**
* **RabbitMQ Java Client**
* **imgscalr (processamento de imagem)**

---

## ⚙️ Como Executar o Projeto

### 1. Subir o RabbitMQ (local)

Certifique-se de que o RabbitMQ está rodando localmente:

```bash id="r1"
rabbitmq-server
```

---

### 2. Executar os componentes

Execute em ordem (em terminais separados):

```bash id="r2"
# 1. Consumidores finais
ExchangeReceiver
```

```bash id="r3"
# 2. Processador
Receiver
```

```bash id="r4"
# 3. Envio das imagens
Sender
```

---

## 📁 Saída

As imagens processadas são salvas no diretório:

```
/src/imagensDestino
```

Cada imagem é gerada com identificação de thread e timestamp.

---

## 💼 Conceitos Aplicados

Este projeto demonstra, na prática:

* Arquitetura orientada a eventos
* Processamento assíncrono
* Comunicação via mensageria
* Paralelismo e concorrência
* Desacoplamento entre serviços

---

## 📈 Possíveis Melhorias Futuras

* Implementação de **Dead Letter Queue (DLQ)**
* Estratégias de **retry automático**
* Uso de **Docker para ambiente completo**
* Monitoramento com RabbitMQ Management
* Criação de API REST para upload de imagens
* Uso de **Spring Boot + Spring AMQP**
* Controle de backpressure

---

* 🚀 Estudando mensageria, sistemas distribuídos e arquitetura escalável

---

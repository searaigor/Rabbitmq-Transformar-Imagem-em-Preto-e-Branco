package org.example;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;

import java.io.IOException;
import java.util.concurrent.TimeoutException;

public class Sender {
    private final static String QUEUE_NAME = "fila_teste";

    public static void main(String[] args) throws Exception {
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost("localhost");

        for (int i = 1; i <= 3; i++) {
            int threadId = i;
            Thread senderThread = new Thread(() -> {
            try (Connection connection = factory.newConnection();
                 Channel channel = connection.createChannel()) {

                channel.queueDeclare(QUEUE_NAME, false, false, false, null);

                String mensagem = "Olá, RabbitMQ! por thread " + threadId;

                channel.basicPublish("", QUEUE_NAME, null, mensagem.getBytes());
                System.out.println("Mensagem enviada: " + mensagem);
            } catch (IOException e) {
                throw new RuntimeException(e);
            } catch (TimeoutException e) {
                throw new RuntimeException(e);
            }
            });
            senderThread.start();
        }
    }
}

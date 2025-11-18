package org.example;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.TimeoutException;

public class Sender {
    private final static String QUEUE_NAME = "fila_teste";

    public static void main(String[] args) throws Exception {
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost("localhost");

        String[] nomesArquivos = {
                "/imagens/foto.png",
                "/imagens/foto1.png",
                "/imagens/foto2.png"
        };

        byte[][] arquivos = new byte[nomesArquivos.length][];
        for (int i = 0; i < nomesArquivos.length; i++) {

            try (InputStream in = Sender.class.getResourceAsStream(nomesArquivos[i])) {
                if (in == null) {
                    throw new RuntimeException("Arquivo não encontrado: " + nomesArquivos[i]);
                }
                arquivos[i] = in.readAllBytes();
            }
        }

        for (int i = 0; i < 3; i++) {
            int index = i;
            Thread senderThread = new Thread(() -> {
                try (Connection connection = factory.newConnection();
                     Channel channel = connection.createChannel()) {

                    channel.queueDeclare(QUEUE_NAME, false, false, false, null);

                    channel.basicPublish("", QUEUE_NAME, null, arquivos[index]);

                    System.out.println("Arquivo enviado pela thread " + (index + 1));

                } catch (IOException | TimeoutException e) {
                    throw new RuntimeException(e);
                }
            });

            senderThread.start();
        }
    }
}

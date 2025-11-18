package org.example;

import com.rabbitmq.client.*;

import java.io.File;
import java.io.FileOutputStream;

public class ExchangeReceiver {

    private final static String EXCHANGE_NAME = "exchange_destino";
    private final static String[] QUEUES = {"fila_destino", "fila_destino2"};

    public static void main(String[] args) throws Exception {

        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost("localhost");

        Connection connection = factory.newConnection();


        try (Channel setupChannel = connection.createChannel()) {
            setupChannel.exchangeDeclare(EXCHANGE_NAME, BuiltinExchangeType.FANOUT, false);

            for (String queue : QUEUES) {
                setupChannel.queueDeclare(queue, true, false, false, null);
                setupChannel.queueBind(queue, EXCHANGE_NAME, "");
            }
        }

        for (int i = 0; i < QUEUES.length; i++) {
            int threadId = i + 1;
            String queueName = QUEUES[i];

            Thread consumerThread = new Thread(() -> {
                try {
                    Channel channel = connection.createChannel();
                    System.out.println("Thread consumidora da " + queueName + " aguardando mensagens...");

                    DeliverCallback callback = (consumerTag, delivery) -> {
                        salvarImagem(delivery.getBody(), threadId);
                        channel.basicAck(delivery.getEnvelope().getDeliveryTag(), false);
                    };

                    channel.basicConsume(queueName, false, callback, consumerTag -> {});
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });

            consumerThread.start();
        }
    }

    private static void salvarImagem(byte[] dadosImagem, int threadId) {
        try {
            String caminhoDestino = "atividade-01-u1-rabbitmq-not-found-fc/src/imagensDestino";
            File dir = new File(caminhoDestino);
            if (!dir.exists()) dir.mkdirs();

            String nomeArquivo = "imagem_thread" + threadId + "_" + System.currentTimeMillis() + "_" + System.nanoTime() + ".png";
            String caminhoCompleto = caminhoDestino + "/" + nomeArquivo;

            try (FileOutputStream fos = new FileOutputStream(caminhoCompleto)) {
                fos.write(dadosImagem);
            }

            System.out.println("Thread " + threadId + " salvou imagem em: " + caminhoCompleto);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

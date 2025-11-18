package org.example;

import com.rabbitmq.client.*;

public class Receiver {

    private final static String QUEUE_NAME = "fila_teste";
    private final static String EXCHANGE_NAME = "exchange_destino";

    public static void main(String[] args) throws Exception {

        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost("localhost");

        Connection connection = factory.newConnection();

        for (int i = 1; i <= 2; i++) {
            int threadId = i;

            Thread receiverThread = new Thread(() -> {
                try {
                    Channel channel = connection.createChannel();

                    channel.queueDeclare(QUEUE_NAME, false, false, false, null);
                    channel.exchangeDeclare(EXCHANGE_NAME, BuiltinExchangeType.FANOUT);

                    System.out.println("Thread " + threadId + " aguardando mensagens...");

                    DeliverCallback deliverCallback = (consumerTag, delivery) -> {

                        String mensagem = new String(delivery.getBody(), "UTF-8");
                        System.out.println("Thread " + threadId + " recebeu: " + mensagem);

                        String mensagemAlterada = "[PROCESSADA - T" + threadId + "] " + mensagem;

                        channel.basicPublish(EXCHANGE_NAME, "", null,
                                mensagemAlterada.getBytes("UTF-8"));

                        System.out.println("Thread " + threadId +
                                " enviou para exchange: " + mensagemAlterada);

                        channel.basicAck(delivery.getEnvelope().getDeliveryTag(), false);
                    };

                    channel.basicConsume(QUEUE_NAME, false, deliverCallback, consumerTag -> {});
                }
                catch (Exception ex) {
                    ex.printStackTrace();
                }
            });

            receiverThread.start();
        }
    }
}

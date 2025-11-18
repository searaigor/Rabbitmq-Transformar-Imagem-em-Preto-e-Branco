package org.example;

import com.rabbitmq.client.*;

public class ExchangeReceiver {

    private final static String EXCHANGE_NAME = "exchange_destino";
    private final static String QUEUE_NAME = "fila_destino";
    private final static String QUEUE_NAME2 = "fila_destino2";

    public static void main(String[] args) throws Exception {

        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost("localhost");

        Connection connection = factory.newConnection();
        Channel channel = connection.createChannel();

        channel.exchangeDeclare(EXCHANGE_NAME, BuiltinExchangeType.FANOUT);

        channel.queueDeclare(QUEUE_NAME, false, false, false, null);

        channel.queueBind(QUEUE_NAME, EXCHANGE_NAME, "");

        channel.queueDeclare(QUEUE_NAME2, false, false, false, null);

        channel.queueBind(QUEUE_NAME2, EXCHANGE_NAME, "");

        System.out.println("Consumidor da exchange aguardando mensagens...");

        DeliverCallback deliverCallback = (consumerTag, delivery) -> {
            String msg = new String(delivery.getBody(), "UTF-8");
            System.out.println("Mensagem recebida da exchange: " + msg);
        };

        channel.basicConsume(QUEUE_NAME, true, deliverCallback, consumerTag -> {});
        channel.basicConsume(QUEUE_NAME2, true, deliverCallback, consumerTag -> {});
    }
}

package org.example;

import com.rabbitmq.client.*;
import org.imgscalr.Scalr;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;

public class Receiver {

    private final static String QUEUE_NAME = "fila_teste";
    private final static String EXCHANGE_NAME = "exchange_destino";

    public static void main(String[] args) throws Exception {

        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost("localhost");

        Connection connection = factory.newConnection();

        try (Channel setupChannel = connection.createChannel()) {
            setupChannel.queueDeclare(QUEUE_NAME, false, false, false, null);
            setupChannel.exchangeDeclare(EXCHANGE_NAME, BuiltinExchangeType.FANOUT);
        }

        for (int i = 1; i <= 2; i++) {
            int threadId = i;

            Thread receiverThread = new Thread(() -> {
                try {
                    Channel channel = connection.createChannel();

                    System.out.println("Thread " + threadId + " aguardando mensagens...");

                    DeliverCallback deliverCallback = (consumerTag, delivery) -> {

                        byte[] dadosImagem = delivery.getBody();

                        ByteArrayInputStream bais = new ByteArrayInputStream(dadosImagem);
                        BufferedImage originalImage = ImageIO.read(bais);

                        BufferedImage grayImage = Scalr.apply(originalImage, Scalr.OP_GRAYSCALE);

                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                        ImageIO.write(grayImage, "png", baos);
                        byte[] imagemCinza = baos.toByteArray();


                        String nomeArquivo = "imagem_recebida_thread" + threadId + "_" + System.currentTimeMillis() + ".png";


                        System.out.println("Thread " + threadId + " salvou imagem como: " + nomeArquivo);

                        channel.basicPublish(EXCHANGE_NAME, "", null, imagemCinza);
                        System.out.println("Thread " + threadId + " reenviou a imagem para a exchange.");

                        channel.basicAck(delivery.getEnvelope().getDeliveryTag(), false);
                    };

                    channel.basicConsume(QUEUE_NAME, false, deliverCallback, consumerTag -> {});

                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });

            receiverThread.start();
        }
    }
}

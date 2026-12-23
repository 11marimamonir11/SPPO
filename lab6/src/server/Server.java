package server;

import common.network.Request;
import common.network.Response;
import common.network.SerializationUtils;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.util.logging.Logger;

public class Server {
    private static final Logger logger = Logger.getLogger(Server.class.getName());
    private final int port;
    private final RequestHandler requestHandler; // Added this!

    // Updated constructor to require RequestHandler
    public Server(int port, RequestHandler requestHandler) {
        this.port = port;
        this.requestHandler = requestHandler;
    }

    public void start() {
        try (DatagramSocket socket = new DatagramSocket(port)) {
            logger.info("Server started successfully on port " + port);
            byte[] buffer = new byte[65535];

            while (true) {
                DatagramPacket receivePacket = new DatagramPacket(buffer, buffer.length);
                socket.receive(receivePacket);
                logger.info("Received connection from " + receivePacket.getAddress() + ":" + receivePacket.getPort());

                Request request = (Request) SerializationUtils.deserialize(receivePacket.getData());
                logger.info("Processing command: " + request.getCommandName());

                // USE THE REQUEST HANDLER HERE to do the actual work!
                Response response = requestHandler.handle(request);

                byte[] sendData = SerializationUtils.serialize(response);
                DatagramPacket sendPacket = new DatagramPacket(
                        sendData, sendData.length, receivePacket.getAddress(), receivePacket.getPort()
                );
                socket.send(sendPacket);
                logger.info("Sent response back to client.\n");
            }
        } catch (Exception e) {
            logger.severe("Server Error: " + e.getMessage());
        }
    }
}
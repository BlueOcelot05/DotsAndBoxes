package client;

import networking.SocketConnection;

import java.io.IOException;

/**
 * This is a similar implementation of the ServerConnection, but this class acts as the connection
 * from the client to the server.
 */
public class ClientConnection extends SocketConnection {

    private final GameClient client;

    /**
     * Constructor for creating a new client connection.
     * @param host address
     * @param port of the address
     * @param client to be connected
     * @throws IOException thrown by the socket connection constructor if needed.
     */
    protected ClientConnection(String host, int port, GameClient client) throws IOException {
        super(host, port);
        this.client = client;
    }

    /**
     * Called whenever the client receives a message from the server.
     * @param message the message received from the server.
     */
    @Override
    protected void handleMessage(String message) {
        client.notifySubscribers(message);
    }

    /**
     * Called whenever the client is disconnected.
     */
    @Override
    protected void handleDisconnect() {
        System.out.println("You were disconnected from the server.");
    }

    /**
     * Closes the connection to the server.
     */
    public void close() {
        super.close();
    }

    /**
     * Sends a message to the server. This should use the protocol.
     * @param message the message to send
     */
    public void sendServerMessage(String message) {
        super.sendMessage(message);
    }
}

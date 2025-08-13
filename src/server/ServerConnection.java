package server;

import networking.SocketConnection;

import java.io.IOException;
import java.net.Socket;

/**
 * Class that encapsulates the connection between the server and client.
 */
public class ServerConnection extends SocketConnection {
    private final ClientHandler clientHandler;

    /**
     * This creates the server connection.
     * @param socket of the connection
     * @param clienthandler specific per connection
     */
    public ServerConnection(Socket socket, ClientHandler clienthandler) throws IOException {
        super(socket);
        this.clientHandler = clienthandler;
        this.clientHandler.setConnection(this);
    }

    /**
     * Delegates the handle message to the client handler.
     * @param message the message received from the connection
     */
    @Override
    protected void handleMessage(String message) {
        clientHandler.handleMessage(message);
    }

    /**
     * Delegates the disconnect to the clienthandler.
     */
    @Override
    protected void handleDisconnect() {
        clientHandler.handleDisconnect();
    }

    /**
     * Send a message to the client the connection is made with.
     * @param message to be sent
     */
    public void sendClientMessage(String message) {
        super.sendMessage(message);
    }
}
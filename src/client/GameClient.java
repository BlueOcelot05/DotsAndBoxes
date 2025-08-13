package client;

import server.ClientState;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

/**
 * This class acts as the middleware between the ClientConnection and TUI.
 */
public class GameClient {
    private final ClientConnection connection;

    private ClientState clientState = null;

    private final Set<ClientListener> subscribers = new HashSet<>();

    /**
     * Initialises the client connection and the game client.
     *
     * @param address to connect to
     * @param port    port on the address
     * @throws IOException throws if delegated by the client connection
     */
    public GameClient(String address, int port) throws IOException {
        connection = new ClientConnection(address, port, this);
        connection.start();
    }

    /**
     * Closes the connection.
     */
    public void close() {
        connection.close();
    }

    /**
     * Sends a message to the server.
     *
     * @param message to send
     */
    public void sendMessage(String message) {
        connection.sendServerMessage(message);
    }

    /**
     * Adds a subscriber to the subscriber list.
     *
     * @param listener object that implements the ClientListener interface
     */
    public void addListener(ClientListener listener) {
        subscribers.add(listener);
    }

    /**
     * Removes a subscriber from the subscriber list.
     * This method can be used for extending the design pattern used.
     * @param listener to be removed
     */
    public void removeListener(ClientListener listener) {
        subscribers.remove(listener);
    }

    /**
     * Notifies all subscribers through the update method
     * that is implemented by the interface ClientListener.
     *
     * @param msg of the notification
     */
    public void notifySubscribers(String msg) {
        for (ClientListener listener : subscribers) {
            listener.update(msg);
        }
    }

    /**
     * Gets the current client state of the game client.
     * @return state.
     */
    public ClientState getClientState() {
        return clientState;
    }

    /**
     * Sets the current client state of the game client.
     *
     * @param state to set
     */
    public void setClientState(ClientState state) {
        clientState = state;
    }
}

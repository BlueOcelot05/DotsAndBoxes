package client;

/**
 * This interface is used for a publisher-subscriber architecture that allows the publisher to
 * notify the subscribers (clients) of the messages received by the server.
 */
public interface ClientListener {

    /**
     * Method used for server response.
     * @param msg from the server
     */
    void update(String msg);
}

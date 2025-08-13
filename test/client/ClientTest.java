package client;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import server.GameServer;

import java.io.IOException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Class that tests the client functionality.
 */
public class ClientTest implements ClientListener {
    private GameServer server;
    private String receivedMessage;
    private CountDownLatch latch;

    @BeforeEach
    void setUp() throws IOException {
        server = new GameServer(8080);
    }

    private void acceptConnections() {
        try {
            server.acceptConnections();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * This tests if the client can successfully connect to the game server.
     * This method checks
     */
    @Test
    public void testClientHandshake() throws IOException, InterruptedException {
        // start the server
        new Thread(this::acceptConnections).start();

        GameClient client = new GameClient("localhost", 8080);
        client.addListener(this);

        client.sendMessage("HELLO~hello from client");
        latch = new CountDownLatch(1);
        assertTrue(latch.await(5, TimeUnit.SECONDS));
        assertTrue(receivedMessage.contains("HELLO"));

        client.sendMessage("LOGIN~myname");
        latch = new CountDownLatch(1);
        assertTrue(latch.await(5, TimeUnit.SECONDS));
        assertEquals("LOGIN", receivedMessage);
    }

    /**
     * This method is called whenever the client receives a message from the server.
     * @param msg for the notification
     */
    @Override
    public void update(String msg) {
        this.receivedMessage = msg;
        latch.countDown();
    }
}

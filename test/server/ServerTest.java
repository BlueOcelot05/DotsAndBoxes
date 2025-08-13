package server;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.*;
import java.net.InetAddress;
import java.net.Socket;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * This class tests the whole logic for the game server.
 */
public class ServerTest {
    private GameServer server;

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
     * This tests the handshake protocol of the server works as expected.
     */
    @Test
    public void testHandShake() throws IOException {
        assertTrue(server.getPort() > 0);
        assertTrue(server.getPort() <= 65535);

        // start the server
        new Thread(this::acceptConnections).start();

        Socket socket = new Socket(InetAddress.getLocalHost(),
                server.getPort());  // connect to the server
        String s;

        // using a try-with-resources block, we ensure that reader/writer are closed afterward
        try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(
                socket.getInputStream())); PrintWriter printWriter = new PrintWriter(
                new OutputStreamWriter(socket.getOutputStream()), true)) {

            // Write a bunch of messages, that are incorrect.
            // Server should ignore them and not crash.
            printWriter.println("Hey!");
            printWriter.println("Hello?");
            printWriter.println("Oh yeah!");

            // Write HELLO
            printWriter.println("HELLO~connecting from test");

            // We should get back the valid message that we sent
            s = bufferedReader.readLine();
            assertTrue(s.contains("HELLO"));

            // Testing logging in
            printWriter.println("LOGIN~test-username");
            s = bufferedReader.readLine();
            assertEquals("LOGIN", s);

            // Close the connection.
            socket.close();
        } finally {
            // Stop the server.
            server.close();
        }
    }

    /**
     * This test ensures that multiple connections to the server are handled correctly.
     * This test also checks that the client cannot enter an already taken username.
     *
     */
    @Test
    public void testMultipleConnections() throws IOException {
        // start the server
        new Thread(this::acceptConnections).start();

        Socket socket1 = new Socket(InetAddress.getLocalHost(),
                server.getPort());  // connect to the server
        String s;

        // using a try-with-resources block, we ensure that reader/writer are closed afterward
        try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(
                socket1.getInputStream())); PrintWriter printWriter = new PrintWriter(
                new OutputStreamWriter(socket1.getOutputStream()), true)) {

            // Write HELLO
            printWriter.println("HELLO~connecting from test");

            // We should get back the valid message that we sent
            s = bufferedReader.readLine();
            assertTrue(s.contains("HELLO"));

            // Testing logging in
            printWriter.println("LOGIN~same-name");
            s = bufferedReader.readLine();
            assertEquals("LOGIN", s);

            Socket socket2 = new Socket(InetAddress.getLocalHost(), server.getPort());
            String f;

            // using a try-with-resources block, we ensure that reader/writer are closed afterward
            try (BufferedReader br = new BufferedReader(new InputStreamReader(
                    socket2.getInputStream())); PrintWriter pw = new PrintWriter(
                    new OutputStreamWriter(socket2.getOutputStream()), true)) {

                // Write HELLO
                pw.println("HELLO~connecting from test");

                // We should get back the valid message that we sent
                f = br.readLine();
                assertTrue(f.contains("HELLO"));

                // Testing username taken
                pw.println("LOGIN~same-name");
                f = br.readLine();
                assertEquals("ALREADYLOGGEDIN", f);

                // Testing new username
                pw.println("LOGIN~different-name");
                f = br.readLine();
                assertEquals("LOGIN", f);

                // Close the connection.
                socket2.close();
                socket1.close();
            }
        } finally {
            // Stop the server.
            server.close();
        }
    }

    /**
     * This tests the queue functionality of multiple players.
     * This test covers the connection of multiple players and then tries to queue them together
     * in order to start a new GameLobby.
     */
    @Test
    public void testQueueFunctionality() throws IOException {
        // start the server
        new Thread(this::acceptConnections).start();

        //Connect to server
        Socket socket1 = new Socket(InetAddress.getLocalHost(), server.getPort());
        Socket socket2 = new Socket(InetAddress.getLocalHost(), server.getPort());

        try (BufferedReader socket1Reader = new BufferedReader(new InputStreamReader(
                socket1.getInputStream())); BufferedReader socket2Reader = new BufferedReader(
                new InputStreamReader(
                        socket2.getInputStream())); PrintWriter socket1Writer = new PrintWriter(
                new OutputStreamWriter(socket1.getOutputStream()),
                true); PrintWriter socket2Writer = new PrintWriter(
                new OutputStreamWriter(socket2.getOutputStream()), true)) {

            //Handshake first player
            socket1Writer.println("HELLO~connecting from player1");
            socket1Reader.readLine();
            socket1Writer.println("LOGIN~player1");
            assertEquals("LOGIN", socket1Reader.readLine());

            //Handshake second player
            socket2Writer.println("HELLO~connecting from player2");
            socket2Reader.readLine();
            socket2Writer.println("LOGIN~player2");
            assertEquals("LOGIN", socket2Reader.readLine());

            //Players are connected successfully
            socket1Writer.println("QUEUE");
            socket2Writer.println("QUEUE");

            String player1Response = socket1Reader.readLine();
            String player2Response = socket2Reader.readLine();

            assertTrue(player1Response.contains("NEWGAME") && player2Response.contains("NEWGAME"));
            assertTrue(player1Response.contains("player1") && player1Response.contains("player2"));
            assertTrue(player2Response.contains("player1") && player2Response.contains("player2"));

            // Close the connection.
            socket2.close();
            socket1.close();
        } finally {
            // Stop the server.
            server.close();
        }
    }
}

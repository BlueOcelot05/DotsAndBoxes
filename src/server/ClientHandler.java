package server;

import networking.Protocol;

import java.util.List;

/**
 * This class servers as an intermediary between the game server
 * and the client by encapsulating a ServerConnection
 * which clearly links the communication between the server and client.
 */
public class ClientHandler {
    private final GameServer server;
    private ServerConnection connection;
    private String clientUsername = null;
    private ClientState clientState;
    private boolean handshakeEstablished = false;
    private boolean saidHello = false;
    private boolean loggedIn = false;
    private GameLobby currentGame = null;

    /**
     * Constructor that uses a server to construct the client handlers.
     *
     * @param server of the base
     */
    public ClientHandler(GameServer server) {
        this.server = server;
        server.addClient(this);
    }

    /**
     * This method is called when the client linked to this clientHandler object is disconnected.
     */
    public void handleDisconnect() {
        server.endOngoingGame(this);
        server.removeClient(this);
        System.out.println("User: " + clientUsername + " has disconnected.");
    }

    /**
     * This method is called on the client handler
     * which is linked to the client that has sent the message.
     * The message is split based on the protocol class.
     *
     * @param message to be interpreted
     */
    public void handleMessage(String message) {
        String[] parts = message.split(Protocol.SEPARATOR);
        if (parts.length == 0) {
            return;
        }

        System.out.println("Received message: " + message);

        if (!handshakeEstablished) {
            checkHandshake(parts);
            return;
        }

        //This only happens after handshake has been established
        receiveMessage(parts);
    }

    /**
     * This method is only called if the handshake has not yet been established.
     * This method checks if the received message is part of the handshake protocol,
     * containing the HELLo or LOGIN from client.
     *
     * @param parts to be checked
     */
    private void checkHandshake(String[] parts) {
        if (!saidHello) {
            receiveHello(parts);
            return;
        }

        if (!loggedIn) {
            receiveUsername(parts);
        }
    }

    /**
     * This method will check if the received message is the HELLO part of the handshaking protocol.
     * This only happens when the client first connects to the server.
     *
     * @param parts to be interpreted
     */
    private void receiveHello(String[] parts) {
        if (parts[0].equals(Protocol.HELLO)) {
            String res = Protocol.HELLO + Protocol.SEPARATOR + GameServer.SERVER_DESCRIPTION;
            sendMessage(res);
            saidHello = true;
        }
    }

    /**
     * This method is called to receive a username in the protocol format.
     * This is also part of the handshaking protocol.
     *
     * @param parts that have the username
     */
    private void receiveUsername(String[] parts) {
        if (parts[0].equals(Protocol.LOGIN)) {
            String response;
            if (!server.isValidUsername(parts[1])) {
                response = Protocol.ALREADYLOGGEDIN;
                sendMessage(response);
                return;
            }

            clientUsername = parts[1];
            response = Protocol.LOGIN;
            sendMessage(response);
            loggedIn = true;
            handshakeEstablished = true;
            clientState = ClientState.IDLE;
        }
    }

    /**
     * This method interprets the message written with the protocol.
     * This method can be called only after the handshake was established.
     *
     * @param parts to be interpreted
     */
    private void receiveMessage(String[] parts) {
        //A switch for each function of the protocol
        switch (parts[0]) {
            case Protocol.LIST -> {
                List<String> usernames = server.getAllLoggedInPlayers();
                StringBuilder response = new StringBuilder(Protocol.LIST);
                for (String username : usernames) {
                    response.append(Protocol.SEPARATOR).append(username);
                }

                sendMessage(response.toString());
            }
            case Protocol.QUEUE -> {
                if (clientState.equals(ClientState.IN_QUEUE)) {
                    clientState = ClientState.IDLE;
                    server.removePlayerFromQueue(this);
                } else if (clientState.equals(ClientState.IDLE)) {
                    clientState = ClientState.IN_QUEUE;
                    server.addPlayerToQueue(this);
                }
            }
            case Protocol.MOVE -> {
                if (!clientState.equals(ClientState.IN_GAME) || parts.length == 1) {
                    sendMessage(Protocol.ERROR);
                    return;
                }

                currentGame.doMove(parts[1], this);
            }
        }
    }

    /**
     * This method sends a message to the connection
     * with the client established through the ServerConnection.
     * @param message to be sent
     */
    public void sendMessage(String message) {
        System.out.println("Responding with: " + message);
        connection.sendClientMessage(message);
    }

    /**
     * Gets client handler username.
     *
     * @return username of client
     */
    public String getUsername() {
        return clientUsername;
    }

    /**
     * Setting the connection of the client handler.
     */
    public void setConnection(ServerConnection connection) {
        this.connection = connection;
    }

    /**
     * Returns the handshake status.
     * @return handshake status
     */
    public boolean getHandshakeStatus() {
        return handshakeEstablished;
    }

    /**
     * Sets the in game status.
     */
    public void setInGame() {
        clientState = ClientState.IN_GAME;
    }

    /**
     * Sets the current game of the player represented by the client handler.
     *
     * @param game the client is participating in
     */
    public void setCurrentGame(GameLobby game) {
        currentGame = game;
    }
}

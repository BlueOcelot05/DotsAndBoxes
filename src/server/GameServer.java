package server;

import networking.Protocol;
import networking.SocketServer;

import java.io.IOException;
import java.net.Socket;
import java.util.*;

/**
 * This class implements the abstract SocketServer class.
 * The class is meant to be run, for the server to start.
 */
public class GameServer extends SocketServer {

    public static final String SERVER_DESCRIPTION = "This is the game server for DOTS-AND-BOXES";

    public static void main(String[] args) {
        System.out.println("Provide a port number to connect start the server on: ");
        Scanner input = new Scanner(System.in);
        //Asking for a valid port
        while (true) {
            int port = input.nextInt();
            try {
                GameServer server = new GameServer(port);
                server.acceptConnections();
                break;
            } catch (IOException e) {
                System.out.println("Couldn't create server.");
                System.out.println("Give me another port number.");
            }
        }
    }

    /**
     * This constructor creates a new game server that listens on the port provided.
     *
     * @param port to listen on
     * @throws IOException in case of the ServerSocket failure, due to the port being in use
     */
    public GameServer(int port) throws IOException {
        super(port);
    }

    private final Set<ClientHandler> clientHandlers = Collections.synchronizedSet(new HashSet<>());
    private final Queue<ClientHandler> gameQueue = new LinkedList<>();
    private final Set<GameLobby> ongoingGames = Collections.synchronizedSet(new HashSet<>());

    /**
     * Returns the port on which this server is listening for connections.
     *
     * @return the port
     */
    @Override
    public int getPort() {
        return super.getPort();
    }

    /**
     * Accepts connections and starts a new thread for each connection.
     * This method will block until the server socket is closed,
     * for example by invoking closeServerSocket.
     *
     * @throws IOException if an I/O error occurs when waiting for a connection
     */
    @Override
    public void acceptConnections() throws IOException {
        System.out.println("Game server has started.");
        System.out.println("Awaiting incoming connections from players.");
        super.acceptConnections();
    }

    /**
     * Closes the server socket. This will cause the server to stop accepting new connections.
     * If called from a different thread than the one running acceptConnections,
     * then that thread will return from
     * acceptConnections.
     */
    @Override
    public void close() {
        super.close();
    }

    /**
     * Creates a new connection handler for the given socket.
     * This method also starts the connection between the server and client.
     *
     * @param socket the socket for the connection
     */
    @Override
    protected void handleConnection(Socket socket) {
        System.out.println("Got an incoming connection from " + socket.getLocalSocketAddress());
        System.out.println("Now establishing HELLO protocol handshake...");
        try {
            ClientHandler clientHandler = new ClientHandler(this);
            ServerConnection connection = new ServerConnection(socket, clientHandler);
            connection.start();
        } catch (IOException e) {
            var socketAddress = socket.getLocalSocketAddress();
            System.out.println(
                    "Error occurred when creating the client connection " + socketAddress);
        }
    }

    /**
     * Adds client to clientHandler list that keeps track of the connected clients.
     *
     * @param clientHandler to add
     */
    public synchronized void addClient(ClientHandler clientHandler) {
        clientHandlers.add(clientHandler);
    }

    /**
     * Removes a client from the client handlers list.
     *
     * @param clientHandler to remove
     */
    public synchronized void removeClient(ClientHandler clientHandler) {
        clientHandlers.remove(clientHandler);
    }

    /**
     * Adds a player to the game finding queue.
     *
     * @param player to add
     */
    public synchronized void addPlayerToQueue(ClientHandler player) {
        gameQueue.add(player);
        System.out.println("Added player " + player.getUsername() + " to queue.");
        System.out.println("Queue size: " + gameQueue.size());
        findGame();
    }

    /**
     * Removes a player from the game finding queue.
     *
     * @param player to remove
     */
    public synchronized void removePlayerFromQueue(ClientHandler player) {
        gameQueue.remove(player);
    }

    /**
     * Tries to match two players and start a new game.
     */
    private synchronized void findGame() {
        cleanUpExistingLobbies();

        if (gameQueue.size() < 2) {
            return;
        }

        System.out.println("Queue size = " + gameQueue.size() + ", trying to find a game.");

        ClientHandler player1 = gameQueue.poll();
        ClientHandler player2 = gameQueue.poll();

        //Start game and sending the protocol messages
        assert player1 != null;
        assert player2 != null;
        GameLobby gameLobby = new GameLobby(player1, player2);
        String res = Protocol.NEWGAME + Protocol.SEPARATOR;
        res += player1.getUsername() + Protocol.SEPARATOR + player2.getUsername();
        player1.sendMessage(res);
        player2.sendMessage(res);
        gameLobby.start();
        ongoingGames.add(gameLobby);
    }

    /**
     * This method removes finished game lobbies from the currently existing GameLobby collection.
     * This method is called whenever 2 clients are matched together while in queue.
     */
    private synchronized void cleanUpExistingLobbies() {
        ongoingGames.removeIf(GameLobby::hasFinished);
    }

    /**
     * Ends an ongoing game for a specific client handler.
     *
     * @param player to disconnect
     */
    public void endOngoingGame(ClientHandler player) {
        for (GameLobby lobby : ongoingGames) {
            if (lobby.hasPlayer(player)) {
                lobby.disconnect(player);
            }
        }
    }

    /**
     * This method checks if a desired username by a client is available on the server.
     *
     * @param username to be checked
     * @return the boolean value representing if the username is available or not
     */
    public synchronized boolean isValidUsername(String username) {
        for (ClientHandler clientHandler : clientHandlers) {
            if (username.equalsIgnoreCase(clientHandler.getUsername())) {
                return false;
            }
        }

        return true;
    }

    /**
     * This method returns a string containing all the players currently connected and logged in.
     *
     * @return the string
     */
    public synchronized List<String> getAllLoggedInPlayers() {
        List<String> list = new ArrayList<>();
        for (ClientHandler clientHandler : clientHandlers) {
            if (clientHandler.getHandshakeStatus()) {
                list.add(clientHandler.getUsername());
            }
        }

        return list;
    }
}

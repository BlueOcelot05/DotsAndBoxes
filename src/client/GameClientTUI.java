package client;

import game.*;
import networking.Protocol;
import server.ClientState;

import java.io.IOException;
import java.util.Random;
import java.util.Scanner;
import java.util.Set;

/**
 * This is a simple TUI for the game client. This can later be easily expanded with a stable
 * GUI through the use of other libraries such as JavaFX.
 */
public class GameClientTUI implements ClientListener {
    private String serverResponse = "";
    private DotsAndBoxesGame game;
    private GameClient client;

    public static void main(String[] args) {
        GameClientTUI tui = new GameClientTUI();
        tui.runTUI();
    }

    /**
     * This method runs the client TUI and starts the whole connection process.
     */
    public void runTUI() {
        Scanner input = new Scanner(System.in);
        while(true){
            System.out.println(UIColors.BLUE + "Provide the address to connect to:" + UIColors.RESET);
            String address = input.nextLine();
            System.out.println(UIColors.BLUE + "Provide the port to connect to:" + UIColors.RESET);
            int port = input.nextInt();
            client = initializeClient(address, port);
            if (client != null) {
               break;
            }
            else{
                System.out.println(UIColors.RED + "Could not connect." + UIColors.RESET);
            }
        }

        client.setClientState(ClientState.NOT_LOGGED);
        performHandshake(client);
        enterUsername(client);
        System.out.println(UIColors.GREEN + "Successfully connected." + UIColors.RESET);
        client.setClientState(ClientState.IDLE);

        // The client is successfully logged and is ready to queue
        String choice;
        do {
            displayMenu(client.getClientState());
            choice = input.nextLine();
            if(client.getClientState().equals(ClientState.IN_GAME)){
                handleGameInput(choice);
            }
            else{
                handleUserChoice(choice);
            }
        } while (!choice.equals("QUIT"));

        client.close();
    }

    /**
     * This method handles game input, once the client has been detected as being "IN GAME".
     * @param move to translate the input to
     */
    private void handleGameInput(String move) {
        chooseMove(client, Protocol.MOVE + Protocol.SEPARATOR + move);
    }

    /**
     * This handles the user choice during the IDLE state and QUEUE state.
     * @param choice made
     */
    private void handleUserChoice(String choice) {
        switch (choice) {
            case "1" -> handleQueuing();
            case "2" -> listPlayers(client);
        }
    }

    /**
     * Handles the queue and dequeue functionality.
     */
    private void handleQueuing() {
        switch (client.getClientState()) {
            case IDLE -> {
                client.setClientState(ClientState.IN_QUEUE);
                joinQueue(client, true);
            }
            case IN_QUEUE -> {
                client.setClientState(ClientState.IDLE);
                joinQueue(client, false);
            }
        }
    }

    /**
     * Displays a menu based on the current client state.
     * The menu differs on the current state of the client.
     * @param currentState enum
     */
    private void displayMenu(ClientState currentState) {
        switch (currentState) {
            case IDLE -> {
                System.out.println(UIColors.BLUE + "Main Menu" + UIColors.RESET);
                System.out.println("Type 1 to queue for a game.");
                System.out.println("Type 2 to list all the players on the server.");
                System.out.println("Type QUIT to quit the game.");
            }
            case IN_QUEUE -> {
                System.out.println(UIColors.BLUE + "InQueue Menu" + UIColors.RESET);
                System.out.println("Type 1 to dequeue for a game.");
                System.out.println("Type 2 to list all the players on the server.");
                System.out.println("Type QUIT to quit the game.");
            }
        }
    }

    /**
     * Initialises the client based on a specific address and port.
     * @param address to connect to
     * @param port to connect to
     * @return the GameClient object created
     */
    private GameClient initializeClient(String address, int port) {
        try {
            GameClient client = new GameClient(address, port);
            client.addListener(this);
            return client;
        } catch (IOException e) {
            System.out.println("The server is not running.");
            return null;
        }
    }

    /**
     * Performs the HELLO protocol handshake.
     * @param client that is connected
     */
    private void performHandshake(GameClient client) {
        String hello = Protocol.HELLO + Protocol.SEPARATOR + "from intellij";
        client.sendMessage(hello);
        waitForServerResponse(Protocol.HELLO, false);
    }

    /**
     * Finishes the handshake by sending a username to the server.
     * @param client that is connected
     */
    private void enterUsername(GameClient client) {
        Scanner input = new Scanner(System.in);
        while (!serverResponse.equals("LOGIN")) {
            System.out.println("Choose a username to connect to the server:");
            String username = input.nextLine();
            client.sendMessage(Protocol.LOGIN + Protocol.SEPARATOR + username);
            waitForAnyResponse();
            if(serverResponse.contains(Protocol.ALREADYLOGGEDIN)){
                System.out.println("Username is already in use.");
            }
        }
    }

    /**
     * Joins a queue by sending a request to the server using the specific Protocol.
     * @param client that is connected
     * @param joinQueue true if joining the queue or false if exiting the queue
     */
    private void joinQueue(GameClient client, boolean joinQueue) {
        if(joinQueue){
            System.out.println("You joined the queue.");
            System.out.println("Searching for players to start a new game...");
        }
        else{
            System.out.println("You left the queue.");
        }

        client.sendMessage(Protocol.QUEUE);
    }

    /**
     * Sends a list request to the server to retrieve all the currently connected players.
     * @param client that is connected
     */
    private void listPlayers(GameClient client) {
        client.sendMessage(Protocol.LIST);
        waitForServerResponse(Protocol.LIST, false);
        String[] parts = serverResponse.split(Protocol.SEPARATOR);
        System.out.println(UIColors.GREEN + "The players connected to the server are:" + UIColors.RESET);
        for(int i = 1; i < parts.length;i++) {
            System.out.println(i + ". " + parts[i]);
        }
    }

    /**
     * Sends the chosen move to the server using the MOVE protocol.
     * @param client that is connected
     * @param message representing the move to make on the server
     */
    private void chooseMove(GameClient client, String message) {
        client.sendMessage(message);
        waitForAnyResponse();
        if (serverResponse.equals(Protocol.ERROR)) {
            System.out.println(UIColors.RED + "Invalid move/not your turn try again." + UIColors.RESET);
        }
    }

    /**
     * This method blocks the thread until the expected message is received from the server.
     * @param expectedResponse the message to be waited from the server
     * @param exactMatching equals or contains the word
     */
    private void waitForServerResponse(String expectedResponse, boolean exactMatching) {
        synchronized (this) {
            if(exactMatching){
                while (!serverResponse.equals(expectedResponse)) {
                    try {
                        wait();
                    } catch (InterruptedException e) {
                        System.out.println("Error while waiting for server response.");
                    }
                }
            }
            else{
                while (!serverResponse.contains(expectedResponse)) {
                    try {
                        wait();
                    } catch (InterruptedException e) {
                        System.out.println("Error while waiting for server response.");
                    }
                }
            }
        }
    }

    /**
     * This method will block the current thread until any message is received from the server.
     */
    private void waitForAnyResponse() {
        synchronized (this) {
            try {
                wait();
            } catch (InterruptedException e) {
                System.out.println("Error while waiting for server response.");
            }
        }
    }

    /**
     * This method is called whenever a message is received from the server.
     * @param msg for the notification
     */
    @Override
    public void update(String msg) {
        synchronized (this) {
            serverResponse = msg;
            this.notifyAll();
        }

        if(client.getClientState().equals(ClientState.IN_GAME) && msg.contains(Protocol.MOVE)) {
            updateGame();
        }

        if(client.getClientState().equals(ClientState.IN_QUEUE) && msg.contains(Protocol.NEWGAME)){
            startGame();
        }

        if(client.getClientState().equals(ClientState.IN_GAME) && msg.contains(Protocol.GAMEOVER)){
            endGame();
        }
    }

    /**
     * This method starts a new dots and boxes game based on the current serverResponse.
     */
    private void startGame() {
        client.setClientState(ClientState.IN_GAME);
        game = new DotsAndBoxesGame();
        String[] parts = serverResponse.split(Protocol.SEPARATOR);
        HumanPlayer gamePlayer1 = new HumanPlayer(parts[1], Color.Red);
        HumanPlayer gamePlayer2 = new HumanPlayer(parts[2], Color.Blue);

        System.out.println(UIColors.GREEN + "Found a match between: " + parts[1] + " and " + parts[2] + UIColors.RESET);
        System.out.println("Starting a dots and boxes game.");

        game.setPlayer1(gamePlayer1);
        game.setPlayer2(gamePlayer2);

        System.out.println(game);
        System.out.println("Choose a number from 0" + " to " + (game.getBoardEdges()-1) + " representing an edge to color.");
        Set<DotsAndBoxesMove> moves = game.getValidMoves();
        int randomIndex = new Random().nextInt(moves.size());
        DotsAndBoxesMove move = moves.toArray(new DotsAndBoxesMove[0])[randomIndex];
        System.out.println("Example valid move:\n" + move);
    }

    /**
     * This method updates the game board with the move received in the serverResponse.
     */
    private void updateGame() {
        String[] parts = serverResponse.split(Protocol.SEPARATOR);
        serverResponse = "";
        System.out.println("Updating the game with move" + parts[1]);
        int move = Integer.parseInt(parts[1]);
        game.doMove(new DotsAndBoxesMove(move));
        System.out.println(game);
        System.out.println("Choose a number from 0" + " to " + (game.getBoardEdges()-1) + " representing an edge to color.");
        Set<DotsAndBoxesMove> moves = game.getValidMoves();
        int randomIndex = new Random().nextInt(moves.size());
        DotsAndBoxesMove move2 = moves.toArray(new DotsAndBoxesMove[0])[randomIndex];
        System.out.println("Example valid move:\n" + move2);
    }

    /**
     * This method is called whenever the client receives a GAME OVER message from the server.
     */
    private void endGame() {
        client.setClientState(ClientState.IDLE);
        game = null;
        String[] parts = serverResponse.split(Protocol.SEPARATOR);
        if(parts.length == 2) {
            //Draw
            System.out.println("The game ended in a draw.");
        }
        else {
            if(parts[1].equals(Protocol.DISCONNECT)) {
                System.out.println("The game has ended because " + parts[2] + " has disconnected.");
            }
            else{
                System.out.println("The game has ended. " + parts[2] + " has won!");
            }
        }

        displayMenu(client.getClientState());
    }
}

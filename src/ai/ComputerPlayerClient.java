package ai;

import client.ClientListener;
import client.GameClient;
import client.UIColors;
import game.*;
import networking.Protocol;
import server.ClientState;

import java.io.IOException;
import java.util.Scanner;

/**
 * This is the main TUI for running the ComputerPlayerClient.
 * This class automatically connects and queues up for a dots and boxes game.
 */
public class ComputerPlayerClient implements ClientListener {
    private GameClient client;
    private String serverResponse = "";
    private DotsAndBoxesGame game;
    private ComputerPlayer computerPlayer;
    private String computerUsername = "";
    private boolean isComputerTurn;

    public static void main(String[] args) {
        ComputerPlayerClient ai = new ComputerPlayerClient();
        ai.runAI();
    }

    public void runAI() {
        Scanner input = new Scanner(System.in);
        while (true) {
            System.out.println(UIColors.BLUE + "Provide the address to connect to:" + UIColors.RESET);
            String address = input.nextLine();
            System.out.println(UIColors.BLUE + "Provide the port to connect to:" + UIColors.RESET);
            int port = input.nextInt();
            client = initializeClient(address, port);
            if (client != null) {
                break;
            } else {
                System.out.println(UIColors.RED + "Could not connect." + UIColors.RESET);
            }
        }
        client.setClientState(ClientState.NOT_LOGGED);
        performHandshake(client);
        enterUsername(client);
        client.setClientState(ClientState.IDLE);
        chooseDifficulty();
        client.sendMessage(Protocol.QUEUE);
        client.setClientState(ClientState.IN_QUEUE);
        waitForServerResponse(Protocol.NEWGAME, false);
        startGame();
        while (!game.isGameover()) {
            System.out.println(game);
            AbstractPlayer player = (AbstractPlayer) game.getTurn();
            if (player instanceof ComputerPlayer && player == computerPlayer) {
                Move move = player.determineMove(game);
                System.out.println("AI Chose move " + move);
                client.sendMessage(Protocol.MOVE + Protocol.SEPARATOR + ((DotsAndBoxesMove) move).getIndex());
            }
            waitForServerResponse(Protocol.MOVE, false);
            updateGame();
        }
        waitForAnyResponse();
        endGame();
        client.close();
    }

    /**
     * This method is used to choose the desired difficulty of the computer player.
     * The ComputerPlayer object is also created here.
     */
    private void chooseDifficulty() {
        System.out.println("Please choose a difficulty for the computer player.");
        System.out.println("Choose 1 is for easy");
        System.out.println("Choose 2 is for hard");
        Scanner input = new Scanner(System.in);
        while (true) {
            String choice = input.nextLine();
            if (choice.equals("1")) {
                computerPlayer = new ComputerPlayer(new EasyStrategy());
                System.out.println("Chosen easy difficulty.");
                break;
            } else if (choice.equals("2")) {
                computerPlayer = new ComputerPlayer(new HardStrategy());
                System.out.println("Chosen hard difficulty.");
                break;
            }
        }
    }

    /**
     * This method connects the computer player client to the server
     *
     * @param address to connect to
     * @param port    to connect to
     * @return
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
     * This method performs the request HELLO protocol handshake automatically.
     *
     * @param client to send the message from
     */
    private void performHandshake(GameClient client) {
        String hello = Protocol.HELLO + Protocol.SEPARATOR + "from ai client";
        client.sendMessage(hello);
        waitForServerResponse(Protocol.HELLO, false);
    }

    /**
     * This method allows the computer player to have a name on the server.
     *
     * @param client to send the username from
     */
    private void enterUsername(GameClient client) {
        Scanner input = new Scanner(System.in);
        while (!serverResponse.equals("LOGIN")) {
            System.out.println("Choose a username to connect to the server:");
            String username = input.nextLine();
            client.sendMessage(Protocol.LOGIN + Protocol.SEPARATOR + username);
            computerUsername = username;
            waitForAnyResponse();
            if (serverResponse.contains(Protocol.ALREADYLOGGEDIN)) {
                System.out.println("Username is already in use.");
            }
        }
    }

    /**
     * This method blocks the thread until the expected message is received from the server.
     *
     * @param expectedResponse the message to be waited from the server
     * @param exactMatching    equals or contains the word
     */
    private void waitForServerResponse(String expectedResponse, boolean exactMatching) {
        synchronized (this) {
            if (exactMatching) {
                while (!serverResponse.equals(expectedResponse)) {
                    try {
                        wait();
                    } catch (InterruptedException e) {
                        System.out.println("Error while waiting for server response.");
                    }
                }
            } else {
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
     *
     * @param msg for the notification
     */
    @Override
    public void update(String msg) {
        synchronized (this) {
            serverResponse = msg;
            this.notifyAll();
        }
    }

    /**
     * This method is called whenever a NEW GAME response from the server has been received.
     * This method automatically sets up the 2 players in a game and creates a new DotsAndBoxesGame.
     * This method also takes care of assigning the appropriate colors to the players.
     */
    private void startGame() {
        client.setClientState(ClientState.IN_GAME);
        game = new DotsAndBoxesGame();
        String[] parts = serverResponse.split(Protocol.SEPARATOR);
        HumanPlayer otherPlayer;
        if (parts[1].equals(computerUsername)) {
            computerPlayer.setColor(Color.Red);
            otherPlayer = new HumanPlayer(parts[2], Color.Blue);
            game.setPlayer1(computerPlayer);
            game.setPlayer2(otherPlayer);
            isComputerTurn = true;
        } else {
            otherPlayer = new HumanPlayer(parts[1], Color.Red);
            game.setPlayer1(otherPlayer);
            computerPlayer.setColor(Color.Blue);
            game.setPlayer2(computerPlayer);
            isComputerTurn = false;
        }

        System.out.println("Found a match between: " + parts[1] + " and " + parts[2]);
        System.out.println("Starting a dots and boxes game.");
    }

    /**
     * This method is called whenever a MOVE response is received from the server.
     */
    private void updateGame() {
        String[] parts = serverResponse.split(Protocol.SEPARATOR);
        serverResponse = "";
        System.out.println("Updating the game with move " + parts[1]);
        int move = Integer.parseInt(parts[1]);
        game.doMove(new DotsAndBoxesMove(move));
        System.out.println(game);
    }

    /**
     * This method is called whenever a GAME OVER response is received from the server.
     */
    private void endGame() {
        client.setClientState(ClientState.IDLE);
        game = null;
        String[] parts = serverResponse.split(Protocol.SEPARATOR);
        if (parts.length == 2) {
            //Draw
            System.out.println("The game ended in a draw.");
        } else {
            if (parts[1].equals(Protocol.DISCONNECT)) {
                System.out.println("The game has ended because " + parts[2] + " has disconnected.");
            } else {
                System.out.println("The game has ended. " + parts[2] + " has won!");
            }
        }
    }
}

package server;

import game.*;
import networking.Protocol;

/**
 * This is the GameLobby of the dots and boxes game. The game is played player vs player.
 */
public class GameLobby {
    private final ClientHandler player1;
    private final ClientHandler player2;

    private final Player gamePlayer1;
    private final Player gamePlayer2;

    private DotsAndBoxesGame game;
    private boolean hasFinished = false;

    /**
     * Initialises the game lobby with the two provided players.
     */
    public GameLobby(ClientHandler player1, ClientHandler player2) {
        this.player1 = player1;
        this.player2 = player2;

        this.gamePlayer1 = new HumanPlayer(player1.getUsername(), Color.Red);
        this.gamePlayer2 = new HumanPlayer(player2.getUsername(), Color.Blue);
    }

    /**
     * This method starts the game.
     */
    public void start() {
        game = new DotsAndBoxesGame();
        player1.setInGame();
        player2.setInGame();
        player1.setCurrentGame(this);
        player2.setCurrentGame(this);

        game.setPlayer1(gamePlayer1);
        game.setPlayer2(gamePlayer2);
        var userOne = player1.getUsername();
        var userTwo = player2.getUsername();
        System.out.println(
                "Game has started between player1: " + userOne + " and player2: " + userTwo);
    }

    /**
     * This method checks a valid move.
     *
     * @param move to check
     * @return true if the move is valid or false if the move is not valid
     */
    private boolean checkMove(String move) {
        try {
            int m = Integer.parseInt(move);
            if (m < 0 || m > 59) {
                return false;
            }

            return game.isValidMove(new DotsAndBoxesMove(m));
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * This method checks if the move is a valid move and also updates the server-side game.
     * If the move is valid then the move is forwarded to the other players.
     * This method also checks if the game is over after a move is made.
     *
     * @param move to do on the server side
     */
    public void doMove(String move, ClientHandler sender) {
        if (!hasTurn(sender)) {
            sendToClientHandler(sender);
            return;
        }

        boolean isValid = checkMove(move);
        if (isValid) {
            int m = Integer.parseInt(move);
            System.out.println("Before MOVE");
            System.out.println(game);
            game.doMove(new DotsAndBoxesMove(m));
            System.out.println("After MOVE");
            System.out.println(game);
            sendToAllPlayers(Protocol.MOVE + Protocol.SEPARATOR + move);
        } else {
            sendToCurrentPlayer();
        }

        //Checking if the game has finished after a move has been done
        if (game.isGameover()) {
            Player winner = game.getWinner();

            hasFinished = true;

            if (winner != null) {
                System.out.println(winner + " has won the game!");
                var valueOne = Protocol.GAMEOVER + Protocol.SEPARATOR + Protocol.VICTORY;
                String sendMessage = valueOne + Protocol.SEPARATOR + (gamePlayer1.equals(winner) ?
                        player1.getUsername() : player2.getUsername());
                sendToAllPlayers(sendMessage);
            } else {
                System.out.println("The game ended in a draw.");
                sendToAllPlayers(Protocol.GAMEOVER + Protocol.SEPARATOR + Protocol.DRAW);
            }
        }
    }

    /**
     * Checks if the sender of the move request is the actual player in the turn.
     */
    private boolean hasTurn(ClientHandler sender) {
        if (sender.equals(player1)) {
            return game.getTurn().equals(gamePlayer1);
        } else {
            return game.getTurn().equals(gamePlayer2);
        }
    }

    /**
     * Sends the same message to both players participating in the game.
     *
     * @param message to send
     */
    private void sendToAllPlayers(String message) {
        player1.sendMessage(message);
        player2.sendMessage(message);
    }

    /**
     * This method sends a response message to the current player playing a move in the game.
     */
    private void sendToCurrentPlayer() {
        if (game.getTurn().equals(gamePlayer1)) {
            player1.sendMessage(Protocol.ERROR);
        } else {
            player2.sendMessage(Protocol.ERROR);
        }
    }

    /**
     * Sends a message to a specific client handler that is in this game lobby.
     *
     * @param client to send the message to
     */
    private void sendToClientHandler(ClientHandler client) {
        client.sendMessage(Protocol.ERROR);
    }

    /**
     * Gets the current state of the game.
     *
     * @return true if the game has finished or false otherwise.
     */
    public boolean hasFinished() {
        return hasFinished;
    }

    /**
     * Checks if a specific client handler is present in this game lobby.
     *
     * @param handler to search for
     * @return true if the client handler is present in this game lobby
     */
    public boolean hasPlayer(ClientHandler handler) {
        if (handler == player1) {
            return true;
        }

        return handler == player2;
    }

    /**
     * This is called whenever a client handler is disconnected.
     * This method sends the game over message to all the clients connected to the game-lobby.
     *
     * @param player that has disconnected.
     */
    public void disconnect(ClientHandler player) {
        if (hasFinished) {
            return;
        }

        hasFinished = true;
        String message = Protocol.GAMEOVER + Protocol.SEPARATOR;
        message += Protocol.DISCONNECT + Protocol.SEPARATOR + player.getUsername();
        sendToAllPlayers(message);
    }
}

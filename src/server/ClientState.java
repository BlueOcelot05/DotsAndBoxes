package server;

/**
 * Enum representing the current client state on the server-side.
 */
public enum ClientState {
    //Initial state before handshake
    NOT_LOGGED, //Initial state after handshake
    IDLE, IN_QUEUE, IN_GAME,
}

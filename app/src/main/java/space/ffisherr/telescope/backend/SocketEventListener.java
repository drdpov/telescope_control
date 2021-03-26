package space.ffisherr.telescope.backend;

public interface SocketEventListener {

    void unableOpenSocket();

    void socketOpened();

    void socketClosed();

    void receivedMessage(String message);

    void errorOccured(String status, String errorMessage);

}

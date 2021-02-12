package space.ffisherr.telescope.backend;

public interface SocketEventListener {

    void unableOpenSocket();

    void socketOpened();

    void errorOccured(String status, String errorMessage);

}

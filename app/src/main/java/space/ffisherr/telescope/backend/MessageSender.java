package space.ffisherr.telescope.backend;

import android.os.AsyncTask;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;

public class MessageSender extends AsyncTask<String, Void, Void> {

    private final SocketEventListener listener;
    String host;
    Integer port;
    Socket socket;
    PrintWriter writer;

    public MessageSender(SocketEventListener listener, String host, Integer port) {
        this.listener = listener;
        this.host = host;
        this.port = port;
    }

    protected Void doInBackground(String... args) {
        final String message = args[0];
        try {
            socket = new Socket(host, port);
            writer = new PrintWriter(socket.getOutputStream());
            writer.write(message);
            writer.flush();
            writer.close();
            socket.close();
        } catch (IOException e) {
//            listener.errorOccured(e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
}

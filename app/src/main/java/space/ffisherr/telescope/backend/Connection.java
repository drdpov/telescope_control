package space.ffisherr.telescope.backend;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;

public class Connection {

    private String host;
    private int port;
    private SocketEventListener eventListener;

    Socket socket;
    PrintWriter writer;

    public Connection(String host, int port, SocketEventListener listener) {
        this.host = host;
        this.port = port;
        this.eventListener = listener;
    }

    // Метод открытия сокета
    public void openConnection() {
        closeConnection();
        try {
            socket = new Socket(host, port);                    // Создание сокета с параметрами хоста и порта
            writer = new PrintWriter(socket.getOutputStream()); // Перехват выходного потока данных в стандартный обработчик
            eventListener.socketOpened();
        } catch (IOException e) {
            eventListener.unableOpenSocket();
        }
    }

    // Метод закрытия сокета
    public void closeConnection() {
        if (socket != null && !socket.isClosed()) {
            try {
                writer.close();
                socket.close();
            } catch (IOException e) {
                eventListener.errorOccured("Ошибка", "Невозможно закрыть сокет:" + e.getMessage());
            } finally {
                socket = null;
                writer = null;
            }
        }
        writer = null;
        socket = null;
    }

    public void sendMessage(String message) {
        try {
            writer.write(message); // Запись в выходной буфер
            writer.flush(); // Отправка
        } catch (Exception ex) {
            eventListener.errorOccured("Ошибка при отправке сообщения", ex.getMessage());
        }
    }

    @Override
    public void finalize() throws Throwable {
        super.finalize();
        closeConnection();
    }

}

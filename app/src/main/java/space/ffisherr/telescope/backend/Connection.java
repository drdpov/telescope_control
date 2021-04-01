package space.ffisherr.telescope.backend;

import android.os.Handler;
import android.util.Log;

import java.io.BufferedReader;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class Connection {

    private final String host;
    private final int port;
    private final SocketEventListener eventListener;

    Socket socket;
    PrintWriter writer;
    BufferedReader in;
    InputStream is;
    private static long TIME = 1000;


    public Connection(String host, int port, SocketEventListener listener) {
        this.host = host;
        this.port = port;
        this.eventListener = listener;
    }

    private Handler handler = new Handler();

    // Define the code block to be executed
    private final Runnable runnable = new Runnable() {
        @Override
        public void run() {
            // Insert custom code here
//            System.out.println("Зашли в чтение");
            try {
                DataInputStream dIn = new DataInputStream(socket.getInputStream());
//                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
//                String line = in.readLine();
                final int avaliable = dIn.available();
//                System.out.println("Доступно для чтения: " + avaliable);
                final byte[] bytes = new byte[avaliable];
                if (avaliable > 0) {
                    int cnt = 0;
                    while (cnt < avaliable && dIn.available() > 0) {
                        final byte b = dIn.readByte();
                        bytes[cnt] = b;
                        cnt++;
                    }
//                    System.out.println("Прочитано: " + new String(bytes, StandardCharsets.UTF_8));
                    eventListener.receivedMessage(new String(bytes, StandardCharsets.UTF_8)); //here you process you line result
                }
            } catch (Exception ex) {
                System.err.println("Ошибка при чтении данных: " + ex.getMessage());
            }
            // Repeat every 2 seconds
            handler.postDelayed(runnable, 2000);
        }
    };

    // Метод открытия сокета
    public void openConnection() {
        closeConnection();
        try {
            socket = new Socket(host, port);                    // Создание сокета с параметрами хоста и порта
            writer = new PrintWriter(socket.getOutputStream()); // Перехват выходного потока данных в стандартный обработчик
            eventListener.socketOpened();
            handler.post(runnable);
        } catch (IOException e) {
            eventListener.unableOpenSocket();
        }
    }

    // Метод закрытия сокета
    public void closeConnection() {
        handler.removeCallbacks(runnable);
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

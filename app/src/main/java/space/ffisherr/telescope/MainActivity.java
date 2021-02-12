package space.ffisherr.telescope;

import android.os.StrictMode;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;

import java.io.PrintWriter;
import java.net.Socket;

import static space.ffisherr.telescope.backend.MessageUtil.createMessage;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    private static final String HOST = "192.168.43.47";//"192.168.7.111";
    private static final Integer PORT = 2200;
    private Button leftBtn;
    private Button rightBtn;
    private Button upBtn;
    private Button downBtn;
    private Button startStopButton;
    private EditText editParameter;
    private TextView statusField;
    private TextView errorField;
    private Boolean isWorkReady = false;

    Socket socket;
    PrintWriter writer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        checkStrictMode();
        setContentView(R.layout.activity_main);
        initButtons();
        errorField = findViewById(R.id.errorField);
        editParameter = findViewById(R.id.editParameter);
        statusField = findViewById(R.id.statusField);
        isWorkReady = manageStart();
    }

    private boolean manageStart() {
        boolean isSocketCreated = createSocket();
        if (isSocketCreated) {
            sendStart();
            statusField.setText(R.string.ready_status);
        }
        return isSocketCreated;
    }

    private void checkStrictMode() {
        int SDK_INT = android.os.Build.VERSION.SDK_INT;
        if (SDK_INT > 8) {
            StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder()
                    .permitAll().build();
            StrictMode.setThreadPolicy(policy);
        }
    }

    private boolean createSocket() {
        boolean isSocketCreated = false;
        try {
            socket = new Socket(HOST, PORT);    // Создание сокета с параметрами хоста и порта
            writer = new PrintWriter(socket.getOutputStream()); // Перехват выходного потока данных в стандартный обработчик
            isSocketCreated = true;
        } catch (Exception ex) {
            errorOccured("Ошибка при создании сокета", ex.getMessage());
            ex.printStackTrace();
        }
        return isSocketCreated;
    }

    @Override
    protected void onResume() {
        super.onResume();
        sendStart();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        sendStop();
    }

    private void initButtons() {
        rightBtn = findViewById(R.id.rightButton);
        leftBtn = findViewById(R.id.leftButton);
        upBtn = findViewById(R.id.upButton);
        downBtn = findViewById(R.id.downButton);
        startStopButton = findViewById(R.id.startStopButton);
        setBtnListeners();
    }

    private void setBtnListeners() {
        leftBtn.setOnClickListener(this);
        rightBtn.setOnClickListener(this);
        upBtn.setOnClickListener(this);
        downBtn.setOnClickListener(this);
        startStopButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onStartStopClick();
            }
        });
    }

    private void onStartStopClick() {
        if (startStopButton.getText().equals("Стоп")) {
            statusField.setText("STOP");
            sendStop();
            startStopButton.setText("Старт");
        } else {
            statusField.setText("START");
            final boolean isStarted = manageStart();
            if (isStarted) {
                startStopButton.setText("Стоп");
            } else {
                errorOccured("Ошибка", "Невозможно установить подключение");
            }
        }
    }

    @Override
    public void onClick(View v) {
        if (!isWorkReady && v.getId() != R.id.startStopButton && !startStopButton.getText().equals("Старт")) {
            errorOccured("Ошибка", "Команда не выполнена из-за отсутствия подключения по сети");
            return;
        }
        String parameter = editParameter.getText().toString();
        parameter = parameter.isEmpty() ? "1800" : parameter;
        switch (v.getId()) {
            case R.id.upButton:
                statusField.setText("UP");
                send(createMessage("U", parameter));
                break;
            case R.id.downButton:
                statusField.setText("DOWN");
                send(createMessage("D", parameter));
                break;
            case R.id.leftButton:
                statusField.setText("LEFT");
                send(createMessage("L", parameter));
                break;
            case R.id.rightButton:
                statusField.setText("RIGHT");
                send(createMessage("R", parameter));
                break;
            default:
                statusField.setText("Unknown command");
        }
    }

    private void send(String message) {
        try {
            writer.write(message); // Запись в выходной буфер
            writer.flush(); // Отправка
        } catch (Exception ex) {
            errorOccured("Ошибка при отправке сообщения", ex.getMessage());
        }
    }


    public void errorOccured(String status, String errorMessage) {
        statusField.setText(status);
        errorField.setText(errorMessage);
    }

    private void sendStart() {
        send(createMessage("WAA0001"));
    }

    private void sendStop() {
        send(createMessage("T"));
        stopSocket();
    }

    private void stopSocket() {
        try {
            writer.close(); // Закрываем поток
            socket.close(); // Закрываем сокет
        } catch (Exception ex) {
            statusField.setText("Произошли ошибка при закрытии сокета: {}" + ex.getMessage());
        }
    }
}

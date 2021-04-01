package space.ffisherr.telescope;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.StrictMode;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import androidx.appcompat.widget.AppCompatRadioButton;
import androidx.appcompat.widget.Toolbar;
import androidx.preference.PreferenceManager;
import space.ffisherr.telescope.backend.Connection;
import space.ffisherr.telescope.backend.SocketEventListener;

import static space.ffisherr.telescope.backend.MessageUtil.createMessage;

public class MainActivity extends AppCompatActivity implements View.OnClickListener, SocketEventListener {

    private AppCompatRadioButton slowSpeed, commonSpeed, highSpeed, highestSpeed;
    private ImageButton leftBtn;
    private ImageButton rightBtn;
    private ImageButton upBtn;
    private ImageButton downBtn;
    private Button stopButton;
    private TextView statusField;
    private TextView errorField;
    private Connection connection = null;
    private SharedPreferences settings;
    private String host;
    private String port;
    private String sPwd;
    private String speed = "1200";
    private TextView azimuthTextView, zenithAngleTextView, u1TextView, u2TextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        checkStrictMode();
        setContentView(R.layout.activity_main);
        initButtons();
        disableMotionButtons();
        errorField = findViewById(R.id.errorField);
        statusField = findViewById(R.id.statusField);
        slowSpeed = findViewById(R.id.slow_speed);
        commonSpeed = findViewById(R.id.common_speed);
        highSpeed = findViewById(R.id.high_speed);
        highestSpeed = findViewById(R.id.highest_speed);
        azimuthTextView = findViewById(R.id.azimuthTextView);
        zenithAngleTextView = findViewById(R.id.zenithAngleTextView);
        u1TextView = findViewById(R.id.u1TextView);
        u2TextView = findViewById(R.id.u2TextView);

        final Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        settings = PreferenceManager.getDefaultSharedPreferences(this);
        setServerSettings();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.settings_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if(item.getItemId() == R.id.action_settings) {
            destroySocket();
            Intent intent = new Intent(this, SettingsActivity.class);
            startActivity(intent);
        }
        return true;
    }

    public void onSpeedSwitchClick(View view) {
        final boolean isSelected = ((AppCompatRadioButton) view).isChecked();
        switch (view.getId()) {
            case R.id.slow_speed:
                if (isSelected) {
                    speed = "800";
                    slowSpeed.setTextColor(Color.WHITE);
                    commonSpeed.setTextColor(Color.RED);
                    highSpeed.setTextColor(Color.RED);
                    highestSpeed.setTextColor(Color.RED);
                }
                break;
            case R.id.common_speed:
                if (isSelected) {
                    speed = "1600";
                    slowSpeed.setTextColor(Color.RED);
                    commonSpeed.setTextColor(Color.WHITE);
                    highSpeed.setTextColor(Color.RED);
                    highestSpeed.setTextColor(Color.RED);
                }
                break;
            case R.id.high_speed:
                if (isSelected) {
                    speed = "2500";
                    slowSpeed.setTextColor(Color.RED);
                    commonSpeed.setTextColor(Color.RED);
                    highSpeed.setTextColor(Color.WHITE);
                    highestSpeed.setTextColor(Color.RED);
                }
                break;
            case R.id.highest_speed:
                if (isSelected) {
                    speed = "3000";
                    slowSpeed.setTextColor(Color.RED);
                    commonSpeed.setTextColor(Color.RED);
                    highSpeed.setTextColor(Color.RED);
                    highestSpeed.setTextColor(Color.WHITE);
                }
                break;
        }
    }

    private void checkStrictMode() {
        int SDK_INT = android.os.Build.VERSION.SDK_INT;
        if (SDK_INT > 8) {
            StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder()
                    .permitAll().build();
            StrictMode.setThreadPolicy(policy);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        startConnection();
    }

    @Override
    protected void onPause() {
        super.onPause();
        sendStop();
    }

    @Override
    protected void onStop() {
        super.onStop();
        sendStop();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        destroySocket();
    }

    private void initButtons() {
        rightBtn = findViewById(R.id.rightButton);
        leftBtn = findViewById(R.id.leftButton);
        upBtn = findViewById(R.id.upButton);
        downBtn = findViewById(R.id.downButton);
        stopButton = findViewById(R.id.stopButton);
        setBtnListeners();
    }

    private void setBtnListeners() {
        leftBtn.setOnClickListener(this);
        rightBtn.setOnClickListener(this);
        upBtn.setOnClickListener(this);
        downBtn.setOnClickListener(this);
        stopButton.setOnClickListener(v -> onStartStopClick());
    }

    private void onStartStopClick() {
        onStopClick();
    }

    private void startConnection() {
        setServerSettings();
        int iPort = Integer.parseUnsignedInt(port);
        connection = new Connection(host, iPort, this);
        new Thread(() -> {
            try {
                connection.openConnection();
                runOnUiThread(() -> {
                    enableMotionButtons();
                    statusField.setText("STOP");
                    stopButton.setText("Стоп");
                });
                sendStart();
                System.out.println("Соединение установлено");
            } catch (Exception e) {
                System.out.println("Ошибка установления соединения");
                runOnUiThread(() -> statusField.setText("Невозможно установить соединение с сервером"));
                e.printStackTrace();
                connection = null;
            }
        }).start();
    }

    private void onStopClick() {
        statusField.setText("STOP");
        sendStop();
    }

    private void destroySocket() {
        sendStop();
        if (connection != null) {
            connection.closeConnection();
        }
        disableMotionButtons();
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.upButton:
                statusField.setText("UP");
                send(createMessage("U", speed));
                break;
            case R.id.downButton:
                statusField.setText("DOWN");
                send(createMessage("D", speed));
                break;
            case R.id.leftButton:
                statusField.setText("LEFT");
                send(createMessage("L", speed));
                break;
            case R.id.rightButton:
                statusField.setText("RIGHT");
                send(createMessage("R", speed));
                break;
            default:
                statusField.setText("Unknown command");
        }
    }

    @Override
    public void unableOpenSocket() {
        disableMotionButtons();
    }

    @Override
    public void socketOpened() {
        runOnUiThread(() -> {
            enableMotionButtons();
            statusField.setText("STOP");
            stopButton.setText("СТОП");
        });
    }

    @Override
    public void socketClosed() {
        disableMotionButtons();
        statusField.setText("Сервер остановлен");
    }

    @Override
    public void receivedMessage(String message) {
        azimuthTextView.setText("Азимут: " + extractMessage(message, "["));
        zenithAngleTextView.setText("Зенит угол: " + extractMessage(message, "]"));
        u1TextView.setText("U1: " + extractMessage(message, "%"));
        u2TextView.setText("U2: " + extractMessage(message, "@"));
        System.out.println("Принято сообщение: " + message);
    }

    public static String extractMessage(String message, String code) {
        final StringBuilder builder = new StringBuilder();
        try {
            if (message != null && !message.isEmpty() && message.contains(code)) {
                int index = message.indexOf(code) + 1;
                while (message.charAt(index) != ')') {
                    builder.append(message.charAt(index));
                    index++;
                }
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return builder.toString();
    }

    private void disableMotionButtons() {
        leftBtn.setEnabled(false);
        rightBtn.setEnabled(false);
        upBtn.setEnabled(false);
        downBtn.setEnabled(false);
    }

    private void enableMotionButtons() {
        leftBtn.setEnabled(true);
        rightBtn.setEnabled(true);
        upBtn.setEnabled(true);
        downBtn.setEnabled(true);
    }

    @Override
    public void errorOccured(String status, String errorMessage) {
        statusField.setText(status);
        errorField.setText(errorMessage);
    }

    private void sendStart() {
        send(createMessage("W" + sPwd));
    }

    private void sendStop() {
        send(createMessage("T"));
    }

    private void send(String message) {
        if (connection != null) {
            connection.sendMessage(message);
        }
    }

    private void setServerSettings() {
        host = getSetting(R.string.server_ip, R.string.default_ip);
        port = getSetting(R.string.server_port, R.string.default_port);
        sPwd = getSetting(R.string.server_passwd, R.string.default_password);
    }

    private String getSetting(int propertyId, int defaultPropertyId) {
        return settings.getString(getString(propertyId), getResources().getString(defaultPropertyId));
    }

}

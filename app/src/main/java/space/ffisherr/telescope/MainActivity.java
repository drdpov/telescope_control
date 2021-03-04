package space.ffisherr.telescope;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.StrictMode;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import androidx.appcompat.widget.Toolbar;
import androidx.preference.PreferenceManager;
import space.ffisherr.telescope.backend.Connection;
import space.ffisherr.telescope.backend.SocketEventListener;

import static space.ffisherr.telescope.backend.MessageUtil.createMessage;

public class MainActivity extends AppCompatActivity implements View.OnClickListener, SocketEventListener {

    private ImageButton leftBtn;
    private ImageButton rightBtn;
    private ImageButton upBtn;
    private ImageButton downBtn;
    private Button startStopButton;
    private EditText editParameter;
    private TextView statusField;
    private TextView errorField;
    private Connection connection = null;
    private SharedPreferences settings;
    private String host;
    private String port;
    private String sPwd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        checkStrictMode();
        setContentView(R.layout.activity_main);
        initButtons();
        disableMotionButtons();
        errorField = findViewById(R.id.errorField);
        editParameter = findViewById(R.id.editParameter);
        statusField = findViewById(R.id.statusField);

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
            onStopClick();
            Intent intent = new Intent(this, SettingsActivity.class);
            startActivity(intent);
        }
        return true;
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
        onStopClick();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        onStopClick();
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
        startStopButton.setOnClickListener(v -> onStartStopClick());
    }

    private void onStartStopClick() {
        if (startStopButton.getText().equals("Стоп")) {
            onStopClick();
            statusField.setText("STOP");
            startStopButton.setText("Старт");
        } else {
            startConnection();
        }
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
                    statusField.setText("START");
                    startStopButton.setText("Стоп");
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
        sendStop();
        connection.closeConnection();
        disableMotionButtons();
    }

    @Override
    public void onClick(View v) {
        String parameter = editParameter.getText().toString();
        parameter = parameter.isEmpty() ? "1500" : parameter;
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

    @Override
    public void unableOpenSocket() {
        disableMotionButtons();
    }

    @Override
    public void socketOpened() {
        runOnUiThread(() -> {
            enableMotionButtons();
            statusField.setText("STOP");
            startStopButton.setText("СТОП");
        });
    }

    @Override
    public void socketClosed() {
        disableMotionButtons();
        statusField.setText("STOP");
        startStopButton.setText("СТАРТ");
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

package space.ffisherr.telescope;

import android.content.SharedPreferences;
import android.content.res.Resources;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import androidx.appcompat.widget.Toolbar;
import androidx.preference.PreferenceManager;

public class SettingsActivity extends AppCompatActivity {

    private Resources res;
    private EditText editServerIp;
    private EditText editServerPort;
    private EditText editServerPwd;
    private SharedPreferences settings;
    private SharedPreferences.Editor editor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        res = getResources();

        final Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(res.getString(R.string.settings_title));

        setSupportActionBar(toolbar);
        final ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setDisplayShowHomeEnabled(true);
        }

        editServerIp = findViewById(R.id.server_ip);
        editServerPort = findViewById(R.id.server_port);
        editServerPwd = findViewById(R.id.server_password);

        settings = PreferenceManager.getDefaultSharedPreferences(this);
        editor = settings.edit();
        setCurrentValues();
    }

    public void onSaveBtnClick(View view) {
        updatePreferences(editServerIp, R.string.server_ip);
        updatePreferences(editServerPort, R.string.server_port);
        updatePreferences(editServerPwd, R.string.server_passwd);
        editor.apply();
        finish();
    }

    public void onDiscardBtnClick(View view) {
        discardPreference(R.string.server_ip, R.string.default_ip);
        discardPreference(R.string.server_port, R.string.default_port);
        discardPreference(R.string.server_passwd, R.string.default_password);
        editor.apply();
        finish();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
        }
        return super.onOptionsItemSelected(item);
    }


    private void setCurrentValues() {
        setEditorText(editServerIp, R.string.server_ip, R.string.default_ip);
        setEditorText(editServerPort, R.string.server_port, R.string.default_port);
        setEditorText(editServerPwd, R.string.server_passwd, R.string.default_password);
    }

    private void setEditorText(EditText editText, int propertyId, int defaultPropertyId) {
        final String defaultValue = res.getString(defaultPropertyId);
        final String value = settings.getString(getString(propertyId), defaultValue);
        editText.setText(value);
    }

    private void updatePreferences(EditText editText, int propertyId) {
        final String value = editText.getText().toString();
        if (!value.isEmpty()) {
            editor.putString(getString(propertyId), value);
        }
    }

    private void discardPreference(int propertyId, int defaultPropertyId) {
        editor.putString(getString(propertyId), res.getString(defaultPropertyId));
    }

}

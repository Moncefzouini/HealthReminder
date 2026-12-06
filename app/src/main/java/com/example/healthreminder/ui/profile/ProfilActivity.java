package com.example.healthreminder.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.Toast;
import com.example.healthreminder.R;
import com.example.healthreminder.data.HabitStore;
import com.example.healthreminder.ui.auth.LoginActivity;
import com.example.healthreminder.ui.common.ScreenActivity;
import com.example.healthreminder.ui.common.UiKit;
import com.example.healthreminder.ui.common.UiSession;

public class ProfilActivity extends ScreenActivity {
    private EditText name;
    private EditText email;
    private EditText water;
    private EditText sleep;
    private EditText activity;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_profil);
        applyInsets();
        UiSession.initialize(this);
        name = findViewById(R.id.profile_name);
        email = findViewById(R.id.profile_email);
        water = findViewById(R.id.goal_water);
        sleep = findViewById(R.id.goal_sleep);
        activity = findViewById(R.id.goal_activity);
        if (state == null) {
            name.setText(UiSession.fullName.isEmpty() ? HabitStore.firstName : UiSession.fullName);
            email.setText(UiSession.email);
            water.setText(UiKit.number(UiSession.goals[0]));
            sleep.setText(UiKit.number(UiSession.goals[1]));
            activity.setText(UiKit.number(UiSession.goals[2]));
            ((Switch) findViewById(R.id.profile_notifications)).setChecked(UiSession.notifications);
            ((Switch) findViewById(R.id.profile_vibration)).setChecked(UiSession.vibration);
        }
        findViewById(R.id.ui_back).setOnClickListener(view -> finish());
        findViewById(R.id.save_profile).setOnClickListener(view -> save());
        findViewById(R.id.profile_logout).setOnClickListener(view -> {
            Intent login = new Intent(this, LoginActivity.class);
            login.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(login);
            finish();
        });
    }

    private void save() {
        if (name.getText().toString().trim().isEmpty()) {
            name.setError(getString(R.string.required_name));
            name.requestFocus();
            return;
        }
        String emailValue = email.getText().toString().trim();
        if (!emailValue.isEmpty() && !Patterns.EMAIL_ADDRESS.matcher(emailValue).matches()) {
            email.setError(getString(R.string.error_email_invalid));
            email.requestFocus();
            return;
        }
        double[] values = {UiKit.positive(water), UiKit.positive(sleep), UiKit.positive(activity)};
        EditText[] inputs = {water, sleep, activity};
        for (int i = 0; i < values.length; i++) {
            if (values[i] <= 0 || values[i] > 100000 || (i == 1 && values[i] > 24)) {
                inputs[i].setError(getString(i == 1 ? R.string.ui_sleep_goal_range : R.string.ui_invalid_value));
                inputs[i].requestFocus();
                return;
            }
        }
        UiSession.fullName = name.getText().toString().trim();
        UiSession.email = emailValue;
        System.arraycopy(values, 0, UiSession.goals, 0, values.length);
        UiSession.notifications = ((Switch) findViewById(R.id.profile_notifications)).isChecked();
        UiSession.vibration = ((Switch) findViewById(R.id.profile_vibration)).isChecked();
        Toast.makeText(this, R.string.ui_profile_saved, Toast.LENGTH_SHORT).show();
    }
}

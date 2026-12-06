package com.example.healthreminder.ui.auth;

import com.example.healthreminder.R;
import com.example.healthreminder.data.HabitStore;
import com.example.healthreminder.ui.common.ScreenActivity;

import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.util.Patterns;
import android.view.inputmethod.EditorInfo;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

public class RegisterActivity extends ScreenActivity {
    private EditText name, email, password, confirmation;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_register);
        applyInsets();
        name = findViewById(R.id.name_input);
        email = findViewById(R.id.register_email);
        password = findViewById(R.id.register_password);
        confirmation = findViewById(R.id.confirm_input);
        findViewById(R.id.back_button).setOnClickListener(v -> finish());
        findViewById(R.id.login_link).setOnClickListener(v -> finish());
        findViewById(R.id.create_button).setOnClickListener(v -> register());
        ((CheckBox) findViewById(R.id.show_register_password)).setOnCheckedChangeListener((button, checked) -> {
            for (EditText input : new EditText[]{password, confirmation}) {
                int cursor = input.getSelectionStart();
                input.setTransformationMethod(checked ? HideReturnsTransformationMethod.getInstance() : PasswordTransformationMethod.getInstance());
                input.setSelection(Math.max(0, cursor));
            }
        });
        confirmation.setOnEditorActionListener((view, action, event) -> {
            if (action == EditorInfo.IME_ACTION_DONE) {
                register();
                return true;
            }
            return false;
        });
    }

    private void register() {
        name.setError(null);
        email.setError(null);
        password.setError(null);
        confirmation.setError(null);
        if (name.getText().toString().trim().isEmpty()) {
            error(name, R.string.required_name);
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email.getText().toString().trim()).matches()) {
            error(email, R.string.error_email_invalid);
            return;
        }
        if (password.getText().length() < 8) {
            error(password, R.string.short_password);
            return;
        }
        if (!password.getText().toString().equals(confirmation.getText().toString())) {
            error(confirmation, R.string.password_mismatch);
            return;
        }
        // Seul le prénom reste en mémoire pour personnaliser l’interface.
        HabitStore.firstName = name.getText().toString().trim().split("\\s+")[0];
        password.setText("");
        confirmation.setText("");
        Toast.makeText(this, R.string.registration_done, Toast.LENGTH_LONG).show();
        finish();
    }

    private void error(EditText input, int message) {
        input.setError(getString(message));
        input.requestFocus();
    }
}

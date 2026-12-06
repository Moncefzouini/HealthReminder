package com.example.healthreminder.ui.auth;

import com.example.healthreminder.R;
import com.example.healthreminder.ui.home.AccueilActivity;


import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.util.Patterns;
import android.view.View;
import android.view.WindowInsets;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;

public class LoginActivity extends Activity {
    private EditText emailInput;
    private EditText passwordInput;
    private TextView emailError;
    private TextView passwordError;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        configureInsets();

        emailInput = findViewById(R.id.email_input);
        passwordInput = findViewById(R.id.password_input);
        emailError = findViewById(R.id.email_error);
        passwordError = findViewById(R.id.password_error);
        CheckBox showPassword = findViewById(R.id.show_password);

        showPassword.setOnCheckedChangeListener((button, checked) -> {
            int cursor = passwordInput.getSelectionStart();
            passwordInput.setTransformationMethod(checked
                ? HideReturnsTransformationMethod.getInstance()
                : PasswordTransformationMethod.getInstance());
            passwordInput.setSelection(Math.max(0, cursor));
        });
        clearErrorOnEdit(emailInput, emailError);
        clearErrorOnEdit(passwordInput, passwordError);
        findViewById(R.id.login_button).setOnClickListener(view -> openAccueil());
        findViewById(R.id.register_button).setOnClickListener(view ->
            startActivity(new Intent(this, RegisterActivity.class)));
        passwordInput.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                openAccueil();
                return true;
            }
            return false;
        });
    }

    private void openAccueil() {
        String email = emailInput.getText().toString().trim();
        boolean emailValid = false;
        if (email.isEmpty()) {
            showError(emailError, R.string.error_email_required);
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showError(emailError, R.string.error_email_invalid);
        } else {
            emailError.setVisibility(View.GONE);
            emailValid = true;
        }
        boolean passwordValid = !passwordInput.getText().toString().trim().isEmpty();
        if (!passwordValid)
            showError(passwordError, R.string.error_password_required);
        else
            passwordError.setVisibility(View.GONE);

        if (!emailValid || !passwordValid) {
            (emailValid ? passwordInput : emailInput).requestFocus();
            return;
        }
        // Navigation locale : aucune authentification distante.
        InputMethodManager keyboard = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        keyboard.hideSoftInputFromWindow(passwordInput.getWindowToken(), 0);
        passwordInput.setText("");
        startActivity(new Intent(this, AccueilActivity.class));
        finish();
    }

    private void showError(TextView errorView, int message) {
        errorView.setText(message);
        errorView.setVisibility(View.VISIBLE);
    }

    private void clearErrorOnEdit(EditText input, TextView errorView) {
        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                errorView.setVisibility(View.GONE);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void configureInsets() {
        // Garder le formulaire au-dessus du clavier et des barres système.
        View root = findViewById(R.id.login_root);
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(false);
            root.setOnApplyWindowInsetsListener((view, insets) -> {
                android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
                int keyboardBottom = insets.getInsets(WindowInsets.Type.ime()).bottom;
                view.setPadding(bars.left, bars.top, bars.right, Math.max(bars.bottom, keyboardBottom));
                return insets;
            });
            root.requestApplyInsets();
        } else {
            root.setFitsSystemWindows(true);
        }
    }
}

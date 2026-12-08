package com.example.energycoach.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.energycoach.R;
import com.example.energycoach.utils.UiUtils;
import com.example.energycoach.utils.ValidationUtils;
import com.example.energycoach.viewmodels.AuthViewModel;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AppCompatActivity {

    private AuthViewModel viewModel;
    private TextInputLayout layoutEmail;
    private TextInputLayout layoutPassword;
    private TextInputEditText editEmail;
    private TextInputEditText editPassword;
    private Button buttonLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        UiUtils.applySystemBarsPadding(findViewById(R.id.root));

        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        layoutEmail = findViewById(R.id.inputLayoutEmail);
        layoutPassword = findViewById(R.id.inputLayoutPassword);
        editEmail = findViewById(R.id.editEmail);
        editPassword = findViewById(R.id.editPassword);
        buttonLogin = findViewById(R.id.buttonLogin);

        buttonLogin.setOnClickListener(v -> attemptLogin());

        findViewById(R.id.buttonGoRegister).setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));

        viewModel.getAuthResult().observe(this, result -> {
            if (result == null) {
                return;
            }
            setLoading(false);
            viewModel.clearAuthResult();
            if (result.isSuccess()) {
                openMain();
            } else {
                layoutPassword.setError(result.getMessage());
            }
        });
    }

    private void attemptLogin() {
        layoutEmail.setError(null);
        layoutPassword.setError(null);

        String email = textOf(editEmail).trim();
        String password = textOf(editPassword);

        boolean valid = true;
        if (!ValidationUtils.isValidEmail(email)) {
            layoutEmail.setError(getString(R.string.error_email_invalid));
            valid = false;
        }
        if (password.isEmpty()) {
            layoutPassword.setError(getString(R.string.error_password_empty));
            valid = false;
        }
        if (!valid) {
            return;
        }

        setLoading(true);
        viewModel.login(email, password);
    }

    private void setLoading(boolean loading) {
        buttonLogin.setEnabled(!loading);
    }

    private void openMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private String textOf(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString();
    }
}
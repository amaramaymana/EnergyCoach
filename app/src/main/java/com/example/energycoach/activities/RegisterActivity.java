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

public class RegisterActivity extends AppCompatActivity {

    private AuthViewModel viewModel;
    private TextInputLayout layoutName;
    private TextInputLayout layoutEmail;
    private TextInputLayout layoutPassword;
    private TextInputLayout layoutConfirm;
    private TextInputEditText editName;
    private TextInputEditText editEmail;
    private TextInputEditText editPassword;
    private TextInputEditText editConfirm;
    private Button buttonRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        UiUtils.applySystemBarsPadding(findViewById(R.id.root));

        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        layoutName = findViewById(R.id.inputLayoutName);
        layoutEmail = findViewById(R.id.inputLayoutEmail);
        layoutPassword = findViewById(R.id.inputLayoutPassword);
        layoutConfirm = findViewById(R.id.inputLayoutConfirmPassword);
        editName = findViewById(R.id.editName);
        editEmail = findViewById(R.id.editEmail);
        editPassword = findViewById(R.id.editPassword);
        editConfirm = findViewById(R.id.editConfirmPassword);
        buttonRegister = findViewById(R.id.buttonRegister);

        buttonRegister.setOnClickListener(v -> attemptRegister());
        findViewById(R.id.buttonGoLogin).setOnClickListener(v -> finish());

        viewModel.getAuthResult().observe(this, result -> {
            if (result == null) {
                return;
            }
            buttonRegister.setEnabled(true);
            viewModel.clearAuthResult();
            if (result.isSuccess()) {
                Toast.makeText(this, R.string.msg_register_success, Toast.LENGTH_SHORT).show();
                openMain();
            } else {
                layoutEmail.setError(result.getMessage());
            }
        });
    }

    private void attemptRegister() {
        layoutName.setError(null);
        layoutEmail.setError(null);
        layoutPassword.setError(null);
        layoutConfirm.setError(null);

        String name = textOf(editName);
        String email = textOf(editEmail).trim();
        String password = textOf(editPassword);
        String confirm = textOf(editConfirm);

        boolean valid = true;
        if (!ValidationUtils.isValidName(name)) {
            layoutName.setError(getString(R.string.error_name_invalid));
            valid = false;
        }
        if (!ValidationUtils.isValidEmail(email)) {
            layoutEmail.setError(getString(R.string.error_email_invalid));
            valid = false;
        }
        if (!ValidationUtils.isStrongPassword(password)) {
            layoutPassword.setError(getString(R.string.error_password_weak));
            valid = false;
        }
        if (!password.equals(confirm)) {
            layoutConfirm.setError(getString(R.string.error_password_mismatch));
            valid = false;
        }
        if (!valid) {
            return;
        }

        buttonRegister.setEnabled(false);
        viewModel.register(name, email, password);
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
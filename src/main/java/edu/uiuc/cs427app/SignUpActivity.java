package edu.uiuc.cs427app;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import edu.uiuc.cs427app.auth.PasswordValidator;

public class SignUpActivity extends AppCompatActivity {

    private static final String ACCOUNT_TYPE = "edu.uiuc.cs427app";
    private static final String KEY_LAYOUT = "layout";

    private EditText etUsername;
    private EditText etPassword;
    private EditText etPasswordConfirm;
    private EditText etThemeDesc;
    private TextView tvStatus;
    private Button btnCreateAccount;
    private Button btnBackToLogin;
    
    private AccountManager accountManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        accountManager = AccountManager.get(this);

        etUsername = findViewById(R.id.etRegUsername);
        etPassword = findViewById(R.id.etRegPassword);
        etPasswordConfirm = findViewById(R.id.etRegPasswordConfirm);
        etThemeDesc = findViewById(R.id.etRegThemeDesc);
        tvStatus = findViewById(R.id.tvRegisterStatus);
        btnCreateAccount = findViewById(R.id.btnCreateAccount);
        btnBackToLogin = findViewById(R.id.btnGoToLogin);

        btnCreateAccount.setOnClickListener(view -> handleSignUp());
        btnBackToLogin.setOnClickListener(view -> finish());
    }

    private void handleSignUp() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString();
        String passwordConfirm = etPasswordConfirm.getText().toString();
        String themeDescription = etThemeDesc.getText().toString().trim();
        
        // Use default theme if empty
        if (themeDescription.isEmpty()) {
            themeDescription = "modern minimal";
        }

        // Validate input fields
        if (username.isEmpty()) {
            showError("Username is required");
            return;
        }
        
        if (password.isEmpty()) {
            showError("Password is required");
            return;
        }
        
        if (!password.equals(passwordConfirm)) {
            showError("Passwords do not match");
            return;
        }
        
        // Validate username format
        if (!isValidUsername(username)) {
            showError("Username contains invalid characters");
            return;
        }
        
        // Validate password strength
        PasswordValidator.PasswordValidationResult validationResult = 
            PasswordValidator.validate(password);
        if (!validationResult.isValid()) {
            showError(validationResult.getMessage());
            return;
        }

        // Check if account already exists
        Account[] accounts = accountManager.getAccountsByType(ACCOUNT_TYPE);
        for (Account existingAccount : accounts) {
            if (existingAccount.name.equals(username)) {
                showError("Username already exists");
                return;
            }
        }

        // Create new account
        Account account = new Account(username, ACCOUNT_TYPE);
        Bundle userData = new Bundle();
        userData.putString(KEY_LAYOUT, themeDescription);
        
        boolean accountCreated = accountManager.addAccountExplicitly(account, password, userData);
        
        if (accountCreated) {
            // Account created successfully
            Toast.makeText(this, "Account created successfully", Toast.LENGTH_SHORT).show();
            
            Intent intent = new Intent(SignUpActivity.this, MainActivity.class);
            intent.putExtra(KEY_LAYOUT, themeDescription);
            intent.putExtra("username", username);
            startActivity(intent);
            finish();
        } else {
            showError("Failed to create account");
        }
    }
    
    private boolean isValidUsername(String username) {
        // Username should only contain alphanumeric characters, underscores, and hyphens
        // Minimum 3 characters
        return username.matches("^[a-zA-Z0-9_-]{3,}$");
    }

    private void showError(String message) {
        tvStatus.setText(message);
        tvStatus.setVisibility(View.VISIBLE);
        
        Log.d("SignUpActivity", "Error: " + message);
    }
}


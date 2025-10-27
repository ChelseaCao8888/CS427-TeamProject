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

import edu.uiuc.cs427app.auth.AppAuthenticator;

public class LoginActivity extends AppCompatActivity {

    private static final String ACCOUNT_TYPE = "edu.uiuc.cs427app";
    private static final String AUTH_TOKEN_TYPE = "edu.uiuc.cs427app.token";
    private static final String KEY_LAYOUT = "layout";

    private EditText etUsername;
    private EditText etPassword;
    private TextView tvStatus;
    private Button btnSignIn;
    private Button btnSignUp;
    
    private AccountManager accountManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d("LoginActivity", "onCreate started");
        setContentView(R.layout.activity_login);
        Log.d("LoginActivity", "Layout loaded");

        accountManager = AccountManager.get(this);
        Log.d("LoginActivity", "AccountManager initialized");

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        tvStatus = findViewById(R.id.tvLoginStatus);
        btnSignIn = findViewById(R.id.btnSignIn);
        btnSignUp = findViewById(R.id.btnSignUp);

        btnSignIn.setOnClickListener(view -> {
            // Clear previous error message when attempting to login again
            tvStatus.setVisibility(View.GONE);
            tvStatus.setText("");
            handleSignIn();
        });
        btnSignUp.setOnClickListener(view -> {
            // Navigate to sign up page
            Intent intent = new Intent(LoginActivity.this, SignUpActivity.class);
            startActivity(intent);
        });
        
        Log.d("LoginActivity", "onCreate completed successfully");
        
        // Debug: Check how many accounts exist
        Account[] accounts = accountManager.getAccountsByType(ACCOUNT_TYPE);
        Log.d("LoginActivity", "Total accounts found: " + accounts.length);
        for (Account account : accounts) {
            Log.d("LoginActivity", "Account: " + account.name);
        }
    }

    private void handleSignIn() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Username and password are required");
            return;
        }

        // Check if account exists
        Account[] accounts = accountManager.getAccountsByType(ACCOUNT_TYPE);
        Account targetAccount = null;
        for (Account account : accounts) {
            if (account.name.equals(username)) {
                targetAccount = account;
                break;
            }
        }

        if (targetAccount == null) {
            showError("Account not found. Please sign up first.");
            return;
        }

        // Verify password
        String storedPassword = accountManager.getPassword(targetAccount);
        if (!password.equals(storedPassword)) {
            showError("Invalid password");
            return;
        }

        // Get stored theme preference
        String storedTheme = accountManager.getUserData(targetAccount, KEY_LAYOUT);
        if (storedTheme == null || storedTheme.isEmpty()) {
            storedTheme = "modern minimal";
        }

        // Authentication successful - proceed to MainActivity
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.putExtra(KEY_LAYOUT, storedTheme);
        intent.putExtra("username", username);
        startActivity(intent);
        finish();
    }

    private void showError(String message) {
        tvStatus.setText(message);
        tvStatus.setVisibility(View.VISIBLE);
        Log.d("LoginActivity", "Error: " + message);
    }
}


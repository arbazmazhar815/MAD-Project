package com.example.arbaz_project;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * A login screen that offers a beautiful and elegant user experience.
 */
public class LoginActivity extends AppCompatActivity {

    private EditText etUsername;
    private EditText etPassword;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        sessionManager = new SessionManager(this);
        // Apply the theme before creating the view
        applyTheme();

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        Button btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> loginUser());
    }

    private void loginUser() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter username and password", Toast.LENGTH_SHORT).show();
            return;
        }

        // For this assignment, any non-empty username/password is considered valid.
        sessionManager.setLogin(true);

        Toast.makeText(this, "Login Successful", Toast.LENGTH_SHORT).show();

        // Navigate to Home Activity and clear the task stack
        Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish(); // Prevent user from returning to the login screen
    }

    private void applyTheme() {
        switch (sessionManager.getTheme()) {
            case SessionManager.THEME_DARK:
                setTheme(R.style.Theme_Arbaz_Project_Dark);
                break;
            case SessionManager.THEME_CUSTOM:
                setTheme(R.style.Theme_Arbaz_Project_Custom);
                break;
            default:
                setTheme(R.style.Theme_Arbaz_Project_Light);
                break;
        }
    }
}

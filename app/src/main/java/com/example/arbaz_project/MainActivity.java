package com.example.arbaz_project;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

/**
 * The main entry point of the application.
 * This activity acts as a router, redirecting the user to the appropriate screen
 * based on their login status, and applying the correct theme.
 */
public class MainActivity extends AppCompatActivity {

    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        sessionManager = new SessionManager(this);
        // Apply the saved theme *before* anything else, including super.onCreate()
        applyTheme();

        super.onCreate(savedInstanceState);

        // Decide which activity to launch
        if (sessionManager.isLoggedIn()) {
            // User is already logged in, go straight to the home screen
            startActivity(new Intent(MainActivity.this, HomeActivity.class));
        } else {
            // User is not logged in, show the elegant login screen
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
        }

        // Finish this activity so the user cannot navigate back to it from the next screen
        finish();
    }

    /**
     * Applies the theme stored in SharedPreferences.
     * This must be called before setContentView() to take effect.
     */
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

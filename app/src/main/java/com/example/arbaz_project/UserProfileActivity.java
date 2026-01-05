package com.example.arbaz_project;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * A dedicated screen to display the details of a single user.
 */
public class UserProfileActivity extends AppCompatActivity {

    private User user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_profile);

        // Get the user from the intent
        user = (User) getIntent().getSerializableExtra("USER_DETAIL");

        if (user != null) {
            // Set the title for the activity
            setTitle(user.getName() + "'s Profile");

            // Find views
            TextView tvName = findViewById(R.id.tvProfileName);
            TextView tvUsername = findViewById(R.id.tvProfileUsername);
            TextView tvEmail = findViewById(R.id.tvProfileEmail);
            TextView tvPhone = findViewById(R.id.tvProfilePhone);
            TextView tvWebsite = findViewById(R.id.tvProfileWebsite);
            Button btnViewOnline = findViewById(R.id.btnViewOnline);

            // Populate views with user data
            tvName.setText(user.getName());
            tvUsername.setText("@" + user.getUsername());
            tvEmail.setText(user.getEmail());
            tvPhone.setText(user.getPhone());
            tvWebsite.setText(user.getWebsite());

            // Set up the button to open the website
            btnViewOnline.setOnClickListener(v -> {
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse("http://" + user.getWebsite()));
                startActivity(intent);
            });
        }
    }
}

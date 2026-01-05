package com.example.arbaz_project;

import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.arbaz_project.adapter.UserAdapter;
import com.example.arbaz_project.db.DatabaseHelper;
import com.example.arbaz_project.network.ApiClient;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONException;

import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity implements UserAdapter.OnItemInteractionListener {

    private SessionManager sessionManager;
    private DatabaseHelper db;
    private RecyclerView userRecyclerView;
    private UserAdapter userAdapter;
    private List<User> userList = new ArrayList<>();
    private SwipeRefreshLayout swipeRefreshLayout;
    private EditText etSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        sessionManager = new SessionManager(this);
        applyTheme();

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        setTitle("User Management Dashboard");
        db = new DatabaseHelper(this);
        userRecyclerView = findViewById(R.id.userRecyclerView);
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        etSearch = findViewById(R.id.etSearch);

        setupRecyclerView();
        loadUsers();
        registerForContextMenu(userRecyclerView);

        swipeRefreshLayout.setOnRefreshListener(() -> {
            new FetchUsersTask(true).execute();
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        FloatingActionButton fab = findViewById(R.id.fabAddNewUser);
        fab.setOnClickListener(view -> showAddUserDialog());
    }

    private void setupRecyclerView() {
        userRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        userAdapter = new UserAdapter(this, userList, this);
        userRecyclerView.setAdapter(userAdapter);
    }

    private void loadUsers() {
        if (isNetworkAvailable()) {
            new FetchUsersTask(false).execute();
        } else {
            Toast.makeText(this, "Offline Mode: Displaying cached data", Toast.LENGTH_LONG).show();
            userList.clear();
            userList.addAll(db.getAllUsers());
            userAdapter.notifyDataSetChanged();
        }
    }

    private boolean isNetworkAvailable() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
        return activeNetwork != null && activeNetwork.isConnectedOrConnecting();
    }

    private void filter(String text) {
        List<User> filteredList = new ArrayList<>();
        for (User user : db.getAllUsers()) {
            if (user.getName().toLowerCase().contains(text.toLowerCase()) || user.getUsername().toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(user);
            }
        }
        userAdapter = new UserAdapter(this, filteredList, this);
        userRecyclerView.setAdapter(userAdapter);
    }

    @Override
    public void onItemClick(User user) {
        Intent intent = new Intent(this, UserProfileActivity.class);
        intent.putExtra("USER_DETAIL", (Serializable) user);
        startActivity(intent);
    }

    @Override
    public void onEditClick(User user) {
        showEditDialog(user, false);
    }

    @Override
    public void onDeleteClick(User user) {
        db.deleteUser(user);
        loadUsers(); // a full reload is safer after a delete
        Toast.makeText(this, "User deleted", Toast.LENGTH_SHORT).show();
    }

    private void showAddUserDialog() {
        showEditDialog(null, true);
    }

    private void showEditDialog(final User user, final boolean isNewUser) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(isNewUser ? "Add New User" : "Edit User");

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_edit_user, null);
        final EditText etName = view.findViewById(R.id.etEditName);
        final EditText etUsername = view.findViewById(R.id.etEditUsername);
        final EditText etEmail = view.findViewById(R.id.etEditEmail);
        final EditText etPhone = view.findViewById(R.id.etEditPhone);
        final EditText etWebsite = view.findViewById(R.id.etEditWebsite);

        if (!isNewUser) {
            etName.setText(user.getName());
            etUsername.setText(user.getUsername());
            etEmail.setText(user.getEmail());
            etPhone.setText(user.getPhone());
            etWebsite.setText(user.getWebsite());
        }

        builder.setView(view);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String name = etName.getText().toString().trim();
            String username = etUsername.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String website = etWebsite.getText().toString().trim();

            if (name.isEmpty() || username.isEmpty() || email.isEmpty()) {
                Toast.makeText(this, "Name, Username, and Email are required", Toast.LENGTH_SHORT).show();
                return;
            }

            if (isNewUser) {
                // A simple way to generate a new ID
                int newId = (int) (System.currentTimeMillis() / 1000);
                User newUser = new User(newId, name, username, email, phone, website);
                db.addUser(newUser);
                Toast.makeText(this, "User added successfully", Toast.LENGTH_SHORT).show();
            } else {
                User updatedUser = new User(user.getId(), name, username, email, phone, website);
                db.updateUser(updatedUser);
                Toast.makeText(this, "User updated successfully", Toast.LENGTH_SHORT).show();
            }
            loadUsers(); // Refresh the list
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());

        builder.show();
    }

    private class FetchUsersTask extends AsyncTask<Void, Void, List<User>> {
        private boolean isRefresh;

        FetchUsersTask(boolean isRefresh) {
            this.isRefresh = isRefresh;
        }

        @Override
        protected List<User> doInBackground(Void... voids) {
            try {
                List<User> users = ApiClient.fetchUsers();
                db.onUpgrade(db.getWritableDatabase(), 1, 1);
                for (User user : users) {
                    db.addUser(user);
                }
                return users;
            } catch (IOException | JSONException e) {
                e.printStackTrace();
                return null;
            }
        }

        @Override
        protected void onPostExecute(List<User> users) {
            swipeRefreshLayout.setRefreshing(false);
            if (users != null && !users.isEmpty()) {
                if (isRefresh) {
                    Toast.makeText(HomeActivity.this, "Data refreshed successfully", Toast.LENGTH_SHORT).show();
                }
                userList.clear();
                userList.addAll(users);
                userAdapter.notifyDataSetChanged();
            } else {
                Toast.makeText(HomeActivity.this, "Failed to fetch data. Loading from cache.", Toast.LENGTH_LONG).show();
                userList.clear();
                userList.addAll(db.getAllUsers());
                userAdapter.notifyDataSetChanged();
            }
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_theme_light) {
            sessionManager.setTheme(SessionManager.THEME_LIGHT);
            recreateActivity();
            return true;
        } else if (id == R.id.action_theme_dark) {
            sessionManager.setTheme(SessionManager.THEME_DARK);
            recreateActivity();
            return true;
        } else if (id == R.id.action_theme_custom) {
            sessionManager.setTheme(SessionManager.THEME_CUSTOM);
            recreateActivity();
            return true;
        } else if (id == R.id.action_logout) {
            sessionManager.setLogin(false);
            Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return true;
        }

        return super.onOptionsItemSelected(item);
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

    private void recreateActivity() {
        Intent intent = getIntent();
        finish();
        startActivity(intent);
    }
}

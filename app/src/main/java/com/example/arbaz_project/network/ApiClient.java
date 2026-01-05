package com.example.arbaz_project.network;

import com.example.arbaz_project.User;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles all network operations for the application.
 */
public class ApiClient {

    private static final String API_URL = "https://jsonplaceholder.typicode.com/users";

    /**
     * Fetches a list of users from the public API.
     * @return A list of User objects.
     * @throws IOException If there is a network error.
     * @throws JSONException If the JSON response is malformed.
     */
    public static List<User> fetchUsers() throws IOException, JSONException {
        URL url = new URL(API_URL);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");

        try {
            InputStream inputStream = connection.getInputStream();
            if (inputStream == null) {
                return new ArrayList<>();
            }
            String jsonResponse = readStream(inputStream);
            return parseUsers(jsonResponse);
        } finally {
            connection.disconnect();
        }
    }

    private static String readStream(InputStream in) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(in));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line).append('\n');
        }
        return sb.toString();
    }

    private static List<User> parseUsers(String jsonResponse) throws JSONException {
        List<User> userList = new ArrayList<>();
        JSONArray usersArray = new JSONArray(jsonResponse);

        for (int i = 0; i < usersArray.length(); i++) {
            JSONObject userObject = usersArray.getJSONObject(i);
            int id = userObject.getInt("id");
            String name = userObject.getString("name");
            String username = userObject.getString("username");
            String email = userObject.getString("email");
            String phone = userObject.optString("phone", "N/A"); // Use optString for safety
            String website = userObject.optString("website", "N/A");

            userList.add(new User(id, name, username, email, phone, website));
        }

        return userList;
    }
}

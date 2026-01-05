package com.example.arbaz_project;

import java.io.Serializable;

/**
 * A model class to represent a single User.
 * Implements Serializable to allow passing User objects between activities.
 */
public class User implements Serializable {
    private final int id;
    private final String name;
    private final String username;
    private final String email;
    private final String phone;
    private final String website;

    public User(int id, String name, String username, String email, String phone, String website) {
        this.id = id;
        this.name = name;
        this.username = username;
        this.email = email;
        this.phone = phone;
        this.website = website;
    }

    // Getter methods

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getWebsite() {
        return website;
    }
}

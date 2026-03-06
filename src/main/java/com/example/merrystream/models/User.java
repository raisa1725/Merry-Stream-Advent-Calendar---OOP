package com.example.merrystream.models;

import java.util.ArrayList;
import java.util.List;

public class User {
    private String username;
    private String password;
    private String email;
    private List<String> preferences;

    public User(String username, String password, String email) {
        this.username = username;
        this.password = password;
        this.email = email;
        this.preferences = new ArrayList<>();
    }

    public void addPreference(String preference) {
        preferences.add(preference);
    }

    public boolean authenticate(String password) {
        return this.password.equals(password);
    }

    // Getters and setters
}

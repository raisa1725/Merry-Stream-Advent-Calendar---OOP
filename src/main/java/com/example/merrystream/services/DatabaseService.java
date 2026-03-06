package com.example.merrystream.services;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DatabaseService {
    private Connection connection;

    // Constructor to establish a connection
    public DatabaseService() {
        try {
            connection = DriverManager.getConnection(
                    "jdbc:postgresql://localhost:5432/projectOOP",
                    "postgres",
                    "1725"
            );
            System.out.println("Connection to database successful!");
        } catch (SQLException e) {
            System.out.println("Error connecting to the database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Overloaded constructor for testing
    public DatabaseService(Connection connection) {
        this.connection = connection;
    }

    // Close the database connection
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Connection closed.");
            }
        } catch (SQLException e) {
            System.out.println("Error closing the connection: " + e.getMessage());
        }
    }

    // Method for user sing-up
    public String signUp(String username, String password, String email) {
        String checkQuery = "SELECT COUNT(*) FROM users WHERE username = ?";
        String insertQuery = "INSERT INTO users (username, password, email) VALUES (?, ?, ?)";

        try (PreparedStatement checkStmt = connection.prepareStatement(checkQuery)) {
            checkStmt.setString(1, username);
            ResultSet rs = checkStmt.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                return "Error: Username already exists!";
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "Error checking username: " + e.getMessage();
        }

        try (PreparedStatement insertStmt = connection.prepareStatement(insertQuery)) {
            insertStmt.setString(1, username);
            insertStmt.setString(2, password);
            insertStmt.setString(3, email);
            insertStmt.executeUpdate();
            return "Sign-Up successful! Please log in.";
        } catch (SQLException e) {
            e.printStackTrace();
            return "Error during sign-up: " + e.getMessage();
        }
    }


    // Method for user login
    public String logIn(String username, String password) {
        String query = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return "Login successful! Welcome, " + username + "!";
            } else {
                return "Invalid username or password.";
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "Error logging in: " + e.getMessage();
        }
    }



    // Fetch all users from the database and print their details
    public void getUsers() {
        String query = "SELECT * FROM users";
        try (PreparedStatement stmt = connection.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                System.out.println("ID: " + rs.getInt("id") +
                        ", Username: " + rs.getString("username") +
                        ", Email: " + rs.getString("email"));
            }
        } catch (SQLException e) {
            System.out.println("Error fetching users: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Add a new user to the database with duplicate check
    public void addUser(String username, String password, String email) {
        String checkQuery = "SELECT COUNT(*) FROM users WHERE username = ?";
        String insertQuery = "INSERT INTO users (username, password, email) VALUES (?, ?, ?)";

        try (PreparedStatement checkStmt = connection.prepareStatement(checkQuery)) {
            checkStmt.setString(1, username);
            try (ResultSet rs = checkStmt.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    System.out.println("Error: Username '" + username + "' already exists.");
                    return;
                }
            }
        } catch (SQLException e) {
            System.out.println("Error checking username: " + e.getMessage());
            e.printStackTrace();
            return;
        }

        try (PreparedStatement insertStmt = connection.prepareStatement(insertQuery)) {
            insertStmt.setString(1, username);
            insertStmt.setString(2, password);
            insertStmt.setString(3, email);
            insertStmt.executeUpdate();
            System.out.println("User added successfully.");
        } catch (SQLException e) {
            System.out.println("Error adding user: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Add a movie to a user's favorites
    public void addFavorite(int userId, int movieId) {
        String query = "INSERT INTO user_favorites (user_id, movie_id) VALUES (?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, movieId);
            stmt.executeUpdate();
            System.out.println("Movie added to favorites successfully.");
        } catch (SQLException e) {
            System.out.println("Error adding favorite: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Get all favorite movies for a user
    public void getFavorites(int userId) {
        String query = "SELECT m.title, m.genre, m.description " +
                "FROM user_favorites uf " +
                "JOIN movies m ON uf.movie_id = m.id " +
                "WHERE uf.user_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    System.out.println("Title: " + rs.getString("title") +
                            ", Genre: " + rs.getString("genre") +
                            ", Description: " + rs.getString("description"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error fetching favorites: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Remove a movie from a user's favorites
    public void removeFavorite(int userId, int movieId) {
        String query = "DELETE FROM user_favorites WHERE user_id = ? AND movie_id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, movieId);
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Movie removed from favorites successfully.");
            } else {
                System.out.println("No favorite movie found for the given user and movie.");
            }
        } catch (SQLException e) {
            System.out.println("Error removing favorite: " + e.getMessage());
            e.printStackTrace();
        }
    }

    //print the movie for any day
    public String getMovieForDay(int day) {
        String query = "SELECT m.title, m.genre, m.description " +
                "FROM schedule s " +
                "JOIN movies m ON s.movie_id = m.id " +
                "WHERE s.day = ?";
        try (PreparedStatement stmt = connection.prepareStatement(query)) {
            stmt.setInt(1, day);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return "Title: " + rs.getString("title") + "\n" +
                            "Genre: " + rs.getString("genre") + "\n" +
                            "Description: " + rs.getString("description");
                } else {
                    return "No movie scheduled for Day " + day;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "Error fetching movie for Day " + day + ": " + e.getMessage();
        }
    }

    // Main method to test all functionalities
    public static void main(String[] args) {
        DatabaseService dbService = new DatabaseService();

        // Example user and movie IDs (ensure these exist in your database)
        int userId = 1;
        int movieId = 1;

        // Test adding a user
        dbService.addUser("testuser", "password123", "test@example.com");

        // Test adding a movie to favorites
        dbService.addFavorite(userId, movieId);

        // Test getting a user's favorites
        System.out.println("Favorites for user " + userId + ":");
        dbService.getFavorites(userId);

        // Test removing a movie from favorites
        dbService.removeFavorite(userId, movieId);

        // Test fetching users
        dbService.getUsers();

        // Fetch and display the movie for Day 5
        System.out.println("Fetching movie for Day 5:");
        dbService.getMovieForDay(5);

        // Close the database connection
        dbService.closeConnection();
    }

}

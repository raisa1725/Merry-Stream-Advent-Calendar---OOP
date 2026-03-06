package com.example.merrystream.gui;

import com.example.merrystream.services.DatabaseService;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.control.*;
import javafx.geometry.Pos;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class MainApp extends Application {

    private DatabaseService dbService;

    @Override
    public void start(Stage primaryStage) {
        System.out.println("Start method invoked");

        // Initialize database service
        dbService = new DatabaseService();

        // Set the initial scene with Login and Sign-Up options
        primaryStage.setScene(createInitialScene(primaryStage));
        primaryStage.setTitle("Welcome to MerryStream<3");
        primaryStage.show();
    }

    private Scene createInitialScene(Stage primaryStage) {
        VBox welcomeLayout = new VBox(10); // Vertical spacing of 10px
        welcomeLayout.setStyle("-fx-background-color: #ffcccc; -fx-padding: 20px;");
        welcomeLayout.setAlignment(Pos.CENTER);

        Label welcomeTitle = new Label("Welcome to MerryStream!");
        welcomeTitle.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-font-style: italic; -fx-text-fill: #ff4500; -fx-padding: 10px;");

        Button loginButton = new Button("Log In");
        loginButton.getStyleClass().add("login-button"); // Add CSS class for Log In
        loginButton.setOnAction(e -> primaryStage.setScene(createLoginScene(primaryStage))); // Switch to Login Scene

        Button signUpButton = new Button("Sign Up");
        signUpButton.getStyleClass().add("sign-up-button"); // Add CSS class for Sign Up
        signUpButton.setOnAction(e -> primaryStage.setScene(createSignUpScene(primaryStage))); // Switch to Sign-Up Scene

        welcomeLayout.getChildren().addAll(welcomeTitle, loginButton, signUpButton);


        Scene scene = new Scene(welcomeLayout, 500, 300);
        scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm()); // Add the CSS file
        return scene;
    }

    private Scene createLoginScene(Stage primaryStage) {
        VBox loginLayout = new VBox(15); // Vertical spacing of 15px
        loginLayout.setStyle("-fx-background-color: #ffcccc; -fx-padding: 20px;");
        loginLayout.setAlignment(Pos.CENTER);

        Label loginTitle = new Label("MerryStream Log In:");
        loginTitle.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-font-style: italic; -fx-text-fill: #ff4500;");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter username");
        usernameField.getStyleClass().add("text-field");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter password");
        passwordField.getStyleClass().add("text-field");

        Button loginButton = new Button("Log In");
        loginButton.getStyleClass().add("button");
        loginButton.setOnAction(e -> {
            String username = usernameField.getText();
            String password = passwordField.getText();
            String result = dbService.logIn(username, password);

            if (result.contains("successful")) {
                showAlert("Log In", result);
                primaryStage.setScene(createCalendarScene(primaryStage)); // Switch to calendar
                //primaryStage.sizeToScene(); // Resize the stage to fit the content
                primaryStage.centerOnScreen(); // Center the stage on the screen
            } else {
                showAlert("Log In", result); // Show error
            }
        });

        Button backButton = new Button("Back");
        backButton.getStyleClass().add("button");
        backButton.setOnAction(e -> primaryStage.setScene(createInitialScene(primaryStage)));

        loginLayout.getChildren().addAll(loginTitle, usernameField, passwordField, loginButton, backButton);

        //return new Scene(loginLayout, 400, 400);
        Scene scene = new Scene(loginLayout, 500, 350);
        scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
        return scene;
    }

    private Scene createSignUpScene(Stage primaryStage) {
        VBox signUpLayout = new VBox(15); // Vertical spacing of 15px
        signUpLayout.setStyle("-fx-background-color: #ffcccc; -fx-padding: 20px;");
        signUpLayout.setAlignment(Pos.CENTER);

        Label signUpTitle = new Label("MerryStream Sign Up:");
        signUpTitle.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-font-style: italic; -fx-text-fill: #ff4500;");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter username");
        usernameField.getStyleClass().add("text-field");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter password");
        passwordField.getStyleClass().add("text-field");

        TextField emailField = new TextField();
        emailField.setPromptText("Enter email");
        emailField.getStyleClass().add("text-field");

        Button signUpButton = new Button("Sign Up");
        signUpButton.getStyleClass().add("button");
        signUpButton.setOnAction(e -> {
            String username = usernameField.getText();
            String password = passwordField.getText();
            String email = emailField.getText();

            // Validate email format
            if (!email.contains("@")) {
                showAlert("Sign Up Error", "Invalid email address. Please include '@' in your email.");
                return; // Stop the signup process
            }

            // Validate password length
            if (password.length() < 3) {
                showAlert("Sign Up Error", "Password must be at least 3 characters long.");
                return;
            }

            // Call the DatabaseService signUp method
            String result = dbService.signUp(username, password, email);

            // Show feedback based on the result
            if (result.contains("successful")) {
                showAlert("Sign Up", result);
                primaryStage.setScene(createInitialScene(primaryStage)); // Switch back to initial scene
                primaryStage.centerOnScreen();
            } else {
                showAlert("Sign Up Error", result); // Show error message
            }
        });

        Button backButton = new Button("Back");
        backButton.getStyleClass().add("button");
        backButton.setOnAction(e -> primaryStage.setScene(createInitialScene(primaryStage)));

        signUpLayout.getChildren().addAll(signUpTitle, usernameField, passwordField, emailField, signUpButton, backButton);

        //return new Scene(signUpLayout, 400, 400);
        Scene scene = new Scene(signUpLayout, 500, 400);
        scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
        return scene;
    }

    public ImageView loadMoviePoster(String imageName) {
        String imagePath = getClass().getResource("/images/" + imageName).toExternalForm();
        System.out.println("Loading image from: " + imagePath); // Debugging
        Image image = new Image(imagePath);
        ImageView imageView = new ImageView(image);
        imageView.setFitWidth(300);
        imageView.setPreserveRatio(true);
        return imageView;
    }

    private Scene createCalendarScene(Stage primaryStage) {
        // Create title
        Label titleLabel = new Label("MerryStream");
        titleLabel.setStyle("-fx-font-size: 33px; -fx-font-weight: bold; -fx-font-style: italic; -fx-text-fill: #ff4500; -fx-padding: 5px 0 5px 0;");

        // Create subtitle
        Label subtitleLabel = new Label("Advent Calendar with Christmas Movies<3");
        subtitleLabel.setStyle("-fx-font-size: 20px; -fx-text-fill: #ec6666; -fx-font-style: italic; -fx-padding: 0px;");

        // Create UI components
        GridPane calendarGrid = new GridPane();
        calendarGrid.getStyleClass().add("grid-pane"); // Add CSS class
        calendarGrid.setHgap(10); // Horizontal spacing
        calendarGrid.setVgap(10); // Vertical spacing
        calendarGrid.setAlignment(Pos.CENTER); // Center the calendar

        for (int day = 1; day <= 24; day++) {
            Button dayButton = new Button("Day " + day);
            dayButton.getStyleClass().add("calendar-button");
            int finalDay = day;
            dayButton.setOnAction(e -> {
                String movieInfo = dbService.getMovieForDay(finalDay);
                String[] details = movieInfo.split("\n"); // Split the details into Title, Genre, and Description
                String title = details.length > 0 ? details[0].replace("Title: ", "") : "N/A";
                String genre = details.length > 1 ? details[1].replace("Genre: ", "") : "N/A";
                String description = details.length > 2 ? details[2].replace("Description: ", "") : "N/A";

                // Dynamically construct the image file name
                String imageFile = "movie" + finalDay + ".jpg";

                // Pass the imageFile to the createMovieDetailsScene method
                primaryStage.setScene(createMovieDetailsScene(primaryStage, title, genre, description, imageFile, finalDay));
                primaryStage.sizeToScene(); // Resize the stage to fit the content
                primaryStage.centerOnScreen(); // Center the stage on the screen
            });



            calendarGrid.add(dayButton, (day - 1) % 4, (day - 1) / 4);
        }

        VBox layout = new VBox(20);
        layout.setStyle("-fx-background-color: #ffcccc;");
        layout.setPadding(new Insets(20));
        layout.setAlignment(Pos.TOP_CENTER);
        layout.getChildren().addAll(titleLabel, subtitleLabel, calendarGrid);

        // Create scene
        //return new Scene(layout, 600, 700);
        Scene calendarScene = new Scene(layout, 650, 750);
        calendarScene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm()); // Attach the CSS
        return calendarScene;
    }

    private Scene createMovieDetailsScene(Stage primaryStage, String title, String genre, String description, String imageFile, int day) {
        VBox layout = new VBox(20); // Vertical spacing
        layout.setStyle("-fx-background-color: #ffcccc; -fx-padding: 20px;");
        layout.setAlignment(Pos.TOP_CENTER);

        // Day Label
        Label dayLabel = new Label("Movie for Day " + day);
        dayLabel.setStyle("-fx-font-size: 17px; -fx-font-style: italic; -fx-text-fill: #0a3501;");


        // Title Label
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-font-style: italic; -fx-text-fill: #ff4500;");

        // Movie Poster
        ImageView posterImage = loadMoviePoster(imageFile);

        // Genre Label
        Label genreLabel = new Label("Genre: " + genre);
        genreLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: #0a3501;");

        // Description Label
        Label descriptionLabel = new Label("Description: " + description);
        descriptionLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: #0a3501;");

        // Back Button
        Button backButton = new Button("Back");
        backButton.setStyle("-fx-font-size: 14px; -fx-background-color: #175c00; -fx-text-fill: #ffffff; -fx-padding: 10px;");
        backButton.setOnAction(e -> {
            primaryStage.setScene(createCalendarScene(primaryStage));
            primaryStage.sizeToScene();
            primaryStage.centerOnScreen();


        });

        // Add components to layout in the desired order
        layout.getChildren().addAll(dayLabel, titleLabel, posterImage, genreLabel, descriptionLabel, backButton);

        return new Scene(layout, 900, 750);
    }


    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    @Override
    public void stop() {
        // Ensure database connection is closed when application exits
        if (dbService != null) {
            dbService.closeConnection();
        }
    }

    public static void main(String[] args) {
        System.out.println("Launching application");
        launch(args);
    }
}

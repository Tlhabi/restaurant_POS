package com.example.foodrestaurantsystem;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        // Load users from text file
        Login.loadUsers();  // Just changed from LoginManager to Login

        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/foodrestaurantsystem/login.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 400, 400);
        stage.setTitle("Sbijo Eats - Login");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
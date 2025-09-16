package com.biblequiz;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            // Load the SplashScreen first
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/biblequiz/view/SplashScreen.fxml"));
            Parent splashRoot = loader.load();
            Scene splashScene = new Scene(splashRoot);
            primaryStage.setScene(splashScene);
            primaryStage.setTitle("Bible Quiz");
            primaryStage.setResizable(true);
            primaryStage.setMaximized(true);
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}

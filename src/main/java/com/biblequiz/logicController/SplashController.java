package com.biblequiz.logicController;

import com.biblequiz.model.User;
import com.biblequiz.util.UserManager;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class SplashController implements Initializable {

    @FXML
    private StackPane splashRoot;

    @FXML
    private ImageView splashIcon;
    private String currentUsername ="Player 1";

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Load splash image
        splashIcon.setImage(new Image(getClass().getResourceAsStream("/com/biblequiz/images/splashLogo.png")));

        entranceAnimation();
    }

    @FXML
    public void entranceAnimation() {
        // Initial off-screen position and zero opacity
        splashIcon.setOpacity(0);
        splashIcon.setTranslateY(50);  // Start below
        splashIcon.setScaleX(0.8);     // Slightly zoomed out
        splashIcon.setScaleY(0.8);

        // Fade In
        FadeTransition fadeIn = new FadeTransition(Duration.seconds(1.5), splashIcon);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);

        // Slide Up
        TranslateTransition slideUp = new TranslateTransition(Duration.seconds(2.5), splashIcon);
        slideUp.setFromY(50);
        slideUp.setToY(0);

        // Zoom In
        ScaleTransition zoomIn = new ScaleTransition(Duration.seconds(3.5), splashIcon);
        zoomIn.setFromX(0.8);
        zoomIn.setFromY(0.8);
        zoomIn.setToX(1.0);
        zoomIn.setToY(1.0);

        // Group Entrance Animations
        ParallelTransition entrance = new ParallelTransition(fadeIn, slideUp, zoomIn);

        // Pause
        PauseTransition pauseAfterEntrance = new PauseTransition(Duration.seconds(1.2));

        // Pulse
        ScaleTransition pulse = createPulseAnimation();

        // Pause
        PauseTransition pauseAfterPulse = new PauseTransition(Duration.seconds(1.2));


        // Sequence All Animations
        SequentialTransition sequence = new SequentialTransition(
                entrance,
                pauseAfterEntrance,
                pulse,
                pauseAfterPulse
        );

        sequence.setOnFinished(event -> {
           fadeOut();
        });

        sequence.play();
    }

    private ScaleTransition createPulseAnimation() {
        ScaleTransition pulse = new ScaleTransition(Duration.seconds(0.8), splashIcon);
        pulse.setFromX(1.0);
        pulse.setFromY(1.0);
        pulse.setToX(1.1);
        pulse.setToY(1.1);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(4); // Pulses 2 times (since it's auto-reversing)
        return pulse;
    }


    private void fadeOut() {
        FadeTransition fade = new FadeTransition(Duration.seconds(1), splashRoot);
        fade.setFromValue(1.0);
        fade.setToValue(0.0);
        fade.setOnFinished(event -> loadHomePage());
        fade.play();
    }

    private void showToast(String message) {
        Label toast = new Label(message);
        toast.setStyle("-fx-background-color: #FF4444; -fx-text-fill: white; -fx-padding: 10px; -fx-background-radius: 10;");
        toast.setOpacity(0);
        StackPane.setMargin(toast, new Insets(20));
        splashRoot.getChildren().add(toast);

        FadeTransition fadeIn = new FadeTransition(Duration.seconds(0.5), toast);
        fadeIn.setToValue(1);
        fadeIn.setOnFinished(e -> {
            PauseTransition pause = new PauseTransition(Duration.seconds(3));
            pause.setOnFinished(ev -> {
                FadeTransition fadeOut = new FadeTransition(Duration.seconds(0.5), toast);
                fadeOut.setToValue(0);
                fadeOut.setOnFinished(evt -> splashRoot.getChildren().remove(toast));
                fadeOut.play();
            });
            pause.play();
        });

        fadeIn.play();
    }

    private void loadHomePage() {
        Platform.runLater(() -> {
            try {
                List<User> users = UserManager.loadUsers();
                if (users == null || users.isEmpty()) {
                    showToast("No user data found.");
                    return;
                }
                User currentUser = users.get(0);

                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/biblequiz/view/Homepage.fxml"));
                Parent homeRoot = loader.load();
                HomepageController controller = loader.getController();
                controller.setCurrentUser(currentUser);

                Stage stage = (Stage) splashRoot.getScene().getWindow();
                stage.setScene(new Scene(homeRoot));
                stage.setResizable(true);
                stage.setMaximized(true);
                stage.show();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}

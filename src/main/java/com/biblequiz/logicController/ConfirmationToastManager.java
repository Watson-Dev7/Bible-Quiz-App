package com.biblequiz.logicController;

import com.biblequiz.util.BackgroundBlurManager;
import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.function.Consumer;

public class ConfirmationToastManager {

    private static void buttonEffect(Button button) {
        ScaleTransition zoomIn = new ScaleTransition(Duration.millis(150), button);
        zoomIn.setToX(1.2);
        zoomIn.setToY(1.2);

        ScaleTransition zoomOut = new ScaleTransition(Duration.millis(150), button);
        zoomOut.setToX(1.0);
        zoomOut.setToY(1.0);

        button.setOnMouseEntered(e -> zoomIn.playFromStart());
        button.setOnMouseExited(e -> zoomOut.playFromStart());
    }

    public static void showConfirmation(VBox backgroundPane, StackPane popupPane, String message, Runnable onConfirm, Runnable onCancel) {
        VBox toast = new VBox(20);
        toast.setPadding(new Insets(30));
        toast.setMaxSize(400,400);
        toast.setAlignment(Pos.CENTER);
        //toast.setStyle("-fx-background-color: #36454F; -fx-background-radius: 15; -fx-effect: dropshadow(gaussian, black, 8, 0.5, 0, 2);");
        toast.setStyle("-fx-background-color: linear-gradient(from 0% 0% to 100% 100%, rgba(70,70,70,0.8), rgba(40,40,40,0.5));" +
                "-fx-background-radius: 10;" +
                "-fx-border-color: rgba(255,255,255,0.3);" +
                "-fx-border-width: 1;" +
                "-fx-border-radius: 10;" +
                "-fx-font-size: 16px;" +
                "-fx-font-family: Poppins;" +
                "-fx-text-fill: white;" +
                "-fx-padding: 10 10;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 6, 0.3, 0, 2);");

        // Optional image/icon
        ImageView icon = new ImageView(new Image(ConfirmationToastManager.class.getResource("/com/biblequiz/images/poudyFace.png").toExternalForm()));
        icon.setFitHeight(200);
        icon.setFitWidth(200);

        Label prompt = new Label(message);
        prompt.setStyle("-fx-text-fill: white; -fx-font-size: 16px;");
        prompt.setWrapText(true);
        prompt.setFont(Font.font("Poppins", FontWeight.BOLD, 16));

        HBox buttons = new HBox(20);
        buttons.setAlignment(Pos.CENTER);

        Button yesBtn = new Button("Yes");
        yesBtn.setStyle("-fx-background-color: #e53935; -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 10; -fx-padding:10, 20;");
        buttonEffect(yesBtn);
        yesBtn.setOnAction(e -> {
            popupPane.getChildren().remove(toast);
            BackgroundBlurManager.removeBlur(backgroundPane);
            if (onConfirm != null) onConfirm.run();
        });

        Button noBtn = new Button("No");
        noBtn.setStyle("-fx-background-color: #43a047; -fx-text-fill: white; -fx-font-size: 14px; -fx-background-radius: 10; -fx-padding:10, 20;");
        buttonEffect(noBtn);
        noBtn.setOnAction(e -> {
            popupPane.getChildren().remove(toast);
            BackgroundBlurManager.removeBlur(backgroundPane);
            if (onCancel != null) onCancel.run();
        });

        buttons.getChildren().addAll(yesBtn, noBtn);
        toast.getChildren().addAll(icon, prompt, buttons);
        popupPane.getChildren().add(toast);
        StackPane.setAlignment(toast, Pos.CENTER);
        BackgroundBlurManager.applyBlur(backgroundPane);
        playFadeIn(toast);
    }

    private static void playFadeIn(Pane pane) {
        FadeTransition fade = new FadeTransition(Duration.millis(400), pane);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }
}


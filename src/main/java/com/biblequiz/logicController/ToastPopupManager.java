package com.biblequiz.logicController;


import com.biblequiz.logicController.HomepageController;
import com.biblequiz.model.User;
import com.biblequiz.util.BackgroundBlurManager;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.TranslateTransition;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import java.util.Random;


public class ToastPopupManager {

    private static void buttonEffect(Button button) {
        ScaleTransition zoomIn = new ScaleTransition(Duration.millis(150), button);
        zoomIn.setToX(1.1);
        zoomIn.setToY(1.1);

        ScaleTransition zoomOut = new ScaleTransition(Duration.millis(150), button);
        zoomOut.setToX(1.0);
        zoomOut.setToY(1.0);

        button.setOnMouseEntered(e -> zoomIn.playFromStart());
        button.setOnMouseExited(e -> zoomOut.playFromStart());
    }

    public static void showResultToast(VBox backgroundPane, Pane popupPane, int score, int total, int timeSpent, User user) {
        VBox toast = new VBox(20);
        toast.setAlignment(Pos.CENTER);
        toast.setStyle("-fx-background-color: #36454f; -fx-background-radius: 20; -fx-padding: 30;");

        int earnedXp = score * 10; // Store temporarily


        // 🎯 Add image based on score
        String imagePath = getImagePath(score);
        ImageView imageView = new ImageView(new javafx.scene.image.Image(
                ToastPopupManager.class.getResourceAsStream(imagePath)
        ));
        imageView.setFitHeight(240);
        imageView.setFitWidth(120);
        imageView.setPreserveRatio(true);
        playBounceAnimation(imageView);

        Label title = new Label(getTitle(score));
        title.setStyle("-fx-text-fill: gold; -fx-font-size: 24px; -fx-font-weight: bold;");

        Label subtitle = new Label(getSubtitle(score));
        subtitle.setStyle("-fx-text-fill: white; -fx-font-size: 16px;");

        Label paceLabel = new Label(getPaceTitle(timeSpent, total));
        paceLabel.setStyle("-fx-text-fill: #03A9F4; -fx-font-size: 16px; -fx-font-style: italic;");

        HBox stats = new HBox(20);
        stats.setAlignment(Pos.CENTER);
        stats.getChildren().addAll(
                makeStat("TOTAL XP", "⚡ " + earnedXp),
                makeStat("ACCURACY", (score * 100 / total) + "%"),
                makeStat("TIME", (timeSpent / 60) + ":" + String.format("%02d", timeSpent % 60))
        );

        Button claimBtn = new Button("CLAIM XP");
        claimBtn.setStyle("-fx-background-color: #29b6f6; -fx-text-fill: white; -fx-font-size: 16px; -fx-background-radius: 10; -fx-padding: 10, 20;");
        buttonEffect(claimBtn);
        claimBtn.setOnAction(e -> {
            user.addXp(earnedXp);
            popupPane.getChildren().remove(toast);
            showLevelToast(backgroundPane, popupPane, user);
        });

        toast.getChildren().addAll(imageView, title, subtitle, paceLabel, stats, claimBtn);
        popupPane.getChildren().add(toast);
        StackPane.setAlignment(toast, Pos.CENTER);
        playToastAnimation(toast);
    }

    public static void showLevelToast(VBox backgroundPane, Pane popupPane, User currentUser) {
        VBox toast = new VBox(20);
        toast.setAlignment(Pos.CENTER);
        toast.setStyle("-fx-background-color: #36454f; -fx-background-radius: 20; -fx-padding: 30;");

        Label levelLabel = new Label("Level " + currentUser.getLevel());
        levelLabel.setStyle("-fx-text-fill: white; -fx-font-size: 28px;");

        Label titleLabel = new Label(getTitleForLevel(currentUser.getLevel()));
        titleLabel.setStyle("-fx-text-fill: #00ced1; -fx-font-size: 20px;");


        Button continueBtn = new Button("CONTINUE");
        Image image = new Image("/com/biblequiz/images/homeIcon.png");
        ImageView icon = new ImageView(image);
        icon.setFitWidth(20);
        icon.setFitHeight(20);
        continueBtn.setGraphic(icon);
        continueBtn.setStyle("-fx-background-color: #43a047; -fx-text-fill: white; -fx-font-size: 16px; -fx-background-radius: 12; -fx-padding: 10 20; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 6, 0.3, 0, 2);");
        buttonEffect(continueBtn);
        continueBtn.setOnAction(e -> {
            try {
                FXMLLoader loader = new FXMLLoader(ToastPopupManager.class.getResource("/com/biblequiz/view/Homepage.fxml"));
                StackPane homeRoot = loader.load();
                HomepageController homeController = loader.getController();
                homeController.setCurrentUser(currentUser);

                Stage stage = (Stage) popupPane.getScene().getWindow();
                stage.setScene(new Scene(homeRoot));
                stage.setMaximized(true);
                stage.show();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        toast.getChildren().addAll(levelLabel, titleLabel, continueBtn);
        popupPane.getChildren().add(toast);
        StackPane.setAlignment(toast, Pos.CENTER);
        playToastAnimation(toast);
    }

    //Out of Hearts toast
    public static void showOutOfHeartsToast(VBox backgroundPane, StackPane popupPane, User user, Runnable onContinueQuiz) {
        VBox toast = new VBox(20);
        toast.setAlignment(Pos.CENTER);
        toast.setMaxSize(400, 700);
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

        // Top image
        ImageView imageView = new ImageView(new javafx.scene.image.Image(
                ToastPopupManager.class.getResourceAsStream("/com/biblequiz/images/heartLoss.png")
        ));
        imageView.setFitHeight(200);
        imageView.setFitWidth(150);
        imageView.setPreserveRatio(true);
        playBounceAnimation(imageView);

        Label title = new Label("Sorry, you have run out of hearts");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold;");

        Label countdownLabel = new Label();
        countdownLabel.setStyle("-fx-text-fill: gold; -fx-font-size: 18px;");

        // Home button (always available)
        Button homeBtn = new Button("HOME");
        Image image = new Image("/com/biblequiz/images/homeIcon.png");
        ImageView icon = new ImageView(image);
        icon.setFitWidth(20);
        icon.setFitHeight(20);
        homeBtn.setGraphic(icon);
        homeBtn.setStyle("-fx-background-color: #29b6f6; -fx-text-fill: white; -fx-font-size: 16px; -fx-background-radius: 12; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 6, 0.3, 0, 2);");
        buttonEffect(homeBtn);
        homeBtn.setOnAction(e ->{
            popupPane.getChildren().remove(toast);
            BackgroundBlurManager.removeBlur(backgroundPane);
            returnToHome(backgroundPane, user);});

        // Continue button (only active after regen)
        Button continueBtn = new Button("CONTINUE");
        Image buttonIcon = new Image("/com/biblequiz/images/playIcon.png");
        ImageView contIcon = new ImageView(buttonIcon);
        contIcon.setFitWidth(20);
        contIcon.setFitHeight(20);
        continueBtn.setGraphic(contIcon);
        continueBtn.setStyle("-fx-background-color: #43a047; -fx-text-fill: white; -fx-font-size: 16px; -fx-background-radius: 12; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 6, 0.3, 0, 2);");
        buttonEffect(continueBtn);
        continueBtn.setDisable(true); // initially disabled
        continueBtn.setOnAction(e -> {
            popupPane.getChildren().remove(toast);
            BackgroundBlurManager.removeBlur(backgroundPane);
            if (onContinueQuiz != null) onContinueQuiz.run();
        });

        toast.getChildren().addAll(imageView, title, countdownLabel, homeBtn, continueBtn);
        popupPane.getChildren().add(toast);
        StackPane.setAlignment(toast, Pos.CENTER);
        BackgroundBlurManager.applyBlur(backgroundPane);
        playToastAnimation(toast);

        // Countdown logic
        long regenInterval = 5 * 60 * 1000; // Example: 5 minutes
        Timeline countdown = new Timeline(
                new KeyFrame(Duration.seconds(1), ev -> {
                    long timeLeft = regenInterval - (System.currentTimeMillis() - user.getLastHeartRegenTime());
                    if (timeLeft > 0) {
                        long minutes = timeLeft / 60000;
                        long seconds = (timeLeft / 1000) % 60;
                        countdownLabel.setText(String.format("Next heart in %02d:%02d", minutes, seconds));
                    } else {
                        // Regen
                        user.setHearts(user.getHearts() + 1);
                        user.setLastHeartRegenTime(System.currentTimeMillis());
                        countdownLabel.setText("A new heart has been added! ❤️");
                        continueBtn.setDisable(false);
                    }
                })
        );
        countdown.setCycleCount(Animation.INDEFINITE);
        countdown.play();
    }

    //Quit game toast
    public static void showQuitToast(VBox backgroundPane, StackPane popupPane, User user) {
        VBox toast = new VBox(20);
        toast.setAlignment(Pos.CENTER);
        toast.setMaxSize(400, 700);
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

        ImageView imageView = new ImageView(new javafx.scene.image.Image(
                ToastPopupManager.class.getResourceAsStream("/com/biblequiz/images/exitIcon.png")
        ));
        imageView.setFitHeight(200);
        imageView.setFitWidth(150);
        imageView.setPreserveRatio(true);

        Label title = new Label("You quit the game. Your progress has been lost.");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-wrap-text: true;");

        Button homeBtn = new Button("HOME");
        Image image = new Image("/com/biblequiz/images/homeIcon.png");
        ImageView icon = new ImageView(image);
        icon.setFitWidth(20);
        icon.setFitHeight(20);
        homeBtn.setGraphic(icon);
        homeBtn.setStyle("-fx-background-color: #e53935; -fx-text-fill: white; -fx-font-size: 16px; -fx-background-radius: 12; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 6, 0.3, 0, 2);");
        buttonEffect(homeBtn);
        homeBtn.setOnAction(e -> {
            popupPane.getChildren().remove(toast);
            BackgroundBlurManager.removeBlur(backgroundPane);
            returnToHome(backgroundPane, user);});

        toast.getChildren().addAll(imageView, title, homeBtn);
        popupPane.getChildren().add(toast);
        StackPane.setAlignment(toast, Pos.CENTER);
        BackgroundBlurManager.applyBlur(backgroundPane);
        playToastAnimation(toast);
    }

    private static VBox makeStat(String label, String value) {
        VBox box = new VBox(5);
        box.setAlignment(Pos.CENTER);
        box.setStyle("-fx-background-color: #333; -fx-background-radius: 10; -fx-padding: 10; -fx-min-width: 100;");

        Label l = new Label(label);
        l.setStyle("-fx-text-fill: white; -fx-font-size: 12px;");

        Label v = new Label(value);
        v.setStyle("-fx-text-fill: #00e676; -fx-font-size: 18px; -fx-font-weight: bold;");

        box.getChildren().addAll(l, v);
        return box;
    }

    private static void playToastAnimation(Node node) {
        FadeTransition fade = new FadeTransition(Duration.millis(500), node);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }

    private static String getPaceTitle(int timeSpent, int totalQuestions) {
        int avgPerQuestion = timeSpent / totalQuestions;

        if (avgPerQuestion <= 10) return "🏃‍♂️ Fast Finisher";
        else if (avgPerQuestion <= 20) return "⚡ Quick Thinker";
        else return "🧠 Deliberate Thinker";
    }


    private static String getTitle(int score) {
        if (score == 15) return "Are you even human?!!!";
        if (score >= 13) return "Try to stay humble.";
        if (score >= 10) return "Great effort!";
        if (score >= 6) return "You're getting there!";
        return "Keep practicing!";
    }

    private static String getSubtitle(int score) {
        if (score == 15) return "Scientists should study that beautiful brain of yours.";
        if (score >= 13) return "You earned an enviable amount of XP.";
        if (score >= 10) return "Solid performance!";
        if (score >= 6) return "You're learning fast.";
        return "Stick with it and you'll improve.";
    }

    private static String getImagePath(int score) {
        if (score == 15) return "/com/biblequiz/images/shockedIcon.png";
        if (score >= 13) return "/com/biblequiz/images/surprisedMonkey.png";
        if (score >= 10) return "/com/biblequiz/images/excitedIcon.png";
        if (score >= 6) return "/com/biblequiz/images/thumbsUp.png";
        return "/com/biblequiz/images/poudyFace.png";
    }

    private static String getTitleForLevel(int level) {
        return switch (level) {
            case 0, 1 -> "Apprentice";
            case 2 -> "Disciple";
            case 3 -> "Scholar";
            case 4 -> "Sage";
            case 5 -> "Master";
            case 6 -> "Legend";
            default -> "Learner";
        };
    }

    private static void playBounceAnimation(Node node) {
        ScaleTransition pulse = new ScaleTransition(Duration.seconds(1.5), node);
        pulse.setFromX(1.0);
        pulse.setFromY(1.0);
        pulse.setToX(1.1);
        pulse.setToY(1.1);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(ScaleTransition.INDEFINITE);
        pulse.play();
    }

    private static void returnToHome(Parent root, User currentUser) {
        try {
            FXMLLoader loader = new FXMLLoader(ToastPopupManager.class.getResource("/com/biblequiz/view/Homepage.fxml"));
            StackPane homeRoot = loader.load();
            HomepageController homeController = loader.getController();
            homeController.setCurrentUser(currentUser);

            Stage stage = (Stage) root.getScene().getWindow();
            stage.setScene(new Scene(homeRoot));
            stage.setMaximized(true);
            stage.show();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}






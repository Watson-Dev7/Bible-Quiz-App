package com.biblequiz.logicController;

import com.biblequiz.model.User;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Circle;

public class TopBarController {

    @FXML private StackPane xpContainer;
    @FXML private Region spacer;
    @FXML private HBox topBar;

    @FXML private Circle xpProgressCircle,xpBackgroundCircle;
    @FXML private Label xpPercentageLabel;

    @FXML private Label levelLabel;
    @FXML private Label levelTitleLabel;

    @FXML private ImageView heartImage;
    @FXML private Label heartCountLabel;

    @FXML private ImageView profileIcon;

    private static final int XP_PER_LEVEL = 1200;

    public void setCurrentUser(User user) {
        // XP listener
        user.addXpListener((newXp, newLevel) -> {
            double progress = (double) newXp % XP_PER_LEVEL / XP_PER_LEVEL;
            updateXpCircle(progress);
            xpPercentageLabel.setText((int)(progress * 100) + "%");
            levelLabel.setText("Level " + newLevel);
            levelTitleLabel.setText(getLevelTitle(newLevel));
        });

        // Heart listener
        user.addHeartListener(newHeartCount -> {
            heartCountLabel.setText(String.valueOf(newHeartCount));
        });

        // Initial setup
        double progress = (double) user.getXp() % XP_PER_LEVEL / XP_PER_LEVEL;
        updateXpCircle(progress);
        xpPercentageLabel.setText((int)(progress * 100) + "%");
        levelLabel.setText("Level " + user.getLevel());
        levelTitleLabel.setText(getLevelTitle(user.getLevel()));
        heartCountLabel.setText(String.valueOf(user.getHearts()));
    }



    public void setHeartCount(int count) {
        heartCountLabel.setText(String.valueOf(count));
    }

    public int getHeartCount() {
        return Integer.parseInt(heartCountLabel.getText());
    }



    private void updateXpCircle(double progress) {
        double radius = xpProgressCircle.getRadius();
        double circumference = 2 * Math.PI * radius;
        xpProgressCircle.getStrokeDashArray().setAll(circumference);
        xpProgressCircle.setStrokeDashOffset((1 - progress) * circumference);
    }

    @FXML
    public void initialize() {
        heartImage.setImage(new Image(getClass().getResource("/com/biblequiz/images/heartIcon (1).png").toExternalForm()));
        profileIcon.setImage(new Image(getClass().getResource("/com/biblequiz/images/userIcon.png").toExternalForm()));

        // Optional: initialize with 0%
        updateXpCircle(0.0);
        xpPercentageLabel.setText("0%");
        levelLabel.setText("");
        levelTitleLabel.setText("");
        heartCountLabel.setText("5"); // Or default hearts
    }

    private String getLevelTitle(int level) {
        return switch (level) {
            case 1 -> "Apprentice";
            case 2 -> "Disciple";
            case 3 -> "Scholar";
            case 4 -> "Sage";
            case 5 -> "Master";
            case 6 -> "Legend";
            default -> "Learner";
        };
    }

}

package com.biblequiz.logicController;

import com.biblequiz.model.User;
import com.biblequiz.model.Verse;
import com.biblequiz.util.BlurredBackgroundManager;
import com.biblequiz.util.UserManager;
import com.biblequiz.util.VerseLoader;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class HomepageController implements Initializable {

    @FXML private StackPane homeRoot, box1, box2, box3;
    @FXML private VBox backgroundPane; // main quiz UI container
    @FXML private StackPane popupPane; // empty pane for popups
    @FXML private ImageView bibleBanner;
    @FXML private GridPane gridSection;
    @FXML private AnchorPane topBarPlaceholder;
    @FXML private HBox topBar;
    @FXML private Button playButton, quitButton;
    @FXML private TopBarController topBarController;
    @FXML private Label verseTextLabel, verseReferenceLabel;
    @FXML private StackPane carouselPane;
    @FXML private ImageView carouselImageView;
    private BlurredBackgroundManager blurredBackgroundManager;
    private User currentUser;
    private String currentUsername = "Player1"; // default
    private List<Verse> verseList;
    private int currentVerseIndex = 0;
    private List<Image> carouselImages = new ArrayList<>();
    private int currentImageIndex = 0;


    @Override
    public void initialize(URL location, ResourceBundle resources) {
        bibleBanner.setImage(new Image(getClass().getResourceAsStream("/com/biblequiz/images/splashLogo.png")));

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/biblequiz/view/TopBar.fxml"));
            Node topBarNode = loader.load();
            topBarController = loader.getController();
            topBarPlaceholder.getChildren().setAll(topBarNode);
        } catch (IOException e) {
            e.printStackTrace();
        }

        System.out.println("Top bar injected: " + (topBarController != null));
        // UI Effects
        gridZoomEffect(box1);
        gridZoomEffect(box2);
        gridZoomEffect(box3);
        buttonEffect(playButton);
        buttonEffect(quitButton);
        animateBanner();

        //Verse initialisation
        loadVerses();
        startVerseRotation();

        //carousel
        startImageCarousel();

        // Load user XP
        loadUserProgress();
        blurredBackgroundManager = new BlurredBackgroundManager(homeRoot, "/com/biblequiz/images/natureBack.png", true, 15);
    }

    @FXML
    public void initialize() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/biblequiz/view/TopBar.fxml"));
            Node topBarNode = loader.load();
            topBarController = loader.getController();
            topBarPlaceholder.getChildren().setAll(topBarNode);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    //Moment Verses
    private void loadVerses() {
        verseList = VerseLoader.loadVerses();
        if (!verseList.isEmpty()) {
            displayVerse(verseList.get(0));
        }
    }

    private void displayVerse(Verse verse) {
        verseTextLabel.setText(verse.getText());
        verseReferenceLabel.setText("- " + verse.getReference());
    }

    private void startVerseRotation() {
        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(10), e -> {
            currentVerseIndex = (currentVerseIndex + 1) % verseList.size();
            displayVerse(verseList.get(currentVerseIndex));
        }));
        timeline.setCycleCount(Animation.INDEFINITE);
        timeline.play();
    }

    //Carousel Images
    private void startImageCarousel() {
        loadCarouselImages();

        if (carouselImages.isEmpty()) return;

        carouselImageView.setImage(carouselImages.get(0));

        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(5), event -> {
            currentImageIndex = (currentImageIndex + 1) % carouselImages.size();
            Image nextImage = carouselImages.get(currentImageIndex);
            animateImageChange(nextImage);
        }));

        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    private void loadCarouselImages() {
        try {

            carouselImages.add(new Image(getClass().getResource("/com/biblequiz/images/carousel_resized/slide8.png").toExternalForm()));
            carouselImages.add(new Image(getClass().getResource("/com/biblequiz/images/carousel_resized/slide9.png").toExternalForm()));
            carouselImages.add(new Image(getClass().getResource("/com/biblequiz/images/carousel_resized/slide10.png").toExternalForm()));
            carouselImages.add(new Image(getClass().getResource("/com/biblequiz/images/carousel_resized/slide11.png").toExternalForm()));
            carouselImages.add(new Image(getClass().getResource("/com/biblequiz/images/carousel_resized/slide12.png").toExternalForm()));
            carouselImages.add(new Image(getClass().getResource("/com/biblequiz/images/carousel_resized/slide14.png").toExternalForm()));
            carouselImages.add(new Image(getClass().getResource("/com/biblequiz/images/carousel_resized/slide15.png").toExternalForm()));
            carouselImages.add(new Image(getClass().getResource("/com/biblequiz/images/carousel_resized/slide16.png").toExternalForm()));
            carouselImages.add(new Image(getClass().getResource("/com/biblequiz/images/carousel_resized/slide17.png").toExternalForm()));
            carouselImages.add(new Image(getClass().getResource("/com/biblequiz/images/carousel_resized/slide18.png").toExternalForm()));
            carouselImages.add(new Image(getClass().getResource("/com/biblequiz/images/carousel_resized/slide19.png").toExternalForm()));
            carouselImages.add(new Image(getClass().getResource("/com/biblequiz/images/carousel_resized/slide20.png").toExternalForm()));
            carouselImages.add(new Image(getClass().getResource("/com/biblequiz/images/carousel_resized/slide21.png").toExternalForm()));
            carouselImages.add(new Image(getClass().getResource("/com/biblequiz/images/carousel_resized/slide22.png").toExternalForm()));
            // Add more as needed
        } catch (Exception e) {
            System.out.println("Error loading carousel images: " + e.getMessage());
        }
    }

    private void animateImageChange(Image newImage) {
        FadeTransition fadeOut = new FadeTransition(Duration.millis(500), carouselImageView);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);
        fadeOut.setOnFinished(event -> {
            carouselImageView.setImage(newImage);
            FadeTransition fadeIn = new FadeTransition(Duration.millis(500), carouselImageView);
            fadeIn.setFromValue(0.0);
            fadeIn.setToValue(1.0);
            fadeIn.play();
        });
        fadeOut.play();
    }

    // Sets current user and also updates top bar if controller is available
    public void setCurrentUser(User user) {
        this.currentUser = user;
        this.currentUsername = user.getUsername();
        if (topBarController != null) {
            topBarController.setCurrentUser(user);
        }
        loadUserProgress(); // Update XP progress and labels
    }

    private void loadUserProgress() {

        if (currentUser != null) {
            currentUser.regenerateHearts();

            // Update top bar
            if (topBarController != null) {
                topBarController.setCurrentUser(currentUser);
            }
            UserManager.saveUsers();
        }
    }

    private void animateBanner() {
        ScaleTransition pulse = new ScaleTransition(Duration.seconds(1.5), bibleBanner);
        pulse.setFromX(1.0);
        pulse.setFromY(1.0);
        pulse.setToX(1.1);
        pulse.setToY(1.1);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(ScaleTransition.INDEFINITE);
        pulse.play();
    }

    private void gridZoomEffect(StackPane box) {
        ScaleTransition zoomIn = new ScaleTransition(Duration.millis(150), box);
        zoomIn.setToX(1.1);
        zoomIn.setToY(1.1);

        ScaleTransition zoomOut = new ScaleTransition(Duration.millis(150), box);
        zoomOut.setToX(1.0);
        zoomOut.setToY(1.0);

        box.setOnMouseEntered(e -> zoomIn.playFromStart());
        box.setOnMouseExited(e -> zoomOut.playFromStart());
    }

    private void buttonEffect(Button button) {
        ScaleTransition zoomIn = new ScaleTransition(Duration.millis(150), button);
        zoomIn.setToX(1.1);
        zoomIn.setToY(1.1);

        ScaleTransition zoomOut = new ScaleTransition(Duration.millis(150), button);
        zoomOut.setToX(1.0);
        zoomOut.setToY(1.0);

        button.setOnMouseEntered(e -> zoomIn.playFromStart());
        button.setOnMouseExited(e -> zoomOut.playFromStart());
    }

    private void showToast(String message) {
        Label toast = new Label(message);
        toast.setStyle("-fx-background-color: #FF4444; -fx-text-fill: white; -fx-padding: 10px; -fx-background-radius: 10;");
        toast.setOpacity(0);
        StackPane.setMargin(toast, new Insets(20));
        homeRoot.getChildren().add(toast);

        FadeTransition fadeIn = new FadeTransition(Duration.seconds(0.5), toast);
        fadeIn.setToValue(1);
        fadeIn.setOnFinished(e -> {
            PauseTransition pause = new PauseTransition(Duration.seconds(3));
            pause.setOnFinished(ev -> {
                FadeTransition fadeOut = new FadeTransition(Duration.seconds(0.5), toast);
                fadeOut.setToValue(0);
                fadeOut.setOnFinished(evt -> homeRoot.getChildren().remove(toast));
                fadeOut.play();
            });
            pause.play();
        });

        fadeIn.play();
    }

    @FXML
    public void handlePlay() {
        if (currentUser == null) {
            showToast("Error: Username not set.");
            return;
        }
        currentUser.regenerateHearts();
        if (currentUser.getHearts() <= 0) {
            showToast("Sorry, hearts are empty. You cannot play.");
            return;
        } else {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/biblequiz/view/QuizView.fxml"));
                Parent quizRoot = loader.load();

                // Pass current user to quiz controller
                QuizLogicController quizController = loader.getController();
                quizController.setCurrentUser(currentUser);
                quizController.setTopBarController(topBarController);

                Stage stage = (Stage) homeRoot.getScene().getWindow();
                stage.setScene(new Scene(quizRoot));
                stage.setResizable(true);
                stage.setMaximized(true);
                stage.show();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    public void handleQuit() {
        ConfirmationToastManager.showConfirmation(backgroundPane, popupPane,
                "Are you sure you want to leave so soon?",
                () -> Platform.exit(),
                () -> {}  // do nothing on cancel
        );
    }

}

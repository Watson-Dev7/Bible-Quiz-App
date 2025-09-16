package com.biblequiz.logicController;

import com.biblequiz.model.User;
import com.biblequiz.logicController.QuizLogicController.Question;
import com.biblequiz.util.BackgroundBlurManager;
import com.biblequiz.util.BlurredBackgroundManager;
import com.biblequiz.util.UserManager;
import com.google.gson.Gson;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.geometry.Pos;
import javafx.scene.control.Label;

import javafx.stage.Popup;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

public class QuizLogicController implements Initializable {

    @FXML private Label questionLabel;
    @FXML private ToggleButton optionA;
    @FXML private ToggleButton optionB;
    @FXML private ToggleButton optionC;
    @FXML private ToggleButton optionD;
    @FXML private Label questionNumLabel;
    @FXML private Label scoreLabel, heartCountLabel;
    @FXML private StackPane quizRoot, timerContainer;
    @FXML private VBox backgroundPane; // main quiz UI container
    @FXML private StackPane popupPane; // empty pane for popups
    @FXML private Button quitButton;
    @FXML private Circle progressCircle, backgroundCircle;
    @FXML private Label circularTimeLabel; // inside the circle
    @FXML private Button submitBtn;
    @FXML private VBox feedbackBox;
    @FXML private Label feedbackLabel;
    @FXML private Button continueBtn;
    @FXML private ImageView heartImage;
    private TopBarController topBarController;
    private BlurredBackgroundManager blurredBackgroundManager;
    private List<ToggleButton> options;
    private ToggleGroup optionGroup;
    private List<Question> questions;
    private int currentQuestionIndex = 0;
    private Question currentQuestion;
    private final double radius = 90; // match FXML
    private final double circumference = 2 * Math.PI * radius;
    private int score = 0;
    private Timeline timer;
    private int timePerQuestion = 30;
    private long quizStartTime;
    private int consecutiveCorrect = 0;
    private String currentUsername;
    private User currentUser;
    int heartsCount = 0;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        optionGroup = new ToggleGroup();
        options = Arrays.asList(optionA, optionB, optionC, optionD);

        for (ToggleButton btn : options) {
            btn.setToggleGroup(optionGroup);
            btn.setOnAction(this::handleOption); // quiz logic
            applyGlassStyle(btn); // default glass look
        }

// shimmer + selection style change
        addShimmerEffect(optionGroup);

// button effects (non-toggle)
        buttonEffect(quitButton);
        buttonEffect(submitBtn);
        buttonEffect(continueBtn);

// hover effects for toggle buttons
        toggleButtonEffect(optionA);
        toggleButtonEffect(optionB);
        toggleButtonEffect(optionC);
        toggleButtonEffect(optionD);

        loadQuestions();

        if (questions != null && !questions.isEmpty()) {
            loadQuestion();
        } else {
            System.err.println("Questions list is empty or failed to load");
        }

        optionGroup.selectedToggleProperty().addListener((obs, oldVal, newVal) -> {
            submitBtn.setDisable(newVal == null);
        });
        submitBtn.setOnAction(e -> verifyAnswer());
        continueBtn.setOnAction(e -> {
            FadeTransition fadeOut = new FadeTransition(Duration.millis(300), feedbackBox);
            fadeOut.setToValue(0);
            fadeOut.setOnFinished(ev -> {
                feedbackBox.setMouseTransparent(true);
                currentQuestionIndex++;
                loadQuestion();
                feedbackBox.setTranslateY(50.0);
            });
            fadeOut.play();
        });

        heartImage.setImage(new Image(getClass().getResourceAsStream("/com/biblequiz/images/heartIcon (1).png")));
        blurredBackgroundManager = new BlurredBackgroundManager(quizRoot, "/com/biblequiz/images/natureBack.png", true, 15);

    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
        //this.currentUsername = user.getUsername(); // optional if still needed
    }

    public void setTopBarController(TopBarController controller) {
        this.topBarController = controller;
    }


    private void loadQuestions() {
        quizStartTime = System.currentTimeMillis();

        try (InputStream input = getClass().getResourceAsStream("/com/biblequiz/data/converted_questions.json")) {
            if (input == null) {
                System.err.println("Could not find bible_questions.json in resources/com/biblequiz/data/");
                return;
            }
            Reader reader = new InputStreamReader(input, StandardCharsets.UTF_8);
            Question[] questionArray = new Gson().fromJson(reader, Question[].class);
            List<Question> allQuestions = Arrays.asList(questionArray);
            Collections.shuffle(allQuestions);
            questions = allQuestions.stream().limit(15).collect(Collectors.toList());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadQuestion() {
        if (currentQuestionIndex >= questions.size()) {
            endQuiz();
            return;
        }

        currentQuestion = questions.get(currentQuestionIndex);
        questionLabel.setText(currentQuestion.getQuestion());
        List<String> shuffled = new ArrayList<>(currentQuestion.getOptions());
        Collections.shuffle(shuffled);

        for (int i = 0; i < options.size(); i++) {
            ToggleButton btn = options.get(i);
            btn.setText(shuffled.get(i));
            btn.setSelected(false);
            btn.setDisable(false);
            applyGlassStyle(btn);  // reapply the glass style every time
        }

        optionGroup.selectToggle(null);
        startTimer();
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

    private void toggleButtonEffect(ToggleButton button) {
        ScaleTransition zoomIn = new ScaleTransition(Duration.millis(150), button);
        zoomIn.setToX(1.1);
        zoomIn.setToY(1.1);

        ScaleTransition zoomOut = new ScaleTransition(Duration.millis(150), button);
        zoomOut.setToX(1.0);
        zoomOut.setToY(1.0);

        button.setOnMouseEntered(e -> zoomIn.playFromStart());
        button.setOnMouseExited(e -> zoomOut.playFromStart());
    }

    //Glass UI feature for quiz options
    private void applyGlassStyle(ToggleButton btn) {
        btn.setStyle(
                "-fx-background-color: linear-gradient(from 0% 0% to 100% 100%, rgba(255,255,255,0.3), rgba(255,255,255,0.1));" +
                        "-fx-background-radius: 30;" +
                        "-fx-border-color: rgba(255,255,255,0.3);" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 30;" +
                        "-fx-font-size: 16px;" +
                        "-fx-font-family: Poppins;" +
                        "-fx-text-fill: white;" +
                        "-fx-padding: 10 10;" +
                        "-fx-effect: dropshadow(gaussian, rgba(255,255,255,0.15), 6, 0.3, 0, 2);"
        );
    }


    private void applySelectedStyle(ToggleButton btn) {
        btn.setStyle(
                "-fx-background-color: linear-gradient(from 0% 0% to 100% 100%, rgba(173,216,230,0.6), rgba(135,206,250,0.4));" +
                        "-fx-background-radius: 30;" +
                        "-fx-border-color: rgba(173,216,230,0.8);" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 30;" +
                        "-fx-font-size: 16px;" +
                        "-fx-font-family: Poppins;" +
                        "-fx-text-fill: white;" +
                        "-fx-padding: 10 10;" +
                        "-fx-effect: dropshadow(gaussian, rgba(173,216,230,0.6), 10, 0.5, 0, 0);"
        );
    }

    private void addShimmerEffect(ToggleGroup group) {
        group.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            if (oldToggle instanceof ToggleButton) {
                applyGlassStyle((ToggleButton) oldToggle); // reset old
            }
            if (newToggle instanceof ToggleButton) {
                ToggleButton btn = (ToggleButton) newToggle;
                applySelectedStyle(btn); // apply glow

                // shimmer animation
                FadeTransition fadeIn = new FadeTransition(Duration.millis(150), btn);
                fadeIn.setFromValue(1.0);
                fadeIn.setToValue(0.8);

                FadeTransition fadeOut = new FadeTransition(Duration.millis(150), btn);
                fadeOut.setFromValue(0.8);
                fadeOut.setToValue(1.0);

                SequentialTransition shimmer = new SequentialTransition(fadeIn, fadeOut);
                shimmer.play();
            }
        });
    }


    //Timer logic for quiz questions
    private void startTimer() {
        if (timer != null) timer.stop();
        timePerQuestion = 30;


        circularTimeLabel.setText("30"); // inside the circle
        progressCircle.getStrokeDashArray().setAll(circumference);
        progressCircle.setStrokeDashOffset(0);

        timer = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            timePerQuestion--;

            questionNumLabel.setText("Question: " + (currentQuestionIndex + 1)+ " of 15");
            questionNumLabel.setStyle("-fx-font-size: 18px; -fx-font-family: Poppins; -fx-text-fill: #dcdcdc");
            circularTimeLabel.setText(timePerQuestion > 0 ? String.valueOf(timePerQuestion) : "Time Up");

            // Drain the progress ring
            double progress = ((double)(30 - timePerQuestion)) / 30.0;
            progressCircle.setStrokeDashOffset(progress * circumference);

            if (timePerQuestion <= 0) {
                timer.stop();
                circularTimeLabel.setStyle("-fx-text-fill: red; -fx-font-size: 28px; -fx-font-weight: bold;");
                PauseTransition pause = new PauseTransition(Duration.seconds(2));
                pause.setOnFinished(event -> {
                    endQuiz();
                });
                pause.play();
            }
        }));
        timer.setCycleCount(30);
        timer.play();
    }


    @FXML
    private void handleOption(ActionEvent event) {
        ToggleButton selected = (ToggleButton) event.getSource();
        optionGroup.selectToggle(selected); // keeps track for submission
    }

    //Verifies if selected answer is correct or not and responds with
    // green for correct and red for wrong
    private void verifyAnswer() {
        ToggleButton selected = (ToggleButton) optionGroup.getSelectedToggle();
        if (selected == null) return;

        String selectedText = selected.getText();
        boolean isCorrect = selectedText.equals(currentQuestion.getAnswer());

        if (isCorrect) {
            consecutiveCorrect++;
            checkStreakPopup(consecutiveCorrect);

            selected.setStyle("-fx-background-color: linear-gradient(from 0% 0% to 100% 100%, rgba(76,175,80,0.3), rgba(76,175,80,0.1));" +
                    "-fx-background-radius: 30;" +
                    "-fx-border-color: rgba(255,255,255,0.3);" +
                    "-fx-border-width: 1;" +
                    "-fx-border-radius: 30;" +
                    "-fx-font-size: 16px;" +
                    "-fx-font-family: Poppins;" +
                    "-fx-text-fill: white;" +
                    "-fx-padding: 10 10;" +
                    "-fx-effect: dropshadow(gaussian, rgba(255,255,255,0.15), 6, 0.3, 0, 2);");

            score++;
            scoreLabel.setText("Score: " + score);
        } else {
            // ✅ FIX 1: Make sure you have a reference to the current user
            //User user = UserManager.getUser(currentUsername);  // currentUsername must be passed/set in this controller
            consecutiveCorrect = 0;

            if (currentUser != null) {
                currentUser.loseHeart();
                UserManager.saveUsers();

                // ❗ Update the top bar UI
                if (topBarController != null) {
                    topBarController.setHeartCount(currentUser.getHearts());
                    heartCountLabel.setText("" + currentUser.getHearts());
                }

                // DEBUG: prints to console. So that one can watch what's happening
                System.out.println("User '" + currentUser.getUsername() + "' lost a heart. Remaining: " + currentUser.getHearts());

                if (currentUser.getHearts() == 0) {
                    // Pause the quiz
                    pauseQuiz();

                    // Show the out-of-hearts toast
                    ToastPopupManager.showOutOfHeartsToast(backgroundPane, popupPane, currentUser, () -> {
                        // Resume quiz when heart is restored
                        resumeQuiz();
                    });
                    return; // Exit to avoid proceeding further
                }
            }else {
                // If user is null then we didn't receive a user — report this for debugging
                System.err.println("Warning: no current user found in verifyAnswer() — hearts won't be updated.");
            }

            selected.setStyle("-fx-background-color: linear-gradient(from 0% 0% to 100% 100%, rgba(244,67,54,0.3), rgba(244,67,54,0.1));" +
                    "-fx-background-radius: 30;" +
                    "-fx-border-color: rgba(255,255,255,0.3);" +
                    "-fx-border-width: 1;" +
                    "-fx-border-radius: 30;" +
                    "-fx-font-size: 16px;" +
                    "-fx-font-family: Poppins;" +
                    "-fx-text-fill: white;" +
                    "-fx-padding: 10 10;" +
                    "-fx-effect: dropshadow(gaussian, rgba(255,255,255,0.15), 6, 0.3, 0, 2);");

            for (ToggleButton btn : options) {
                if (btn.getText().equals(currentQuestion.getAnswer())) {

                    btn.setStyle("-fx-background-color: linear-gradient(from 0% 0% to 100% 100%, rgba(76,175,80,0.3), rgba(76,175,80,0.1));" +
                            "-fx-background-radius: 30;" +
                            "-fx-border-color: rgba(255,255,255,0.3);" +
                            "-fx-border-width: 1;" +
                            "-fx-border-radius: 30;" +
                            "-fx-font-size: 16px;" +
                            "-fx-font-family: Poppins;" +
                            "-fx-text-fill: white;" +
                            "-fx-padding: 10 10;" +
                            "-fx-effect: dropshadow(gaussian, rgba(255,255,255,0.15), 6, 0.3, 0, 2);");
                    break;
                }
            }
        }

        for (ToggleButton btn : options) btn.setDisable(true);
        submitBtn.setDisable(true);
        if (timer != null) timer.stop();

        showFeedbackPopup(isCorrect);
    }

    //Pauses quiz when hearts run out
    private void pauseQuiz() {
        if (timer != null) {
            timer.pause();
        }
        // Disable answer buttons
        optionA.setDisable(true);
        optionB.setDisable(true);
        optionC.setDisable(true);
        optionD.setDisable(true);
    }

    //Resumes when heart is regenerated and continue quiz is pressed
    private void resumeQuiz() {
        if (timer != null) {
            timer.play();
        }
        // Re-enable answer buttons
        optionA.setDisable(false);
        optionB.setDisable(false);
        optionC.setDisable(false);
        optionD.setDisable(false);
    }


    private void checkStreakPopup(int streak) {
        if (streak == 5 || streak == 10) {
            showStreakImagePopup(streak);
        }
    }

    private void showStreakImagePopup(int streak) {
        VBox popupContent = new VBox(10);
        popupContent.setAlignment(Pos.CENTER);
        popupContent.setStyle("-fx-background-color: linear-gradient(from 0% 0% to 100% 100%, rgba(70,70,70,0.8), rgba(40,40,40,0.5));" +
                "-fx-background-radius: 10;" +
                "-fx-border-color: rgba(255,255,255,0.3);" +
                "-fx-border-width: 1;" +
                "-fx-border-radius: 10;" +
                "-fx-font-family: Poppins;" +
                "-fx-text-fill: white;" +
                "-fx-padding: 10 10;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 6, 0.3, 0, 2);");
        popupContent.setMaxWidth(400);

        ImageView image = new ImageView();
        image.setFitHeight(200);
        image.setFitWidth(200);

        if (streak == 5) {
            image.setImage(new Image("/com/biblequiz/images/excitedIcon.png")); // Add to resources
        } else {
            image.setImage(new Image("/com/biblequiz/images/surprisedMonkey.png"));
        }

        Label label = new Label(streak == 5 ? "🔥 5 in a Row!" : "💯 10 in a Row!");
        label.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-font-family: Poppins; -fx-text-fill: white;");

        popupContent.getChildren().addAll(image, label);

        StackPane.setAlignment(popupContent, Pos.CENTER);
        popupPane.getChildren().add(popupContent);

        // Apply blur to background as soon as popup is shown
        BackgroundBlurManager.applyBlur(backgroundPane);

        FadeTransition fadeIn = new FadeTransition(Duration.millis(300), popupContent);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);

        PauseTransition pause = new PauseTransition(Duration.seconds(2.5));

        FadeTransition fadeOut = new FadeTransition(Duration.millis(300), popupContent);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);
        fadeOut.setOnFinished(e -> {
            popupPane.getChildren().remove(popupContent);
            // Remove blur when popup is gone
            BackgroundBlurManager.removeBlur(backgroundPane);
        });

        SequentialTransition sequence = new SequentialTransition(fadeIn, pause, fadeOut);
        sequence.play();
    }



    //Popup for correct or wrong answer
    private void showFeedbackPopup(boolean isCorrect) {
        if (isCorrect) {
            feedbackBox.setStyle("-fx-background-color: #C8E6C9; -fx-background-radius: 15;");
            feedbackLabel.setText("Correct!");
            feedbackLabel.setStyle("-fx-text-fill: #2E7D32; -fx-font-weight: bold;");
        } else {
            feedbackBox.setStyle("-fx-background-color: #FFCDD2; -fx-background-radius: 15;");
            feedbackLabel.setText("Incorrect!");
            feedbackLabel.setStyle("-fx-text-fill: #B71C1C; -fx-font-weight: bold;");
        }

        continueBtn.setVisible(false);
        feedbackBox.setMouseTransparent(true);
        feedbackBox.setOpacity(0);
        feedbackBox.setTranslateY(50);

        FadeTransition fadeIn = new FadeTransition(Duration.millis(300), feedbackBox);
        fadeIn.setToValue(1);
        TranslateTransition slideIn = new TranslateTransition(Duration.millis(300), feedbackBox);
        slideIn.setToY(0);

        ParallelTransition show = new ParallelTransition(fadeIn, slideIn);
        show.play();

        PauseTransition wait = new PauseTransition(Duration.seconds(1.5));
        wait.setOnFinished(e -> {
            feedbackLabel.setText("Ready for the next one?");
            feedbackLabel.setStyle("-fx-text-fill: #2E7D32; -fx-font-weight: bold;");
            feedbackBox.setStyle("-fx-background-color: #C8E6C9; -fx-background-radius: 15;");
            feedbackBox.setMouseTransparent(false);
            continueBtn.setVisible(true);
        });
        wait.play();
    }

    //Ends the quiz on exit
    private void endQuiz() {
        Platform.runLater(() -> {
            long endTime = System.currentTimeMillis();
            int timeSpent = (int) ((endTime - quizStartTime) / 1000); // in seconds
            ToastPopupManager.showResultToast(backgroundPane, popupPane, score, questions.size(), timeSpent, currentUser);
        });
    }

    //Popup message for exit confirmation
    @FXML
    public void quitGame() {
        ConfirmationToastManager.showConfirmation(backgroundPane, popupPane,
                "Are you sure you want to quit the quiz?",
                () -> {
                    // This runs when the user clicks "Yes"
                    ToastPopupManager.showQuitToast(backgroundPane, popupPane, currentUser);
                },
                () -> {
                    // This runs when the user clicks "No"
                    resumeQuiz();
                }
        );
    }


    public static class Question {
        private String question;
        private List<String> options;
        private String answer;

        public String getQuestion() { return question; }
        public List<String> getOptions() { return options; }
        public String getAnswer() { return answer; }
    }
}

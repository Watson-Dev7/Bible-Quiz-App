package com.biblequiz.util;

import javafx.beans.binding.Bindings;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class BlurredBackgroundManager {

    private final StackPane rootPane;
    private final ImageView backgroundImageView;
    private final Rectangle overlay;
    private final GaussianBlur blur;

    /**
     * Constructor adds blurred background image + optional overlay to given StackPane.
     *
     * @param rootPane The StackPane to apply blurred background to
     * @param imagePath Resource path to background image (e.g. "/com/biblequiz/images/bg.jpg")
     * @param addOverlay If true, adds a semi-transparent dark overlay on top of the image for better contrast
     * @param blurRadius The radius of the Gaussian blur effect (recommended 10-20)
     */
    public BlurredBackgroundManager(StackPane rootPane, String imagePath, boolean addOverlay, double blurRadius) {
        this.rootPane = rootPane;

        // Load image
        Image image = new Image(getClass().getResource(imagePath).toExternalForm());

        // Setup ImageView
        backgroundImageView = new ImageView(image);
        backgroundImageView.setPreserveRatio(false);
        backgroundImageView.fitWidthProperty().bind(rootPane.widthProperty());
        backgroundImageView.fitHeightProperty().bind(rootPane.heightProperty());

        // Setup blur effect
        blur = new GaussianBlur(blurRadius);
        backgroundImageView.setEffect(blur);

        // Add ImageView at the bottom of StackPane children
        rootPane.getChildren().add(0, backgroundImageView);

        // Optional overlay
        if (addOverlay) {
            overlay = new Rectangle();
            overlay.setFill(Color.rgb(40, 40, 40, 0.4)); // dark translucent black
            overlay.widthProperty().bind(rootPane.widthProperty());
            overlay.heightProperty().bind(rootPane.heightProperty());

            // Add overlay on top of image but below other UI elements
            rootPane.getChildren().add(1, overlay);
        } else {
            overlay = null;
        }
    }

    /**
     * Remove the blurred background image and overlay from the StackPane.
     */
    public void remove() {
        rootPane.getChildren().remove(backgroundImageView);
        if (overlay != null) {
            rootPane.getChildren().remove(overlay);
        }
    }

    /**
     * Adjust the blur radius dynamically.
     * @param radius new blur radius
     */
    public void setBlurRadius(double radius) {
        blur.setRadius(radius);
    }
}


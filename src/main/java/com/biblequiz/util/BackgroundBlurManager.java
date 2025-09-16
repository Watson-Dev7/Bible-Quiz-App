package com.biblequiz.util;

import javafx.scene.Node;
import javafx.scene.effect.GaussianBlur;

public class BackgroundBlurManager {

    private static final GaussianBlur blurEffect = new GaussianBlur(15);


    //Apply blur effect to the given Node (background).
    //@param node the Node to blur (main root StackPane)

    public static void applyBlur(Node node) {
        if (node != null) {
            node.setEffect(blurEffect);
        }
    }


    //Remove blur effect from the given Node (background).
    //@param node the Node to remove blur from

    public static void removeBlur(Node node) {
        if (node != null) {
            node.setEffect(null);
        }
    }
}


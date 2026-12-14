package app.ui;

import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;

public class Navigator {

    private final Scene scene;

    public Navigator(Scene scene) {
        this.scene = scene;
    }

    public void showScreen(Parent node) {
        this.scene.setRoot(node);
    }

    // For dashboard
    public void switchTab(Node node) {
        if (this.scene.getRoot() instanceof BorderPane borderPane) {
            borderPane.setCenter(node);
        }
    }
}

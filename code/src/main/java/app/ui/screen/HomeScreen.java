package app.ui.screen;

import app.domain.service.Services;
import app.ui.Navigator;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class HomeScreen extends VBox {

    private final String descriptionText =
        "Make a difference in your community through simple, meaningful actions. Together, we can create a better future, one step at a time.";

    public HomeScreen(Navigator navigator, Services services) {
        Label heading1 = new Label("Small Actions,");
        heading1.setMaxWidth(480);
        heading1.setWrapText(true);
        heading1.getStyleClass().addAll("heading", "heading1");
        heading1.setPadding(new Insets(0, 0, -40, 0));

        Label heading2 = new Label("Big Impact");
        heading2.setMaxWidth(480);
        heading2.setWrapText(true);
        heading2.getStyleClass().addAll("heading", "heading2");

        Label description = new Label(descriptionText);
        description.setWrapText(true);
        description.setMaxWidth(480);
        description.getStyleClass().add("description");

        Button signUpButton = new Button("Create an Account");
        signUpButton.getStyleClass().addAll("btn", "signup-btn");
        Button signInButton = new Button("Sign In");
        signInButton.getStyleClass().addAll("btn", "signin-btn");

        // Buttons click actions
        signUpButton.setOnAction(e ->
            navigator.showScreen(new SignUpScreen(navigator, services))
        );
        signInButton.setOnAction(e ->
            navigator.showScreen(new SignInScreen(navigator, services))
        );

        HBox buttonGroup = new HBox(15, signUpButton, signInButton);
        buttonGroup.setAlignment(Pos.CENTER_LEFT);

        setAlignment(Pos.CENTER_LEFT);
        setSpacing(20);
        setPadding(new Insets(0, 0, 0, 80));
        getChildren().setAll(heading1, heading2, description, buttonGroup);
        getStyleClass().add("home-screen");
    }
}

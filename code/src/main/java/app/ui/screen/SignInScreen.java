package app.ui.screen;

import app.domain.service.Services;
import app.ui.Navigator;
import app.ui.screen.dashboard.DashboardScreen;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class SignInScreen extends StackPane {

    public SignInScreen(Navigator navigator, Services services) {
        Label heading = new Label("Welcome back");
        heading.getStyleClass().add("form-heading");

        Label subtitle = new Label("Sign in to continue to your account");
        subtitle.getStyleClass().add("subtitle");

        Label emailLabel = new Label("Email address");
        emailLabel.getStyleClass().add("field-label");

        TextField emailField = new TextField();
        emailField.setPromptText("you@example.com");
        emailField.getStyleClass().add("field");

        Label passwordLabel = new Label("Password");
        passwordLabel.getStyleClass().add("field-label");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.getStyleClass().add("field");

        Label responseText = new Label("");
        responseText.getStyleClass().add("response-text");
        HBox responseTextWrapper = new HBox(responseText);
        responseTextWrapper.setAlignment(Pos.CENTER);
        responseTextWrapper.managedProperty().bind(
            responseText.textProperty().isNotEmpty()
        );
        responseTextWrapper.visibleProperty().bind(
            responseText.textProperty().isNotEmpty()
        );

        Button signInButton = new Button("Sign in");
        signInButton.getStyleClass().add("btn-primary");

        Label linkText = new Label("Create an account instead?");
        linkText.getStyleClass().add("link-text");
        HBox linkTextWrapper = new HBox(linkText);
        linkTextWrapper.setAlignment(Pos.CENTER);

        linkText.setOnMouseClicked(e -> {
            navigator.showScreen(new SignUpScreen(navigator, services));
        });

        // Sign in
        signInButton.setOnAction(e -> {
            responseText.getStyleClass().setAll("response-text");
            responseText.setText("");

            String email = emailField.getText().trim();
            String password = passwordField.getText();

            var result = services.authService.signIn(email, password);

            if (!result.success()) {
                responseText.getStyleClass().add("error");
                responseText.setText(result.message());
                return;
            }

            responseText.setText("Signing in...");
            navigator.showScreen(
                new DashboardScreen(navigator, services, email)
            );
        });

        VBox form = new VBox(
            10,
            heading,
            subtitle,
            emailLabel,
            emailField,
            passwordLabel,
            passwordField,
            responseTextWrapper,
            signInButton,
            linkTextWrapper
        );

        form.setMaxWidth(480);
        form.setMaxHeight(Region.USE_PREF_SIZE);
        form.getStyleClass().addAll("form-card", "card");

        setAlignment(Pos.CENTER);
        getChildren().setAll(form);
        getStyleClass().add("screen");
    }
}

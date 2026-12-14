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

public class SignUpScreen extends StackPane {

    public SignUpScreen(Navigator navigator, Services services) {
        Label heading = new Label("Create your account");
        heading.getStyleClass().add("form-heading");

        Label subtitle = new Label("Sign up to get started");
        subtitle.getStyleClass().add("subtitle");

        Label fullNameLabel = new Label("Full name");
        fullNameLabel.getStyleClass().add("field-label");

        TextField fullNameField = new TextField();
        fullNameField.setPromptText("Enter your full name");
        fullNameField.getStyleClass().add("field");

        Label emailLabel = new Label("Email address");
        emailLabel.getStyleClass().add("field-label");

        TextField emailField = new TextField();
        emailField.setPromptText("you@example.com");
        emailField.getStyleClass().add("field");

        Label locationLabel = new Label("Location (City)");
        locationLabel.getStyleClass().add("field-label");

        TextField locationField = new TextField();
        locationField.setPromptText("Enter your city");
        locationField.getStyleClass().add("field");

        Label passwordLabel = new Label("Password");
        passwordLabel.getStyleClass().add("field-label");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.getStyleClass().add("field");

        Label repeatPasswordLabel = new Label("Repeat password");
        repeatPasswordLabel.getStyleClass().add("field-label");

        PasswordField repeatPasswordField = new PasswordField();
        repeatPasswordField.setPromptText("Repeat your password");
        repeatPasswordField.getStyleClass().add("field");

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

        Button signUpButton = new Button("Sign up");
        signUpButton.getStyleClass().add("btn-primary");

        Label linkText = new Label("Already have an account? Sign in");
        linkText.getStyleClass().add("link-text");

        HBox linkTextWrapper = new HBox(linkText);
        linkTextWrapper.setAlignment(Pos.CENTER);

        linkText.setOnMouseClicked(e -> {
            navigator.showScreen(new SignInScreen(navigator, services));
        });

        signUpButton.setOnAction(e -> {
            responseText.getStyleClass().setAll("response-text");
            responseText.setText("");

            String fullName = fullNameField.getText().trim();
            String email = emailField.getText().trim();
            String location = locationField.getText().trim();
            String password = passwordField.getText();
            String repeatPassword = repeatPasswordField.getText();

            var result = services.authService.signUp(
                fullName,
                email,
                location,
                password,
                repeatPassword
            );

            if (!result.success()) {
                responseText.getStyleClass().add("error");
                responseText.setText(result.message());
                return;
            }

            responseText.setText("Creating account...");
            navigator.showScreen(
                new DashboardScreen(navigator, services, email)
            );
        });

        VBox form = new VBox(
            10,
            heading,
            subtitle,
            fullNameLabel,
            fullNameField,
            emailLabel,
            emailField,
            locationLabel,
            locationField,
            passwordLabel,
            passwordField,
            repeatPasswordLabel,
            repeatPasswordField,
            responseTextWrapper,
            signUpButton,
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

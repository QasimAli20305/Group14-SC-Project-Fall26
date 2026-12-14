package app.ui.screen.dashboard;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class CreateAreaScreen extends StackPane {

    public CreateAreaScreen() {
        Label heading = new Label("Create an area");
        heading.getStyleClass().add("form-heading");

        Label subtitle = new Label(
            "Add a new area for members and start a community together"
        );
        subtitle.getStyleClass().add("subtitle");

        Label nameLabel = new Label("Name");
        nameLabel.getStyleClass().add("field-label");

        TextField nameField = new TextField();
        nameField.setPromptText("Enter area name");
        nameField.getStyleClass().add("field");

        Label descriptionLabel = new Label("Description");
        descriptionLabel.getStyleClass().add("field-label");

        TextArea descriptionField = new TextArea();
        descriptionField.setPromptText("Describe this area");
        descriptionField.setWrapText(true);
        descriptionField.setPrefRowCount(4);
        descriptionField.getStyleClass().add("field");

        Label locationLabel = new Label("Location");
        locationLabel.getStyleClass().add("field-label");

        TextField locationField = new TextField();
        locationField.setPromptText("Enter location");
        locationField.getStyleClass().add("field");

        Button createButton = new Button("Create area");
        createButton.getStyleClass().add("btn-primary");

        Label responseText = new Label("");
        responseText.getStyleClass().add("response-text");
        responseText.managedProperty().bind(
            responseText.textProperty().isNotEmpty()
        );
        responseText.visibleProperty().bind(
            responseText.textProperty().isNotEmpty()
        );

        createButton.setOnAction(e -> {
            responseText.setText("");
            responseText.getStyleClass().setAll("response-text", "error");

            String name = nameField.getText().trim();
            String description = descriptionField.getText().trim();
            String location = locationField.getText().trim();

            if (name.isEmpty()) {
                responseText.setText("Area name is required!");
                nameField.requestFocus();
                return;
            }

            if (description.isEmpty()) {
                responseText.setText("Area description is required!");
                descriptionField.requestFocus();
                return;
            }

            if (location.isEmpty()) {
                responseText.setText("Area location is required!");
                locationField.requestFocus();
                return;
            }

            responseText.getStyleClass().setAll("response-text", "success");
            responseText.setText("All area details are valid!");
        });

        VBox form = new VBox(
            10,
            heading,
            subtitle,
            nameLabel,
            nameField,
            descriptionLabel,
            descriptionField,
            locationLabel,
            locationField,
            responseText,
            createButton
        );
        form.setMaxWidth(480);
        form.setMaxHeight(Region.USE_PREF_SIZE);
        form.getStyleClass().addAll("form-card", "card");

        setAlignment(Pos.TOP_LEFT);
        getChildren().setAll(form);
        getStyleClass().addAll("screen", "create-form-screen");
    }
}

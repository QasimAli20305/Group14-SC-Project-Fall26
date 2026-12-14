package app.ui.screen.dashboard;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class CreateActivityScreen extends StackPane {

    public CreateActivityScreen() {
        Label heading = new Label("Create an activity");
        heading.getStyleClass().add("form-heading");

        Label subtitle = new Label(
            "Bring a change to the environment by starting a new activity"
        );
        subtitle.getStyleClass().add("subtitle");

        Label titleLabel = new Label("Title");
        titleLabel.getStyleClass().add("field-label");

        TextField titleField = new TextField();
        titleField.setPromptText("Enter activity title");
        titleField.getStyleClass().add("field");

        Label descriptionLabel = new Label("Description");
        descriptionLabel.getStyleClass().add("field-label");

        TextArea descriptionField = new TextArea();
        descriptionField.setPromptText("Describe the activity");
        descriptionField.setWrapText(true);
        descriptionField.setPrefRowCount(4);
        descriptionField.getStyleClass().add("field");

        Label venueLabel = new Label("Venue details");
        venueLabel.getStyleClass().add("field-label");

        TextField venueField = new TextField();
        venueField.setPromptText("Enter venue details");
        venueField.getStyleClass().add("field");

        Label startTimeLabel = new Label("Start time");
        startTimeLabel.getStyleClass().add("field-label");

        TextField startTimeField = new TextField();
        startTimeField.setPromptText("HH:mm");
        startTimeField.getStyleClass().add("field");

        Label endTimeLabel = new Label("End time");
        endTimeLabel.getStyleClass().add("field-label");

        TextField endTimeField = new TextField();
        endTimeField.setPromptText("HH:mm");
        endTimeField.getStyleClass().add("field");

        CheckBox notifyMembersCheckBox = new CheckBox("Notify members");
        notifyMembersCheckBox.getStyleClass().add("form-checkbox");

        Button createButton = new Button("Create activity");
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

            String title = titleField.getText().trim();
            String description = descriptionField.getText().trim();
            String venue = venueField.getText().trim();
            String startTime = startTimeField.getText().trim();
            String endTime = endTimeField.getText().trim();

            if (title.isEmpty()) {
                responseText.setText("Activity title is required!");
                titleField.requestFocus();
                return;
            }

            if (description.isEmpty()) {
                responseText.setText("Activity description is required!");
                descriptionField.requestFocus();
                return;
            }

            if (venue.isEmpty()) {
                responseText.setText("Venue details are required!");
                venueField.requestFocus();
                return;
            }

            if (startTime.isEmpty()) {
                responseText.setText("Start time is required!");
                startTimeField.requestFocus();
                return;
            }

            if (endTime.isEmpty()) {
                responseText.setText("End time is required!");
                endTimeField.requestFocus();
                return;
            }

            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern(
                "HH:mm"
            ).withResolverStyle(ResolverStyle.STRICT);

            try {
                LocalTime.parse(startTime, timeFormatter);
            } catch (DateTimeParseException ex) {
                responseText.setText("Enter start time in HH:mm format!");
                startTimeField.requestFocus();
                return;
            }

            try {
                LocalTime.parse(endTime, timeFormatter);
            } catch (DateTimeParseException ex) {
                responseText.setText("Enter end time in HH:mm format!");
                endTimeField.requestFocus();
                return;
            }

            responseText.getStyleClass().setAll("response-text", "success");
            responseText.setText("All activity details are valid!");
        });

        VBox form = new VBox(
            10,
            heading,
            subtitle,
            titleLabel,
            titleField,
            descriptionLabel,
            descriptionField,
            venueLabel,
            venueField,
            startTimeLabel,
            startTimeField,
            endTimeLabel,
            endTimeField,
            notifyMembersCheckBox,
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

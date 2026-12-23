package app.ui.screen.dashboard;

import app.domain.model.Activity;
import app.domain.model.ActivityFieldValue;
import app.domain.model.ActivityType;
import app.domain.model.ActivityTypeField;
import app.domain.model.Area;
import app.domain.model.ServiceResult;
import app.ui.component.FormUI;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class CreateActivityScreen extends VBox {

    private static final DateTimeFormatter TIME_FORMATTER =
        DateTimeFormatter.ofPattern("HH:mm").withResolverStyle(
            ResolverStyle.STRICT
        );
    private static final DateTimeFormatter TIME_DISPLAY =
        DateTimeFormatter.ofPattern("HH:mm");

    private final DashboardNavigator nav;
    private final Area area;
    private final Activity existingActivity;
    private final VBox customFieldsContainer = new VBox(12);
    private final Map<Integer, TextField> customFieldInputs =
        new LinkedHashMap<>();

    public CreateActivityScreen(
        DashboardNavigator nav,
        Area area,
        Runnable onCancel
    ) {
        this(nav, area, null, onCancel, null);
    }

    public CreateActivityScreen(
        DashboardNavigator nav,
        Area area,
        Activity existingActivity,
        Runnable onCancel,
        Runnable onSaved
    ) {
        this.nav = nav;
        this.area = area;
        this.existingActivity = existingActivity;
        boolean editing = existingActivity != null;

        Label titleHeading = new Label(
            editing ? "Edit Activity" : "Schedule New Activity"
        );
        titleHeading.getStyleClass().add("section-title");

        Label subtitle = new Label(
            editing
                ? "Updating \"" +
                  existingActivity.title() +
                  "\" in " +
                  area.name() +
                  " (" +
                  area.locationLabel() +
                  ")"
                : "Creating an activity inside " +
                  area.name() +
                  " (" +
                  area.locationLabel() +
                  ")"
        );
        subtitle.getStyleClass().add("action-card-desc");

        ComboBox<ActivityType> typeCombo = new ComboBox<>();
        typeCombo.setMaxWidth(Double.MAX_VALUE);
        List<ActivityType> types = new ArrayList<>(
            nav.services().activityService.getActiveActivityTypes()
        );
        if (editing) {
            boolean existingTypePresent = types
                .stream()
                .anyMatch(t -> t.typeId() == existingActivity.typeId());
            if (!existingTypePresent) {
                types.add(
                    new ActivityType(
                        existingActivity.typeId(),
                        existingActivity.typeName(),
                        "",
                        existingActivity.typePoints(),
                        true
                    )
                );
            }
        }
        typeCombo.getItems().setAll(types);

        ActivityType initialType = types.isEmpty() ? null : types.get(0);
        if (editing) {
            initialType = types
                .stream()
                .filter(t -> t.typeId() == existingActivity.typeId())
                .findFirst()
                .orElse(initialType);
        }
        if (initialType != null) {
            typeCombo.getSelectionModel().select(initialType);
        }

        Map<Integer, String> existingFieldValues = new LinkedHashMap<>();
        if (editing) {
            for (ActivityFieldValue fv : nav
                .services()
                .activityService.getFieldValues(existingActivity.activityId())) {
                existingFieldValues.put(fv.fieldId(), fv.fieldValue());
            }
        }
        rebuildCustomFields(initialType, existingFieldValues);
        typeCombo
            .valueProperty()
            .addListener((obs, oldVal, newVal) ->
                rebuildCustomFields(newVal, Map.of())
            );

        TextField titleField = new TextField(
            editing ? existingActivity.title() : ""
        );
        titleField.setPromptText("e.g., Sunday Morning Sapling Drive");

        TextArea descriptionField = new TextArea(
            editing ? existingActivity.description() : ""
        );
        descriptionField.setPromptText(
            "Describe goals, what participants should bring, and safety notes..."
        );
        descriptionField.setWrapText(true);
        descriptionField.setPrefRowCount(4);

        TextField venueField = new TextField(
            editing ? existingActivity.venueDetail() : ""
        );
        venueField.setPromptText("e.g., Community Park Main Gate");

        DatePicker startDatePicker = new DatePicker(
            editing
                ? existingActivity.startTime().toLocalDate()
                : LocalDate.now().plusDays(1)
        );
        startDatePicker.setMaxWidth(Double.MAX_VALUE);

        TextField startTimeField = new TextField(
            editing
                ? existingActivity.startTime().toLocalTime().format(TIME_DISPLAY)
                : "09:00"
        );
        startTimeField.setPromptText("HH:mm");

        DatePicker endDatePicker = new DatePicker(
            editing
                ? existingActivity.endTime().toLocalDate()
                : LocalDate.now().plusDays(1)
        );
        endDatePicker.setMaxWidth(Double.MAX_VALUE);

        TextField endTimeField = new TextField(
            editing
                ? existingActivity.endTime().toLocalTime().format(TIME_DISPLAY)
                : "11:00"
        );
        endTimeField.setPromptText("HH:mm");

        startDatePicker
            .valueProperty()
            .addListener((obs, oldDate, newDate) -> {
                if (
                    newDate != null &&
                    (endDatePicker.getValue() == null ||
                        endDatePicker.getValue().isBefore(newDate))
                ) {
                    endDatePicker.setValue(newDate);
                }
            });

        VBox startDateGroup = FormUI.fieldGroup(
            "Start date *",
            startDatePicker
        );
        VBox startTimeGroup = FormUI.fieldGroup(
            "Start time (HH:mm) *",
            startTimeField
        );
        VBox endDateGroup = FormUI.fieldGroup("End date *", endDatePicker);
        VBox endTimeGroup = FormUI.fieldGroup(
            "End time (HH:mm) *",
            endTimeField
        );

        HBox startRow = new HBox(14, startDateGroup, startTimeGroup);
        HBox.setHgrow(startDateGroup, Priority.ALWAYS);
        HBox.setHgrow(startTimeGroup, Priority.ALWAYS);

        HBox endRow = new HBox(14, endDateGroup, endTimeGroup);
        HBox.setHgrow(endDateGroup, Priority.ALWAYS);
        HBox.setHgrow(endTimeGroup, Priority.ALWAYS);

        CheckBox notifyMembersCheckBox = new CheckBox(
            editing
                ? "Notify all active area members about this change"
                : "Notify all active area members"
        );
        notifyMembersCheckBox.setSelected(true);
        notifyMembersCheckBox.getStyleClass().add("form-checkbox");

        Label responseText = FormUI.createResponseBanner();

        Button createButton = new Button(
            editing ? "Save Changes" : "Create Activity"
        );
        createButton.getStyleClass().add("btn-primary");
        HBox.setHgrow(createButton, Priority.ALWAYS);

        Button cancelButton = new Button("Cancel");
        cancelButton.getStyleClass().add("btn-secondary");
        cancelButton.setOnAction(e -> {
            if (onCancel != null) onCancel.run();
        });

        createButton.setOnAction(e -> {
            FormUI.clearResponse(responseText);

            LocalDate startDate = startDatePicker.getValue();
            LocalDate endDate = endDatePicker.getValue();
            if (startDate == null || endDate == null) {
                FormUI.showError(
                    responseText,
                    "Please select both start and end dates."
                );
                return;
            }

            LocalTime startTime;
            LocalTime endTime;
            try {
                startTime = LocalTime.parse(
                    startTimeField.getText().trim(),
                    TIME_FORMATTER
                );
            } catch (DateTimeParseException ex) {
                FormUI.showError(
                    responseText,
                    "Enter start time in 24-hour HH:mm format (e.g., 09:00)."
                );
                startTimeField.requestFocus();
                return;
            }

            try {
                endTime = LocalTime.parse(
                    endTimeField.getText().trim(),
                    TIME_FORMATTER
                );
            } catch (DateTimeParseException ex) {
                FormUI.showError(
                    responseText,
                    "Enter end time in 24-hour HH:mm format (e.g., 11:00)."
                );
                endTimeField.requestFocus();
                return;
            }

            Map<Integer, String> fieldValues = new LinkedHashMap<>();
            for (var entry : customFieldInputs.entrySet()) {
                fieldValues.put(entry.getKey(), entry.getValue().getText());
            }

            LocalDateTime startDateTime = LocalDateTime.of(
                startDate,
                startTime
            );
            LocalDateTime endDateTime = LocalDateTime.of(endDate, endTime);

            ServiceResult<Activity> result;
            if (editing) {
                result = nav
                    .services()
                    .activityService.updateActivity(
                        nav.currentUser(),
                        existingActivity,
                        typeCombo.getValue(),
                        titleField.getText(),
                        descriptionField.getText(),
                        venueField.getText(),
                        startDateTime,
                        endDateTime,
                        fieldValues,
                        notifyMembersCheckBox.isSelected()
                    );
            } else {
                result = nav
                    .services()
                    .activityService.createActivity(
                        nav.currentUser(),
                        area.areaId(),
                        typeCombo.getValue(),
                        titleField.getText(),
                        descriptionField.getText(),
                        venueField.getText(),
                        startDateTime,
                        endDateTime,
                        fieldValues,
                        notifyMembersCheckBox.isSelected()
                    );
            }

            if (!result.success()) {
                FormUI.showError(responseText, result.message());
                return;
            }

            nav.refreshNotificationsBadge();
            nav.setFlashSuccess(result.message());
            if (editing) {
                if (onSaved != null) {
                    onSaved.run();
                } else {
                    nav.goActivity(
                        existingActivity.activityId(),
                        () ->
                            nav.goArea(
                                area.areaId(),
                                AreaScreen.Section.ACTIVITIES
                            )
                    );
                }
            } else if (result.data() != null) {
                nav.goActivity(
                    result.data().activityId(),
                    () -> nav.goArea(area.areaId(), AreaScreen.Section.ACTIVITIES)
                );
            } else if (onCancel != null) {
                onCancel.run();
            }
        });

        HBox actionRow = new HBox(10, createButton, cancelButton);
        actionRow.setAlignment(Pos.CENTER_LEFT);

        VBox form = new VBox(
            14,
            new VBox(2, titleHeading, subtitle),
            FormUI.fieldGroup("Activity type *", typeCombo),
            FormUI.fieldGroup("Title *", titleField),
            FormUI.fieldGroup("Description *", descriptionField),
            FormUI.fieldGroup("Venue details *", venueField),
            startRow,
            endRow,
            customFieldsContainer,
            notifyMembersCheckBox,
            responseText,
            actionRow
        );
        form.setMaxWidth(680);
        form.getStyleClass().add("flat-card");

        getChildren().setAll(form);
    }

    private void rebuildCustomFields(
        ActivityType type,
        Map<Integer, String> initialValues
    ) {
        customFieldsContainer.getChildren().clear();
        customFieldInputs.clear();
        if (type == null) {
            customFieldsContainer.setVisible(false);
            customFieldsContainer.setManaged(false);
            return;
        }

        List<ActivityTypeField> fields = nav
            .services()
            .activityService.getFieldsForType(type.typeId());
        if (fields.isEmpty()) {
            customFieldsContainer.setVisible(false);
            customFieldsContainer.setManaged(false);
            return;
        }

        customFieldsContainer.setVisible(true);
        customFieldsContainer.setManaged(true);

        Label sectionLbl = new Label(type.name() + " details");
        sectionLbl.getStyleClass().add("section-title");
        customFieldsContainer.getChildren().add(sectionLbl);

        for (ActivityTypeField field : fields) {
            TextField input = new TextField();
            String existingValue =
                initialValues != null ? initialValues.get(field.fieldId()) : null;
            if (existingValue != null) {
                input.setText(existingValue);
            }
            input.setPromptText(
                "NUMBER".equalsIgnoreCase(field.dataType())
                    ? "Enter a number"
                    : "Enter " + field.fieldName().toLowerCase()
            );
            customFieldInputs.put(field.fieldId(), input);
            String label =
                field.fieldName() + (field.isRequired() ? " *" : "");
            customFieldsContainer
                .getChildren()
                .add(FormUI.fieldGroup(label, input));
        }
    }
}

package app.ui.screen.dashboard;

import app.domain.model.Activity;
import app.domain.model.ActivityFieldValue;
import app.domain.model.Area;
import app.domain.model.Attendance;
import app.domain.model.Comment;
import app.domain.model.Media;
import app.domain.model.ServiceResult;
import app.ui.component.FormUI;
import app.ui.component.UiFormatters;
import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Window;

public class ActivityScreen extends VBox {

    private final DashboardNavigator nav;
    private final int activityId;
    private final Runnable backAction;
    private final Label responseBanner = FormUI.createResponseBanner();

    public ActivityScreen(
        DashboardNavigator nav,
        int activityId,
        Runnable backAction
    ) {
        this.nav = nav;
        this.activityId = activityId;
        this.backAction = backAction;
        render();
        String flash = nav.consumeFlashSuccess();
        if (flash != null) {
            FormUI.showSuccess(responseBanner, flash);
        }
    }

    private void render() {
        FormUI.clearResponse(responseBanner);
        Activity activity = nav
            .services()
            .activityService.getActivityById(activityId, nav.currentUser());
        if (activity == null) {
            Button backBtn = new Button("Back to Dashboard");
            backBtn.getStyleClass().addAll("btn-primary", "compact");
            backBtn.setOnAction(e -> nav.goHome());
            VBox box = new VBox(
                20,
                FormUI.emptyState(
                    "Activity not found",
                    "This activity may have been removed.",
                    backBtn
                )
            );
            box.getStyleClass().add("dashboard-content");
            getChildren().setAll(box);
            return;
        }

        Area area = nav
            .services()
            .areaService.getAreaById(activity.areaId(), nav.currentUser());
        boolean canManage =
            nav.currentUser().isAdmin() ||
            (area != null && area.isOrganizer());

        Label backLink = new Label("<- Back");
        backLink.getStyleClass().add("back-link");
        backLink.setOnMouseClicked(e -> {
            if (backAction != null) {
                backAction.run();
            } else {
                nav.goArea(activity.areaId());
            }
        });

        Label areaLink = new Label(activity.areaName());
        areaLink.getStyleClass().add("link-text");
        areaLink.setStyle("-fx-padding: 0;");
        areaLink.setOnMouseClicked(e -> nav.goArea(activity.areaId()));

        HBox breadcrumb = new HBox(12, backLink, new Label("/"), areaLink);
        breadcrumb.setAlignment(Pos.CENTER_LEFT);

        Label titleLbl = new Label(activity.title());
        titleLbl.getStyleClass().add("page-heading");
        titleLbl.setWrapText(true);

        String displayStatus = activity.displayStatus();
        Label statusPill = FormUI.pill(
            displayStatus,
            UiFormatters.activityStatusPillClass(displayStatus)
        );
        Label typePill = FormUI.pill(
            activity.typeName() + " • +" + activity.typePoints() + " pts",
            "pill-accent"
        );

        HBox pillsRow = new HBox(8, typePill, statusPill);
        pillsRow.setAlignment(Pos.CENTER_LEFT);

        VBox headerText = new VBox(6, titleLbl, pillsRow);
        HBox.setHgrow(headerText, Priority.ALWAYS);

        HBox headerActions = new HBox(8);
        headerActions.setAlignment(Pos.CENTER_RIGHT);
        if (canManage && activity.isScheduled()) {
            // Editing needs the area context. It may be unavailable when an
            // admin views an activity whose original creator was removed.
            if (area != null) {
                Button editBtn = new Button("Edit");
                editBtn.getStyleClass().addAll("btn-secondary", "compact");
                editBtn.setOnAction(e ->
                    nav.goEditActivity(activity, area, () ->
                        nav.goActivity(activity.activityId(), backAction)
                    )
                );
                headerActions.getChildren().add(editBtn);
            }

            Button completeBtn = new Button("Mark Completed");
            completeBtn.getStyleClass().addAll("btn-primary", "compact");
            completeBtn.setOnAction(e -> {
                if (
                    FormUI.confirm(
                        "Complete Activity",
                        "Mark \"" +
                        activity.title() +
                        "\" as completed? This awards " +
                        activity.typePoints() +
                        " points to " +
                        activity.areaName() +
                        "."
                    )
                ) {
                    updateStatus(activity, "COMPLETED");
                }
            });

            Button cancelBtn = new Button("Cancel Activity");
            cancelBtn.getStyleClass().addAll("btn-danger", "compact");
            cancelBtn.setOnAction(e -> {
                if (
                    FormUI.confirm(
                        "Cancel Activity",
                        "Cancel \"" +
                        activity.title() +
                        "\" and notify area members?"
                    )
                ) {
                    updateStatus(activity, "CANCELLED");
                }
            });

            headerActions.getChildren().addAll(completeBtn, cancelBtn);
        }

        HBox topHeader = new HBox(16, headerText, headerActions);
        topHeader.setAlignment(Pos.CENTER_LEFT);

        VBox detailsCard = buildDetailsCard(activity);
        VBox attendanceCard = buildAttendanceCard(activity);
        VBox mediaCard = buildMediaSection(activity, area);
        VBox commentsCard = buildCommentsCard(activity, canManage);

        VBox content = new VBox(
            18,
            breadcrumb,
            topHeader,
            responseBanner,
            detailsCard,
            attendanceCard,
            mediaCard,
            commentsCard
        );
        content.getStyleClass().add("dashboard-content");

        ScrollPane scrollPane = FormUI.scrollWrap(content);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        getChildren().setAll(scrollPane);
    }

    private VBox buildDetailsCard(Activity activity) {
        Label descTitle = new Label("Activity Details");
        descTitle.getStyleClass().add("section-title");

        Label descLbl = new Label(activity.description());
        descLbl.setWrapText(true);
        descLbl.getStyleClass().add("action-card-desc");
        descLbl.setStyle("-fx-font-size: 13.5px; -fx-text-fill: #274238;");

        HBox metaRow = new HBox(
            14,
            FormUI.statCard(
                "SCHEDULE",
                UiFormatters.formatDate(activity.startTime()),
                UiFormatters.formatTimeRange(
                    activity.startTime(),
                    activity.endTime()
                )
            ),
            FormUI.statCard(
                "VENUE",
                activity.venueDetail(),
                "Organized by " + activity.creatorName()
            )
        );

        VBox card = new VBox(14, descTitle, descLbl, metaRow);

        List<ActivityFieldValue> fieldValues = nav
            .services()
            .activityService.getFieldValues(activityId);
        if (!fieldValues.isEmpty()) {
            Label extraTitle = new Label(activity.typeName() + " Specifications");
            extraTitle.getStyleClass().add("section-title");

            FlowPane flow = new FlowPane(10, 10);
            for (ActivityFieldValue fv : fieldValues) {
                Label item = FormUI.pill(
                    fv.fieldName() + ": " + fv.fieldValue(),
                    "pill-neutral"
                );
                item.setStyle("-fx-font-size: 12.5px; -fx-padding: 6px 12px;");
                flow.getChildren().add(item);
            }
            card.getChildren().addAll(extraTitle, flow);
        }

        card.getStyleClass().add("flat-card");
        return card;
    }

    private VBox buildAttendanceCard(Activity activity) {
        List<Attendance> attendances = nav
            .services()
            .activityService.getAttendances(activityId);
        long goingCount = attendances
            .stream()
            .filter(a -> "GOING".equalsIgnoreCase(a.status()))
            .count();
        long interestedCount = attendances
            .stream()
            .filter(a -> "INTERESTED".equalsIgnoreCase(a.status()))
            .count();
        long notGoingCount = attendances
            .stream()
            .filter(a -> "NOT_GOING".equalsIgnoreCase(a.status()))
            .count();

        Label heading = new Label("Attendance & RSVP");
        heading.getStyleClass().add("section-title");

        Button goingBtn = rsvpButton(
            "Going (" + goingCount + ")",
            "GOING",
            activity
        );
        Button interestedBtn = rsvpButton(
            "Interested (" + interestedCount + ")",
            "INTERESTED",
            activity
        );
        Button notGoingBtn = rsvpButton(
            "Not Going (" + notGoingCount + ")",
            "NOT_GOING",
            activity
        );

        HBox buttons = new HBox(10, goingBtn, interestedBtn, notGoingBtn);
        buttons.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(12, heading, buttons);

        if (attendances.isEmpty()) {
            Label emptyLbl = new Label(
                "No responses yet. Be the first to RSVP!"
            );
            emptyLbl.getStyleClass().add("action-card-desc");
            card.getChildren().add(emptyLbl);
        } else {
            FlowPane chips = new FlowPane(8, 8);
            for (Attendance att : attendances) {
                String pillClass = switch (att.status().toUpperCase()) {
                    case "GOING" -> "pill-success";
                    case "INTERESTED" -> "pill-accent";
                    default -> "pill-neutral";
                };
                chips
                    .getChildren()
                    .add(
                        FormUI.pill(
                            att.userFullName() + " (" + att.status() + ")",
                            pillClass
                        )
                    );
            }
            card.getChildren().add(chips);
        }

        card.getStyleClass().add("flat-card");
        return card;
    }

    private Button rsvpButton(String label, String status, Activity activity) {
        Button btn = new Button(label);
        btn.getStyleClass().add("rsvp-btn");
        if (status.equalsIgnoreCase(activity.currentUserAttendance())) {
            btn.getStyleClass().add("selected");
        }
        btn.setDisable(activity.isCancelled() || activity.isCompleted());
        btn.setOnAction(e -> {
            FormUI.clearResponse(responseBanner);
            ServiceResult<Void> res = nav
                .services()
                .activityService.respondAttendance(
                    nav.currentUser(),
                    activity,
                    status
                );
            if (res.success()) {
                render();
                FormUI.showSuccess(responseBanner, res.message());
            } else {
                FormUI.showError(responseBanner, res.message());
            }
        });
        return btn;
    }

    private VBox buildMediaSection(Activity activity, Area area) {
        Label heading = new Label("Media Submissions (Evidence)");
        heading.getStyleClass().add("section-title");

        List<Media> mediaList = nav
            .services()
            .mediaService.getMediaForActivity(activity, nav.currentUser());
        boolean canReview = nav
            .services()
            .mediaService.canReviewMedia(nav.currentUser(), activity);

        Label countPill = FormUI.pill(
            mediaList.size() +
            (mediaList.size() == 1 ? " submission" : " submissions"),
            "pill-neutral"
        );
        HBox top = new HBox(8, heading, countPill);
        top.setAlignment(Pos.CENTER_LEFT);

        Label note = new Label(
            activity.isCompleted()
                ? "Upload one or more photos or videos of this completed activity. New uploads stay pending until an area organizer or administrator approves them."
                : "Once this activity is marked COMPLETED, participants can submit photo/video evidence for organizer approval."
        );
        note.setWrapText(true);
        note.getStyleClass().add("action-card-desc");

        VBox card = new VBox(12, top, note);
        if (!activity.isCompleted()) {
            card.getStyleClass().add("flat-card");
            return card;
        }

        boolean canUpload =
            nav.currentUser() != null &&
            (nav.currentUser().isAdmin() || (area != null && area.isMember()));

        if (canUpload) {
            card.getChildren().add(buildMediaUploadBox(activity));
        }

        if (mediaList.isEmpty()) {
            Label empty = new Label(
                canReview
                    ? "No media submissions yet for this activity."
                    : "No approved media yet. Be the first to submit photo or video evidence!"
            );
            empty.getStyleClass().add("action-card-desc");
            card.getChildren().add(empty);
        } else {
            VBox list = new VBox(10);
            for (Media media : mediaList) {
                list.getChildren().add(buildMediaRow(activity, media, canReview));
            }
            card.getChildren().add(list);
        }

        card.getStyleClass().add("flat-card");
        return card;
    }

    private VBox buildMediaUploadBox(Activity activity) {
        Label uploadTitle = new Label("Upload Evidence");
        uploadTitle.getStyleClass().add("field-label");

        Label selectedFileLabel = new Label("No files selected");
        selectedFileLabel.getStyleClass().add("action-card-desc");
        selectedFileLabel.setWrapText(true);
        final List<Path> selectedFiles = new ArrayList<>();

        Button chooseBtn = new Button("Choose Photo(s) / Video(s)");
        chooseBtn.getStyleClass().addAll("btn-secondary", "compact");
        chooseBtn.setOnAction(e -> {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Select Photo or Video Evidence");
            chooser
                .getExtensionFilters()
                .addAll(
                    new FileChooser.ExtensionFilter(
                        "Photos & Videos",
                        "*.jpg",
                        "*.jpeg",
                        "*.png",
                        "*.gif",
                        "*.bmp",
                        "*.webp",
                        "*.mp4",
                        "*.mov",
                        "*.m4v",
                        "*.avi",
                        "*.mkv",
                        "*.webm"
                    ),
                    new FileChooser.ExtensionFilter(
                        "Images",
                        "*.jpg",
                        "*.jpeg",
                        "*.png",
                        "*.gif",
                        "*.bmp",
                        "*.webp"
                    ),
                    new FileChooser.ExtensionFilter(
                        "Videos",
                        "*.mp4",
                        "*.mov",
                        "*.m4v",
                        "*.avi",
                        "*.mkv",
                        "*.webm"
                    )
                );
            Window window = getScene() != null ? getScene().getWindow() : null;
            List<File> chosen = window != null
                ? chooser.showOpenMultipleDialog(window)
                : chooser.showOpenMultipleDialog(null);
            if (chosen != null && !chosen.isEmpty()) {
                selectedFiles.clear();
                for (File file : chosen) {
                    selectedFiles.add(file.toPath());
                }
                selectedFileLabel.setText(
                    chosen.size() == 1
                        ? chosen.get(0).getName()
                        : chosen.size() + " files selected"
                );
            }
        });

        HBox fileRow = new HBox(10, chooseBtn, selectedFileLabel);
        fileRow.setAlignment(Pos.CENTER_LEFT);

        TextField captionField = new TextField();
        captionField.setPromptText("Optional caption or description...");
        captionField.getStyleClass().add("field");

        Label uploadBanner = FormUI.createResponseBanner();

        Button submitBtn = new Button("Submit Media");
        submitBtn.getStyleClass().addAll("btn-primary", "compact");
        submitBtn.setOnAction(e -> {
            FormUI.clearResponse(uploadBanner);
            if (selectedFiles.isEmpty()) {
                FormUI.showError(
                    uploadBanner,
                    "Please choose at least one photo or video file first."
                );
                return;
            }
            int submittedCount = 0;
            List<String> errors = new ArrayList<>();
            for (Path path : selectedFiles) {
                ServiceResult<Media> res = nav
                    .services()
                    .mediaService.submitMedia(
                        nav.currentUser(),
                        activity,
                        path,
                        captionField.getText()
                    );
                if (res.success()) {
                    submittedCount++;
                } else {
                    errors.add(
                        path.getFileName() + ": " + res.message()
                    );
                }
            }
            int submitted = submittedCount;
            if (errors.isEmpty()) {
                render();
                FormUI.showSuccess(
                    responseBanner,
                    submitted +
                    (submitted == 1
                        ? " media file submitted"
                        : " media files submitted") +
                    " and pending organizer approval."
                );
            } else {
                String errorText = String.join(" ", errors);
                if (submitted > 0) {
                    render();
                    FormUI.showError(
                        responseBanner,
                        submitted +
                        " file(s) submitted, but some failed: " +
                        errorText
                    );
                } else {
                    FormUI.showError(uploadBanner, errorText);
                }
            }
        });

        VBox uploadBox = new VBox(
            8,
            uploadTitle,
            fileRow,
            captionField,
            new HBox(10, submitBtn),
            uploadBanner
        );
        uploadBox.getStyleClass().add("media-upload-box");
        return uploadBox;
    }

    private VBox buildMediaRow(
        Activity activity,
        Media media,
        boolean canReview
    ) {
        Label fileName = new Label(media.fileName());
        fileName.getStyleClass().add("action-card-title");
        fileName.setWrapText(true);
        HBox.setHgrow(fileName, Priority.ALWAYS);

        String statusText = switch (media.status().toUpperCase()) {
            case "APPROVED" -> "APPROVED";
            case "REJECTED" -> "REJECTED";
            default -> "PENDING APPROVAL";
        };
        String statusClass = switch (media.status().toUpperCase()) {
            case "APPROVED" -> "pill-success";
            case "REJECTED" -> "pill-danger";
            default -> "pill-warning";
        };
        Label statusPill = FormUI.pill(statusText, statusClass);

        HBox titleRow = new HBox(8, fileName, statusPill);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        Label metaLbl = new Label(
            "Uploaded by " +
            media.uploaderName() +
            "  •  " +
            media.uploadedAt().format(UiFormatters.DATE_TIME_FORMAT) +
            "  •  " +
            media.formattedSize() +
            "  •  " +
            media.mediaType()
        );
        metaLbl.getStyleClass().add("stat-caption");
        metaLbl.setWrapText(true);

        VBox info = new VBox(4, titleRow, metaLbl);
        if (media.caption() != null && !media.caption().isBlank()) {
            Label caption = new Label(media.caption());
            caption.setWrapText(true);
            caption.setStyle("-fx-font-size: 13px; -fx-text-fill: #274238;");
            info.getChildren().add(caption);
        }
        if (
            media.approverName() != null &&
            !media.isPending() &&
            !media.approverName().isBlank()
        ) {
            Label reviewer = new Label(
                "Reviewed by " + media.approverName()
            );
            reviewer.getStyleClass().add("stat-caption");
            info.getChildren().add(reviewer);
        }
        HBox.setHgrow(info, Priority.ALWAYS);

        HBox actions = new HBox(8);
        actions.setAlignment(Pos.CENTER_RIGHT);

        Button openBtn = new Button("Open File");
        openBtn.getStyleClass().addAll("btn-secondary", "compact");
        openBtn.setOnAction(e -> openMediaFile(media));
        actions.getChildren().add(openBtn);

        if (canReview && media.isPending()) {
            Button approveBtn = new Button("Approve");
            approveBtn.getStyleClass().addAll("btn-primary", "compact");
            approveBtn.setOnAction(e ->
                handleMediaReview(activity, media, "APPROVED")
            );
            actions.getChildren().add(approveBtn);

            Button rejectBtn = new Button("Reject");
            rejectBtn.getStyleClass().addAll("btn-danger", "compact");
            rejectBtn.setOnAction(e ->
                handleMediaReview(activity, media, "REJECTED")
            );
            actions.getChildren().add(rejectBtn);
        }

        HBox body = new HBox(
            14,
            buildMediaPreview(media),
            info,
            actions
        );
        body.setAlignment(Pos.TOP_LEFT);

        VBox row = new VBox(body);
        row.getStyleClass().add("comment-card");
        return row;
    }

    private VBox buildMediaPreview(Media media) {
        Path path = Paths.get(media.filePath());
        boolean exists = Files.exists(path);

        VBox box = new VBox(4);
        box.setAlignment(Pos.CENTER);
        box.setPrefWidth(150);
        box.setMinWidth(120);

        if (media.isImage() && exists) {
            Image image = new Image(
                path.toUri().toString(),
                150,
                110,
                true,
                true,
                true
            );
            if (!image.isError()) {
                ImageView imageView = new ImageView(image);
                imageView.setFitWidth(150);
                imageView.setFitHeight(110);
                imageView.setPreserveRatio(true);
                imageView.setSmooth(true);
                imageView.getStyleClass().add("media-thumb");
                box.getChildren().add(imageView);
                return box;
            }
        }

        Label placeholder = new Label(
            !exists
                ? "FILE MISSING"
                : media.isVideo() ? "VIDEO" : media.mediaType()
        );
        placeholder.getStyleClass().add("media-placeholder");
        placeholder.setMaxWidth(Double.MAX_VALUE);
        box.getChildren().add(placeholder);
        return box;
    }

    private void handleMediaReview(
        Activity activity,
        Media media,
        String decision
    ) {
        if (
            "REJECTED".equals(decision) &&
            !FormUI.confirm(
                "Reject Media",
                "Reject \"" + media.fileName() + "\" and notify the uploader?"
            )
        ) {
            return;
        }
        ServiceResult<Void> res = nav
            .services()
            .mediaService.reviewMedia(
                nav.currentUser(),
                activity,
                media,
                decision
            );
        if (res.success()) {
            render();
            FormUI.showSuccess(responseBanner, res.message());
            nav.refreshNotificationsBadge();
        } else {
            FormUI.showError(responseBanner, res.message());
        }
    }

    private void openMediaFile(Media media) {
        Path path = Paths.get(media.filePath());
        if (!Files.exists(path)) {
            FormUI.showError(
                responseBanner,
                "Media file was not found on disk: " + path
            );
            return;
        }
        try {
            if (
                Desktop.isDesktopSupported() &&
                Desktop.getDesktop().isSupported(Desktop.Action.OPEN)
            ) {
                Desktop.getDesktop().open(path.toFile());
            } else {
                FormUI.showError(
                    responseBanner,
                    "Opening files is not supported on this desktop environment. Stored at: " +
                    path
                );
            }
        } catch (IOException | UnsupportedOperationException ex) {
            ex.printStackTrace();
            FormUI.showError(responseBanner, "Unable to open the media file.");
        }
    }

    private VBox buildCommentsCard(Activity activity, boolean canModerate) {
        List<Comment> comments = nav
            .services()
            .commentService.getCommentsForActivity(
                activityId,
                nav.currentUser()
            );

        Label heading = new Label("Discussion (" + comments.size() + ")");
        heading.getStyleClass().add("section-title");

        TextArea commentInput = new TextArea();
        commentInput.setPromptText(
            "Ask a question or share an update with participants..."
        );
        commentInput.setWrapText(true);
        commentInput.setPrefRowCount(2);
        commentInput.getStyleClass().add("field");

        Label commentBanner = FormUI.createResponseBanner();

        Button postBtn = new Button("Post Comment");
        postBtn.getStyleClass().addAll("btn-primary", "compact");
        postBtn.setOnAction(e -> {
            FormUI.clearResponse(commentBanner);
            ServiceResult<Void> res = nav
                .services()
                .commentService.postComment(
                    nav.currentUser(),
                    activity,
                    commentInput.getText()
                );
            if (res.success()) {
                render();
                FormUI.showSuccess(responseBanner, res.message());
            } else {
                FormUI.showError(commentBanner, res.message());
            }
        });

        HBox postRow = new HBox(10, FormUI.horizontalSpacer(), postBtn);
        VBox card = new VBox(
            12,
            heading,
            commentInput,
            commentBanner,
            postRow
        );

        if (comments.isEmpty()) {
            Label empty = new Label(
                "No comments yet. Start the conversation!"
            );
            empty.getStyleClass().add("action-card-desc");
            card.getChildren().add(empty);
        } else {
            VBox list = new VBox(10);
            for (Comment c : comments) {
                list
                    .getChildren()
                    .add(buildCommentRow(activity, c, canModerate));
            }
            card.getChildren().add(list);
        }

        card.getStyleClass().add("flat-card");
        return card;
    }

    private VBox buildCommentRow(
        Activity activity,
        Comment comment,
        boolean canModerate
    ) {
        Label avatar = FormUI.avatar(comment.authorName());
        Label authorLbl = new Label(comment.authorName());
        authorLbl.getStyleClass().add("field-label");

        Label timeLbl = new Label(
            comment.postedAt().format(UiFormatters.DATE_TIME_FORMAT)
        );
        timeLbl.getStyleClass().add("stat-caption");

        HBox meta = new HBox(8, authorLbl, timeLbl);
        meta.setAlignment(Pos.CENTER_LEFT);
        if (!comment.isVisible()) {
            meta.getChildren().add(FormUI.pill(comment.status(), "pill-danger"));
        }

        HBox header = new HBox(10, avatar, meta, FormUI.horizontalSpacer());
        header.setAlignment(Pos.CENTER_LEFT);

        boolean isAuthor =
            nav.currentUser().userId() != null &&
            nav.currentUser().userId().equals(comment.userId());
        if ((isAuthor || canModerate) && comment.isVisible()) {
            Button removeBtn = new Button(
                isAuthor ? "Delete" : "Hide"
            );
            removeBtn.getStyleClass().add("btn-ghost");
            removeBtn.setOnAction(e -> {
                ServiceResult<Void> res = nav
                    .services()
                    .commentService.hideComment(
                        nav.currentUser(),
                        activity,
                        comment
                    );
                if (res.success()) {
                    render();
                    FormUI.showSuccess(responseBanner, res.message());
                } else {
                    FormUI.showError(responseBanner, res.message());
                }
            });
            header.getChildren().add(removeBtn);
        }

        Label bodyLbl = new Label(comment.content());
        bodyLbl.setWrapText(true);
        bodyLbl.setStyle("-fx-font-size: 13.5px; -fx-text-fill: #122620;");

        VBox card = new VBox(8, header, bodyLbl);
        card.getStyleClass().add("comment-card");
        return card;
    }

    private void updateStatus(Activity activity, String newStatus) {
        FormUI.clearResponse(responseBanner);
        ServiceResult<Void> res = nav
            .services()
            .activityService.updateStatus(
                nav.currentUser(),
                activity,
                newStatus
            );
        if (res.success()) {
            nav.refreshNotificationsBadge();
            render();
            FormUI.showSuccess(responseBanner, res.message());
        } else {
            FormUI.showError(responseBanner, res.message());
        }
    }
}

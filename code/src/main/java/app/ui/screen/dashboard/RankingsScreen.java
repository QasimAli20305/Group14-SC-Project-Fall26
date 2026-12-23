package app.ui.screen.dashboard;

import app.domain.model.ActivityType;
import app.domain.model.Area;
import app.domain.model.AreaRanking;
import app.ui.component.FormUI;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class RankingsScreen extends VBox {

    private final DashboardNavigator nav;
    private final VBox listBox = new VBox(10);
    private final ComboBox<String> periodBox = new ComboBox<>();
    private final ComboBox<ActivityType> typeBox = new ComboBox<>();

    public RankingsScreen(DashboardNavigator nav) {
        this.nav = nav;

        HBox header = FormUI.pageHeader(
            "Area Rankings",
            "Leaderboard recognizing neighborhood communities by completed environmental activities and impact points."
        );

        periodBox.getItems().setAll("All Time", "This Month", "Last 30 Days");
        periodBox.getSelectionModel().selectFirst();
        periodBox.getStyleClass().add("field");
        periodBox.valueProperty().addListener((o, a, b) -> loadRankings());

        ActivityType allTypes = new ActivityType(
            0,
            "All Activity Types",
            "",
            0,
            true
        );
        typeBox.getItems().add(allTypes);
        typeBox
            .getItems()
            .addAll(nav.services().activityService.getActiveActivityTypes());
        typeBox.getSelectionModel().selectFirst();
        typeBox.getStyleClass().add("field");
        typeBox.setCellFactory(cb -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(ActivityType item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.name());
            }
        });
        typeBox.setButtonCell(new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(ActivityType item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.name());
            }
        });
        typeBox.valueProperty().addListener((o, a, b) -> loadRankings());

        HBox filters = new HBox(12, periodBox, typeBox);
        filters.setAlignment(Pos.CENTER_LEFT);

        VBox content = new VBox(18, header, filters, listBox);
        content.getStyleClass().add("dashboard-content");

        ScrollPane scrollPane = FormUI.scrollWrap(content);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        getChildren().setAll(scrollPane);

        loadRankings();
    }

    private void loadRankings() {
        listBox.getChildren().clear();

        String periodCode = switch (periodBox.getValue()) {
            case "This Month" -> "THIS_MONTH";
            case "Last 30 Days" -> "LAST_30_DAYS";
            default -> "ALL_TIME";
        };
        ActivityType selectedType = typeBox.getValue();
        Integer typeId =
            selectedType != null && selectedType.typeId() > 0
                ? selectedType.typeId()
                : null;

        List<AreaRanking> rankings = nav
            .services()
            .rankingService.getAreaRankings(typeId, periodCode);

        if (rankings.isEmpty()) {
            listBox
                .getChildren()
                .add(
                    FormUI.emptyState(
                        "No active areas yet",
                        "Create an area and complete environmental activities to appear on the leaderboard.",
                        null
                    )
                );
            return;
        }

        boolean anyCompleted = rankings
            .stream()
            .anyMatch(r -> r.completedCount() > 0);
        if (!anyCompleted) {
            listBox
                .getChildren()
                .add(
                    FormUI.emptyState(
                        "Ranking not available yet",
                        "No completed activities match this filter. Rankings appear once an area marks an activity as COMPLETED.",
                        null
                    )
                );
            return;
        }

        Set<Integer> joinedAreaIds = nav
            .services()
            .areaService.getJoinedAreas(nav.currentUser())
            .stream()
            .map(Area::areaId)
            .collect(Collectors.toSet());

        for (AreaRanking r : rankings) {
            listBox
                .getChildren()
                .add(
                    buildRankRow(r, joinedAreaIds.contains(r.areaId()))
                );
        }
    }

    private HBox buildRankRow(AreaRanking r, boolean isMyArea) {
        Label badge = new Label("#" + r.rankPosition());
        badge.getStyleClass().add("rank-badge");
        if (r.rankPosition() == 1) badge.getStyleClass().add("top1");
        else if (r.rankPosition() == 2) badge.getStyleClass().add("top2");
        else if (r.rankPosition() == 3) badge.getStyleClass().add("top3");

        Label nameLbl = new Label(r.areaName());
        nameLbl.getStyleClass().add("action-card-title");

        HBox titleRow = new HBox(8, nameLbl);
        titleRow.setAlignment(Pos.CENTER_LEFT);
        if (isMyArea) {
            titleRow
                .getChildren()
                .add(FormUI.pill("YOUR AREA", "pill-success"));
        }

        Label metaLbl = new Label(
            r.city() +
            "  •  " +
            r.completedCount() +
            " completed drives  •  " +
            r.memberCount() +
            " members"
        );
        metaLbl.getStyleClass().add("action-card-desc");

        VBox info = new VBox(3, titleRow, metaLbl);
        HBox.setHgrow(info, Priority.ALWAYS);

        Label scorePill = FormUI.pill(r.totalPoints() + " pts", "pill-accent");
        scorePill.setStyle("-fx-font-size: 13px; -fx-padding: 5px 12px;");

        HBox row = new HBox(14, badge, info, scorePill);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().addAll("list-card", "clickable");
        row.setOnMouseClicked(e -> nav.goArea(r.areaId()));
        return row;
    }
}

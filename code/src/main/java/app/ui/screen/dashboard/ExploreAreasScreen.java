package app.ui.screen.dashboard;

import app.domain.model.Area;
import app.domain.model.ServiceResult;
import app.ui.component.FormUI;
import java.util.List;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class ExploreAreasScreen extends VBox {

    private final DashboardNavigator nav;
    private final VBox listContainer = new VBox(12);
    private final Label responseBanner = FormUI.createResponseBanner();
    private final TextField searchField = new TextField();

    public ExploreAreasScreen(DashboardNavigator nav) {
        this.nav = nav;

        Button createBtn = new Button("+ Create Area");
        createBtn.getStyleClass().addAll("btn-primary", "compact");
        createBtn.setOnAction(e -> nav.goCreateArea());

        HBox header = FormUI.pageHeader(
            "Explore Areas",
            "Discover local neighborhood communities and join environmental initiatives.",
            createBtn
        );

        searchField.setPromptText(
            "Search by area name, city, or neighborhood..."
        );
        searchField.getStyleClass().add("field");
        HBox.setHgrow(searchField, Priority.ALWAYS);
        searchField.setOnAction(e -> loadAreas());

        Button searchBtn = new Button("Search");
        searchBtn.getStyleClass().addAll("btn-secondary", "compact");
        searchBtn.setOnAction(e -> loadAreas());

        HBox searchRow = new HBox(10, searchField, searchBtn);
        searchRow.setAlignment(Pos.CENTER_LEFT);

        VBox content = new VBox(
            20,
            header,
            searchRow,
            responseBanner,
            listContainer
        );
        content.getStyleClass().add("dashboard-content");

        ScrollPane scrollPane = FormUI.scrollWrap(content);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        getChildren().setAll(scrollPane);

        loadAreas();
    }

    private void loadAreas() {
        FormUI.clearResponse(responseBanner);
        listContainer.getChildren().clear();
        List<Area> areas = nav
            .services()
            .areaService.discoverAreas(
                nav.currentUser(),
                searchField.getText()
            );

        if (areas.isEmpty()) {
            Button createCta = new Button("Create a New Area");
            createCta.getStyleClass().addAll("btn-primary", "compact");
            createCta.setOnAction(e -> nav.goCreateArea());

            listContainer
                .getChildren()
                .add(
                    FormUI.emptyState(
                        "No matching areas found",
                        "Try a different search term or create a new neighborhood area.",
                        createCta
                    )
                );
            return;
        }

        for (Area area : areas) {
            listContainer.getChildren().add(buildAreaRow(area));
        }
    }

    private HBox buildAreaRow(Area area) {
        Label nameLabel = new Label(area.name());
        nameLabel.getStyleClass().add("action-card-title");

        HBox titleRow = new HBox(8, nameLabel);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        if (area.isMember()) {
            titleRow
                .getChildren()
                .add(
                    FormUI.pill(
                        area.currentUserRole() != null
                            ? area.currentUserRole()
                            : "MEMBER",
                        area.isOrganizer() ? "pill-accent" : "pill-success"
                    )
                );
        }

        Label locLabel = new Label(area.locationLabel());
        locLabel.getStyleClass().add("action-card-cta");

        Label descLabel = new Label(area.description());
        descLabel.getStyleClass().add("action-card-desc");
        descLabel.setWrapText(true);

        Label statsLabel = new Label(
            area.memberCount() +
            " members  •  " +
            area.activityCount() +
            " activities  •  Organized by " +
            area.creatorName()
        );
        statsLabel.getStyleClass().add("stat-caption");

        VBox info = new VBox(5, titleRow, locLabel, descLabel, statsLabel);
        HBox.setHgrow(info, Priority.ALWAYS);

        Button openBtn = new Button("Open Workspace");
        openBtn.getStyleClass().addAll("btn-secondary", "compact");
        openBtn.setOnAction(e -> nav.goArea(area.areaId()));

        HBox actions = new HBox(8);
        actions.setAlignment(Pos.CENTER_RIGHT);

        if (area.isMember()) {
            actions.getChildren().add(openBtn);
        } else {
            Button joinBtn = new Button("Join Area");
            joinBtn.getStyleClass().addAll("btn-primary", "compact");
            joinBtn.setOnAction(e -> {
                FormUI.clearResponse(responseBanner);
                ServiceResult<Void> res = nav
                    .services()
                    .areaService.joinArea(nav.currentUser(), area.areaId());
                if (res.success()) {
                    FormUI.showSuccess(responseBanner, res.message());
                    loadAreas();
                } else {
                    FormUI.showError(responseBanner, res.message());
                }
            });
            actions.getChildren().addAll(openBtn, joinBtn);
        }

        HBox card = new HBox(16, info, actions);
        card.setAlignment(Pos.CENTER_LEFT);
        card.getStyleClass().add("list-card");
        return card;
    }
}

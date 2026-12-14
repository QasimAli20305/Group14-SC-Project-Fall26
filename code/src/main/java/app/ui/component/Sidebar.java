package app.ui.component;

import app.AppConfig;
import app.domain.service.Services;
import app.ui.Navigator;
import app.ui.screen.HomeScreen;
import app.ui.screen.dashboard.CreateActivityScreen;
import app.ui.screen.dashboard.CreateAreaScreen;
import app.ui.screen.dashboard.HomeContent;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class Sidebar extends VBox {

    public Sidebar(Navigator navigator, Services services, String email) {
        Label logoText = new Label(AppConfig.APP_LOGO_TEXT);
        HBox logoTextWrapper = new HBox(logoText);
        logoTextWrapper.setAlignment(Pos.CENTER);
        logoText.getStyleClass().add("logo-text");

        Button homeButton = new Button("Home");
        Button createAreaButton = new Button("Create Area");
        Button createActivityButton = new Button("Create Activity");
        Button signOutButton = new Button("Sign Out");

        homeButton.getStyleClass().add("active");

        homeButton.setOnAction(e -> {
            navigator.switchTab(new HomeContent(navigator, services, email));
            setActiveButton(homeButton, createAreaButton, createActivityButton);
        });

        createAreaButton.setOnAction(e -> {
            navigator.switchTab(new CreateAreaScreen());
            setActiveButton(createAreaButton, homeButton, createActivityButton);
        });

        createActivityButton.setOnAction(e -> {
            navigator.switchTab(new CreateActivityScreen());
            setActiveButton(createActivityButton, homeButton, createAreaButton);
        });

        signOutButton.setOnAction(e -> {
            navigator.showScreen(new HomeScreen(navigator, services));
        });

        getChildren().setAll(
            logoTextWrapper,
            homeButton,
            createAreaButton,
            createActivityButton,
            signOutButton
        );
        setSpacing(2);
        setPrefWidth(250);
        getStyleClass().add("sidebar");
    }

    private void setActiveButton(Button activeButton, Button... otherButtons) {
        activeButton.getStyleClass().remove("active");
        activeButton.getStyleClass().add("active");

        for (Button button : otherButtons) {
            button.getStyleClass().remove("active");
        }
    }
}

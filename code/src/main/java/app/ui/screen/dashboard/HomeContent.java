package app.ui.screen.dashboard;

import app.domain.model.User;
import app.domain.service.Services;
import app.ui.Navigator;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;

public class HomeContent extends BorderPane {

    public HomeContent(Navigator navigator, Services services, String email) {
        User user = services.authService.getUserByEmail(email);

        Label label = new Label("Welcome, " + user.fullName());
        label.getStyleClass().add("page-heading");

        setCenter(label);
        BorderPane.setAlignment(label, Pos.TOP_LEFT);
        getStyleClass().add("dashboard-content");
    }
}

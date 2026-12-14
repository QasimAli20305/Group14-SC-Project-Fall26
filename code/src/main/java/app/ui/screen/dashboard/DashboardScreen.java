package app.ui.screen.dashboard;

import app.domain.service.Services;
import app.ui.Navigator;
import app.ui.component.Sidebar;
import javafx.scene.layout.BorderPane;

public class DashboardScreen extends BorderPane {

    public DashboardScreen(
        Navigator navigator,
        Services services,
        String email
    ) {
        setLeft(new Sidebar(navigator, services, email));
        setCenter(new HomeContent(navigator, services, email));
        getStyleClass().add("dashboard-screen");
    }
}

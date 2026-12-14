package app;

import app.data.repository.LocationRepository;
import app.data.repository.UserRepository;
import app.domain.service.AuthService;
import app.domain.service.Services;
import app.ui.Navigator;
import app.ui.screen.HomeScreen;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

public class App extends Application {

    // Create domain services
    AuthService authService = new AuthService(
        new UserRepository(),
        new LocationRepository()
    );
    Services services = new Services(authService);

    @Override
    public void start(Stage stage) {
        Scene scene = new Scene(
            new Pane(),
            AppConfig.APP_INITIAL_WIDTH,
            AppConfig.APP_INITIAL_HEIGHT
        );

        scene
            .getStylesheets()
            .add(getClass().getResource("/styles.css").toExternalForm());

        // Start with home screen
        Navigator navigator = new Navigator(scene);
        navigator.showScreen(new HomeScreen(navigator, services));

        stage.setTitle(AppConfig.APP_NAME);
        stage.setMinWidth(AppConfig.APP_MIN_WIDTH);
        stage.setMinHeight(AppConfig.APP_MIN_HEIGHT);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

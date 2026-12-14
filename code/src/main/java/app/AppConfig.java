package app;

import io.github.cdimascio.dotenv.Dotenv;

public class AppConfig {

    // Prevents anyone from instantiating this class
    private AppConfig() {}

    public static final String APP_NAME =
        "Environmental Activities Monitoring Platform";
    public static final String APP_LOGO_TEXT = "EAMP";

    public static final int APP_INITIAL_WIDTH = 1200;
    public static final int APP_INITIAL_HEIGHT = 800;
    public static final int APP_MIN_WIDTH = 800;
    public static final int APP_MIN_HEIGHT = 600;

    private static Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
    public static final String DB_URL = dotenv.get("DB_URL");
    public static final String DB_USER = dotenv.get("DB_USER");
    public static final String DB_PASS = dotenv.get("DB_PASS");
}

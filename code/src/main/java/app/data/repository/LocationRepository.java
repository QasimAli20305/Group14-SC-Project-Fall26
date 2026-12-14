package app.data.repository;

import app.data.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class LocationRepository {

    private static final String INSERT_LOCATION =
        "INSERT INTO location (city) VALUES (?)";

    public int create(String city) throws SQLException {
        try (
            Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(
                INSERT_LOCATION,
                Statement.RETURN_GENERATED_KEYS
            )
        ) {
            statement.setString(1, city);
            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (!generatedKeys.next()) {
                    throw new SQLException(
                        "Creating location failed, no ID returned."
                    );
                }

                return generatedKeys.getInt(1);
            }
        }
    }
}

package app.data.repository;

import app.data.Database;
import app.domain.model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;

public class UserRepository {

    private static final String SELECT_BY_EMAIL = """
    SELECT user_id, location_id, full_name, email, password_hash, phone, is_admin, status, created_at
    FROM users
    WHERE email = ?
    """;

    private static final String INSERT_USER = """
    INSERT INTO users (location_id, full_name, email, password_hash, phone, is_admin, status)
    VALUES (?, ?, ?, ?, ?, ?, ?)
    """;

    public User findByEmail(String email) throws SQLException {
        try (
            Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(
                SELECT_BY_EMAIL
            )
        ) {
            statement.setString(1, email);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }

                return mapUser(resultSet);
            }
        }
    }

    public User save(User user) throws SQLException {
        try (
            Connection connection = Database.getConnection();
            PreparedStatement statement = connection.prepareStatement(
                INSERT_USER,
                Statement.RETURN_GENERATED_KEYS
            )
        ) {
            if (user.locationId() == null) {
                statement.setNull(1, Types.INTEGER);
            } else {
                statement.setInt(1, user.locationId());
            }

            statement.setString(2, user.fullName());
            statement.setString(3, user.email());
            statement.setString(4, user.passwordHash());

            if (user.phone() == null) {
                statement.setNull(5, Types.VARCHAR);
            } else {
                statement.setString(5, user.phone());
            }

            statement.setBoolean(6, user.isAdmin());
            statement.setString(7, user.status());

            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (!generatedKeys.next()) {
                    throw new SQLException(
                        "Creating user failed, no ID returned."
                    );
                }

                return new User(
                    generatedKeys.getInt(1),
                    user.locationId(),
                    user.fullName(),
                    user.email(),
                    user.passwordHash(),
                    user.phone(),
                    user.isAdmin(),
                    user.status(),
                    user.createdAt()
                );
            }
        }
    }

    private User mapUser(ResultSet resultSet) throws SQLException {
        Integer locationId = resultSet.getObject("location_id", Integer.class);

        return new User(
            resultSet.getInt("user_id"),
            locationId,
            resultSet.getString("full_name"),
            resultSet.getString("email"),
            resultSet.getString("password_hash"),
            resultSet.getString("phone"),
            resultSet.getBoolean("is_admin"),
            resultSet.getString("status"),
            resultSet.getTimestamp("created_at").toLocalDateTime()
        );
    }
}

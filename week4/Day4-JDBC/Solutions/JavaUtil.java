import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JavaUtil {
    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/testdb";

    private Connection getConnection(boolean rewriteBatchedStatements) throws SQLException {
        String url = System.getenv("JDBC_URL");
        if (url == null || url.trim().isEmpty()) {
            url = DEFAULT_URL;
        }
        if (rewriteBatchedStatements) {
            if (url.toLowerCase().contains("rewritebatchedstatements=")) {
                url = url.replaceAll("(?i)([?&]rewriteBatchedStatements=)(true|false)", "$1true");
            } else {
                url += (url.contains("?") ? "&" : "?") + "rewriteBatchedStatements=true";
            }
        }
        String user = System.getenv("JDBC_USER");
        String password = System.getenv("JDBC_PASSWORD");
        if (user == null || user.trim().isEmpty()) {
            throw new SQLException("Set JDBC_USER in your environment.");
        }
        if (password == null) {
            throw new SQLException("Set JDBC_PASSWORD in your environment.");
        }
        return DriverManager.getConnection(url, user, password);
    }

    private UserDTO mapRow(ResultSet resultSet) throws SQLException {
        return new UserDTO(
                resultSet.getLong("id"),
                resultSet.getString("firstname"),
                resultSet.getString("lastname"),
                resultSet.getString("email"));
    }

    public List<UserDTO> findByLastname(String lastname) throws SQLException {
        String sql = "SELECT id, email, firstname, lastname FROM Users WHERE lastname = ? ORDER BY id";
        List<UserDTO> users = new ArrayList<UserDTO>();
        try (Connection connection = getConnection(false);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, lastname);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    users.add(mapRow(resultSet));
                }
            }
        }
        return users;
    }

    public void insertUser(UserDTO user) throws SQLException {
        String sql = "INSERT INTO Users (id, email, firstname, lastname) VALUES (?, ?, ?, ?)";
        try (Connection connection = getConnection(false);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindUser(statement, user);
            statement.executeUpdate();
        }
    }

    public void insertUsersOneByOne(List<UserDTO> users) throws SQLException {
        for (UserDTO user : users) {
            insertUser(user); // Deliberately opens one connection for each row as the slow baseline.
        }
    }

    public int[] insertUsersBatch(List<UserDTO> users, boolean rewriteBatchedStatements) throws SQLException {
        String sql = "INSERT INTO Users (id, email, firstname, lastname) VALUES (?, ?, ?, ?)";
        try (Connection connection = getConnection(rewriteBatchedStatements)) {
            boolean originalAutoCommit = connection.getAutoCommit();
            boolean committed = false;
            connection.setAutoCommit(false);
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                for (UserDTO user : users) {
                    bindUser(statement, user);
                    statement.addBatch();
                }
                int[] results = statement.executeBatch();
                connection.commit();
                committed = true;
                return results;
            } catch (SQLException | RuntimeException error) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    error.addSuppressed(rollbackError);
                }
                throw error;
            } finally {
                if (committed) {
                    connection.setAutoCommit(originalAutoCommit);
                }
            }
        }
    }

    private void bindUser(PreparedStatement statement, UserDTO user) throws SQLException {
        statement.setLong(1, user.getId());
        statement.setString(2, user.getEmail());
        statement.setString(3, user.getFirstName());
        statement.setString(4, user.getLastName());
    }

    public List<UserDTO> getUsersPage(int pageNumber, int pageSize) throws SQLException {
        validatePage(pageNumber, pageSize);
        long offset = Math.multiplyExact((long) pageNumber - 1L, (long) pageSize);
        String sql = "SELECT id, email, firstname, lastname FROM Users ORDER BY id LIMIT ? OFFSET ?";
        List<UserDTO> users = new ArrayList<UserDTO>();
        try (Connection connection = getConnection(false);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, pageSize);
            statement.setLong(2, offset);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    users.add(mapRow(resultSet));
                }
            }
        }
        return users;
    }

    public List<UserDTO> getUsersAfter(long lastSeenId, int pageSize) throws SQLException {
        if (pageSize < 1 || pageSize > 1000) {
            throw new IllegalArgumentException("pageSize must be between 1 and 1000");
        }
        String sql = "SELECT id, email, firstname, lastname FROM Users WHERE id > ? ORDER BY id LIMIT ?";
        List<UserDTO> users = new ArrayList<UserDTO>();
        try (Connection connection = getConnection(false);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, lastSeenId);
            statement.setInt(2, pageSize);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    users.add(mapRow(resultSet));
                }
            }
        }
        return users;
    }

    public void deleteBenchmarkRows() throws SQLException {
        String sql = "DELETE FROM Users WHERE id BETWEEN ? AND ?";
        try (Connection connection = getConnection(false);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, 300000L);
            statement.setLong(2, 300999L);
            statement.executeUpdate();
        }
    }

    private void validatePage(int pageNumber, int pageSize) {
        if (pageNumber < 1) {
            throw new IllegalArgumentException("pageNumber must be at least 1");
        }
        if (pageSize < 1 || pageSize > 1000) {
            throw new IllegalArgumentException("pageSize must be between 1 and 1000");
        }
    }
}

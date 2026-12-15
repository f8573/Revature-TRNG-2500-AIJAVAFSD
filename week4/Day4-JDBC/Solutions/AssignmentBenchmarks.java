import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Runs repeatable timing comparisons for the JDBC optimization lab. */
public class AssignmentBenchmarks {
    private static final long BENCHMARK_ID_START = 300000L;
    private static final int BENCHMARK_ROWS = 1000;
    private static final int SEARCH_TRIALS = 5;
    private static final int PAGE_TRIALS = 7;

    public static void main(String[] args) throws Exception {
        JavaUtil database = new JavaUtil();
        printDatabaseVersion();
        System.out.println("Fixture rows: " + countFixtureRows());

        setLastNameIndex(false);
        System.out.println("\nD1 equality search without lastname index");
        runSearchTrials(database);
        setLastNameIndex(true);
        System.out.println("\nD1 equality search with lastname index");
        runSearchTrials(database);

        List<UserDTO> benchmarkUsers = createBenchmarkUsers();
        database.deleteBenchmarkRows();
        long start = System.nanoTime();
        database.insertUsersOneByOne(benchmarkUsers);
        printElapsed("D2 one connection per row", start, verifyBenchmarkRows());

        database.deleteBenchmarkRows();
        start = System.nanoTime();
        database.insertUsersBatch(benchmarkUsers, false);
        printElapsed("D2 batch, rewrite disabled", start, verifyBenchmarkRows());

        database.deleteBenchmarkRows();
        start = System.nanoTime();
        database.insertUsersBatch(benchmarkUsers, true);
        printElapsed("D2 batch, rewrite enabled", start, verifyBenchmarkRows());
        database.deleteBenchmarkRows();

        System.out.println("\nD3 page 4000, 20 rows");
        runPageTrials(database, false);
        runPageTrials(database, true);
    }

    private static void printDatabaseVersion() throws SQLException {
        try (Connection connection = getConnection(); Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT VERSION()")) {
            result.next();
            System.out.println("MySQL version: " + result.getString(1));
        }
    }

    private static long countFixtureRows() throws SQLException {
        try (Connection connection = getConnection(); Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT COUNT(*) FROM Users WHERE id BETWEEN 100000 AND 199999")) {
            result.next();
            return result.getLong(1);
        }
    }

    private static Connection getConnection() throws SQLException {
        String url = System.getenv("JDBC_URL");
        String user = System.getenv("JDBC_USER");
        String password = System.getenv("JDBC_PASSWORD");
        if (url == null || user == null || password == null) {
            throw new SQLException("Set JDBC_URL, JDBC_USER, and JDBC_PASSWORD first.");
        }
        return DriverManager.getConnection(url, user, password);
    }

    private static void setLastNameIndex(boolean create) throws SQLException {
        try (Connection connection = getConnection(); Statement statement = connection.createStatement()) {
            if (create && !hasLastNameIndex(connection)) {
                statement.executeUpdate("CREATE INDEX idx_lastname ON Users(lastname)");
            } else if (!create && hasLastNameIndex(connection)) {
                statement.executeUpdate("DROP INDEX idx_lastname ON Users");
            }
            statement.execute("ANALYZE TABLE Users");
        }
    }

    private static boolean hasLastNameIndex(Connection connection) throws SQLException {
        try (ResultSet result = connection.getMetaData().getIndexInfo(null, null, "Users", false, false)) {
            while (result.next()) {
                if ("idx_lastname".equalsIgnoreCase(result.getString("INDEX_NAME"))) return true;
            }
        }
        return false;
    }

    private static void runSearchTrials(JavaUtil database) throws SQLException {
        List<Long> times = new ArrayList<Long>();
        for (int i = 0; i < SEARCH_TRIALS; i++) {
            long start = System.nanoTime();
            List<UserDTO> result = database.findByLastname("Last150000");
            long elapsed = (System.nanoTime() - start) / 1_000_000;
            if (result.size() != 1) throw new SQLException("Expected one match, got " + result.size());
            times.add(elapsed);
            System.out.println("trial " + (i + 1) + ": " + elapsed + " ms, rows=" + result.size());
        }
        System.out.println("mean: " + mean(times) + " ms");
    }

    private static List<UserDTO> createBenchmarkUsers() {
        List<UserDTO> users = new ArrayList<UserDTO>(BENCHMARK_ROWS);
        for (int i = 0; i < BENCHMARK_ROWS; i++) {
            users.add(new UserDTO(BENCHMARK_ID_START + i, "First" + i, "Last" + i, "batch" + i + "@test.com"));
        }
        return users;
    }

    private static long verifyBenchmarkRows() throws SQLException {
        try (Connection connection = getConnection(); Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT COUNT(*) FROM Users WHERE id BETWEEN 300000 AND 300999")) {
            result.next();
            long count = result.getLong(1);
            if (count != BENCHMARK_ROWS) throw new SQLException("Expected " + BENCHMARK_ROWS + " inserted rows, got " + count);
            return count;
        }
    }

    private static void printElapsed(String label, long start, long rows) {
        System.out.println(label + ": " + ((System.nanoTime() - start) / 1_000_000) + " ms; rows=" + rows);
    }

    private static void runPageTrials(JavaUtil database, boolean keyset) throws SQLException {
        List<Long> times = new ArrayList<Long>();
        List<UserDTO> lastPage = null;
        for (int i = 0; i < PAGE_TRIALS; i++) {
            long start = System.nanoTime();
            List<UserDTO> page = keyset ? database.getUsersAfter(179979L, 20) : database.getUsersPage(4000, 20);
            long elapsed = (System.nanoTime() - start) / 1_000_000;
            if (page.size() != 20) throw new SQLException("Expected 20 rows, got " + page.size());
            times.add(elapsed);
            lastPage = page;
        }
        String label = keyset ? "keyset" : "offset";
        System.out.println(label + " mean: " + mean(times) + " ms; firstId=" + lastPage.get(0).getId()
                + "; lastId=" + lastPage.get(lastPage.size() - 1).getId());
    }

    private static long mean(List<Long> values) {
        long sum = 0;
        for (long value : values) sum += value;
        return sum / values.size();
    }
}

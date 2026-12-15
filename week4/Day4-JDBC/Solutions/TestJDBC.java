import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class TestJDBC {
    private static final JavaUtil database = new JavaUtil();

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;
            while (running) {
                System.out.println("\n7. Search users by last name");
                System.out.println("8. Compare insert methods");
                System.out.println("9. Compare pagination methods");
                System.out.println("0. Exit");
                System.out.print("Choose an option: ");
                String choice = scanner.nextLine().trim();
                try {
                    switch (choice) {
                        case "7": searchByLastName(scanner); break;
                        case "8": compareInserts(scanner); break;
                        case "9": comparePages(scanner); break;
                        case "0": running = false; break;
                        default: System.out.println("Choose 7, 8, 9, or 0.");
                    }
                } catch (SQLException | IllegalArgumentException error) {
                    System.err.println("Operation failed: " + error.getMessage());
                }
            }
        }
    }

    private static void searchByLastName(Scanner scanner) throws SQLException {
        System.out.print("Last name: ");
        String lastname = scanner.nextLine();
        long start = System.currentTimeMillis();
        List<UserDTO> users = database.findByLastname(lastname);
        long elapsed = System.currentTimeMillis() - start;
        printUsers(users);
        System.out.println("Rows: " + users.size() + "; elapsed: " + elapsed + " ms");
    }

    private static void compareInserts(Scanner scanner) throws SQLException {
        System.out.println("1. One connection per row (baseline)");
        System.out.println("2. Batch, rewriteBatchedStatements disabled");
        System.out.println("3. Batch, rewriteBatchedStatements enabled");
        System.out.print("Choose an insert mode: ");
        String mode = scanner.nextLine().trim();
        if (!mode.equals("1") && !mode.equals("2") && !mode.equals("3")) {
            throw new IllegalArgumentException("Choose 1, 2, or 3");
        }

        database.deleteBenchmarkRows();
        List<UserDTO> users = benchmarkUsers();
        long start = System.currentTimeMillis();
        if (mode.equals("1")) {
            database.insertUsersOneByOne(users);
        } else {
            database.insertUsersBatch(users, mode.equals("3"));
        }
        long elapsed = System.currentTimeMillis() - start;
        System.out.println("Inserted " + users.size() + " rows in " + elapsed + " ms");
        System.out.println("The next run deletes these benchmark IDs before inserting again.");
    }

    private static void comparePages(Scanner scanner) throws SQLException {
        System.out.println("1. Offset page 4000, 20 rows");
        System.out.println("2. Keyset page 4000, 20 rows");
        System.out.print("Choose a pagination mode: ");
        String mode = scanner.nextLine().trim();
        long start = System.currentTimeMillis();
        List<UserDTO> users;
        if (mode.equals("1")) {
            users = database.getUsersPage(4000, 20);
        } else if (mode.equals("2")) {
            // Fixture IDs begin at 100000; page 4000 starts at 179980.
            users = database.getUsersAfter(179979L, 20);
        } else {
            throw new IllegalArgumentException("Choose 1 or 2");
        }
        long elapsed = System.currentTimeMillis() - start;
        printUsers(users);
        System.out.println("Rows: " + users.size() + "; elapsed: " + elapsed + " ms");
    }

    private static List<UserDTO> benchmarkUsers() {
        List<UserDTO> users = new ArrayList<UserDTO>(1000);
        for (int i = 0; i < 1000; i++) {
            users.add(new UserDTO(300000L + i, "First" + i, "Last" + i, "batch" + i + "@test.com"));
        }
        return users;
    }

    private static void printUsers(List<UserDTO> users) {
        for (UserDTO user : users) {
            System.out.println(user);
        }
    }
}

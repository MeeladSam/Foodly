package persistence;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.sql.Connection;
import java.sql.ResultSet;

public class DatabaseConnectionTest {

    @Test
    void testDatabaseConnection() throws Exception {

        try (Connection conn = DatabaseConnection.getConnection();
             ResultSet rs = conn.createStatement()
                     .executeQuery("SELECT name FROM sqlite_master WHERE type='table' AND name='users'")) {

            assertFalse(conn.isClosed());
            assertTrue(rs.next());
        }
    }
}
/*
 * Tests the connection to the SQLite database.
 * Verifies that:
 * 1. The database connection is successfully opened.
 * 2. The connection is not closed.
 * 3. The 'users' table exists in the database.
 * 4. Database resources are automatically closed using try-with-resources.
 */
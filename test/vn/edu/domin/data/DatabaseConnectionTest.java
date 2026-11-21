package vn.edu.domin.data;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;

class DatabaseConnectionTest {
    @TempDir Path temporary;

    @Test
    void missingConfigProducesHelpfulMessage() {
        SQLException ex =
                assertThrows(
                        SQLException.class,
                        () ->
                                new DatabaseConnection(temporary.resolve("missing.properties"))
                                        .open());
        assertTrue(ex.getMessage().contains("config/database.properties"));
    }

    @Test
    void unsupportedDriverIsRejectedBeforeConnecting() throws Exception {
        Path config = temporary.resolve("database.properties");
        Files.writeString(config, "db.url=jdbc:sqlite:demo\ndb.user=test\ndb.password=test\n");
        SQLException ex =
                assertThrows(SQLException.class, () -> new DatabaseConnection(config).open());
        assertTrue(ex.getMessage().contains("db.url"));
    }

    @Test
    void incompleteConfigIsRejectedBeforeConnecting() throws Exception {
        Path config = temporary.resolve("database.properties");
        Files.writeString(config, "db.url=jdbc:mariadb://localhost:3306/do_min\n");
        SQLException ex =
                assertThrows(SQLException.class, () -> new DatabaseConnection(config).open());
        assertTrue(ex.getMessage().contains("thiếu"));
    }

    @Test
    void driverChoiceUsesRealServerVersionDespiteMisleadingMetadata() {
        assertTrue(DatabaseConnection.matchesServer(true, "MariaDB", "10.4.32-MariaDB"));
        assertTrue(DatabaseConnection.matchesServer(false, "MySQL", "8.0.41"));
        assertFalse(DatabaseConnection.matchesServer(false, "MySQL", "5.5.5-10.4.32-MariaDB"));
        assertFalse(DatabaseConnection.matchesServer(true, "MySQL", "8.0.41"));
    }
}

package vn.edu.domin.data;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Mỗi thao tác mở một connection riêng, luôn đóng bằng try-with-resources. */
public final class DatabaseConnection {
    private final Path configPath;

    public DatabaseConnection() {
        this(Path.of(System.getProperty("domin.config", "config/database.properties")));
    }

    public DatabaseConnection(Path configPath) {
        this.configPath = configPath;
    }

    public Connection open() throws SQLException {
        Properties file = new Properties();
        try (Reader reader = Files.newBufferedReader(configPath, StandardCharsets.UTF_8)) {
            file.load(reader);
        } catch (IOException ex) {
            throw new SQLException(
                    "Chưa đọc được cấu hình JDBC. Hãy tạo config/database.properties từ file mẫu"
                            + " hoặc chọn chơi khách.",
                    "08001",
                    ex);
        }
        String url = file.getProperty("db.url", "").trim();
        boolean maria = url.startsWith("jdbc:mariadb:"), mysql = url.startsWith("jdbc:mysql:");
        if (!maria && !mysql)
            throw new SQLException(
                    "db.url phải bắt đầu bằng jdbc:mariadb: hoặc jdbc:mysql:.", "08001");
        if (!file.containsKey("db.user") || !file.containsKey("db.password"))
            throw new SQLException("Cấu hình thiếu db.user hoặc db.password.", "08001");
        Properties properties = new Properties();
        properties.setProperty("user", file.getProperty("db.user"));
        properties.setProperty("password", file.getProperty("db.password"));
        properties.setProperty("connectTimeout", "4000");
        properties.setProperty("socketTimeout", "8000");
        Connection connection = DriverManager.getConnection(url, properties);
        try {
            String product = connection.getMetaData().getDatabaseProductName();
            String version;
            // Connector MySQL có thể gọi MariaDB là “MySQL” trong metadata.
            // SELECT VERSION() mới phản ánh máy chủ XAMPP thực tế.
            try (var statement = connection.prepareStatement("SELECT VERSION()")) {
                statement.setQueryTimeout(8);
                try (var rows = statement.executeQuery()) {
                    if (!rows.next())
                        throw new SQLException("Không xác định được phiên bản máy chủ.", "08001");
                    version = rows.getString(1);
                }
            }
            if (!matchesServer(maria, product, version))
                throw new SQLException(
                        "Driver không khớp máy chủ "
                                + version
                                + ". Hãy chọn đúng db.url trong file cấu hình.",
                        "08001");
            return connection;
        } catch (SQLException ex) {
            connection.close();
            throw ex;
        }
    }

    static boolean matchesServer(boolean useMariaDriver, String product, String version) {
        boolean isMaria = version.toLowerCase(java.util.Locale.ROOT).contains("mariadb");
        return useMariaDriver
                ? isMaria
                : !isMaria && product.toLowerCase(java.util.Locale.ROOT).contains("mysql");
    }

    public String check() throws SQLException {
        try (Connection connection = open();
                var statement = connection.prepareStatement("SELECT 1 FROM users LIMIT 1")) {
            statement.setQueryTimeout(8);
            statement.executeQuery().close();
            return connection.getMetaData().getDatabaseProductName()
                    + " "
                    + connection.getMetaData().getDatabaseProductVersion();
        }
    }
}

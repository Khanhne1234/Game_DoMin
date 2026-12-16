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
    // Đường dẫn đến file cấu hình JDBC; giữ ngoài mã nguồn để không ghi thông tin đăng nhập vào code.
    private final Path configPath;
    private final String defaultConfig;

    public DatabaseConnection() {
        // Cho phép đổi vị trí cấu hình bằng -Ddomin.config; mặc định là config/database.properties.
        this(Path.of(System.getProperty("domin.config", "config/database.properties")));
    }

    public DatabaseConnection(Path configPath) {
        this(configPath, "config/database.properties");
    }

    private DatabaseConnection(Path configPath, String defaultConfig) {
        // Constructor này giúp kiểm thử truyền file tạm và giúp ứng dụng chủ động chọn cấu hình.
        this.configPath = configPath;
        this.defaultConfig = defaultConfig;
    }

    public static DatabaseConnection forAdmin() {
        return new DatabaseConnection(
                Path.of(System.getProperty("domin.admin.config", "config/database-admin.properties")),
                "config/database-admin.properties");
    }

    public Connection open() throws SQLException {
        // Properties phù hợp với file dạng key=value và không cần tự phân tích chuỗi cấu hình.
        Properties file = new Properties();
        // Đọc UTF-8 và tự đóng Reader dù đọc thành công hay phát sinh lỗi.
        try (Reader reader = Files.newBufferedReader(configPath, StandardCharsets.UTF_8)) {
            file.load(reader);
        } catch (IOException ex) {
            // Đổi lỗi file thành SQLException để tầng giao diện xử lý thống nhất như lỗi kết nối.
            throw new SQLException(
                    "Chưa đọc được cấu hình JDBC. Hãy tạo " + defaultConfig
                            + " từ file mẫu hoặc kiểm tra đường dẫn đã chọn.",
                    "08001",
                    ex);
        }
        // Xóa khoảng trắng thừa để tránh lỗi do cấu hình có khoảng trắng ở đầu/cuối URL.
        String url = file.getProperty("db.url", "").trim();
        // Nhận diện loại driver dựa trên tiền tố URL JDBC, không dựa vào tên file hay hệ điều hành.
        boolean maria = url.startsWith("jdbc:mariadb:"), mysql = url.startsWith("jdbc:mysql:");
        if (!maria && !mysql)
            // Từ chối URL không được ứng dụng hỗ trợ trước khi gọi DriverManager.
            throw new SQLException(
                    "db.url phải bắt đầu bằng jdbc:mariadb: hoặc jdbc:mysql:.", "08001");
        if (!file.containsKey("db.user") || !file.containsKey("db.password"))
            // Kiểm tra đủ thông tin bắt buộc để báo lỗi cấu hình rõ ràng hơn lỗi từ driver.
            throw new SQLException("Cấu hình thiếu db.user hoặc db.password.", "08001");
        // Chỉ truyền các thuộc tính cần cho driver; timeout giúp giao diện không chờ vô hạn.
        Properties properties = new Properties();
        properties.setProperty("user", file.getProperty("db.user"));
        properties.setProperty("password", file.getProperty("db.password"));
        properties.setProperty("connectTimeout", "4000");
        properties.setProperty("socketTimeout", "8000");
        // DriverManager tự chọn driver phù hợp với tiền tố jdbc:mariadb hoặc jdbc:mysql.
        Connection connection = DriverManager.getConnection(url, properties);
        try {
            // Metadata dùng để hiển thị loại CSDL; không dùng riêng metadata để phân biệt MariaDB.
            String product = connection.getMetaData().getDatabaseProductName();
            String version;
            // Connector MySQL có thể gọi MariaDB là “MySQL” trong metadata.
            // SELECT VERSION() mới phản ánh máy chủ XAMPP thực tế.
            try (var statement = connection.prepareStatement("SELECT VERSION()")) {
                // Giới hạn thời gian truy vấn xác minh để tránh treo nếu máy chủ phản hồi chậm.
                statement.setQueryTimeout(8);
                try (var rows = statement.executeQuery()) {
                    // SELECT VERSION() phải trả đúng một dòng; thiếu dòng nghĩa là không xác minh được.
                    if (!rows.next())
                        throw new SQLException("Không xác định được phiên bản máy chủ.", "08001");
                    version = rows.getString(1);
                }
            }
            // Bảo vệ cấu hình dùng nhầm driver MariaDB cho MySQL hoặc ngược lại.
            if (!matchesServer(maria, product, version))
                throw new SQLException(
                        "Driver không khớp máy chủ "
                                + version
                                + ". Hãy chọn đúng db.url trong file cấu hình.",
                        "08001");
            // Chỉ trả connection sau khi URL, thông tin đăng nhập và loại máy chủ đều hợp lệ.
            return connection;
        } catch (SQLException ex) {
            // Nếu bước xác minh thất bại thì connection không được trả ra ngoài, nên phải đóng ở đây.
            connection.close();
            throw ex;
        }
    }

    static boolean matchesServer(boolean useMariaDriver, String product, String version) {
        // Phiên bản máy chủ chứa "MariaDB" đáng tin cậy hơn metadata của một số Connector/J.
        boolean isMaria = version.toLowerCase(java.util.Locale.ROOT).contains("mariadb");
        // MariaDB cần URL MariaDB; còn URL MySQL chỉ hợp lệ với máy chủ không phải MariaDB có tên MySQL.
        return useMariaDriver
                ? isMaria
                : !isMaria && product.toLowerCase(java.util.Locale.ROOT).contains("mysql");
    }

    public String check() throws SQLException {
        // try-with-resources đóng cả connection và statement sau khi kiểm tra xong.
        try (Connection connection = open();
                var statement = connection.prepareStatement("SELECT 1 FROM users LIMIT 1")) {
            // Kiểm tra nhanh bảng users tồn tại và kết nối có thể thực thi truy vấn.
            statement.setQueryTimeout(8);
            statement.executeQuery().close();
            // Trả thông tin máy chủ để giao diện hiển thị kết quả kiểm tra.
            return connection.getMetaData().getDatabaseProductName()
                    + " "
                    + connection.getMetaData().getDatabaseProductVersion();
        }
    }
}

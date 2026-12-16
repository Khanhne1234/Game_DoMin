package vn.edu.domin.ui;

import java.awt.Component;
import java.sql.SQLException;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;

final class UiTasks {
    private UiTasks() {}

    static <T> void run(
            Component parent, Callable<T> work, Consumer<T> success, Runnable finished) {
        run(
                work,
                success,
                ex ->
                        JOptionPane.showMessageDialog(
                                parent, message(ex), "Thông báo", JOptionPane.WARNING_MESSAGE),
                finished);
    }

    static <T> void run(
            Callable<T> work, Consumer<T> success, Consumer<Throwable> failure, Runnable finished) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return work.call();
            }

            @Override
            protected void done() {
                try {
                    success.accept(get());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    failure.accept(ex);
                } catch (ExecutionException ex) {
                    failure.accept(ex.getCause());
                } finally {
                    finished.run();
                }
            }
        }.execute();
    }

    static String message(Throwable ex) {
        if (ex instanceof IllegalArgumentException) return ex.getMessage();
        if (ex instanceof SQLException sql) {
            if (sql.getErrorCode() == 1062) return "Tên đăng nhập đã tồn tại. Hãy chọn tên khác.";
            if (sql.getErrorCode() == 1045)
                return "Sai tài khoản hoặc mật khẩu cơ sở dữ liệu. Kiểm tra cấu hình JDBC.";
            if (sql.getErrorCode() == 1049 || sql.getErrorCode() == 1146)
                return "Chưa có cơ sở dữ liệu hoặc bảng. Hãy chạy sql/schema.sql trong phpMyAdmin.";
            if (sql.getErrorCode() == 1054)
                return "Cấu trúc cơ sở dữ liệu chưa đúng. Hãy kiểm tra sql/upgrade-admin.sql.";
            if (sql.getErrorCode() == 1142 || sql.getErrorCode() == 1143)
                return "Tài khoản JDBC thiếu quyền. Hãy kiểm tra cấu hình và các lệnh cấp quyền SQL.";
            if (sql.getMessage() != null
                    && (sql.getMessage().startsWith("Chưa đọc")
                            || sql.getMessage().startsWith("db.url")
                            || sql.getMessage().startsWith("Cấu hình")
                            || sql.getMessage().startsWith("Driver không")))
                return sql.getMessage();
            return "Không truy cập được cơ sở dữ liệu. Hãy bật MySQL trong XAMPP, kiểm tra cổng,"
                    + " cấu hình và chạy SQL. Bạn có thể chơi khách, không lưu lịch sử.";
        }
        return "Thao tác chưa hoàn tất. Hãy thử lại. Chi tiết loại lỗi: "
                + ex.getClass().getSimpleName();
    }
}

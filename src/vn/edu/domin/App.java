package vn.edu.domin;

import vn.edu.domin.data.DatabaseConnection;
import vn.edu.domin.ui.AuthFrame;
import vn.edu.domin.ui.UiTheme;

import java.awt.GraphicsEnvironment;
import javax.swing.SwingUtilities;

public final class App {
    private App() {}

    public static void main(String[] args) {
        if (GraphicsEnvironment.isHeadless()) {
            System.err.println("Ứng dụng cần môi trường desktop có màn hình để chạy Java Swing.");
            return;
        }
        SwingUtilities.invokeLater(
                () -> {
                    UiTheme.install();
                    new AuthFrame(new DatabaseConnection()).setVisible(true);
                });
    }
}

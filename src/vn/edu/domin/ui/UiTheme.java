package vn.edu.domin.ui;

import com.formdev.flatlaf.FlatLightLaf;

import java.awt.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

/** Quy ước giao diện chung: nền trung tính, viền mảnh, một màu nhấn. */
public final class UiTheme {
    public static final Color BACKGROUND = new Color(0xF4F4F2);
    public static final Color SURFACE = Color.WHITE;
    public static final Color TEXT = new Color(0x252A30);
    public static final Color MUTED = new Color(0x626971);
    public static final Color ACCENT = new Color(0x285EA8);
    public static final Color ACCENT_LIGHT = new Color(0xEAF0F9);
    public static final Color BORDER = new Color(0xD7DADD);
    public static final Color DANGER = new Color(0xB52F35);
    public static final Color SUCCESS = new Color(0x287441);

    private UiTheme() {}

    public static void install() {
        FlatLightLaf.setup();
        UIManager.put("defaultFont", font(14, Font.PLAIN));
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("Component.accentColor", ACCENT);
        UIManager.put("Component.focusColor", ACCENT);
        UIManager.put("Component.focusedBorderColor", ACCENT);
        UIManager.put("Component.arc", 4);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Button.arc", 4);
        UIManager.put("Button.default.background", ACCENT);
        UIManager.put("Button.default.foreground", Color.WHITE);
        UIManager.put("TextComponent.arc", 4);
        UIManager.put("TextField.margin", new Insets(8, 10, 8, 10));
        UIManager.put("PasswordField.margin", new Insets(8, 10, 8, 10));
        UIManager.put("TabbedPane.selectedBackground", SURFACE);
        UIManager.put("TabbedPane.underlineColor", ACCENT);
        UIManager.put("TabbedPane.showTabSeparators", false);
        UIManager.put("Table.selectionBackground", ACCENT_LIGHT);
        UIManager.put("Table.selectionForeground", TEXT);
        UIManager.put("Table.gridColor", BORDER);
        UIManager.put("TableHeader.background", new Color(0xF5F6F7));
        UIManager.put("TableHeader.foreground", MUTED);
        UIManager.put("ScrollBar.width", 12);
        UIManager.put("ScrollPane.border", BorderFactory.createEmptyBorder());
        UIManager.put("ToolTip.background", TEXT);
        UIManager.put("ToolTip.foreground", Color.WHITE);
    }

    static Font font(int size, int style) {
        return new Font("Segoe UI", style, size);
    }

    static JLabel label(String text, int size, int style) {
        JLabel label = new JLabel(text);
        label.setFont(font(size, style));
        label.setForeground(TEXT);
        return label;
    }

    static JLabel muted(String text) {
        JLabel label = label(text, 13, Font.PLAIN);
        label.setForeground(MUTED);
        return label;
    }

    static JPanel transparent(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    static JPanel card(LayoutManager layout, int padding) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(SURFACE);
        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        new EmptyBorder(padding, padding, padding, padding)));
        return panel;
    }

    static JButton primary(String text) {
        JButton button = secondary(text);
        button.setBackground(ACCENT);
        button.setForeground(Color.WHITE);
        return button;
    }

    static JButton secondary(String text) {
        JButton button = new JButton(text);
        button.setFont(font(13, Font.BOLD));
        button.setMargin(new Insets(8, 14, 8, 14));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    static JButton quiet(String text) {
        JButton button = secondary(text);
        button.putClientProperty("JButton.buttonType", "borderless");
        button.setForeground(MUTED);
        return button;
    }

    static JLabel badge(String text) {
        JLabel label = label(text, 12, Font.BOLD);
        label.setForeground(MUTED);
        label.setBorder(new EmptyBorder(5, 8, 5, 8));
        return label;
    }

    /** Thanh đầu trang dùng chung, luôn giữ tên trò chơi và điều hướng trên một hàng. */
    static JPanel header(String section, String account, JButton action) {
        JPanel bar = new JPanel(new BorderLayout(12, 0));
        bar.setBackground(SURFACE);
        bar.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                        new EmptyBorder(6, 20, 6, 20)));
        JPanel title = transparent(new FlowLayout(FlowLayout.LEFT, 14, 0));
        title.add(new BrandPanel());
        if (!section.isBlank()) title.add(muted("/  " + section));
        bar.add(title, BorderLayout.WEST);
        JPanel right = transparent(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        if (account != null) {
            JLabel player = muted(account);
            player.setToolTipText(account);
            player.setPreferredSize(
                    new Dimension(Math.min(210, player.getPreferredSize().width), 34));
            right.add(player);
        }
        if (action != null) right.add(action);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    static void fit(Window window, int width, int height, int minimumWidth, int minimumHeight) {
        Rectangle usable =
                GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int availableWidth = Math.max(320, usable.width - 24);
        int availableHeight = Math.max(320, usable.height - 24);
        window.setMinimumSize(
                new Dimension(
                        Math.min(minimumWidth, availableWidth),
                        Math.min(minimumHeight, availableHeight)));
        window.setSize(Math.min(width, availableWidth), Math.min(height, availableHeight));
    }
}

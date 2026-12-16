package vn.edu.domin.ui;

import vn.edu.domin.data.AdminDAO;
import vn.edu.domin.data.DatabaseConnection;
import vn.edu.domin.data.UserDAO;
import vn.edu.domin.model.User;
import vn.edu.domin.service.Validation;

import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.swing.*;

public final class AuthFrame extends JFrame {
    private record Login(User user, AdminDAO admin) {}

    private final DatabaseConnection database;
    private final List<JButton> actions = new ArrayList<>();
    private final List<JButton> submissions = new ArrayList<>();
    private final JLabel status = UiTheme.muted("Đăng nhập để lưu lịch sử và thành tích.");

    public AuthFrame(DatabaseConnection database) {
        super("Dò mìn • Đăng nhập / Đăng ký");
        this.database = database;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JPanel root = new JPanel(new BorderLayout());
        root.add(UiTheme.header("Tài khoản", null, null), BorderLayout.NORTH);
        JPanel center = UiTheme.transparent(new GridBagLayout());
        JPanel card = UiTheme.card(new BorderLayout(0, 14), 20);
        card.setPreferredSize(new Dimension(440, 542));
        JPanel heading = UiTheme.transparent(new BorderLayout(0, 7));
        JLabel title = UiTheme.label("Tài khoản người chơi", 23, Font.BOLD);
        heading.add(title, BorderLayout.NORTH);
        card.add(heading, BorderLayout.NORTH);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Đăng nhập", form(false));
        tabs.addTab("Đăng ký", form(true));
        tabs.addChangeListener(
                e -> getRootPane().setDefaultButton(submissions.get(tabs.getSelectedIndex())));
        card.add(tabs);
        JPanel footer = UiTheme.transparent(new BorderLayout(0, 8));
        JButton guest = action(UiTheme.secondary("Khách"));
        guest.setName("auth.guest");
        guest.addActionListener(e -> enter(new Login(null, null)));
        JButton check = action(UiTheme.quiet("Kiểm tra kết nối CSDL"));
        check.setFont(UiTheme.font(12, Font.PLAIN));
        check.setMargin(new Insets(2, 4, 2, 4));
        check.addActionListener(
                e -> {
                    busy(true);
                    UiTasks.run(
                            this,
                            database::check,
                            value ->
                                    JOptionPane.showMessageDialog(
                                            this,
                                            "Kết nối thành công: " + value,
                                            "Kết nối dữ liệu",
                                            JOptionPane.INFORMATION_MESSAGE),
                            () -> busy(false));
                });
        footer.add(guest, BorderLayout.NORTH);
        JPanel connection = UiTheme.transparent(new BorderLayout(0, 6));
        connection.add(check, BorderLayout.NORTH);
        status.setHorizontalAlignment(SwingConstants.CENTER);
        status.setFont(UiTheme.font(12, Font.PLAIN));
        footer.add(connection);
        card.add(footer, BorderLayout.SOUTH);
        GridBagConstraints placement = new GridBagConstraints();
        placement.weighty = 1;
        placement.fill = GridBagConstraints.VERTICAL;
        placement.insets = new Insets(20, 0, 20, 0);
        center.add(card, placement);
        root.add(center);
        status.setBorder(BorderFactory.createEmptyBorder(0, 12, 14, 12));
        root.add(status, BorderLayout.SOUTH);
        setContentPane(root);
        getRootPane().setDefaultButton(submissions.get(0));
        UiTheme.fit(this, 850, 740, 620, 600);
        setLocationRelativeTo(null);
    }

    private JScrollPane scrollForm(JPanel form) {
        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        return scroll;
    }

    private JPanel form(boolean register) {
        JPanel panel = UiTheme.transparent(new BorderLayout(0, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        JPanel fields = UiTheme.transparent(new GridBagLayout());
        JTextField name = new JTextField();
        JPasswordField password = new JPasswordField(), confirm = new JPasswordField();
        // Segoe UI draws '_' below the baseline; leave room for it inside the text field.
        name.setMargin(new Insets(4, 10, 4, 10));
        name.putClientProperty("JTextField.placeholderText", "Nhập tên đăng nhập");
        password.putClientProperty("JTextField.placeholderText", "Nhập mật khẩu");
        confirm.putClientProperty("JTextField.placeholderText", "Nhập lại mật khẩu vừa tạo");
        name.setName(register ? "register.username" : "login.username");
        password.setName(register ? "register.password" : "login.password");
        confirm.setName("register.confirm");
        addField(fields, 0, "Tên đăng nhập", name);
        addField(fields, 2, "Mật khẩu", password);
        if (register) addField(fields, 4, "Nhập lại mật khẩu", confirm);
        GridBagConstraints hint = new GridBagConstraints();
        hint.gridx = 0;
        hint.gridy = register ? 6 : 4;
        hint.weightx = 1;
        hint.fill = GridBagConstraints.HORIZONTAL;
        hint.insets = new Insets(4, 0, 0, 0);
        JLabel help =
                UiTheme.muted(
                        "<html>3–30 chữ không dấu, số hoặc dấu _<br>Không có khoảng trắng trong tên"
                                + " đăng nhập.</html>");
        help.setFont(UiTheme.font(12, Font.PLAIN));
        fields.add(help, hint);
        GridBagConstraints spacer = new GridBagConstraints();
        spacer.gridy = 8;
        spacer.weighty = 1;
        fields.add(Box.createVerticalGlue(), spacer);
        panel.add(scrollForm(fields), BorderLayout.CENTER);
        JPanel controls = UiTheme.transparent(new BorderLayout(0, 8));
        JCheckBox showPassword = new JCheckBox("Hiện mật khẩu");
        showPassword.setOpaque(false);
        showPassword.setFont(UiTheme.font(12, Font.PLAIN));
        showPassword.setForeground(UiTheme.MUTED);
        char echo = password.getEchoChar();
        showPassword.addActionListener(
                e -> {
                    password.setEchoChar(showPassword.isSelected() ? (char) 0 : echo);
                    confirm.setEchoChar(showPassword.isSelected() ? (char) 0 : echo);
                });
        controls.add(showPassword, BorderLayout.NORTH);
        JButton submit =
                action(UiTheme.primary(register ? "Tạo tài khoản và vào game" : "Đăng nhập"));
        submissions.add(submit);
        submit.addActionListener(
                e -> {
                    String username = name.getText();
                    char[] secret = password.getPassword(), confirmation = confirm.getPassword();
                    try {
                        Validation.username(username);
                        Validation.password(secret);
                        if (register && !Arrays.equals(secret, confirmation))
                            throw new IllegalArgumentException("Hai mật khẩu chưa trùng khớp.");
                    } catch (IllegalArgumentException ex) {
                        Arrays.fill(secret, '\0');
                        JOptionPane.showMessageDialog(
                                this,
                                ex.getMessage(),
                                "Kiểm tra thông tin",
                                JOptionPane.WARNING_MESSAGE);
                        return;
                    } finally {
                        Arrays.fill(confirmation, '\0');
                    }
                    password.setText("");
                    confirm.setText("");
                    busy(true);
                    UiTasks.run(
                            this,
                            () -> {
                                try {
                                    UserDAO dao = new UserDAO(database);
                                    User user = register
                                            ? dao.register(username, secret)
                                            : dao.login(username, secret)
                                                    .orElseThrow(
                                                            () ->
                                                                    new IllegalArgumentException(
                                                                            "Sai tên đăng nhập hoặc"
                                                                                + " mật khẩu."));
                                    AdminDAO admin = null;
                                    if (user.isAdmin()) {
                                        admin = new AdminDAO(DatabaseConnection.forAdmin(), user);
                                        admin.verifyAccess();
                                    }
                                    return new Login(user, admin);
                                } finally {
                                    Arrays.fill(secret, '\0');
                                }
                            },
                            this::enter,
                            () -> busy(false));
                });
        password.addActionListener(e -> submit.doClick());
        confirm.addActionListener(e -> submit.doClick());
        controls.add(submit, BorderLayout.SOUTH);
        panel.add(controls, BorderLayout.SOUTH);
        return panel;
    }

    private void addField(JPanel panel, int row, String text, JTextField field) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = row;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(row == 0 ? 0 : 8, 0, 4, 0);
        JLabel label = UiTheme.label(text, 13, Font.BOLD);
        label.setLabelFor(field);
        panel.add(label, c);
        c.gridy++;
        c.insets = new Insets(0, 0, 0, 0);
        field.setPreferredSize(new Dimension(300, 42));
        panel.add(field, c);
    }

    private JButton action(JButton button) {
        actions.add(button);
        return button;
    }

    private void busy(boolean value) {
        for (JButton button : actions) button.setEnabled(!value);
        status.setText(
                value ? "Đang xử lý, vui lòng chờ…" : "Đăng nhập để lưu lịch sử và thành tích.");
    }

    private void enter(Login login) {
        JFrame window = login.admin() == null
                ? new MainFrame(database, login.user())
                : new AdminFrame(database, login.admin(), login.user());
        window.setLocationRelativeTo(this);
        dispose();
        window.setVisible(true);
    }
}

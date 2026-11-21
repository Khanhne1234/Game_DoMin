package vn.edu.domin.ui;

import vn.edu.domin.data.DatabaseConnection;
import vn.edu.domin.model.Difficulty;
import vn.edu.domin.model.User;

import java.awt.*;

import javax.swing.*;

public final class MainFrame extends JFrame {
    private Difficulty selected = Difficulty.EASY;

    public MainFrame(DatabaseConnection database, User user) {
        super("Dò mìn • Menu chính");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JPanel root = new JPanel(new BorderLayout());
        JButton logout = UiTheme.quiet(user == null ? "Đăng nhập" : "Đăng xuất");
        logout.addActionListener(
                e -> {
                    AuthFrame auth = new AuthFrame(database);
                    auth.setLocationRelativeTo(this);
                    dispose();
                    auth.setVisible(true);
                });
        root.add(
                UiTheme.header("", user == null ? "Người chơi: Khách" : user.username(), logout),
                BorderLayout.NORTH);
        JPanel body = UiTheme.transparent(new GridBagLayout());
        JPanel content = UiTheme.card(new BorderLayout(0, 20), 24);
        content.setPreferredSize(new Dimension(680, 480));
        JPanel heading = UiTheme.transparent(new BorderLayout(0, 6));
        heading.add(UiTheme.label("Ván mới", 25, Font.BOLD), BorderLayout.NORTH);
        heading.add(UiTheme.muted("Chọn cấp độ. Mở hết các ô an toàn để chiến thắng."));
        content.add(heading, BorderLayout.NORTH);
        JPanel settings = UiTheme.transparent(new BorderLayout(0, 16));
        JPanel levels = UiTheme.transparent(new GridLayout(4, 3, 8, 0));
        for (String text : new String[] {"CẤP ĐỘ", "BÀN CỜ", "SỐ MÌN"}) {
            JLabel caption = UiTheme.muted(text);
            caption.setFont(UiTheme.font(11, Font.BOLD));
            levels.add(caption);
        }
        ButtonGroup group = new ButtonGroup();
        for (Difficulty level : Difficulty.values()) {
            JRadioButton choice = new JRadioButton(level.toString());
            choice.setOpaque(false);
            choice.setName("difficulty." + level.name());
            choice.setFont(UiTheme.font(15, Font.BOLD));
            choice.setSelected(level == selected);
            choice.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            choice.addActionListener(e -> selected = level);
            group.add(choice);
            levels.add(choice);
            levels.add(UiTheme.label(level.rows() + " × " + level.columns(), 14, Font.PLAIN));
            levels.add(UiTheme.label(level.mines() + " mìn", 14, Font.PLAIN));
        }
        levels.setPreferredSize(new Dimension(600, 176));
        settings.add(levels, BorderLayout.NORTH);
        JButton play = UiTheme.primary("Bắt đầu chơi");
        play.setName("menu.play");
        play.addActionListener(e -> openScreen(new GameFrame(null, database, user, selected)));
        JPanel actionArea = UiTheme.transparent(new BorderLayout(0, 12));
        actionArea.add(play, BorderLayout.NORTH);
        JPanel navigation = UiTheme.transparent(new GridLayout(1, 2, 12, 0));
        JButton history = UiTheme.secondary("Lịch sử của tôi");
        history.setEnabled(user != null);
        history.setToolTipText(user == null ? "Đăng nhập để xem lịch sử." : "200 ván gần nhất.");
        history.addActionListener(e -> openScreen(new ResultsDialog(null, database, user, false)));
        navigation.add(history);
        JButton ranking = UiTheme.secondary("Bảng xếp hạng");
        ranking.addActionListener(e -> openScreen(new ResultsDialog(null, database, user, true)));
        navigation.add(ranking);
        actionArea.add(navigation, BorderLayout.SOUTH);
        settings.add(actionArea);
        content.add(settings);
        JPanel help = UiTheme.transparent(new BorderLayout(0, 7));
        help.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.BORDER),
                        BorderFactory.createEmptyBorder(14, 0, 0, 0)));
        help.add(
                UiTheme.muted("Chuột trái: mở ô    /    Chuột phải: đặt hoặc gỡ cờ"),
                BorderLayout.NORTH);
        help.add(
                UiTheme.muted(
                        user == null
                                ? "Chế độ khách không lưu lịch sử và không tham gia xếp hạng."
                                : "Kết quả được lưu tự động khi ván chơi kết thúc."));
        content.add(help, BorderLayout.SOUTH);
        GridBagConstraints placement = new GridBagConstraints();
        placement.weighty = 1;
        placement.fill = GridBagConstraints.VERTICAL;
        placement.insets = new Insets(24, 20, 24, 20);
        body.add(content, placement);
        root.add(body);
        setContentPane(root);
        UiTheme.fit(this, 900, 660, 760, 600);
        setLocationRelativeTo(null);
    }

    /** Chỉ một màn hình hiện ra; giữ lựa chọn cấp độ để khôi phục khi trở về menu. */
    private void openScreen(JDialog screen) {
        // Form con không thuộc menu, nên đóng menu không kéo theo đóng form mới.
        screen.setLocationRelativeTo(this);
        dispose();
        try {
            screen.setVisible(true);
        } finally {
            screen.dispose();
            setVisible(true);
        }
    }
}

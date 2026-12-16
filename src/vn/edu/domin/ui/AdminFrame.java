package vn.edu.domin.ui;

import vn.edu.domin.data.AdminDAO;
import vn.edu.domin.data.AdminDAO.Overview;
import vn.edu.domin.data.AdminDAO.Page;
import vn.edu.domin.data.AdminDAO.PlayerRow;
import vn.edu.domin.data.AdminDAO.ResultRow;
import vn.edu.domin.data.DatabaseConnection;
import vn.edu.domin.model.Difficulty;
import vn.edu.domin.model.User;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntConsumer;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;

final class AdminFrame extends JFrame {
    private static final DateTimeFormatter DAY =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm:ss");

    private final AdminDAO dao;
    private final JTabbedPane tabs = new JTabbedPane();
    private final JLabel status = UiTheme.muted(" ");
    private final List<JComponent> controls = new ArrayList<>();
    private final JComboBox<Object> overviewLevel = levelFilter();
    private final JTextField from = new JTextField(9);
    private final JTextField through = new JTextField(9);
    private final JLabel accounts = metricValue();
    private final JLabel games = metricValue();
    private final JLabel wins = metricValue();
    private final JLabel losses = metricValue();
    private final JTextField playerSearch = new JTextField(13);
    private final JComboBox<String> playerStatus = new JComboBox<>(
            new String[] {"Tất cả trạng thái", "Đang hoạt động", "Đã khóa"});
    private final JTextField resultSearch = new JTextField(13);
    private final JComboBox<Object> resultLevel = levelFilter();
    private final JComboBox<String> resultOutcome = new JComboBox<>(
            new String[] {"Thắng và thua", "Thắng", "Thua"});
    private final JComboBox<String> resultVisibility = new JComboBox<>(
            new String[] {"Tất cả ván", "Chưa ẩn", "Đã ẩn"});
    private final JLabel historyFilter = UiTheme.muted(" ");
    private final JButton clearHistory = UiTheme.quiet("Bỏ lọc theo tài khoản");
    private final JButton lock = UiTheme.secondary("Khóa tài khoản");
    private final JButton history = UiTheme.secondary("Xem lịch sử");
    private final JButton hide = UiTheme.secondary("Ẩn khỏi xếp hạng");
    private final PageTable<PlayerRow> players;
    private final PageTable<ResultRow> results;
    private Long historyUserId;
    private boolean busy;

    AdminFrame(DatabaseConnection playerDatabase, AdminDAO dao, User user) {
        super("Dò mìn • Quản trị");
        this.dao = dao;
        players = new PageTable<>(
                new String[] {"Tên đăng nhập", "Vai trò", "Trạng thái", "Ngày tạo", "Số ván"},
                new Class<?>[] {String.class, String.class, String.class, LocalDateTime.class, Long.class},
                p -> new Object[] {p.username(), p.role() == User.Role.ADMIN ? "Quản trị" : "Người chơi",
                        p.locked() ? "Đã khóa" : "Đang hoạt động", p.createdAt(), p.games()},
                this::loadPlayers);
        results = new PageTable<>(
                new String[] {"Người chơi", "Cấp độ", "Kết quả", "Thời lượng (ms)", "Kết thúc",
                        "Xếp hạng", "Lý do ẩn"},
                new Class<?>[] {String.class, String.class, String.class, Long.class, LocalDateTime.class,
                        String.class, String.class},
                r -> new Object[] {r.username(), r.difficulty().toString(), r.won() ? "Thắng" : "Thua",
                        r.durationMillis(), r.playedAt(),
                        r.hidden() ? "Đã ẩn" : r.won() ? "Có thể xếp hạng" : "Ván thua", r.reason()},
                this::loadResults);

        JButton logout = UiTheme.quiet("Đăng xuất");
        logout.addActionListener(event -> {
            var auth = new AuthFrame(playerDatabase);
            auth.setLocationRelativeTo(this);
            dispose();
            auth.setVisible(true);
        });
        controls.add(logout);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                if (!busy) dispose();
            }
        });

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.add(UiTheme.header("Quản trị", user.username(), logout), BorderLayout.NORTH);
        tabs.setName("admin.tabs");
        tabs.addTab("Tổng quan", overviewPanel());
        tabs.addTab("Người chơi", playersPanel());
        tabs.addTab("Kết quả ván chơi", resultsPanel());
        tabs.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
        root.add(tabs);
        status.setName("admin.status");
        status.setBorder(BorderFactory.createEmptyBorder(0, 20, 12, 20));
        root.add(status, BorderLayout.SOUTH);
        setContentPane(root);
        UiTheme.fit(this, 1090, 660, 790, 450);
        tabs.addChangeListener(event -> {
            switch (tabs.getSelectedIndex()) {
                case 0 -> loadOverview();
                case 1 -> loadPlayers(0);
                case 2 -> loadResults(0);
                default -> { }
            }
        });
        loadOverview();
    }

    private JPanel overviewPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        from.putClientProperty("JTextField.placeholderText", "dd/MM/yyyy");
        through.putClientProperty("JTextField.placeholderText", "dd/MM/yyyy");
        JButton load = actionButton("Áp dụng", this::loadOverview);
        JLabel fromLabel = UiTheme.muted("Từ ngày");
        JLabel throughLabel = UiTheme.muted("Đến ngày");
        fromLabel.setLabelFor(from);
        throughLabel.setLabelFor(through);
        panel.add(toolbar(overviewLevel, fromLabel, from, throughLabel, through, load), BorderLayout.NORTH);
        JPanel counts = new JPanel(new GridLayout(2, 2, 12, 12));
        counts.add(metric("Tài khoản", accounts));
        counts.add(metric("Ván hoàn tất", games));
        counts.add(metric("Ván thắng", wins));
        counts.add(metric("Ván thua", losses));
        panel.add(counts);
        panel.add(UiTheme.muted("Bộ lọc ngày và cấp độ chỉ áp dụng cho số ván."), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel playersPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        playerSearch.putClientProperty("JTextField.placeholderText", "Tên đăng nhập");
        playerSearch.addActionListener(event -> loadPlayers(0));
        panel.add(toolbar(playerSearch, playerStatus, actionButton("Tìm", () -> loadPlayers(0))),
                BorderLayout.NORTH);
        players.table.setName("admin.players");
        players.table.getSelectionModel().addListSelectionListener(event -> updateButtons());
        history.addActionListener(event -> showHistory());
        lock.addActionListener(event -> togglePlayer());
        panel.add(players);
        panel.add(toolbar(players.previous, players.pageLabel, players.next, history, lock),
                BorderLayout.SOUTH);
        return panel;
    }

    private JPanel resultsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        resultSearch.putClientProperty("JTextField.placeholderText", "Tên đăng nhập");
        resultSearch.addActionListener(event -> loadResults(0));
        JPanel filters = new JPanel(new GridLayout(0, 1));
        filters.add(toolbar(resultSearch, resultLevel, resultOutcome, resultVisibility,
                actionButton("Lọc", () -> loadResults(0))));
        filters.add(toolbar(historyFilter, clearHistory));
        clearHistory.addActionListener(event -> {
            historyUserId = null;
            historyFilter.setText(" ");
            loadResults(0);
        });
        panel.add(filters, BorderLayout.NORTH);
        results.table.setName("admin.results");
        results.table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            {
                putClientProperty("html.disable", Boolean.TRUE);
            }

            @Override
            protected void setValue(Object value) {
                String reason = value instanceof String text ? text : "";
                setText(reason);
                setToolTipText(reason.isEmpty() ? null : "<html><body style='width:300px'>"
                        + reason.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                        + "</body></html>");
            }
        });
        results.table.getSelectionModel().addListSelectionListener(event -> updateButtons());
        hide.addActionListener(event -> toggleResult());
        panel.add(results);
        panel.add(toolbar(results.previous, results.pageLabel, results.next, hide), BorderLayout.SOUTH);
        return panel;
    }

    private JButton actionButton(String title, Runnable action) {
        JButton button = UiTheme.secondary(title);
        button.addActionListener(event -> action.run());
        controls.add(button);
        return button;
    }

    private JPanel toolbar(JComponent... components) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 4));
        for (var component : components) {
            panel.add(component);
            if (component instanceof JComboBox<?> || component instanceof JTextField)
                controls.add(component);
        }
        return panel;
    }

    private static JComboBox<Object> levelFilter() {
        var levels = new JComboBox<>();
        levels.addItem("Mọi cấp độ");
        for (var level : Difficulty.values()) levels.addItem(level);
        return levels;
    }

    private static Difficulty selectedLevel(JComboBox<Object> box) {
        return box.getSelectedItem() instanceof Difficulty level ? level : null;
    }

    private static Boolean selection(JComboBox<String> box, String trueOption) {
        return box.getSelectedIndex() == 0 ? null : trueOption.equals(box.getSelectedItem());
    }

    private static JLabel metricValue() {
        return UiTheme.label("—", 32, Font.BOLD);
    }

    private static JPanel metric(String title, JLabel value) {
        JPanel card = UiTheme.card(new BorderLayout(0, 10), 20);
        card.add(UiTheme.label(title, 15, Font.BOLD), BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    private static LocalDate readDay(JTextField field) {
        String value = field.getText().strip();
        if (value.isEmpty()) return null;
        LocalDate day = LocalDate.parse(value, DAY);
        if (day.getYear() < 1000 || day.getYear() > 9998)
            throw new IllegalArgumentException("Năm phải nằm trong khoảng 1000 đến 9998.");
        return day;
    }

    private void loadOverview() {
        try {
            LocalDate start = readDay(from);
            LocalDate end = readDay(through);
            if (start != null && end != null && start.isAfter(end))
                throw new IllegalArgumentException("Ngày bắt đầu phải trước hoặc bằng ngày kết thúc.");
            Difficulty level = selectedLevel(overviewLevel);
            run(() -> dao.overview(level, start, end), this::displayOverview);
        } catch (DateTimeParseException ex) {
            status.setText("Nhập ngày theo định dạng dd/MM/yyyy.");
        } catch (IllegalArgumentException ex) {
            status.setText(ex.getMessage());
        }
    }

    private void displayOverview(Overview data) {
        accounts.setText(Long.toString(data.accounts()));
        games.setText(Long.toString(data.wins() + data.losses()));
        wins.setText(Long.toString(data.wins()));
        losses.setText(Long.toString(data.losses()));
        status.setText("Đã tải thống kê.");
    }

    private void loadPlayers(int page) {
        String name = playerSearch.getText();
        Boolean locked = selection(playerStatus, "Đã khóa");
        run(() -> dao.players(name, locked, page), data -> showPage(players, data, page, this::loadPlayers));
    }

    private void loadResults(int page) {
        String name = resultSearch.getText();
        Long id = historyUserId;
        Difficulty level = selectedLevel(resultLevel);
        Boolean won = selection(resultOutcome, "Thắng");
        Boolean hidden = selection(resultVisibility, "Đã ẩn");
        run(() -> dao.results(name, id, level, won, hidden, page),
                data -> showPage(results, data, page, this::loadResults));
    }

    private <T> void showPage(PageTable<T> table, Page<T> data, int page, IntConsumer reload) {
        if (page > 0 && data.rows().isEmpty()) {
            reload.accept(page - 1);
            return;
        }
        table.display(data, page);
        status.setText(data.rows().isEmpty() ? "Không có dữ liệu phù hợp." : "Đã tải dữ liệu.");
        updateButtons();
    }

    private void showHistory() {
        PlayerRow player = players.selected();
        if (player == null) return;
        historyUserId = player.id();
        historyFilter.setText("Lịch sử của " + player.username());
        resultSearch.setText("");
        resultLevel.setSelectedIndex(0);
        resultOutcome.setSelectedIndex(0);
        resultVisibility.setSelectedIndex(0);
        tabs.setSelectedIndex(2);
    }

    private void togglePlayer() {
        PlayerRow player = players.selected();
        if (player == null || player.role() == User.Role.ADMIN) return;
        boolean locked = !player.locked();
        String action = locked ? "Khóa" : "Mở khóa";
        if (JOptionPane.showConfirmDialog(this, action + " tài khoản " + player.username() + "?",
                action, JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        int page = players.page;
        run(() -> {
            dao.setPlayerLocked(player.id(), locked);
            return page;
        }, this::loadPlayers);
    }

    private void toggleResult() {
        ResultRow result = results.selected();
        if (result == null || !result.won()) return;
        String reason = null;
        if (result.hidden()) {
            if (JOptionPane.showConfirmDialog(this, "Đưa ván này trở lại bảng xếp hạng?",
                    "Khôi phục thành tích", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        } else {
            reason = JOptionPane.showInputDialog(this, "Nhập lý do ẩn thành tích");
            if (reason == null) return;
            if (reason.isBlank() || reason.strip().length() > 255) {
                status.setText("Lý do ẩn phải có từ 1 đến 255 ký tự.");
                return;
            }
        }
        String input = reason;
        int page = results.page;
        run(() -> {
            dao.setRankHidden(result.id(), !result.hidden(), input);
            return page;
        }, this::loadResults);
    }

    private <T> void run(Callable<T> work, Consumer<T> success) {
        if (busy) return;
        setBusy(true);
        status.setText("Đang xử lý…");
        UiTasks.run(work, result -> {
            setBusy(false);
            success.accept(result);
        }, failure -> {
            setBusy(false);
            status.setText("Thao tác chưa hoàn tất.");
            JOptionPane.showMessageDialog(this, UiTasks.message(failure),
                    "Quản trị", JOptionPane.WARNING_MESSAGE);
        }, () -> { });
    }

    private void setBusy(boolean pending) {
        busy = pending;
        tabs.setEnabled(!pending);
        for (var control : controls) control.setEnabled(!pending);
        players.table.setEnabled(!pending);
        results.table.setEnabled(!pending);
        updateButtons();
    }

    private void updateButtons() {
        PlayerRow player = players.selected();
        ResultRow result = results.selected();
        lock.setEnabled(!busy && player != null && player.role() == User.Role.PLAYER);
        lock.setText(player != null && player.locked() ? "Mở khóa tài khoản" : "Khóa tài khoản");
        history.setEnabled(!busy && player != null);
        hide.setEnabled(!busy && result != null && result.won());
        hide.setText(result != null && result.hidden() ? "Khôi phục thành tích" : "Ẩn khỏi xếp hạng");
        clearHistory.setEnabled(!busy && historyUserId != null);
        players.updateButtons(busy);
        results.updateButtons(busy);
    }

    private static final class PageTable<T> extends JPanel {
        private final JTable table;
        private final AbstractTableModel model;
        private final JLabel pageLabel = UiTheme.muted("Trang 1");
        private final JButton previous = UiTheme.quiet("Trang trước");
        private final JButton next = UiTheme.quiet("Trang sau");
        private List<T> rows = List.of();
        private int page;
        private boolean hasNext;

        PageTable(String[] headers, Class<?>[] types, Function<T, Object[]> values, IntConsumer load) {
            super(new BorderLayout());
            model = new AbstractTableModel() {
                @Override
                public int getRowCount() {
                    return rows.size();
                }

                @Override
                public int getColumnCount() {
                    return headers.length;
                }

                @Override
                public String getColumnName(int column) {
                    return headers[column];
                }

                @Override
                public Class<?> getColumnClass(int column) {
                    return types[column];
                }

                @Override
                public Object getValueAt(int row, int column) {
                    return values.apply(rows.get(row))[column];
                }
            };
            table = new JTable(model);
            table.setRowHeight(32);
            table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            table.setFillsViewportHeight(true);
            table.setAutoCreateRowSorter(true);
            table.getTableHeader().setReorderingAllowed(false);
            table.setDefaultRenderer(LocalDateTime.class, new DefaultTableCellRenderer() {
                @Override
                protected void setValue(Object value) {
                    setText(value instanceof LocalDateTime time ? STAMP.format(time) : "");
                }
            });
            JScrollPane scroll = new JScrollPane(table);
            scroll.setPreferredSize(new Dimension(780, 300));
            add(scroll);
            previous.addActionListener(event -> load.accept(page - 1));
            next.addActionListener(event -> load.accept(page + 1));
        }

        void display(Page<T> data, int index) {
            rows = data.rows();
            page = index;
            hasNext = data.hasNext();
            table.clearSelection();
            model.fireTableDataChanged();
            pageLabel.setText("Trang " + (page + 1));
        }

        T selected() {
            int row = table.getSelectedRow();
            if (row < 0) return null;
            int index = table.convertRowIndexToModel(row);
            return index < rows.size() ? rows.get(index) : null;
        }

        void updateButtons(boolean busy) {
            previous.setEnabled(!busy && page > 0);
            next.setEnabled(!busy && hasNext);
        }
    }
}

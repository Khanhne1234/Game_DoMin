package vn.edu.domin.ui;

import vn.edu.domin.data.DatabaseConnection;
import vn.edu.domin.data.GameResultDAO;
import vn.edu.domin.model.*;

import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

final class ResultsDialog extends JDialog {
    private final GameResultDAO dao;
    private final User user;
    private final boolean ranking;
    private final JComboBox<Difficulty> difficulty = new JComboBox<>(Difficulty.values());
    private final JButton refresh = UiTheme.secondary("Tải lại");
    private final JLabel status = UiTheme.muted(" ");
    private final CardLayout cards = new CardLayout();
    private final JPanel contents = UiTheme.transparent(cards);
    private final JLabel emptyTitle = UiTheme.label("Chưa có thành tích", 20, Font.BOLD);
    private final JLabel emptyDescription = UiTheme.muted("");
    private final DefaultTableModel model =
            new DefaultTableModel(
                    new String[] {
                        "Hạng",
                        "Người chơi",
                        "Cấp độ",
                        "Kết quả",
                        "Thời gian (s)",
                        "Thời điểm kết thúc"
                    },
                    0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }

                @Override
                public Class<?> getColumnClass(int column) {
                    return column == 0 ? Integer.class : column == 4 ? Double.class : String.class;
                }
            };

    ResultsDialog(JFrame owner, DatabaseConnection database, User user, boolean ranking) {
        super(owner, ranking ? "Bảng xếp hạng" : "Lịch sử của tôi", true);
        dao = new GameResultDAO(database);
        this.user = user;
        this.ranking = ranking;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        if (!ranking)
            model.setColumnIdentifiers(
                    new String[] {
                        "STT",
                        "Người chơi",
                        "Cấp độ",
                        "Kết quả",
                        "Thời gian (s)",
                        "Thời điểm kết thúc"
                    });
        JPanel shell = new JPanel(new BorderLayout());
        shell.add(
                UiTheme.header(
                        ranking ? "Bảng xếp hạng" : "Lịch sử",
                        user == null ? "Khách" : user.username(),
                        null),
                BorderLayout.NORTH);
        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBorder(BorderFactory.createEmptyBorder(20, 20, 16, 20));
        JPanel header = UiTheme.transparent(new BorderLayout(0, 18));
        JPanel heading = UiTheme.transparent(new BorderLayout(0, 8));
        heading.add(
                UiTheme.label(ranking ? "Bảng xếp hạng" : "Lịch sử của tôi", 23, Font.BOLD),
                BorderLayout.NORTH);
        heading.add(
                UiTheme.muted(
                        ranking
                                ? "Thành tích thắng tốt nhất của mỗi người chơi theo từng cấp độ."
                                : "Các ván đã hoàn tất, sắp xếp từ mới nhất."));
        header.add(heading, BorderLayout.NORTH);
        JPanel toolbar = UiTheme.transparent(new BorderLayout(12, 0));
        JPanel filters = UiTheme.transparent(new FlowLayout(FlowLayout.LEFT, 0, 0));
        if (ranking) {
            JLabel caption = UiTheme.muted("Cấp độ  ");
            caption.setLabelFor(difficulty);
            filters.add(caption);
            difficulty.setPreferredSize(new Dimension(150, 36));
            filters.add(difficulty);
        } else filters.add(UiTheme.badge("200 VÁN GẦN NHẤT"));
        toolbar.add(filters);
        toolbar.add(refresh, BorderLayout.EAST);
        header.add(toolbar);
        root.add(header, BorderLayout.NORTH);

        JTable table =
                new JTable(model) {
                    @Override
                    public Component prepareRenderer(
                            TableCellRenderer renderer, int row, int column) {
                        Component component = super.prepareRenderer(renderer, row, column);
                        component.setBackground(
                                isRowSelected(row)
                                        ? UiTheme.ACCENT_LIGHT
                                        : row % 2 == 0 ? Color.WHITE : new Color(0xF7F7F6));
                        if (column != 3) component.setForeground(UiTheme.TEXT);
                        return component;
                    }
                };
        table.setName("results.table");
        table.setRowHeight(40);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setFont(UiTheme.font(12, Font.BOLD));
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));
        int[] widths = {58, 160, 125, 105, 130, 180};
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        DefaultTableCellRenderer centered = new DefaultTableCellRenderer();
        centered.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(centered);
        table.getColumnModel().getColumn(3).setCellRenderer(new OutcomeRenderer());
        table.getColumnModel()
                .getColumn(4)
                .setCellRenderer(
                        new DefaultTableCellRenderer() {
                            @Override
                            public Component getTableCellRendererComponent(
                                    JTable t,
                                    Object value,
                                    boolean selected,
                                    boolean focused,
                                    int row,
                                    int column) {
                                super.getTableCellRendererComponent(
                                        t, value, selected, focused, row, column);
                                setText(
                                        String.format(
                                                Locale.ROOT,
                                                "%.3f",
                                                ((Number) value).doubleValue()));
                                setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
                                setHorizontalAlignment(SwingConstants.RIGHT);
                                setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 15));
                                return this;
                            }
                        });
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);
        contents.add(scroll, "table");
        JPanel empty = UiTheme.transparent(new GridBagLayout());
        JPanel emptyBody = UiTheme.transparent(new GridLayout(0, 1, 0, 14));
        emptyBody.setPreferredSize(new Dimension(620, 100));
        emptyTitle.setHorizontalAlignment(SwingConstants.CENTER);
        emptyDescription.setHorizontalAlignment(SwingConstants.CENTER);
        emptyBody.add(emptyTitle);
        emptyBody.add(emptyDescription);
        empty.add(emptyBody);
        contents.add(empty, "empty");
        JPanel loading = UiTheme.transparent(new GridBagLayout());
        JPanel loadingBody = UiTheme.transparent(new BorderLayout(0, 16));
        loadingBody.add(UiTheme.muted("Đang tải dữ liệu của bạn…"), BorderLayout.NORTH);
        JProgressBar spinner = new JProgressBar();
        spinner.setIndeterminate(true);
        spinner.setPreferredSize(new Dimension(220, 5));
        loadingBody.add(spinner);
        loading.add(loadingBody);
        contents.add(loading, "loading");
        JPanel card = UiTheme.card(new BorderLayout(), 0);
        card.add(contents);
        root.add(card);
        JPanel footer = UiTheme.transparent(new BorderLayout(15, 0));
        status.setFont(UiTheme.font(12, Font.PLAIN));
        footer.add(status);
        JButton close = UiTheme.secondary("Đóng");
        close.addActionListener(e -> dispose());
        footer.add(close, BorderLayout.EAST);
        root.add(footer, BorderLayout.SOUTH);
        shell.add(root);
        setContentPane(shell);
        refresh.addActionListener(e -> load());
        difficulty.addActionListener(e -> load());
        UiTheme.fit(this, 1000, 640, 850, 500);
        setLocationRelativeTo(owner);
        load();
    }

    private void load() {
        Difficulty selected = (Difficulty) difficulty.getSelectedItem();
        refresh.setEnabled(false);
        difficulty.setEnabled(false);
        model.setRowCount(0);
        status.setText("Đang tải dữ liệu…");
        cards.show(contents, "loading");
        UiTasks.run(
                () -> ranking ? dao.leaderboard(selected) : dao.history(user.id()),
                this::display,
                ex -> {
                    emptyTitle.setText("Chưa tải được dữ liệu");
                    emptyDescription.setText(
                            "<html><div style='width:440px;text-align:center'>"
                                    + UiTasks.message(ex)
                                    + "</div></html>");
                    status.setText("Kiểm tra kết nối rồi bấm Tải lại.");
                    cards.show(contents, "empty");
                },
                () -> {
                    refresh.setEnabled(true);
                    difficulty.setEnabled(true);
                });
    }

    private void display(List<GameResult> rows) {
        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        int i = 1;
        for (GameResult row : rows)
            model.addRow(
                    new Object[] {
                        i++,
                        row.username(),
                        row.difficulty().toString(),
                        row.won() ? "Thắng" : "Thua",
                        row.durationMillis() / 1000.0,
                        format.format(row.playedAt())
                    });
        if (rows.isEmpty()) {
            emptyTitle.setText(
                    ranking ? "Chưa có thành tích ở cấp độ này" : "Chưa có ván chơi nào");
            emptyDescription.setText(
                    ranking
                            ? "Hoàn tất một ván thắng để ghi tên trên bảng xếp hạng."
                            : "Kết quả sẽ xuất hiện tại đây sau khi bạn hoàn tất một ván.");
            cards.show(contents, "empty");
        } else cards.show(contents, "table");
        status.setText(
                rows.isEmpty()
                        ? "Chưa có kết quả phù hợp."
                        : ranking
                                ? "Top "
                                        + rows.size()
                                        + " · Thời gian thắng tốt nhất · Hòa: đạt trước, rồi tên"
                                        + " đăng nhập."
                                : "Hiển thị " + rows.size() + " ván gần nhất của bạn.");
    }

    private static final class OutcomeRenderer extends DefaultTableCellRenderer {
        private boolean won;

        OutcomeRenderer() {
            setHorizontalAlignment(SwingConstants.CENTER);
            setOpaque(false);
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table,
                Object value,
                boolean selected,
                boolean focused,
                int row,
                int column) {
            super.getTableCellRendererComponent(table, value, selected, focused, row, column);
            won = "Thắng".equals(value);
            setOpaque(false);
            setFont(UiTheme.font(12, Font.BOLD));
            setForeground(won ? UiTheme.SUCCESS : UiTheme.DANGER);
            return this;
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setColor(getBackground());
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(won ? new Color(0xEEF6EF) : new Color(0xFBEFEE));
            g.fillRoundRect((getWidth() - 66) / 2, (getHeight() - 26) / 2, 66, 26, 4, 4);
            g.dispose();
            super.paintComponent(graphics);
        }
    }
}

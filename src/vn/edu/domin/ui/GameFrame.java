package vn.edu.domin.ui;

import vn.edu.domin.data.DatabaseConnection;
import vn.edu.domin.data.GameResultDAO;
import vn.edu.domin.model.*;

import java.awt.*;
import java.awt.event.*;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;

import javax.swing.*;

public final class GameFrame extends JDialog {
    private final User user;
    private final Difficulty difficulty;
    private final GameResultDAO results;
    private final CellButton[][] cells;
    private final JLabel stateLabel = UiTheme.muted(""), saveLabel = UiTheme.muted("");
    private final JLabel timeValue = UiTheme.label("0.000 s", 20, Font.BOLD);
    private final JLabel flagValue = UiTheme.muted("");
    private final JLabel remainingValue = UiTheme.label("0", 20, Font.BOLD);
    private final JPanel outcome = UiTheme.card(new BorderLayout(0, 4), 8);
    private final JLabel progressLabel = UiTheme.muted("");
    private final JButton retry = UiTheme.secondary("Thử lưu lại");
    private final JButton replay = UiTheme.primary("Chơi lại"), back = UiTheme.quiet("Về menu");
    private final Timer timer;
    private GameEngine engine;
    private String gameId;
    private LocalDateTime playedAt;
    private boolean saving, saved, resultHandled;

    public GameFrame(JFrame owner, DatabaseConnection database, User user, Difficulty difficulty) {
        super(owner, "Dò mìn • " + difficulty, true);
        this.user = user;
        this.difficulty = difficulty;
        results = new GameResultDAO(database);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        JPanel root = new JPanel(new BorderLayout());
        root.add(
                UiTheme.header("", user == null ? "Người chơi: Khách" : user.username(), back),
                BorderLayout.NORTH);
        JPanel playArea = UiTheme.transparent(new BorderLayout(0, 8));
        playArea.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        JPanel toolbar = UiTheme.card(new BorderLayout(14, 0), 8);
        toolbar.setName("game.toolbar");
        JPanel level = UiTheme.transparent(new BorderLayout(0, 3));
        level.add(UiTheme.label(difficulty.toString(), 16, Font.BOLD), BorderLayout.NORTH);
        level.add(
                UiTheme.muted(
                        difficulty.rows()
                                + " × "
                                + difficulty.columns()
                                + " · "
                                + difficulty.mines()
                                + " mìn"));
        toolbar.add(level, BorderLayout.WEST);
        JPanel counters = UiTheme.transparent(new GridLayout(1, 2, 18, 0));
        remainingValue.setName("game.remaining");
        timeValue.setName("game.time");
        timeValue.setFont(new Font(Font.MONOSPACED, Font.BOLD, 20));
        remainingValue.setFont(new Font(Font.MONOSPACED, Font.BOLD, 20));
        flagValue.setName("game.flags");
        flagValue.setFont(UiTheme.font(12, Font.PLAIN));
        flagValue.setPreferredSize(new Dimension(150, 20));
        stateLabel.setName("game.state");
        counters.add(metric("MÌN CÒN LẠI", remainingValue));
        counters.add(metric("THỜI GIAN", timeValue));
        toolbar.add(counters);
        replay.setName("game.replay");
        toolbar.add(replay, BorderLayout.EAST);
        playArea.add(toolbar, BorderLayout.NORTH);

        // Giữ kích thước ô cố định; cửa sổ nhỏ dùng thanh cuộn thay vì bóp méo bàn cờ.
        int size = difficulty == Difficulty.EASY ? 36 : 30;
        JPanel grid = new JPanel(new GridLayout(difficulty.rows(), difficulty.columns(), 0, 0));
        grid.setBackground(new Color(0xA1A6AB));
        grid.setName("game.board");
        grid.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLoweredBevelBorder(),
                        BorderFactory.createEmptyBorder(4, 4, 4, 4)));
        cells = new CellButton[difficulty.rows()][difficulty.columns()];
        for (int r = 0; r < cells.length; r++)
            for (int c = 0; c < cells[r].length; c++) {
                final int row = r, column = c;
                CellButton button = new CellButton(size);
                button.getAccessibleContext()
                        .setAccessibleName("Ô hàng " + (r + 1) + ", cột " + (c + 1));
                button.addActionListener(
                        event -> {
                            engine.open(row, column);
                            changed();
                        });
                button.addMouseListener(
                        new MouseAdapter() {
                            @Override
                            public void mousePressed(MouseEvent event) {
                                if (SwingUtilities.isRightMouseButton(event)) {
                                    engine.toggleFlag(row, column);
                                    changed();
                                }
                            }
                        });
                cells[r][c] = button;
                grid.add(button);
            }
        JPanel boardSurface = UiTheme.transparent(new GridBagLayout());
        boardSurface.add(grid);
        JScrollPane scroll = new JScrollPane(boardSurface);
        scroll.setName("game.scroll");
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(size);
        scroll.getHorizontalScrollBar().setUnitIncrement(size);
        playArea.add(scroll);

        JPanel footer = UiTheme.transparent(new BorderLayout(0, 6));
        stateLabel.setFont(UiTheme.font(14, Font.BOLD));
        outcome.add(stateLabel, BorderLayout.NORTH);
        JPanel details = UiTheme.transparent(new BorderLayout(12, 0));
        details.add(progressLabel);
        details.add(flagValue, BorderLayout.EAST);
        outcome.add(details);
        footer.add(outcome, BorderLayout.NORTH);
        JPanel notes = UiTheme.transparent(new BorderLayout(0, 4));
        notes.add(
                UiTheme.muted("Chuột trái: mở ô    /    Chuột phải: đặt hoặc gỡ cờ"),
                BorderLayout.NORTH);
        JPanel saveRow = UiTheme.transparent(new BorderLayout(12, 0));
        saveLabel.setFont(UiTheme.font(12, Font.PLAIN));
        saveRow.add(saveLabel);
        retry.setMargin(new Insets(3, 10, 3, 10));
        saveRow.add(retry, BorderLayout.EAST);
        notes.add(saveRow);
        footer.add(notes);
        playArea.add(footer, BorderLayout.SOUTH);
        root.add(playArea);
        retry.addActionListener(event -> saveResult());
        replay.addActionListener(
                event -> {
                    if (mayLeave()) startNew();
                });
        back.addActionListener(event -> closeGame());
        setContentPane(root);
        timer = new Timer(100, event -> updateStats());
        addWindowListener(
                new WindowAdapter() {
                    @Override
                    public void windowClosing(WindowEvent event) {
                        closeGame();
                    }
                });
        startNew();
        int boardHeight = difficulty.rows() * size + 12;
        UiTheme.fit(this, Math.max(720, boardHeight + 120), boardHeight + 352, 660, 520);
        setLocationRelativeTo(owner);
    }

    private JPanel metric(String caption, JLabel value) {
        JPanel panel = UiTheme.transparent(new BorderLayout(0, 2));
        panel.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, UiTheme.BORDER));
        JLabel label = UiTheme.muted("   " + caption);
        label.setFont(UiTheme.font(10, Font.BOLD));
        value.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 0));
        panel.add(label, BorderLayout.NORTH);
        panel.add(value);
        return panel;
    }

    private void startNew() {
        engine = new GameEngine(difficulty);
        gameId = UUID.randomUUID().toString();
        playedAt = null;
        saving = false;
        saved = false;
        resultHandled = false;
        retry.setVisible(false);
        saveLabel.setForeground(UiTheme.MUTED);
        setSaveText(
                user == null
                        ? "Chơi khách — không lưu lịch sử."
                        : "Ván hoàn tất sẽ được lưu tự động.");
        timer.start();
        render();
    }

    private void changed() {
        render();
        if (engine.isFinished() && !resultHandled) {
            resultHandled = true;
            playedAt = LocalDateTime.now();
            timer.stop();
            if (user != null) saveResult();
        }
    }

    private void render() {
        int revealedSafe = 0;
        for (int r = 0; r < cells.length; r++)
            for (int c = 0; c < cells[r].length; c++) {
                Cell cell = engine.board().cell(r, c);
                CellButton button = cells[r][c];
                button.display(cell, engine.isFinished());
                if (cell.isRevealed() && !cell.isMine()) revealedSafe++;
                button.setToolTipText(
                        "Hàng "
                                + (r + 1)
                                + ", cột "
                                + (c + 1)
                                + (cell.isRevealed()
                                        ? ": "
                                                + (cell.isMine()
                                                        ? "mìn"
                                                        : cell.adjacentMines() + " mìn xung quanh")
                                        : cell.isFlagged() ? ": đã đặt cờ" : ": chưa mở"));
            }
        stateLabel.setText(
                switch (engine.state()) {
                    case READY -> "Sẵn sàng — ô mở đầu tiên luôn an toàn";
                    case RUNNING -> "Đang chơi";
                    case WON -> "BẠN THẮNG! Đã mở hết ô an toàn.";
                    case LOST -> "BẠN THUA! Bạn đã mở trúng mìn.";
                });
        stateLabel.setForeground(
                engine.state() == GameEngine.State.WON
                        ? UiTheme.SUCCESS
                        : engine.state() == GameEngine.State.LOST ? UiTheme.DANGER : UiTheme.MUTED);
        outcome.setBackground(
                engine.state() == GameEngine.State.WON
                        ? new Color(0xEEF6EF)
                        : engine.state() == GameEngine.State.LOST
                                ? new Color(0xFBEFEE)
                                : UiTheme.SURFACE);
        progressLabel.setText(
                "Đã mở "
                        + revealedSafe
                        + " / "
                        + (difficulty.rows() * difficulty.columns() - difficulty.mines())
                        + " ô an toàn");
        updateStats();
    }

    private void updateStats() {
        timeValue.setText(String.format(Locale.ROOT, "%.3f s", engine.elapsedMillis() / 1000.0));
        remainingValue.setText(
                String.format(Locale.ROOT, "%03d", difficulty.mines() - engine.board().flags()));
        flagValue.setText("Cờ đã đặt: " + engine.board().flags() + " / " + difficulty.mines());
    }

    private void setSaveText(String text) {
        saveLabel.setText(text);
        saveLabel.setToolTipText(text);
    }

    private void saveResult() {
        if (user == null || saving || saved || !engine.isFinished()) return;
        saving = true;
        retry.setVisible(false);
        replay.setEnabled(false);
        back.setEnabled(false);
        setSaveText("Đang lưu kết quả…");
        boolean won = engine.state() == GameEngine.State.WON;
        long duration = engine.elapsedMillis();
        String id = gameId;
        LocalDateTime time = playedAt;
        UiTasks.run(
                () -> {
                    results.save(id, user.id(), difficulty, won, duration, time);
                    return true;
                },
                value -> {
                    saved = true;
                    saveLabel.setForeground(UiTheme.ACCENT);
                    setSaveText("Đã lưu kết quả. Xem thành tích trong lịch sử của bạn.");
                },
                ex -> {
                    saveLabel.setForeground(UiTheme.DANGER);
                    setSaveText("CHƯA LƯU kết quả. Kiểm tra kết nối rồi thử lưu lại.");
                    retry.setVisible(true);
                    JOptionPane.showMessageDialog(
                            this,
                            UiTasks.message(ex) + "\nKết quả vẫn giữ trên bàn này để thử lưu lại.",
                            "Lưu kết quả thất bại",
                            JOptionPane.WARNING_MESSAGE);
                },
                () -> {
                    saving = false;
                    replay.setEnabled(true);
                    back.setEnabled(true);
                    revalidate();
                    repaint();
                });
    }

    private boolean mayLeave() {
        if (saving) {
            JOptionPane.showMessageDialog(
                    this, "Đang lưu kết quả. Vui lòng chờ thao tác hoàn tất.");
            return false;
        }
        String warning =
                engine.state() == GameEngine.State.RUNNING
                        ? "Ván đang chơi sẽ bị bỏ dở và không lưu. Tiếp tục?"
                        : user != null && engine.isFinished() && !saved
                                ? "Kết quả CHƯA LƯU sẽ bị bỏ. Tiếp tục?"
                                : null;
        return warning == null
                || JOptionPane.showConfirmDialog(
                                this, warning, "Xác nhận", JOptionPane.YES_NO_OPTION)
                        == JOptionPane.YES_OPTION;
    }

    private void closeGame() {
        if (mayLeave()) {
            timer.stop();
            dispose();
        }
    }

    @Override
    public void dispose() {
        if (timer != null) timer.stop();
        super.dispose();
    }
}

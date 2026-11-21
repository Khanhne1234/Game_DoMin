package vn.edu.domin.ui;

import vn.edu.domin.model.Cell;

import java.awt.*;

import javax.swing.JButton;

/** Ô vuông cổ điển: viền nổi khi chưa mở, mặt phẳng khi đã mở. */
final class CellButton extends JButton {
    private static final Color[] NUMBER_COLORS = {
        UiTheme.TEXT,
        new Color(0x1548B8),
        new Color(0x16702B),
        new Color(0xC32B29),
        new Color(0x242477),
        new Color(0x802727),
        new Color(0x147C80),
        new Color(0x202020),
        new Color(0x707070)
    };
    private boolean revealed, flagged, mine, wrongFlag, detonated;
    private int number;

    CellButton(int size) {
        putClientProperty("domin.cell", Boolean.TRUE);
        setPreferredSize(new Dimension(size, size));
        setMargin(new Insets(0, 0, 0, 0));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setRolloverEnabled(true);
        setFont(new Font(Font.SANS_SERIF, Font.BOLD, size >= 32 ? 20 : 18));
    }

    void display(Cell cell, boolean finished) {
        revealed = cell.isRevealed();
        flagged = cell.isFlagged();
        mine = finished && cell.isMine();
        wrongFlag = finished && flagged && !cell.isMine();
        detonated = mine && revealed;
        number = cell.adjacentMines();
        setText(
                mine
                        ? "*"
                        : flagged
                                ? wrongFlag ? "X" : "F"
                                : revealed && number > 0 ? String.valueOf(number) : "");
        setEnabled(!finished && !revealed);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        int w = getWidth(), h = getHeight();
        boolean pressed = isEnabled() && getModel().isPressed() && getModel().isArmed();
        Color fill =
                detonated
                        ? new Color(0xE97974)
                        : revealed || mine
                                ? new Color(0xE9E9E6)
                                : pressed
                                        ? new Color(0xC4C8CC)
                                        : getModel().isRollover() && isEnabled()
                                                ? new Color(0xDFE5EB)
                                                : new Color(0xD1D4D7);
        g.setColor(fill);
        g.fillRect(0, 0, w, h);
        if (!revealed && !mine && !pressed) {
            g.setColor(new Color(0xFAFBFC));
            g.fillPolygon(new int[] {0, w, w - 3, 3, 3, 0}, new int[] {0, 0, 3, 3, h - 3, h}, 6);
            g.setColor(new Color(0x91979D));
            g.fillPolygon(
                    new int[] {w, w, 0, 3, w - 3, w - 3}, new int[] {0, h, h, h - 3, h - 3, 3}, 6);
            g.setColor(new Color(0x777E84));
            g.drawLine(w - 1, 0, w - 1, h - 1);
            g.drawLine(0, h - 1, w - 1, h - 1);
        } else {
            g.setColor(new Color(0xBEC2C5));
            g.drawRect(0, 0, w - 1, h - 1);
        }
        if ((hasFocus() || getModel().isRollover()) && isEnabled()) {
            g.setColor(UiTheme.ACCENT);
            g.drawRect(3, 3, w - 7, h - 7);
        }
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (mine) BrandPanel.drawMine(g, w / 2, h / 2, Math.max(5, w / 6), UiTheme.TEXT);
        else if (flagged) {
            BrandPanel.drawFlag(g, w / 2, h / 2, Math.max(7, w / 4), UiTheme.DANGER);
            if (wrongFlag) {
                g.setColor(UiTheme.DANGER);
                g.setStroke(new BasicStroke(2));
                g.drawLine(5, 5, w - 5, h - 5);
                g.drawLine(w - 5, 5, 5, h - 5);
            }
        } else if (revealed && number > 0) {
            g.setColor(NUMBER_COLORS[number]);
            g.setFont(getFont());
            FontMetrics metrics = g.getFontMetrics();
            String value = String.valueOf(number);
            g.drawString(
                    value,
                    (w - metrics.stringWidth(value)) / 2,
                    (h - metrics.getHeight()) / 2 + metrics.getAscent());
        }
        g.dispose();
    }
}

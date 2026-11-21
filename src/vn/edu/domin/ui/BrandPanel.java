package vn.edu.domin.ui;

import java.awt.*;

import javax.swing.*;

/** Nhãn trò chơi nhỏ và biểu tượng Java2D; không cần emoji hoặc tài nguyên bên ngoài. */
final class BrandPanel extends JPanel {
    BrandPanel() {
        super(new FlowLayout(FlowLayout.LEFT, 9, 0));
        setOpaque(false);
        JLabel symbol =
                new JLabel(
                        new Icon() {
                            public int getIconWidth() {
                                return 24;
                            }

                            public int getIconHeight() {
                                return 32;
                            }

                            public void paintIcon(Component c, Graphics graphics, int x, int y) {
                                Graphics2D g = (Graphics2D) graphics.create();
                                g.setRenderingHint(
                                        RenderingHints.KEY_ANTIALIASING,
                                        RenderingHints.VALUE_ANTIALIAS_ON);
                                drawMine(g, x + 12, y + 16, 6, UiTheme.TEXT);
                                g.dispose();
                            }
                        });
        add(symbol);
        add(UiTheme.label("Dò mìn", 20, Font.BOLD));
    }

    static void drawMine(Graphics2D g, int x, int y, int radius, Color color) {
        g.setColor(color);
        g.setStroke(new BasicStroke(2f));
        for (int i = 0; i < 8; i++) {
            double angle = Math.PI * i / 4;
            g.drawLine(
                    x + (int) (Math.cos(angle) * radius),
                    y + (int) (Math.sin(angle) * radius),
                    x + (int) (Math.cos(angle) * (radius + 3)),
                    y + (int) (Math.sin(angle) * (radius + 3)));
        }
        g.fillOval(x - radius, y - radius, radius * 2, radius * 2);
        g.setColor(Color.WHITE);
        g.fillRect(x - radius / 2, y - radius / 2, 3, 3);
    }

    static void drawFlag(Graphics2D g, int x, int y, int size, Color color) {
        g.setStroke(new BasicStroke(2f));
        g.setColor(UiTheme.TEXT);
        g.drawLine(x - 3, y - size, x - 3, y + size);
        g.fillRect(x - 8, y + size - 1, 13, 3);
        g.setColor(color);
        g.fillPolygon(new int[] {x - 2, x + size, x - 2}, new int[] {y - size, y - size / 2, y}, 3);
    }
}

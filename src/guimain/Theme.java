package guimain;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;

public class Theme {
    public static final Color BACKGROUND = new Color(17, 17, 18);
    public static final Color SIDEBAR = new Color(25, 25, 25);
    public static final Color CARD = new Color(32, 32, 32);
    public static final Color SOFT = new Color(41, 41, 41);
    public static final Color TEXT = new Color(245, 245, 245);
    public static final Color MUTED = new Color(170, 170, 174);
    public static final Color BORDER = new Color(56, 56, 56);

    private Theme() { }

    public static JLabel label(String text, int size, boolean bold, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, size));
        label.setForeground(color);
        return label;
    }

    public static JPanel card() {
        return new RoundedPanel();
    }

    public static JTextField field(String hint) {
        JTextField field = new RoundedTextField();
        field.setFont(new Font("SansSerif", Font.PLAIN, 16));
        field.setForeground(TEXT);
        field.setBackground(SOFT);
        field.setCaretColor(TEXT);
        field.setOpaque(false);
        field.setBorder(new EmptyBorder(8, 10, 8, 10));
        field.putClientProperty("JTextField.placeholderText", hint);
        return field;
    }

    public static JButton button(String text, boolean primary) {
        return new RoundButton(text, primary);
    }

    public static Border roundedBorder(Color color, int radius) {
        return new RoundedBorder(color, radius);
    }

    public static void setActive(JButton button, boolean active) {
        button.putClientProperty("cinema.active", active);
        button.setForeground(TEXT);
        button.repaint();
    }

    private static class RoundedPanel extends JPanel {
        RoundedPanel() {
            setOpaque(false);
            setBorder(new EmptyBorder(15, 16, 15, 16));
        }
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(CARD);
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
            g.setColor(BORDER);
            g.setStroke(new java.awt.BasicStroke(1f));
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    private static class RoundedBorder extends AbstractBorder {
        private final Color color;
        private final int radius;
        RoundedBorder(Color color, int radius) { this.color = color; this.radius = radius; }
        @Override public void paintBorder(java.awt.Component component, Graphics graphics,
                                          int x, int y, int width, int height) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(color);
            g.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g.dispose();
        }
        @Override public java.awt.Insets getBorderInsets(java.awt.Component component) {
            return new java.awt.Insets(1, 1, 1, 1);
        }
    }

    private static class RoundButton extends JButton {
        private final boolean primary;

        RoundButton(String text, boolean primary) {
            super(text);
            this.primary = primary;
            setUI(new BasicButtonUI());
            setFont(new Font("SansSerif", Font.BOLD, 14));
            setForeground(primary ? BACKGROUND : TEXT);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorder(new EmptyBorder(10, 16, 10, 16));
            setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            boolean active = Boolean.TRUE.equals(getClientProperty("cinema.active"));
            boolean lightActive = Boolean.TRUE.equals(getClientProperty("cinema.lightActive"));
            Color fill = lightActive ? new Color(240, 240, 242)
                    : active ? new Color(78, 78, 80)
                    : primary ? new Color(240, 240, 242) : new Color(0, 0, 0, 0);
            if (getModel().isPressed()) fill = active || !primary ? new Color(67, 67, 71) : new Color(205, 205, 208);
            else if (getModel().isRollover() && !active && !lightActive) fill = primary ? Color.WHITE : new Color(48, 48, 48);
            g.setColor(fill);
            if (fill.getAlpha() < 255) g.setComposite(java.awt.AlphaComposite.SrcOver);
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    private static class RoundedTextField extends JTextField {
        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(getBackground());
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g.setColor(BORDER);
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g.dispose();
            super.paintComponent(graphics);
        }
    }
}

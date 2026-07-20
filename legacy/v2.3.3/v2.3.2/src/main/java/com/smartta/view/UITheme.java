package com.smartta.view;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Centralized UI theme for the SmartTA application.
 * Provides a modern blue color scheme and reusable styling utilities.
 */
public class UITheme {

    // ── Primary Colors ──
    public static final Color PRIMARY = new Color(21, 101, 192);        // #1565C0
    public static final Color PRIMARY_LIGHT = new Color(30, 136, 229);  // #1E88E5
    public static final Color PRIMARY_DARK = new Color(13, 71, 161);    // #0D47A1
    public static final Color ACCENT = new Color(66, 165, 245);         // #42A5F5
    public static final Color ACCENT_LIGHT = new Color(144, 202, 249); // #90CAF9

    // ── Neutral Colors ──
    public static final Color BG_MAIN = new Color(240, 244, 248);       // light blue-gray background
    public static final Color BG_CARD = Color.WHITE;
    public static final Color BG_SIDEBAR = new Color(23, 29, 47);       // dark navy sidebar
    public static final Color BORDER = new Color(218, 225, 236);
    public static final Color DIVIDER = new Color(232, 236, 241);

    // ── Text Colors ──
    public static final Color TEXT_PRIMARY = new Color(33, 37, 41);
    public static final Color TEXT_SECONDARY = new Color(108, 117, 125);
    public static final Color TEXT_WHITE = Color.WHITE;
    public static final Color TEXT_LINK = new Color(30, 136, 229);

    // ── Status Colors ──
    public static final Color SUCCESS = new Color(46, 125, 50);
    public static final Color WARNING = new Color(237, 108, 2);
    public static final Color ERROR = new Color(211, 47, 47);

    // ── Fonts ──
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 32);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FONT_HEADING = new Font("Segoe UI", Font.BOLD, 17);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 16);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FONT_STAT_VALUE = new Font("Segoe UI", Font.BOLD, 56);
    public static final Font FONT_TAB = new Font("Segoe UI", Font.BOLD, 16);

    // ── Dimensions ──
    public static final int BORDER_RADIUS = 8;
    public static final Insets PADDING_SMALL = new Insets(6, 12, 6, 12);
    public static final Insets PADDING_MEDIUM = new Insets(10, 16, 10, 16);
    public static final Insets PADDING_LARGE = new Insets(16, 24, 16, 24);

    /**
     * Applies the global Look and Feel settings.
     */
    public static void applyGlobalLAF() {
        try {
            // Try FlatLaf first (dependency in pom.xml)
            UIManager.setLookAndFeel(new com.formdev.flatlaf.FlatLightLaf());
        } catch (Exception e) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
        }

        // Global defaults
        UIManager.put("Panel.background", BG_MAIN);
        UIManager.put("OptionPane.background", BG_CARD);
        UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
        UIManager.put("OptionPane.messageFont", FONT_BODY);
        UIManager.put("OptionPane.buttonFont", FONT_BUTTON);
        UIManager.put("TextField.font", FONT_BODY);
        UIManager.put("PasswordField.font", FONT_BODY);
        UIManager.put("Label.font", FONT_BODY);
        UIManager.put("ComboBox.font", FONT_BODY);
        UIManager.put("TabbedPane.font", FONT_HEADING);
        UIManager.put("TabbedPane.selected", BG_CARD);
        UIManager.put("TabbedPane.contentAreaColor", BG_CARD);
        UIManager.put("Table.font", FONT_BODY);
        UIManager.put("TableHeader.font", FONT_HEADING);

        // Explicitly set dialog button text so it renders consistently on any
        // system locale and avoids garbled characters from broken CJK resources.
        UIManager.put("OptionPane.okButtonText", "OK");
        UIManager.put("OptionPane.cancelButtonText", "Cancel");
        UIManager.put("OptionPane.yesButtonText", "Yes");
        UIManager.put("OptionPane.noButtonText", "No");
        UIManager.put("OptionPane.inputDialogTitle", "Input");
        UIManager.put("OptionPane.messageDialogTitle", "Message");
        UIManager.put("FileChooser.openButtonText", "Open");
        UIManager.put("FileChooser.saveButtonText", "Save");
        UIManager.put("FileChooser.cancelButtonText", "Cancel");
    }

    // ══════════════════════════════════════════════
    //  Component Factory Methods
    // ══════════════════════════════════════════════

    /**
     * Creates a styled primary button (filled blue).
     */
    public static JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) {
                    g2.setColor(PRIMARY_DARK);
                } else if (getModel().isRollover()) {
                    g2.setColor(PRIMARY_LIGHT);
                } else {
                    g2.setColor(PRIMARY);
                }
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), BORDER_RADIUS, BORDER_RADIUS));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_BUTTON);
        btn.setForeground(TEXT_WHITE);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width + 40, 44));
        return btn;
    }

    /**
     * Creates a styled secondary/outline button.
     */
    public static JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) {
                    g2.setColor(new Color(232, 240, 254));
                } else {
                    g2.setColor(BG_CARD);
                }
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), BORDER_RADIUS, BORDER_RADIUS));
                g2.setColor(PRIMARY);
                g2.setStroke(new BasicStroke(1.5f));
                g2.draw(new RoundRectangle2D.Float(0.75f, 0.75f, getWidth() - 1.5f, getHeight() - 1.5f, BORDER_RADIUS, BORDER_RADIUS));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_BUTTON);
        btn.setForeground(PRIMARY);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width + 40, 44));
        return btn;
    }

    /**
     * Creates a styled danger button (red).
     */
    public static JButton createDangerButton(String text) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) {
                    g2.setColor(new Color(183, 28, 28));
                } else {
                    g2.setColor(UITheme.ERROR);
                }
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), BORDER_RADIUS, BORDER_RADIUS));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_BUTTON);
        btn.setForeground(TEXT_WHITE);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width + 40, 44));
        return btn;
    }

    /**
     * Creates a link-style button (no background, blue text).
     */
    public static JButton createLinkButton(String text) {
        JButton btn = new JButton("<html><u>" + text + "</u></html>");
        btn.setFont(FONT_BODY);
        btn.setForeground(TEXT_LINK);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    /**
     * Creates a styled text field with rounded border.
     */
    public static JTextField createTextField(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(FONT_BODY);
        field.setBackground(BG_CARD);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(PRIMARY);
        field.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(8, 12, 8, 12)
        ));
        field.setPreferredSize(new Dimension(field.getPreferredSize().width, 44));
        return field;
    }

    /**
     * Creates a styled password field.
     */
    public static JPasswordField createPasswordField(int columns) {
        JPasswordField field = new JPasswordField(columns);
        field.setFont(FONT_BODY);
        field.setBackground(BG_CARD);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(PRIMARY);
        field.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(8, 12, 8, 12)
        ));
        field.setPreferredSize(new Dimension(field.getPreferredSize().width, 44));
        return field;
    }

    /**
     * Creates a styled label.
     */
    public static JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_BODY);
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    /**
     * Creates a heading label.
     */
    public static JLabel createHeadingLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_SUBTITLE);
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    /**
     * Creates a styled ComboBox.
     */
    public static <T> JComboBox<T> createComboBox(T[] items) {
        JComboBox<T> combo = new JComboBox<>(items);
        combo.setFont(FONT_BODY);
        combo.setBackground(BG_CARD);
        combo.setForeground(TEXT_PRIMARY);
        combo.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(2, 4, 2, 4)
        ));
        combo.setPreferredSize(new Dimension(combo.getPreferredSize().width, 44));
        return combo;
    }

    /**
     * Creates a white card panel with shadow-like border.
     */
    public static JPanel createCardPanel() {
        JPanel card = new JPanel();
        card.setBackground(BG_CARD);
        card.setBorder(new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(20, 20, 20, 20)
        ));
        return card;
    }

    /**
     * Creates a stat card for dashboards.
     */
    public static JPanel createStatCard(String title, String value, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(0, 8)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_CARD);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
                // Left accent bar
                g2.setColor(accentColor);
                g2.fill(new RoundRectangle2D.Float(0, 0, 5, getHeight(), 4, 4));
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(20, 24, 20, 24));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(FONT_SMALL);
        titleLabel.setForeground(TEXT_SECONDARY);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(FONT_STAT_VALUE);
        valueLabel.setForeground(accentColor);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    /**
     * Styles a JTable with blue themed header and alternating row colors.
     */
    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(44);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(ACCENT_LIGHT);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setBackground(BG_CARD);
        table.setFillsViewportHeight(true);
        table.setBorder(null);
        table.setGridColor(DIVIDER);
        table.setShowHorizontalLines(true);

        // Header
        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_HEADING);
        header.setBackground(PRIMARY);
        header.setForeground(TEXT_WHITE);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 52));
        header.setBorder(null);
        header.setOpaque(true);
        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.LEFT);

        // Alternating row renderer
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? BG_CARD : new Color(245, 248, 252));
                }
                setBorder(new EmptyBorder(0, 10, 0, 10));
                return c;
            }
        });
    }

    /**
     * Styles a JScrollPane.
     */
    public static JScrollPane createStyledScrollPane(JTable table) {
        styleTable(table);
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(new LineBorder(BORDER, 1, true));
        sp.getViewport().setBackground(BG_CARD);
        return sp;
    }

    /**
     * Creates a styled header/toolbar panel (blue gradient bar).
     */
    public static JPanel createHeaderBar(String title, JComponent... rightComponents) {
        JPanel header = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, PRIMARY, getWidth(), 0, PRIMARY_LIGHT);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        header.setBorder(new EmptyBorder(12, 20, 12, 20));
        header.setPreferredSize(new Dimension(0, 64));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(FONT_SUBTITLE);
        titleLabel.setForeground(TEXT_WHITE);
        header.add(titleLabel, BorderLayout.WEST);

        if (rightComponents.length > 0) {
            JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            rightPanel.setOpaque(false);
            for (JComponent comp : rightComponents) {
                rightPanel.add(comp);
            }
            header.add(rightPanel, BorderLayout.EAST);
        }

        return header;
    }

    /**
     * Creates a styled TabbedPane with custom blue look.
     */
    public static JTabbedPane createTabbedPane() {
        JTabbedPane tp = new JTabbedPane();
        tp.setFont(FONT_TAB);
        tp.setBackground(BG_MAIN);
        tp.setForeground(TEXT_PRIMARY);
        tp.setBorder(null);

        UIManager.put("TabbedPane.selected", BG_CARD);
        UIManager.put("TabbedPane.selectedForeground", PRIMARY);
        UIManager.put("TabbedPane.tabAreaBackground", BG_MAIN);
        UIManager.put("TabbedPane.contentBorderInsets", new Insets(0, 0, 0, 0));

        return tp;
    }

    /**
     * Wraps content in a padded panel with the given background.
     */
    public static JPanel wrapWithPadding(JComponent content, int top, int left, int bottom, int right) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BG_MAIN);
        wrapper.setBorder(new EmptyBorder(top, left, bottom, right));
        wrapper.add(content, BorderLayout.CENTER);
        return wrapper;
    }

    /**
     * Returns a table cell renderer that displays text as colored status badges.
     */
    public static DefaultTableCellRenderer createStatusBadgeRenderer() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setFont(new Font("Segoe UI", Font.BOLD, 14));
                label.setOpaque(true);
                String status = value != null ? value.toString() : "";
                if (!isSelected) {
                    switch (status) {
                        case "Open":
                            label.setForeground(new Color(27, 94, 32));
                            label.setBackground(new Color(200, 230, 201));
                            break;
                        case "Closed":
                            label.setForeground(new Color(136, 14, 79));
                            label.setBackground(new Color(248, 187, 208));
                            break;
                        case "Pending":
                            label.setForeground(new Color(230, 81, 0));
                            label.setBackground(new Color(255, 224, 178));
                            break;
                        case "Shortlisted":
                            label.setForeground(new Color(1, 87, 155));
                            label.setBackground(new Color(179, 229, 252));
                            break;
                        case "Accepted":
                            label.setForeground(new Color(27, 94, 32));
                            label.setBackground(new Color(200, 230, 201));
                            break;
                        case "Rejected":
                            label.setForeground(new Color(183, 28, 28));
                            label.setBackground(new Color(255, 205, 210));
                            break;
                        case "Withdrawn":
                            label.setForeground(new Color(62, 39, 35));
                            label.setBackground(new Color(215, 204, 200));
                            break;
                        default:
                            label.setForeground(TEXT_PRIMARY);
                            label.setBackground(row % 2 == 0 ? BG_CARD : new Color(245, 248, 252));
                            break;
                    }
                }
                label.setBorder(new EmptyBorder(4, 8, 4, 8));
                return label;
            }
        };
    }

    /**
     * Returns a table cell renderer that draws match scores as colored progress bars.
     */
    public static TableCellRenderer createMatchBarRenderer() {
        return (table, value, isSelected, hasFocus, row, column) -> {
            int score = (value instanceof Integer) ? (Integer) value : 0;
            final Color barColor = score >= 70 ? SUCCESS : (score >= 40 ? WARNING : ERROR);
            final Color bg = isSelected ? ACCENT_LIGHT : (row % 2 == 0 ? BG_CARD : new Color(245, 248, 252));
            JPanel panel = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    int barX = 10;
                    int barY = getHeight() / 2 - 8;
                    int barWidth = getWidth() - 70;
                    int barHeight = 16;
                    g2.setColor(new Color(230, 230, 230));
                    g2.fill(new RoundRectangle2D.Float(barX, barY, barWidth, barHeight, 8, 8));
                    int filledWidth = Math.max(0, (int) (barWidth * score / 100.0));
                    g2.setColor(barColor);
                    g2.fill(new RoundRectangle2D.Float(barX, barY, filledWidth, barHeight, 8, 8));
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
                    g2.drawString(score + "%", barX + barWidth + 8, getHeight() / 2 + 5);
                    g2.dispose();
                }
            };
            panel.setOpaque(true);
            panel.setBackground(bg);
            return panel;
        };
    }

    /**
     * Creates a panel displaying a horizontal stacked bar chart.
     */
    public static JPanel createStackedBarChart(String title, String[] labels, int[] values, Color[] colors) {
        JPanel card = new JPanel(new BorderLayout(0, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_CARD);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(20, 24, 20, 24));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(FONT_HEADING);
        titleLabel.setForeground(TEXT_PRIMARY);
        card.add(titleLabel, BorderLayout.NORTH);

        JPanel barArea = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int total = 0;
                for (int v : values) total += v;
                if (total == 0) {
                    g2.setColor(TEXT_SECONDARY);
                    g2.setFont(FONT_BODY);
                    g2.drawString("No data yet", 10, getHeight() / 2 + 6);
                    g2.dispose();
                    return;
                }
                int barHeight = 30;
                int barY = 10;
                int barWidth = getWidth() - 20;
                int x = 10;
                for (int i = 0; i < values.length; i++) {
                    if (values[i] > 0) {
                        int segWidth = (int) ((double) values[i] / total * barWidth);
                        if (i == values.length - 1) segWidth = 10 + barWidth - x;
                        g2.setColor(colors[i]);
                        g2.fill(new RoundRectangle2D.Float(x, barY, Math.max(segWidth, 1), barHeight, 8, 8));
                        x += segWidth;
                    }
                }
                int legendY = barY + barHeight + 24;
                int legendX = 10;
                g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
                for (int i = 0; i < labels.length; i++) {
                    g2.setColor(colors[i]);
                    g2.fillRoundRect(legendX, legendY, 16, 16, 4, 4);
                    g2.setColor(TEXT_PRIMARY);
                    String legendText = labels[i] + ": " + values[i];
                    g2.drawString(legendText, legendX + 22, legendY + 13);
                    legendX += g2.getFontMetrics().stringWidth(legendText) + 40;
                }
                g2.dispose();
            }
        };
        barArea.setOpaque(false);
        barArea.setPreferredSize(new Dimension(0, 100));
        card.add(barArea, BorderLayout.CENTER);
        return card;
    }
}

package com.bloodbank.ui;

import com.bloodbank.db.DBConnection;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;

/**
 * MainFrame — the root Swing window with a sidebar + card layout for panels.
 */
public class MainFrame extends JFrame {

    // ── Colours ──────────────────────────────────────────────────────────────
    public static final Color BG_DARK    = new Color(10,  14,  26);
    public static final Color BG_SIDEBAR = new Color(13,  21,  37);
    public static final Color BG_CARD    = new Color(26,  34,  54);
    public static final Color ACCENT_RED = new Color(230, 57,  70);
    public static final Color TEXT_WHITE = new Color(240, 244, 255);
    public static final Color TEXT_GREY  = new Color(148, 163, 184);
    public static final Color BORDER     = new Color(30,  45,  71);

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel     cardPanel  = new JPanel(cardLayout);

    public MainFrame() {
        setTitle("🩸 Blood Bank Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 720);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_DARK);

        // Test DB connection on startup
        testDBConnection();

        setLayout(new BorderLayout());
        add(buildSidebar(), BorderLayout.WEST);
        add(buildCards(),   BorderLayout.CENTER);

        showPanel("Dashboard");
        setVisible(true);
    }

    // ── Sidebar ───────────────────────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(BG_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER));

        // Logo
        JPanel logo = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 20));
        logo.setBackground(BG_SIDEBAR);
        logo.setMaximumSize(new Dimension(220, 80));
        JLabel icon = new JLabel("🩸");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        JLabel title = new JLabel("<html><b style='font-size:13px;color:#f0f4ff'>BloodBank</b>" +
                                  "<br><span style='font-size:10px;color:#4b5e7a'>Management System</span></html>");
        logo.add(icon); logo.add(title);
        sidebar.add(logo);
        sidebar.add(separator());

        // Nav buttons
        String[][] navItems = {
            {"📊", "Dashboard"},
            {"👥", "Donors"},
            {"🏦", "Stock"},
            {"📋", "Requests"},
            {"💉", "Donations"}
        };
        for (String[] item : navItems) {
            sidebar.add(navButton(item[0], item[1]));
        }

        sidebar.add(Box.createVerticalGlue());
        sidebar.add(separator());

        // Admin footer
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 12));
        footer.setBackground(BG_SIDEBAR);
        footer.setMaximumSize(new Dimension(220, 60));
        JLabel av = new JLabel("A");
        av.setOpaque(true); av.setBackground(ACCENT_RED); av.setForeground(Color.WHITE);
        av.setFont(new Font("Segoe UI", Font.BOLD, 14));
        av.setPreferredSize(new Dimension(32, 32));
        av.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel adminLbl = new JLabel("<html><b style='color:#f0f4ff;font-size:12px'>Admin</b>" +
                                     "<br><span style='color:#4b5e7a;font-size:10px'>Administrator</span></html>");
        footer.add(av); footer.add(adminLbl);
        sidebar.add(footer);

        return sidebar;
    }

    private JButton navButton(String emoji, String label) {
        JButton btn = new JButton(emoji + "  " + label);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setForeground(TEXT_GREY);
        btn.setBackground(BG_SIDEBAR);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        btn.setMaximumSize(new Dimension(220, 44));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(BG_CARD);
                btn.setForeground(TEXT_WHITE);
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(BG_SIDEBAR);
                btn.setForeground(TEXT_GREY);
            }
        });

        btn.addActionListener(e -> showPanel(label));
        return btn;
    }

    private JSeparator separator() {
        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER);
        sep.setBackground(BORDER);
        sep.setMaximumSize(new Dimension(220, 1));
        return sep;
    }

    // ── Card panels ────────────────────────────────────────────────────────────
    private JPanel buildCards() {
        cardPanel.setBackground(BG_DARK);
        cardPanel.add(new DashboardPanel(this), "Dashboard");
        cardPanel.add(new DonorsPanel(this),    "Donors");
        cardPanel.add(new StockPanel(this),     "Stock");
        cardPanel.add(new RequestsPanel(this),  "Requests");
        cardPanel.add(new DonationsPanel(this), "Donations");
        return cardPanel;
    }

    public void showPanel(String name) {
        cardLayout.show(cardPanel, name);
    }

    // ── DB Check ───────────────────────────────────────────────────────────────
    private void testDBConnection() {
        try (Connection c = DBConnection.getConnection()) {
            // connected OK
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null,
                "Cannot connect to MySQL!\n\n" +
                "1. Make sure MySQL is running.\n" +
                "2. Open DBConnection.java and set DB_PASSWORD to your MySQL password.\n\n" +
                "Error: " + ex.getMessage(),
                "Database Connection Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    // ── Entry point ───────────────────────────────────────────────────────────
    public static void main(String[] args) {
        // Set system look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(MainFrame::new);
    }

    // ── Shared UI helpers (used by child panels) ──────────────────────────────
    public static JLabel sectionTitle(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lbl.setForeground(TEXT_WHITE);
        return lbl;
    }

    public static JLabel subTitle(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbl.setForeground(TEXT_GREY);
        return lbl;
    }

    public static JButton primaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(ACCENT_RED);
        btn.setForeground(Color.WHITE);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JButton secondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setBackground(new Color(31, 42, 64));
        btn.setForeground(TEXT_WHITE);
        btn.setOpaque(true);
        btn.setBorderPainted(true);
        btn.setBorder(BorderFactory.createLineBorder(BORDER, 1));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(8, 16, 8, 16)));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JPanel cardPanel(String title) {
        JPanel p = new JPanel();
        p.setBackground(BG_CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(20, 22, 20, 22)));
        return p;
    }

    public static JTextField styledField(String placeholder) {
        JTextField tf = new JTextField(20) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner()) {
                    g.setColor(new Color(75, 94, 122));
                    g.setFont(getFont().deriveFont(Font.ITALIC));
                    g.drawString(placeholder, 8, getHeight() / 2 + 5);
                }
            }
        };
        tf.setBackground(new Color(10, 14, 26));
        tf.setForeground(TEXT_WHITE);
        tf.setCaretColor(TEXT_WHITE);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(7, 10, 7, 10)));
        return tf;
    }

    public static JComboBox<String> styledCombo(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setBackground(new Color(10, 14, 26));
        cb.setForeground(TEXT_WHITE);
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return cb;
    }
}

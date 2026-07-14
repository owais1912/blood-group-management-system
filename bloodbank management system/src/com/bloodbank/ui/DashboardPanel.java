package com.bloodbank.ui;

import com.bloodbank.dao.BloodDonationDAO;
import com.bloodbank.dao.BloodRequestDAO;
import com.bloodbank.dao.BloodStockDAO;
import com.bloodbank.dao.DonorDAO;
import com.bloodbank.model.BloodStock;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class DashboardPanel extends JPanel {

    private final MainFrame frame;
    private final DonorDAO       donorDAO   = new DonorDAO();
    private final BloodStockDAO  stockDAO   = new BloodStockDAO();
    private final BloodRequestDAO reqDAO    = new BloodRequestDAO();
    private final BloodDonationDAO donDAO   = new BloodDonationDAO();

    // Stat labels
    private JLabel lblDonors, lblDonations, lblPending, lblTotalUnits;

    public DashboardPanel(MainFrame frame) {
        this.frame = frame;
        setBackground(MainFrame.BG_DARK);
        setLayout(new BorderLayout());
        build();
    }

    private void build() {
        // Top bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(17, 24, 39));
        topBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, MainFrame.BORDER),
            BorderFactory.createEmptyBorder(16, 28, 16, 28)));
        JPanel topLeft = new JPanel(new GridLayout(2, 1, 0, 2));
        topLeft.setOpaque(false);
        topLeft.add(MainFrame.sectionTitle("Dashboard"));
        topLeft.add(MainFrame.subTitle("Welcome back, Admin!"));
        JButton refresh = MainFrame.primaryButton("↻ Refresh");
        refresh.addActionListener(e -> refresh());
        topBar.add(topLeft, BorderLayout.WEST);
        topBar.add(refresh, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // Content
        JPanel content = new JPanel();
        content.setBackground(MainFrame.BG_DARK);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        // Stats row
        JPanel statsRow = new JPanel(new GridLayout(1, 4, 16, 0));
        statsRow.setOpaque(false);
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        lblDonors    = addStatCard(statsRow, "👥", "Total Donors",     "—", new Color(230, 57, 70));
        lblDonations = addStatCard(statsRow, "💉", "Total Donations",  "—", new Color(46, 204, 113));
        lblPending   = addStatCard(statsRow, "📋", "Pending Requests", "—", new Color(59, 130, 246));
        lblTotalUnits= addStatCard(statsRow, "🏦", "Units in Stock",   "—", new Color(244, 162, 97));
        content.add(statsRow);
        content.add(Box.createVerticalStrut(24));

        // Stock table
        JLabel stockTitle = new JLabel("Blood Stock Overview");
        stockTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        stockTitle.setForeground(MainFrame.TEXT_WHITE);
        stockTitle.setAlignmentX(LEFT_ALIGNMENT);
        content.add(stockTitle);
        content.add(Box.createVerticalStrut(12));

        JPanel stockPanel = buildStockPanel();
        stockPanel.setAlignmentX(LEFT_ALIGNMENT);
        content.add(stockPanel);

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBackground(MainFrame.BG_DARK);
        scroll.getViewport().setBackground(MainFrame.BG_DARK);
        scroll.setBorder(null);
        add(scroll, BorderLayout.CENTER);

        refresh();
    }

    private JLabel addStatCard(JPanel parent, String icon, String title, String value, Color accent) {
        JPanel card = new JPanel(new BorderLayout(12, 0));
        card.setBackground(MainFrame.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(MainFrame.BORDER, 1),
                BorderFactory.createEmptyBorder(16, 16, 16, 16))));

        JLabel iconLbl = new JLabel(icon);
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        iconLbl.setOpaque(true);
        iconLbl.setBackground(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 30));
        iconLbl.setPreferredSize(new Dimension(48, 48));
        iconLbl.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel valLbl = new JLabel(value);
        valLbl.setFont(new Font("Segoe UI", Font.BOLD, 26));
        valLbl.setForeground(MainFrame.TEXT_WHITE);

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        titleLbl.setForeground(MainFrame.TEXT_GREY);

        JPanel info = new JPanel(new GridLayout(2, 1));
        info.setOpaque(false);
        info.add(valLbl); info.add(titleLbl);

        card.add(iconLbl, BorderLayout.WEST);
        card.add(info, BorderLayout.CENTER);
        parent.add(card);
        return valLbl;
    }

    private JPanel buildStockPanel() {
        JPanel p = new JPanel(new GridLayout(0, 4, 12, 12));
        p.setBackground(MainFrame.BG_DARK);
        p.setName("stockContainer");
        return p;
    }

    private void refresh() {
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            int donors, donations, pending, totalUnits;
            List<BloodStock> stock;

            @Override protected Void doInBackground() throws Exception {
                donors    = donorDAO.count();
                donations = donDAO.countTotal();
                pending   = reqDAO.countPending();
                stock     = stockDAO.getAll();
                totalUnits = stock.stream().mapToInt(BloodStock::getUnitsAvailable).sum();
                return null;
            }

            @Override protected void done() {
                try {
                    get();
                    lblDonors.setText(String.valueOf(donors));
                    lblDonations.setText(String.valueOf(donations));
                    lblPending.setText(String.valueOf(pending));
                    lblTotalUnits.setText(String.valueOf(totalUnits));
                    refreshStockCards(stock);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(DashboardPanel.this,
                        "Error loading data:\n" + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void refreshStockCards(List<BloodStock> stock) {
        // Find the stockContainer panel
        JScrollPane scroll = (JScrollPane) getComponent(1);
        JPanel content = (JPanel) scroll.getViewport().getView();

        // Remove old stock panel and replace
        for (int i = content.getComponentCount() - 1; i >= 0; i--) {
            if ("stockContainer".equals(content.getComponent(i).getName())) {
                content.remove(i);
                break;
            }
        }

        JPanel stockGrid = new JPanel(new GridLayout(0, 4, 12, 12));
        stockGrid.setOpaque(false);
        stockGrid.setName("stockContainer");
        stockGrid.setAlignmentX(LEFT_ALIGNMENT);

        for (BloodStock s : stock) {
            JPanel card = new JPanel(new BorderLayout());
            card.setBackground(MainFrame.BG_CARD);
            card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(MainFrame.BORDER, 1),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));

            Color accent = s.getUnitsAvailable() >= 15 ? new Color(46, 204, 113)
                         : s.getUnitsAvailable() >= 6  ? new Color(244, 162, 97)
                         : new Color(230, 57, 70);

            JLabel grpLbl = new JLabel(s.getBloodGroupName(), SwingConstants.CENTER);
            grpLbl.setFont(new Font("Segoe UI", Font.BOLD, 24));
            grpLbl.setForeground(accent);

            JLabel unitLbl = new JLabel(s.getUnitsAvailable() + " units", SwingConstants.CENTER);
            unitLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            unitLbl.setForeground(MainFrame.TEXT_GREY);

            card.add(grpLbl, BorderLayout.CENTER);
            card.add(unitLbl, BorderLayout.SOUTH);
            stockGrid.add(card);
        }

        content.add(stockGrid);
        content.revalidate();
        content.repaint();
    }
}

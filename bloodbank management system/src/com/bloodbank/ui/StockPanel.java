package com.bloodbank.ui;

import com.bloodbank.dao.BloodStockDAO;
import com.bloodbank.model.BloodStock;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class StockPanel extends JPanel {

    private final BloodStockDAO dao = new BloodStockDAO();
    private JPanel cardsContainer;

    public StockPanel(MainFrame frame) {
        setBackground(MainFrame.BG_DARK);
        setLayout(new BorderLayout());

        // Top bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(17, 24, 39));
        topBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, MainFrame.BORDER),
            BorderFactory.createEmptyBorder(16, 28, 16, 28)));
        JPanel left = new JPanel(new GridLayout(2,1,0,2));
        left.setOpaque(false);
        left.add(MainFrame.sectionTitle("Blood Stock"));
        left.add(MainFrame.subTitle("Real-time inventory per blood group"));
        JButton refresh = MainFrame.primaryButton("↻ Refresh");
        refresh.addActionListener(e -> loadStock());
        topBar.add(left, BorderLayout.WEST);
        topBar.add(refresh, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // Cards grid
        cardsContainer = new JPanel(new GridLayout(2, 4, 16, 16));
        cardsContainer.setBackground(MainFrame.BG_DARK);
        cardsContainer.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JScrollPane sp = new JScrollPane(cardsContainer);
        sp.setBackground(MainFrame.BG_DARK);
        sp.getViewport().setBackground(MainFrame.BG_DARK);
        sp.setBorder(null);
        add(sp, BorderLayout.CENTER);

        loadStock();
    }

    private void loadStock() {
        SwingWorker<List<BloodStock>, Void> w = new SwingWorker<>() {
            protected List<BloodStock> doInBackground() throws Exception { return dao.getAll(); }
            protected void done() {
                try {
                    List<BloodStock> stock = get();
                    cardsContainer.removeAll();
                    for (BloodStock s : stock) cardsContainer.add(buildCard(s));
                    cardsContainer.revalidate();
                    cardsContainer.repaint();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(StockPanel.this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        w.execute();
    }

    private JPanel buildCard(BloodStock s) {
        Color accent = s.getUnitsAvailable() >= 15 ? new Color(46, 204, 113)
                     : s.getUnitsAvailable() >= 6  ? new Color(244, 162, 97)
                     : new Color(230, 57, 70);
        String statusText = s.getUnitsAvailable() >= 15 ? "Sufficient"
                          : s.getUnitsAvailable() >= 6  ? "Moderate" : "Critical";

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(MainFrame.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainFrame.BORDER, 1),
            BorderFactory.createEmptyBorder(20, 20, 16, 20)));

        JLabel groupLbl = new JLabel(s.getBloodGroupName(), SwingConstants.CENTER);
        groupLbl.setFont(new Font("Segoe UI", Font.BOLD, 32));
        groupLbl.setForeground(accent);
        groupLbl.setAlignmentX(CENTER_ALIGNMENT);

        JLabel unitsLbl = new JLabel(String.valueOf(s.getUnitsAvailable()), SwingConstants.CENTER);
        unitsLbl.setFont(new Font("Segoe UI", Font.BOLD, 42));
        unitsLbl.setForeground(MainFrame.TEXT_WHITE);
        unitsLbl.setAlignmentX(CENTER_ALIGNMENT);

        JLabel unitsTxt = new JLabel("units available", SwingConstants.CENTER);
        unitsTxt.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        unitsTxt.setForeground(MainFrame.TEXT_GREY);
        unitsTxt.setAlignmentX(CENTER_ALIGNMENT);

        JLabel statusLbl = new JLabel(statusText, SwingConstants.CENTER);
        statusLbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        statusLbl.setForeground(accent);
        statusLbl.setOpaque(true);
        statusLbl.setBackground(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 30));
        statusLbl.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
        statusLbl.setAlignmentX(CENTER_ALIGNMENT);

        JButton updateBtn = MainFrame.secondaryButton("✏️ Update Units");
        updateBtn.setAlignmentX(CENTER_ALIGNMENT);
        updateBtn.addActionListener(e -> showUpdateDialog(s));

        card.add(groupLbl);
        card.add(Box.createVerticalStrut(4));
        card.add(unitsLbl);
        card.add(unitsTxt);
        card.add(Box.createVerticalStrut(10));
        card.add(statusLbl);
        card.add(Box.createVerticalStrut(12));
        card.add(updateBtn);

        return card;
    }

    private void showUpdateDialog(BloodStock s) {
        String input = JOptionPane.showInputDialog(this,
            "Update units for blood group " + s.getBloodGroupName() + ":",
            String.valueOf(s.getUnitsAvailable()));
        if (input == null) return;
        try {
            int units = Integer.parseInt(input.trim());
            if (units < 0) throw new NumberFormatException();
            dao.updateUnits(s.getId(), units);
            loadStock();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid non-negative number.", "Invalid", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Update failed:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

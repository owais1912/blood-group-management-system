package com.bloodbank.ui;

import com.bloodbank.dao.BloodDonationDAO;
import com.bloodbank.dao.BloodStockDAO;
import com.bloodbank.dao.DonorDAO;
import com.bloodbank.model.BloodDonation;
import com.bloodbank.model.Donor;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.Date;
import java.util.List;

public class DonationsPanel extends JPanel {

    private final BloodDonationDAO dao      = new BloodDonationDAO();
    private final BloodStockDAO    stockDAO = new BloodStockDAO();
    private final DonorDAO         donorDAO = new DonorDAO();
    private final DefaultTableModel tableModel;

    private static final String[] BLOOD_GROUPS = {"A+","A-","B+","B-","O+","O-","AB+","AB-"};
    private static final int[]    BG_IDS        = {1,   2,   3,   4,   5,   6,   7,    8};

    public DonationsPanel(MainFrame frame) {
        setBackground(MainFrame.BG_DARK);
        setLayout(new BorderLayout());

        // Top bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(17, 24, 39));
        topBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,0,1,0,MainFrame.BORDER),
            BorderFactory.createEmptyBorder(16,28,16,28)));
        JPanel left = new JPanel(new GridLayout(2,1,0,2));
        left.setOpaque(false);
        left.add(MainFrame.sectionTitle("Donation Records"));
        left.add(MainFrame.subTitle("Log and track all blood donations"));
        JButton logBtn = MainFrame.primaryButton("💉 Log Donation");
        logBtn.addActionListener(e -> showDonationDialog());
        topBar.add(left, BorderLayout.WEST);
        topBar.add(logBtn, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // Table
        String[] cols = {"#","Donor Name","Blood Group","Units Donated","Donation Date","Recorded At"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(tableModel);
        styleTable(table);

        JScrollPane sp = new JScrollPane(table);
        sp.setBackground(MainFrame.BG_CARD);
        sp.getViewport().setBackground(MainFrame.BG_CARD);
        sp.setBorder(BorderFactory.createLineBorder(MainFrame.BORDER, 1));

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(MainFrame.BG_DARK);
        wrapper.setBorder(BorderFactory.createEmptyBorder(16, 24, 24, 24));
        wrapper.add(sp);
        add(wrapper, BorderLayout.CENTER);

        loadDonations();
    }

    private void loadDonations() {
        SwingWorker<List<BloodDonation>, Void> w = new SwingWorker<>() {
            protected List<BloodDonation> doInBackground() throws Exception { return dao.getAll(); }
            protected void done() {
                try {
                    List<BloodDonation> list = get();
                    tableModel.setRowCount(0);
                    int i = 1;
                    for (BloodDonation d : list) {
                        tableModel.addRow(new Object[]{
                            i++, d.getDonorName(), d.getBloodGroupName(),
                            d.getUnitsDonated(),
                            d.getDonationDate() == null ? "—" : d.getDonationDate().toString(),
                            d.getCreatedAt() == null ? "—" : d.getCreatedAt().toString().substring(0,10)
                        });
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(DonationsPanel.this, "Error: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        w.execute();
    }

    private void showDonationDialog() {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Log Blood Donation", true);
        dlg.setSize(440, 320);
        dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(MainFrame.BG_CARD);
        dlg.setLayout(new BorderLayout());

        // Load donors for dropdown
        List<Donor> donors;
        try { donors = donorDAO.getAll(); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this,"Cannot load donors:\n"+ex.getMessage()); return; }

        String[] donorNames = donors.stream()
            .map(d -> d.getName() + " (" + d.getBloodGroupName() + ")")
            .toArray(String[]::new);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(MainFrame.BG_CARD);
        form.setBorder(BorderFactory.createEmptyBorder(20,24,10,24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6,5,6,5); gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx=1;

        JComboBox<String> donorCombo = MainFrame.styledCombo(donorNames);
        JComboBox<String> bgCombo    = MainFrame.styledCombo(BLOOD_GROUPS);
        JTextField unitsField        = MainFrame.styledField("Units (e.g. 1)");
        unitsField.setText("1");
        JTextField dateField         = MainFrame.styledField("YYYY-MM-DD");
        dateField.setText(new Date(System.currentTimeMillis()).toString());

        // Auto-fill blood group when donor selected
        donorCombo.addActionListener(e -> {
            int idx = donorCombo.getSelectedIndex();
            if (idx >= 0 && idx < donors.size()) {
                int bgId = donors.get(idx).getBloodGroupId();
                for (int i = 0; i < BG_IDS.length; i++) {
                    if (BG_IDS[i] == bgId) { bgCombo.setSelectedIndex(i); break; }
                }
            }
        });
        if (donors.size() > 0) donorCombo.setSelectedIndex(0);

        Object[][] rows = {
            {"Donor *", donorCombo},{"Blood Group *", bgCombo},
            {"Units *", unitsField},{"Date *", dateField}
        };
        for (int i = 0; i < rows.length; i++) {
            gbc.gridx=0; gbc.gridy=i; gbc.weightx=0;
            JLabel lbl = new JLabel((String)rows[i][0]);
            lbl.setForeground(MainFrame.TEXT_GREY); lbl.setFont(new Font("Segoe UI",Font.PLAIN,13));
            form.add(lbl,gbc);
            gbc.gridx=1; gbc.weightx=1;
            form.add((Component)rows[i][1],gbc);
        }

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0));
        btnRow.setBackground(MainFrame.BG_CARD);
        btnRow.setBorder(BorderFactory.createEmptyBorder(0,24,16,24));
        JButton cancelBtn = MainFrame.secondaryButton("Cancel");
        JButton saveBtn   = MainFrame.primaryButton("Save Donation");

        cancelBtn.addActionListener(e -> dlg.dispose());
        saveBtn.addActionListener(e -> {
            try {
                int donorIdx = donorCombo.getSelectedIndex();
                Donor selectedDonor = donors.get(donorIdx);
                BloodDonation d = new BloodDonation();
                d.setDonorId(selectedDonor.getId());
                d.setBloodGroupId(BG_IDS[bgCombo.getSelectedIndex()]);
                d.setUnitsDonated(Integer.parseInt(unitsField.getText().trim()));
                d.setDonationDate(Date.valueOf(dateField.getText().trim()));
                dao.insert(d);
                // Update stock
                stockDAO.addUnits(d.getBloodGroupId(), d.getUnitsDonated());
                // Update donor last donation date
                selectedDonor.setLastDonationDate(d.getDonationDate());
                donorDAO.update(selectedDonor);
                JOptionPane.showMessageDialog(dlg,"Donation saved! Stock updated.","Success",JOptionPane.INFORMATION_MESSAGE);
                dlg.dispose();
                loadDonations();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg,"Error: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
            }
        });

        btnRow.add(cancelBtn); btnRow.add(saveBtn);
        dlg.add(form, BorderLayout.CENTER);
        dlg.add(btnRow, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void styleTable(JTable t) {
        t.setBackground(MainFrame.BG_CARD); t.setForeground(MainFrame.TEXT_WHITE);
        t.setFont(new Font("Segoe UI",Font.PLAIN,13)); t.setRowHeight(36);
        t.setGridColor(MainFrame.BORDER); t.setSelectionBackground(new Color(230,57,70,60));
        t.setSelectionForeground(MainFrame.TEXT_WHITE); t.setShowHorizontalLines(true);
        t.setShowVerticalLines(false); t.setFillsViewportHeight(true);
        JTableHeader h = t.getTableHeader();
        h.setBackground(new Color(10,14,26)); h.setForeground(MainFrame.TEXT_GREY);
        h.setFont(new Font("Segoe UI",Font.BOLD,12));
        h.setBorder(BorderFactory.createMatteBorder(0,0,2,0,MainFrame.BORDER));
    }
}

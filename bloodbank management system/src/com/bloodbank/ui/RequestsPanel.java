package com.bloodbank.ui;

import com.bloodbank.dao.BloodRequestDAO;
import com.bloodbank.dao.BloodStockDAO;
import com.bloodbank.model.BloodRequest;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.Date;
import java.util.List;

public class RequestsPanel extends JPanel {

    private final BloodRequestDAO dao      = new BloodRequestDAO();
    private final BloodStockDAO   stockDAO = new BloodStockDAO();
    private final DefaultTableModel tableModel;
    private final JTable table;
    private List<BloodRequest> currentRequests;

    private static final String[] BLOOD_GROUPS = {"A+","A-","B+","B-","O+","O-","AB+","AB-"};
    private static final int[]    BG_IDS        = {1,   2,   3,   4,   5,   6,   7,    8};

    public RequestsPanel(MainFrame frame) {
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
        left.add(MainFrame.sectionTitle("Blood Requests"));
        left.add(MainFrame.subTitle("Manage patient blood requests"));
        JButton addBtn = MainFrame.primaryButton("➕ New Request");
        addBtn.addActionListener(e -> showRequestDialog());
        topBar.add(left, BorderLayout.WEST);
        topBar.add(addBtn, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // Filter bar
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        filterBar.setBackground(MainFrame.BG_DARK);
        filterBar.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 24));
        String[] filters = {"All","Pending","Approved","Rejected"};
        for (String f : filters) {
            JButton fb = MainFrame.secondaryButton(f);
            fb.addActionListener(e -> loadRequests(f.equals("All") ? "" : f));
            filterBar.add(fb);
        }
        add(filterBar, BorderLayout.NORTH); // replaced below

        // Table
        String[] cols = {"#","Patient","Blood Group","Units","Hospital","Contact","Date","Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        styleTable(table);
        // Custom status renderer
        table.getColumnModel().getColumn(7).setCellRenderer(new StatusRenderer());

        JScrollPane sp = new JScrollPane(table);
        sp.setBackground(MainFrame.BG_CARD);
        sp.getViewport().setBackground(MainFrame.BG_CARD);
        sp.setBorder(BorderFactory.createLineBorder(MainFrame.BORDER, 1));

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(MainFrame.BG_DARK);
        center.setBorder(BorderFactory.createEmptyBorder(8, 24, 8, 24));
        center.add(filterBar, BorderLayout.NORTH);
        center.add(sp, BorderLayout.CENTER);

        // Action row
        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        actionBar.setBackground(MainFrame.BG_DARK);
        JButton approveBtn = new JButton("✅ Approve");
        approveBtn.setBackground(new Color(46,204,113,40));
        approveBtn.setForeground(new Color(46,204,113));
        approveBtn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(46,204,113,80),1),
            BorderFactory.createEmptyBorder(7,14,7,14)));
        approveBtn.setFocusPainted(false); approveBtn.setOpaque(true);
        approveBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JButton rejectBtn = new JButton("❌ Reject");
        rejectBtn.setBackground(new Color(230,57,70,40));
        rejectBtn.setForeground(new Color(230,57,70));
        rejectBtn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230,57,70,80),1),
            BorderFactory.createEmptyBorder(7,14,7,14)));
        rejectBtn.setFocusPainted(false); rejectBtn.setOpaque(true);
        rejectBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        approveBtn.addActionListener(e -> updateStatus("Approved"));
        rejectBtn.addActionListener(e  -> updateStatus("Rejected"));
        actionBar.add(approveBtn); actionBar.add(rejectBtn);
        center.add(actionBar, BorderLayout.SOUTH);

        add(center, BorderLayout.CENTER);
        loadRequests("");
    }

    private void loadRequests(String status) {
        SwingWorker<List<BloodRequest>, Void> w = new SwingWorker<>() {
            protected List<BloodRequest> doInBackground() throws Exception {
                return status.isEmpty() ? dao.getAll() : dao.getByStatus(status);
            }
            protected void done() {
                try {
                    currentRequests = get();
                    tableModel.setRowCount(0);
                    int i = 1;
                    for (BloodRequest r : currentRequests) {
                        tableModel.addRow(new Object[]{
                            i++, r.getPatientName(), r.getBloodGroupName(),
                            r.getUnitsRequired(), r.getHospitalName(),
                            r.getContactNumber(),
                            r.getRequestDate() == null ? "—" : r.getRequestDate().toString(),
                            r.getStatus()
                        });
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(RequestsPanel.this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        w.execute();
    }

    private void showRequestDialog() {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "New Blood Request", true);
        dlg.setSize(460, 360);
        dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(MainFrame.BG_CARD);
        dlg.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(MainFrame.BG_CARD);
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 10, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5); gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1;

        JTextField patientField  = MainFrame.styledField("Patient Name");
        JTextField unitsField    = MainFrame.styledField("Units Required");
        JTextField hospitalField = MainFrame.styledField("Hospital Name");
        JTextField contactField  = MainFrame.styledField("Contact Number");
        JTextField dateField     = MainFrame.styledField("YYYY-MM-DD (today)");
        dateField.setText(new Date(System.currentTimeMillis()).toString());
        JComboBox<String> bgCombo = MainFrame.styledCombo(BLOOD_GROUPS);

        Object[][] rows = {
            {"Patient Name *", patientField},{"Blood Group *", bgCombo},
            {"Units *", unitsField},{"Hospital *", hospitalField},
            {"Contact *", contactField},{"Date *", dateField}
        };
        for (int i = 0; i < rows.length; i++) {
            gbc.gridx=0; gbc.gridy=i; gbc.weightx=0;
            JLabel lbl = new JLabel((String)rows[i][0]);
            lbl.setForeground(MainFrame.TEXT_GREY);
            lbl.setFont(new Font("Segoe UI",Font.PLAIN,13));
            form.add(lbl,gbc);
            gbc.gridx=1; gbc.weightx=1;
            form.add((Component)rows[i][1],gbc);
        }

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0));
        btnRow.setBackground(MainFrame.BG_CARD);
        btnRow.setBorder(BorderFactory.createEmptyBorder(0,24,16,24));
        JButton cancelBtn = MainFrame.secondaryButton("Cancel");
        JButton saveBtn   = MainFrame.primaryButton("Submit Request");
        cancelBtn.addActionListener(e -> dlg.dispose());
        saveBtn.addActionListener(e -> {
            try {
                BloodRequest r = new BloodRequest();
                r.setPatientName(patientField.getText().trim());
                r.setBloodGroupId(BG_IDS[bgCombo.getSelectedIndex()]);
                r.setUnitsRequired(Integer.parseInt(unitsField.getText().trim()));
                r.setHospitalName(hospitalField.getText().trim());
                r.setContactNumber(contactField.getText().trim());
                r.setRequestDate(Date.valueOf(dateField.getText().trim()));
                dao.insert(r);
                dlg.dispose();
                loadRequests("");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg,"Error: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
            }
        });
        btnRow.add(cancelBtn); btnRow.add(saveBtn);
        dlg.add(form, BorderLayout.CENTER);
        dlg.add(btnRow, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void updateStatus(String status) {
        int row = table.getSelectedRow();
        if (row < 0 || currentRequests == null) { JOptionPane.showMessageDialog(this,"Select a request first."); return; }
        BloodRequest r = currentRequests.get(row);
        if (!"Pending".equals(r.getStatus())) { JOptionPane.showMessageDialog(this,"Only Pending requests can be updated."); return; }
        try {
            if ("Approved".equals(status)) {
                boolean ok = stockDAO.subtractUnits(r.getBloodGroupId(), r.getUnitsRequired());
                if (!ok) { JOptionPane.showMessageDialog(this,"Insufficient blood stock to approve this request!","Warning",JOptionPane.WARNING_MESSAGE); return; }
            }
            dao.updateStatus(r.getId(), status);
            loadRequests("");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,"Error: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
        }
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

    // Custom renderer for Status column
    static class StatusRenderer extends DefaultTableCellRenderer {
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(t,v,sel,foc,r,c);
            String s = v == null ? "" : v.toString();
            lbl.setHorizontalAlignment(CENTER);
            lbl.setOpaque(true);
            if ("Approved".equals(s)) { lbl.setForeground(new Color(46,204,113)); lbl.setBackground(new Color(46,204,113,30)); }
            else if ("Rejected".equals(s)) { lbl.setForeground(new Color(230,57,70)); lbl.setBackground(new Color(230,57,70,30)); }
            else { lbl.setForeground(new Color(244,162,97)); lbl.setBackground(new Color(244,162,97,30)); }
            return lbl;
        }
    }
}

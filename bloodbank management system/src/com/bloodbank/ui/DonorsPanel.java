package com.bloodbank.ui;

import com.bloodbank.dao.DonorDAO;
import com.bloodbank.model.Donor;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.Date;
import java.util.List;

public class DonorsPanel extends JPanel {

    private final DonorDAO dao = new DonorDAO();
    private final DefaultTableModel tableModel;
    private final JTable table;
    private List<Donor> currentDonors;

    private static final String[] BLOOD_GROUPS = {"A+","A-","B+","B-","O+","O-","AB+","AB-"};
    private static final int[]    BG_IDS        = {1,   2,   3,   4,   5,   6,   7,    8};

    public DonorsPanel(MainFrame frame) {
        setBackground(MainFrame.BG_DARK);
        setLayout(new BorderLayout());

        // ── Top bar ──
        JPanel topBar = buildTopBar();
        add(topBar, BorderLayout.NORTH);

        // ── Table ──
        String[] cols = {"#","Name","Age","Gender","Blood Group","Phone","Email","Last Donation"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        styleTable(table);

        JScrollPane sp = new JScrollPane(table);
        sp.setBackground(MainFrame.BG_CARD);
        sp.getViewport().setBackground(MainFrame.BG_CARD);
        sp.setBorder(BorderFactory.createLineBorder(MainFrame.BORDER, 1));

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(MainFrame.BG_DARK);
        wrapper.setBorder(BorderFactory.createEmptyBorder(0, 24, 24, 24));
        wrapper.add(sp);
        add(wrapper, BorderLayout.CENTER);

        // ── Action buttons row ──
        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        actionBar.setBackground(MainFrame.BG_DARK);
        actionBar.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 24));

        JButton editBtn = MainFrame.secondaryButton("✏️ Edit Selected");
        JButton delBtn  = MainFrame.secondaryButton("🗑️ Delete Selected");

        editBtn.addActionListener(e -> editSelected());
        delBtn.addActionListener(e  -> deleteSelected());

        actionBar.add(editBtn); actionBar.add(delBtn);
        add(actionBar, BorderLayout.SOUTH);

        loadDonors("");
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(17, 24, 39));
        bar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, MainFrame.BORDER),
            BorderFactory.createEmptyBorder(16, 28, 16, 28)));

        JPanel left = new JPanel(new GridLayout(2, 1, 0, 2));
        left.setOpaque(false);
        left.add(MainFrame.sectionTitle("Donor Management"));
        left.add(MainFrame.subTitle("Register and manage blood donors"));
        bar.add(left, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        JTextField searchField = MainFrame.styledField("Search by name or blood group...");
        searchField.setPreferredSize(new Dimension(260, 34));
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { loadDonors(searchField.getText()); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { loadDonors(searchField.getText()); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { loadDonors(searchField.getText()); }
        });

        JButton addBtn = MainFrame.primaryButton("➕ Add Donor");
        addBtn.addActionListener(e -> showDonorDialog(null));

        right.add(searchField); right.add(addBtn);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private void loadDonors(String query) {
        SwingWorker<List<Donor>, Void> w = new SwingWorker<>() {
            protected List<Donor> doInBackground() throws Exception {
                return query.isBlank() ? dao.getAll() : dao.search(query.trim());
            }
            protected void done() {
                try {
                    currentDonors = get();
                    tableModel.setRowCount(0);
                    int i = 1;
                    for (Donor d : currentDonors) {
                        tableModel.addRow(new Object[]{
                            i++, d.getName(), d.getAge(), d.getGender(),
                            d.getBloodGroupName(), d.getPhone(),
                            d.getEmail() == null ? "—" : d.getEmail(),
                            d.getLastDonationDate() == null ? "—" : d.getLastDonationDate().toString()
                        });
                    }
                } catch (Exception ex) {
                    showError("Failed to load donors:\n" + ex.getMessage());
                }
            }
        };
        w.execute();
    }

    private void showDonorDialog(Donor existing) {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            existing == null ? "Add New Donor" : "Edit Donor", true);
        dlg.setSize(500, 460);
        dlg.setLocationRelativeTo(this);
        dlg.getContentPane().setBackground(MainFrame.BG_CARD);
        dlg.setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(MainFrame.BG_CARD);
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 10, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        JTextField nameField   = MainFrame.styledField("Full Name");
        JTextField ageField    = MainFrame.styledField("Age (18-65)");
        JTextField phoneField  = MainFrame.styledField("Phone");
        JTextField emailField  = MainFrame.styledField("Email");
        JTextField addrField   = MainFrame.styledField("Address");
        JTextField dateField   = MainFrame.styledField("YYYY-MM-DD");

        JComboBox<String> genderCombo = MainFrame.styledCombo(new String[]{"Male","Female","Other"});
        JComboBox<String> bgCombo     = MainFrame.styledCombo(BLOOD_GROUPS);

        if (existing != null) {
            nameField.setText(existing.getName());
            ageField.setText(String.valueOf(existing.getAge()));
            phoneField.setText(existing.getPhone());
            emailField.setText(existing.getEmail() == null ? "" : existing.getEmail());
            addrField.setText(existing.getAddress() == null ? "" : existing.getAddress());
            dateField.setText(existing.getLastDonationDate() == null ? "" : existing.getLastDonationDate().toString());
            genderCombo.setSelectedItem(existing.getGender());
            for (int i = 0; i < BG_IDS.length; i++) {
                if (BG_IDS[i] == existing.getBloodGroupId()) { bgCombo.setSelectedIndex(i); break; }
            }
        }

        String[][] rows = {
            {"Full Name *",""},{"Age *",""},{"Gender *",""},{"Blood Group *",""},
            {"Phone *",""},{"Email",""},{"Address",""},{"Last Donation Date",""}
        };
        Component[] fields = {nameField,ageField,genderCombo,bgCombo,phoneField,emailField,addrField,dateField};

        for (int i = 0; i < fields.length; i++) {
            gbc.gridx = 0; gbc.gridy = i; gbc.weightx = 0;
            JLabel lbl = new JLabel(rows[i][0]);
            lbl.setForeground(MainFrame.TEXT_GREY);
            lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            form.add(lbl, gbc);
            gbc.gridx = 1; gbc.weightx = 1;
            form.add(fields[i], gbc);
        }

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnRow.setBackground(MainFrame.BG_CARD);
        btnRow.setBorder(BorderFactory.createEmptyBorder(0, 24, 16, 24));

        JButton cancelBtn = MainFrame.secondaryButton("Cancel");
        JButton saveBtn   = MainFrame.primaryButton(existing == null ? "Save Donor" : "Update Donor");

        cancelBtn.addActionListener(e -> dlg.dispose());
        saveBtn.addActionListener(e -> {
            try {
                String name  = nameField.getText().trim();
                String ageStr = ageField.getText().trim();
                String phone = phoneField.getText().trim();
                if (name.isEmpty() || ageStr.isEmpty() || phone.isEmpty()) {
                    JOptionPane.showMessageDialog(dlg, "Please fill all required fields (*)", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                int age = Integer.parseInt(ageStr);
                Donor d = existing == null ? new Donor() : existing;
                d.setName(name);
                d.setAge(age);
                d.setGender((String) genderCombo.getSelectedItem());
                d.setBloodGroupId(BG_IDS[bgCombo.getSelectedIndex()]);
                d.setPhone(phone);
                d.setEmail(emailField.getText().trim());
                d.setAddress(addrField.getText().trim());
                String ds = dateField.getText().trim();
                d.setLastDonationDate(ds.isEmpty() ? null : Date.valueOf(ds));

                if (existing == null) dao.insert(d); else dao.update(d);
                dlg.dispose();
                loadDonors("");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dlg, "Age must be a number.", "Validation", JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                showError("Save failed:\n" + ex.getMessage());
            }
        });

        btnRow.add(cancelBtn); btnRow.add(saveBtn);
        dlg.add(form, BorderLayout.CENTER);
        dlg.add(btnRow, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || currentDonors == null) { JOptionPane.showMessageDialog(this,"Select a donor first."); return; }
        showDonorDialog(currentDonors.get(row));
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || currentDonors == null) { JOptionPane.showMessageDialog(this,"Select a donor first."); return; }
        Donor d = currentDonors.get(row);
        int choice = JOptionPane.showConfirmDialog(this,
            "Delete donor \"" + d.getName() + "\"?\nThis cannot be undone.",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            try { dao.delete(d.getId()); loadDonors(""); }
            catch (Exception ex) { showError("Delete failed:\n" + ex.getMessage()); }
        }
    }

    private void styleTable(JTable t) {
        t.setBackground(MainFrame.BG_CARD);
        t.setForeground(MainFrame.TEXT_WHITE);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setRowHeight(36);
        t.setGridColor(MainFrame.BORDER);
        t.setSelectionBackground(new Color(230, 57, 70, 60));
        t.setSelectionForeground(MainFrame.TEXT_WHITE);
        t.setShowHorizontalLines(true);
        t.setShowVerticalLines(false);
        t.setFillsViewportHeight(true);
        JTableHeader header = t.getTableHeader();
        header.setBackground(new Color(10, 14, 26));
        header.setForeground(MainFrame.TEXT_GREY);
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, MainFrame.BORDER));
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}

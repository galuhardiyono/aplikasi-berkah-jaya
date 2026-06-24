package com.berkahjaya.ui;

import com.berkahjaya.koneksi.Koneksi;
import com.formdev.flatlaf.FlatClientProperties;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

@SuppressWarnings("serial")
public class PanelDataCustomer extends JPanel {
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtSearch;

    public PanelDataCustomer() {
        setLayout(new MigLayout("wrap, fill, insets 25", "[grow]", "[][][][grow]"));
        setOpaque(false);
        initComponents();
        loadData();
    }

    private void initComponents() {
        JLabel lblTitle = new JLabel("Kelola Data Customer");
        lblTitle.putClientProperty(FlatClientProperties.STYLE, "font: bold +14;");
        JLabel lblSubtitle = new JLabel("Tambah, edit, dan hapus data pelanggan");
        lblSubtitle.putClientProperty(FlatClientProperties.STYLE, "foreground: $Label.disabledForeground;");
        add(lblTitle, "split 2");
        add(lblSubtitle, "gapleft 15, wrap, gapbottom 15");

        // Search + Buttons
        JPanel actionPanel = new JPanel(new MigLayout("insets 0", "[][grow, fill]push[][][]"));
        actionPanel.setOpaque(false);

        JLabel lblSearch = new JLabel("🔍");
        lblSearch.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        txtSearch = new JTextField();
        txtSearch.putClientProperty(FlatClientProperties.STYLE, "arc: 8; margin: 6, 10, 6, 10;");
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Cari customer...");
        txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { searchData(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { searchData(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { searchData(); }
        });

        JButton btnTambah = createButton("+ Tambah", "@accentColor");
        JButton btnEdit = createButton("✏ Edit", "#f39c12");
        JButton btnHapus = createButton("🗑 Hapus", "#e74c3c");

        actionPanel.add(lblSearch);
        actionPanel.add(txtSearch);
        actionPanel.add(btnTambah);
        actionPanel.add(btnEdit);
        actionPanel.add(btnHapus);

        JPanel cardPanel = new JPanel(new MigLayout("wrap, fill, insets 20", "[grow]", "[][grow]"));
        cardPanel.putClientProperty(FlatClientProperties.STYLE, "arc: 16; background: $Panel.background;");
        cardPanel.add(actionPanel, "growx, gapbottom 15");

        // Table
        String[] columns = {"ID Customer", "Nama Customer", "Alamat", "Telepon"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.putClientProperty(FlatClientProperties.STYLE,
                "rowHeight: 30; showHorizontalLines: true; showVerticalLines: false; intercellSpacing: 0, 0;");
        table.getTableHeader().putClientProperty(FlatClientProperties.STYLE,
                "font: bold; background: $Table.altRowBackground; height: 32;");

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.putClientProperty(FlatClientProperties.STYLE, "border: null; arc: 10;");
        cardPanel.add(scrollPane, "grow, pushy");
        
        add(cardPanel, "grow, pushy");

        // Events
        btnTambah.addActionListener(e -> showFormDialog(null));
        btnEdit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Pilih baris yang ingin diedit!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }
            showFormDialog(tableModel.getValueAt(row, 0).toString());
        });
        btnHapus.addActionListener(e -> hapusData());
    }

    private void showFormDialog(String editId) {
        boolean isEdit = editId != null;
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                isEdit ? "Edit Customer" : "Tambah Customer Baru", true);
        dialog.setSize(420, 340);
        dialog.setLocationRelativeTo(this);

        JPanel form = new JPanel(new MigLayout("wrap 2, fillx, insets 25", "[right][grow, fill]"));

        JTextField txtId = new JTextField(15);
        JTextField txtNama = new JTextField(15);
        JTextField txtAlamat = new JTextField(15);
        JTextField txtTelp = new JTextField(15);

        txtId.putClientProperty(FlatClientProperties.STYLE, "arc: 8; margin: 6, 8, 6, 8;");
        txtNama.putClientProperty(FlatClientProperties.STYLE, "arc: 8; margin: 6, 8, 6, 8;");
        txtAlamat.putClientProperty(FlatClientProperties.STYLE, "arc: 8; margin: 6, 8, 6, 8;");
        txtTelp.putClientProperty(FlatClientProperties.STYLE, "arc: 8; margin: 6, 8, 6, 8;");

        form.add(new JLabel("ID Customer:"));
        form.add(txtId);
        form.add(new JLabel("Nama:"));
        form.add(txtNama);
        form.add(new JLabel("Alamat:"));
        form.add(txtAlamat);
        form.add(new JLabel("Telepon:"));
        form.add(txtTelp);

        JButton btnSave = createButton(isEdit ? "Update" : "Simpan", "@accentColor");
        JButton btnCancel = createButton("Batal", "#6b7280");
        JPanel btnPanel = new JPanel(new MigLayout("insets 0", "push[][]"));
        btnPanel.add(btnCancel);
        btnPanel.add(btnSave);
        form.add(btnPanel, "span 2, growx, gaptop 15");

        if (isEdit) {
            txtId.setEditable(false);
            try (Connection conn = Koneksi.getKoneksi()) {
                PreparedStatement pst = conn.prepareStatement("SELECT * FROM tb_customer WHERE id_customer = ?");
                pst.setString(1, editId);
                ResultSet rs = pst.executeQuery();
                if (rs.next()) {
                    txtId.setText(rs.getString("id_customer"));
                    txtNama.setText(rs.getString("nama_customer"));
                    txtAlamat.setText(rs.getString("alamat"));
                    txtTelp.setText(rs.getString("telepon"));
                }
            } catch (Exception ex) { ex.printStackTrace(); }
        }

        btnCancel.addActionListener(e -> dialog.dispose());
        btnSave.addActionListener(e -> {
            if (txtId.getText().trim().isEmpty() || txtNama.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "ID dan Nama harus diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try (Connection conn = Koneksi.getKoneksi()) {
                if (isEdit) {
                    PreparedStatement pst = conn.prepareStatement(
                            "UPDATE tb_customer SET nama_customer=?, alamat=?, telepon=? WHERE id_customer=?");
                    pst.setString(1, txtNama.getText().trim());
                    pst.setString(2, txtAlamat.getText().trim());
                    pst.setString(3, txtTelp.getText().trim());
                    pst.setString(4, editId);
                    pst.executeUpdate();
                    JOptionPane.showMessageDialog(dialog, "Data customer berhasil diupdate!");
                } else {
                    PreparedStatement pst = conn.prepareStatement(
                            "INSERT INTO tb_customer (id_customer, nama_customer, alamat, telepon) VALUES (?,?,?,?)");
                    pst.setString(1, txtId.getText().trim());
                    pst.setString(2, txtNama.getText().trim());
                    pst.setString(3, txtAlamat.getText().trim());
                    pst.setString(4, txtTelp.getText().trim());
                    pst.executeUpdate();
                    JOptionPane.showMessageDialog(dialog, "Data customer berhasil ditambahkan!");
                }
                dialog.dispose();
                loadData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        dialog.setContentPane(form);
        dialog.setVisible(true);
    }

    private void hapusData() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris yang ingin dihapus!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String id = tableModel.getValueAt(row, 0).toString();
        int confirm = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus customer \"" + tableModel.getValueAt(row, 1) + "\"?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = Koneksi.getKoneksi()) {
                PreparedStatement pst = conn.prepareStatement("DELETE FROM tb_customer WHERE id_customer = ?");
                pst.setString(1, id);
                pst.executeUpdate();
                JOptionPane.showMessageDialog(this, "Data customer berhasil dihapus!");
                loadData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal menghapus: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void searchData() {
        String keyword = txtSearch.getText().trim().toLowerCase();
        tableModel.setRowCount(0);
        try (Connection conn = Koneksi.getKoneksi()) {
            String sql = "SELECT * FROM tb_customer WHERE LOWER(id_customer) LIKE ? OR LOWER(nama_customer) LIKE ? OR LOWER(alamat) LIKE ? OR LOWER(telepon) LIKE ?";
            PreparedStatement pst = conn.prepareStatement(sql);
            String like = "%" + keyword + "%";
            pst.setString(1, like); pst.setString(2, like); pst.setString(3, like); pst.setString(4, like);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getString("id_customer"), rs.getString("nama_customer"),
                    rs.getString("alamat"), rs.getString("telepon")
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private JButton createButton(String text, String colorHex) {
        JButton btn = new JButton(text);
        btn.putClientProperty(FlatClientProperties.STYLE,
                "font: bold; background: " + colorHex + "; foreground: #ffffff; arc: 999; borderWidth: 0; margin: 8, 15, 8, 15;");
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void loadData() {
        tableModel.setRowCount(0);
        try (Connection conn = Koneksi.getKoneksi();
             Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery("SELECT * FROM tb_customer ORDER BY id_customer");
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getString("id_customer"), rs.getString("nama_customer"),
                    rs.getString("alamat"), rs.getString("telepon")
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
}

package com.berkahjaya.ui;

import com.berkahjaya.koneksi.Koneksi;
import com.formdev.flatlaf.FlatClientProperties;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

@SuppressWarnings("serial")
public class PanelDataUser extends JPanel {
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtSearch;

    public PanelDataUser() {
        setLayout(new MigLayout("wrap, fill, insets 25", "[grow]", "[][][][grow]"));
        setOpaque(false);
        initComponents();
        loadData();
    }

    private void initComponents() {
        JLabel lblTitle = new JLabel("Kelola Data User");
        lblTitle.putClientProperty(FlatClientProperties.STYLE, "font: bold +14;");
        JLabel lblSubtitle = new JLabel("Tambah, edit, dan hapus akun pengguna sistem");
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
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Cari user...");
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
        String[] columns = {"ID User", "Username", "Nama Lengkap", "Level / Role"};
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
        btnTambah.addActionListener(e -> showFormDialog(-1));
        btnEdit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Pilih baris yang ingin diedit!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int userId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
            showFormDialog(userId);
        });
        btnHapus.addActionListener(e -> hapusData());
    }

    private void showFormDialog(int editId) {
        boolean isEdit = editId > 0;
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                isEdit ? "Edit User" : "Tambah User Baru", true);
        dialog.setSize(420, 380);
        dialog.setLocationRelativeTo(this);

        JPanel form = new JPanel(new MigLayout("wrap 2, fillx, insets 25", "[right][grow, fill]"));

        JTextField txtUsername = new JTextField(15);
        JPasswordField txtPassword = new JPasswordField(15);
        JTextField txtNama = new JTextField(15);
        JComboBox<String> cmbLevel = new JComboBox<>(new String[]{"admin", "kasir"});

        txtUsername.putClientProperty(FlatClientProperties.STYLE, "arc: 8; margin: 6, 8, 6, 8;");
        txtPassword.putClientProperty(FlatClientProperties.STYLE, "arc: 8; margin: 6, 8, 6, 8;");
        txtNama.putClientProperty(FlatClientProperties.STYLE, "arc: 8; margin: 6, 8, 6, 8;");

        form.add(new JLabel("Username:"));
        form.add(txtUsername);
        form.add(new JLabel("Password:"));
        form.add(txtPassword);
        form.add(new JLabel("Nama Lengkap:"));
        form.add(txtNama);
        form.add(new JLabel("Level / Role:"));
        form.add(cmbLevel);

        if (isEdit) {
            JLabel lblInfo = new JLabel("(Kosongkan password jika tidak ingin mengubah)");
            lblInfo.putClientProperty(FlatClientProperties.STYLE, "foreground: $Label.disabledForeground; font: -2;");
            form.add(new JLabel(""));
            form.add(lblInfo);
        }

        JButton btnSave = createButton(isEdit ? "Update" : "Simpan", "@accentColor");
        JButton btnCancel = createButton("Batal", "#6b7280");
        JPanel btnPanel = new JPanel(new MigLayout("insets 0", "push[][]"));
        btnPanel.add(btnCancel);
        btnPanel.add(btnSave);
        form.add(btnPanel, "span 2, growx, gaptop 15");

        if (isEdit) {
            try (Connection conn = Koneksi.getKoneksi()) {
                PreparedStatement pst = conn.prepareStatement("SELECT * FROM tb_user WHERE id_user = ?");
                pst.setInt(1, editId);
                ResultSet rs = pst.executeQuery();
                if (rs.next()) {
                    txtUsername.setText(rs.getString("username"));
                    txtNama.setText(rs.getString("nama_lengkap"));
                    cmbLevel.setSelectedItem(rs.getString("level"));
                }
            } catch (Exception ex) { ex.printStackTrace(); }
        }

        btnCancel.addActionListener(e -> dialog.dispose());
        btnSave.addActionListener(e -> {
            if (txtUsername.getText().trim().isEmpty() || txtNama.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Username dan Nama harus diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!isEdit && new String(txtPassword.getPassword()).trim().isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Password harus diisi untuk user baru!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try (Connection conn = Koneksi.getKoneksi()) {
                if (isEdit) {
                    String pass = new String(txtPassword.getPassword()).trim();
                    if (pass.isEmpty()) {
                        PreparedStatement pst = conn.prepareStatement(
                                "UPDATE tb_user SET username=?, nama_lengkap=?, level=? WHERE id_user=?");
                        pst.setString(1, txtUsername.getText().trim());
                        pst.setString(2, txtNama.getText().trim());
                        pst.setString(3, cmbLevel.getSelectedItem().toString());
                        pst.setInt(4, editId);
                        pst.executeUpdate();
                    } else {
                        PreparedStatement pst = conn.prepareStatement(
                                "UPDATE tb_user SET username=?, password=?, nama_lengkap=?, level=? WHERE id_user=?");
                        pst.setString(1, txtUsername.getText().trim());
                        pst.setString(2, pass);
                        pst.setString(3, txtNama.getText().trim());
                        pst.setString(4, cmbLevel.getSelectedItem().toString());
                        pst.setInt(5, editId);
                        pst.executeUpdate();
                    }
                    JOptionPane.showMessageDialog(dialog, "Data user berhasil diupdate!");
                } else {
                    PreparedStatement pst = conn.prepareStatement(
                            "INSERT INTO tb_user (username, password, nama_lengkap, level) VALUES (?,?,?,?)");
                    pst.setString(1, txtUsername.getText().trim());
                    pst.setString(2, new String(txtPassword.getPassword()).trim());
                    pst.setString(3, txtNama.getText().trim());
                    pst.setString(4, cmbLevel.getSelectedItem().toString());
                    pst.executeUpdate();
                    JOptionPane.showMessageDialog(dialog, "Data user berhasil ditambahkan!");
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
        int userId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        int currentUserId = com.berkahjaya.util.UserSession.getInstance().getUserId();
        if (userId == currentUserId) {
            JOptionPane.showMessageDialog(this, "Tidak bisa menghapus akun yang sedang login!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus user \"" + tableModel.getValueAt(row, 2) + "\"?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = Koneksi.getKoneksi()) {
                PreparedStatement pst = conn.prepareStatement("DELETE FROM tb_user WHERE id_user = ?");
                pst.setInt(1, userId);
                pst.executeUpdate();
                JOptionPane.showMessageDialog(this, "Data user berhasil dihapus!");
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
            String sql = "SELECT id_user, username, nama_lengkap, level FROM tb_user " +
                         "WHERE LOWER(username) LIKE ? OR LOWER(nama_lengkap) LIKE ? OR LOWER(level) LIKE ?";
            PreparedStatement pst = conn.prepareStatement(sql);
            String like = "%" + keyword + "%";
            pst.setString(1, like); pst.setString(2, like); pst.setString(3, like);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("id_user"), rs.getString("username"),
                    rs.getString("nama_lengkap"), rs.getString("level").toUpperCase()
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
            ResultSet rs = stmt.executeQuery("SELECT id_user, username, nama_lengkap, level FROM tb_user ORDER BY id_user");
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("id_user"), rs.getString("username"),
                    rs.getString("nama_lengkap"), rs.getString("level").toUpperCase()
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
}

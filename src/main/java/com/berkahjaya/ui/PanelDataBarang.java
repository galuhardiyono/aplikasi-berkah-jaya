package com.berkahjaya.ui;

import com.berkahjaya.koneksi.Koneksi;
import com.formdev.flatlaf.FlatClientProperties;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.text.NumberFormat;
import java.util.Locale;

@SuppressWarnings("serial")
public class PanelDataBarang extends JPanel {
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtSearch;

    public PanelDataBarang() {
        setLayout(new MigLayout("wrap, fill, insets 25", "[grow]", "[][][][grow]"));
        setOpaque(false);
        initComponents();
        loadData();
    }

    private void initComponents() {
        // Header
        JLabel lblTitle = new JLabel("Kelola Data Barang");
        lblTitle.putClientProperty(FlatClientProperties.STYLE, "font: bold +14;");
        JLabel lblSubtitle = new JLabel("Tambah, edit, dan hapus data barang toko");
        lblSubtitle.putClientProperty(FlatClientProperties.STYLE, "foreground: $Label.disabledForeground;");
        add(lblTitle, "split 2");
        add(lblSubtitle, "gapleft 15, wrap, gapbottom 15");

        // Search + Action Buttons
        JPanel actionPanel = new JPanel(new MigLayout("insets 0", "[][grow, fill]push[][][]"));
        actionPanel.setOpaque(false);

        JLabel lblSearch = new JLabel("🔍");
        lblSearch.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        txtSearch = new JTextField();
        txtSearch.putClientProperty(FlatClientProperties.STYLE, "arc: 8; margin: 6, 10, 6, 10;");
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Cari barang...");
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
        String[] columns = {"ID Barang", "Nama Barang", "Kategori", "Satuan", "Harga Jual", "Stok"};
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

        // Button actions
        btnTambah.addActionListener(e -> showFormDialog(null));
        btnEdit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Pilih baris yang ingin diedit!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String idBarang = tableModel.getValueAt(row, 0).toString();
            showFormDialog(idBarang);
        });
        btnHapus.addActionListener(e -> hapusData());
    }

    private void showFormDialog(String editId) {
        boolean isEdit = editId != null;
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                isEdit ? "Edit Barang" : "Tambah Barang Baru", true);
        dialog.setSize(420, 400);
        dialog.setLocationRelativeTo(this);

        JPanel form = new JPanel(new MigLayout("wrap 2, fillx, insets 25", "[right][grow, fill]"));

        JTextField txtId = new JTextField(15);
        JTextField txtNama = new JTextField(15);
        JComboBox<String> cmbKategori = new JComboBox<>();
        JTextField txtSatuan = new JTextField(15);
        JTextField txtHarga = new JTextField(15);
        JTextField txtStok = new JTextField(15);

        txtId.putClientProperty(FlatClientProperties.STYLE, "arc: 8; margin: 6, 8, 6, 8;");
        txtNama.putClientProperty(FlatClientProperties.STYLE, "arc: 8; margin: 6, 8, 6, 8;");
        txtSatuan.putClientProperty(FlatClientProperties.STYLE, "arc: 8; margin: 6, 8, 6, 8;");
        txtHarga.putClientProperty(FlatClientProperties.STYLE, "arc: 8; margin: 6, 8, 6, 8;");
        txtStok.putClientProperty(FlatClientProperties.STYLE, "arc: 8; margin: 6, 8, 6, 8;");

        // Load kategori
        try (Connection conn = Koneksi.getKoneksi();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id_kategori, nama_kategori FROM tb_kategori")) {
            while (rs.next()) {
                cmbKategori.addItem(rs.getInt("id_kategori") + " - " + rs.getString("nama_kategori"));
            }
        } catch (Exception ex) { ex.printStackTrace(); }

        form.add(new JLabel("ID Barang:"));
        form.add(txtId);
        form.add(new JLabel("Nama Barang:"));
        form.add(txtNama);
        form.add(new JLabel("Kategori:"));
        form.add(cmbKategori);
        form.add(new JLabel("Satuan:"));
        form.add(txtSatuan);
        form.add(new JLabel("Harga Jual:"));
        form.add(txtHarga);
        form.add(new JLabel("Stok:"));
        form.add(txtStok);

        JButton btnSave = createButton(isEdit ? "Update" : "Simpan", "@accentColor");
        JButton btnCancel = createButton("Batal", "#6b7280");
        JPanel btnPanel = new JPanel(new MigLayout("insets 0", "push[][]"));
        btnPanel.add(btnCancel);
        btnPanel.add(btnSave);
        form.add(btnPanel, "span 2, growx, gaptop 15");

        // If editing, load existing data
        if (isEdit) {
            txtId.setEditable(false);
            try (Connection conn = Koneksi.getKoneksi()) {
                PreparedStatement pst = conn.prepareStatement(
                        "SELECT b.*, k.nama_kategori FROM tb_barang b LEFT JOIN tb_kategori k ON b.id_kategori = k.id_kategori WHERE b.id_barang = ?");
                pst.setString(1, editId);
                ResultSet rs = pst.executeQuery();
                if (rs.next()) {
                    txtId.setText(rs.getString("id_barang"));
                    txtNama.setText(rs.getString("nama_barang"));
                    txtSatuan.setText(rs.getString("satuan"));
                    txtHarga.setText(String.valueOf(rs.getDouble("harga_jual")));
                    txtStok.setText(String.valueOf(rs.getInt("stok")));
                    int katId = rs.getInt("id_kategori");
                    for (int i = 0; i < cmbKategori.getItemCount(); i++) {
                        if (cmbKategori.getItemAt(i).startsWith(katId + " -")) {
                            cmbKategori.setSelectedIndex(i);
                            break;
                        }
                    }
                }
            } catch (Exception ex) { ex.printStackTrace(); }
        }

        btnCancel.addActionListener(e -> dialog.dispose());
        btnSave.addActionListener(e -> {
            if (txtId.getText().trim().isEmpty() || txtNama.getText().trim().isEmpty() || 
                txtHarga.getText().trim().isEmpty() || txtStok.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Semua field harus diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try (Connection conn = Koneksi.getKoneksi()) {
                int idKategori = Integer.parseInt(cmbKategori.getSelectedItem().toString().split(" - ")[0]);
                if (isEdit) {
                    PreparedStatement pst = conn.prepareStatement(
                            "UPDATE tb_barang SET nama_barang=?, id_kategori=?, satuan=?, harga_jual=?, stok=? WHERE id_barang=?");
                    pst.setString(1, txtNama.getText().trim());
                    pst.setInt(2, idKategori);
                    pst.setString(3, txtSatuan.getText().trim());
                    pst.setDouble(4, Double.parseDouble(txtHarga.getText().trim()));
                    pst.setInt(5, Integer.parseInt(txtStok.getText().trim()));
                    pst.setString(6, editId);
                    pst.executeUpdate();
                    JOptionPane.showMessageDialog(dialog, "Data barang berhasil diupdate!");
                } else {
                    PreparedStatement pst = conn.prepareStatement(
                            "INSERT INTO tb_barang (id_barang, nama_barang, id_kategori, satuan, harga_jual, stok) VALUES (?,?,?,?,?,?)");
                    pst.setString(1, txtId.getText().trim());
                    pst.setString(2, txtNama.getText().trim());
                    pst.setInt(3, idKategori);
                    pst.setString(4, txtSatuan.getText().trim());
                    pst.setDouble(5, Double.parseDouble(txtHarga.getText().trim()));
                    pst.setInt(6, Integer.parseInt(txtStok.getText().trim()));
                    pst.executeUpdate();
                    JOptionPane.showMessageDialog(dialog, "Data barang berhasil ditambahkan!");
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
        String idBarang = tableModel.getValueAt(row, 0).toString();
        int confirm = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus barang \"" + tableModel.getValueAt(row, 1) + "\"?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = Koneksi.getKoneksi()) {
                PreparedStatement pst = conn.prepareStatement("DELETE FROM tb_barang WHERE id_barang = ?");
                pst.setString(1, idBarang);
                pst.executeUpdate();
                JOptionPane.showMessageDialog(this, "Data barang berhasil dihapus!");
                loadData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal menghapus: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void searchData() {
        String keyword = txtSearch.getText().trim().toLowerCase();
        tableModel.setRowCount(0);
        NumberFormat formatRp = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        try (Connection conn = Koneksi.getKoneksi()) {
            String sql = "SELECT b.id_barang, b.nama_barang, k.nama_kategori, b.satuan, b.harga_jual, b.stok " +
                         "FROM tb_barang b LEFT JOIN tb_kategori k ON b.id_kategori = k.id_kategori " +
                         "WHERE LOWER(b.id_barang) LIKE ? OR LOWER(b.nama_barang) LIKE ? OR LOWER(k.nama_kategori) LIKE ?";
            PreparedStatement pst = conn.prepareStatement(sql);
            String like = "%" + keyword + "%";
            pst.setString(1, like);
            pst.setString(2, like);
            pst.setString(3, like);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getString("id_barang"),
                    rs.getString("nama_barang"),
                    rs.getString("nama_kategori") != null ? rs.getString("nama_kategori") : "-",
                    rs.getString("satuan"),
                    formatRp.format(rs.getDouble("harga_jual")),
                    rs.getInt("stok")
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
        NumberFormat formatRp = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        try (Connection conn = Koneksi.getKoneksi();
             Statement stmt = conn.createStatement()) {
            String sql = "SELECT b.id_barang, b.nama_barang, k.nama_kategori, b.satuan, b.harga_jual, b.stok " +
                         "FROM tb_barang b LEFT JOIN tb_kategori k ON b.id_kategori = k.id_kategori ORDER BY b.id_barang";
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getString("id_barang"),
                    rs.getString("nama_barang"),
                    rs.getString("nama_kategori") != null ? rs.getString("nama_kategori") : "-",
                    rs.getString("satuan"),
                    formatRp.format(rs.getDouble("harga_jual")),
                    rs.getInt("stok")
                });
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
}

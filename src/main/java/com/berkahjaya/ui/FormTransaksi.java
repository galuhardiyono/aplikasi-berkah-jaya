package com.berkahjaya.ui;

import com.berkahjaya.koneksi.Koneksi;
import com.berkahjaya.util.UserSession;
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import com.formdev.flatlaf.FlatClientProperties;
import net.miginfocom.swing.MigLayout;
import java.text.NumberFormat;
import java.util.Locale;

@SuppressWarnings("serial")
public class FormTransaksi extends JFrame {
    private JComboBox<String> cmbCustomer;
    private JComboBox<String> cmbBarang;
    private JTextField txtHarga;
    private JTextField txtJumlah;
    private JTextField txtTotal;
    private JTable tblKeranjang;
    private DefaultTableModel tabModel;
    private JLabel lblGrandTotal;
    private JButton btnTambah, btnSimpan;
    private JTextField txtUangBayar;
    private JTextField txtKembalian;
    private double grandTotalValue = 0;
    private double hargaNumerik = 0; // Store raw price for calculations
    private static final NumberFormat FMT_RP = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    public FormTransaksi() {
        setTitle("Toko Berkah Jaya - Kasir POS");
        setSize(1050, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
        loadDataCustomer();
        loadDataBarang();
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new MigLayout("fill, insets 0", "[grow]", "[][grow]"));

        // ── HEADER BAR ──────────────────────────────────────────────
        JPanel headerBar = new JPanel(new MigLayout("insets 16 25 16 25", "[][grow][]"));
        headerBar.putClientProperty(FlatClientProperties.STYLE, "background: $Panel.background;");
        headerBar.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(226, 232, 240))); // slate-200

        JLabel lblIcon = new JLabel("🏪");
        lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));

        JLabel lblTitle = new JLabel("Point of Sale — Toko Berkah Jaya");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));

        String kasirName = UserSession.getInstance().isLoggedIn() ? UserSession.getInstance().getNamaLengkap() : "Kasir";
        JLabel lblKasir = new JLabel("👤  " + kasirName);
        lblKasir.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblKasir.putClientProperty(FlatClientProperties.STYLE, "foreground: $Label.disabledForeground;");

        headerBar.add(lblIcon);
        headerBar.add(lblTitle, "gapleft 8, grow");
        headerBar.add(lblKasir, "right");
        mainPanel.add(headerBar, "growx, wrap");

        // ── BODY SPLIT ──────────────────────────────────────────────
        JPanel bodyPanel = new JPanel(new MigLayout("fill, insets 20, gap 16", "[360!][grow]", "[grow]"));

        // Input Panel (Left)
        JPanel inputPanel = new JPanel(new MigLayout("wrap 2, fill, insets 25", "[right][grow, fill]"));
        inputPanel.putClientProperty(FlatClientProperties.STYLE, "arc: 16; background: $Panel.background;");
        
        JLabel lblInputTitle = new JLabel("📝 Input Transaksi");
        lblInputTitle.putClientProperty(FlatClientProperties.STYLE, "font: bold +2; foreground: $Label.disabledForeground;");
        inputPanel.add(lblInputTitle, "span 2, gapbottom 20");

        cmbCustomer = new JComboBox<>();
        cmbBarang = new JComboBox<>();
        txtHarga = new JTextField(15);
        txtHarga.setEditable(false);
        txtJumlah = new JTextField(15);
        txtTotal = new JTextField(15);
        txtTotal.setEditable(false);

        cmbCustomer.putClientProperty(FlatClientProperties.STYLE, "arc: 8; margin: 4, 8, 4, 8;");
        cmbBarang.putClientProperty(FlatClientProperties.STYLE, "arc: 8; margin: 4, 8, 4, 8;");
        txtHarga.putClientProperty(FlatClientProperties.STYLE, "arc: 8; margin: 4, 8, 4, 8;");
        txtJumlah.putClientProperty(FlatClientProperties.STYLE, "arc: 8; margin: 4, 8, 4, 8;");
        txtTotal.putClientProperty(FlatClientProperties.STYLE, "arc: 8; margin: 4, 8, 4, 8;");

        inputPanel.add(new JLabel("Pilih Customer:"));
        inputPanel.add(cmbCustomer, "gapbottom 12");

        inputPanel.add(new JLabel("Pilih Barang:"));
        inputPanel.add(cmbBarang, "gapbottom 12");

        inputPanel.add(new JLabel("Harga Satuan:"));
        inputPanel.add(txtHarga, "gapbottom 12");

        inputPanel.add(new JLabel("Jumlah Beli:"));
        inputPanel.add(txtJumlah, "gapbottom 12");

        inputPanel.add(new JLabel("Total Harga:"));
        inputPanel.add(txtTotal, "gapbottom 12");

        btnTambah = new JButton("Tambah ke Keranjang");
        btnTambah.putClientProperty(FlatClientProperties.STYLE, "arc: 999; font: bold; background: #10b981; foreground: #ffffff; borderWidth: 0;");
        btnTambah.setCursor(new Cursor(Cursor.HAND_CURSOR));
        inputPanel.add(btnTambah, "span 2, gaptop 20, h 40!");

        // Cart Panel (Right)
        JPanel cartPanel = new JPanel(new MigLayout("wrap, fill, insets 25", "[grow]", "[][grow][]"));
        cartPanel.putClientProperty(FlatClientProperties.STYLE, "arc: 16; background: $Panel.background;");
        
        JLabel lblCartTitle = new JLabel("🛒 Keranjang Belanja");
        lblCartTitle.putClientProperty(FlatClientProperties.STYLE, "font: bold +2; foreground: $Label.disabledForeground;");
        cartPanel.add(lblCartTitle, "gapbottom 15");

        String[] headers = {"ID Barang", "Nama Barang", "Harga", "Jumlah", "Subtotal"};
        tabModel = new DefaultTableModel(null, headers) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblKeranjang = new JTable(tabModel);
        tblKeranjang.putClientProperty(FlatClientProperties.STYLE,
                "rowHeight: 35; showHorizontalLines: true; showVerticalLines: false; intercellSpacing: 0, 0;");
        tblKeranjang.getTableHeader().putClientProperty(FlatClientProperties.STYLE,
                "font: bold; background: $Table.altRowBackground; height: 35;");
        
        JScrollPane scrollPane = new JScrollPane(tblKeranjang);
        scrollPane.putClientProperty(FlatClientProperties.STYLE, "border: null; arc: 10;");
        cartPanel.add(scrollPane, "grow, pushy, gapbottom 20");

        JPanel cartBottomPanel = new JPanel(new MigLayout("insets 0, fillx", "[][grow][]", "[][]"));
        cartBottomPanel.setOpaque(false);
        lblGrandTotal = new JLabel("Grand Total: Rp 0");
        lblGrandTotal.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblGrandTotal.setForeground(new Color(239, 68, 68)); // Red color for visibility
        
        JLabel lblBayar = new JLabel("Uang Bayar:");
        lblBayar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        txtUangBayar = new JTextField(15);
        txtUangBayar.putClientProperty(FlatClientProperties.STYLE, "arc: 8; margin: 4, 8, 4, 8; font: bold +2;");
        txtUangBayar.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { hitungKembalian(); }
            public void removeUpdate(DocumentEvent e) { hitungKembalian(); }
            public void changedUpdate(DocumentEvent e) { hitungKembalian(); }
        });
        
        JLabel lblKembali = new JLabel("Kembalian:");
        lblKembali.setFont(new Font("Segoe UI", Font.BOLD, 14));
        txtKembalian = new JTextField(15);
        txtKembalian.setEditable(false);
        txtKembalian.putClientProperty(FlatClientProperties.STYLE, "arc: 8; margin: 4, 8, 4, 8; font: bold +2;");
        
        btnSimpan = new JButton("Bayar & Simpan");
        btnSimpan.putClientProperty(FlatClientProperties.STYLE, "arc: 999; font: bold +2; background: @accentColor; foreground: #ffffff; borderWidth: 0;");
        btnSimpan.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        cartBottomPanel.add(lblGrandTotal, "span 1 2, aligny center");
        cartBottomPanel.add(lblBayar, "right");
        cartBottomPanel.add(txtUangBayar, "wrap");
        cartBottomPanel.add(lblKembali, "right");
        cartBottomPanel.add(txtKembalian, "wrap");
        cartBottomPanel.add(btnSimpan, "span 3, right, gaptop 15, h 40!, w 150!");

        cartPanel.add(cartBottomPanel, "growx");

        // Body integration — replace JSplitPane with MigLayout split
        bodyPanel.add(inputPanel, "growy");
        bodyPanel.add(cartPanel, "grow, pushy");
        mainPanel.add(bodyPanel, "grow");

        add(mainPanel);

        // Event Listeners
        cmbBarang.addActionListener(e -> updateHarga());
        txtJumlah.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { hitungTotal(); }
            public void removeUpdate(DocumentEvent e) { hitungTotal(); }
            public void changedUpdate(DocumentEvent e) { hitungTotal(); }
        });
        
        btnTambah.addActionListener(e -> tambahKeKeranjang());
        btnSimpan.addActionListener(e -> simpanTransaksi());
    }

    private void loadDataCustomer() {
        try (Connection conn = Koneksi.getKoneksi();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id_customer, nama_customer FROM tb_customer")) {
            while (rs.next()) {
                cmbCustomer.addItem(rs.getString("id_customer") + " - " + rs.getString("nama_customer"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadDataBarang() {
        try (Connection conn = Koneksi.getKoneksi();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT id_barang, nama_barang FROM tb_barang")) {
            while (rs.next()) {
                cmbBarang.addItem(rs.getString("id_barang") + " - " + rs.getString("nama_barang"));
            }
            cmbBarang.setSelectedIndex(-1); // Empty selection initially
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateHarga() {
        if (cmbBarang.getSelectedIndex() != -1) {
            String selected = cmbBarang.getSelectedItem().toString();
            String idBarang = selected.split(" - ")[0];
            try (Connection conn = Koneksi.getKoneksi();
                 PreparedStatement pst = conn.prepareStatement("SELECT harga_jual FROM tb_barang WHERE id_barang = ?")) {
                pst.setString(1, idBarang);
                try (ResultSet rs = pst.executeQuery()) {
                    if (rs.next()) {
                        hargaNumerik = rs.getDouble("harga_jual");
                        txtHarga.setText(FMT_RP.format(hargaNumerik)); // Display formatted
                        hitungTotal();
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            hargaNumerik = 0;
            txtHarga.setText("");
            txtTotal.setText("");
        }
    }

    private void hitungKembalian() {
        try {
            String rawText = txtUangBayar.getText().trim();
            if (!rawText.isEmpty()) {
                // Remove non-numeric chars so user can type plain number
                String numericOnly = rawText.replaceAll("[^0-9]", "");
                if (numericOnly.isEmpty()) { txtKembalian.setText(""); return; }
                double bayar = Double.parseDouble(numericOnly);
                double kembali = bayar - grandTotalValue;
                txtKembalian.setText(FMT_RP.format(kembali));

                if (kembali < 0) {
                    txtKembalian.setForeground(new Color(239, 68, 68));
                } else {
                    txtKembalian.setForeground(new Color(34, 197, 94)); // Green if sufficient
                }
            } else {
                txtKembalian.setText("");
            }
        } catch (NumberFormatException e) {
            txtKembalian.setText("");
        }
    }

    private void hitungTotal() {
        try {
            if (hargaNumerik > 0 && !txtJumlah.getText().isEmpty()) {
                int jumlah = Integer.parseInt(txtJumlah.getText().trim());
                double total = hargaNumerik * jumlah;
                txtTotal.setText(FMT_RP.format(total)); // Display formatted
            } else {
                txtTotal.setText("");
            }
        } catch (NumberFormatException e) {
            txtTotal.setText("");
        }
    }

    private void tambahKeKeranjang() {
        if (cmbBarang.getSelectedIndex() == -1 || txtJumlah.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Silakan pilih barang dan masukkan jumlah!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (hargaNumerik <= 0) {
            JOptionPane.showMessageDialog(this, "Harga barang tidak valid!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String selectedBarang = cmbBarang.getSelectedItem().toString();
        String idBarang = selectedBarang.split(" - ")[0];
        String namaBarang = selectedBarang.split(" - ", 2)[1];
        double harga = hargaNumerik; // Use stored numeric value
        int jumlah;
        
        try {
            jumlah = Integer.parseInt(txtJumlah.getText());
            if (jumlah <= 0) throw new NumberFormatException();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Jumlah harus berupa angka positif!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Cek stok di database (Validasi Bisnis)
        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement pst = conn.prepareStatement("SELECT stok FROM tb_barang WHERE id_barang = ?")) {
            pst.setString(1, idBarang);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    int stokDb = rs.getInt("stok");

                    // Cek stok yang sudah ada di keranjang untuk barang yang sama
                    int jumlahDiKeranjang = 0;
                    for (int i = 0; i < tabModel.getRowCount(); i++) {
                        if (tabModel.getValueAt(i, 0).toString().equals(idBarang)) {
                            jumlahDiKeranjang += Integer.parseInt(tabModel.getValueAt(i, 3).toString());
                        }
                    }

                    if (stokDb < (jumlah + jumlahDiKeranjang)) {
                        JOptionPane.showMessageDialog(this, "Stok tidak mencukupi! Sisa stok: " + stokDb, "Peringatan", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }

        double subtotal = harga * jumlah;
        tabModel.addRow(new Object[]{
            idBarang,
            namaBarang,
            FMT_RP.format(harga),   // Formatted Rp display
            jumlah,
            FMT_RP.format(subtotal) // Formatted Rp display
        });

        updateGrandTotal();
        txtJumlah.setText("");
        hargaNumerik = 0;
        txtHarga.setText("");
        txtTotal.setText("");
        cmbBarang.setSelectedIndex(-1);
    }

    private void updateGrandTotal() {
        grandTotalValue = 0;
        for (int i = 0; i < tabModel.getRowCount(); i++) {
            // Parse back from formatted string e.g. "Rp700.000,00" -> 700000
            String subtotalStr = tabModel.getValueAt(i, 4).toString();
            try {
                grandTotalValue += FMT_RP.parse(subtotalStr).doubleValue();
            } catch (Exception ex) {
                // Fallback: try plain double
                try { grandTotalValue += Double.parseDouble(subtotalStr); } catch (Exception ignored) {}
            }
        }
        lblGrandTotal.setText("Grand Total: " + FMT_RP.format(grandTotalValue));
        hitungKembalian();
    }

    private void simpanTransaksi() {
        if (tabModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Keranjang belanja masih kosong!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (cmbCustomer.getSelectedIndex() == -1) {
            JOptionPane.showMessageDialog(this, "Pilih customer terlebih dahulu!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String idCustomer = cmbCustomer.getSelectedItem().toString().split(" - ")[0];
        String noFaktur = "INV-" + System.currentTimeMillis();
        java.sql.Date tglTransaksi = new java.sql.Date(System.currentTimeMillis());
        
        double uangBayar = 0;
        try {
            // Strip formatting characters so plain numbers and formatted both work
            String numericOnly = txtUangBayar.getText().replaceAll("[^0-9]", "");
            if (numericOnly.isEmpty()) throw new NumberFormatException();
            uangBayar = Double.parseDouble(numericOnly);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Masukkan nominal uang bayar yang valid!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (uangBayar < grandTotalValue) {
            JOptionPane.showMessageDialog(this, "Uang bayar kurang dari total belanja!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double kembalian = uangBayar - grandTotalValue;

        try (Connection conn = Koneksi.getKoneksi()) {
            conn.setAutoCommit(false); // Begin Transaction

            try {
                // 1. Insert ke tb_penjualan
                String sqlJual = "INSERT INTO tb_penjualan (no_faktur, tgl_transaksi, id_customer, total_bayar, id_user) VALUES (?, ?, ?, ?, ?)";
                PreparedStatement pstJual = conn.prepareStatement(sqlJual, Statement.RETURN_GENERATED_KEYS);
                pstJual.setString(1, noFaktur);
                pstJual.setDate(2, tglTransaksi);
                pstJual.setString(3, idCustomer);
                pstJual.setDouble(4, grandTotalValue);
                pstJual.setInt(5, UserSession.getInstance().getUserId());
                pstJual.executeUpdate();

                ResultSet rsKeys = pstJual.getGeneratedKeys();
                int idJual = 0;
                if (rsKeys.next()) {
                    idJual = rsKeys.getInt(1);
                }

                // 2. Insert ke tb_detail_penjualan & Update Stok tb_barang
                String sqlDetail = "INSERT INTO tb_detail_penjualan (id_jual, id_barang, harga_satuan, jumlah_beli, subtotal) VALUES (?, ?, ?, ?, ?)";
                PreparedStatement pstDetail = conn.prepareStatement(sqlDetail);

                String sqlUpdateStok = "UPDATE tb_barang SET stok = stok - ? WHERE id_barang = ?";
                PreparedStatement pstUpdateStok = conn.prepareStatement(sqlUpdateStok);

                for (int i = 0; i < tabModel.getRowCount(); i++) {
                    String idBarang = tabModel.getValueAt(i, 0).toString();
                    // Parse formatted currency back to double
                    double harga = 0, subtotal = 0;
                    try { harga = FMT_RP.parse(tabModel.getValueAt(i, 2).toString()).doubleValue(); } catch (Exception ex) { harga = Double.parseDouble(tabModel.getValueAt(i, 2).toString()); }
                    int jumlah = Integer.parseInt(tabModel.getValueAt(i, 3).toString());
                    try { subtotal = FMT_RP.parse(tabModel.getValueAt(i, 4).toString()).doubleValue(); } catch (Exception ex) { subtotal = Double.parseDouble(tabModel.getValueAt(i, 4).toString()); }

                    // Detail Penjualan
                    pstDetail.setInt(1, idJual);
                    pstDetail.setString(2, idBarang);
                    pstDetail.setDouble(3, harga);
                    pstDetail.setInt(4, jumlah);
                    pstDetail.setDouble(5, subtotal);
                    pstDetail.addBatch();

                    // Update Stok
                    pstUpdateStok.setInt(1, jumlah);
                    pstUpdateStok.setString(2, idBarang);
                    pstUpdateStok.addBatch();
                }

                pstDetail.executeBatch();
                pstUpdateStok.executeBatch();

                conn.commit(); // Commit Transaction
                
                // Backup table data for receipt
                Object[][] receiptData = new Object[tabModel.getRowCount()][5];
                for (int i = 0; i < tabModel.getRowCount(); i++) {
                    for (int j = 0; j < 5; j++) {
                        receiptData[i][j] = tabModel.getValueAt(i, j);
                    }
                }
                
                JOptionPane.showMessageDialog(this,
                        "Transaksi berhasil disimpan dengan No Faktur: " + noFaktur,
                        "Sukses", JOptionPane.INFORMATION_MESSAGE);

                // Cetak Struk
                cetakStruk(noFaktur, cmbCustomer.getSelectedItem().toString(), receiptData, grandTotalValue, uangBayar, kembalian);

                // Clear Keranjang
                tabModel.setRowCount(0);
                txtUangBayar.setText("");
                txtKembalian.setText("");
                updateGrandTotal();

            } catch (SQLException e) {
                conn.rollback(); // Rollback jika error
                e.printStackTrace();
                JOptionPane.showMessageDialog(this,
                        "Terjadi kesalahan saat menyimpan transaksi: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Terjadi kesalahan koneksi: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cetakStruk(String noFaktur, String namaCustomer, Object[][] items, double total, double bayar, double kembali) {
        StringBuilder sb = new StringBuilder();
        NumberFormat formatRp = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        
        sb.append("========================================\n");
        sb.append("            TOKO BERKAH JAYA            \n");
        sb.append("      Jl. Raya Minimarket No. 123       \n");
        sb.append("========================================\n");
        sb.append("No Faktur : ").append(noFaktur).append("\n");
        sb.append("Kasir     : ").append(UserSession.getInstance().getNamaLengkap()).append("\n");
        sb.append("Customer  : ").append(namaCustomer.split(" - ")[1]).append("\n");
        sb.append("Waktu     : ").append(new java.util.Date().toString()).append("\n");
        sb.append("----------------------------------------\n");
        
        for (Object[] item : items) {
            String namaBarang = item[1].toString();
            int qty = Integer.parseInt(item[3].toString());
            double harga = 0;
            double subtotal = 0;
            try {
                harga = formatRp.parse(item[2].toString()).doubleValue();
                subtotal = formatRp.parse(item[4].toString()).doubleValue();
            } catch (Exception ex) {
                // Fallback to plain double parsing
                try { harga = Double.parseDouble(item[2].toString()); } catch (Exception ignored) {}
                try { subtotal = Double.parseDouble(item[4].toString()); } catch (Exception ignored) {}
            }
            
            sb.append(namaBarang).append("\n");
            sb.append("   ").append(qty).append(" x ").append(formatRp.format(harga))
              .append(" = ").append(formatRp.format(subtotal)).append("\n");
        }
        
        sb.append("----------------------------------------\n");
        sb.append("Total Belanja : ").append(formatRp.format(total)).append("\n");
        sb.append("Tunai         : ").append(formatRp.format(bayar)).append("\n");
        sb.append("Kembalian     : ").append(formatRp.format(kembali)).append("\n");
        sb.append("========================================\n");
        sb.append("       Terima Kasih Atas Kunjungan      \n");
        sb.append("               Anda!                    \n");
        sb.append("========================================\n");

        JTextArea txtReceipt = new JTextArea(sb.toString());
        txtReceipt.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtReceipt.setEditable(false);
        txtReceipt.setMargin(new Insets(10, 10, 10, 10));

        JScrollPane scroll = new JScrollPane(txtReceipt);
        scroll.setPreferredSize(new Dimension(350, 450));

        int result = JOptionPane.showOptionDialog(this, scroll, "Preview Struk Transaksi",
                JOptionPane.YES_NO_OPTION, JOptionPane.PLAIN_MESSAGE, null,
                new String[]{"Cetak Struk", "Tutup"}, "Cetak Struk");

        if (result == JOptionPane.YES_OPTION) {
            try {
                txtReceipt.print();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Gagal mencetak struk: " + e.getMessage());
            }
        }
    }
}

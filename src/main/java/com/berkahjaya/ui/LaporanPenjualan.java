package com.berkahjaya.ui;

import com.berkahjaya.koneksi.Koneksi;
import com.formdev.flatlaf.FlatClientProperties;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.text.NumberFormat;
import java.util.Locale;

@SuppressWarnings("serial")
public class LaporanPenjualan extends JPanel {
    private JTable tblLaporan;
    private DefaultTableModel tabModel;

    public LaporanPenjualan() {
        setLayout(new MigLayout("wrap, fill, insets 20", "[grow]", "[][grow]"));
        setOpaque(false);
        initComponents();
        loadDataLaporan();
    }

    private void initComponents() {
        JLabel lblTitle = new JLabel("Laporan Riwayat Penjualan");
        lblTitle.putClientProperty(FlatClientProperties.STYLE, "font: bold +12;");
        add(lblTitle, "gapbottom 20");

        JPanel cardPanel = new JPanel(new MigLayout("wrap, fill, insets 20", "[grow]", "[grow]"));
        cardPanel.putClientProperty(FlatClientProperties.STYLE, "arc: 16; background: $Panel.background;");

        String[] headers = {"No Faktur", "Tanggal", "Customer", "Total Bayar"};
        tabModel = new DefaultTableModel(null, headers) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tblLaporan = new JTable(tabModel);
        tblLaporan.putClientProperty(FlatClientProperties.STYLE, 
                "rowHeight: 30; " +
                "showHorizontalLines: true; " +
                "showVerticalLines: false;");
        tblLaporan.getTableHeader().putClientProperty(FlatClientProperties.STYLE, "font: bold; background: $Table.altRowBackground; height: 32;");
        
        JScrollPane scrollPane = new JScrollPane(tblLaporan);
        scrollPane.putClientProperty(FlatClientProperties.STYLE, "border: null; arc: 10;");
        cardPanel.add(scrollPane, "grow, pushy");
        
        add(cardPanel, "grow, pushy");
    }

    private void loadDataLaporan() {
        tabModel.setRowCount(0);
        NumberFormat formatRp = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        try (Connection conn = Koneksi.getKoneksi();
             Statement stmt = conn.createStatement()) {
            String sql = "SELECT p.no_faktur, p.tgl_transaksi, c.nama_customer, p.total_bayar " +
                         "FROM tb_penjualan p " +
                         "LEFT JOIN tb_customer c ON p.id_customer = c.id_customer " +
                         "ORDER BY p.tgl_transaksi DESC, p.id_jual DESC";
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                tabModel.addRow(new Object[]{
                    rs.getString("no_faktur"),
                    rs.getDate("tgl_transaksi"),
                    rs.getString("nama_customer") != null ? rs.getString("nama_customer") : "Umum",
                    formatRp.format(rs.getDouble("total_bayar"))
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal memuat laporan: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

package com.berkahjaya.ui;

import com.berkahjaya.koneksi.Koneksi;
import com.berkahjaya.util.UserSession;
import com.formdev.flatlaf.FlatClientProperties;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.NumberFormat;
import java.util.Locale;
import com.formdev.flatlaf.extras.FlatSVGIcon;

@SuppressWarnings("serial")
public class DashboardKasir extends JFrame {

    private JPanel mainContentPanel;
    private CardLayout cardLayout;
    private FormTransaksi formTransaksi;
    private JButton activeButton = null;

    // Dark sidebar colors
    private static final Color SIDEBAR_BG = new Color(255, 255, 255);
    private static final Color SIDEBAR_HOVER = new Color(241, 245, 249);
    private static final Color SIDEBAR_ACTIVE = new Color(239, 246, 255);
    private static final Color SIDEBAR_TEXT = new Color(51, 65, 85);
    private static final Color SIDEBAR_TEXT_DIM = new Color(100, 116, 139);
    private static final Color SIDEBAR_BORDER = new Color(226, 232, 240);

    public DashboardKasir() {
        initComponents();
    }

    private void initComponents() {
        setTitle("Kasir Area - Toko Berkah Jaya");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 750);
        setLocationRelativeTo(null);

        JPanel rootPanel = new JPanel(new BorderLayout());

        // --- SIDEBAR (Dark Modern) ---
        JPanel sidebarPanel = new JPanel(new BorderLayout());
        sidebarPanel.setPreferredSize(new Dimension(260, 0));
        sidebarPanel.setBackground(SIDEBAR_BG);
        sidebarPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, SIDEBAR_BORDER));

        // Top section
        JPanel sidebarTop = new JPanel(new MigLayout("wrap, fillx, insets 20 20 10 20", "[grow]"));
        sidebarTop.setOpaque(false);

        JLabel lblLogo = new JLabel("BERKAH JAYA");
        lblLogo.setIcon(new FlatSVGIcon("icons/store.svg", 24, 24));
        lblLogo.setIconTextGap(10);
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblLogo.putClientProperty(FlatClientProperties.STYLE, "foreground: $Label.foreground;");
        JLabel lblRole = new JLabel("Kasir Area");
        lblRole.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblRole.setForeground(SIDEBAR_TEXT_DIM);

        sidebarTop.add(lblLogo, "gapbottom 2");
        sidebarTop.add(lblRole, "gapbottom 25");

        JSeparator sep = new JSeparator();
        sep.setForeground(SIDEBAR_BORDER);
        sep.setBackground(SIDEBAR_BORDER);
        sidebarTop.add(sep, "growx, gapbottom 20");

        String userName = UserSession.getInstance().isLoggedIn() ? UserSession.getInstance().getNamaLengkap() : "Kasir";
        JLabel lblWelcome = new JLabel("Hi, " + userName);
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblWelcome.setForeground(SIDEBAR_TEXT);
        sidebarTop.add(lblWelcome, "gapbottom 20");

        // Menu Buttons
        JButton btnHome = createSidebarButton("home.svg", "Dashboard");
        JButton btnTransaksi = createSidebarButton("cart.svg", "Buka Transaksi Baru");
        JButton btnRiwayat = createSidebarButton("clipboard.svg", "Riwayat Penjualan");

        sidebarTop.add(btnHome, "growx, h 42!, gapbottom 4");
        sidebarTop.add(btnTransaksi, "growx, h 42!, gapbottom 4");
        sidebarTop.add(btnRiwayat, "growx, h 42!, gapbottom 20");

        setActiveButton(btnHome);

        // Logout
        JSeparator sep2 = new JSeparator();
        sep2.setForeground(SIDEBAR_BORDER);
        sep2.setBackground(SIDEBAR_BORDER);
        sidebarTop.add(sep2, "growx, gapbottom 10");

        JButton btnLogout = new JButton("Logout");
        btnLogout.setIcon(new FlatSVGIcon("icons/logout.svg", 20, 20));
        btnLogout.setIconTextGap(12);
        btnLogout.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogout.setForeground(new Color(220, 38, 38));
        btnLogout.setBackground(SIDEBAR_BG);
        btnLogout.setHorizontalAlignment(SwingConstants.LEFT);
        btnLogout.setBorderPainted(false);
        btnLogout.setFocusPainted(false);
        btnLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogout.putClientProperty(FlatClientProperties.STYLE,
                "arc: 10; borderWidth: 0; focusWidth: 0; innerFocusWidth: 0;");
        btnLogout.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btnLogout.setBackground(new Color(254, 226, 226));
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                btnLogout.setBackground(SIDEBAR_BG);
            }
        });

        sidebarTop.add(btnLogout, "growx, h 42!");

        sidebarPanel.add(sidebarTop, BorderLayout.NORTH);

        // --- MAIN CONTENT ---
        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);

        mainContentPanel.add(createHomePanel(), "home");
        mainContentPanel.add(createRiwayatPanel(), "riwayat");

        rootPanel.add(sidebarPanel, BorderLayout.WEST);
        rootPanel.add(mainContentPanel, BorderLayout.CENTER);

        setContentPane(rootPanel);

        // --- EVENTS ---
        btnHome.addActionListener(e -> { setActiveButton(btnHome); cardLayout.show(mainContentPanel, "home"); });
        btnRiwayat.addActionListener(e -> { setActiveButton(btnRiwayat); cardLayout.show(mainContentPanel, "riwayat"); });
        btnTransaksi.addActionListener(e -> openFormTransaksi());

        btnLogout.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Yakin ingin logout?", "Logout", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                if (formTransaksi != null && formTransaksi.isDisplayable()) {
                    formTransaksi.dispose();
                }
                UserSession.getInstance().clearSession();
                new FormLogin().setVisible(true);
                this.dispose();
            }
        });
    }

    private void openFormTransaksi() {
        if (formTransaksi == null || !formTransaksi.isDisplayable()) {
            formTransaksi = new FormTransaksi();
            formTransaksi.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        }
        formTransaksi.setVisible(true);
        formTransaksi.toFront();
    }

    private JButton createSidebarButton(String iconName, String text) {
        JButton btn = new JButton(text);
        if (iconName != null) {
            btn.setIcon(new FlatSVGIcon("icons/" + iconName, 20, 20));
            btn.setIconTextGap(12);
        }
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setForeground(SIDEBAR_TEXT);
        btn.setBackground(SIDEBAR_BG);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.putClientProperty(FlatClientProperties.STYLE,
                "arc: 10; borderWidth: 0; focusWidth: 0; innerFocusWidth: 0;");

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                if (btn != activeButton) {
                    btn.setBackground(SIDEBAR_HOVER);
                }
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                if (btn != activeButton) {
                    btn.setBackground(SIDEBAR_BG);
                }
            }
        });

        return btn;
    }

    private void setActiveButton(JButton btn) {
        if (activeButton != null) {
            activeButton.setBackground(SIDEBAR_BG);
            activeButton.setForeground(SIDEBAR_TEXT);
            activeButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        }
        activeButton = btn;
        activeButton.setBackground(SIDEBAR_ACTIVE);
        activeButton.setForeground(new Color(37, 99, 235));
        activeButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
    }

    private JPanel createHomePanel() {
        JPanel panel = new JPanel(new MigLayout("wrap, fillx, insets 30", "[grow]"));
        panel.setOpaque(false);

        JLabel lblTitle = new JLabel("Kasir Dashboard");
        lblTitle.putClientProperty(FlatClientProperties.STYLE, "font: bold +14;");
        JLabel lblSubtitle = new JLabel("Ringkasan aktivitas anda hari ini");
        lblSubtitle.putClientProperty(FlatClientProperties.STYLE, "foreground: $Label.disabledForeground;");
        panel.add(lblTitle, "gapbottom 2");
        panel.add(lblSubtitle, "gapbottom 25");

        // --- KPI & Action ---
        JPanel topPanel = new JPanel(new MigLayout("wrap 3, fillx, insets 0, gap 15", "[grow][grow][grow]", "[]"));
        topPanel.setOpaque(false);

        int totalTransToday = 0;
        double totalRevToday = 0;
        int currentUserId = UserSession.getInstance().getUserId();

        try (Connection conn = Koneksi.getKoneksi()) {
            String sqlRev = "SELECT COALESCE(SUM(total_bayar),0) FROM tb_penjualan WHERE id_user = ? AND DATE(tgl_transaksi) = CURDATE()";
            PreparedStatement pstRev = conn.prepareStatement(sqlRev);
            pstRev.setInt(1, currentUserId);
            ResultSet rsRev = pstRev.executeQuery();
            if (rsRev.next()) totalRevToday = rsRev.getDouble(1);

            String sqlTrans = "SELECT COUNT(*) FROM tb_penjualan WHERE id_user = ? AND DATE(tgl_transaksi) = CURDATE()";
            PreparedStatement pstTrans = conn.prepareStatement(sqlTrans);
            pstTrans.setInt(1, currentUserId);
            ResultSet rsTrans = pstTrans.executeQuery();
            if (rsTrans.next()) totalTransToday = rsTrans.getInt(1);
        } catch (Exception e) {
            System.err.println("Error loading KPI data: " + e.getMessage());
        }

        NumberFormat formatRp = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

        topPanel.add(createKpiCard("Pendapatan Hari Ini", formatRp.format(totalRevToday), new Color(245, 158, 11)));
        topPanel.add(createKpiCard("Transaksi Hari Ini", String.valueOf(totalTransToday), new Color(59, 130, 246)));

        // Action Button
        JPanel actionCard = new JPanel(new MigLayout("wrap, align center center, insets 20", "[grow]"));
        actionCard.putClientProperty(FlatClientProperties.STYLE, "arc: 16; background: $Panel.background;");

        JButton btnPos = new JButton("TRANSAKSI BARU");
        btnPos.setIcon(new FlatSVGIcon("icons/cart.svg", 24, 24));
        btnPos.setIconTextGap(12);
        btnPos.putClientProperty(FlatClientProperties.STYLE,
                "font: bold +3; background: @accentColor; foreground: #ffffff; arc: 12; borderWidth: 0; " +
                "hoverBackground: darken(@accentColor, 10%);");
        btnPos.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnPos.addActionListener(e -> openFormTransaksi());
        actionCard.add(btnPos, "grow, h 50!");
        topPanel.add(actionCard, "grow");

        panel.add(topPanel, "growx, gapbottom 30");

        // --- Recent Transactions Table ---
        JLabel lblTable = new JLabel("Riwayat Transaksi Anda");
        lblTable.putClientProperty(FlatClientProperties.STYLE, "font: bold +6;");
        panel.add(lblTable, "gapbottom 10");

        String[] columnNames = {"No Faktur", "Tanggal", "Customer", "Total"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(tableModel);
        table.putClientProperty(FlatClientProperties.STYLE,
                "rowHeight: 38; showHorizontalLines: true; showVerticalLines: false; intercellSpacing: 0, 0;");
        table.getTableHeader().putClientProperty(FlatClientProperties.STYLE,
                "font: bold; background: $Table.altRowBackground; height: 38;");

        try (Connection conn = Koneksi.getKoneksi()) {
            String sql = "SELECT p.no_faktur, p.tgl_transaksi, c.nama_customer, p.total_bayar " +
                         "FROM tb_penjualan p " +
                         "LEFT JOIN tb_customer c ON p.id_customer = c.id_customer " +
                         "WHERE p.id_user = ? " +
                         "ORDER BY p.tgl_transaksi DESC, p.id_jual DESC LIMIT 10";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setInt(1, currentUserId);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getString("no_faktur"),
                    rs.getDate("tgl_transaksi"),
                    rs.getString("nama_customer") == null ? "Umum" : rs.getString("nama_customer"),
                    formatRp.format(rs.getDouble("total_bayar"))
                });
            }
        } catch (Exception e) {
            System.err.println("Error loading table data: " + e.getMessage());
        }

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.putClientProperty(FlatClientProperties.STYLE, "border: null; arc: 10;");
        panel.add(scrollPane, "grow, pushy");

        return panel;
    }

    private JPanel createRiwayatPanel() {
        JPanel panel = new JPanel(new MigLayout("wrap, fill, insets 30", "[grow]", "[][grow]"));
        panel.setOpaque(false);

        JLabel lblTitle = new JLabel("Riwayat Penjualan Anda");
        lblTitle.putClientProperty(FlatClientProperties.STYLE, "font: bold +12;");
        panel.add(lblTitle, "gapbottom 15");

        String[] columnNames = {"No Faktur", "Tanggal", "Customer", "Total"};
        DefaultTableModel tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(tableModel);
        table.putClientProperty(FlatClientProperties.STYLE,
                "rowHeight: 38; showHorizontalLines: true; showVerticalLines: false;");
        table.getTableHeader().putClientProperty(FlatClientProperties.STYLE,
                "font: bold; background: $Table.altRowBackground; height: 38;");

        int currentUserId = UserSession.getInstance().getUserId();
        NumberFormat formatRp = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

        try (Connection conn = Koneksi.getKoneksi()) {
            String sql = "SELECT p.no_faktur, p.tgl_transaksi, c.nama_customer, p.total_bayar " +
                         "FROM tb_penjualan p " +
                         "LEFT JOIN tb_customer c ON p.id_customer = c.id_customer " +
                         "WHERE p.id_user = ? " +
                         "ORDER BY p.tgl_transaksi DESC, p.id_jual DESC";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setInt(1, currentUserId);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getString("no_faktur"),
                    rs.getDate("tgl_transaksi"),
                    rs.getString("nama_customer") == null ? "Umum" : rs.getString("nama_customer"),
                    formatRp.format(rs.getDouble("total_bayar"))
                });
            }
        } catch (Exception e) {
            System.err.println("Error loading riwayat: " + e.getMessage());
        }

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.putClientProperty(FlatClientProperties.STYLE, "border: null; arc: 10;");
        panel.add(scrollPane, "grow, pushy");

        return panel;
    }

    private JPanel createKpiCard(String title, String value, Color accentColor) {
        JPanel card = new JPanel(new MigLayout("wrap, insets 20 25 20 25", "[grow]"));
        card.putClientProperty(FlatClientProperties.STYLE,
                "arc: 16; background: $Panel.background;");

        JPanel stripe = new JPanel();
        stripe.setBackground(accentColor);
        stripe.setPreferredSize(new Dimension(0, 4));

        JLabel lblTitle = new JLabel(title);
        lblTitle.putClientProperty(FlatClientProperties.STYLE, "foreground: $Label.disabledForeground; font: bold;");

        JLabel lblValue = new JLabel(value);
        lblValue.putClientProperty(FlatClientProperties.STYLE, "foreground: $Label.foreground; font: bold +16;");

        card.add(stripe, "growx, h 4!, gapbottom 12");
        card.add(lblTitle, "gapbottom 5");
        card.add(lblValue);

        return card;
    }
}

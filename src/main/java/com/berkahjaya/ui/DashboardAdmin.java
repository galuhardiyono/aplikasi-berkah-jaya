package com.berkahjaya.ui;

import com.berkahjaya.koneksi.Koneksi;
import com.berkahjaya.util.UserSession;
import com.formdev.flatlaf.FlatClientProperties;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.ResultSet;
import java.text.NumberFormat;
import java.util.Locale;
import com.formdev.flatlaf.extras.FlatSVGIcon;

@SuppressWarnings("serial")
public class DashboardAdmin extends JFrame {

    private JPanel mainContentPanel;
    private CardLayout cardLayout;
    private JButton activeButton = null;
    private FormTransaksi formTransaksi;

    private static final Color SIDEBAR_BG     = new Color(255, 255, 255);
    private static final Color SIDEBAR_HOVER  = new Color(241, 245, 249);
    private static final Color SIDEBAR_ACTIVE = new Color(239, 246, 255);
    private static final Color SIDEBAR_TEXT     = new Color(51, 65, 85);
    private static final Color SIDEBAR_TEXT_DIM = new Color(100, 116, 139);
    private static final Color SIDEBAR_BORDER = new Color(226, 232, 240);
    private static final Color ACCENT_BLUE    = new Color(37, 99, 235);
    private static final Color ACCENT_GREEN   = new Color(16, 185, 129);
    private static final Color ACCENT_AMBER   = new Color(245, 158, 11);

    public DashboardAdmin() {
        initComponents();
    }

    private void initComponents() {
        setTitle("Dashboard Admin - Toko Berkah Jaya");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1150, 760);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(900, 600));

        JPanel rootPanel = new JPanel(new BorderLayout());

        // ── SIDEBAR ──────────────────────────────────────────────────
        JPanel sidebarPanel = new JPanel(new BorderLayout());
        sidebarPanel.setPreferredSize(new Dimension(240, 0));
        sidebarPanel.setBackground(SIDEBAR_BG);
        sidebarPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, SIDEBAR_BORDER));

        JPanel sidebarTop = new JPanel(new MigLayout("wrap, fillx, insets 24 16 10 16", "[grow]"));
        sidebarTop.setOpaque(false);

        // Logo area
        JPanel logoPanel = new JPanel(new MigLayout("insets 0, gap 10", "[][grow]"));
        logoPanel.setOpaque(false);
        JLabel lblLogoIcon = new JLabel(new FlatSVGIcon("icons/store.svg", 32, 32));
        JPanel logoText = new JPanel(new MigLayout("wrap, insets 0", "[grow]"));
        logoText.setOpaque(false);
        JLabel lblLogo = new JLabel("BERKAH JAYA");
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblLogo.setForeground(SIDEBAR_TEXT);
        JLabel lblRole = new JLabel("Admin Panel");
        lblRole.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblRole.setForeground(SIDEBAR_TEXT_DIM);
        logoText.add(lblLogo);
        logoText.add(lblRole);
        logoPanel.add(lblLogoIcon);
        logoPanel.add(logoText, "grow");
        sidebarTop.add(logoPanel, "growx, gapbottom 20");

        // Separator
        JSeparator sep = new JSeparator();
        sep.setForeground(SIDEBAR_BORDER);
        sidebarTop.add(sep, "growx, gapbottom 16");

        // User info
        String userName = UserSession.getInstance().isLoggedIn()
                ? UserSession.getInstance().getNamaLengkap() : "Admin";
        JLabel lblAvatarText = new JLabel(String.valueOf(userName.charAt(0)).toUpperCase());
        lblAvatarText.setHorizontalAlignment(SwingConstants.CENTER);
        lblAvatarText.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblAvatarText.setForeground(Color.WHITE);
        JPanel avatar = new JPanel(new BorderLayout());
        avatar.setBackground(ACCENT_BLUE);
        avatar.setPreferredSize(new Dimension(38, 38));
        avatar.setMaximumSize(new Dimension(38, 38));
        avatar.setBorder(BorderFactory.createEmptyBorder());
        avatar.add(lblAvatarText);
        // Round avatar via override
        JPanel avatarRound = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ACCENT_BLUE);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        avatarRound.setOpaque(false);
        avatarRound.setPreferredSize(new Dimension(36, 36));
        avatarRound.add(lblAvatarText);

        JPanel userPanel = new JPanel(new MigLayout("insets 8 10 8 10, gap 10", "[][grow]"));
        userPanel.setBackground(SIDEBAR_HOVER);
        userPanel.setBorder(BorderFactory.createLineBorder(SIDEBAR_BORDER, 1));
        userPanel.setOpaque(true);
        // apply rounded border
        JLabel lblUserName = new JLabel(userName);
        lblUserName.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblUserName.setForeground(SIDEBAR_TEXT);
        JLabel lblUserRole = new JLabel("Administrator");
        lblUserRole.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblUserRole.setForeground(SIDEBAR_TEXT_DIM);
        JPanel userInfo = new JPanel(new MigLayout("wrap, insets 0", "[grow]"));
        userInfo.setOpaque(false);
        userInfo.add(lblUserName);
        userInfo.add(lblUserRole);
        userPanel.add(avatarRound, "w 36!, h 36!");
        userPanel.add(userInfo, "grow");
        sidebarTop.add(userPanel, "growx, gapbottom 20");

        // Menu label
        JLabel lblMenuHeader = new JLabel("MENU UTAMA");
        lblMenuHeader.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblMenuHeader.setForeground(SIDEBAR_TEXT_DIM);
        sidebarTop.add(lblMenuHeader, "gapbottom 8");

        // Menu Buttons
        JButton btnHome     = createSidebarButton("home.svg", "Home Dashboard");
        JButton btnBarang   = createSidebarButton("box.svg", "Data Barang");
        JButton btnCustomer = createSidebarButton("users.svg", "Data Customer");
        JButton btnUser     = createSidebarButton("key.svg", "Data User");
        JButton btnLaporan  = createSidebarButton("chart.svg", "Laporan Penjualan");
        JButton btnTransaksi= createSidebarButton("cart.svg", "Buka Transaksi");

        sidebarTop.add(btnHome,     "growx, h 44!, gapbottom 2");
        sidebarTop.add(btnBarang,   "growx, h 44!, gapbottom 2");
        sidebarTop.add(btnCustomer, "growx, h 44!, gapbottom 2");
        sidebarTop.add(btnUser,     "growx, h 44!, gapbottom 2");
        sidebarTop.add(btnLaporan,  "growx, h 44!, gapbottom 2");
        sidebarTop.add(btnTransaksi,"growx, h 44!, gapbottom 20");

        setActiveButton(btnHome);

        // Logout
        JSeparator sep2 = new JSeparator();
        sep2.setForeground(SIDEBAR_BORDER);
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
            public void mouseEntered(java.awt.event.MouseEvent e) { btnLogout.setBackground(new Color(254, 226, 226)); }
            public void mouseExited(java.awt.event.MouseEvent e)  { btnLogout.setBackground(SIDEBAR_BG); }
        });
        sidebarTop.add(btnLogout, "growx, h 44!");

        sidebarPanel.add(sidebarTop, BorderLayout.NORTH);

        // ── MAIN CONTENT ─────────────────────────────────────────────
        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);
        // Removed hardcoded light background to inherit from Dark theme


        mainContentPanel.add(createHomePanel(), "home");
        mainContentPanel.add(new PanelDataBarang(), "barang");
        mainContentPanel.add(new PanelDataCustomer(), "customer");
        mainContentPanel.add(new PanelDataUser(), "user");
        mainContentPanel.add(new LaporanPenjualan(), "laporan");

        rootPanel.add(sidebarPanel, BorderLayout.WEST);
        rootPanel.add(mainContentPanel, BorderLayout.CENTER);
        setContentPane(rootPanel);

        // ── EVENTS ───────────────────────────────────────────────────
        btnHome.addActionListener(e     -> { setActiveButton(btnHome);     cardLayout.show(mainContentPanel, "home"); });
        btnBarang.addActionListener(e   -> { setActiveButton(btnBarang);   cardLayout.show(mainContentPanel, "barang"); });
        btnCustomer.addActionListener(e -> { setActiveButton(btnCustomer); cardLayout.show(mainContentPanel, "customer"); });
        btnUser.addActionListener(e     -> { setActiveButton(btnUser);     cardLayout.show(mainContentPanel, "user"); });
        btnLaporan.addActionListener(e  -> { setActiveButton(btnLaporan);  cardLayout.show(mainContentPanel, "laporan"); });
        btnTransaksi.addActionListener(e-> {
            if (formTransaksi == null || !formTransaksi.isDisplayable()) {
                formTransaksi = new FormTransaksi();
                formTransaksi.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            }
            formTransaksi.setVisible(true);
            formTransaksi.toFront();
        });

        btnLogout.addActionListener(e -> {
            int ok = JOptionPane.showConfirmDialog(this, "Yakin ingin logout?", "Logout", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                if (formTransaksi != null && formTransaksi.isDisplayable()) {
                    formTransaksi.dispose();
                }
                UserSession.getInstance().clearSession();
                new FormLogin().setVisible(true);
                this.dispose();
            }
        });
    }

    private JButton createSidebarButton(String iconName, String label) {
        JButton btn = new JButton(label);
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
                if (btn != activeButton) btn.setBackground(SIDEBAR_HOVER);
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                if (btn != activeButton) btn.setBackground(SIDEBAR_BG);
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
        btn.setBackground(SIDEBAR_ACTIVE);
        btn.setForeground(new Color(37, 99, 235)); // blue-600
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
    }

    private JPanel createHomePanel() {
        JPanel panel = new JPanel(new MigLayout("wrap, fill, insets 35", "[grow]", "[][][][grow]"));
        panel.setOpaque(false);

        // Header
        JLabel lblTitle = new JLabel("Dashboard Overview");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        JLabel lblSub = new JLabel("Ringkasan data toko anda saat ini");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSub.setForeground(new Color(100, 116, 139));
        panel.add(lblTitle, "gapbottom 2");
        panel.add(lblSub, "gapbottom 30");

        // KPI Cards
        JPanel cardsPanel = new JPanel(new MigLayout("fillx, insets 0, gap 16", "[grow][grow][grow]"));
        cardsPanel.setOpaque(false);

        int totalItems = 0, totalCustomers = 0;
        double totalRevenue = 0;
        try (Connection conn = Koneksi.getKoneksi()) {
            if (conn != null) {
                ResultSet r1 = conn.createStatement().executeQuery("SELECT COUNT(*) FROM tb_barang");
                if (r1.next()) totalItems = r1.getInt(1);
                ResultSet r2 = conn.createStatement().executeQuery("SELECT COUNT(*) FROM tb_customer");
                if (r2.next()) totalCustomers = r2.getInt(1);
                ResultSet r3 = conn.createStatement().executeQuery("SELECT COALESCE(SUM(total_bayar),0) FROM tb_penjualan");
                if (r3.next()) totalRevenue = r3.getDouble(1);
            }
        } catch (Exception e) { System.err.println("KPI error: " + e.getMessage()); }

        NumberFormat fmtRp = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        cardsPanel.add(createKpiCard("Total Barang",     String.valueOf(totalItems),        ACCENT_BLUE,  "Item", "box.svg"), "grow");
        cardsPanel.add(createKpiCard("Total Customer",   String.valueOf(totalCustomers),    ACCENT_GREEN, "Pelanggan", "users.svg"), "grow");
        cardsPanel.add(createKpiCard("Total Pendapatan", fmtRp.format(totalRevenue),        ACCENT_AMBER, "Rupiah", "money.svg"), "grow");
        panel.add(cardsPanel, "growx, gapbottom 30");

        // Recent Transactions
        JLabel lblTable = new JLabel("Transaksi Terbaru");
        lblTable.setFont(new Font("Segoe UI", Font.BOLD, 18));
        panel.add(lblTable, "gapbottom 12");

        String[] cols = {"No Faktur", "Tanggal", "Customer", "Total", "Kasir"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        styleTable(table);

        try (Connection conn = Koneksi.getKoneksi()) {
            if (conn != null) {
                String sql = "SELECT p.no_faktur, p.tgl_transaksi, c.nama_customer, p.total_bayar, u.nama_lengkap " +
                             "FROM tb_penjualan p " +
                             "LEFT JOIN tb_customer c ON p.id_customer = c.id_customer " +
                             "LEFT JOIN tb_user u ON p.id_user = u.id_user " +
                             "ORDER BY p.tgl_transaksi DESC, p.id_jual DESC LIMIT 10";
                ResultSet rs = conn.createStatement().executeQuery(sql);
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getString("no_faktur"),
                        rs.getDate("tgl_transaksi"),
                        rs.getString("nama_customer") == null ? "Umum" : rs.getString("nama_customer"),
                        fmtRp.format(rs.getDouble("total_bayar")),
                        rs.getString("nama_lengkap")
                    });
                }
            }
        } catch (Exception e) { System.err.println("Table error: " + e.getMessage()); }

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        panel.add(scroll, "grow, pushy");
        return panel;
    }

    private JPanel createKpiCard(String title, String value, Color accent, String unit, String iconName) {
        JPanel card = new JPanel(new MigLayout("wrap, insets 0", "[grow]")) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        // Removed hardcoded white background
        card.putClientProperty(FlatClientProperties.STYLE, "background: $Panel.background;");

        // Top stripe
        JPanel stripe = new JPanel();
        stripe.setBackground(accent);
        stripe.setPreferredSize(new Dimension(0, 4));
        stripe.putClientProperty(FlatClientProperties.STYLE, "arc: 16;");

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTitle.setForeground(new Color(148, 163, 184)); // Lighter gray
        if (iconName != null) {
            lblTitle.setIcon(new FlatSVGIcon("icons/" + iconName, 18, 18));
            lblTitle.setIconTextGap(8);
        }

        JLabel lblValue = new JLabel(value);
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblValue.putClientProperty(FlatClientProperties.STYLE, "foreground: $Label.foreground;"); // Bright white for visibility

        JLabel lblUnit = new JLabel(unit);
        lblUnit.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblUnit.setForeground(new Color(100, 116, 139));

        card.putClientProperty(FlatClientProperties.STYLE, "arc: 16; background: $Panel.background;");
        card.add(stripe, "growx, h 4!, gapbottom 0, wrap");
        JPanel inner = new JPanel(new MigLayout("wrap, insets 18 22 18 22", "[grow]"));
        inner.setOpaque(false);
        inner.add(lblTitle, "gapbottom 8");
        inner.add(lblValue, "gapbottom 2");
        inner.add(lblUnit);
        card.add(inner, "grow");
        return card;
    }

    private void styleTable(JTable table) {
        table.setRowHeight(30);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setPreferredSize(new Dimension(0, 42));
        table.setIntercellSpacing(new Dimension(0, 0));
        // Relying on FlatMacDarkLaf table styles
    }
}

package com.berkahjaya.ui;

import com.berkahjaya.koneksi.Koneksi;
import com.berkahjaya.util.UserSession;
import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.components.FlatPasswordField;
import com.formdev.flatlaf.extras.components.FlatTextField;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@SuppressWarnings("serial")
public class FormLogin extends JFrame {

    private FlatTextField txtUsername;
    private FlatPasswordField txtPassword;
    private JButton btnLogin;

    public FormLogin() {
        initComponents();
    }

    private void initComponents() {
        setTitle("Login - Toko Berkah Jaya");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel rootPanel = new JPanel(new BorderLayout());
        rootPanel.setBackground(UIManager.getColor("Panel.background"));

        // --- LEFT PANEL (Modern Glowing Gradient Branding) ---
        JPanel leftPanel = new JPanel(new MigLayout("wrap, insets 40, align center center", "[grow]")) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Base bright blue background
                g2d.setColor(new Color(37, 99, 235)); // blue-600

                // Top-left glow (Lighter blue)
                RadialGradientPaint glow1 = new RadialGradientPaint(
                        new Point(0, 0), 500,
                        new float[]{0f, 1f},
                        new Color[]{new Color(96, 165, 250, 150), new Color(96, 165, 250, 0)}
                );
                g2d.setPaint(glow1);
                g2d.fillRect(0, 0, getWidth(), getHeight());

                // Bottom-right glow (Indigo)
                RadialGradientPaint glow2 = new RadialGradientPaint(
                        new Point(getWidth(), getHeight()), 600,
                        new float[]{0f, 1f},
                        new Color[]{new Color(99, 102, 241, 150), new Color(99, 102, 241, 0)}
                );
                g2d.setPaint(glow2);
                g2d.fillRect(0, 0, getWidth(), getHeight());

                // Overlay grid pattern (subtle)
                g2d.setColor(new Color(255, 255, 255, 10));
                for(int i = 0; i < getWidth(); i += 40) {
                    g2d.drawLine(i, 0, i, getHeight());
                }
                for(int i = 0; i < getHeight(); i += 40) {
                    g2d.drawLine(0, i, getWidth(), i);
                }

                g2d.dispose();
            }
        };
        leftPanel.setPreferredSize(new Dimension(450, 600));
        leftPanel.setOpaque(false);

        // Store icon inside a glassmorphic container
        JPanel iconPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(new Color(255, 255, 255, 20));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                g2d.setColor(new Color(255, 255, 255, 40));
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 30, 30);
                g2d.dispose();
            }
        };
        iconPanel.setOpaque(false);
        iconPanel.setPreferredSize(new Dimension(100, 100));
        JLabel lblIcon = new JLabel("🏪", SwingConstants.CENTER);
        lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 50));
        iconPanel.add(lblIcon, BorderLayout.CENTER);

        JLabel lblBrandTitle = new JLabel("Toko Berkah Jaya");
        lblBrandTitle.setFont(new Font("Segoe UI", Font.BOLD, 32));
        lblBrandTitle.setForeground(Color.WHITE);

        JLabel lblBrandSub = new JLabel("Sistem Manajemen Retail Modern");
        lblBrandSub.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lblBrandSub.setForeground(new Color(219, 234, 254)); // blue-100

        JLabel lblTagline = new JLabel("<html><div style='text-align: center;'>Tingkatkan efisiensi bisnis Anda dengan<br>solusi kasir dan inventaris cerdas.</div></html>");
        lblTagline.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblTagline.setForeground(new Color(224, 231, 255)); // indigo-100

        // Feature highlights with better styling
        JPanel featurePanel = new JPanel(new MigLayout("wrap, gapy 15", "[grow]"));
        featurePanel.setOpaque(false);
        featurePanel.add(createFeatureLabel("📦", "Manajemen Stok Cerdas", "Pantau persediaan barang real-time"));
        featurePanel.add(createFeatureLabel("⚡", "Transaksi Super Cepat", "Sistem kasir responsif & akurat"));
        featurePanel.add(createFeatureLabel("📈", "Analitik Penjualan", "Laporan harian komprehensif"));

        leftPanel.add(iconPanel, "center, gapbottom 20, w 100!, h 100!");
        leftPanel.add(lblBrandTitle, "center, gapbottom 5");
        leftPanel.add(lblBrandSub, "center, gapbottom 30");
        leftPanel.add(lblTagline, "center, gapbottom 40");
        leftPanel.add(featurePanel, "center");

        // --- RIGHT PANEL (Modern Login Form) ---
        JPanel rightPanel = new JPanel(new MigLayout("wrap, insets 40 70 40 70, align center center", "[grow, fill]"));
        
        // Welcome Header
        JLabel lblGreeting = new JLabel("👋 Selamat Datang Kembali");
        lblGreeting.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblGreeting.putClientProperty(FlatClientProperties.STYLE, "foreground: $Label.foreground;");

        JLabel lblInstruction = new JLabel("Silakan masuk menggunakan akun Anda");
        lblInstruction.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblInstruction.putClientProperty(FlatClientProperties.STYLE, "foreground: $Label.disabledForeground;");

        // Card Panel for Form (Subtle Outline / Background)
        JPanel formCard = new JPanel(new MigLayout("wrap, insets 35 30 35 30, gapy 15", "[grow, fill]")) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Get theme colors safely
                Color bgColor = UIManager.getColor("Component.background");
                if (bgColor == null) bgColor = Color.WHITE;
                g2d.setColor(bgColor);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);
                
                // Subtle border
                Color borderColor = UIManager.getColor("Component.borderColor");
                if (borderColor == null) borderColor = new Color(200, 200, 200);
                g2d.setColor(borderColor);
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 24, 24);
                g2d.dispose();
            }
        };
        formCard.setOpaque(false);

        // Username Field
        JLabel lblUsername = new JLabel("Username");
        lblUsername.setFont(new Font("Segoe UI", Font.BOLD, 13));
        txtUsername = new FlatTextField();
        txtUsername.setPlaceholderText("Masukkan username anda");
        txtUsername.putClientProperty(FlatClientProperties.STYLE,
                "margin: 12, 16, 12, 16; arc: 15; font: +1; " +
                "showClearButton: true;");

        // Password Field
        JLabel lblPassword = new JLabel("Password");
        lblPassword.setFont(new Font("Segoe UI", Font.BOLD, 13));
        txtPassword = new FlatPasswordField();
        txtPassword.setPlaceholderText("Masukkan password anda");
        txtPassword.putClientProperty(FlatClientProperties.STYLE,
                "showRevealButton: true; margin: 12, 16, 12, 16; arc: 15; font: +1;");

        // Modern Login Button (Pill shape, solid accent)
        btnLogin = new JButton("Masuk ke Sistem");
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.putClientProperty(FlatClientProperties.STYLE,
                "arc: 999; margin: 14, 20, 14, 20; font: bold +2; " +
                "background: #4F46E5; foreground: #ffffff; borderWidth: 0; " +
                "focusWidth: 0; innerFocusWidth: 0;");
        
        // Hover effect for button
        btnLogin.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (btnLogin.isEnabled()) {
                    btnLogin.setBackground(new Color(67, 56, 202)); // indigo-700
                }
            }
            @Override
            public void mouseExited(MouseEvent e) {
                if (btnLogin.isEnabled()) {
                    btnLogin.setBackground(new Color(79, 70, 229)); // indigo-600
                }
            }
        });

        btnLogin.addActionListener(e -> doLogin());

        formCard.add(lblUsername, "gapbottom 4");
        formCard.add(txtUsername, "gapbottom 15");
        formCard.add(lblPassword, "gapbottom 4");
        formCard.add(txtPassword, "gapbottom 25");
        formCard.add(btnLogin, "h 50!");

        // Footer
        JLabel lblFooter = new JLabel("© 2026 Toko Berkah Jaya. Version 2.0");
        lblFooter.setHorizontalAlignment(SwingConstants.CENTER);
        lblFooter.putClientProperty(FlatClientProperties.STYLE,
                "foreground: $Label.disabledForeground; font: -1;");

        // Build Right Panel
        rightPanel.add(lblGreeting, "gapbottom 8");
        rightPanel.add(lblInstruction, "gapbottom 35");
        rightPanel.add(formCard, "growx, gapbottom 40");
        rightPanel.add(lblFooter, "gaptop push"); // push to bottom

        rootPanel.add(leftPanel, BorderLayout.WEST);
        rootPanel.add(rightPanel, BorderLayout.CENTER);

        setContentPane(rootPanel);
        getRootPane().setDefaultButton(btnLogin);

        // Focus username on open
        SwingUtilities.invokeLater(() -> txtUsername.requestFocusInWindow());
    }

    private JPanel createFeatureLabel(String icon, String title, String desc) {
        JPanel pnl = new JPanel(new MigLayout("insets 0, gapx 18", "[][grow]"));
        pnl.setOpaque(false);

        JLabel lblIcon = new JLabel(icon);
        lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTitle.setForeground(Color.WHITE);

        JLabel lblDesc = new JLabel(desc);
        lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblDesc.setForeground(new Color(224, 231, 255)); // indigo-100

        JPanel textPnl = new JPanel(new MigLayout("insets 0, gapy 2", "[grow]"));
        textPnl.setOpaque(false);
        textPnl.add(lblTitle, "wrap");
        textPnl.add(lblDesc);

        pnl.add(lblIcon, "aligny top, gaptop 2");
        pnl.add(textPnl);

        return pnl;
    }

    private void doLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Username dan Password tidak boleh kosong!",
                    "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Disable button saat proses login
        btnLogin.setEnabled(false);
        btnLogin.setText("Memproses...");

        try (Connection conn = Koneksi.getKoneksi();
             PreparedStatement pst = conn.prepareStatement(
                     "SELECT * FROM tb_user WHERE username = ? AND password = ?")) {

            pst.setString(1, username);
            pst.setString(2, password);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    int idUser = rs.getInt("id_user");
                    String namaLengkap = rs.getString("nama_lengkap");
                    String level = rs.getString("level");

                    UserSession.getInstance().setSession(idUser, username, namaLengkap, level);

                    if ("admin".equals(level)) {
                        new DashboardAdmin().setVisible(true);
                    } else {
                        new DashboardKasir().setVisible(true);
                    }

                    this.dispose();
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Username atau Password salah!",
                            "Login Gagal", JOptionPane.ERROR_MESSAGE);
                    txtPassword.setText("");
                    txtPassword.requestFocusInWindow();
                }
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Database Error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            btnLogin.setEnabled(true);
            btnLogin.setText("Masuk ke Sistem");
        }
    }
}

package com.berkahjaya.koneksi;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class Koneksi {
    private static final String URL = "jdbc:mysql://localhost:3306/berkah_jaya";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    /**
     * Membuat dan mengembalikan koneksi database BARU setiap kali dipanggil.
     * Gunakan dengan try-with-resources agar koneksi otomatis ditutup setelah selesai.
     * 
     * Contoh penggunaan:
     *   try (Connection conn = Koneksi.getKoneksi()) {
     *       // operasi database
     *   }
     */
    public static Connection getKoneksi() {
        try {
            DriverManager.registerDriver(new com.mysql.cj.jdbc.Driver());
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
            return conn;
        } catch (SQLException e) {
            System.err.println("Error membuat koneksi: " + e.getMessage());
            JOptionPane.showMessageDialog(null,
                    "Gagal terkoneksi ke database.\nPastikan MySQL berjalan.\n\nError: " + e.getMessage(),
                    "Koneksi Gagal", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }
}

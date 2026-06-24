package com.berkahjaya;

import com.berkahjaya.koneksi.Koneksi;
import java.sql.Connection;
import java.sql.Statement;

public class SeedDatabase {
    public static void main(String[] args) {
        try (Connection conn = Koneksi.getKoneksi();
             Statement stmt = conn.createStatement()) {
            
            System.out.println("Memulai proses penambahan data...");

            // Insert Kategori
            String[] insertKategori = {
                "INSERT IGNORE INTO tb_kategori (id_kategori, nama_kategori) VALUES (1, 'Sembako')",
                "INSERT IGNORE INTO tb_kategori (id_kategori, nama_kategori) VALUES (2, 'Minuman')",
                "INSERT IGNORE INTO tb_kategori (id_kategori, nama_kategori) VALUES (3, 'Kebutuhan Mandi')"
            };

            for (String sql : insertKategori) {
                try {
                    stmt.executeUpdate(sql);
                } catch (Exception e) {
                    System.out.println("Skip kategori: " + e.getMessage());
                }
            }

            // Insert Barang (Items)
            String[] insertBarang = {
                "INSERT IGNORE INTO tb_barang (id_barang, nama_barang, id_kategori, satuan, harga_jual, stok) VALUES ('BRG001', 'Beras Sania 5Kg', 1, 'Karung', 70000, 50)",
                "INSERT IGNORE INTO tb_barang (id_barang, nama_barang, id_kategori, satuan, harga_jual, stok) VALUES ('BRG002', 'Minyak Goreng Bimoli 2L', 1, 'Pcs', 35000, 100)",
                "INSERT IGNORE INTO tb_barang (id_barang, nama_barang, id_kategori, satuan, harga_jual, stok) VALUES ('BRG003', 'Gula Pasir Gulaku 1Kg', 1, 'Pcs', 16000, 200)",
                "INSERT IGNORE INTO tb_barang (id_barang, nama_barang, id_kategori, satuan, harga_jual, stok) VALUES ('BRG004', 'Kopi Kapal Api Mix 1 Renceng', 2, 'Renceng', 12000, 150)",
                "INSERT IGNORE INTO tb_barang (id_barang, nama_barang, id_kategori, satuan, harga_jual, stok) VALUES ('BRG005', 'Mie Instan Indomie Goreng', 1, 'Pcs', 3000, 500)",
                "INSERT IGNORE INTO tb_barang (id_barang, nama_barang, id_kategori, satuan, harga_jual, stok) VALUES ('BRG006', 'Teh Pucuk Harum 350ml', 2, 'Botol', 4000, 120)",
                "INSERT IGNORE INTO tb_barang (id_barang, nama_barang, id_kategori, satuan, harga_jual, stok) VALUES ('BRG007', 'Susu Kental Manis Frisian Flag', 2, 'Kaleng', 13000, 80)",
                "INSERT IGNORE INTO tb_barang (id_barang, nama_barang, id_kategori, satuan, harga_jual, stok) VALUES ('BRG008', 'Kecap Bango 600ml', 1, 'Pcs', 24000, 60)",
                "INSERT IGNORE INTO tb_barang (id_barang, nama_barang, id_kategori, satuan, harga_jual, stok) VALUES ('BRG009', 'Sabun Mandi Lifebuoy', 3, 'Pcs', 4500, 150)",
                "INSERT IGNORE INTO tb_barang (id_barang, nama_barang, id_kategori, satuan, harga_jual, stok) VALUES ('BRG010', 'Pasta Gigi Pepsodent 190g', 3, 'Pcs', 15000, 90)"
            };

            for (String sql : insertBarang) {
                try {
                    stmt.executeUpdate(sql);
                } catch (Exception e) {
                    System.out.println("Skip barang: " + e.getMessage());
                }
            }
            System.out.println("Data Barang berhasil ditambahkan.");

            // Insert Customer
            String[] insertCustomer = {
                "INSERT IGNORE INTO tb_customer (id_customer, nama_customer, telepon, alamat) VALUES ('CUST001', 'Budi Santoso', '081234567890', 'Jl. Merdeka No. 1, Jakarta')",
                "INSERT IGNORE INTO tb_customer (id_customer, nama_customer, telepon, alamat) VALUES ('CUST002', 'Siti Aminah', '081987654321', 'Jl. Sudirman No. 2, Bandung')",
                "INSERT IGNORE INTO tb_customer (id_customer, nama_customer, telepon, alamat) VALUES ('CUST003', 'Andi Wijaya', '085612345678', 'Jl. Diponegoro No. 3, Surabaya')",
                "INSERT IGNORE INTO tb_customer (id_customer, nama_customer, telepon, alamat) VALUES ('CUST004', 'Dewi Lestari', '082187654321', 'Jl. Gajah Mada No. 4, Semarang')",
                "INSERT IGNORE INTO tb_customer (id_customer, nama_customer, telepon, alamat) VALUES ('CUST005', 'Agus Pratama', '081312345678', 'Jl. Pahlawan No. 5, Yogyakarta')"
            };

            for (String sql : insertCustomer) {
                try {
                    stmt.executeUpdate(sql);
                } catch (Exception e) {
                    System.out.println("Skip customer: " + e.getMessage());
                }
            }
            System.out.println("Data Customer berhasil ditambahkan.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

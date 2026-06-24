CREATE DATABASE IF NOT EXISTS berkah_jaya;
USE berkah_jaya;

CREATE TABLE IF NOT EXISTS tb_customer (
    id_customer VARCHAR(10) PRIMARY KEY,
    nama_customer VARCHAR(100) NOT NULL,
    alamat TEXT,
    telepon VARCHAR(15)
);

CREATE TABLE IF NOT EXISTS tb_user (
    id_user INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    password VARCHAR(255) NOT NULL,
    nama_lengkap VARCHAR(100) NOT NULL,
    level ENUM('admin', 'kasir') NOT NULL
);

CREATE TABLE IF NOT EXISTS tb_kategori (
    id_kategori INT PRIMARY KEY AUTO_INCREMENT,
    nama_kategori VARCHAR(50) NOT NULL
);

CREATE TABLE IF NOT EXISTS tb_barang (
    id_barang VARCHAR(10) PRIMARY KEY,
    id_kategori INT,
    nama_barang VARCHAR(100) NOT NULL,
    satuan VARCHAR(20),
    harga_jual DOUBLE NOT NULL,
    stok INT NOT NULL,
    FOREIGN KEY (id_kategori) REFERENCES tb_kategori(id_kategori)
);

CREATE TABLE IF NOT EXISTS tb_penjualan (
    id_jual INT PRIMARY KEY AUTO_INCREMENT,
    no_faktur VARCHAR(20) NOT NULL,
    tgl_transaksi DATE NOT NULL,
    id_customer VARCHAR(10),
    total_bayar DOUBLE NOT NULL,
    id_user INT,
    FOREIGN KEY (id_customer) REFERENCES tb_customer(id_customer),
    FOREIGN KEY (id_user) REFERENCES tb_user(id_user)
);

CREATE TABLE IF NOT EXISTS tb_detail_penjualan (
    id_detail INT PRIMARY KEY AUTO_INCREMENT,
    id_jual INT,
    id_barang VARCHAR(10),
    harga_satuan DOUBLE NOT NULL,
    jumlah_beli INT NOT NULL,
    subtotal DOUBLE NOT NULL,
    FOREIGN KEY (id_jual) REFERENCES tb_penjualan(id_jual) ON DELETE CASCADE,
    FOREIGN KEY (id_barang) REFERENCES tb_barang(id_barang)
);

-- Insert dummy data for testing
INSERT IGNORE INTO tb_kategori (id_kategori, nama_kategori) VALUES 
(1, 'Elektronik'), 
(2, 'Pakaian'), 
(3, 'Makanan');

INSERT IGNORE INTO tb_barang (id_barang, id_kategori, nama_barang, satuan, harga_jual, stok) VALUES 
('BRG001', 1, 'TV Samsung 32 Inch', 'Unit', 2500000, 10),
('BRG002', 1, 'Kipas Angin Maspion', 'Unit', 350000, 25),
('BRG003', 2, 'Kemeja Pria M', 'Pcs', 150000, 50),
('BRG004', 3, 'Beras Sania 5Kg', 'Sak', 75000, 100);

INSERT IGNORE INTO tb_customer (id_customer, nama_customer, alamat, telepon) VALUES 
('CUST001', 'Budi Santoso', 'Jl. Merdeka No. 1', '081234567890'),
('CUST002', 'Siti Aminah', 'Jl. Jend. Sudirman No. 10', '085678901234');

INSERT IGNORE INTO tb_user (id_user, username, password, nama_lengkap, level) VALUES 
(1, 'admin', 'admin123', 'Administrator', 'admin');

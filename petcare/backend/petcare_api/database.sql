CREATE DATABASE IF NOT EXISTS petcare CHARACTER SET utf8mb4;
USE petcare;

CREATE TABLE users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nama VARCHAR(100) NOT NULL,
  email VARCHAR(100) NOT NULL UNIQUE,
  phone VARCHAR(20) UNIQUE,
  password VARCHAR(255) NOT NULL,
  role ENUM('customer','admin') DEFAULT 'customer',
  token VARCHAR(64),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE services (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nama VARCHAR(100) NOT NULL,
  kategori VARCHAR(30) NOT NULL,          -- penitipan | perawatan
  deskripsi TEXT,
  harga INT NOT NULL,
  satuan VARCHAR(20) DEFAULT 'hari',      -- hari | layanan
  fasilitas VARCHAR(255)                  -- dipisah koma
);

CREATE TABLE reservations (
  id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT NOT NULL,
  service_id INT NOT NULL,
  nama_pemilik VARCHAR(100),
  jenis_hewan VARCHAR(20),
  nama_hewan VARCHAR(60),
  tgl_mulai DATE,
  tgl_selesai DATE,
  catatan TEXT,
  total INT,
  status ENUM('menunggu','diterima','berlangsung','selesai') DEFAULT 'menunggu',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id),
  FOREIGN KEY (service_id) REFERENCES services(id)
);

-- Password kedua akun di bawah: "password"
INSERT INTO users (nama,email,phone,password,role) VALUES
('Admin PetCare','admin@petcare.com','081200000000','$2y$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi','admin'),
('Rina Putri','rina@email.com','081211112222','$2y$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi','customer');

INSERT INTO services (nama,kategori,deskripsi,harga,satuan,fasilitas) VALUES
('Penitipan Kucing','penitipan','Kandang nyaman ber-AC dengan pengawasan petugas berpengalaman.',50000,'hari','Kandang ber-AC,Makan 2x sehari,Laporan foto harian'),
('Penitipan Anjing','penitipan','Area bermain luas, jalan sore, dan dokter hewan jaga.',75000,'hari','Kandang ber-AC,Jalan sore,Makan 2x sehari,Dokter jaga'),
('Grooming Lengkap','perawatan','Mandi, potong kuku, dan gunting bulu oleh groomer profesional.',120000,'layanan','Mandi,Potong kuku,Gunting bulu'),
('Mandi dan Pembersihan','perawatan','Mandi dengan sampo khusus dan pembersihan telinga.',60000,'layanan','Sampo khusus,Bersih telinga,Pengering bulu');

INSERT INTO reservations (user_id,service_id,nama_pemilik,jenis_hewan,nama_hewan,tgl_mulai,tgl_selesai,catatan,total,status) VALUES
(2,2,'Rina Putri','Anjing','Bruno','2026-12-20','2026-12-23','Alergi ayam',225000,'menunggu'),
(2,3,'Rina Putri','Kucing','Mochi','2026-12-18','2026-12-18','',120000,'diterima');

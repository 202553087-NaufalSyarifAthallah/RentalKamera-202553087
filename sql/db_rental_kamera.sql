-- UAS Praktek PBO (SOB213) - Varian Rental Kamera (NIM 202553087, digit akhir 7)
-- Database: Microsoft SQL Server (5 tabel: petugas, penyewa, perlengkapan, penyewaan, detail_penyewaan)

IF DB_ID(N'db_rental_kamera') IS NULL
BEGIN
    CREATE DATABASE db_rental_kamera;
END
GO

USE db_rental_kamera;
GO

IF OBJECT_ID(N'dbo.detail_penyewaan', N'U') IS NOT NULL DROP TABLE dbo.detail_penyewaan;
IF OBJECT_ID(N'dbo.penyewaan', N'U') IS NOT NULL DROP TABLE dbo.penyewaan;
IF OBJECT_ID(N'dbo.perlengkapan', N'U') IS NOT NULL DROP TABLE dbo.perlengkapan;
IF OBJECT_ID(N'dbo.penyewa', N'U') IS NOT NULL DROP TABLE dbo.penyewa;
IF OBJECT_ID(N'dbo.petugas', N'U') IS NOT NULL DROP TABLE dbo.petugas;
GO

CREATE TABLE dbo.petugas (
    id       INT IDENTITY(1,1) PRIMARY KEY,
    username VARCHAR(30)   NOT NULL UNIQUE,
    password VARCHAR(100)  NOT NULL,
    nama     NVARCHAR(100) NOT NULL
);

CREATE TABLE dbo.penyewa (
    id        INT IDENTITY(1,1) PRIMARY KEY,
    kode      VARCHAR(20)   NOT NULL UNIQUE,
    nama      NVARCHAR(100) NOT NULL,
    no_hp     VARCHAR(20)   NOT NULL,
    jenis     VARCHAR(20)   NOT NULL, -- 'MAHASISWA' | 'UMUM'
    identitas VARCHAR(50)   NOT NULL, -- NIM/Prodi untuk Mahasiswa, NIK/Alamat untuk Umum
    CONSTRAINT chk_penyewa_jenis CHECK (jenis IN ('MAHASISWA', 'UMUM'))
);

CREATE TABLE dbo.perlengkapan (
    id          INT IDENTITY(1,1) PRIMARY KEY,
    kode        VARCHAR(20)   NOT NULL UNIQUE,
    nama        NVARCHAR(100) NOT NULL,
    jenis       VARCHAR(20)   NOT NULL, -- 'KAMERA' | 'AKSESORI'
    stok        INT           NOT NULL DEFAULT 0,
    tarif_hari  DECIMAL(14,2) NOT NULL,
    CONSTRAINT chk_perlengkapan_jenis CHECK (jenis IN ('KAMERA', 'AKSESORI')),
    CONSTRAINT chk_perlengkapan_stok  CHECK (stok >= 0),
    CONSTRAINT chk_perlengkapan_tarif CHECK (tarif_hari > 0)
);

CREATE TABLE dbo.penyewaan (
    no_transaksi VARCHAR(20)   PRIMARY KEY,
    tanggal_sewa DATE          NOT NULL,
    id_penyewa   INT           NOT NULL,
    id_petugas   INT           NOT NULL,
    status       VARCHAR(20)   NOT NULL DEFAULT 'DISEWA', -- 'DISEWA' | 'KEMBALI'
    total_sewa   DECIMAL(14,2) NOT NULL DEFAULT 0,
    total_denda  DECIMAL(14,2) NOT NULL DEFAULT 0,
    CONSTRAINT chk_penyewaan_status CHECK (status IN ('DISEWA', 'KEMBALI')),
    CONSTRAINT fk_penyewaan_penyewa FOREIGN KEY (id_penyewa) REFERENCES dbo.penyewa(id),
    CONSTRAINT fk_penyewaan_petugas FOREIGN KEY (id_petugas) REFERENCES dbo.petugas(id)
);

CREATE TABLE dbo.detail_penyewaan (
    id              INT IDENTITY(1,1) PRIMARY KEY,
    no_transaksi    VARCHAR(20)   NOT NULL,
    id_perlengkapan INT           NOT NULL,
    jumlah          INT           NOT NULL,
    tgl_kembali     DATE          NULL,
    denda           DECIMAL(14,2) NOT NULL DEFAULT 0,
    CONSTRAINT chk_detail_jumlah CHECK (jumlah > 0),
    CONSTRAINT fk_detail_penyewaan FOREIGN KEY (no_transaksi) REFERENCES dbo.penyewaan(no_transaksi),
    CONSTRAINT fk_detail_perlengkapan FOREIGN KEY (id_perlengkapan) REFERENCES dbo.perlengkapan(id)
);
GO

-- Data awal petugas (login: admin / admin123)
INSERT INTO dbo.petugas (username, password, nama) VALUES
    ('admin', 'admin123', N'Administrator Studio'),
    ('kasir', 'kasir123', N'Rani Putri');

-- Data awal penyewa (5 baris minimum -> 6 baris)
INSERT INTO dbo.penyewa (kode, nama, no_hp, jenis, identitas) VALUES
    ('PW-001', N'Budi Santoso',   '081234560001', 'MAHASISWA', N'202553001 / Sistem Informasi'),
    ('PW-002', N'Siti Aminah',    '081234560002', 'MAHASISWA', N'202553014 / Teknik Informatika'),
    ('PW-003', N'Dimas Pratama',  '081234560003', 'MAHASISWA', N'202553022 / Ilmu Komunikasi'),
    ('PW-004', N'Andi Wijaya',    '081234560004', 'UMUM',      N'3319010101900001 / Kudus'),
    ('PW-005', N'Nadia Kusuma',   '081234560005', 'UMUM',      N'3319020202920002 / Jepara'),
    ('PW-006', N'Fajar Hidayat',  '081234560006', 'UMUM',      N'3319030303950003 / Pati');

-- Data awal perlengkapan (5 baris minimum -> 6 baris)
INSERT INTO dbo.perlengkapan (kode, nama, jenis, stok, tarif_hari) VALUES
    ('KM-001', N'Sony Alpha A6400 Kit',     'KAMERA',   4, 150000.00),
    ('KM-002', N'Canon EOS R50 Body',       'KAMERA',   3, 175000.00),
    ('KM-003', N'Fujifilm X-T30 II',        'KAMERA',   2, 185000.00),
    ('AK-001', N'Tripod Carbon Fiber',      'AKSESORI', 8,  35000.00),
    ('AK-002', N'Mic Wireless Boya Dual',   'AKSESORI', 6,  45000.00),
    ('AK-003', N'Lensa Fix 50mm f/1.8',     'AKSESORI', 5,  60000.00);

-- Data awal transaksi contoh (3 transaksi)
INSERT INTO dbo.penyewaan (no_transaksi, tanggal_sewa, id_penyewa, id_petugas, status, total_sewa, total_denda) VALUES
    ('SW-20261201-001', '2026-12-01', 1, 1, 'KEMBALI', 166500.00, 25000.00),
    ('SW-20261205-002', '2026-12-05', 4, 1, 'KEMBALI', 235000.00,     0.00),
    ('SW-20261215-003', '2026-12-15', 2, 2, 'DISEWA',  135000.00,     0.00);

INSERT INTO dbo.detail_penyewaan (no_transaksi, id_perlengkapan, jumlah, tgl_kembali, denda) VALUES
    ('SW-20261201-001', 1, 1, '2026-12-05', 25000.00),
    ('SW-20261201-001', 4, 1, '2026-12-05',     0.00),
    ('SW-20261205-002', 2, 1, '2026-12-09',     0.00),
    ('SW-20261205-002', 6, 1, '2026-12-09',     0.00),
    ('SW-20261215-003', 1, 1, NULL,             0.00);
GO

SELECT COUNT(*) AS jml_petugas FROM dbo.petugas;
SELECT COUNT(*) AS jml_penyewa FROM dbo.penyewa;
SELECT COUNT(*) AS jml_perlengkapan FROM dbo.perlengkapan;
SELECT COUNT(*) AS jml_penyewaan FROM dbo.penyewaan;
GO

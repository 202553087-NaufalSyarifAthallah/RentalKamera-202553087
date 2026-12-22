package rentalkamera.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import rentalkamera.model.Aksesori;
import rentalkamera.model.DetailPenyewaan;
import rentalkamera.model.Kamera;
import rentalkamera.model.Penyewaan;
import rentalkamera.model.Perlengkapan;
import rentalkamera.util.Koneksi;

/**
 * DAO Transaksi master-detail dengan setAutoCommit(false), commit, dan rollback.
 * Juga menyediakan query Laporan L1 (bukti transaksi) dan L2 (rekap periode JOIN 3+ tabel).
 */
public class PenyewaanDao {

    public void simpanTransaksi(Penyewaan trx) throws SQLException {
        String sqlHeader = "INSERT INTO dbo.penyewaan "
                + "(no_transaksi, tanggal_sewa, id_penyewa, id_petugas, status, total_sewa, total_denda) "
                + "VALUES (?, ?, ?, ?, 'DISEWA', ?, 0)";
        String sqlDetail = "INSERT INTO dbo.detail_penyewaan "
                + "(no_transaksi, id_perlengkapan, jumlah, tgl_kembali, denda) VALUES (?, ?, ?, NULL, 0)";
        String sqlStok = "UPDATE dbo.perlengkapan SET stok = stok - ? WHERE id = ? AND stok >= ?";

        Connection conn = null;
        try {
            conn = Koneksi.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sqlHeader)) {
                ps.setString(1, trx.getNoTransaksi());
                ps.setDate(2, Date.valueOf(trx.getTanggalSewa()));
                ps.setInt(3, trx.getPenyewa().getId());
                ps.setInt(4, trx.getPetugas().getId());
                ps.setDouble(5, trx.getTotalSewa());
                ps.executeUpdate();
            }

            try (PreparedStatement psDet = conn.prepareStatement(sqlDetail);
                    PreparedStatement psStok = conn.prepareStatement(sqlStok)) {
                for (DetailPenyewaan d : trx.getDaftarDetail()) {
                    psStok.setInt(1, d.getJumlah());
                    psStok.setInt(2, d.getPerlengkapan().getId());
                    psStok.setInt(3, d.getJumlah());
                    int updated = psStok.executeUpdate();
                    if (updated == 0) {
                        throw new SQLException("Stok tidak mencukupi untuk " + d.getPerlengkapan().getNama());
                    }

                    psDet.setString(1, trx.getNoTransaksi());
                    psDet.setInt(2, d.getPerlengkapan().getId());
                    psDet.setInt(3, d.getJumlah());
                    psDet.executeUpdate();
                }
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) { }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) { }
            }
        }
    }

    public List<DetailPenyewaan> getDetailByTransaksi(String noTransaksi) throws SQLException {
        String sql = "SELECT d.id, d.jumlah, d.tgl_kembali, d.denda, "
                + "p.id AS pid, p.kode, p.nama, p.jenis, p.stok, p.tarif_hari "
                + "FROM dbo.detail_penyewaan d "
                + "INNER JOIN dbo.perlengkapan p ON d.id_perlengkapan = p.id "
                + "WHERE d.no_transaksi = ?";
        List<DetailPenyewaan> list = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, noTransaksi);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int pid = rs.getInt("pid");
                    String kode = rs.getString("kode");
                    String nama = rs.getString("nama");
                    String jenis = rs.getString("jenis");
                    int stok = rs.getInt("stok");
                    double tarif = rs.getDouble("tarif_hari");
                    Perlengkapan item = "KAMERA".equalsIgnoreCase(jenis)
                            ? new Kamera(pid, kode, nama, stok, tarif)
                            : new Aksesori(pid, kode, nama, stok, tarif);

                    DetailPenyewaan d = new DetailPenyewaan(item, rs.getInt("jumlah"));
                    d.setId(rs.getInt("id"));
                    Date tgl = rs.getDate("tgl_kembali");
                    if (tgl != null) {
                        d.setTglKembali(tgl.toLocalDate());
                    }
                    d.setDenda(rs.getDouble("denda"));
                    list.add(d);
                }
            }
        }
        return list;
    }

    public void prosesPengembalian(String noTransaksi, LocalDate tglKembali,
            List<DetailPenyewaan> details, double totalDenda) throws SQLException {
        String sqlHeader = "UPDATE dbo.penyewaan SET status = 'KEMBALI', total_denda = ? WHERE no_transaksi = ?";
        String sqlDetail = "UPDATE dbo.detail_penyewaan SET tgl_kembali = ?, denda = ? WHERE id = ?";
        String sqlStok = "UPDATE dbo.perlengkapan SET stok = stok + ? WHERE id = ?";

        Connection conn = null;
        try {
            conn = Koneksi.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sqlHeader)) {
                ps.setDouble(1, totalDenda);
                ps.setString(2, noTransaksi);
                ps.executeUpdate();
            }

            try (PreparedStatement psDet = conn.prepareStatement(sqlDetail);
                    PreparedStatement psStok = conn.prepareStatement(sqlStok)) {
                for (DetailPenyewaan d : details) {
                    psDet.setDate(1, Date.valueOf(tglKembali));
                    psDet.setDouble(2, d.getDenda());
                    psDet.setInt(3, d.getId());
                    psDet.executeUpdate();

                    psStok.setInt(1, d.getJumlah());
                    psStok.setInt(2, d.getPerlengkapan().getId());
                    psStok.executeUpdate();
                }
            }
            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ignored) { }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) { }
            }
        }
    }

    public List<Object[]> getDaftarTransaksi() throws SQLException {
        String sql = "SELECT s.no_transaksi, s.tanggal_sewa, p.nama AS nama_penyewa, p.jenis, "
                + "s.status, s.total_sewa, s.total_denda "
                + "FROM dbo.penyewaan s "
                + "INNER JOIN dbo.penyewa p ON s.id_penyewa = p.id "
                + "ORDER BY s.tanggal_sewa DESC, s.no_transaksi DESC";
        List<Object[]> rows = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(new Object[] {
                        rs.getString("no_transaksi"),
                        rs.getDate("tanggal_sewa").toString(),
                        rs.getString("nama_penyewa"),
                        rs.getString("jenis"),
                        rs.getString("status"),
                        rs.getDouble("total_sewa"),
                        rs.getDouble("total_denda")
                });
            }
        }
        return rows;
    }

    /** Query L1: bukti penyewaan per nomor transaksi (JOIN 4 tabel). */
    public List<Object[]> getBuktiTransaksi(String noTransaksi) throws SQLException {
        String sql = "SELECT s.no_transaksi, s.tanggal_sewa, pw.nama AS penyewa, pw.jenis AS jenis_penyewa, "
                + "pt.nama AS petugas, s.status, s.total_sewa, s.total_denda, "
                + "pl.kode, pl.nama AS perlengkapan, pl.jenis AS jenis_alat, d.jumlah, d.tgl_kembali, d.denda "
                + "FROM dbo.penyewaan s "
                + "INNER JOIN dbo.penyewa pw ON s.id_penyewa = pw.id "
                + "INNER JOIN dbo.petugas pt ON s.id_petugas = pt.id "
                + "INNER JOIN dbo.detail_penyewaan d ON s.no_transaksi = d.no_transaksi "
                + "INNER JOIN dbo.perlengkapan pl ON d.id_perlengkapan = pl.id "
                + "WHERE s.no_transaksi = ?";
        List<Object[]> rows = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, noTransaksi);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[] {
                            rs.getString("no_transaksi"),
                            rs.getDate("tanggal_sewa").toString(),
                            rs.getString("penyewa"),
                            rs.getString("jenis_penyewa"),
                            rs.getString("petugas"),
                            rs.getString("status"),
                            rs.getDouble("total_sewa"),
                            rs.getDouble("total_denda"),
                            rs.getString("kode"),
                            rs.getString("perlengkapan"),
                            rs.getString("jenis_alat"),
                            rs.getInt("jumlah"),
                            rs.getDate("tgl_kembali") == null ? "-" : rs.getDate("tgl_kembali").toString(),
                            rs.getDouble("denda")
                    });
                }
            }
        }
        return rows;
    }

    /** Query L2: rekap per periode (JOIN 3 tabel + COUNT/SUM/GROUP BY). */
    public List<Object[]> getRekapPeriode(LocalDate tglAwal, LocalDate tglAkhir) throws SQLException {
        String sql = "SELECT pw.kode, pw.nama, pw.jenis, "
                + "COUNT(DISTINCT s.no_transaksi) AS jumlah_transaksi, "
                + "COALESCE(SUM(d.jumlah), 0) AS total_unit, "
                + "COALESCE(SUM(d.denda), 0) AS total_denda "
                + "FROM dbo.penyewaan s "
                + "INNER JOIN dbo.penyewa pw ON s.id_penyewa = pw.id "
                + "INNER JOIN dbo.detail_penyewaan d ON s.no_transaksi = d.no_transaksi "
                + "WHERE s.tanggal_sewa BETWEEN ? AND ? "
                + "GROUP BY pw.kode, pw.nama, pw.jenis "
                + "ORDER BY jumlah_transaksi DESC, pw.nama ASC";
        List<Object[]> rows = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(tglAwal));
            ps.setDate(2, Date.valueOf(tglAkhir));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[] {
                            rs.getString("kode"),
                            rs.getString("nama"),
                            rs.getString("jenis"),
                            rs.getInt("jumlah_transaksi"),
                            rs.getInt("total_unit"),
                            rs.getDouble("total_denda")
                    });
                }
            }
        }
        return rows;
    }
}

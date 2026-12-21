package rentalkamera.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import rentalkamera.model.Aksesori;
import rentalkamera.model.Kamera;
import rentalkamera.model.Perlengkapan;
import rentalkamera.util.Koneksi;

/** DAO untuk master Perlengkapan dengan method overloading cari(). */
public class PerlengkapanDao implements Dao<Perlengkapan> {

    @Override
    public void simpan(Perlengkapan p) throws SQLException {
        String sql = "INSERT INTO dbo.perlengkapan (kode, nama, jenis, stok, tarif_hari) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Koneksi.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getKode());
            ps.setString(2, p.getNama());
            ps.setString(3, p.getJenis());
            ps.setInt(4, p.getStok());
            ps.setDouble(5, p.getTarifHari());
            ps.executeUpdate();
        }
    }

    @Override
    public void ubah(Perlengkapan p) throws SQLException {
        String sql = "UPDATE dbo.perlengkapan SET kode=?, nama=?, jenis=?, stok=?, tarif_hari=? WHERE id=?";
        try (Connection conn = Koneksi.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getKode());
            ps.setString(2, p.getNama());
            ps.setString(3, p.getJenis());
            ps.setInt(4, p.getStok());
            ps.setDouble(5, p.getTarifHari());
            ps.setInt(6, p.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(int id) throws SQLException {
        String sql = "DELETE FROM dbo.perlengkapan WHERE id=?";
        try (Connection conn = Koneksi.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Perlengkapan> cariSemua() throws SQLException {
        return cari("", "SEMUA");
    }

    /** Overloading 1: cari berdasarkan kode atau nama. */
    public List<Perlengkapan> cari(String keyword) throws SQLException {
        return cari(keyword, "SEMUA");
    }

    /** Overloading 2: cari berdasarkan kode/nama dan filter jenis. */
    public List<Perlengkapan> cari(String keyword, String jenis) throws SQLException {
        String pola = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        boolean filterJenis = jenis != null && !"SEMUA".equalsIgnoreCase(jenis);
        String sql = "SELECT id, kode, nama, jenis, stok, tarif_hari FROM dbo.perlengkapan "
                + "WHERE (LOWER(kode) LIKE LOWER(?) OR LOWER(nama) LIKE LOWER(?))"
                + (filterJenis ? " AND jenis = ?" : "")
                + " ORDER BY kode";

        List<Perlengkapan> list = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pola);
            ps.setString(2, pola);
            if (filterJenis) {
                ps.setString(3, jenis.toUpperCase());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapPerlengkapan(rs));
                }
            }
        }
        return list;
    }

    public boolean kodeSudahAda(String kode, Integer excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM dbo.perlengkapan WHERE UPPER(kode) = UPPER(?)"
                + (excludeId != null ? " AND id <> ?" : "");
        try (Connection conn = Koneksi.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kode.trim());
            if (excludeId != null) {
                ps.setInt(2, excludeId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public static Perlengkapan mapPerlengkapan(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String kode = rs.getString("kode");
        String nama = rs.getString("nama");
        String jenis = rs.getString("jenis");
        int stok = rs.getInt("stok");
        double tarif = rs.getDouble("tarif_hari");
        if ("KAMERA".equalsIgnoreCase(jenis)) {
            return new Kamera(id, kode, nama, stok, tarif);
        }
        return new Aksesori(id, kode, nama, stok, tarif);
    }
}

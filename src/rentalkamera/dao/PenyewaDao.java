package rentalkamera.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import rentalkamera.model.Mahasiswa;
import rentalkamera.model.Penyewa;
import rentalkamera.model.Umum;
import rentalkamera.util.Koneksi;

/** DAO untuk master Penyewa dengan method overloading cari(). */
public class PenyewaDao implements Dao<Penyewa> {

    @Override
    public void simpan(Penyewa p) throws SQLException {
        String sql = "INSERT INTO dbo.penyewa (kode, nama, no_hp, jenis, identitas) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Koneksi.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getKode());
            ps.setString(2, p.getNama());
            ps.setString(3, p.getNoHp());
            ps.setString(4, p.getJenis());
            ps.setString(5, p.getIdentitas());
            ps.executeUpdate();
        }
    }

    @Override
    public void ubah(Penyewa p) throws SQLException {
        String sql = "UPDATE dbo.penyewa SET kode=?, nama=?, no_hp=?, jenis=?, identitas=? WHERE id=?";
        try (Connection conn = Koneksi.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getKode());
            ps.setString(2, p.getNama());
            ps.setString(3, p.getNoHp());
            ps.setString(4, p.getJenis());
            ps.setString(5, p.getIdentitas());
            ps.setInt(6, p.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(int id) throws SQLException {
        String sql = "DELETE FROM dbo.penyewa WHERE id=?";
        try (Connection conn = Koneksi.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Penyewa> cariSemua() throws SQLException {
        return cari("", "SEMUA");
    }

    /** Overloading 1: cari berdasarkan nama/kode saja. */
    public List<Penyewa> cari(String keyword) throws SQLException {
        return cari(keyword, "SEMUA");
    }

    /** Overloading 2: cari berdasarkan nama/kode dan filter jenis penyewa. */
    public List<Penyewa> cari(String keyword, String jenis) throws SQLException {
        String pola = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        boolean filterJenis = jenis != null && !"SEMUA".equalsIgnoreCase(jenis);
        String sql = "SELECT id, kode, nama, no_hp, jenis, identitas FROM dbo.penyewa "
                + "WHERE (LOWER(kode) LIKE LOWER(?) OR LOWER(nama) LIKE LOWER(?))"
                + (filterJenis ? " AND jenis = ?" : "")
                + " ORDER BY kode";

        List<Penyewa> list = new ArrayList<>();
        try (Connection conn = Koneksi.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pola);
            ps.setString(2, pola);
            if (filterJenis) {
                ps.setString(3, jenis.toUpperCase());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapPenyewa(rs));
                }
            }
        }
        return list;
    }

    public boolean kodeSudahAda(String kode, Integer excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM dbo.penyewa WHERE UPPER(kode) = UPPER(?)"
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

    public Penyewa mapPenyewa(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String kode = rs.getString("kode");
        String nama = rs.getString("nama");
        String noHp = rs.getString("no_hp");
        String jenis = rs.getString("jenis");
        String identitas = rs.getString("identitas");
        if ("MAHASISWA".equalsIgnoreCase(jenis)) {
            return new Mahasiswa(id, kode, nama, noHp, identitas);
        }
        return new Umum(id, kode, nama, noHp, identitas);
    }
}

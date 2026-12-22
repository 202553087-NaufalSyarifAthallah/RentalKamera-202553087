package rentalkamera.service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import rentalkamera.dao.PenyewaanDao;
import rentalkamera.model.DetailPenyewaan;
import rentalkamera.model.Penyewaan;

/** Aturan bisnis transaksi penyewaan & pengembalian (batas sewa, stok, denda polimorfis). */
public class PenyewaanService {
    private final PenyewaanDao penyewaanDao;

    public PenyewaanService(PenyewaanDao penyewaanDao) {
        this.penyewaanDao = penyewaanDao;
    }

    public void buatPenyewaan(Penyewaan trx) throws SQLException {
        if (trx.getDaftarDetail().isEmpty()) {
            throw new IllegalArgumentException("Minimal pilih 1 perlengkapan.");
        }
        int totalUnit = trx.getTotalUnit();
        int batas = trx.getPenyewa().getBatasSewa();
        if (totalUnit > batas) {
            throw new IllegalArgumentException(
                    "Melebihi batas sewa " + trx.getPenyewa().getJenis()
                    + " (maksimal " + batas + " unit, diminta " + totalUnit + " unit).");
        }
        for (DetailPenyewaan d : trx.getDaftarDetail()) {
            if (d.getJumlah() > d.getPerlengkapan().getStok()) {
                throw new IllegalArgumentException(
                        "Stok " + d.getPerlengkapan().getNama() + " tidak cukup.");
            }
        }
        trx.hitungTotalSewaSatuHari();
        penyewaanDao.simpanTransaksi(trx);
    }

    public double kembalikan(String noTransaksi, LocalDate tglKembali, int hariTerlambat) throws SQLException {
        if (hariTerlambat < 0) {
            throw new IllegalArgumentException("Hari terlambat tidak boleh negatif.");
        }
        List<DetailPenyewaan> details = penyewaanDao.getDetailByTransaksi(noTransaksi);
        if (details.isEmpty()) {
            throw new IllegalArgumentException("Detail transaksi " + noTransaksi + " tidak ditemukan.");
        }
        double totalDenda = 0.0;
        for (DetailPenyewaan d : details) {
            totalDenda += d.hitungDendaItem(hariTerlambat); // polimorfis tanpa instanceof
        }
        penyewaanDao.prosesPengembalian(noTransaksi, tglKembali, details, totalDenda);
        return totalDenda;
    }
}

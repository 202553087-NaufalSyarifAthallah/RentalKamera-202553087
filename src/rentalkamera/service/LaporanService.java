package rentalkamera.service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import rentalkamera.dao.PenyewaanDao;

/** Formatter teks preview untuk Laporan L1 (Bukti Transaksi) dan L2 (Rekap Periode). */
public class LaporanService {
    private final PenyewaanDao penyewaanDao;

    public LaporanService(PenyewaanDao penyewaanDao) {
        this.penyewaanDao = penyewaanDao;
    }

    public String buatTeksBuktiL1(String noTransaksi) throws SQLException {
        List<Object[]> rows = penyewaanDao.getBuktiTransaksi(noTransaksi);
        if (rows.isEmpty()) {
            throw new IllegalArgumentException("Transaksi " + noTransaksi + " tidak ditemukan.");
        }
        Object[] h = rows.get(0);
        StringBuilder sb = new StringBuilder();
        sb.append("No. Transaksi : ").append(h[0]).append("\n");
        sb.append("Tanggal Sewa  : ").append(h[1]).append("\n");
        sb.append("Penyewa       : ").append(h[2]).append(" (").append(h[3]).append(")\n");
        sb.append("Petugas       : ").append(h[4]).append("\n");
        sb.append("Status        : ").append(h[5]).append("\n\n");
        sb.append(String.format("%-8s %-24s %-10s %5s %-12s %12s%n",
                "Kode", "Perlengkapan", "Jenis", "Jml", "Tgl Kembali", "Denda"));
        sb.append("-".repeat(76)).append("\n");
        for (Object[] r : rows) {
            sb.append(String.format("%-8s %-24s %-10s %5d %-12s %12.0f%n",
                    r[8], potong(String.valueOf(r[9]), 24), r[10], r[11], r[12], r[13]));
        }
        sb.append("-".repeat(76)).append("\n");
        sb.append(String.format("Total Sewa / Hari : Rp%,.0f%n", h[6]));
        sb.append(String.format("Total Denda       : Rp%,.0f%n", h[7]));
        return sb.toString();
    }

    public String buatTeksRekapL2(LocalDate awal, LocalDate akhir) throws SQLException {
        List<Object[]> rows = penyewaanDao.getRekapPeriode(awal, akhir);
        StringBuilder sb = new StringBuilder();
        sb.append("Periode : ").append(awal).append(" s.d. ").append(akhir).append("\n\n");
        sb.append(String.format("%-8s %-22s %-10s %6s %8s %14s%n",
                "Kode", "Nama Penyewa", "Jenis", "Trx", "Unit", "Total Denda"));
        sb.append("-".repeat(74)).append("\n");
        int sumTrx = 0;
        int sumUnit = 0;
        double sumDenda = 0.0;
        for (Object[] r : rows) {
            int trx = (Integer) r[3];
            int unit = (Integer) r[4];
            double denda = (Double) r[5];
            sumTrx += trx;
            sumUnit += unit;
            sumDenda += denda;
            sb.append(String.format("%-8s %-22s %-10s %6d %8d %14.0f%n",
                    r[0], potong(String.valueOf(r[1]), 22), r[2], trx, unit, denda));
        }
        sb.append("-".repeat(74)).append("\n");
        sb.append(String.format("%-42s %6d %8d %14.0f%n", "TOTAL", sumTrx, sumUnit, sumDenda));
        return sb.toString();
    }

    private String potong(String s, int maks) {
        return s.length() <= maks ? s : s.substring(0, maks - 2) + "..";
    }
}

package rentalkamera.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Header transaksi Penyewaan:
 * - Association dengan Petugas
 * - Aggregation ke Penyewa
 * - Composition terhadap List<DetailPenyewaan>
 */
public class Penyewaan {
    private String noTransaksi;
    private LocalDate tanggalSewa;
    private Penyewa penyewa;
    private Petugas petugas;
    private String status;
    private double totalSewa;
    private double totalDenda;
    private final List<DetailPenyewaan> daftarDetail = new ArrayList<>();

    public Penyewaan() {
    }

    public Penyewaan(String noTransaksi, LocalDate tanggalSewa, Penyewa penyewa, Petugas petugas) {
        setNoTransaksi(noTransaksi);
        setTanggalSewa(tanggalSewa);
        setPenyewa(penyewa);
        setPetugas(petugas);
        this.status = "DISEWA";
    }

    public void tambahDetail(Perlengkapan perlengkapan, int jumlah) {
        daftarDetail.add(new DetailPenyewaan(perlengkapan, jumlah));
    }

    public int getTotalUnit() {
        int total = 0;
        for (DetailPenyewaan d : daftarDetail) {
            total += d.getJumlah();
        }
        return total;
    }

    public double hitungTotalSewaSatuHari() {
        double subtotal = 0.0;
        for (DetailPenyewaan d : daftarDetail) {
            subtotal += d.getPerlengkapan().getTarifHari() * d.getJumlah();
        }
        double diskon = penyewa != null ? penyewa.getDiskonPersen() : 0.0;
        this.totalSewa = subtotal * (1.0 - diskon);
        return this.totalSewa;
    }

    /** Loop atas daftar Perlengkapan (upcasting) tanpa instanceof atau if jenis. */
    public double getTotalDenda(int hariTerlambat) {
        double total = 0.0;
        for (DetailPenyewaan d : daftarDetail) {
            total += d.hitungDendaItem(hariTerlambat);
        }
        this.totalDenda = total;
        return total;
    }

    public String getNoTransaksi() { return noTransaksi; }
    public void setNoTransaksi(String noTransaksi) {
        if (noTransaksi == null || noTransaksi.isBlank()) {
            throw new IllegalArgumentException("No. transaksi wajib diisi.");
        }
        this.noTransaksi = noTransaksi.trim();
    }
    public LocalDate getTanggalSewa() { return tanggalSewa; }
    public void setTanggalSewa(LocalDate tanggalSewa) {
        if (tanggalSewa == null) {
            throw new IllegalArgumentException("Tanggal sewa wajib diisi.");
        }
        this.tanggalSewa = tanggalSewa;
    }
    public Penyewa getPenyewa() { return penyewa; }
    public void setPenyewa(Penyewa penyewa) {
        if (penyewa == null) {
            throw new IllegalArgumentException("Penyewa wajib dipilih.");
        }
        this.penyewa = penyewa;
    }
    public Petugas getPetugas() { return petugas; }
    public void setPetugas(Petugas petugas) {
        if (petugas == null) {
            throw new IllegalArgumentException("Petugas wajib ada.");
        }
        this.petugas = petugas;
    }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public double getTotalSewa() { return totalSewa; }
    public void setTotalSewa(double totalSewa) { this.totalSewa = totalSewa; }
    public double getTotalDenda() { return totalDenda; }
    public void setTotalDenda(double totalDenda) { this.totalDenda = totalDenda; }
    public List<DetailPenyewaan> getDaftarDetail() { return daftarDetail; }
}

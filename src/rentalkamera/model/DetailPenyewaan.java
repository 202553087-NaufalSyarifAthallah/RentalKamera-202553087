package rentalkamera.model;

import java.time.LocalDate;

/** Item detail di dalam transaksi Penyewaan (relasi composition). */
public class DetailPenyewaan {
    private int id;
    private Perlengkapan perlengkapan;
    private int jumlah;
    private LocalDate tglKembali;
    private double denda;

    public DetailPenyewaan() {
    }

    public DetailPenyewaan(Perlengkapan perlengkapan, int jumlah) {
        setPerlengkapan(perlengkapan);
        setJumlah(jumlah);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Perlengkapan getPerlengkapan() {
        return perlengkapan;
    }

    public void setPerlengkapan(Perlengkapan perlengkapan) {
        if (perlengkapan == null) {
            throw new IllegalArgumentException("Perlengkapan wajib dipilih.");
        }
        this.perlengkapan = perlengkapan;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah sewa harus lebih dari 0.");
        }
        this.jumlah = jumlah;
    }

    public LocalDate getTglKembali() {
        return tglKembali;
    }

    public void setTglKembali(LocalDate tglKembali) {
        this.tglKembali = tglKembali;
    }

    public double getDenda() {
        return denda;
    }

    public void setDenda(double denda) {
        if (denda < 0) {
            throw new IllegalArgumentException("Denda tidak boleh negatif.");
        }
        this.denda = denda;
    }

    /** Perhitungan denda polimorfis tanpa instanceof atau if jenis. */
    public double hitungDendaItem(int hariTerlambat) {
        this.denda = perlengkapan.hitungDenda(hariTerlambat, jumlah);
        return this.denda;
    }
}

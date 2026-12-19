package rentalkamera.model;

/**
 * Superclass abstract untuk objek Perlengkapan Rental Kamera.
 * Method hitungDenda() di-override oleh tiap subclass (Kamera & Aksesori).
 */
public abstract class Perlengkapan {
    private int id;
    private String kode;
    private String nama;
    private int stok;
    private double tarifHari;

    public Perlengkapan() {
    }

    public Perlengkapan(int id, String kode, String nama, int stok, double tarifHari) {
        this.id = id;
        setKode(kode);
        setNama(nama);
        setStok(stok);
        setTarifHari(tarifHari);
    }

    public abstract String getJenis();
    public abstract double hitungDenda(int hariTerlambat, int jumlah);

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getKode() {
        return kode;
    }

    public void setKode(String kode) {
        if (kode == null || kode.isBlank()) {
            throw new IllegalArgumentException("Kode perlengkapan tidak boleh kosong.");
        }
        this.kode = kode.trim().toUpperCase();
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama perlengkapan tidak boleh kosong.");
        }
        this.nama = nama.trim();
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok perlengkapan tidak boleh negatif.");
        }
        this.stok = stok;
    }

    public double getTarifHari() {
        return tarifHari;
    }

    public void setTarifHari(double tarifHari) {
        if (tarifHari <= 0) {
            throw new IllegalArgumentException("Tarif sewa per hari harus lebih dari 0.");
        }
        this.tarifHari = tarifHari;
    }

    @Override
    public String toString() {
        return kode + " - " + nama + " (Stok: " + stok + ")";
    }
}

package rentalkamera.model;

/** Subclass Kamera: denda keterlambatan Rp25.000 per unit per hari. */
public class Kamera extends Perlengkapan {
    public static final double DENDA_PER_HARI = 25000.0;

    public Kamera() {
        super();
    }

    public Kamera(int id, String kode, String nama, int stok, double tarifHari) {
        super(id, kode, nama, stok, tarifHari);
    }

    @Override
    public String getJenis() {
        return "KAMERA";
    }

    @Override
    public double hitungDenda(int hariTerlambat, int jumlah) {
        if (hariTerlambat <= 0 || jumlah <= 0) {
            return 0.0;
        }
        return hariTerlambat * jumlah * DENDA_PER_HARI;
    }
}

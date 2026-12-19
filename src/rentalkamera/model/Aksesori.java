package rentalkamera.model;

/** Subclass Aksesori: denda keterlambatan Rp10.000 per unit per hari. */
public class Aksesori extends Perlengkapan {
    public static final double DENDA_PER_HARI = 10000.0;

    public Aksesori() {
        super();
    }

    public Aksesori(int id, String kode, String nama, int stok, double tarifHari) {
        super(id, kode, nama, stok, tarifHari);
    }

    @Override
    public String getJenis() {
        return "AKSESORI";
    }

    @Override
    public double hitungDenda(int hariTerlambat, int jumlah) {
        if (hariTerlambat <= 0 || jumlah <= 0) {
            return 0.0;
        }
        return hariTerlambat * jumlah * DENDA_PER_HARI;
    }
}

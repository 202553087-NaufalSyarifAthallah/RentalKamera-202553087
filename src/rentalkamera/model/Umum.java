package rentalkamera.model;

/** Subclass Penyewa untuk kategori Umum: batas 4 alat, 5 hari, tarif normal (diskon 0%). */
public class Umum extends Penyewa {

    public Umum() {
        super();
    }

    public Umum(int id, String kode, String nama, String noHp, String nikAlamat) {
        super(id, kode, nama, noHp, nikAlamat);
    }

    @Override
    public String getJenis() {
        return "UMUM";
    }

    @Override
    public int getBatasSewa() {
        return 4;
    }

    @Override
    public int getLamaSewa() {
        return 5;
    }

    @Override
    public double getDiskonPersen() {
        return 0.0;
    }
}

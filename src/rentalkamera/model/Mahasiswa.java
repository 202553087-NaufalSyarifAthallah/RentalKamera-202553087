package rentalkamera.model;

/** Subclass Penyewa untuk kategori Mahasiswa: batas 2 alat, 3 hari, diskon tarif 10%. */
public class Mahasiswa extends Penyewa {

    public Mahasiswa() {
        super();
    }

    public Mahasiswa(int id, String kode, String nama, String noHp, String nimProdi) {
        super(id, kode, nama, noHp, nimProdi);
    }

    @Override
    public String getJenis() {
        return "MAHASISWA";
    }

    @Override
    public int getBatasSewa() {
        return 2;
    }

    @Override
    public int getLamaSewa() {
        return 3;
    }

    @Override
    public double getDiskonPersen() {
        return 0.10;
    }
}

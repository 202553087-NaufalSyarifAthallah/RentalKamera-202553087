package rentalkamera.model;

/**
 * Superclass abstract untuk aktor Penyewa (Encapsulation + Inheritance + Polymorphism).
 */
public abstract class Penyewa {
    private int id;
    private String kode;
    private String nama;
    private String noHp;
    private String identitas;

    public Penyewa() {
    }

    public Penyewa(int id, String kode, String nama, String noHp, String identitas) {
        this.id = id;
        setKode(kode);
        setNama(nama);
        setNoHp(noHp);
        setIdentitas(identitas);
    }

    public abstract String getJenis();
    public abstract int getBatasSewa();
    public abstract int getLamaSewa();
    public abstract double getDiskonPersen();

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
            throw new IllegalArgumentException("Kode penyewa tidak boleh kosong.");
        }
        this.kode = kode.trim().toUpperCase();
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama penyewa tidak boleh kosong.");
        }
        this.nama = nama.trim();
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        if (noHp == null || noHp.isBlank()) {
            throw new IllegalArgumentException("No. HP tidak boleh kosong.");
        }
        this.noHp = noHp.trim();
    }

    public String getIdentitas() {
        return identitas;
    }

    public void setIdentitas(String identitas) {
        if (identitas == null || identitas.isBlank()) {
            throw new IllegalArgumentException("Identitas (NIM/Prodi atau NIK/Alamat) wajib diisi.");
        }
        this.identitas = identitas.trim();
    }

    @Override
    public String toString() {
        return kode + " - " + nama + " (" + getJenis() + ")";
    }
}

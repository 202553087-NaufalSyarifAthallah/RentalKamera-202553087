package rentalkamera;

import java.time.LocalDate;

import rentalkamera.model.Aksesori;
import rentalkamera.model.Kamera;
import rentalkamera.model.Mahasiswa;
import rentalkamera.model.Penyewa;
import rentalkamera.model.Penyewaan;
import rentalkamera.model.Perlengkapan;
import rentalkamera.model.Petugas;
import rentalkamera.model.Umum;

/**
 * Titik masuk Hari 1: demo OOP (inheritance, overriding, polymorphism, upcasting)
 * di konsol tanpa perlu database SQL Server atau GUI.
 */
public class Main {

    public static void main(String[] args) {
        Penyewa mhs = new Mahasiswa(1, "PW-001", "Budi Santoso", "081234560001", "202553001 / SI");
        Penyewa umum = new Umum(2, "PW-004", "Andi Wijaya", "081234560004", "3319010101900001");
        Perlengkapan kamera = new Kamera(1, "KM-001", "Sony Alpha A6400 Kit", 4, 150000);
        Perlengkapan aksesori = new Aksesori(2, "AK-001", "Tripod Carbon Fiber", 8, 35000);
        Petugas petugas = new Petugas(1, "admin", "admin123", "Administrator Studio");

        Penyewaan trx = new Penyewaan("SW-DEMO-001", LocalDate.now(), mhs, petugas);
        trx.tambahDetail(kamera, 1);
        trx.tambahDetail(aksesori, 1);

        System.out.println("=== DEMO POLYMORPHISM RENTAL KAMERA (HARI 1) ===");
        System.out.println(mhs + " | Batas: " + mhs.getBatasSewa() + " | Diskon: " + (mhs.getDiskonPersen() * 100) + "%");
        System.out.println(umum + " | Batas: " + umum.getBatasSewa() + " | Diskon: " + (umum.getDiskonPersen() * 100) + "%");
        System.out.printf("Total sewa 1 hari (setelah diskon): Rp%,.0f%n", trx.hitungTotalSewaSatuHari());
        System.out.printf("Total denda terlambat 2 hari (Kamera + Aksesori): Rp%,.0f%n", trx.getTotalDenda(2));
    }
}

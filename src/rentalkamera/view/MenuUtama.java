package rentalkamera.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.border.EmptyBorder;

import rentalkamera.model.Petugas;
import rentalkamera.util.ModernUI;

/** Jendela utama setelah login petugas. */
public class MenuUtama extends JFrame {

    public MenuUtama(Petugas petugas) {
        super("Sistem Informasi Rental Kamera — UAS PBO (NIM 202553087)");
        setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(ModernUI.PRIMARY);
        header.setBorder(new EmptyBorder(12, 18, 12, 18));

        JLabel title = new JLabel("Sistem Informasi Rental Kamera");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        header.add(title, BorderLayout.WEST);

        JLabel info = new JLabel("Petugas: " + petugas.getNama() + " (" + petugas.getUsername() + ")");
        info.setForeground(new Color(219, 234, 254));
        info.setFont(new Font("SansSerif", Font.PLAIN, 12));
        header.add(info, BorderLayout.EAST);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 12));
        tabs.addTab("Data Penyewa", new FormPenyewa());
        tabs.addTab("Data Perlengkapan", new FormPerlengkapan());
        tabs.addTab("Transaksi Sewa & Kembali", new FormTransaksi(petugas));
        tabs.addTab("Laporan (L1 & L2)", new FormLaporan());

        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        setSize(1040, 660);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }
}

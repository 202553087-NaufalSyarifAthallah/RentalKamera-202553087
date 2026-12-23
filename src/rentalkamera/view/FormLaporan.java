package rentalkamera.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;

import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import rentalkamera.dao.PenyewaanDao;
import rentalkamera.service.LaporanService;
import rentalkamera.util.ModernUI;
import rentalkamera.util.SimplePdfExporter;

/** Form Laporan L1 (Bukti Transaksi) dan L2 (Rekap per Periode) dengan Preview & Ekspor PDF. */
public class FormLaporan extends JPanel {
    private final LaporanService laporanService = new LaporanService(new PenyewaanDao());
    private final JTextField noTrxField = new JTextField("SW-20261201-001", 16);
    private final JTextField tglAwalField = new JTextField("2026-12-01", 10);
    private final JTextField tglAkhirField = new JTextField("2026-12-31", 10);
    private final JTextArea previewArea = new JTextArea();
    private String lastTitle = "Laporan Rental Kamera";

    public FormLaporan() {
        setLayout(new BorderLayout(10, 10));
        setBackground(ModernUI.BG_LIGHT);
        setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel kontrol = ModernUI.card();
        kontrol.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 6));

        kontrol.add(new JLabel("L1 No. Trx:"));
        kontrol.add(noTrxField);
        JButton bL1 = ModernUI.button("Preview L1", ModernUI.PRIMARY);
        bL1.addActionListener(e -> previewL1());
        kontrol.add(bL1);

        kontrol.add(new JLabel("  |  L2 Periode:"));
        kontrol.add(tglAwalField);
        kontrol.add(new JLabel("s.d."));
        kontrol.add(tglAkhirField);
        JButton bL2 = ModernUI.button("Preview L2", ModernUI.AMBER);
        bL2.addActionListener(e -> previewL2());
        kontrol.add(bL2);

        JButton bPdf = ModernUI.button("Ekspor PDF", ModernUI.RED);
        bPdf.addActionListener(e -> eksporPdf());
        kontrol.add(bPdf);

        previewArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        previewArea.setEditable(false);
        previewArea.setBorder(new EmptyBorder(12, 14, 12, 14));

        add(kontrol, BorderLayout.NORTH);
        add(new JScrollPane(previewArea), BorderLayout.CENTER);
    }

    private void previewL1() {
        try {
            lastTitle = "BUKTI PENYEWAAN ALAT - RENTAL KAMERA";
            previewArea.setText(laporanService.buatTeksBuktiL1(noTrxField.getText().trim()));
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Validasi", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat L1: " + e.getMessage(), "Error SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void previewL2() {
        try {
            LocalDate awal = LocalDate.parse(tglAwalField.getText().trim());
            LocalDate akhir = LocalDate.parse(tglAkhirField.getText().trim());
            lastTitle = "REKAP PENYEWAAN PER PERIODE";
            previewArea.setText(laporanService.buatTeksRekapL2(awal, akhir));
        } catch (java.time.format.DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Format tanggal harus YYYY-MM-DD.", "Validasi", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat L2: " + e.getMessage(), "Error SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eksporPdf() {
        if (previewArea.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Klik Preview L1 atau Preview L2 terlebih dahulu.",
                    "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("laporan_rental_kamera.pdf"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            SimplePdfExporter.exportTextToPdf(lastTitle, previewArea.getText(),
                    fc.getSelectedFile().getAbsolutePath());
            JOptionPane.showMessageDialog(this, "PDF berhasil disimpan di:\n" + fc.getSelectedFile().getAbsolutePath());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Gagal ekspor PDF: " + e.getMessage(), "Error IO", JOptionPane.ERROR_MESSAGE);
        }
    }
}

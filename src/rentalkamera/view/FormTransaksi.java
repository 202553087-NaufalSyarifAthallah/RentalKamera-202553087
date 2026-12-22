package rentalkamera.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import rentalkamera.dao.PenyewaDao;
import rentalkamera.dao.PenyewaanDao;
import rentalkamera.dao.PerlengkapanDao;
import rentalkamera.model.DetailPenyewaan;
import rentalkamera.model.Penyewa;
import rentalkamera.model.Penyewaan;
import rentalkamera.model.Perlengkapan;
import rentalkamera.model.Petugas;
import rentalkamera.service.PenyewaanService;
import rentalkamera.util.ModernUI;

/** Form Transaksi master-detail: penyewaan baru + pengembalian (denda polimorfis). */
public class FormTransaksi extends JPanel {
    private final Petugas petugasAktif;
    private final PenyewaDao penyewaDao = new PenyewaDao();
    private final PerlengkapanDao perlengkapanDao = new PerlengkapanDao();
    private final PenyewaanDao penyewaanDao = new PenyewaanDao();
    private final PenyewaanService penyewaanService = new PenyewaanService(penyewaanDao);

    private final JTextField noTrxField = new JTextField(16);
    private final JComboBox<Penyewa> penyewaCombo = new JComboBox<>();
    private final JComboBox<Perlengkapan> alatCombo = new JComboBox<>();
    private final JTextField jumlahField = new JTextField("1", 5);

    private final List<DetailPenyewaan> keranjang = new ArrayList<>();
    private final DefaultTableModel keranjangModel = new DefaultTableModel(
            new String[] {"Kode", "Perlengkapan", "Jenis", "Jumlah", "Tarif/Hari"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final DefaultTableModel riwayatModel = new DefaultTableModel(
            new String[] {"No. Transaksi", "Tgl Sewa", "Penyewa", "Jenis", "Status", "Total Sewa", "Denda"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable riwayatTable = new JTable(riwayatModel);

    public FormTransaksi(Petugas petugasAktif) {
        this.petugasAktif = petugasAktif;
        setLayout(new BorderLayout(10, 10));
        setBackground(ModernUI.BG_LIGHT);
        setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel atas = ModernUI.card();
        atas.setLayout(new BorderLayout(8, 8));
        atas.add(ModernUI.heading("Transaksi Penyewaan Baru"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(2, 4, 8, 6));
        form.setOpaque(false);
        form.add(new JLabel("No. Transaksi:")); form.add(noTrxField);
        form.add(new JLabel("Penyewa:")); form.add(penyewaCombo);
        form.add(new JLabel("Perlengkapan:")); form.add(alatCombo);
        form.add(new JLabel("Jumlah Unit:")); form.add(jumlahField);
        atas.add(form, BorderLayout.CENTER);

        JPanel tombolAtas = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        tombolAtas.setOpaque(false);
        JButton bTambah = ModernUI.button("Tambah ke Daftar", ModernUI.AMBER);
        JButton bSimpan = ModernUI.button("Simpan Transaksi", ModernUI.PRIMARY);
        JButton bClear = ModernUI.button("Kosongkan", ModernUI.SLATE);
        JButton bRefresh = ModernUI.button("Muat Ulang Data", ModernUI.GREEN);
        bTambah.addActionListener(e -> tambahKeKeranjang());
        bSimpan.addActionListener(e -> simpanTransaksi());
        bClear.addActionListener(e -> { keranjang.clear(); refreshKeranjang(); });
        bRefresh.addActionListener(e -> muatSemua());
        tombolAtas.add(bTambah); tombolAtas.add(bSimpan); tombolAtas.add(bClear); tombolAtas.add(bRefresh);
        atas.add(tombolAtas, BorderLayout.SOUTH);

        JTable keranjangTable = new JTable(keranjangModel);
        ModernUI.styleTable(keranjangTable);
        JScrollPane spKeranjang = new JScrollPane(keranjangTable);
        spKeranjang.setPreferredSize(new Dimension(0, 130));

        JPanel tengah = new JPanel(new BorderLayout(0, 8));
        tengah.setOpaque(false);
        tengah.add(atas, BorderLayout.NORTH);
        tengah.add(spKeranjang, BorderLayout.CENTER);

        JPanel bawah = ModernUI.card();
        bawah.setLayout(new BorderLayout(0, 6));
        JPanel headerBawah = new JPanel(new BorderLayout());
        headerBawah.setOpaque(false);
        headerBawah.add(ModernUI.heading("Riwayat & Pengembalian"), BorderLayout.WEST);
        JButton bKembali = ModernUI.button("Proses Pengembalian", ModernUI.GREEN);
        bKembali.addActionListener(e -> prosesPengembalian());
        headerBawah.add(bKembali, BorderLayout.EAST);
        bawah.add(headerBawah, BorderLayout.NORTH);
        ModernUI.styleTable(riwayatTable);
        bawah.add(new JScrollPane(riwayatTable), BorderLayout.CENTER);

        add(tengah, BorderLayout.NORTH);
        add(bawah, BorderLayout.CENTER);

        generateNoTransaksi();
        muatSemua();
    }

    private void generateNoTransaksi() {
        String tgl = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        noTrxField.setText("SW-" + tgl + "-" + (System.currentTimeMillis() % 900 + 100));
    }

    private void muatSemua() {
        try {
            penyewaCombo.removeAllItems();
            for (Penyewa p : penyewaDao.cariSemua()) penyewaCombo.addItem(p);
            alatCombo.removeAllItems();
            for (Perlengkapan a : perlengkapanDao.cariSemua()) alatCombo.addItem(a);
            riwayatModel.setRowCount(0);
            for (Object[] r : penyewaanDao.getDaftarTransaksi()) riwayatModel.addRow(r);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data transaksi: " + e.getMessage(),
                    "Error SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void tambahKeKeranjang() {
        Perlengkapan alat = (Perlengkapan) alatCombo.getSelectedItem();
        if (alat == null) return;
        int jml;
        try {
            jml = Integer.parseInt(jumlahField.getText().trim());
            if (jml <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Jumlah harus bilangan bulat > 0.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        keranjang.add(new DetailPenyewaan(alat, jml));
        refreshKeranjang();
    }

    private void refreshKeranjang() {
        keranjangModel.setRowCount(0);
        for (DetailPenyewaan d : keranjang) {
            Perlengkapan p = d.getPerlengkapan();
            keranjangModel.addRow(new Object[] {p.getKode(), p.getNama(), p.getJenis(), d.getJumlah(), p.getTarifHari()});
        }
    }

    private void simpanTransaksi() {
        Penyewa penyewa = (Penyewa) penyewaCombo.getSelectedItem();
        if (penyewa == null) {
            JOptionPane.showMessageDialog(this, "Pilih penyewa terlebih dahulu.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Penyewaan trx = new Penyewaan(noTrxField.getText(), LocalDate.now(), penyewa, petugasAktif);
            for (DetailPenyewaan d : keranjang) {
                trx.tambahDetail(d.getPerlengkapan(), d.getJumlah());
            }
            penyewaanService.buatPenyewaan(trx);
            JOptionPane.showMessageDialog(this, "Transaksi " + trx.getNoTransaksi() + " berhasil disimpan.");
            keranjang.clear(); refreshKeranjang();
            generateNoTransaksi();
            muatSemua();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Validasi", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Transaksi dibatalkan (rollback): " + e.getMessage(),
                    "Error Transaksi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void prosesPengembalian() {
        int row = riwayatTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih transaksi yang akan dikembalikan.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String status = String.valueOf(riwayatModel.getValueAt(row, 4));
        if ("KEMBALI".equalsIgnoreCase(status)) {
            JOptionPane.showMessageDialog(this, "Transaksi ini sudah dikembalikan.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String noTrx = String.valueOf(riwayatModel.getValueAt(row, 0));
        String inputHari = JOptionPane.showInputDialog(this,
                "Jumlah hari terlambat untuk " + noTrx + " (isi 0 jika tepat waktu):", "0");
        if (inputHari == null) return;
        try {
            int hari = Integer.parseInt(inputHari.trim());
            double denda = penyewaanService.kembalikan(noTrx, LocalDate.now(), hari);
            JOptionPane.showMessageDialog(this,
                    String.format("Pengembalian %s berhasil. Total denda: Rp%,.0f", noTrx, denda));
            muatSemua();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Hari terlambat harus berupa angka bulat.", "Validasi", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Validasi", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memproses pengembalian: " + e.getMessage(),
                    "Error SQL", JOptionPane.ERROR_MESSAGE);
        }
    }
}

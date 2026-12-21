package rentalkamera.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import rentalkamera.dao.PerlengkapanDao;
import rentalkamera.model.Aksesori;
import rentalkamera.model.Kamera;
import rentalkamera.model.Perlengkapan;
import rentalkamera.util.ModernUI;

/** CRUD Master Perlengkapan (Kamera & Aksesori) dengan validasi & pencarian. */
public class FormPerlengkapan extends JPanel {
    private final PerlengkapanDao dao = new PerlengkapanDao();
    private final JTextField kodeField = new JTextField(12);
    private final JTextField namaField = new JTextField(18);
    private final JComboBox<String> jenisCombo = new JComboBox<>(new String[] {"KAMERA", "AKSESORI"});
    private final JTextField stokField = new JTextField(8);
    private final JTextField tarifField = new JTextField(12);
    private final JTextField cariField = new JTextField(16);
    private final JComboBox<String> filterJenisCombo = new JComboBox<>(new String[] {"SEMUA", "KAMERA", "AKSESORI"});

    private final DefaultTableModel model = new DefaultTableModel(
            new String[] {"ID", "Kode", "Nama", "Jenis", "Stok", "Tarif/Hari"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private Integer selectedId;

    public FormPerlengkapan() {
        setLayout(new BorderLayout(12, 12));
        setBackground(ModernUI.BG_LIGHT);
        setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel cardKiri = ModernUI.card();
        cardKiri.setLayout(new BorderLayout(0, 10));
        cardKiri.setPreferredSize(new Dimension(320, 0));
        cardKiri.add(ModernUI.heading("Form Data Perlengkapan"), BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(5, 2, 6, 8));
        grid.setOpaque(false);
        grid.add(new JLabel("Kode")); grid.add(kodeField);
        grid.add(new JLabel("Nama")); grid.add(namaField);
        grid.add(new JLabel("Jenis")); grid.add(jenisCombo);
        grid.add(new JLabel("Stok")); grid.add(stokField);
        grid.add(new JLabel("Tarif/Hari (Rp)")); grid.add(tarifField);
        cardKiri.add(grid, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 4));
        btnPanel.setOpaque(false);
        JButton bSimpan = ModernUI.button("Simpan", ModernUI.PRIMARY);
        JButton bUbah = ModernUI.button("Ubah", ModernUI.AMBER);
        JButton bHapus = ModernUI.button("Hapus", ModernUI.RED);
        JButton bReset = ModernUI.button("Bersihkan", ModernUI.SLATE);
        bSimpan.addActionListener(e -> simpan());
        bUbah.addActionListener(e -> ubah());
        bHapus.addActionListener(e -> hapus());
        bReset.addActionListener(e -> bersihkan());
        btnPanel.add(bSimpan); btnPanel.add(bUbah); btnPanel.add(bHapus); btnPanel.add(bReset);
        cardKiri.add(btnPanel, BorderLayout.SOUTH);

        JPanel kanan = new JPanel(new BorderLayout(0, 8));
        kanan.setOpaque(false);
        JPanel cariBar = ModernUI.card();
        cariBar.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 2));
        cariBar.add(new JLabel("Cari:"));
        cariBar.add(cariField);
        cariBar.add(filterJenisCombo);
        JButton bCari = ModernUI.button("Cari", ModernUI.PRIMARY);
        bCari.addActionListener(e -> muatData());
        cariBar.add(bCari);
        kanan.add(cariBar, BorderLayout.NORTH);

        ModernUI.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) pilihBaris();
        });
        kanan.add(new JScrollPane(table), BorderLayout.CENTER);

        add(cardKiri, BorderLayout.WEST);
        add(kanan, BorderLayout.CENTER);
        muatData();
    }

    private Perlengkapan bacaForm(int id) {
        int stok;
        double tarif;
        try {
            stok = Integer.parseInt(stokField.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Stok harus berupa bilangan bulat.");
        }
        try {
            tarif = Double.parseDouble(tarifField.getText().trim().replace(",", "."));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Tarif sewa harus berupa angka.");
        }
        String jenis = String.valueOf(jenisCombo.getSelectedItem());
        if ("KAMERA".equals(jenis)) {
            return new Kamera(id, kodeField.getText(), namaField.getText(), stok, tarif);
        }
        return new Aksesori(id, kodeField.getText(), namaField.getText(), stok, tarif);
    }

    private void simpan() {
        try {
            Perlengkapan p = bacaForm(0);
            if (dao.kodeSudahAda(p.getKode(), null)) {
                throw new IllegalArgumentException("Kode perlengkapan " + p.getKode() + " sudah ada.");
            }
            dao.simpan(p);
            JOptionPane.showMessageDialog(this, "Perlengkapan berhasil disimpan.");
            bersihkan(); muatData();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Validasi", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan: " + e.getMessage(), "Error SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void ubah() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Pilih baris perlengkapan terlebih dahulu.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Perlengkapan p = bacaForm(selectedId);
            if (dao.kodeSudahAda(p.getKode(), selectedId)) {
                throw new IllegalArgumentException("Kode perlengkapan " + p.getKode() + " sudah ada.");
            }
            dao.ubah(p);
            JOptionPane.showMessageDialog(this, "Perlengkapan berhasil diubah.");
            bersihkan(); muatData();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Validasi", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal mengubah: " + e.getMessage(), "Error SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapus() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Pilih baris perlengkapan yang akan dihapus.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(this, "Hapus perlengkapan terpilih?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (jawab != JOptionPane.YES_OPTION) return;
        try {
            dao.hapus(selectedId);
            bersihkan(); muatData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal menghapus (mungkin sudah dipakai di transaksi): " + e.getMessage(),
                    "Error SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void muatData() {
        try {
            List<Perlengkapan> list = dao.cari(cariField.getText(), String.valueOf(filterJenisCombo.getSelectedItem()));
            model.setRowCount(0);
            for (Perlengkapan p : list) {
                model.addRow(new Object[] {p.getId(), p.getKode(), p.getNama(), p.getJenis(), p.getStok(), p.getTarifHari()});
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data: " + e.getMessage(), "Error SQL", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void pilihBaris() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        selectedId = (Integer) model.getValueAt(row, 0);
        kodeField.setText(String.valueOf(model.getValueAt(row, 1)));
        namaField.setText(String.valueOf(model.getValueAt(row, 2)));
        jenisCombo.setSelectedItem(String.valueOf(model.getValueAt(row, 3)));
        stokField.setText(String.valueOf(model.getValueAt(row, 4)));
        tarifField.setText(String.valueOf(model.getValueAt(row, 5)));
    }

    private void bersihkan() {
        selectedId = null;
        kodeField.setText(""); namaField.setText(""); stokField.setText(""); tarifField.setText("");
        table.clearSelection();
    }
}

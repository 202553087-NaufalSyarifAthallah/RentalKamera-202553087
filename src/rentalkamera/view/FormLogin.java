package rentalkamera.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import rentalkamera.dao.PetugasDao;
import rentalkamera.model.Petugas;
import rentalkamera.util.ModernUI;

/** Form Login Petugas. */
public class FormLogin extends JFrame {
    private final JTextField userField = new JTextField(16);
    private final JPasswordField passField = new JPasswordField(16);
    private final PetugasDao petugasDao = new PetugasDao();

    public FormLogin() {
        super("Login - Sistem Informasi Rental Kamera");
        setLayout(new BorderLayout());

        JLabel banner = new JLabel("Rental Kamera — Login Petugas", SwingConstants.CENTER);
        banner.setOpaque(true);
        banner.setBackground(ModernUI.PRIMARY);
        banner.setForeground(Color.WHITE);
        banner.setFont(new Font("SansSerif", Font.BOLD, 16));
        banner.setBorder(new EmptyBorder(16, 16, 16, 16));
        add(banner, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(2, 2, 8, 10));
        form.setBorder(new EmptyBorder(22, 28, 14, 28));
        form.setBackground(Color.WHITE);
        form.add(new JLabel("Username"));
        form.add(userField);
        form.add(new JLabel("Password"));
        form.add(passField);
        add(form, BorderLayout.CENTER);

        JButton btnLogin = ModernUI.button("Masuk", ModernUI.PRIMARY);
        btnLogin.addActionListener(e -> prosesLogin());
        JPanel bottom = new JPanel();
        bottom.setBackground(ModernUI.BG_LIGHT);
        bottom.setBorder(new EmptyBorder(10, 10, 12, 10));
        bottom.add(btnLogin);
        add(bottom, BorderLayout.SOUTH);

        setSize(390, 230);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getRootPane().setDefaultButton(btnLogin);
    }

    private void prosesLogin() {
        String u = userField.getText().trim();
        String p = new String(passField.getPassword());
        if (u.isEmpty() || p.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan password wajib diisi.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Petugas petugas = petugasDao.login(u, p);
            if (petugas == null) {
                JOptionPane.showMessageDialog(this, "Username atau password salah.",
                        "Login Gagal", JOptionPane.WARNING_MESSAGE);
                return;
            }
            dispose();
            new MenuUtama(petugas).setVisible(true);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Tidak dapat terhubung ke SQL Server:\n" + e.getMessage(),
                    "Kesalahan Koneksi", JOptionPane.ERROR_MESSAGE);
        }
    }
}

package rentalkamera;

import javax.swing.SwingUtilities;

import rentalkamera.view.FormLogin;

/** Titik masuk Hari 2: menjalankan Form Login -> Menu Utama -> CRUD Penyewa. */
public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FormLogin().setVisible(true));
    }
}

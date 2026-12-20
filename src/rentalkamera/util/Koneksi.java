package rentalkamera.util;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Satu-satunya kelas koneksi JDBC ke SQL Server yang membaca db.properties.
 */
public final class Koneksi {
    private static final String CONFIG_FILE = "db.properties";

    private Koneksi() {
    }

    public static Connection getConnection() throws SQLException {
        Properties props = new Properties();
        try (InputStream in = new FileInputStream(CONFIG_FILE)) {
            props.load(in);
        } catch (IOException e) {
            throw new SQLException(
                    "File db.properties tidak ditemukan di folder proyek. Salin dari db.properties.example.", e);
        }
        String url = props.getProperty("db.url", "").trim();
        String user = props.getProperty("db.user", "").trim();
        String password = props.getProperty("db.password", "");
        return DriverManager.getConnection(url, user, password);
    }
}

package rentalkamera.dao;

import java.sql.SQLException;
import java.util.List;

/** Interface generik CRUD untuk lapisan DAO (diimplementasikan PenyewaDao & PerlengkapanDao). */
public interface Dao<T> {
    void simpan(T data) throws SQLException;
    void ubah(T data) throws SQLException;
    void hapus(int id) throws SQLException;
    List<T> cariSemua() throws SQLException;
}

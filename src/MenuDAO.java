import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

// DAO: semua perintah SQL untuk tabel menu ada di sini
public class MenuDAO {

    // READ: ambil semua data menu
    public ArrayList<Object[]> getAll() throws SQLException {
        ArrayList<Object[]> data = new ArrayList<>();
        String sql = "SELECT * FROM menu ORDER BY id_menu";

        try (Connection con = Koneksi.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                data.add(new Object[] {
                        rs.getString("id_menu"),
                        rs.getString("nama_menu"),
                        rs.getString("kategori"),
                        rs.getInt("harga"),
                        rs.getInt("stok")
                });
            }
        }
        return data;
    }

    // CREATE: tambah data (pakai transaction)
    public void insert(String id, String nama, String kategori, int harga, int stok)
            throws SQLException {
        String sql = "INSERT INTO menu (id_menu, nama_menu, kategori, harga, stok) VALUES (?, ?, ?, ?, ?)";

        try (Connection con = Koneksi.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, id);
                ps.setString(2, nama);
                ps.setString(3, kategori);
                ps.setInt(4, harga);
                ps.setInt(5, stok);
                ps.executeUpdate();
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    // UPDATE: ubah data berdasarkan id (pakai transaction)
    public void update(String id, String nama, String kategori, int harga, int stok)
            throws SQLException {
        String sql = "UPDATE menu SET nama_menu=?, kategori=?, harga=?, stok=? WHERE id_menu=?";

        try (Connection con = Koneksi.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, nama);
                ps.setString(2, kategori);
                ps.setInt(3, harga);
                ps.setInt(4, stok);
                ps.setString(5, id);
                ps.executeUpdate();
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    // DELETE: hapus data berdasarkan id (pakai transaction)
    public void delete(String id) throws SQLException {
        String sql = "DELETE FROM menu WHERE id_menu=?";

        try (Connection con = Koneksi.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, id);
                ps.executeUpdate();
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }
}
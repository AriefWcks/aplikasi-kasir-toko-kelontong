package tokokelontong;

import java.sql.Connection;
import java.sql.DriverManager;
import javax.swing.JOptionPane;

public class Koneksi {
    private static Connection conn;

    public static Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            // Sesuaikan jika perlu: host, port, nama database, user, password
            String url = "jdbc:mysql://localhost:3306/toko_kelontong?useSSL=false&serverTimezone=Asia/Jakarta";
            String user = "root";
            String password = ""; // isi sesuai password MySQL Anda (XAMPP/AppServ default kosong)
            conn = DriverManager.getConnection(url, user, password);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Koneksi database gagal: " + e.getMessage());
        }
        return conn;
    }
}

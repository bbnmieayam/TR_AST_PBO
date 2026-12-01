package Controller;

import Model.Pengguna;
import Model.Role;
import Utility.Koneksi;
import Utility.Session;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginController {

    public Connection cn;

    // alasan gagal (untuk JOptionPane)
    public String pesan = "";

    public LoginController() {
        Koneksi db = new Koneksi();
        db.config();
        this.cn = db.cn;
    }

    // Cek username & password di tabel pengguna. Jika cocok, akun disimpan di Session.
    // Password dibandingkan sebagai hash SHA-256 (SHA2 di MySQL), tidak pernah disimpan sebagai teks.
    public boolean login(String username, String password) {
        this.pesan = "";
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            this.pesan = "Username dan password harus diisi.";
            return false;
        }

        String sql = "SELECT id, username, nama, role FROM pengguna WHERE username = ? AND password = SHA2(?, 256)";
        try (PreparedStatement ps = this.cn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    this.pesan = "Username atau password salah.";
                    return false;
                }
                Session.masuk(new Pengguna(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("nama"),
                        Role.valueOf(rs.getString("role"))));
                return true;
            }
        } catch (Exception e) {
            this.pesan = "Gagal login. Pastikan database aktif dan tabel pengguna sudah dibuat.";
            System.out.println("login gagal : " + e.getMessage());
            return false;
        }
    }
}

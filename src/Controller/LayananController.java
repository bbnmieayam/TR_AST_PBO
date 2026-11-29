package Controller;

import Model.Layanan;
import Utility.Koneksi;
import java.sql.Statement;
import java.sql.ResultSet;
import javax.swing.table.DefaultTableModel;

public class LayananController {

    public Statement stm;
    public ResultSet res;
    public String sql;

    // alasan gagal (untuk JOptionPane)
    public String pesan = "";

    // model tabel / tabel virtual
    DefaultTableModel dtm = new DefaultTableModel();

    // konstruktor
    public LayananController() {
        // objek koneksi
        Koneksi db = new Koneksi();
        db.config();
        this.stm = db.stm;
    }

    // Method 1: Buat model/desain tabel
    public DefaultTableModel createTable() {
        this.dtm = new DefaultTableModel();
        this.dtm.addColumn("ID Layanan");
        this.dtm.addColumn("Nama Layanan");
        this.dtm.addColumn("Harga (Rp)");
        this.dtm.addColumn("Estimasi (Menit)");
        return this.dtm;
    }

    // Method 2: SELECT semua layanan (isi JTable)
    public void tampilkanLayanan() {
        try {
            // bersihkan isi tabel virtual
            this.dtm.getDataVector().removeAllElements();
            this.dtm.fireTableDataChanged();

            // ambil semua data layanan
            this.sql = "SELECT * FROM layanan ORDER BY id";
            this.res = this.stm.executeQuery(sql);

            // masukkan hasil query ke tabel virtual
            while (res.next()) {
                Object[] obj = new Object[4];
                obj[0] = res.getInt("id");
                obj[1] = res.getString("nama");
                obj[2] = res.getDouble("harga");
                obj[3] = res.getInt("estimasi_menit");
                this.dtm.addRow(obj);
            }
        } catch (Exception e) {
            System.out.println("Query tampil layanan gagal : " + e.getMessage());
        }
    }

    // Method 3: INSERT layanan
    public boolean tambahLayanan(String nama, double harga, int estimasiMenit) {
        // Hubungkan dengan model Layanan
        Layanan ly = new Layanan(rapikan(nama), harga, estimasiMenit);

        if (!valid(ly)) {
            return false;
        }

        try {
            this.sql = "INSERT INTO layanan (nama, harga, estimasi_menit) VALUES ('"
                    + esc(ly.getNama()) + "', "
                    + ly.getHarga() + ", "
                    + ly.getEstimasiMenit() + ")";
            this.stm.executeUpdate(sql);
            return true;
        } catch (Exception e) {
            System.out.println("Query tambah layanan gagal : " + e.getMessage());
            this.pesan = "Gagal menyimpan data layanan.";
            return false;
        }
    }

    // Method 4: UPDATE layanan
    public boolean ubahLayanan(int id, String nama, double harga, int estimasiMenit) {
        Layanan ly = new Layanan(id, rapikan(nama), harga, estimasiMenit);

        if (!valid(ly)) {
            return false;
        }

        try {
            this.sql = "UPDATE layanan SET nama = '" + esc(ly.getNama())
                    + "', harga = " + ly.getHarga()
                    + ", estimasi_menit = " + ly.getEstimasiMenit()
                    + " WHERE id = " + ly.getId();
            if (this.stm.executeUpdate(sql) == 0) {
                this.pesan = "Layanan tidak ditemukan.";
                return false;
            }
            return true;
        } catch (Exception e) {
            System.out.println("Query ubah layanan gagal : " + e.getMessage());
            this.pesan = "Gagal mengubah data layanan.";
            return false;
        }
    }

    // Method 5: DELETE layanan
    // Layanan yang sudah pernah dipesan (ada di booking_layanan) ditolak
    public boolean hapusLayanan(int id) {
        try {
            this.sql = "SELECT COUNT(*) FROM booking_layanan WHERE id_layanan = " + id;
            this.res = this.stm.executeQuery(sql);
            if (res.next() && res.getInt(1) > 0) {
                this.pesan = "Layanan tidak bisa dihapus karena pernah digunakan dalam booking.";
                return false;
            }

            this.sql = "DELETE FROM layanan WHERE id = " + id;
            if (this.stm.executeUpdate(sql) == 0) {
                this.pesan = "Layanan tidak ditemukan.";
                return false;
            }
            return true;
        } catch (Exception e) {
            System.out.println("Query hapus layanan gagal : " + e.getMessage());
            this.pesan = "Gagal menghapus data layanan.";
            return false;
        }
    }

    // Method 6: SELECT satu layanan (null jika tidak ada)
    public Layanan cariLayanan(int id) {
        try {
            this.sql = "SELECT * FROM layanan WHERE id = " + id;
            this.res = this.stm.executeQuery(sql);
            if (res.next()) {
                return new Layanan(
                        res.getInt("id"),
                        res.getString("nama"),
                        res.getDouble("harga"),
                        res.getInt("estimasi_menit"));
            }
        } catch (Exception e) {
            System.out.println("Query cari layanan gagal : " + e.getMessage());
        }
        return null;
    }

    // helper

    private String rapikan(String teks) {
        return teks == null ? "" : teks.trim();
    }

    // validasi data sebelum disimpan, alasannya di this.pesan
    private boolean valid(Layanan ly) {
        if (ly.getNama().isEmpty()) {
            this.pesan = "Nama layanan tidak boleh kosong.";
            return false;
        }
        if (ly.getNama().length() > 100) {
            this.pesan = "Nama layanan maksimal 100 karakter.";
            return false;
        }
        if (ly.getHarga() <= 0) {
            this.pesan = "Harga layanan harus lebih dari 0.";
            return false;
        }
        if (ly.getEstimasiMenit() <= 0) {
            this.pesan = "Estimasi waktu pengerjaan harus lebih dari 0 menit.";
            return false;
        }
        return true;
    }

    // ' menjadi '' dan \ menjadi \\ supaya nama seperti D'Angelo tidak merusak query
    private String esc(String teks) {
        return teks == null ? "" : teks.replace("\\", "\\\\").replace("'", "''");
    }
}
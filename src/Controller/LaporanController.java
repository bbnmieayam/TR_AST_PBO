package Controller;

import Model.StatusLayanan;
import Utility.Koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.table.DefaultTableModel;

public class LaporanController {

    public Connection cn;
    public Statement stm;
    public ResultSet res;
    public String sql;

    // alasan gagal (untuk JOptionPane); dikosongkan setiap method tampil dipanggil
    public String pesan = "";

    // ringkasan laporan pendapatan terakhir yang ditampilkan (untuk label di view)
    public double totalCash = 0;
    public double totalQris = 0;
    public int jumlahTransaksi = 0;

    DefaultTableModel dtmPendapatan = new DefaultTableModel();
    DefaultTableModel dtmRiwayat = new DefaultTableModel();

    public LaporanController() {
        Koneksi db = new Koneksi();
        db.config();
        this.cn = db.cn;
        this.stm = db.stm;
    }

    // Method 1: Desain tabel virtual Laporan Pendapatan
    public DefaultTableModel createTablePendapatan() {
        if (this.dtmPendapatan.getColumnCount() == 0) {
            this.dtmPendapatan.addColumn("No Transaksi");
            this.dtmPendapatan.addColumn("Tanggal Bayar");
            this.dtmPendapatan.addColumn("Pelanggan");
            this.dtmPendapatan.addColumn("Terapis");
            this.dtmPendapatan.addColumn("Layanan");
            this.dtmPendapatan.addColumn("Metode");
            this.dtmPendapatan.addColumn("Dibayar");
            this.dtmPendapatan.addColumn("Kembalian");
        }
        return this.dtmPendapatan;
    }

    // Method 2: Desain tabel virtual Riwayat Layanan Pelanggan
    public DefaultTableModel createTableRiwayat() {
        if (this.dtmRiwayat.getColumnCount() == 0) {
            this.dtmRiwayat.addColumn("Tanggal");
            this.dtmRiwayat.addColumn("Jam");
            this.dtmRiwayat.addColumn("Nama Pelanggan");
            this.dtmRiwayat.addColumn("Layanan");
            this.dtmRiwayat.addColumn("Terapis");
            this.dtmRiwayat.addColumn("Biaya (Rp)");
            this.dtmRiwayat.addColumn("Status");
        }
        return this.dtmRiwayat;
    }

    // Method 3: Laporan Pendapatan berdasarkan rentang tanggal (YYYY-MM-DD, kedua ujung ikut dihitung)
    // return total pendapatan; jika input salah, return 0 dan alasannya ada di this.pesan
    public double tampilkanLaporanPendapatan(String tanggalMulai, String tanggalSelesai) {
        this.pesan = "";
        LocalDate dari;
        LocalDate sampai;
        try {
            dari = LocalDate.parse(tanggalMulai == null ? "" : tanggalMulai.trim());
            sampai = LocalDate.parse(tanggalSelesai == null ? "" : tanggalSelesai.trim());
        } catch (DateTimeParseException e) {
            this.pesan = "Format tanggal harus YYYY-MM-DD, contoh 2026-11-29.";
            return 0;
        }
        if (dari.isAfter(sampai)) {
            this.pesan = "Tanggal mulai tidak boleh setelah tanggal selesai.";
            return 0;
        }
        return muatPendapatan(dari.toString(), sampai.toString());
    }

    // Method 4: seluruh pendapatan tanpa filter tanggal
    public double tampilkanSemuaPendapatan() {
        this.pesan = "";
        return muatPendapatan(null, null);
    }

    // Isi tabel pendapatan: satu baris per pembayaran.
    // Pendapatan (kotak ringkasan) dihitung dari total biaya booking, bukan dari uang yang
    // diterima, karena pembayaran CASH bisa lebih besar dari total (selisihnya kembalian).
    // Tabel menampilkan Dibayar dan Kembalian; total = Dibayar - Kembalian.
    // Nama layanan digabung koma karena satu booking boleh punya beberapa layanan.
    private double muatPendapatan(String dari, String sampai) {
        double total = 0;
        this.totalCash = 0;
        this.totalQris = 0;
        this.jumlahTransaksi = 0;
        this.dtmPendapatan.setRowCount(0);

        boolean pakaiFilter = dari != null && sampai != null;
        try {
            this.sql = "SELECT pb.id, pb.waktu_bayar, pl.nama AS pelanggan, "
                    + "GROUP_CONCAT(l.nama SEPARATOR ', ') AS layanan, "
                    + "pg.nama AS pegawai, pb.metode, b.total_biaya, pb.jumlah_bayar, pb.kembalian "
                    + "FROM pembayaran pb "
                    + "JOIN booking b ON b.id = pb.id_booking "
                    + "JOIN pelanggan pl ON pl.id = b.id_pelanggan "
                    + "JOIN pegawai pg ON pg.id = b.id_pegawai "
                    + "JOIN booking_layanan bl ON bl.id_booking = b.id "
                    + "JOIN layanan l ON l.id = bl.id_layanan "
                    + (pakaiFilter ? "WHERE DATE(pb.waktu_bayar) BETWEEN ? AND ? " : "")
                    + "GROUP BY pb.id, pb.waktu_bayar, pl.nama, pg.nama, pb.metode, "
                    + "b.total_biaya, pb.jumlah_bayar, pb.kembalian "
                    + "ORDER BY pb.waktu_bayar DESC";

            try (PreparedStatement ps = this.cn.prepareStatement(this.sql)) {
                if (pakaiFilter) {
                    ps.setString(1, dari);
                    ps.setString(2, sampai);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        double nominal = rs.getDouble("total_biaya");
                        String metode = rs.getString("metode");
                        total += nominal;
                        if ("CASH".equals(metode)) {
                            this.totalCash += nominal;
                        } else if ("QRIS".equals(metode)) {
                            this.totalQris += nominal;
                        }
                        this.jumlahTransaksi++;

                        Object[] obj = new Object[8];
                        obj[0] = rs.getInt("id");
                        obj[1] = rs.getString("waktu_bayar");
                        obj[2] = rs.getString("pelanggan");
                        obj[3] = rs.getString("pegawai");
                        obj[4] = rs.getString("layanan");
                        obj[5] = metode;
                        obj[6] = rs.getDouble("jumlah_bayar");
                        obj[7] = rs.getDouble("kembalian");
                        this.dtmPendapatan.addRow(obj);
                    }
                }
            }
        } catch (Exception e) {
            this.pesan = "Gagal memuat laporan pendapatan.";
            System.out.println("muatPendapatan gagal : " + e.getMessage());
        }
        return total;
    }

    // Method 5: Riwayat layanan satu pelanggan (semua booking, dari yang terbaru)
    public void tampilkanRiwayatPelanggan(int idPelanggan) {
        this.pesan = "";
        this.dtmRiwayat.setRowCount(0);
        try {
            this.sql = "SELECT b.waktu_mulai, pl.nama AS pelanggan, "
                    + "GROUP_CONCAT(l.nama SEPARATOR ', ') AS layanan, "
                    + "pg.nama AS pegawai, b.total_biaya, b.status "
                    + "FROM booking b "
                    + "JOIN pelanggan pl ON pl.id = b.id_pelanggan "
                    + "JOIN pegawai pg ON pg.id = b.id_pegawai "
                    + "JOIN booking_layanan bl ON bl.id_booking = b.id "
                    + "JOIN layanan l ON l.id = bl.id_layanan "
                    + "WHERE b.id_pelanggan = ? "
                    + "GROUP BY b.id, pl.nama, pg.nama, b.waktu_mulai, b.total_biaya, b.status "
                    + "ORDER BY b.waktu_mulai DESC";

            try (PreparedStatement ps = this.cn.prepareStatement(this.sql)) {
                ps.setInt(1, idPelanggan);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Timestamp mulai = rs.getTimestamp("waktu_mulai");

                        Object[] obj = new Object[7];
                        obj[0] = mulai.toLocalDateTime().toLocalDate().toString(); // 2026-11-29
                        obj[1] = mulai.toLocalDateTime().toLocalTime().toString(); // 14:30
                        obj[2] = rs.getString("pelanggan");
                        obj[3] = rs.getString("layanan");
                        obj[4] = rs.getString("pegawai");
                        obj[5] = rs.getDouble("total_biaya");
                        obj[6] = StatusLayanan.fromString(rs.getString("status")).getLabel();
                        this.dtmRiwayat.addRow(obj);
                    }
                }
            }
        } catch (Exception e) {
            this.pesan = "Gagal memuat riwayat layanan pelanggan.";
            System.out.println("tampilkanRiwayatPelanggan gagal : " + e.getMessage());
        }
    }

    // Method 6: data lengkap satu nota (satu pembayaran)
    // return {id, waktu bayar, pelanggan, layanan, pegawai, metode, total biaya, jumlah bayar, kembalian}
    // atau null jika tidak ditemukan / gagal (alasannya di this.pesan)
    public String[] dataNota(int idPembayaran) {
        this.pesan = "";
        try {
            this.sql = "SELECT pb.id, pb.waktu_bayar, pl.nama AS pelanggan, "
                    + "GROUP_CONCAT(l.nama SEPARATOR ', ') AS layanan, "
                    + "pg.nama AS pegawai, pb.metode, b.total_biaya, pb.jumlah_bayar, pb.kembalian "
                    + "FROM pembayaran pb "
                    + "JOIN booking b ON b.id = pb.id_booking "
                    + "JOIN pelanggan pl ON pl.id = b.id_pelanggan "
                    + "JOIN pegawai pg ON pg.id = b.id_pegawai "
                    + "JOIN booking_layanan bl ON bl.id_booking = b.id "
                    + "JOIN layanan l ON l.id = bl.id_layanan "
                    + "WHERE pb.id = ? "
                    + "GROUP BY pb.id, pb.waktu_bayar, pl.nama, pg.nama, pb.metode, "
                    + "b.total_biaya, pb.jumlah_bayar, pb.kembalian";
            try (PreparedStatement ps = this.cn.prepareStatement(this.sql)) {
                ps.setInt(1, idPembayaran);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return new String[]{
                            rs.getString("id"),
                            rs.getString("waktu_bayar"),
                            rs.getString("pelanggan"),
                            rs.getString("layanan"),
                            rs.getString("pegawai"),
                            rs.getString("metode"),
                            rs.getString("total_biaya"),
                            rs.getString("jumlah_bayar"),
                            rs.getString("kembalian")
                        };
                    }
                }
            }
            this.pesan = "Nota tidak ditemukan.";
        } catch (Exception e) {
            this.pesan = "Gagal memuat nota.";
            System.out.println("dataNota gagal : " + e.getMessage());
        }
        return null;
    }
}
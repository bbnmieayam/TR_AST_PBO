package View;

import Model.Pengguna;
import Utility.Session;
import java.awt.Component;
import java.awt.Container;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

// Pindah antar form + pembatasan menu sesuai peran (Admin / Staff).
public class Navigasi {

    // false = tombol menu tanpa akses dinonaktifkan (abu-abu), true = disembunyikan
    private static final boolean SEMBUNYIKAN_MENU = false;

    // Pindah dari satu form ke form lain: form tujuan dibuka, form asal ditutup.
    // Jika peran pengguna tidak boleh membuka form tujuan, perpindahan dibatalkan.
    public static void pindah(JFrame dari, JFrame tujuan) {
        String menu = tujuan.getClass().getSimpleName();
        if (!Session.boleh(menu)) {
            tujuan.dispose();
            JOptionPane.showMessageDialog(dari, "Akun Anda tidak punya akses ke menu ini.");
            return;
        }
        tujuan.setLocationRelativeTo(dari);
        tujuan.setVisible(true);
        dari.dispose();
    }

    // Dipanggil di konstruktor setiap form (setelah siapkan()):
    //  - belum login            -> arahkan ke form Login
    //  - tombol menu           -> yang tidak boleh diakses dinonaktifkan
    //  - menu "Akun"           -> nama akun yang login + tombol Keluar
    public static void terapkanAkses(JFrame frame) {
        if (!Session.sudahMasuk()) {
            // form dijalankan langsung tanpa login: tutup setelah main() selesai, lalu buka Login
            SwingUtilities.invokeLater(() -> {
                frame.dispose();
                new Login().setVisible(true);
            });
            return;
        }
        aturTombolMenu(frame.getContentPane());
        pasangMenuAkun(frame);
        frame.pack(); // ukuran jendela menyesuaikan setelah menu ditambahkan
    }

    // cari tombol menu (Layanan, Booking, ...) di seluruh isi form, lalu batasi sesuai peran
    private static void aturTombolMenu(Container wadah) {
        for (Component k : wadah.getComponents()) {
            if (k instanceof JButton) {
                String menu = namaMenu(((JButton) k).getText());
                if (menu != null && !Session.boleh(menu)) {
                    if (SEMBUNYIKAN_MENU) {
                        k.setVisible(false);
                    } else {
                        k.setEnabled(false);
                        ((JButton) k).setToolTipText("Tidak ada akses untuk akun ini");
                    }
                }
            }
            if (k instanceof Container) {
                aturTombolMenu((Container) k);
            }
        }
    }

    // teks tombol -> nama kelas form; null jika bukan tombol menu
    private static String namaMenu(String teks) {
        if (teks == null) {
            return null;
        }
        switch (teks.trim()) {
            case "Booking":
                return "Pemesanan";
            case "Layanan":
            case "Pembayaran":
            case "Pegawai":
            case "Pelanggan":
            case "Laporan":
                return teks.trim();
            default:
                return null;
        }
    }

    private static void pasangMenuAkun(JFrame frame) {
        JMenuBar bar = frame.getJMenuBar();
        if (bar == null) {
            bar = new JMenuBar();
            frame.setJMenuBar(bar);
        }
        Pengguna p = Session.getPengguna();

        JMenu akun = new JMenu("Akun");
        JMenuItem info = new JMenuItem(p.getNama() + " (" + p.getRole().getLabel() + ")");
        info.setEnabled(false);
        JMenuItem keluar = new JMenuItem("Keluar");
        keluar.addActionListener(e -> keluar(frame));

        akun.add(info);
        akun.addSeparator();
        akun.add(keluar);
        bar.add(akun);
    }

    private static void keluar(JFrame frame) {
        int jawab = JOptionPane.showConfirmDialog(frame, "Keluar dari akun ini?", "Keluar",
                JOptionPane.YES_NO_OPTION);
        if (jawab == JOptionPane.YES_OPTION) {
            Session.keluar();
            Login login = new Login();
            login.setLocationRelativeTo(frame);
            login.setVisible(true);
            frame.dispose();
        }
    }
}

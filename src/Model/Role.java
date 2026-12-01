package Model;

import java.util.Arrays;
import java.util.List;

// Peran pengguna dan menu yang boleh dibuka.
// Nama menu = nama kelas form di package View (Pemesanan = menu "Booking").
public enum Role {
    ADMIN("Admin", "Pemesanan", "Pembayaran", "Laporan"),
    STAFF("Staff", "Layanan", "Pegawai", "Pelanggan");

    private final String label;
    private final List<String> menu;

    Role(String label, String... menu) {
        this.label = label;
        this.menu = Arrays.asList(menu);
    }

    public String getLabel() {
        return label;
    }

    // apakah peran ini boleh membuka menu tersebut
    public boolean boleh(String namaMenu) {
        return menu.contains(namaMenu);
    }

    // menu pertama yang dibuka setelah login
    public String getMenuAwal() {
        return menu.get(0);
    }

    @Override
    public String toString() {
        return label;
    }
}

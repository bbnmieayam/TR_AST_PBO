package Utility;

import Model.Pengguna;

// Menyimpan siapa yang sedang login selama aplikasi berjalan.
public class Session {

    private static Pengguna pengguna;

    public static void masuk(Pengguna p) {
        pengguna = p;
    }

    public static void keluar() {
        pengguna = null;
    }

    public static Pengguna getPengguna() {
        return pengguna;
    }

    public static boolean sudahMasuk() {
        return pengguna != null;
    }

    // true jika ada yang login DAN perannya boleh membuka menu tersebut
    public static boolean boleh(String namaMenu) {
        return pengguna != null && pengguna.getRole().boleh(namaMenu);
    }
}

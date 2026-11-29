package View;

import javax.swing.JFrame;

// Pindah dari satu form ke form lain: form tujuan dibuka, form asal ditutup.
public class Navigasi {

    public static void pindah(JFrame dari, JFrame tujuan) {
        tujuan.setLocationRelativeTo(dari);
        tujuan.setVisible(true);
        dari.dispose();
    }
}

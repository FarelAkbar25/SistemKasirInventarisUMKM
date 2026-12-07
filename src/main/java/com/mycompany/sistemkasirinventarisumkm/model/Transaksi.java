package com.mycompany.sistemkasirinventarisumkm.model;

import java.util.Locale;

/**
 * Kelas utilitas pada layer Model untuk pemformatan mata uang Rupiah.
 */
public class Transaksi {

    /**
     * Mengubah nilai angka bulat menjadi format mata uang Rupiah dengan pemisah ribuan.
     *
     * @param nominal angka nominal dalam Rupiah
     * @return string terformat, misalnya "Rp 15.000"
     */
    public static String formatRupiah(int nominal) {
        return "Rp " + String.format(Locale.US, "%,d", nominal).replace(',', '.');
    }
}

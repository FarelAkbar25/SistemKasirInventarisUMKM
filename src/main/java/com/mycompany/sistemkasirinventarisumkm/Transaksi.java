/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.sistemkasirinventarisumkm;

import java.util.Locale;

public class Transaksi {
    
    // Format angka menjadi Rupiah (contoh: 10000 -> Rp 10.000)
    public static String formatRupiah(int nominal) {
        return "Rp " + String.format(Locale.US, "%,d", nominal).replace(',', '.');
    }

    // Metode lama (tetap disimpan untuk kompatibilitas base code)
    public static void cetakStruk(Barang barang, int jumlahBeli, int totalHarga) {
        System.out.println(buatTeksStruk(barang, jumlahBeli, totalHarga));
    }

    // Metode teks struk yang sudah dirapikan
    public static String buatTeksStruk(Barang barang, int jumlahBeli, int totalHarga) {
        return "STRUK PEMBELIAN UMKM\n"
             + "----------------------------------\n"
             + "Nama Barang  : " + barang.getNamaBarang() + "\n"
             + "Harga Satuan : " + formatRupiah(barang.getHarga()) + "\n"
             + "Jumlah Beli  : " + jumlahBeli + " pcs\n"
             + "----------------------------------\n"
             + "TOTAL BAYAR  : " + formatRupiah(totalHarga) + "\n"
             + "----------------------------------\n"
             + "Terima Kasih Telah Berbelanja";
    }
}
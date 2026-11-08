/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.sistemkasirinventarisumkm;

public class Transaksi {
    
    // Method khusus untuk memproses dan mencetak struk
    public static void cetakStruk(Barang barang, int jumlahBeli, int totalHarga) {
        System.out.println("\n==================================");
        System.out.println("      STRUK PEMBELIAN UMKM        ");
        System.out.println("==================================");
        System.out.println("Nama Barang : " + barang.getNamaBarang());
        System.out.println("Harga Satuan: Rp" + barang.getHarga());
        System.out.println("Jumlah Beli : " + jumlahBeli + " pcs");
        System.out.println("----------------------------------");
        System.out.println("TOTAL BAYAR : Rp" + totalHarga);
        System.out.println("==================================");
        System.out.println("   Terima Kasih Telah Berbelanja  ");
        System.out.println("==================================\n");
    }
}
package com.mycompany.sistemkasirinventarisumkm;

import java.io.*;
import java.util.ArrayList;
import java.util.Scanner;

public class App {
    
    // File eksternal tempat membekukan data
    static final String FILE_NAME = "data_inventaris.dat";

    public static void main(String[] args) {
        // Class Scanner untuk menerima input user
        Scanner input = new Scanner(System.in);
        
        // Membangkitkan data dari file saat aplikasi dijalankan (Deserialization)
        ArrayList<Barang> daftarBarang = muatData(); 
        
        // Instansiasi Object Admin
        Admin admin = new Admin("Farel Akbar", "ADM-01");
        
        System.out.println("========================================");
        System.out.println("Selamat Datang, " + admin.getNama());
        admin.tampilkanRole();
        System.out.println("========================================");
        
        boolean berjalan = true;
        
        // Control Flow: Perulangan Menu
        while (berjalan) {
            System.out.println("\n--- Sistem Kasir & Inventaris UMKM ---");
            System.out.println("1. Tambah Stok Barang Baru");
            System.out.println("2. Lihat Daftar Inventaris");
            System.out.println("3. Transaksi Kasir");
            System.out.println("4. Simpan Data & Keluar");
            System.out.print("Pilih menu (1-4): ");
            
            int pilihan = input.nextInt();
            input.nextLine(); // Membersihkan sisa input (newline)
            
            // Control Flow: Percabangan
            switch (pilihan) {
                case 1:
                    System.out.print("Masukkan Nama Barang: ");
                    String nama = input.nextLine();
                    System.out.print("Masukkan Harga (Rp): ");
                    int harga = input.nextInt();
                    System.out.print("Masukkan Jumlah Stok: ");
                    int stok = input.nextInt();
                    
                    Barang barangBaru = new Barang(nama, harga, stok);
                    daftarBarang.add(barangBaru);
                    System.out.println(">> Barang berhasil ditambahkan ke inventaris!");
                    break;
                    
                case 2:
                    System.out.println("\n--- Data Inventaris Saat Ini ---");
                    if (daftarBarang.isEmpty()) {
                        System.out.println("Stok gudang masih kosong.");
                    } else {
                        for (int i = 0; i < daftarBarang.size(); i++) {
                            Barang b = daftarBarang.get(i);
                            System.out.println((i + 1) + ". " + b.getNamaBarang() + " | Rp" + b.getHarga() + " | Stok: " + b.getStok());
                        }
                    }
                    break; // Diperbaiki dari "k;"
                    
                case 3:
                    System.out.println("\n--- Menu Kasir ---");
                    if (daftarBarang.isEmpty()) {
                        System.out.println("Tidak bisa bertransaksi. Data barang kosong.");
                    } else {
                        System.out.print("Pilih nomor urut barang yang dibeli: ");
                        int noBarang = input.nextInt();
                        
                        if (noBarang > 0 && noBarang <= daftarBarang.size()) {
                            Barang b = daftarBarang.get(noBarang - 1);
                            System.out.print("Berapa jumlah yang dibeli? : ");
                            int jumlah = input.nextInt();
                            
                            if (b.getStok() >= jumlah) {
                                // Mengurangi stok barang setelah terjual
                                b.setStok(b.getStok() - jumlah); 
                                int total = b.getHarga() * jumlah;
                                
                                // Memanggil class Transaksi untuk mencetak struk
                                Transaksi.cetakStruk(b, jumlah, total);
                                
                                System.out.println(">> Sisa stok " + b.getNamaBarang() + " di inventaris: " + b.getStok());
                            } else {
                                System.out.println(">> Gagal! Stok tidak mencukupi.");
                            }
                        } else {
                            System.out.println(">> Nomor barang tidak valid.");
                        }
                    }
                    break;
                    
                case 4:
                    // Menyimpan objek ke file sebelum aplikasi ditutup (Serialization)
                    simpanData(daftarBarang);
                    System.out.println(">> Data inventaris berhasil disimpan.");
                    System.out.println(">> Keluar dari sistem...");
                    berjalan = false; 
                    break;
                    
                default:
                    System.out.println(">> Pilihan tidak valid. Silakan coba lagi.");
            }
        }
        input.close();
    }

    // Method Object Serialization (Membekukan data ke Harddisk)
    public static void simpanData(ArrayList<Barang> daftar) {
        try {
            FileOutputStream fileKeluar = new FileOutputStream(FILE_NAME);
            ObjectOutputStream mesinPembeku = new ObjectOutputStream(fileKeluar);
            mesinPembeku.writeObject(daftar);
            mesinPembeku.close();
        } catch (Exception e) {
            System.out.println("Terjadi error saat menyimpan data: " + e.getMessage());
        }
    }

    // Method Object Deserialization (Menghidupkan data biner dari Harddisk)
    public static ArrayList<Barang> muatData() {
        ArrayList<Barang> daftar = new ArrayList<>();
        try {
            FileInputStream fileMasuk = new FileInputStream(FILE_NAME);
            ObjectInputStream mesinPembangkit = new ObjectInputStream(fileMasuk);
            daftar = (ArrayList<Barang>) mesinPembangkit.readObject();
            mesinPembangkit.close();
        } catch (Exception e) {
            System.out.println(">> File data belum ada, membuat database inventaris baru...");
        }
        return daftar;
    }
}
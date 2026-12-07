package com.mycompany.sistemkasirinventarisumkm.model;

/**
 * Kelas Model entitas Barang pada inventaris UMKM.
 * Menerapkan prinsip Encapsulation untuk melindungi atribut produk.
 */
public class Barang {
    private String namaBarang;
    private int harga;
    private int stok;

    /**
     * Konstruktor untuk membuat objek Barang baru.
     *
     * @param namaBarang nama produk atau minuman
     * @param harga      harga satuan barang dalam Rupiah
     * @param stok       jumlah ketersediaan stok barang
     */
    public Barang(String namaBarang, int harga, int stok) {
        this.namaBarang = namaBarang;
        this.harga = harga;
        this.stok = stok;
    }

    /**
     * Mengambil nama barang.
     *
     * @return nama barang
     */
    public String getNamaBarang() {
        return namaBarang;
    }

    /**
     * Mengubah nama barang.
     *
     * @param namaBarang nama barang baru
     */
    public void setNamaBarang(String namaBarang) {
        this.namaBarang = namaBarang;
    }

    /**
     * Mengambil harga satuan barang.
     *
     * @return harga satuan dalam Rupiah
     */
    public int getHarga() {
        return harga;
    }

    /**
     * Mengubah harga satuan barang.
     *
     * @param harga harga satuan baru
     */
    public void setHarga(int harga) {
        this.harga = harga;
    }

    /**
     * Mengambil jumlah stok barang saat ini.
     *
     * @return jumlah stok tersisa
     */
    public int getStok() {
        return stok;
    }

    /**
     * Memperbarui jumlah stok barang.
     *
     * @param stok jumlah stok terbaru
     */
    public void setStok(int stok) {
        this.stok = stok;
    }
}

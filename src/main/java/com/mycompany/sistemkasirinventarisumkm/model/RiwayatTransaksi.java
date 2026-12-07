package com.mycompany.sistemkasirinventarisumkm.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Kelas Model untuk menyimpan catatan setiap transaksi penjualan yang berhasil.
 * Digunakan untuk menampilkan daftar barang terjual, metode pembayaran, dan menghitung omzet owner.
 */
public class RiwayatTransaksi {
    private final LocalDate tanggal;
    private final String namaBarang;
    private final int hargaSatuan;
    private final int jumlahTerjual;
    private final int totalBayar;
    private final int uangTunai;
    private final int kembalian;
    private final String namaOperator;
    private final String metodePembayaran;

    /**
     * Konstruktor kompatibilitas dengan metode pembayaran default "Cash".
     */
    public RiwayatTransaksi(LocalDate tanggal, String namaBarang, int hargaSatuan,
                            int jumlahTerjual, int totalBayar, int uangTunai,
                            int kembalian, String namaOperator) {
        this(tanggal, namaBarang, hargaSatuan, jumlahTerjual, totalBayar,
                uangTunai, kembalian, namaOperator, "Cash");
    }

    /**
     * Konstruktor lengkap untuk membuat catatan riwayat transaksi dengan metode pembayaran.
     *
     * @param tanggal          tanggal transaksi dilakukan
     * @param namaBarang       nama barang yang dibeli
     * @param hargaSatuan      harga per unit saat transaksi
     * @param jumlahTerjual    kuantitas barang yang terjual
     * @param totalBayar       total tagihan transaksi
     * @param uangTunai        nominal pembayaran yang diterima
     * @param kembalian        selisih pembayaran dengan total bayar
     * @param namaOperator     nama kasir atau admin yang memproses
     * @param metodePembayaran metode pembayaran (Cash, QRIS, atau Transfer Bank)
     */
    public RiwayatTransaksi(LocalDate tanggal, String namaBarang, int hargaSatuan,
                            int jumlahTerjual, int totalBayar, int uangTunai,
                            int kembalian, String namaOperator, String metodePembayaran) {
        this.tanggal = tanggal;
        this.namaBarang = namaBarang;
        this.hargaSatuan = hargaSatuan;
        this.jumlahTerjual = jumlahTerjual;
        this.totalBayar = totalBayar;
        this.uangTunai = uangTunai;
        this.kembalian = kembalian;
        this.namaOperator = namaOperator;
        this.metodePembayaran = (metodePembayaran == null || metodePembayaran.trim().isEmpty())
                ? "Cash" : metodePembayaran.trim();
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public String getTanggalFormatted() {
        return tanggal.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
    }

    public String getNamaBarang() {
        return namaBarang;
    }

    public int getHargaSatuan() {
        return hargaSatuan;
    }

    public int getJumlahTerjual() {
        return jumlahTerjual;
    }

    public int getTotalBayar() {
        return totalBayar;
    }

    public int getUangTunai() {
        return uangTunai;
    }

    public int getKembalian() {
        return kembalian;
    }

    public String getNamaOperator() {
        return namaOperator;
    }

    public String getMetodePembayaran() {
        return metodePembayaran;
    }
}
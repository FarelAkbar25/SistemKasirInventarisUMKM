package com.mycompany.sistemkasirinventarisumkm.model;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Kelas utama pada layer Model yang mengelola logika bisnis, aturan validasi batas input,
 * penyimpanan data ke file CSV, serta perhitungan pendapatan harian owner.
 */
public class InventarisModel {

    // Konstanta aturan bisnis (Clean Code: bebas magic numbers)
    public static final int MIN_PANJANG_NAMA = 3;
    public static final int MAX_PANJANG_NAMA = 40;
    public static final int HARGA_MIN = 1_000;
    public static final int HARGA_MAX = 10_000_000;
    public static final int STOK_MIN = 1;
    public static final int STOK_MAX = 1_000;
    public static final int MAX_JUMLAH_BELI = 100;
    public static final int MAX_NOMINAL_TRANSAKSI = 25_000_000;

    // Konstanta format penyimpanan CSV
    private static final String METODE_TUNAI = "Cash";
    private static final String DELIMITER = ";";
    private static final String HEADER_INVENTARIS = "nama_barang;harga;stok";
    private static final String HEADER_RIWAYAT_LAMA = "tanggal;nama_barang;harga_satuan;jumlah_terjual;total_bayar;uang_tunai;kembalian;nama_operator";
    private static final String HEADER_RIWAYAT = "tanggal;nama_barang;harga_satuan;jumlah_terjual;total_bayar;uang_tunai;kembalian;nama_operator;metode_pembayaran";
    private static final int JUMLAH_KOLOM_INVENTARIS = 3;
    private static final int JUMLAH_KOLOM_RIWAYAT_LAMA = 8;
    private static final int JUMLAH_KOLOM_RIWAYAT = 9;

    private final String fileInventaris;
    private final String fileRiwayat;
    private final ArrayList<Barang> daftarBarang;
    private final ArrayList<RiwayatTransaksi> daftarRiwayat;

    /**
     * Konstruktor default menggunakan nama file CSV standar aplikasi.
     */
    public InventarisModel() {
        this("data_inventaris.csv", "riwayat_transaksi.csv");
    }

    /**
     * Konstruktor dengan parameter path file CSV untuk memudahkan isolasi saat Unit Testing.
     *
     * @param fileInventaris nama file CSV penyimpanan data barang
     * @param fileRiwayat    nama file CSV penyimpanan riwayat penjualan
     */
    public InventarisModel(String fileInventaris, String fileRiwayat) {
        this.fileInventaris = fileInventaris;
        this.fileRiwayat = fileRiwayat;
        this.daftarBarang = muatInventaris();
        this.daftarRiwayat = muatRiwayat();
    }

    /**
     * Memvalidasi dan menambahkan barang baru ke daftar inventaris lalu menyimpannya ke CSV.
     * Menolak penambahan jika nama barang sudah terdaftar (case-insensitive).
     *
     * @param nama  nama barang (wajib mengandung huruf, 3-40 karakter)
     * @param harga harga satuan barang (Rp 1.000 - Rp 10.000.000)
     * @param stok  jumlah stok awal (1 - 1.000 pcs)
     * @return objek Barang yang berhasil ditambahkan
     * @throws IllegalArgumentException jika input melanggar aturan validasi atau nama barang sudah ada
     */
    public Barang tambahBarang(String nama, int harga, int stok) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama barang wajib diisi!");
        }
        String namaBersih = nama.trim();
        if (namaBersih.length() < MIN_PANJANG_NAMA || namaBersih.length() > MAX_PANJANG_NAMA) {
            throw new IllegalArgumentException("Panjang nama barang harus antara "
                    + MIN_PANJANG_NAMA + " hingga " + MAX_PANJANG_NAMA + " karakter!");
        }
        if (!namaBersih.matches(".*[a-zA-Z]+.*") || !namaBersih.matches("[a-zA-Z0-9\\s.-]+")) {
            throw new IllegalArgumentException("Nama barang wajib mengandung huruf (tidak boleh angka saja atau simbol tidak valid)!");
        }
        for (Barang b : daftarBarang) {
            if (b.getNamaBarang().equalsIgnoreCase(namaBersih)) {
                throw new IllegalArgumentException("Barang dengan nama '" + namaBersih + "' sudah terdaftar di inventaris!");
            }
        }
        if (harga < HARGA_MIN || harga > HARGA_MAX) {
            throw new IllegalArgumentException("Harga barang harus di antara "
                    + Transaksi.formatRupiah(HARGA_MIN) + " hingga " + Transaksi.formatRupiah(HARGA_MAX) + "!");
        }
        if (stok < STOK_MIN || stok > STOK_MAX) {
            throw new IllegalArgumentException("Jumlah stok harus di antara "
                    + STOK_MIN + " hingga " + STOK_MAX + " pcs!");
        }

        Barang barangBaru = new Barang(namaBersih, harga, stok);
        daftarBarang.add(barangBaru);
        simpanInventaris();
        return barangBaru;
    }

    /**
     * Menghapus barang dari daftar inventaris berdasarkan nomor urut lalu memperbarui file CSV.
     *
     * @param nomorUrut nomor urut barang pada daftar (mulai dari 1)
     * @return objek Barang yang berhasil dihapus
     * @throws IllegalArgumentException jika inventaris kosong atau nomor urut tidak valid
     */
    public Barang hapusBarang(int nomorUrut) {
        if (daftarBarang.isEmpty()) {
            throw new IllegalArgumentException("Inventaris masih kosong. Tidak ada barang yang dapat dihapus!");
        }
        if (nomorUrut < 1 || nomorUrut > daftarBarang.size()) {
            throw new IllegalArgumentException("Nomor urut barang yang akan dihapus tidak valid!");
        }

        Barang barangDihapus = daftarBarang.remove(nomorUrut - 1);
        simpanInventaris();
        return barangDihapus;
    }

    /**
     * Memvalidasi ketersediaan barang, jumlah pembelian, dan batas nominal transaksi.
     *
     * @param nomorUrut  nomor urut barang pada daftar (mulai dari 1)
     * @param jumlahBeli kuantitas barang yang dibeli (1 - 100 pcs)
     * @return objek Barang yang valid untuk ditransaksikan
     * @throws IllegalArgumentException jika inventaris kosong, nomor tidak valid, stok kurang, atau melebihi batas nominal
     */
    public Barang validasiSebelumTransaksi(int nomorUrut, int jumlahBeli) {
        if (daftarBarang.isEmpty()) {
            throw new IllegalArgumentException("Inventaris masih kosong. Tambahkan barang terlebih dahulu!");
        }
        if (nomorUrut < 1 || nomorUrut > daftarBarang.size()) {
            throw new IllegalArgumentException("Nomor urut barang tidak ditemukan di daftar!");
        }
        if (jumlahBeli < 1 || jumlahBeli > MAX_JUMLAH_BELI) {
            throw new IllegalArgumentException("Jumlah pembelian harus antara 1 hingga " + MAX_JUMLAH_BELI + " pcs per transaksi!");
        }

        Barang barangDipilih = daftarBarang.get(nomorUrut - 1);
        if (barangDipilih.getStok() < jumlahBeli) {
            throw new IllegalArgumentException("Stok '" + barangDipilih.getNamaBarang()
                    + "' tidak mencukupi (tersisa " + barangDipilih.getStok() + " pcs)!");
        }

        long totalHitung = (long) barangDipilih.getHarga() * jumlahBeli;
        if (totalHitung > MAX_NOMINAL_TRANSAKSI) {
            throw new IllegalArgumentException("Total belanja melebihi batas maksimal transaksi ("
                    + Transaksi.formatRupiah(MAX_NOMINAL_TRANSAKSI) + ")!");
        }
        return barangDipilih;
    }

    /**
     * Memvalidasi dan memproses transaksi penjualan tunai (Cash), menghitung kembalian,
     * mengurangi stok barang, dan mencatat riwayat ke CSV.
     *
     * @param nomorUrut    nomor urut barang pada daftar (mulai dari 1)
     * @param jumlahBeli   kuantitas barang yang dibeli (1 - 100 pcs)
     * @param uangTunai    nominal uang tunai dari pembeli (maksimal Rp 25.000.000)
     * @param namaOperator nama kasir atau admin yang bertugas
     * @return objek RiwayatTransaksi hasil pemrosesan
     * @throws IllegalArgumentException jika stok kurang, nominal melebihi batas, atau uang tunai kurang
     */
    public RiwayatTransaksi prosesTransaksi(int nomorUrut, int jumlahBeli, int uangTunai, String namaOperator) {
        Barang barangDipilih = validasiSebelumTransaksi(nomorUrut, jumlahBeli);
        int totalBayar = barangDipilih.getHarga() * jumlahBeli;

        if (uangTunai > MAX_NOMINAL_TRANSAKSI) {
            throw new IllegalArgumentException("Nominal uang tunai maksimal adalah "
                    + Transaksi.formatRupiah(MAX_NOMINAL_TRANSAKSI) + "!");
        }
        if (uangTunai < totalBayar) {
            throw new IllegalArgumentException("Uang tunai kurang! Total tagihan sebesar "
                    + Transaksi.formatRupiah(totalBayar) + ".");
        }

        barangDipilih.setStok(barangDipilih.getStok() - jumlahBeli);
        int kembalian = uangTunai - totalBayar;

        RiwayatTransaksi transaksiBaru = new RiwayatTransaksi(
                LocalDate.now(),
                barangDipilih.getNamaBarang(),
                barangDipilih.getHarga(),
                jumlahBeli,
                totalBayar,
                uangTunai,
                kembalian,
                namaOperator,
                METODE_TUNAI
        );

        daftarRiwayat.add(transaksiBaru);
        simpanInventaris();
        simpanRiwayat();
        return transaksiBaru;
    }

    /**
     * Menyaring daftar riwayat transaksi berdasarkan tanggal tertentu.
     * Jika tanggal bernilai null, seluruh riwayat transaksi dikembalikan.
     *
     * @param tanggal tanggal filter (atau null untuk menampilkan semua)
     * @return daftar riwayat transaksi sesuai filter
     */
    public List<RiwayatTransaksi> filterRiwayatByTanggal(LocalDate tanggal) {
        if (tanggal == null) {
            return new ArrayList<>(daftarRiwayat);
        }
        List<RiwayatTransaksi> hasilFilter = new ArrayList<>();
        for (RiwayatTransaksi r : daftarRiwayat) {
            if (r.getTanggal().equals(tanggal)) {
                hasilFilter.add(r);
            }
        }
        return hasilFilter;
    }

    /**
     * Menghitung total pendapatan pada tanggal tertentu (atau semua tanggal jika null).
     *
     * @param tanggal tanggal target perhitungan
     * @return total nominal pendapatan dalam Rupiah
     */
    public int hitungPendapatanByTanggal(LocalDate tanggal) {
        int total = 0;
        for (RiwayatTransaksi r : filterRiwayatByTanggal(tanggal)) {
            total += r.getTotalBayar();
        }
        return total;
    }

    /**
     * Menghitung total kuantitas barang terjual pada tanggal tertentu (atau semua tanggal jika null).
     *
     * @param tanggal tanggal target perhitungan
     * @return jumlah unit barang terjual
     */
    public int hitungItemTerjualByTanggal(LocalDate tanggal) {
        int totalItem = 0;
        for (RiwayatTransaksi r : filterRiwayatByTanggal(tanggal)) {
            totalItem += r.getJumlahTerjual();
        }
        return totalItem;
    }

    public int hitungPendapatanHariIni() {
        return hitungPendapatanByTanggal(LocalDate.now());
    }

    public int hitungItemTerjualHariIni() {
        return hitungItemTerjualByTanggal(LocalDate.now());
    }

    public int hitungTotalPendapatanSemua() {
        return hitungPendapatanByTanggal(null);
    }

    public ArrayList<Barang> getDaftarBarang() {
        return daftarBarang;
    }

    public ArrayList<RiwayatTransaksi> getDaftarRiwayat() {
        return daftarRiwayat;
    }

    private void simpanInventaris() {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(fileInventaris), StandardCharsets.UTF_8))) {
            writer.write(HEADER_INVENTARIS);
            writer.newLine();
            for (Barang b : daftarBarang) {
                writer.write(b.getNamaBarang() + DELIMITER + b.getHarga() + DELIMITER + b.getStok());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Gagal menyimpan data inventaris CSV: " + e.getMessage());
        }
    }

    private ArrayList<Barang> muatInventaris() {
        ArrayList<Barang> hasil = new ArrayList<>();
        File file = new File(fileInventaris);
        if (!file.exists()) {
            return hasil;
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String baris;
            while ((baris = reader.readLine()) != null) {
                String barisTrim = baris.trim();
                if (barisTrim.isEmpty() || barisTrim.equalsIgnoreCase(HEADER_INVENTARIS)) {
                    continue;
                }
                String[] kolom = barisTrim.split(DELIMITER);
                if (kolom.length == JUMLAH_KOLOM_INVENTARIS) {
                    String nama = kolom[0].trim();
                    int harga = Integer.parseInt(kolom[1].trim());
                    int stok = Integer.parseInt(kolom[2].trim());
                    hasil.add(new Barang(nama, harga, stok));
                }
            }
        } catch (Exception e) {
            System.err.println("Gagal memuat data inventaris CSV: " + e.getMessage());
        }
        return hasil;
    }

    private void simpanRiwayat() {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(fileRiwayat), StandardCharsets.UTF_8))) {
            writer.write(HEADER_RIWAYAT);
            writer.newLine();
            for (RiwayatTransaksi r : daftarRiwayat) {
                writer.write(r.getTanggal().toString() + DELIMITER
                        + r.getNamaBarang() + DELIMITER
                        + r.getHargaSatuan() + DELIMITER
                        + r.getJumlahTerjual() + DELIMITER
                        + r.getTotalBayar() + DELIMITER
                        + r.getUangTunai() + DELIMITER
                        + r.getKembalian() + DELIMITER
                        + r.getNamaOperator() + DELIMITER
                        + r.getMetodePembayaran());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Gagal menyimpan riwayat transaksi CSV: " + e.getMessage());
        }
    }

    private ArrayList<RiwayatTransaksi> muatRiwayat() {
        ArrayList<RiwayatTransaksi> hasil = new ArrayList<>();
        File file = new File(fileRiwayat);
        if (!file.exists()) {
            return hasil;
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String baris;
            while ((baris = reader.readLine()) != null) {
                String barisTrim = baris.trim();
                if (barisTrim.isEmpty()
                        || barisTrim.equalsIgnoreCase(HEADER_RIWAYAT)
                        || barisTrim.equalsIgnoreCase(HEADER_RIWAYAT_LAMA)) {
                    continue;
                }
                String[] kolom = barisTrim.split(DELIMITER);
                if (kolom.length == JUMLAH_KOLOM_RIWAYAT || kolom.length == JUMLAH_KOLOM_RIWAYAT_LAMA) {
                    LocalDate tanggal = LocalDate.parse(kolom[0].trim());
                    String namaBarang = kolom[1].trim();
                    int hargaSatuan = Integer.parseInt(kolom[2].trim());
                    int jumlahTerjual = Integer.parseInt(kolom[3].trim());
                    int totalBayar = Integer.parseInt(kolom[4].trim());
                    int uangTunai = Integer.parseInt(kolom[5].trim());
                    int kembalian = Integer.parseInt(kolom[6].trim());
                    String namaOperator = kolom[7].trim();
                    String metode = (kolom.length == JUMLAH_KOLOM_RIWAYAT) ? kolom[8].trim() : METODE_TUNAI;
                    hasil.add(new RiwayatTransaksi(
                            tanggal, namaBarang, hargaSatuan, jumlahTerjual,
                            totalBayar, uangTunai, kembalian, namaOperator, metode
                    ));
                }
            }
        } catch (Exception e) {
            System.err.println("Gagal memuat riwayat transaksi CSV: " + e.getMessage());
        }
        return hasil;
    }
}
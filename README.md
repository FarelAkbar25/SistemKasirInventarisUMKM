# Sistem Informasi Kasir & Inventaris UMKM (Smart Economy)

Aplikasi desktop berbasis **Java** dan **JavaFX** yang dirancang untuk membantu operasional pencatatan penjualan tunai (*Point of Sale*) serta pengelolaan stok barang pada pelaku Usaha Mikro, Kecil, dan Menengah (UMKM). Proyek ini dikembangkan sebagai tugas akhir (UAP) mata kuliah **Pemrograman Berorientasi Objek (PBO)** dengan menerapkan pola arsitektur **MVC (Model-View-Controller)**, prinsip **Separation of Concerns**, **Clean Code**, penyimpanan data persisten berbasis **CSV**, serta pengujian otomatis menggunakan **JUnit 5**.

## Identitas Pengembang
* **Nama:** Farel Akbar
* **NPM:** 2557052005
* **Kelas:** SI-B
* **Program Studi:** S1 Sistem Informasi, Fakultas Matematika dan Ilmu Pengetahuan Alam, Universitas Lampung

---

## Fitur Utama Aplikasi

Antarmuka grafis (GUI) dibangun menggunakan pendekatan *Programmatic UI* JavaFX dan terbagi menjadi **4 tab utama**:

1. **Tab Transaksi Kasir**
   * Menampilkan daftar menu dan stok barang yang tersedia secara *real-time* (mendukung klik baris tabel untuk mengisi nomor urut barang otomatis).
   * Menghitung total tagihan secara langsung saat kasir memasukkan nomor urut dan kuantitas pembelian.
   * Memproses transaksi pembayaran **Cash (Tunai)**, menghitung uang kembalian, mengurangi stok barang otomatis, dan menampilkan pop-up **Struk Pembelian UMKM**.
2. **Tab Manajemen Inventaris**
   * Form penambahan menu/barang baru lengkap dengan validasi nama unik (*case-insensitive*), rentang harga (`Rp 1.000` – `Rp 10.000.000`), dan batas stok (`1` – `1.000 pcs`).
   * Tabel daftar stok barang terdaftar yang langsung terbarui dan tersimpan ke berkas `data_inventaris.csv`.
3. **Tab Riwayat Penjualan**
   * Menampilkan seluruh riwayat transaksi penjualan (`tanggal`, `nama barang`, `harga satuan`, `qty`, `total bayar`, `metode`, dan `operator`) dari berkas `riwayat_transaksi.csv`.
   * Dilengkapi filter berdasarkan tanggal tertentu (*DatePicker*), tombol cepat **Hari Ini**, **Kemarin**, dan **Semua**.
4. **Tab Omzet Owner**
   * Menampilkan 3 kartu ringkasan statistik untuk pemilik usaha: **Pendapatan (sesuai filter tanggal)**, **Produk Terjual (sesuai filter tanggal)**, dan **Akumulasi Semua Omzet**.

---

## Struktur Proyek & Arsitektur MVC

Proyek ini memisahkan tanggung jawab kode secara tegas sesuai prinsip **Separation of Concerns**:

```text
SistemKasirInventarisUMKM/
├── pom.xml
├── README.md
├── data_inventaris.csv          # Penyimpanan data master barang & stok (auto-generated)
├── riwayat_transaksi.csv        # Penyimpanan catatan transaksi penjualan (auto-generated)
└── src/
    ├── main/java/com/mycompany/sistemkasirinventarisumkm/
    │   ├── MainApp.java                    # Entry point aplikasi JavaFX (Stage & Scene)
    │   ├── model/
    │   │   ├── Barang.java                 # Entitas objek barang dan atribut stok
    │   │   ├── Pengguna.java               # Entitas identitas kasir dan owner
    │   │   ├── Transaksi.java              # Kelas utilitas pemformatan mata uang Rupiah
    │   │   ├── RiwayatTransaksi.java       # Entitas catatan transaksi penjualan
    │   │   └── InventarisModel.java        # Logika bisnis, aturan validasi, & baca/tulis CSV
    │   ├── view/
    │   │   └── KasirView.java              # Antarmuka grafis (GUI) JavaFX 4 tab tanpa logika bisnis
    │   └── controller/
    │       └── KasirController.java        # Penghubung interaksi pengguna (event) antara View & Model
    └── test/java/com/mycompany/sistemkasirinventarisumkm/
        └── InventarisModelTest.java        # Pengujian unit otomatis menggunakan JUnit 5
```

### Penerapan Kualitas Kode (Clean Code & Refactoring)
* **Tanpa Magic Numbers:** Seluruh batas aturan bisnis (`HARGA_MIN`, `HARGA_MAX`, `STOK_MIN`, `STOK_MAX`, `MAX_JUMLAH_BELI`, `MAX_NOMINAL_TRANSAKSI`) didefinisikan sebagai konstanta bernama (`static final`).
* **Bebas Code Smell:** Validasi pra-transaksi diekstrak ke dalam *method* khusus (`validasiSebelumTransaksi`) untuk menghindari duplikasi kode (*Duplicated Code*), serta bebas dari *Dead Code* dan *Long Method*.
* **Penanganan Eksepsi & Dokumentasi:** Menggunakan blok `try-catch` dan validasi `IllegalArgumentException` untuk mencegah aplikasi berhenti mendadak (*crash*) akibat input tidak valid, serta dilengkapi komentar **Javadoc** (`@param`, `@return`, `@throws`) pada kelas dan *method* publik.

---

## Prasyarat Sistem
* **Java Development Kit (JDK):** Versi 17 atau lebih baru
* **Build Tool:** Apache Maven 3.8+
* **Library Utama:** JavaFX Controls/Graphics & JUnit Jupiter (JUnit 5)
* **IDE yang Direkomendasikan:** Apache NetBeans / IntelliJ IDEA / VS Code

---

## Cara Menjalankan Program

### Melalui Apache NetBeans
1. Buka proyek `SistemKasirInventarisUMKM` di Apache NetBeans.
2. Pastikan koneksi internet aktif saat pertama kali membangun proyek (*Build*) agar Maven mengunduh dependensi JavaFX dan JUnit 5.
3. Klik kanan pada proyek lalu pilih **Run** (atau tekan tombol **`F6`**).

### Melalui Terminal / Command Prompt (Maven)
```bash
mvn clean javafx:run
```

---

## Cara Menjalankan Pengujian (Unit Testing)

Pengujian unit pada `InventarisModelTest.java` mengikuti pola **Arrange-Act-Assert (AAA)** untuk memverifikasi skenario normal, kasus batas (*boundary cases*), perhitungan omzet/filter tanggal, dan penanganan *exception*.

### Melalui Apache NetBeans
1. Klik kanan pada proyek atau berkas `InventarisModelTest.java` di folder **Test Packages**.
2. Pilih **Test** (atau tekan tombol **`Alt + F6`**).
3. Pastikan seluruh skenario pengujian pada panel **Test Results** berstatus **Passed (Hijau)**.

### Melalui Terminal / Command Prompt (Maven)
```bash
mvn test
```
package com.mycompany.sistemkasirinventarisumkm;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.io.*;
import java.util.ArrayList;

public class App extends Application {

    static final String FILE_NAME = "data_inventaris.dat";
    private ArrayList<Barang> daftarBarang;
    private TextArea areaInventaris;

    @Override
    public void start(Stage primaryStage) {
        // 1. Memuat data inventaris & instansiasi objek dari base code
        daftarBarang = muatData();
        Admin admin = new Admin("Farel Akbar", "ADM-01");

        // --- HEADER APLIKASI (VBox) ---
        Label lblJudul = new Label("SISTEM INFORMASI KASIR & INVENTARIS UMKM");
        lblJudul.setFont(Font.font("System", FontWeight.BOLD, 18));
        lblJudul.setStyle("-fx-text-fill: white;");

        Label lblSubJudul = new Label("Smart Economy | Operator: " + admin.getNama() + " (ADM-01)");
        lblSubJudul.setStyle("-fx-text-fill: #e0e0e0; -fx-font-size: 12px;");

        VBox headerBox = new VBox(5, lblJudul, lblSubJudul);
        headerBox.setAlignment(Pos.CENTER);
        headerBox.setPadding(new Insets(15));
        headerBox.setStyle("-fx-background-color: #1e3a8a;");

        // --- PANEL KIRI: FORM TAMBAH BARANG (GridPane & VBox - Tahap 1) ---
        Label lblFormBarang = new Label("Manajemen Inventaris Barang");
        lblFormBarang.setFont(Font.font("System", FontWeight.BOLD, 14));

        GridPane gridBarang = new GridPane();
        gridBarang.setHgap(10);
        gridBarang.setVgap(10);

        Label lblNama = new Label("Nama Barang:");
        TextField txtNama = new TextField();
        txtNama.setPromptText("Contoh: Kopi Robusta 250g");

        Label lblHarga = new Label("Harga (Rp):");
        TextField txtHarga = new TextField();
        txtHarga.setPromptText("Contoh: 25000");

        Label lblStok = new Label("Jumlah Stok:");
        TextField txtStok = new TextField();
        txtStok.setPromptText("Contoh: 30");

        Button btnTambah = new Button("Tambah ke Inventaris");
        btnTambah.setMaxWidth(Double.MAX_VALUE);
        btnTambah.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;");

        gridBarang.add(lblNama, 0, 0);
        gridBarang.add(txtNama, 1, 0);
        gridBarang.add(lblHarga, 0, 1);
        gridBarang.add(txtHarga, 1, 1);
        gridBarang.add(lblStok, 0, 2);
        gridBarang.add(txtStok, 1, 2);
        gridBarang.add(btnTambah, 1, 3);

        VBox panelKiri = new VBox(15, lblFormBarang, gridBarang);
        panelKiri.setPadding(new Insets(15));
        panelKiri.setPrefWidth(330);
        panelKiri.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #cbd5e1; -fx-border-radius: 5;");

        // --- PANEL KANAN: DAFTAR STOK & TRANSAKSI KASIR ---
        Label lblDaftar = new Label("Daftar Stok Gudang Saat Ini");
        lblDaftar.setFont(Font.font("System", FontWeight.BOLD, 14));

        areaInventaris = new TextArea();
        areaInventaris.setEditable(false);
        areaInventaris.setPrefHeight(160);
        areaInventaris.setStyle("-fx-font-family: 'Consolas', monospace; -fx-font-size: 12px;");
        perbaruiTampilanInventaris();

        Separator pemisah = new Separator();

        Label lblKasir = new Label("Transaksi Penjualan Kasir");
        lblKasir.setFont(Font.font("System", FontWeight.BOLD, 14));

        GridPane gridKasir = new GridPane();
        gridKasir.setHgap(10);
        gridKasir.setVgap(10);

        Label lblNoBarang = new Label("No. Urut Barang:");
        TextField txtNoBarang = new TextField();
        txtNoBarang.setPromptText("Lihat nomor di daftar atas");

        Label lblJumlahBeli = new Label("Jumlah Dibeli:");
        TextField txtJumlahBeli = new TextField();
        txtJumlahBeli.setPromptText("Contoh: 2");

        Button btnBayar = new Button("Proses Transaksi & Cetak Struk");
        btnBayar.setMaxWidth(Double.MAX_VALUE);
        btnBayar.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;");

        gridKasir.add(lblNoBarang, 0, 0);
        gridKasir.add(txtNoBarang, 1, 0);
        gridKasir.add(lblJumlahBeli, 0, 1);
        gridKasir.add(txtJumlahBeli, 1, 1);
        gridKasir.add(btnBayar, 1, 2);

        VBox panelKanan = new VBox(12, lblDaftar, areaInventaris, pemisah, lblKasir, gridKasir);
        panelKanan.setPadding(new Insets(15));
        panelKanan.setPrefWidth(420);
        panelKanan.setStyle("-fx-background-color: #ffffff; -fx-border-color: #cbd5e1; -fx-border-radius: 5;");

        // --- EVENT HANDLING TOMBOL TAMBAH BARANG (Tahap 2 & Tahap 3) ---
        btnTambah.setOnAction(event -> {
            String nama = txtNama.getText().trim();
            String strHarga = txtHarga.getText().trim();
            String strStok = txtStok.getText().trim();

            // Validasi kolom kosong (Tahap 3)
            if (nama.isEmpty() || strHarga.isEmpty() || strStok.isEmpty()) {
                tampilkanAlert(Alert.AlertType.WARNING, "Input Tidak Lengkap", "Semua kolom data barang wajib diisi!");
                return;
            }

            // Validasi format angka dengan try-catch (Tahap 3)
            try {
                int harga = Integer.parseInt(strHarga);
                int stok = Integer.parseInt(strStok);

                if (harga <= 0 || stok <= 0) {
                    tampilkanAlert(Alert.AlertType.WARNING, "Nilai Tidak Valid", "Harga dan stok harus lebih dari 0!");
                    return;
                }

                Barang barangBaru = new Barang(nama, harga, stok);
                daftarBarang.add(barangBaru);
                simpanData(daftarBarang); // Simpan permanen ke file
                perbaruiTampilanInventaris();

                // Bersihkan input setelah berhasil
                txtNama.clear();
                txtHarga.clear();
                txtStok.clear();

                tampilkanAlert(Alert.AlertType.INFORMATION, "Berhasil", "Barang '" + nama + "' berhasil ditambahkan ke inventaris!");

            } catch (NumberFormatException e) {
                tampilkanAlert(Alert.AlertType.ERROR, "Format Angka Salah", "Kolom Harga dan Jumlah Stok harus diisi dengan angka!");
            }
        });

        // --- EVENT HANDLING TOMBOL TRANSAKSI KASIR (Tahap 2 & Tahap 3) ---
        btnBayar.setOnAction(event -> {
            String strNo = txtNoBarang.getText().trim();
            String strJumlah = txtJumlahBeli.getText().trim();

            if (daftarBarang.isEmpty()) {
                tampilkanAlert(Alert.AlertType.WARNING, "Inventaris Kosong", "Belum ada barang tersedia untuk dijual.");
                return;
            }

            if (strNo.isEmpty() || strJumlah.isEmpty()) {
                tampilkanAlert(Alert.AlertType.WARNING, "Input Kosong", "Masukkan nomor urut barang dan jumlah pembelian!");
                return;
            }

            try {
                int noBarang = Integer.parseInt(strNo);
                int jumlahBeli = Integer.parseInt(strJumlah);

                if (noBarang < 1 || noBarang > daftarBarang.size()) {
                    tampilkanAlert(Alert.AlertType.ERROR, "Barang Tidak Ditemukan", "Nomor urut barang tidak ada di daftar!");
                    return;
                }

                Barang barangDipilih = daftarBarang.get(noBarang - 1);

                if (jumlahBeli <= 0) {
                    tampilkanAlert(Alert.AlertType.WARNING, "Jumlah Tidak Valid", "Jumlah pembelian minimal 1 pcs!");
                    return;
                }

                if (barangDipilih.getStok() >= jumlahBeli) {
                    // Kurangi stok & hitung total
                    barangDipilih.setStok(barangDipilih.getStok() - jumlahBeli);
                    int totalHarga = barangDipilih.getHarga() * jumlahBeli;

                    simpanData(daftarBarang); // Update stok di file
                    perbaruiTampilanInventaris();

                    txtNoBarang.clear();
                    txtJumlahBeli.clear();

                    // Tampilkan Struk di Pop-Up Alert
                    String struk = Transaksi.buatTeksStruk(barangDipilih, jumlahBeli, totalHarga);
                    tampilkanAlert(Alert.AlertType.INFORMATION, "Transaksi Berhasil", struk);
                } else {
                    tampilkanAlert(Alert.AlertType.WARNING, "Stok Kurang", "Sisa stok '" + barangDipilih.getNamaBarang() + "' hanya " + barangDipilih.getStok() + " pcs!");
                }

            } catch (NumberFormatException e) {
                tampilkanAlert(Alert.AlertType.ERROR, "Format Angka Salah", "Nomor barang dan jumlah beli harus berupa angka!");
            }
        });

        // --- MENGGABUNGKAN LAYOUT UTAMA (HBox & BorderPane) ---
        HBox kontenUtama = new HBox(15, panelKiri, panelKanan);
        kontenUtama.setPadding(new Insets(15));
        kontenUtama.setAlignment(Pos.CENTER);

        BorderPane root = new BorderPane();
        root.setTop(headerBox);
        root.setCenter(kontenUtama);
        root.setStyle("-fx-background-color: #e2e8f0;");

        Scene scene = new Scene(root, 800, 480);
        primaryStage.setTitle("Aplikasi Kasir & Inventaris UMKM - Smart Economy");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // Metode untuk me-refresh daftar barang di TextArea
    private void perbaruiTampilanInventaris() {
        if (daftarBarang.isEmpty()) {
            areaInventaris.setText("Stok gudang masih kosong. Silakan tambah barang di panel kiri.");
        } else {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < daftarBarang.size(); i++) {
                Barang b = daftarBarang.get(i);
                sb.append(String.format("%d. %-18s | Rp%-8d | Stok: %d\n",
                        (i + 1), b.getNamaBarang(), b.getHarga(), b.getStok()));
            }
            areaInventaris.setText(sb.toString());
        }
    }

    // Metode pembantu untuk memunculkan Pop-Up Alert (Tahap 3)
    private void tampilkanAlert(Alert.AlertType tipe, String judul, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }

    // --- FILE I/O: SERIALIZATION & DESERIALIZATION ---
    public static void simpanData(ArrayList<Barang> daftar) {
        try (ObjectOutputStream mesinPembeku = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            mesinPembeku.writeObject(daftar);
        } catch (IOException e) {
            System.out.println("Gagal menyimpan data: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public static ArrayList<Barang> muatData() {
        ArrayList<Barang> daftar = new ArrayList<>();
        File file = new File(FILE_NAME);
        if (file.exists()) {
            try (ObjectInputStream mesinPembangkit = new ObjectInputStream(new FileInputStream(file))) {
                daftar = (ArrayList<Barang>) mesinPembangkit.readObject();
            } catch (Exception e) {
                System.out.println("Gagal memuat data: " + e.getMessage());
            }
        }
        return daftar;
    }

    public static void main(String[] args) {
        launch(args); // Mengaktifkan kembali jendela GUI JavaFX
    }
}
package com.mycompany.sistemkasirinventarisumkm.controller;

import com.mycompany.sistemkasirinventarisumkm.model.Barang;
import com.mycompany.sistemkasirinventarisumkm.model.InventarisModel;
import com.mycompany.sistemkasirinventarisumkm.model.Pengguna;
import com.mycompany.sistemkasirinventarisumkm.model.RiwayatTransaksi;
import com.mycompany.sistemkasirinventarisumkm.model.Transaksi;
import com.mycompany.sistemkasirinventarisumkm.view.KasirView;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.time.LocalDate;
import java.util.Optional;

/**
 * Kelas Controller pada pola arsitektur MVC yang menghubungkan interaksi pengguna
 * dari KasirView dengan pemrosesan data dan aturan bisnis pada InventarisModel.
 */
public class KasirController {

    private final InventarisModel model;
    private final KasirView view;
    private final Pengguna operatorAktif;

    public KasirController(InventarisModel model, KasirView view, Pengguna operatorAktif) {
        this.model = model;
        this.view = view;
        this.operatorAktif = operatorAktif;
        muatTampilanAwal();
        pasangEventHandler();
    }

    private void muatTampilanAwal() {
        view.perbaruiTabelStok(model.getDaftarBarang());
        muatLaporanTerfilter();
        perbaruiEstimasiTotal();
    }

    private void muatLaporanTerfilter() {
        LocalDate tanggalDipilih = view.getDpFilterTanggal().getValue();
        view.perbaruiLaporan(
                model.filterRiwayatByTanggal(tanggalDipilih),
                tanggalDipilih,
                model.hitungPendapatanByTanggal(tanggalDipilih),
                model.hitungItemTerjualByTanggal(tanggalDipilih),
                model.hitungTotalPendapatanSemua()
        );
    }

    private void pasangEventHandler() {
        view.getBtnTambahBarang().setOnAction(e -> tanganiTambahBarang());
        view.getBtnHapusBarang().setOnAction(e -> tanganiHapusBarang());
        view.getBtnProsesTransaksi().setOnAction(e -> tanganiProsesTransaksi());

        view.getTabelStok().getSelectionModel().selectedIndexProperty().addListener((obs, lama, baru) -> {
            if (baru != null && baru.intValue() >= 0) {
                view.getTxtNoBarang().setText(String.valueOf(baru.intValue() + 1));
            }
        });

        view.getTxtNoBarang().textProperty().addListener((obs, lama, baru) -> perbaruiEstimasiTotal());
        view.getTxtJumlahBeli().textProperty().addListener((obs, lama, baru) -> perbaruiEstimasiTotal());

        view.getDpFilterTanggal().valueProperty().addListener((obs, lama, baru) -> muatLaporanTerfilter());
        view.getBtnFilterHariIni().setOnAction(e -> view.getDpFilterTanggal().setValue(LocalDate.now()));
        view.getBtnFilterKemarin().setOnAction(e -> view.getDpFilterTanggal().setValue(LocalDate.now().minusDays(1)));
        view.getBtnFilterSemua().setOnAction(e -> view.getDpFilterTanggal().setValue(null));
    }

    private void perbaruiEstimasiTotal() {
        String strNo = view.getTxtNoBarang().getText().trim();
        String strJumlah = view.getTxtJumlahBeli().getText().trim();

        if (strNo.isEmpty() || strJumlah.isEmpty()) {
            view.getLblTotalTagihan().setText("Rp 0");
            view.getLblTotalTagihan().setStyle("-fx-text-fill: #16a34a; -fx-font-weight: bold; -fx-font-size: 14px;");
            return;
        }

        try {
            int noBarang = Integer.parseInt(strNo);
            int jumlahBeli = Integer.parseInt(strJumlah);

            if (noBarang < 1 || noBarang > model.getDaftarBarang().size()) {
                view.getLblTotalTagihan().setText("No. urut barang tidak ditemukan");
                view.getLblTotalTagihan().setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold; -fx-font-size: 12px;");
                return;
            }
            if (jumlahBeli < 1) {
                view.getLblTotalTagihan().setText("Jumlah beli minimal 1 pcs");
                view.getLblTotalTagihan().setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold; -fx-font-size: 12px;");
                return;
            }

            Barang barang = model.getDaftarBarang().get(noBarang - 1);
            long totalHitung = (long) barang.getHarga() * jumlahBeli;

            if (jumlahBeli > barang.getStok()) {
                view.getLblTotalTagihan().setText("Stok tidak cukup (tersisa " + barang.getStok() + " pcs)");
                view.getLblTotalTagihan().setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold; -fx-font-size: 12px;");
            } else if (totalHitung > InventarisModel.MAX_NOMINAL_TRANSAKSI) {
                view.getLblTotalTagihan().setText("Melebihi batas maks ("
                        + Transaksi.formatRupiah(InventarisModel.MAX_NOMINAL_TRANSAKSI) + ")");
                view.getLblTotalTagihan().setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold; -fx-font-size: 12px;");
            } else {
                view.getLblTotalTagihan().setText(Transaksi.formatRupiah((int) totalHitung)
                        + " (" + barang.getNamaBarang() + " × " + jumlahBeli + ")");
                view.getLblTotalTagihan().setStyle("-fx-text-fill: #16a34a; -fx-font-weight: bold; -fx-font-size: 14px;");
            }
        } catch (NumberFormatException ex) {
            view.getLblTotalTagihan().setText("Masukkan angka yang valid");
            view.getLblTotalTagihan().setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold; -fx-font-size: 12px;");
        }
    }

    private void tanganiTambahBarang() {
        String nama = view.getTxtNamaBarang().getText();
        String strHarga = view.getTxtHargaBarang().getText().trim();
        String strStok = view.getTxtStokBarang().getText().trim();

        if (nama.trim().isEmpty() || strHarga.isEmpty() || strStok.isEmpty()) {
            view.tampilkanAlert(Alert.AlertType.WARNING, "Input Tidak Lengkap",
                    "Semua kolom data barang wajib diisi!");
            return;
        }

        try {
            int harga = Integer.parseInt(strHarga);
            int stok = Integer.parseInt(strStok);

            model.tambahBarang(nama, harga, stok);
            muatTampilanAwal();

            view.getTxtNamaBarang().clear();
            view.getTxtHargaBarang().clear();
            view.getTxtStokBarang().clear();

            view.tampilkanAlert(Alert.AlertType.INFORMATION, "Berhasil",
                    "Barang '" + nama.trim() + "' berhasil ditambahkan ke inventaris!");
        } catch (NumberFormatException ex) {
            view.tampilkanAlert(Alert.AlertType.ERROR, "Format Angka Salah",
                    "Kolom Harga dan Jumlah Stok hanya boleh diisi dengan angka bulat!");
        } catch (IllegalArgumentException ex) {
            view.tampilkanAlert(Alert.AlertType.WARNING, "Validasi Batas Input", ex.getMessage());
        }
    }

    private void tanganiHapusBarang() {
        int indeksTerpilih = view.getTabelInventaris().getSelectionModel().getSelectedIndex();
        if (indeksTerpilih < 0) {
            view.tampilkanAlert(Alert.AlertType.WARNING, "Belum Ada Barang Dipilih",
                    "Silakan klik salah satu baris barang pada tabel Daftar Stok terlebih dahulu!");
            return;
        }

        Barang barangTerpilih = model.getDaftarBarang().get(indeksTerpilih);
        Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION);
        konfirmasi.setTitle("Konfirmasi Hapus Barang");
        konfirmasi.setHeaderText(null);
        konfirmasi.setContentText("Apakah Anda yakin ingin menghapus '"
                + barangTerpilih.getNamaBarang() + "' dari inventaris?");

        Optional<ButtonType> hasil = konfirmasi.showAndWait();
        if (hasil.isPresent() && hasil.get() == ButtonType.OK) {
            try {
                Barang terhapus = model.hapusBarang(indeksTerpilih + 1);
                muatTampilanAwal();
                view.tampilkanAlert(Alert.AlertType.INFORMATION, "Berhasil Dihapus",
                        "Barang '" + terhapus.getNamaBarang() + "' telah dihapus dari inventaris.");
            } catch (IllegalArgumentException ex) {
                view.tampilkanAlert(Alert.AlertType.WARNING, "Gagal Menghapus", ex.getMessage());
            }
        }
    }

    private void tanganiProsesTransaksi() {
        String strNo = view.getTxtNoBarang().getText().trim();
        String strJumlah = view.getTxtJumlahBeli().getText().trim();
        String strUang = view.getTxtUangBayar().getText().trim();

        if (strNo.isEmpty() || strJumlah.isEmpty() || strUang.isEmpty()) {
            view.tampilkanAlert(Alert.AlertType.WARNING, "Input Tidak Lengkap",
                    "Kolom No. Urut Barang, Jumlah Dibeli, dan Uang Tunai wajib diisi!");
            return;
        }

        try {
            int noBarang = Integer.parseInt(strNo);
            int jumlahBeli = Integer.parseInt(strJumlah);
            int uangTunai = Integer.parseInt(strUang);

            RiwayatTransaksi trx = model.prosesTransaksi(
                    noBarang, jumlahBeli, uangTunai, operatorAktif.getNama()
            );

            muatTampilanAwal();
            view.getTxtNoBarang().clear();
            view.getTxtJumlahBeli().clear();
            view.getTxtUangBayar().clear();

            view.tampilkanStrukAlert(trx);
        } catch (NumberFormatException ex) {
            view.tampilkanAlert(Alert.AlertType.ERROR, "Format Angka Salah",
                    "No. Urut Barang, Jumlah Dibeli, dan Uang Tunai harus berupa angka bulat!");
        } catch (IllegalArgumentException ex) {
            view.tampilkanAlert(Alert.AlertType.WARNING, "Validasi Transaksi", ex.getMessage());
        }
    }
}
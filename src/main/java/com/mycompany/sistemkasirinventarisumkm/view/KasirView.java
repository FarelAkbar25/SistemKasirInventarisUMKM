package com.mycompany.sistemkasirinventarisumkm.view;

import com.mycompany.sistemkasirinventarisumkm.model.Barang;
import com.mycompany.sistemkasirinventarisumkm.model.InventarisModel;
import com.mycompany.sistemkasirinventarisumkm.model.RiwayatTransaksi;
import com.mycompany.sistemkasirinventarisumkm.model.Transaksi;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Kelas pada layer View yang membangun seluruh antarmuka grafis (GUI) JavaFX.
 * Menerapkan Separation of Concerns: hanya menangani tata letak dan komponen visual
 * tanpa memuat logika bisnis maupun perhitungan data.
 */
public class KasirView {

    private static final String STYLE_FILTER_AKTIF = "-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final String STYLE_FILTER_NONAKTIF = "-fx-background-color: #e2e8f0; -fx-text-fill: #0f172a;";

    private final BorderPane rootLayout;

    // Komponen Tab 1: Transaksi Kasir
    private final TableView<Barang> tabelStok;
    private final TextField txtNoBarang;
    private final TextField txtJumlahBeli;
    private final Label lblTotalTagihan;
    private final TextField txtUangBayar;
    private final Button btnProsesTransaksi;

    // Komponen Tab 2: Manajemen Inventaris
    private final TextField txtNamaBarang;
    private final TextField txtHargaBarang;
    private final TextField txtStokBarang;
    private final Button btnTambahBarang;
    private final TableView<Barang> tabelInventaris;
    private final Button btnHapusBarang;

    // Komponen Tab 3: Riwayat Penjualan
    private final DatePicker dpFilterTanggal;
    private final Button btnFilterHariIni;
    private final Button btnFilterKemarin;
    private final Button btnFilterSemua;
    private final TableView<RiwayatTransaksi> tabelRiwayat;

    // Komponen Tab 4: Omzet Owner
    private final Label lblJudulPendapatan;
    private final Label lblJudulItemTerjual;
    private final Label lblPendapatanTerfilter;
    private final Label lblItemTerjualTerfilter;
    private final Label lblTotalSemuaPendapatan;

    /**
     * Konstruktor untuk merangkai seluruh elemen tampilan aplikasi ke dalam empat tab terpisah.
     *
     * @param infoKasir teks identitas kasir operasional
     * @param infoOwner teks identitas pemilik (owner) usaha
     */
    public KasirView(String infoKasir, String infoOwner) {
        // --- HEADER APLIKASI ---
        Label lblJudul = new Label("SISTEM INFORMASI KASIR & INVENTARIS UMKM");
        lblJudul.setFont(Font.font("System", FontWeight.BOLD, 18));
        lblJudul.setStyle("-fx-text-fill: white;");

        Label lblSubJudul = new Label("Smart Economy | " + infoKasir + " | " + infoOwner);
        lblSubJudul.setStyle("-fx-text-fill: #e2e8f0; -fx-font-size: 12px;");

        VBox headerBox = new VBox(4, lblJudul, lblSubJudul);
        headerBox.setAlignment(Pos.CENTER);
        headerBox.setPadding(new Insets(14));
        headerBox.setStyle("-fx-background-color: #1e3a8a;");

        // --- TAB 1: TRANSAKSI KASIR ---
        Label lblDaftarStok = new Label("Daftar Menu & Stok Tersedia (Klik baris untuk memilih nomor)");
        lblDaftarStok.setFont(Font.font("System", FontWeight.BOLD, 13));

        tabelStok = buatTabelBarang("Menu & stok barang masih kosong. Tambahkan di tab Manajemen Inventaris.");
        tabelStok.setPrefHeight(165);

        Label lblKasir = new Label("Form Transaksi Penjualan Kasir");
        lblKasir.setFont(Font.font("System", FontWeight.BOLD, 14));

        GridPane gridKasir = new GridPane();
        gridKasir.setHgap(12);
        gridKasir.setVgap(8);

        txtNoBarang = new TextField();
        txtNoBarang.setPromptText("Nomor urut pada tabel atas");

        txtJumlahBeli = new TextField();
        txtJumlahBeli.setPromptText("Maksimal " + InventarisModel.MAX_JUMLAH_BELI + " pcs");

        lblTotalTagihan = new Label("Rp 0");
        lblTotalTagihan.setFont(Font.font("System", FontWeight.BOLD, 14));
        lblTotalTagihan.setStyle("-fx-text-fill: #16a34a;");

        Label lblMetodeBayar = new Label("Cash (Tunai)");
        lblMetodeBayar.setFont(Font.font("System", FontWeight.BOLD, 13));
        lblMetodeBayar.setStyle("-fx-text-fill: #1e3a8a;");

        txtUangBayar = new TextField();
        txtUangBayar.setPromptText("Maksimal " + Transaksi.formatRupiah(InventarisModel.MAX_NOMINAL_TRANSAKSI));

        Label hintBayar = buatLabelPetunjuk("Masukkan nominal uang tunai yang diterima dari pembeli");

        btnProsesTransaksi = new Button("Proses Transaksi & Cetak Struk");
        btnProsesTransaksi.setMaxWidth(Double.MAX_VALUE);
        btnProsesTransaksi.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8;");

        gridKasir.add(new Label("No. Urut Barang:"), 0, 0);
        gridKasir.add(txtNoBarang, 1, 0);
        gridKasir.add(new Label("Jumlah Dibeli:"), 0, 1);
        gridKasir.add(txtJumlahBeli, 1, 1);
        gridKasir.add(new Label("Total Tagihan:"), 0, 2);
        gridKasir.add(lblTotalTagihan, 1, 2);
        gridKasir.add(new Label("Metode Bayar:"), 0, 3);
        gridKasir.add(lblMetodeBayar, 1, 3);
        gridKasir.add(new Label("Uang Tunai (Rp):"), 0, 4);
        gridKasir.add(txtUangBayar, 1, 4);
        gridKasir.add(hintBayar, 1, 5);
        gridKasir.add(btnProsesTransaksi, 1, 6);

        ColumnConstraints colLabel = new ColumnConstraints(125);
        ColumnConstraints colInput = new ColumnConstraints(375);
        gridKasir.getColumnConstraints().addAll(colLabel, colInput);

        VBox panelKasir = new VBox(8, lblDaftarStok, tabelStok, new Separator(), lblKasir, gridKasir);
        panelKasir.setPadding(new Insets(16, 20, 16, 20));
        panelKasir.setPrefWidth(545);
        panelKasir.setMaxHeight(Region.USE_PREF_SIZE);
        panelKasir.setStyle("-fx-background-color: #ffffff; -fx-border-color: #cbd5e1; -fx-border-radius: 6; -fx-background-radius: 6;");

        VBox kontenKasir = new VBox(panelKasir);
        kontenKasir.setPadding(new Insets(18, 15, 18, 15));
        kontenKasir.setAlignment(Pos.TOP_CENTER);

        Tab tabKasir = new Tab("Transaksi Kasir", kontenKasir);
        tabKasir.setClosable(false);

        // --- TAB 2: MANAJEMEN INVENTARIS ---
        Label lblFormBarang = new Label("Tambah Menu / Barang Baru");
        lblFormBarang.setFont(Font.font("System", FontWeight.BOLD, 14));

        txtNamaBarang = new TextField();
        txtNamaBarang.setPromptText("Contoh: Kopi Matcha");
        Label hintNama = buatLabelPetunjuk("Wajib mengandung huruf (" + InventarisModel.MIN_PANJANG_NAMA
                + "-" + InventarisModel.MAX_PANJANG_NAMA + " karakter)");

        txtHargaBarang = new TextField();
        txtHargaBarang.setPromptText("Contoh: 15000");
        Label hintHarga = buatLabelPetunjuk("Limit: " + Transaksi.formatRupiah(InventarisModel.HARGA_MIN)
                + " - " + Transaksi.formatRupiah(InventarisModel.HARGA_MAX));

        txtStokBarang = new TextField();
        txtStokBarang.setPromptText("Contoh: 50");
        Label hintStok = buatLabelPetunjuk("Limit: " + InventarisModel.STOK_MIN
                + " - " + InventarisModel.STOK_MAX + " pcs");

        btnTambahBarang = new Button("Tambah ke Inventaris");
        btnTambahBarang.setMaxWidth(Double.MAX_VALUE);
        btnTambahBarang.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8;");

        VBox formInventarisBox = new VBox(6,
                lblFormBarang,
                new Separator(),
                new Label("Nama Barang:"), txtNamaBarang, hintNama,
                new Label("Harga Satuan (Rp):"), txtHargaBarang, hintHarga,
                new Label("Jumlah Stok:"), txtStokBarang, hintStok,
                new Region(),
                btnTambahBarang
        );
        formInventarisBox.setPadding(new Insets(16));
        formInventarisBox.setPrefWidth(330);
        formInventarisBox.setMaxHeight(Region.USE_PREF_SIZE);
        formInventarisBox.setStyle("-fx-background-color: #ffffff; -fx-border-color: #cbd5e1; -fx-border-radius: 6; -fx-background-radius: 6;");

        Label lblDaftarInventaris = new Label("Daftar Stok Barang Terdaftar");
        lblDaftarInventaris.setFont(Font.font("System", FontWeight.BOLD, 14));

        tabelInventaris = buatTabelBarang("Belum ada barang yang terdaftar di inventaris.");
        tabelInventaris.setPrefHeight(215);

        Label hintHapus = buatLabelPetunjuk("Klik baris barang pada tabel di atas lalu tekan tombol di bawah untuk menghapus");

        btnHapusBarang = new Button("Hapus Barang Terpilih");
        btnHapusBarang.setMaxWidth(Double.MAX_VALUE);
        btnHapusBarang.setStyle("-fx-background-color: #dc2626; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8;");

        VBox panelDaftarInventaris = new VBox(8, lblDaftarInventaris, new Separator(), tabelInventaris, hintHapus, btnHapusBarang);
        panelDaftarInventaris.setPadding(new Insets(16));
        panelDaftarInventaris.setPrefWidth(465);
        panelDaftarInventaris.setMaxHeight(Region.USE_PREF_SIZE);
        panelDaftarInventaris.setStyle("-fx-background-color: #ffffff; -fx-border-color: #cbd5e1; -fx-border-radius: 6; -fx-background-radius: 6;");

        HBox kontenInventaris = new HBox(15, formInventarisBox, panelDaftarInventaris);
        kontenInventaris.setPadding(new Insets(20, 15, 20, 15));
        kontenInventaris.setAlignment(Pos.TOP_CENTER);
        kontenInventaris.setFillHeight(false);

        Tab tabInventaris = new Tab("Manajemen Inventaris", kontenInventaris);
        tabInventaris.setClosable(false);

        // --- TAB 3: RIWAYAT PENJUALAN ---
        Label lblJudulRiwayat = new Label("Daftar Barang Terjual & Riwayat Transaksi");
        lblJudulRiwayat.setFont(Font.font("System", FontWeight.BOLD, 14));
        lblJudulRiwayat.setMinWidth(Region.USE_PREF_SIZE);

        Label lblFilter = new Label("Filter:");
        lblFilter.setMinWidth(Region.USE_PREF_SIZE);

        dpFilterTanggal = new DatePicker();
        dpFilterTanggal.setPromptText("Pilih tanggal...");
        dpFilterTanggal.setPrefWidth(130);
        dpFilterTanggal.setMinWidth(130);

        btnFilterHariIni = new Button("Hari Ini");
        btnFilterHariIni.setMinWidth(Region.USE_PREF_SIZE);
        btnFilterHariIni.setStyle(STYLE_FILTER_NONAKTIF);

        btnFilterKemarin = new Button("Kemarin");
        btnFilterKemarin.setMinWidth(Region.USE_PREF_SIZE);
        btnFilterKemarin.setStyle(STYLE_FILTER_NONAKTIF);

        btnFilterSemua = new Button("Semua");
        btnFilterSemua.setMinWidth(Region.USE_PREF_SIZE);
        btnFilterSemua.setStyle(STYLE_FILTER_AKTIF);

        Region spacerFilter = new Region();
        HBox.setHgrow(spacerFilter, Priority.ALWAYS);

        HBox filterBar = new HBox(8,
                lblJudulRiwayat,
                spacerFilter,
                lblFilter,
                dpFilterTanggal,
                btnFilterHariIni,
                btnFilterKemarin,
                btnFilterSemua
        );
        filterBar.setAlignment(Pos.CENTER_LEFT);

        tabelRiwayat = buatTabelRiwayat();
        tabelRiwayat.setPrefHeight(330);

        VBox wadahTabelRiwayat = new VBox(12, filterBar, tabelRiwayat);
        wadahTabelRiwayat.setPadding(new Insets(18));
        wadahTabelRiwayat.setMaxWidth(780);
        wadahTabelRiwayat.setMaxHeight(Region.USE_PREF_SIZE);
        wadahTabelRiwayat.setStyle("-fx-background-color: white; -fx-border-color: #cbd5e1; -fx-border-radius: 6; -fx-background-radius: 6;");

        VBox kontenRiwayat = new VBox(wadahTabelRiwayat);
        kontenRiwayat.setPadding(new Insets(20, 15, 20, 15));
        kontenRiwayat.setAlignment(Pos.TOP_CENTER);

        Tab tabRiwayat = new Tab("Riwayat Penjualan", kontenRiwayat);
        tabRiwayat.setClosable(false);

        // --- TAB 4: OMZET OWNER ---
        Label lblJudulTabOmzet = new Label("Ringkasan Pendapatan & Akumulasi Omzet Owner");
        lblJudulTabOmzet.setFont(Font.font("System", FontWeight.BOLD, 15));

        Label lblSubOmzet = buatLabelPetunjuk("Statistik di bawah otomatis menyesuaikan filter tanggal pada tab Riwayat Penjualan.");

        lblJudulPendapatan = new Label("Pendapatan (Semua Tanggal)");
        lblJudulItemTerjual = new Label("Produk Terjual (Semua)");
        Label lblJudulSemuaOmzet = new Label("Akumulasi Semua Omzet");

        lblPendapatanTerfilter = new Label("Rp 0");
        lblItemTerjualTerfilter = new Label("0 pcs");
        lblTotalSemuaPendapatan = new Label("Rp 0");

        HBox kartuRingkasan = new HBox(15,
                buatKartuStatistik(lblJudulPendapatan, lblPendapatanTerfilter, "#16a34a"),
                buatKartuStatistik(lblJudulItemTerjual, lblItemTerjualTerfilter, "#2563eb"),
                buatKartuStatistik(lblJudulSemuaOmzet, lblTotalSemuaPendapatan, "#0f172a")
        );
        kartuRingkasan.setAlignment(Pos.CENTER);
        kartuRingkasan.setFillHeight(false);

        VBox panelOmzet = new VBox(12, lblJudulTabOmzet, lblSubOmzet, new Separator(), kartuRingkasan);
        panelOmzet.setPadding(new Insets(20));
        panelOmzet.setMaxWidth(780);
        panelOmzet.setMaxHeight(Region.USE_PREF_SIZE);
        panelOmzet.setStyle("-fx-background-color: white; -fx-border-color: #cbd5e1; -fx-border-radius: 6; -fx-background-radius: 6;");

        VBox kontenOmzet = new VBox(panelOmzet);
        kontenOmzet.setPadding(new Insets(20, 15, 20, 15));
        kontenOmzet.setAlignment(Pos.TOP_CENTER);

        Tab tabOmzet = new Tab("Omzet Owner", kontenOmzet);
        tabOmzet.setClosable(false);

        TabPane tabPane = new TabPane(tabKasir, tabInventaris, tabRiwayat, tabOmzet);

        rootLayout = new BorderPane();
        rootLayout.setTop(headerBox);
        rootLayout.setCenter(tabPane);
        rootLayout.setStyle("-fx-background-color: #e2e8f0;");
    }

    @SuppressWarnings("unchecked")
    private TableView<Barang> buatTabelBarang(String placeholderText) {
        TableView<Barang> table = new TableView<>();
        table.setPlaceholder(new Label(placeholderText));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<Barang, Number> colNo = new TableColumn<>("No");
        colNo.setPrefWidth(45);
        colNo.setMaxWidth(55);
        colNo.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(table.getItems().indexOf(cell.getValue()) + 1));

        TableColumn<Barang, String> colNama = new TableColumn<>("Nama Barang");
        colNama.setPrefWidth(210);
        colNama.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNamaBarang()));

        TableColumn<Barang, String> colHarga = new TableColumn<>("Harga Satuan");
        colHarga.setPrefWidth(130);
        colHarga.setCellValueFactory(cell -> new SimpleStringProperty(Transaksi.formatRupiah(cell.getValue().getHarga())));

        TableColumn<Barang, Number> colStok = new TableColumn<>("Stok");
        colStok.setPrefWidth(80);
        colStok.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().getStok()));

        table.getColumns().addAll(colNo, colNama, colHarga, colStok);
        return table;
    }

    @SuppressWarnings("unchecked")
    private TableView<RiwayatTransaksi> buatTabelRiwayat() {
        TableView<RiwayatTransaksi> table = new TableView<>();
        table.setPlaceholder(new Label("Tidak ada transaksi penjualan pada tanggal yang dipilih."));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<RiwayatTransaksi, String> colTanggal = new TableColumn<>("Tanggal");
        colTanggal.setPrefWidth(92);
        colTanggal.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTanggalFormatted()));

        TableColumn<RiwayatTransaksi, String> colBarang = new TableColumn<>("Nama Barang Terjual");
        colBarang.setPrefWidth(180);
        colBarang.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNamaBarang()));

        TableColumn<RiwayatTransaksi, String> colHarga = new TableColumn<>("Harga Satuan");
        colHarga.setPrefWidth(105);
        colHarga.setCellValueFactory(cell -> new SimpleStringProperty(Transaksi.formatRupiah(cell.getValue().getHargaSatuan())));

        TableColumn<RiwayatTransaksi, Number> colQty = new TableColumn<>("Qty");
        colQty.setPrefWidth(55);
        colQty.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue().getJumlahTerjual()));

        TableColumn<RiwayatTransaksi, String> colTotal = new TableColumn<>("Total Bayar");
        colTotal.setPrefWidth(110);
        colTotal.setCellValueFactory(cell -> new SimpleStringProperty(Transaksi.formatRupiah(cell.getValue().getTotalBayar())));

        TableColumn<RiwayatTransaksi, String> colMetode = new TableColumn<>("Metode");
        colMetode.setPrefWidth(98);
        colMetode.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getMetodePembayaran()));

        TableColumn<RiwayatTransaksi, String> colOperator = new TableColumn<>("Operator");
        colOperator.setPrefWidth(108);
        colOperator.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNamaOperator()));

        table.getColumns().addAll(colTanggal, colBarang, colHarga, colQty, colTotal, colMetode, colOperator);
        return table;
    }

    private VBox buatKartuStatistik(Label labelJudul, Label labelNilai, String warnaHex) {
        labelJudul.setStyle("-fx-text-fill: #64748b; -fx-font-size: 12px;");

        labelNilai.setFont(Font.font("System", FontWeight.BOLD, 18));
        labelNilai.setStyle("-fx-text-fill: " + warnaHex + ";");

        VBox card = new VBox(5, labelJudul, labelNilai);
        card.setPadding(new Insets(14, 18, 14, 18));
        card.setPrefWidth(235);
        card.setMaxHeight(Region.USE_PREF_SIZE);
        card.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #cbd5e1; -fx-border-radius: 6; -fx-background-radius: 6;");
        return card;
    }

    private Label buatLabelPetunjuk(String teks) {
        Label lbl = new Label(teks);
        lbl.setStyle("-fx-text-fill: #64748b; -fx-font-size: 11px;");
        return lbl;
    }

    /**
     * Memperbarui data tabel daftar barang pada tab Transaksi Kasir dan tab Manajemen Inventaris.
     *
     * @param daftarBarang daftar objek Barang terkini dari Model
     */
    public void perbaruiTabelStok(List<Barang> daftarBarang) {
        tabelStok.setItems(FXCollections.observableArrayList(daftarBarang));
        tabelStok.refresh();

        tabelInventaris.setItems(FXCollections.observableArrayList(daftarBarang));
        tabelInventaris.refresh();
    }

    /**
     * Memperbarui tabel riwayat penjualan dan kartu ringkasan pendapatan sesuai filter tanggal.
     *
     * @param daftarRiwayat       daftar riwayat transaksi hasil filter
     * @param tanggalFilter       tanggal yang dipilih (null jika semua tanggal)
     * @param pendapatanTerfilter total pendapatan pada tanggal filter
     * @param itemTerfilter       total kuantitas produk terjual pada tanggal filter
     * @param totalSemua          akumulasi pendapatan keseluruhan
     */
    public void perbaruiLaporan(List<RiwayatTransaksi> daftarRiwayat, LocalDate tanggalFilter,
                                int pendapatanTerfilter, int itemTerfilter, int totalSemua) {
        tabelRiwayat.setItems(FXCollections.observableArrayList(daftarRiwayat));
        tabelRiwayat.refresh();

        btnFilterHariIni.setStyle(STYLE_FILTER_NONAKTIF);
        btnFilterKemarin.setStyle(STYLE_FILTER_NONAKTIF);
        btnFilterSemua.setStyle(STYLE_FILTER_NONAKTIF);

        if (tanggalFilter == null) {
            lblJudulPendapatan.setText("Pendapatan (Semua Tanggal)");
            lblJudulItemTerjual.setText("Produk Terjual (Semua)");
            btnFilterSemua.setStyle(STYLE_FILTER_AKTIF);
        } else if (tanggalFilter.equals(LocalDate.now())) {
            lblJudulPendapatan.setText("Pendapatan Hari Ini");
            lblJudulItemTerjual.setText("Produk Terjual Hari Ini");
            btnFilterHariIni.setStyle(STYLE_FILTER_AKTIF);
        } else if (tanggalFilter.equals(LocalDate.now().minusDays(1))) {
            lblJudulPendapatan.setText("Pendapatan Kemarin");
            lblJudulItemTerjual.setText("Produk Terjual Kemarin");
            btnFilterKemarin.setStyle(STYLE_FILTER_AKTIF);
        } else {
            String tglStr = tanggalFilter.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
            lblJudulPendapatan.setText("Pendapatan (" + tglStr + ")");
            lblJudulItemTerjual.setText("Produk Terjual (" + tglStr + ")");
        }

        lblPendapatanTerfilter.setText(Transaksi.formatRupiah(pendapatanTerfilter));
        lblItemTerjualTerfilter.setText(itemTerfilter + " pcs");
        lblTotalSemuaPendapatan.setText(Transaksi.formatRupiah(totalSemua));
    }

    public void tampilkanAlert(Alert.AlertType tipe, String judul, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }

    /**
     * Menampilkan dialog struk pembayaran tunai setelah transaksi selesai diproses.
     *
     * @param trx objek RiwayatTransaksi yang baru disimpan
     */
    public void tampilkanStrukAlert(RiwayatTransaksi trx) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Transaksi Berhasil");
        alert.setHeaderText("Pembayaran Berhasil Diproses");

        VBox strukBox = new VBox(8);
        strukBox.setPadding(new Insets(14));
        strukBox.setStyle("-fx-background-color: white; -fx-border-color: #cbd5e1; -fx-border-radius: 6;");

        Label lblHeader = new Label("STRUK PEMBELIAN UMKM");
        lblHeader.setFont(Font.font("System", FontWeight.BOLD, 14));
        lblHeader.setMaxWidth(Double.MAX_VALUE);
        lblHeader.setAlignment(Pos.CENTER);

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(5);

        grid.add(new Label("Tanggal"), 0, 0);
        grid.add(new Label(": " + trx.getTanggalFormatted()), 1, 0);
        grid.add(new Label("Nama Barang"), 0, 1);
        grid.add(new Label(": " + trx.getNamaBarang()), 1, 1);
        grid.add(new Label("Harga Satuan"), 0, 2);
        grid.add(new Label(": " + Transaksi.formatRupiah(trx.getHargaSatuan())), 1, 2);
        grid.add(new Label("Jumlah Beli"), 0, 3);
        grid.add(new Label(": " + trx.getJumlahTerjual() + " pcs"), 1, 3);
        grid.add(new Label("TOTAL BAYAR"), 0, 4);
        Label lblTotal = new Label(": " + Transaksi.formatRupiah(trx.getTotalBayar()));
        lblTotal.setFont(Font.font("System", FontWeight.BOLD, 13));
        lblTotal.setStyle("-fx-text-fill: #16a34a;");
        grid.add(lblTotal, 1, 4);
        grid.add(new Label("Metode Bayar"), 0, 5);
        grid.add(new Label(": " + trx.getMetodePembayaran()), 1, 5);
        grid.add(new Label("Uang Tunai"), 0, 6);
        grid.add(new Label(": " + Transaksi.formatRupiah(trx.getUangTunai())), 1, 6);
        grid.add(new Label("Kembalian"), 0, 7);
        grid.add(new Label(": " + Transaksi.formatRupiah(trx.getKembalian())), 1, 7);

        Label lblFooter = new Label("Terima kasih telah berbelanja!");
        lblFooter.setStyle("-fx-text-fill: #64748b; -fx-font-style: italic;");
        lblFooter.setMaxWidth(Double.MAX_VALUE);
        lblFooter.setAlignment(Pos.CENTER);

        strukBox.getChildren().addAll(lblHeader, new Separator(), grid, new Separator(), lblFooter);
        alert.getDialogPane().setContent(strukBox);
        alert.getDialogPane().setPrefWidth(370);
        alert.showAndWait();
    }

    public BorderPane getRootLayout() {
        return rootLayout;
    }

    public TextField getTxtNamaBarang() {
        return txtNamaBarang;
    }

    public TextField getTxtHargaBarang() {
        return txtHargaBarang;
    }

    public TextField getTxtStokBarang() {
        return txtStokBarang;
    }

    public Button getBtnTambahBarang() {
        return btnTambahBarang;
    }

    public TableView<Barang> getTabelInventaris() {
        return tabelInventaris;
    }

    public Button getBtnHapusBarang() {
        return btnHapusBarang;
    }

    public TableView<Barang> getTabelStok() {
        return tabelStok;
    }

    public TextField getTxtNoBarang() {
        return txtNoBarang;
    }

    public TextField getTxtJumlahBeli() {
        return txtJumlahBeli;
    }

    public Label getLblTotalTagihan() {
        return lblTotalTagihan;
    }

    public TextField getTxtUangBayar() {
        return txtUangBayar;
    }

    public Button getBtnProsesTransaksi() {
        return btnProsesTransaksi;
    }

    public DatePicker getDpFilterTanggal() {
        return dpFilterTanggal;
    }

    public Button getBtnFilterHariIni() {
        return btnFilterHariIni;
    }

    public Button getBtnFilterKemarin() {
        return btnFilterKemarin;
    }

    public Button getBtnFilterSemua() {
        return btnFilterSemua;
    }
}
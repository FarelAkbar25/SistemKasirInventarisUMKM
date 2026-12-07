package com.mycompany.sistemkasirinventarisumkm;

import com.mycompany.sistemkasirinventarisumkm.model.Barang;
import com.mycompany.sistemkasirinventarisumkm.model.InventarisModel;
import com.mycompany.sistemkasirinventarisumkm.model.RiwayatTransaksi;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pengujian unit otomatis (Unit Testing) menggunakan JUnit 5
 * untuk memverifikasi logika bisnis, kasus batas, validasi, dan persistensi CSV pada InventarisModel.
 */
public class InventarisModelTest {

    private static final String TEST_INVENTARIS = "test_inventaris.csv";
    private static final String TEST_RIWAYAT = "test_riwayat.csv";
    private InventarisModel model;

    @BeforeEach
    void setUp() {
        hapusFileTest();
        model = new InventarisModel(TEST_INVENTARIS, TEST_RIWAYAT);
    }

    @AfterEach
    void tearDown() {
        hapusFileTest();
    }

    private void hapusFileTest() {
        new File(TEST_INVENTARIS).delete();
        new File(TEST_RIWAYAT).delete();
    }

    @Test
    void testTambahBarangNormal() {
        Barang barang = model.tambahBarang("Kopi Susu Gula Aren", 18000, 25);
        assertEquals("Kopi Susu Gula Aren", barang.getNamaBarang());
        assertEquals(18000, barang.getHarga());
        assertEquals(25, barang.getStok());
        assertEquals(1, model.getDaftarBarang().size());
    }

    @Test
    void testKasusBatasMinimalDanMaksimal() {
        Barang barangMin = model.tambahBarang("Air Mineral", InventarisModel.HARGA_MIN, InventarisModel.STOK_MIN);
        assertEquals(1000, barangMin.getHarga());
        assertEquals(1, barangMin.getStok());

        model.tambahBarang("Paket Mesin Kopi", 2_500_000, 20);
        RiwayatTransaksi trxMax = model.prosesTransaksi(2, 10, InventarisModel.MAX_NOMINAL_TRANSAKSI, "Farel Akbar");
        assertEquals(25_000_000, trxMax.getTotalBayar());
        assertEquals(0, trxMax.getKembalian());
    }

    @Test
    void testNamaBarangHanyaAngkaDitolak() {
        assertThrows(IllegalArgumentException.class, () -> {
            model.tambahBarang("12345", 15000, 10);
        });
    }

    @Test
    void testHargaMelebihiLimitDitolak() {
        assertThrows(IllegalArgumentException.class, () -> {
            model.tambahBarang("Mesin Espresso", 15_000_000, 5);
        });
    }

    @Test
    void testTransaksiDanPendapatanHarianNormal() {
        model.tambahBarang("Matcha Latte", 20000, 10);
        RiwayatTransaksi trx = model.prosesTransaksi(1, 3, 100000, "Farel Akbar");

        assertEquals(60000, trx.getTotalBayar());
        assertEquals(40000, trx.getKembalian());
        assertEquals(7, model.getDaftarBarang().get(0).getStok());
        assertEquals(60000, model.hitungPendapatanHariIni());
        assertEquals(3, model.hitungItemTerjualHariIni());
    }

    @Test
    void testPembayaranMelebihiBatasMaksimalDitolak() {
        model.tambahBarang("Paket Katering UMKM", 500000, 60);
        assertThrows(IllegalArgumentException.class, () -> {
            model.prosesTransaksi(1, 55, 30_000_000, "Farel Akbar");
        });
    }

    @Test
    void testUangTunaiKurangDitolak() {
        model.tambahBarang("Kopi Americano", 15000, 10);
        assertThrows(IllegalArgumentException.class, () -> {
            model.prosesTransaksi(1, 2, 20000, "Farel Akbar");
        });
    }

    @Test
    void testPersistensiDataCsv() {
        model.tambahBarang("Es Kopi Pandan", 16000, 20);
        model.prosesTransaksi(1, 4, 100000, "Farel Akbar");

        // Buat instansi Model baru untuk memastikan data terbaca kembali dari file CSV
        InventarisModel modelMuatUlang = new InventarisModel(TEST_INVENTARIS, TEST_RIWAYAT);
        assertEquals(1, modelMuatUlang.getDaftarBarang().size());
        assertEquals("Es Kopi Pandan", modelMuatUlang.getDaftarBarang().get(0).getNamaBarang());
        assertEquals(16, modelMuatUlang.getDaftarBarang().get(0).getStok());
        assertEquals(1, modelMuatUlang.getDaftarRiwayat().size());
        assertEquals(64000, modelMuatUlang.hitungPendapatanHariIni());
    }
}

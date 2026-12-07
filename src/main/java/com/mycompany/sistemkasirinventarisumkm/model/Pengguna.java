package com.mycompany.sistemkasirinventarisumkm.model;

/**
 * Kelas induk abstrak yang merepresentasikan pengguna sistem UMKM.
 * Menerapkan konsep Inheritance untuk diturunkan ke kelas Admin dan Kasir.
 */
public abstract class Pengguna {
    private final String nama;
    private final String idPengguna;

    /**
     * Konstruktor untuk membuat objek Pengguna.
     *
     * @param nama       nama lengkap pengguna
     * @param idPengguna kode identitas unik pengguna
     */
    public Pengguna(String nama, String idPengguna) {
        this.nama = nama;
        this.idPengguna = idPengguna;
    }

    /**
     * Mengambil nama pengguna.
     *
     * @return nama pengguna
     */
    public String getNama() {
        return nama;
    }

    /**
     * Mengambil kode identitas pengguna.
     *
     * @return ID pengguna
     */
    public String getIdPengguna() {
        return idPengguna;
    }
}

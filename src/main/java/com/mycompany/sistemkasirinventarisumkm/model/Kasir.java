package com.mycompany.sistemkasirinventarisumkm.model;

/**
 * Kelas entitas Kasir operasional yang mewarisi kelas Pengguna.
 */
public class Kasir extends Pengguna {

    /**
     * Konstruktor untuk membuat objek Kasir.
     *
     * @param nama    nama lengkap kasir
     * @param idKasir kode identitas kasir
     */
    public Kasir(String nama, String idKasir) {
        super(nama, idKasir);
    }
}

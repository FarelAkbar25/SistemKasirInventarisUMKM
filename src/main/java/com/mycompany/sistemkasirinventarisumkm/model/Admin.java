package com.mycompany.sistemkasirinventarisumkm.model;

/**
 * Kelas entitas Admin atau Pemilik (Owner) UMKM yang mewarisi kelas Pengguna.
 */
public class Admin extends Pengguna {

    /**
     * Konstruktor untuk membuat objek Admin atau Owner.
     *
     * @param nama    nama lengkap admin/owner
     * @param idAdmin kode identitas admin
     */
    public Admin(String nama, String idAdmin) {
        super(nama, idAdmin);
    }
}

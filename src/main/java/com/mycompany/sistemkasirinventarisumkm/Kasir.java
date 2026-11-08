/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.sistemkasirinventarisumkm;

import java.io.Serializable;

// Inheritance: Kasir mewarisi sifat class Pengguna
public class Kasir extends Pengguna implements Serializable {
    private String shiftKerja;

    public Kasir(String nama, String shiftKerja) {
        super(nama); // Memanggil constructor Pengguna
        this.shiftKerja = shiftKerja;
    }

    // Overriding method dari class Pengguna
    @Override
    public void tampilkanRole() {
        System.out.println("Role: Kasir UMKM (Shift: " + shiftKerja + ")");
    }
}
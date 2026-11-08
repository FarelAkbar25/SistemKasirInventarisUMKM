/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.sistemkasirinventarisumkm;

import java.io.Serializable;

// Inheritance: Mewarisi class Pengguna
public class Admin extends Pengguna implements Serializable {
    private String idAdmin;

    public Admin(String nama, String idAdmin) {
        super(nama); // Memanggil constructor dari superclass (Pengguna)
        this.idAdmin = idAdmin;
    }

    // Overriding method dari Superclass
    @Override
    public void tampilkanRole() {
        System.out.println("Role: Admin UMKM (ID: " + idAdmin + ")");
    }
}
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.sistemkasirinventarisumkm;

import java.io.Serializable;

public class Pengguna implements Serializable {
    // Encapsulation: Access modifier private
    private String nama; 

    public Pengguna(String nama) {
        this.nama = nama;
    }

    // Getter
    public String getNama() {
        return nama;
    }

    // Setter
    public void setNama(String nama) {
        this.nama = nama;
    }

    public void tampilkanRole() {
        System.out.println("Role: Pengguna Sistem");
    }
}
package com.mycompany.sistemkasirinventarisumkm;

import com.mycompany.sistemkasirinventarisumkm.controller.KasirController;
import com.mycompany.sistemkasirinventarisumkm.model.Admin;
import com.mycompany.sistemkasirinventarisumkm.model.InventarisModel;
import com.mycompany.sistemkasirinventarisumkm.model.Kasir;
import com.mycompany.sistemkasirinventarisumkm.view.KasirView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Kelas utama (Main Entry Point) aplikasi JavaFX yang menyatukan komponen
 * Model, View, dan Controller sesuai pola arsitektur MVC.
 */
public class App extends Application {

    /**
     * Menginisialisasi objek Model, View, dan Controller lalu menampilkan Stage utama.
     *
     * @param primaryStage jendela utama JavaFX
     */
    @Override
    public void start(Stage primaryStage) {
        Admin owner = new Admin("Farel Akbar", "OWN-01");
        Kasir kasirAktif = new Kasir("Farel Akbar", "KSR-01");

        String infoKasir = "Kasir: " + kasirAktif.getNama() + " (" + kasirAktif.getIdPengguna() + ")";
        String infoOwner = "Owner: " + owner.getNama() + " (" + owner.getIdPengguna() + ")";

        InventarisModel model = new InventarisModel();
        KasirView view = new KasirView(infoKasir, infoOwner);
        new KasirController(model, view, kasirAktif);

        Scene scene = new Scene(view.getRootLayout(), 850, 540);
        primaryStage.setTitle("Aplikasi Kasir & Inventaris UMKM - Smart Economy");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    /**
     * Metode utama untuk meluncurkan aplikasi JavaFX.
     *
     * @param args argumen baris perintah
     */
    public static void main(String[] args) {
        launch(args);
    }
}

module com.mycompany.sistemkasirinventarisumkm {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.mycompany.sistemkasirinventarisumkm to javafx.fxml;
    exports com.mycompany.sistemkasirinventarisumkm;
}

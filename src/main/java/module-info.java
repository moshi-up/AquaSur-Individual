module cl.duoc.aquasur {
    requires javafx.controls;
    requires javafx.fxml;

    opens cl.duoc.aquasur.controller to javafx.fxml;
    opens cl.duoc.aquasur to javafx.fxml;
    exports cl.duoc.aquasur;
}
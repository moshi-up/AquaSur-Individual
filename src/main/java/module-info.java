module cl.duoc.aquasur {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;

    opens cl.duoc.aquasur.controller to javafx.fxml;
    opens cl.duoc.aquasur.model to javafx.base;
    opens cl.duoc.aquasur to javafx.fxml;
    exports cl.duoc.aquasur;
}

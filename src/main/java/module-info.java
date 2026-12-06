module cl.duoc.patitassanas {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.patitassanas to javafx.fxml;
    opens cl.duoc.patitassanas.controller to javafx.fxml;
    opens cl.duoc.patitassanas.model to javafx.base;
    exports cl.duoc.patitassanas;
}

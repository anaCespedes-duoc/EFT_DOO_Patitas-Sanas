module cl.duoc.patitassanas.patitassanas {
    requires javafx.controls;
    requires javafx.fxml;


    opens cl.duoc.patitassanas.patitassanas to javafx.fxml;
    exports cl.duoc.patitassanas.patitassanas;
}
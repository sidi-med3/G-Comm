module com.gestioncommerciale {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.xerial.sqlitejdbc;
    requires org.controlsfx.controls;
    requires org.apache.poi.ooxml;

    opens com.gestioncommerciale to javafx.fxml;
    opens com.gestioncommerciale.controllers to javafx.fxml;
    opens com.gestioncommerciale.models to javafx.base;
    
    requires org.kordamp.ikonli.core;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.ikonli.materialdesign2;
    exports com.gestioncommerciale;
}

module com.mycompany.ems_final {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.base;
    requires java.sql;

    opens com.mycompany.ems_final to javafx.fxml;
    opens com.mycompany.ems_final.Controllers to javafx.fxml;
    opens com.mycompany.ems_final.models to javafx.base;
    exports com.mycompany.ems_final;
    exports com.mycompany.ems_final.Controllers;
    exports com.mycompany.ems_final.models;
}

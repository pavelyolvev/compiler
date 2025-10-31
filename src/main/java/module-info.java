module com.example.compiler {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.compiler to javafx.fxml;
    opens com.example.compiler.tables to javafx.base;
    exports com.example.compiler;
}
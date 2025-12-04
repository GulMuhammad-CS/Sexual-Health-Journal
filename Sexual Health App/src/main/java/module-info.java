module org.example.sexual_health_app {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;

    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;

    opens org.example.sexual_health_app to javafx.fxml;
    exports org.example.sexual_health_app;
}
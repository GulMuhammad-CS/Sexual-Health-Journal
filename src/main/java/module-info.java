
module uk.ac.soton.comp2300.sexual_health_journal {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;

    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;

    requires java.sql;
    requires org.xerial.sqlitejdbc;

    opens uk.ac.soton.comp2300.sexual_health_journal to javafx.fxml;
    exports uk.ac.soton.comp2300.sexual_health_journal;
}
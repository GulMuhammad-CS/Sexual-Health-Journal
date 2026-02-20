
module uk.ac.soton.comp2300.sexual_health_journal {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;
    requires javafx.media;

    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;

    requires java.sql;
    requires org.xerial.sqlitejdbc;
    requires java.desktop;
    requires com.fasterxml.jackson.annotation;
    requires ch.randelshofer.fastdoubleparser;
//    requires com.fasterxml.jackson.databind;
//
//
//    opens uk.ac.soton.comp2300.sexual_health_journal.model to com.fasterxml.jackson.databind;

    opens uk.ac.soton.comp2300.sexual_health_journal to javafx.fxml;
    opens uk.ac.soton.comp2300.sexual_health_journal.controller to javafx.fxml;
    exports uk.ac.soton.comp2300.sexual_health_journal;
}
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
    requires langchain4j.core;
    requires langchain4j.embeddings;
    requires langchain4j.embeddings.all.minilm.l6.v2;
    requires langchain4j;
    requires ai.djl.api;
    requires com.fasterxml.jackson.annotation;
    requires com.fasterxml.jackson.core;
    requires com.fasterxml.jackson.databind;
    requires org.jspecify;
    requires org.apache.commons.codec;

    opens uk.ac.soton.comp2300.sexual_health_journal.model.data to com.fasterxml.jackson.databind;
    opens uk.ac.soton.comp2300.sexual_health_journal.model.services to com.fasterxml.jackson.databind;
    opens uk.ac.soton.comp2300.sexual_health_journal to javafx.fxml;
    opens uk.ac.soton.comp2300.sexual_health_journal.controller to javafx.fxml;
    exports uk.ac.soton.comp2300.sexual_health_journal;
}
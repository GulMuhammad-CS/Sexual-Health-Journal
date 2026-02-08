package uk.ac.soton.comp2300.sexual_health_journal.model;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import uk.ac.soton.comp2300.sexual_health_journal.model.database.Database;

import java.io.File;

public class BaseDatabaseTest {
    protected Database database;
    private static final String testDbPath = "test_database.db";
    @BeforeEach
    public void setUpDB() throws Exception {
        File testDbFile = new File(testDbPath);
        if (testDbFile.exists()) {
            testDbFile.delete();
        }
        this.database = new Database(testDbPath);
        database.createDatabase();
    }

    @AfterEach
    public void tearDownDB() {
        File testDbFile = new File(testDbPath);
        if (testDbFile.exists()) {
            testDbFile.delete();
        }
    }
}

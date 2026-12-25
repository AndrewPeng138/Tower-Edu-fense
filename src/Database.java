import org.sqlite.SQLiteConfig;

import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * The one place that opens the game's local SQLite database.
 * The first connection creates the tables and loads the questions from the text files if needed.
 */
public class Database {
    /** The database file, in the project folder. The tests set this property to use their own file. */
    private static final Path FILE =
            Path.of(System.getProperty("edufense.db", "tower_edufense.db")).toAbsolutePath();

    private static final String[] TABLES = {
            "CREATE TABLE IF NOT EXISTS Categories (" +
                    "id INTEGER PRIMARY KEY, " +
                    "name TEXT NOT NULL UNIQUE)",
            "CREATE TABLE IF NOT EXISTS Questions (" +
                    "id INTEGER PRIMARY KEY, " +
                    "question TEXT NOT NULL, " +
                    "category_id INTEGER NOT NULL REFERENCES Categories(id), " +
                    "UNIQUE (category_id, question))",
            "CREATE TABLE IF NOT EXISTS Answers (" +
                    "id INTEGER PRIMARY KEY, " +
                    "question_id INTEGER NOT NULL REFERENCES Questions(id), " +
                    "answer TEXT NOT NULL, " +
                    "is_correct INTEGER NOT NULL)",
            "CREATE TABLE IF NOT EXISTS PlayerAnswers (" +
                    "id INTEGER PRIMARY KEY, " +
                    "session_id INTEGER NOT NULL, " +
                    "question_id INTEGER NOT NULL REFERENCES Questions(id), " +
                    "is_correct INTEGER NOT NULL)"
    };

    /** True once the tables and questions are known to be in place. */
    private static boolean ready = false;

    /**
     * Opens a connection, setting up the database first if this is the first use.
     *
     * @return An open connection. The caller must close it.
     * @throws SQLException If the database can't be created, read or filled with questions.
     */
    public static synchronized Connection getConnection() throws SQLException {
        if (!ready || !Files.exists(FILE)) {
            setUp();
            ready = true;
        }
        return open();
    }

    /**
     * Opens a connection to the database file.
     *
     * @return An open connection.
     * @throws SQLException If the file can't be opened.
     */
    private static Connection open() throws SQLException {
        SQLiteConfig config = new SQLiteConfig();
        config.enforceForeignKeys(true);  // SQLite leaves this off by default
        return config.createConnection("jdbc:sqlite:" + FILE);
    }

    /**
     * Creates the tables and loads the questions if there are none yet.
     * This is done in one transaction, so a failure leaves nothing half done.
     *
     * @throws SQLException If the tables can't be created or the questions can't be loaded.
     */
    private static void setUp() throws SQLException {
        try (Connection conn = open(); Statement stmt = conn.createStatement()) {
            conn.setAutoCommit(false);
            try {
                for (String table : TABLES) {
                    stmt.executeUpdate(table);
                }
                boolean empty;
                try (ResultSet rs = stmt.executeQuery("SELECT 1 FROM Questions LIMIT 1")) {
                    empty = !rs.next();
                }
                if (empty) {
                    InsertQuestions.insertAllQuestions(conn);
                }
                conn.commit();
            } catch (IOException e) {
                conn.rollback();
                throw new SQLException("Could not load the question files: " + e.getMessage(), e);
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    /**
     * Tells the player that the database can't be used. Returns without waiting for them to close the message.
     *
     * @param e The error that occurred.
     */
    public static void showError(SQLException e) {
        System.err.println(errorMessage(e));
        if (!GraphicsEnvironment.isHeadless()) {
            SwingUtilities.invokeLater(() -> showDialog(e));
        }
    }

    /**
     * Tells the player that the database can't be used, then closes the game.
     *
     * @param e The error that occurred.
     */
    public static void showErrorAndExit(SQLException e) {
        System.err.println(errorMessage(e));
        if (!GraphicsEnvironment.isHeadless()) {
            showDialog(e);
        }
        System.exit(1);
    }

    /**
     * Shows the error message in a popup.
     *
     * @param e The error that occurred.
     */
    private static void showDialog(SQLException e) {
        JOptionPane.showMessageDialog(null, errorMessage(e), "Tower Edu-fense: database problem",
                JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Builds the message that explains the problem to the player.
     *
     * @param e The error that occurred.
     * @return The message to show.
     */
    private static String errorMessage(SQLException e) {
        return "The game could not open its question database.\n\n" +
                "Reason: " + e.getMessage() + "\n" +
                "Database file: " + FILE + "\n\n" +
                "Check that you are running the game from the project folder and that the folder can be written to.\n" +
                "If the database file is damaged, delete it and start the game again. This also deletes saved answers.";
    }
}

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

/**
 * This class handles inserting questions and their associated answers into a database,
 * linking them to predefined categories such as Math, Geography, and Chemistry.
 * It reads question data from text files and inserts it into a database.
 */
public class InsertQuestions {

    /**
     * Adds any questions from the text files that are not in the database yet.
     * The game loads the questions by itself on first launch, so this is only needed after
     * adding new lines to the text files. It is safe to run more than once.
     *
     * @param args Command-line arguments (not used in this application).
     */
    public static void main(String[] args) {
        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            insertAllQuestions(conn);
            conn.commit();
        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Inserts the categories and the questions from all the text files.
     *
     * @param conn The database connection to use.
     * @throws SQLException If a database access error occurs.
     * @throws IOException If a question file is missing, unreadable or has no questions in it.
     */
    public static void insertAllQuestions(Connection conn) throws SQLException, IOException {
        insertCategories(conn);
        insertDataFromFile(conn, "questions/MathTimesTables.txt", getCategoryId(conn, "Math"));
        insertDataFromFile(conn, "questions/GeographyStateCap.txt", getCategoryId(conn, "Geography"));
        insertDataFromFile(conn, "questions/ChemistryPeriodicTable.txt", getCategoryId(conn, "Chemistry"));
    }

    /**
     * Inserts predefined categories such as Math, Geography, and Chemistry into the Categories table.
     * Checks if the category already exists before inserting it.
     *
     * @param conn The database connection to use.
     * @throws SQLException If a database access error occurs.
     */
    public static void insertCategories(Connection conn) throws SQLException {
        String checkCategoryQuery = "SELECT COUNT(*) FROM Categories WHERE name = ?";
        String insertCategoryQuery = "INSERT INTO Categories (name) VALUES (?)";

        PreparedStatement checkStmt = conn.prepareStatement(checkCategoryQuery);

        // List of categories to insert
        String[] categories = {"Math", "Geography", "Chemistry"};

        for (String category : categories) {
            // Check if the category already exists
            checkStmt.setString(1, category);
            ResultSet rs = checkStmt.executeQuery();
            rs.next();
            int count = rs.getInt(1);

            // If the category does not exist, insert it
            if (count == 0) {
                PreparedStatement insertStmt = conn.prepareStatement(insertCategoryQuery);
                insertStmt.setString(1, category);
                insertStmt.executeUpdate();
                System.out.println(category + " category inserted successfully!");
            } else {
                System.out.println(category + " category already exists, skipping insertion.");
            }
        }
    }

    /**
     * Retrieves the category ID from the Categories table based on the category name.
     *
     * @param conn The database connection to use.
     * @param categoryName The name of the category.
     * @return The ID of the category.
     * @throws SQLException If a database access error occurs or if the category is not found.
     */
    public static int getCategoryId(Connection conn, String categoryName) throws SQLException {
        String query = "SELECT id FROM Categories WHERE name = ?";
        PreparedStatement ps = conn.prepareStatement(query);
        ps.setString(1, categoryName);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            return rs.getInt("id");
        } else {
            throw new SQLException("Category not found: " + categoryName);
        }
    }

    /**
     * Reads questions and answers from a text file and inserts them into the Questions and Answers tables.
     * Each line should be in the format: category|question|correct answer.
     * Questions that are already in the database are skipped.
     *
     * @param conn         The database connection to use.
     * @param relativePath The path to the text file containing the questions and answers.
     * @param categoryId   The ID of the category to link the questions to.
     * @throws SQLException If a database access error occurs.
     * @throws IOException If the file is missing, unreadable or has no questions in it.
     */
    public static void insertDataFromFile(Connection conn, String relativePath, int categoryId)
            throws SQLException, IOException {
        // The UNIQUE rule on Questions makes OR IGNORE skip questions that were already added
        String insertQuestionQuery = "INSERT OR IGNORE INTO Questions (question, category_id) VALUES (?, ?)";
        String insertAnswerQuery = "INSERT INTO Answers (question_id, answer, is_correct) VALUES (?, ?, ?)";
        int found = 0;
        int added = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(relativePath));
             PreparedStatement questionStmt = conn.prepareStatement(insertQuestionQuery, PreparedStatement.RETURN_GENERATED_KEYS);
             PreparedStatement answerStmt = conn.prepareStatement(insertAnswerQuery)) {

            // Read each line from the file and insert into the database
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 3) {
                    found++;
                    questionStmt.setString(1, parts[1]);
                    questionStmt.setInt(2, categoryId);

                    if (questionStmt.executeUpdate() == 1) {
                        added++;
                        ResultSet rs = questionStmt.getGeneratedKeys();
                        rs.next();
                        answerStmt.setInt(1, rs.getInt(1));
                        answerStmt.setString(2, parts[2]);
                        answerStmt.setBoolean(3, true);  // Mark the answer as correct
                        answerStmt.executeUpdate();
                    }
                } else if (!line.isBlank()) {
                    System.err.println("Skipped a line in " + relativePath + " that isn't category|question|answer: " + line);
                }
            }
        }

        if (found == 0) {
            throw new IOException("No questions found in " + relativePath);
        }
        System.out.println(relativePath + ": added " + added + " of " + found + " questions");
    }
}

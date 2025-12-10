import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Date;

public class DatabaseHighScoreManager {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/snake_game";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "AmanJan06@";

    private static Connection connection = null;

    static {
        initializeDatabase();
    }

    private static void initializeDatabase() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            createTableIfNotExists();
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found!");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("Failed to connect to database!");
            e.printStackTrace();
        }
    }

    private static void createTableIfNotExists() {
        String createTableSQL =
                "CREATE TABLE IF NOT EXISTS high_scores (" +
                        "id INT AUTO_INCREMENT PRIMARY KEY, " +
                        "player_name VARCHAR(100) NOT NULL, " +
                        "score INT NOT NULL, " +
                        "game_time INT NOT NULL, " +
                        "date_achieved TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                        "INDEX idx_score (score DESC), " +
                        "INDEX idx_date (date_achieved DESC)" +
                        ")";

        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createTableSQL);
            System.out.println("High scores table ready.");
        } catch (SQLException e) {
            System.err.println("Failed to create table!");
            e.printStackTrace();
        }
    }

    public static void addScore(String playerName, int score, int gameTime) {
        String insertSQL = "INSERT INTO high_scores (player_name, score, game_time) VALUES (?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(insertSQL)) {
            pstmt.setString(1, playerName);
            pstmt.setInt(2, score);
            pstmt.setInt(3, gameTime);
            pstmt.executeUpdate();
            System.out.println("High score saved for " + playerName);
        } catch (SQLException e) {
            System.err.println("Failed to add score!");
            e.printStackTrace();
        }
    }

    public static List<HighScore> getTopScores(int limit) {
        List<HighScore> scores = new ArrayList<>();
        String querySQL =
                "SELECT player_name, score, game_time, date_achieved " +
                        "FROM high_scores " +
                        "ORDER BY score DESC, game_time ASC " +
                        "LIMIT ?";

        try (PreparedStatement pstmt = connection.prepareStatement(querySQL)) {
            pstmt.setInt(1, limit);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                String name = rs.getString("player_name");
                int score = rs.getInt("score");
                int time = rs.getInt("game_time");
                Timestamp timestamp = rs.getTimestamp("date_achieved");

                HighScore highScore = new HighScore(name, score, time);
                scores.add(highScore);
            }
        } catch (SQLException e) {
            System.err.println("Failed to retrieve scores!");
            e.printStackTrace();
        }

        return scores;
    }

    public static List<HighScore> getScoresByPlayer(String playerName) {
        List<HighScore> scores = new ArrayList<>();
        String querySQL =
                "SELECT player_name, score, game_time, date_achieved " +
                        "FROM high_scores " +
                        "WHERE player_name = ? " +
                        "ORDER BY score DESC";

        try (PreparedStatement pstmt = connection.prepareStatement(querySQL)) {
            pstmt.setString(1, playerName);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                String name = rs.getString("player_name");
                int score = rs.getInt("score");
                int time = rs.getInt("game_time");

                HighScore highScore = new HighScore(name, score, time);
                scores.add(highScore);
            }
        } catch (SQLException e) {
            System.err.println("Failed to retrieve player scores!");
            e.printStackTrace();
        }

        return scores;
    }

    public static int getTotalScoreCount() {
        String countSQL = "SELECT COUNT(*) as total FROM high_scores";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(countSQL)) {
            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (SQLException e) {
            System.err.println("Failed to count scores!");
            e.printStackTrace();
        }

        return 0;
    }

    public static void clearAllScores() {
        String deleteSQL = "DELETE FROM high_scores";

        try (Statement stmt = connection.createStatement()) {
            int deleted = stmt.executeUpdate(deleteSQL);
            System.out.println("Cleared " + deleted + " scores from database.");
        } catch (SQLException e) {
            System.err.println("Failed to clear scores!");
            e.printStackTrace();
        }
    }

    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("Database connection closed.");
            } catch (SQLException e) {
                System.err.println("Failed to close connection!");
                e.printStackTrace();
            }
        }
    }
}
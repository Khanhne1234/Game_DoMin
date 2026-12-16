package vn.edu.domin.data;

import vn.edu.domin.model.Difficulty;
import vn.edu.domin.model.GameResult;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class GameResultDAO {
    private final DatabaseConnection database;

    public GameResultDAO(DatabaseConnection database) {
        this.database = database;
    }

    /** UUID của ván là khóa duy nhất: gửi lại không tạo lịch sử trùng. */
    public void save(
            String gameId,
            long userId,
            Difficulty difficulty,
            boolean won,
            long durationMillis,
            LocalDateTime playedAt)
            throws SQLException {
        if (durationMillis < 0) throw new IllegalArgumentException("Thời gian không hợp lệ.");
        try (var connection = database.open();
                var statement =
                        connection.prepareStatement(
                                "INSERT INTO"
                                    + " game_results(game_id,user_id,difficulty,won,duration_ms,played_at)"
                                    + " VALUES (?,?,?,?,?,?)")) {
            statement.setQueryTimeout(8);
            statement.setString(1, gameId);
            statement.setLong(2, userId);
            statement.setString(3, difficulty.name());
            statement.setBoolean(4, won);
            statement.setLong(5, durationMillis);
            statement.setTimestamp(6, Timestamp.valueOf(playedAt));
            try {
                statement.executeUpdate();
            } catch (SQLException ex) {
                if (ex.getErrorCode() != 1062) throw ex;
            }
        }
    }

    public List<GameResult> history(long userId) throws SQLException {
        try (var connection = database.open();
                var statement =
                        connection.prepareStatement(
                                "SELECT u.username,g.difficulty,g.won,g.duration_ms,g.played_at"
                                    + " FROM game_results g JOIN users u ON u.id=g.user_id WHERE"
                                    + " g.user_id=? ORDER BY g.played_at DESC,g.id DESC LIMIT"
                                    + " 200")) {
            statement.setQueryTimeout(8);
            statement.setLong(1, userId);
            try (var rows = statement.executeQuery()) {
                return read(rows);
            }
        }
    }

    /** Mỗi người chỉ có một thành tích tốt nhất ở cấp độ được chọn. */
    public List<GameResult> leaderboard(Difficulty difficulty) throws SQLException {
        String sql =
                "SELECT u.username,g.difficulty,g.won,g.duration_ms,MIN(g.played_at) AS played_at"
                    + " FROM game_results g JOIN users u ON u.id=g.user_id JOIN (SELECT"
                    + " user_id,MIN(duration_ms) AS best_time FROM game_results WHERE difficulty=?"
                    + " AND won=TRUE AND rank_hidden=FALSE GROUP BY user_id) b ON b.user_id=g.user_id AND"
                    + " b.best_time=g.duration_ms WHERE g.difficulty=? AND g.won=TRUE"
                    + " AND g.rank_hidden=FALSE GROUP BY"
                    + " u.id,u.username,g.difficulty,g.won,g.duration_ms ORDER BY"
                    + " g.duration_ms,played_at,u.username LIMIT 100";
        try (var connection = database.open();
                var statement = connection.prepareStatement(sql)) {
            statement.setQueryTimeout(8);
            statement.setString(1, difficulty.name());
            statement.setString(2, difficulty.name());
            try (var rows = statement.executeQuery()) {
                return read(rows);
            }
        }
    }

    private List<GameResult> read(java.sql.ResultSet rows) throws SQLException {
        List<GameResult> list = new ArrayList<>();
        while (rows.next())
            list.add(
                    new GameResult(
                            rows.getString("username"),
                            Difficulty.valueOf(rows.getString("difficulty")),
                            rows.getBoolean("won"),
                            rows.getLong("duration_ms"),
                            rows.getTimestamp("played_at").toLocalDateTime()));
        return list;
    }
}

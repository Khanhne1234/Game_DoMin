package vn.edu.domin.data;

import vn.edu.domin.model.Difficulty;
import vn.edu.domin.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Các truy vấn của màn hình quản trị dùng kết nối JDBC riêng. */
public final class AdminDAO {
    public static final int PAGE_SIZE = 100;

    public record Overview(long accounts, long wins, long losses) {}

    public record PlayerRow(
            long id, String username, User.Role role, boolean locked,
            LocalDateTime createdAt, long games) {}

    public record ResultRow(
            long id, String username, Difficulty difficulty, boolean won, long durationMillis,
            LocalDateTime playedAt, boolean hidden, String reason) {}

    public record Page<T>(List<T> rows, boolean hasNext) {
        private static <T> Page<T> from(List<T> rows) {
            return new Page<>(
                    List.copyOf(rows.subList(0, Math.min(rows.size(), PAGE_SIZE))),
                    rows.size() > PAGE_SIZE);
        }
    }

    private final DatabaseConnection database;
    private final User actor;

    public AdminDAO(DatabaseConnection database, User actor) {
        if (actor == null || !actor.isAdmin())
            throw new IllegalArgumentException("Chức năng này dành cho tài khoản quản trị.");
        this.database = database;
        this.actor = actor;
    }

    public void verifyAccess() throws SQLException {
        try (var connection = database.open()) {
            requireAdmin(connection);
        }
    }

    private void requireAdmin(Connection connection) throws SQLException {
        try (var statement = prepare(connection,
                "SELECT id FROM users WHERE id=? AND username=? AND `role`='ADMIN' AND is_locked=FALSE")) {
            statement.setLong(1, actor.id());
            statement.setString(2, actor.username());
            try (var rows = statement.executeQuery()) {
                if (!rows.next())
                    throw new IllegalArgumentException("Quyền quản trị đã thay đổi. Hãy đăng nhập lại.");
            }
        }
    }

    public Overview overview(Difficulty level, LocalDate from, LocalDate through) throws SQLException {
        if (from != null && through != null && from.isAfter(through))
            throw new IllegalArgumentException("Ngày bắt đầu phải trước hoặc bằng ngày kết thúc.");
        String sql = """
                SELECT (SELECT COUNT(id) FROM users) AS accounts,
                       COUNT(CASE WHEN won=TRUE THEN 1 END) AS wins,
                       COUNT(CASE WHEN won=FALSE THEN 1 END) AS losses
                FROM game_results
                WHERE (? IS NULL OR difficulty=?)
                  AND (? IS NULL OR played_at>=?)
                  AND (? IS NULL OR played_at<?)
                """;
        try (var connection = database.open(); var statement = prepare(connection, sql)) {
            requireAdmin(connection);
            String difficulty = level == null ? null : level.name();
            statement.setString(1, difficulty);
            statement.setString(2, difficulty);
            Timestamp start = from == null ? null : Timestamp.valueOf(from.atStartOfDay());
            Timestamp end = through == null ? null : Timestamp.valueOf(through.plusDays(1).atStartOfDay());
            statement.setTimestamp(3, start);
            statement.setTimestamp(4, start);
            statement.setTimestamp(5, end);
            statement.setTimestamp(6, end);
            try (var rows = statement.executeQuery()) {
                rows.next();
                return new Overview(rows.getLong("accounts"), rows.getLong("wins"), rows.getLong("losses"));
            }
        }
    }

    public Page<PlayerRow> players(String search, Boolean locked, int page) throws SQLException {
        String sql = """
                SELECT u.id, u.username, u.`role`, u.is_locked, u.created_at,
                       (SELECT COUNT(g.id) FROM game_results g WHERE g.user_id=u.id) AS games
                FROM users u
                WHERE LOCATE(LOWER(?), LOWER(u.username))>0 AND (? IS NULL OR u.is_locked=?)
                ORDER BY u.username, u.id
                LIMIT ? OFFSET ?
                """;
        try (var connection = database.open(); var statement = prepare(connection, sql)) {
            requireAdmin(connection);
            statement.setString(1, search.strip());
            setBooleanFilter(statement, 2, locked);
            statement.setInt(4, PAGE_SIZE + 1);
            statement.setLong(5, (long) page * PAGE_SIZE);
            try (var rows = statement.executeQuery()) {
                List<PlayerRow> players = new ArrayList<>();
                while (rows.next()) {
                    players.add(new PlayerRow(
                            rows.getLong("id"), rows.getString("username"),
                            User.Role.valueOf(rows.getString("role")), rows.getBoolean("is_locked"),
                            rows.getTimestamp("created_at").toLocalDateTime(), rows.getLong("games")));
                }
                return Page.from(players);
            }
        }
    }

    public Page<ResultRow> results(
            String search, Long userId, Difficulty level, Boolean won, Boolean hidden, int page)
            throws SQLException {
        String sql = """
                SELECT g.id, u.username, g.difficulty, g.won, g.duration_ms, g.played_at,
                       g.rank_hidden, g.rank_hidden_reason
                FROM game_results g JOIN users u ON u.id=g.user_id
                WHERE LOCATE(LOWER(?), LOWER(u.username))>0
                  AND (? IS NULL OR g.user_id=?) AND (? IS NULL OR g.difficulty=?)
                  AND (? IS NULL OR g.won=?) AND (? IS NULL OR g.rank_hidden=?)
                ORDER BY g.played_at DESC, g.id DESC
                LIMIT ? OFFSET ?
                """;
        try (var connection = database.open(); var statement = prepare(connection, sql)) {
            requireAdmin(connection);
            statement.setString(1, search.strip());
            statement.setObject(2, userId, Types.BIGINT);
            statement.setObject(3, userId, Types.BIGINT);
            String difficulty = level == null ? null : level.name();
            statement.setString(4, difficulty);
            statement.setString(5, difficulty);
            setBooleanFilter(statement, 6, won);
            setBooleanFilter(statement, 8, hidden);
            statement.setInt(10, PAGE_SIZE + 1);
            statement.setLong(11, (long) page * PAGE_SIZE);
            try (var rows = statement.executeQuery()) {
                List<ResultRow> results = new ArrayList<>();
                while (rows.next()) {
                    results.add(new ResultRow(
                            rows.getLong("id"), rows.getString("username"),
                            Difficulty.valueOf(rows.getString("difficulty")), rows.getBoolean("won"),
                            rows.getLong("duration_ms"), rows.getTimestamp("played_at").toLocalDateTime(),
                            rows.getBoolean("rank_hidden"), rows.getString("rank_hidden_reason")));
                }
                return Page.from(results);
            }
        }
    }

    public void setPlayerLocked(long userId, boolean locked) throws SQLException {
        String sql = """
                UPDATE users target
                JOIN users actor ON actor.id=? AND actor.username=?
                    AND actor.`role`='ADMIN' AND actor.is_locked=FALSE
                SET target.is_locked=?
                WHERE target.id=? AND target.`role`='PLAYER' AND target.is_locked<>?
                """;
        try (var connection = database.open(); var statement = prepare(connection, sql)) {
            statement.setLong(1, actor.id());
            statement.setString(2, actor.username());
            statement.setBoolean(3, locked);
            statement.setLong(4, userId);
            statement.setBoolean(5, locked);
            requireUpdatedRow(statement);
        }
    }

    public void setRankHidden(long resultId, boolean hidden, String reason) throws SQLException {
        String normalized = hidden && reason != null ? reason.strip() : null;
        if (hidden && (normalized == null || normalized.isEmpty() || normalized.length() > 255))
            throw new IllegalArgumentException("Lý do ẩn phải có từ 1 đến 255 ký tự.");
        String sql = """
                UPDATE game_results g
                JOIN users actor ON actor.id=? AND actor.username=?
                    AND actor.`role`='ADMIN' AND actor.is_locked=FALSE
                SET g.rank_hidden=?, g.rank_hidden_reason=?
                WHERE g.id=? AND g.won=TRUE AND g.rank_hidden<>?
                """;
        try (var connection = database.open(); var statement = prepare(connection, sql)) {
            statement.setLong(1, actor.id());
            statement.setString(2, actor.username());
            statement.setBoolean(3, hidden);
            statement.setString(4, normalized);
            statement.setLong(5, resultId);
            statement.setBoolean(6, hidden);
            requireUpdatedRow(statement);
        }
    }

    private static PreparedStatement prepare(Connection connection, String sql) throws SQLException {
        var statement = connection.prepareStatement(sql);
        statement.setQueryTimeout(8);
        return statement;
    }

    private static void setBooleanFilter(PreparedStatement statement, int index, Boolean value)
            throws SQLException {
        statement.setObject(index, value, Types.BOOLEAN);
        statement.setObject(index + 1, value, Types.BOOLEAN);
    }

    private static void requireUpdatedRow(PreparedStatement statement) throws SQLException {
        if (statement.executeUpdate() != 1)
            throw new IllegalArgumentException(
                    "Dòng đã đổi trạng thái, không còn đủ điều kiện hoặc quyền quản trị đã thay đổi. Hãy tải lại.");
    }
}

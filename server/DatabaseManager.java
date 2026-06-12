package server;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import common.collection.Movie;
import common.collection.Person;

public class DatabaseManager {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseManager.class);
    private static final String URL = "jdbc:postgresql://pg:5432/studs";
    private static final String USER = "s504906"; 
    private static final String PASSWORD = "";

    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            logger.error("Драйвер PostgreSQL не найден!", e);
            throw new RuntimeException(e);
        }
    }

    public static Connection getConnection() throws SQLException {
        String url = "jdbc:postgresql://pg:5432/studs";
        java.util.Properties props = new java.util.Properties();
        props.setProperty("user", "");
        props.setProperty("password", "");
        props.setProperty("ssl", "false");
        return DriverManager.getConnection(url, props);
    }

    private static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] bytes = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Ошибка хэширования пароля", e);
        }
    }

    public static boolean validateUser(String login, String password) {
        String query = "SELECT password FROM users WHERE login = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, login);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                String expectedHash = rs.getString("password");
                return expectedHash.equals(hashPassword(password));
            }
        } catch (SQLException e) {
            logger.error("Ошибка при валидации пользователя: " + login, e);
        }
        return false;
    }

    public static boolean registerUser(String login, String password) {
        String query = "INSERT INTO users (login, password) VALUES (?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, login);
            stmt.setString(2, hashPassword(password));
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            logger.error("Ошибка при регистрации пользователя (возможно логин занят): " + login, e);
            return false;
        }
    }

    private static long insertOperator(Connection conn, Person operator) throws SQLException {
        String sql = "INSERT INTO operators (name, birthday, eye_color, hair_color, nationality) " +
                     "VALUES (?, ?, CAST(? AS color_enum), CAST(? AS color_enum), CAST(? AS country_enum)) RETURNING id";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, operator.getName());
            if (operator.getBirthday() != null) {
                stmt.setObject(2, operator.getBirthday());
            } else {
                stmt.setNull(2, Types.DATE);
            }
            stmt.setString(3, operator.getEyeColor() != null ? operator.getEyeColor().name() : null);
            stmt.setString(4, operator.getHairColor() != null ? operator.getHairColor().name() : null);
            stmt.setString(5, operator.getNationality() != null ? operator.getNationality().name() : null);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getLong(1) : -1;
            }
        }
    }

    private static void insertMovieRecord(Connection conn, int mapKey, Movie movie, long operatorId, String ownerLogin) throws SQLException {
        String sql = "INSERT INTO movies (id, name, coordinate_x, coordinate_y, creation_date, oscars_count, budget, tagline, genre, operator_id, owner_login) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, CAST(? AS movie_genre_enum), ?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, mapKey);
            stmt.setString(2, movie.getName());
            stmt.setDouble(3, movie.getCoordinates().getX());
            stmt.setFloat(4, movie.getCoordinates().getY());
            if (movie.getCreationDate() != null) {
                stmt.setTimestamp(5, java.sql.Timestamp.valueOf(movie.getCreationDate()));
            } else {
                stmt.setNull(5, Types.TIMESTAMP);
            }
            stmt.setLong(6, movie.getOscarsCount());
            stmt.setFloat(7, movie.getBudget());
            if (movie.getTagline() != null) {
                stmt.setString(8, movie.getTagline());
            } else {
                stmt.setNull(8, Types.VARCHAR);
            }
            stmt.setString(9, movie.getGenre() != null ? movie.getGenre().name() : null);
            stmt.setLong(10, operatorId);
            stmt.setString(11, ownerLogin);
            stmt.executeUpdate();
        }
    }

    public static boolean insertMovie(int mapKey, Movie movie, String ownerLogin) {
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try {
                long operatorId = insertOperator(conn, movie.getOperator());
                if (operatorId == -1) {
                    conn.rollback();
                    return false;
                }
                insertMovieRecord(conn, mapKey, movie, operatorId, ownerLogin);
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                logger.error("Ошибка при добавлении фильма в БД", e);
                return false;
            }
        } catch (SQLException e) {
            logger.error("Ошибка подключения к БД при insert", e);
            return false;
        }
    }

    public static void checkConnection() {
        try (Connection conn = getConnection()) {
            if (conn != null) {
                System.out.println("Подключение к БД успешно!");
            }
        } catch (SQLException e) {
            System.err.println("ВНИМАНИЕ: Не удалось подключиться к БД: " + e.getMessage());
        }
    }

    private static long getOperatorIdForMovie(Connection conn, int id, String ownerLogin) throws SQLException {
        String sql = "SELECT operator_id FROM movies WHERE id = ? AND owner_login = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.setString(2, ownerLogin);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("operator_id");
                }
                return -1;
            }
        }
    }

    private static void updateOperatorRecord(Connection conn, Person operator, long operatorId) throws SQLException {
        String sql = "UPDATE operators SET name = ?, birthday = ?, " +
                     "eye_color = CAST(? AS color_enum), hair_color = CAST(? AS color_enum), " +
                     "nationality = CAST(? AS country_enum) WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, operator.getName());
            if (operator.getBirthday() != null) {
                stmt.setObject(2, operator.getBirthday());
            } else {
                stmt.setNull(2, Types.DATE);
            }
            stmt.setString(3, operator.getEyeColor() != null ? operator.getEyeColor().name() : null);
            stmt.setString(4, operator.getHairColor() != null ? operator.getHairColor().name() : null);
            stmt.setString(5, operator.getNationality() != null ? operator.getNationality().name() : null);
            stmt.setLong(6, operatorId);
            stmt.executeUpdate();
        }
    }

    private static void updateMovieRecord(Connection conn, Movie movie, int id, String ownerLogin) throws SQLException {
        String sql = "UPDATE movies SET name = ?, coordinate_x = ?, coordinate_y = ?, " +
                     "oscars_count = ?, budget = ?, tagline = ?, genre = CAST(? AS movie_genre_enum) " +
                     "WHERE id = ? AND owner_login = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, movie.getName());
            stmt.setDouble(2, movie.getCoordinates().getX());
            stmt.setFloat(3, movie.getCoordinates().getY());
            stmt.setLong(4, movie.getOscarsCount());
            stmt.setFloat(5, movie.getBudget());
            if (movie.getTagline() != null) {
                stmt.setString(6, movie.getTagline());
            } else {
                stmt.setNull(6, Types.VARCHAR);
            }
            stmt.setString(7, movie.getGenre() != null ? movie.getGenre().name() : null);
            stmt.setInt(8, id);
            stmt.setString(9, ownerLogin);
            stmt.executeUpdate();
        }
    }

    public static boolean updateMovie(int id, Movie movie, String ownerLogin) {
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try {
                long operatorId = getOperatorIdForMovie(conn, id, ownerLogin);
                if (operatorId == -1) {
                    conn.rollback();
                    return false;
                }
                updateOperatorRecord(conn, movie.getOperator(), operatorId);
                updateMovieRecord(conn, movie, id, ownerLogin);
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                logger.error("Ошибка при обновлении фильма ID=" + id, e);
                return false;
            }
        } catch (SQLException e) {
            logger.error("Ошибка подключения к БД", e);
            return false;
        }
    }

    private static void deleteOperatorById(Connection conn, long operatorId) throws SQLException {
        String sql = "DELETE FROM operators WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, operatorId);
            stmt.executeUpdate();
        }
    }

    public static boolean removeMovie(int id, String ownerLogin) {
        String deleteMovieQuery = "DELETE FROM movies WHERE id = ? AND owner_login = ? RETURNING operator_id";
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement movieStmt = conn.prepareStatement(deleteMovieQuery)) {
                movieStmt.setInt(1, id);
                movieStmt.setString(2, ownerLogin);
                try (ResultSet rs = movieStmt.executeQuery()) {
                    if (rs.next()) {
                        long operatorId = rs.getLong("operator_id");
                        deleteOperatorById(conn, operatorId);
                        conn.commit();
                        return true;
                    } else {
                        conn.rollback();
                        return false;
                    }
                }
            } catch (SQLException e) {
                conn.rollback();
                logger.error("Ошибка при удалении фильма из БД (ID: " + id + ")", e);
                return false;
            }
        } catch (SQLException e) {
            logger.error("Ошибка подключения к БД при удалении", e);
            return false;
        }
    }

    public static List<Integer> clearUserMovies(String ownerLogin) {
        List<Integer> deletedIds = new ArrayList<>();
        String deleteMoviesQuery = "DELETE FROM movies WHERE owner_login = ? RETURNING id, operator_id";
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement movieStmt = conn.prepareStatement(deleteMoviesQuery)) {
                movieStmt.setString(1, ownerLogin);
                try (ResultSet rs = movieStmt.executeQuery()) {
                    while (rs.next()) {
                        deletedIds.add(rs.getInt("id"));
                        long operatorId = rs.getLong("operator_id");
                        deleteOperatorById(conn, operatorId);
                    }
                }
                conn.commit();
                return deletedIds;
            } catch (SQLException e) {
                conn.rollback();
                logger.error("Ошибка при массовом удалении фильмов пользователя: " + ownerLogin, e);
                return new ArrayList<>();
            }
        } catch (SQLException e) {
            logger.error("Ошибка подключения к БД при очистке", e);
            return new ArrayList<>();
        }
    }
}
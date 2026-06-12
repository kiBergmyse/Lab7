package server;

import common.collection.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.NavigableMap;
import java.util.TreeMap;

public class CollectionHandler {
    private static final String LOAD_QUERY = 
        "SELECT m.id, m.name, m.coordinate_x, m.coordinate_y, m.creation_date, m.oscars_count, m.budget, m.tagline, m.genre, m.owner_login, " +
        "o.name AS op_name, o.birthday, o.eye_color, o.hair_color, o.nationality " +
        "FROM movies m JOIN operators o ON m.operator_id = o.id";

    private NavigableMap<Integer, Movie> treeMap = Collections.synchronizedNavigableMap(new TreeMap<>());
    private List<String> history = Collections.synchronizedList(new ArrayList<>());
    private Date lastInitTime = new Date();

    public NavigableMap<Integer, Movie> getCollection() {
        return treeMap;
    }

    public void load() {
        treeMap.clear();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(LOAD_QUERY);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Movie movie = extractMovieFromResultSet(rs);
                treeMap.put((int) movie.getId(), movie);
            }
            System.out.println("Коллекция успешно загружена из БД! Элементов: " + treeMap.size());
        } catch (SQLException e) {
            System.err.println("Ошибка при загрузке коллекции из БД: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.err.println("Ошибка при разборе Enum: " + e.getMessage());
        }
    }

    private Person extractOperatorFromResultSet(ResultSet rs) throws SQLException {
        String eyeColorStr = rs.getString("eye_color");
        String hairColorStr = rs.getString("hair_color");
        String nationalityStr = rs.getString("nationality");

        return new Person(
            rs.getString("op_name"),
            rs.getDate("birthday") != null ? rs.getDate("birthday").toLocalDate() : null,
            (eyeColorStr != null) ? Color.valueOf(eyeColorStr) : null,
            (hairColorStr != null) ? Color.valueOf(hairColorStr) : null,
            (nationalityStr != null) ? Country.valueOf(nationalityStr) : null
        );
    }

    private Coordinates extractCoordinatesFromResultSet(ResultSet rs) throws SQLException {
        return new Coordinates(
            rs.getDouble("coordinate_x"),
            rs.getFloat("coordinate_y")
        );
    }

    private MovieGenre extractGenreFromResultSet(ResultSet rs) throws SQLException {
        String genreStr = rs.getString("genre");
        return (genreStr != null) ? MovieGenre.valueOf(genreStr) : null;
    }

    private Movie extractMovieFromResultSet(ResultSet rs) throws SQLException {
        Person operator = extractOperatorFromResultSet(rs);
        Coordinates coords = extractCoordinatesFromResultSet(rs);
        MovieGenre genre = extractGenreFromResultSet(rs);

        Movie movie = new Movie(
            rs.getLong("id"),
            rs.getString("name"),
            coords,
            rs.getTimestamp("creation_date").toLocalDateTime(),
            rs.getLong("oscars_count"),
            rs.getFloat("budget"),
            rs.getString("tagline"),
            genre,
            operator
        );
        movie.setOwnerLogin(rs.getString("owner_login"));
        return movie;
    }

    public boolean save() {
        return true;
    }

    public Date getLastInitTime() {
        return lastInitTime;
    }

    public List<String> getHistory() {
        return history;
    }

    public void addToHistory(String commandName) {
        synchronized (history) {
            if (history.size() >= 10) {
                history.remove(0);
            }
            history.add(commandName);
        }
    }
}
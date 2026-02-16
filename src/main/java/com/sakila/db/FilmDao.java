package com.sakila.db;

import com.sakila.model.Film;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FilmDao {

    public static List<Film> findAll() throws SQLException {
        List<Film> films = new ArrayList<>();
        String sql = "SELECT f.film_id, f.title, f.description, f.release_year, f.language_id, "
                + "l.name AS language, f.rental_duration, f.rental_rate, f.length, "
                + "f.replacement_cost, f.rating, f.special_features "
                + "FROM film f JOIN language l ON f.language_id = l.language_id "
                + "ORDER BY f.title";
        try (Connection c = Database.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                films.add(mapRow(rs));
            }
        }
        return films;
    }

    public static Film findById(int filmId) throws SQLException {
        String sql = "SELECT f.film_id, f.title, f.description, f.release_year, f.language_id, "
                + "l.name AS language, f.rental_duration, f.rental_rate, f.length, "
                + "f.replacement_cost, f.rating, f.special_features "
                + "FROM film f JOIN language l ON f.language_id = l.language_id "
                + "WHERE f.film_id = ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, filmId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Film film = mapRow(rs);
                    film.setActors(findActors(filmId));
                    film.setCategories(findCategories(filmId));
                    return film;
                }
            }
        }
        return null;
    }

    public static List<String> findActors(int filmId) throws SQLException {
        List<String> actors = new ArrayList<>();
        String sql = "SELECT CONCAT(a.first_name, ' ', a.last_name) AS name "
                + "FROM actor a JOIN film_actor fa ON a.actor_id = fa.actor_id "
                + "WHERE fa.film_id = ? ORDER BY a.last_name";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, filmId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    actors.add(rs.getString("name"));
                }
            }
        }
        return actors;
    }

    public static List<String> findCategories(int filmId) throws SQLException {
        List<String> categories = new ArrayList<>();
        String sql = "SELECT c.name FROM category c "
                + "JOIN film_category fc ON c.category_id = fc.category_id "
                + "WHERE fc.film_id = ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, filmId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    categories.add(rs.getString("name"));
                }
            }
        }
        return categories;
    }

    public static void insert(Film film) throws SQLException {
        String sql = "INSERT INTO film (title, description, release_year, language_id, "
                + "rental_duration, rental_rate, length, replacement_cost, rating, special_features) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            setFilmParams(ps, film);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    film.setFilmId(keys.getInt(1));
                }
            }
        }
    }

    public static void update(Film film) throws SQLException {
        String sql = "UPDATE film SET title=?, description=?, release_year=?, language_id=?, "
                + "rental_duration=?, rental_rate=?, length=?, replacement_cost=?, rating=?, "
                + "special_features=? WHERE film_id=?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            setFilmParams(ps, film);
            ps.setInt(11, film.getFilmId());
            ps.executeUpdate();
        }
    }

    public static void delete(int filmId) throws SQLException {
        String sql = "DELETE FROM film WHERE film_id = ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, filmId);
            ps.executeUpdate();
        }
    }

    public static List<String[]> getLanguages() throws SQLException {
        List<String[]> langs = new ArrayList<>();
        String sql = "SELECT language_id, name FROM language ORDER BY name";
        try (Connection c = Database.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                langs.add(new String[]{String.valueOf(rs.getInt("language_id")), rs.getString("name").trim()});
            }
        }
        return langs;
    }

    private static void setFilmParams(PreparedStatement ps, Film film) throws SQLException {
        ps.setString(1, film.getTitle());
        ps.setString(2, film.getDescription());
        ps.setInt(3, film.getReleaseYear());
        ps.setInt(4, film.getLanguageId());
        ps.setInt(5, film.getRentalDuration());
        ps.setBigDecimal(6, film.getRentalRate());
        ps.setInt(7, film.getLength());
        ps.setBigDecimal(8, film.getReplacementCost());
        ps.setString(9, film.getRating());
        ps.setString(10, film.getSpecialFeatures());
    }

    private static Film mapRow(ResultSet rs) throws SQLException {
        Film f = new Film();
        f.setFilmId(rs.getInt("film_id"));
        f.setTitle(rs.getString("title"));
        f.setDescription(rs.getString("description"));
        f.setReleaseYear(rs.getInt("release_year"));
        f.setLanguageId(rs.getInt("language_id"));
        f.setLanguage(rs.getString("language"));
        f.setRentalDuration(rs.getInt("rental_duration"));
        f.setRentalRate(rs.getBigDecimal("rental_rate"));
        f.setLength(rs.getInt("length"));
        f.setReplacementCost(rs.getBigDecimal("replacement_cost"));
        f.setRating(rs.getString("rating"));
        f.setSpecialFeatures(rs.getString("special_features"));
        return f;
    }
}

package com.sakila.db;

import com.sakila.model.DashboardStats;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DashboardDao {

    public static DashboardStats loadStats() throws SQLException {
        DashboardStats stats = new DashboardStats();
        stats.setTotalRevenue(queryScalarDecimal("SELECT SUM(amount) FROM payment"));
        stats.setTotalInventory(queryScalarInt("SELECT COUNT(*) FROM inventory"));
        stats.setOverdueRentalCount(queryScalarInt(
                "SELECT COUNT(*) FROM rental WHERE returned_date IS NULL AND rental_date < DATE_SUB(NOW(), INTERVAL 7 DAY)"));
        stats.setRevenueByCategory(loadRevenueByCategory());
        stats.setFilmsByRating(loadFilmsByRating());
        stats.setMostRentedFilms(loadMostRentedFilms());
        stats.setRevenueByStore(loadRevenueByStore());
        stats.setTopPayingCustomers(loadTopPayingCustomers());
        stats.setOverdueRentals(loadOverdueRentals());
        stats.setStockByStore(loadStockByStore());
        return stats;
    }

    private static BigDecimal queryScalarDecimal(String sql) throws SQLException {
        try (Connection c = Database.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                BigDecimal val = rs.getBigDecimal(1);
                return val != null ? val : BigDecimal.ZERO;
            }
        }
        return BigDecimal.ZERO;
    }

    private static int queryScalarInt(String sql) throws SQLException {
        try (Connection c = Database.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    private static Map<String, BigDecimal> loadRevenueByCategory() throws SQLException {
        Map<String, BigDecimal> map = new LinkedHashMap<>();
        String sql = "SELECT c.name, SUM(p.amount) AS total "
                + "FROM payment p "
                + "JOIN rental r ON p.rental_id = r.rental_id "
                + "JOIN inventory i ON r.inventory_id = i.inventory_id "
                + "JOIN film_category fc ON i.film_id = fc.film_id "
                + "JOIN category c ON fc.category_id = c.category_id "
                + "GROUP BY c.name ORDER BY total DESC";
        try (Connection c = Database.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                map.put(rs.getString("name"), rs.getBigDecimal("total"));
            }
        }
        return map;
    }

    private static Map<String, Integer> loadFilmsByRating() throws SQLException {
        Map<String, Integer> map = new LinkedHashMap<>();
        String sql = "SELECT rating, COUNT(*) AS cnt FROM film GROUP BY rating ORDER BY cnt DESC";
        try (Connection c = Database.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                map.put(rs.getString("rating"), rs.getInt("cnt"));
            }
        }
        return map;
    }

    private static Map<String, Integer> loadMostRentedFilms() throws SQLException {
        Map<String, Integer> map = new LinkedHashMap<>();
        String sql = "SELECT f.title, COUNT(*) AS cnt "
                + "FROM rental r "
                + "JOIN inventory i ON r.inventory_id = i.inventory_id "
                + "JOIN film f ON i.film_id = f.film_id "
                + "GROUP BY f.film_id, f.title ORDER BY cnt DESC LIMIT 10";
        try (Connection c = Database.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                map.put(rs.getString("title"), rs.getInt("cnt"));
            }
        }
        return map;
    }

    private static Map<String, BigDecimal> loadRevenueByStore() throws SQLException {
        Map<String, BigDecimal> map = new LinkedHashMap<>();
        String sql = "SELECT CONCAT('Store ', s.store_id, ' (', ci.name, ')') AS store_label, "
                + "SUM(p.amount) AS total "
                + "FROM payment p "
                + "JOIN staff st ON p.staff_id = st.staff_id "
                + "JOIN store s ON st.store_id = s.store_id "
                + "JOIN address a ON s.address_id = a.address_id "
                + "JOIN city ci ON a.city_id = ci.city_id "
                + "GROUP BY s.store_id, ci.city ORDER BY s.store_id";
        try (Connection c = Database.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                map.put(rs.getString("store_label"), rs.getBigDecimal("total"));
            }
        }
        return map;
    }

    private static List<String[]> loadTopPayingCustomers() throws SQLException {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT CONCAT(c.first_name, ' ', c.last_name) AS name, "
                + "c.email, SUM(p.amount) AS total "
                + "FROM customer c JOIN payment p ON c.customer_id = p.customer_id "
                + "GROUP BY c.customer_id, c.first_name, c.last_name, c.email "
                + "ORDER BY total DESC LIMIT 10";
        try (Connection c = Database.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new String[]{rs.getString("name"), rs.getString("email"),
                        rs.getBigDecimal("total").toPlainString()});
            }
        }
        return list;
    }

    private static List<String[]> loadOverdueRentals() throws SQLException {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT CONCAT(c.first_name, ' ', c.last_name) AS name, "
                + "f.title, r.rental_date "
                + "FROM rental r "
                + "JOIN customer c ON r.customer_id = c.customer_id "
                + "JOIN inventory i ON r.inventory_id = i.inventory_id "
                + "JOIN film f ON i.film_id = f.film_id "
                + "WHERE r.returned_date IS NULL AND r.rental_date < DATE_SUB(NOW(), INTERVAL 7 DAY) "
                + "ORDER BY r.rental_date LIMIT 20";
        try (Connection c = Database.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new String[]{rs.getString("name"), rs.getString("title"),
                        rs.getString("rental_date")});
            }
        }
        return list;
    }

    private static List<String[]> loadStockByStore() throws SQLException {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT CONCAT('Store ', s.store_id) AS store_label, "
                + "COUNT(i.inventory_id) AS total_stock, "
                + "COUNT(CASE WHEN r.rental_id IS NOT NULL AND r.return_date IS NULL THEN 1 END) AS rented_out "
                + "FROM store s "
                + "JOIN inventory i ON s.store_id = i.store_id "
                + "LEFT JOIN (SELECT inventory_id, rental_id, return_date FROM rental "
                + "  WHERE returned_date IS NULL) r ON i.inventory_id = r.inventory_id "
                + "GROUP BY s.store_id ORDER BY s.store_id";
        try (Connection c = Database.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                String store = rs.getString("store_label");
                int total = rs.getInt("total_stock");
                int rented = rs.getInt("rented_out");
                list.add(new String[]{store, String.valueOf(total), String.valueOf(rented),
                        String.valueOf(total - rented)});
            }
        }
        return list;
    }
}

package com.sakila.db;

import com.sakila.model.Customer;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerDao {

    public static List<Customer> findAll() throws SQLException {
        List<Customer> list = new ArrayList<>();
        String sql = "SELECT c.customer_id, c.store_id, c.first_name, c.last_name, c.email, "
                + "c.active, a.phone, a.address, a.district, a.postal_code, "
                + "ci.name as city_name, co.name as country_name "
                + "FROM customer c "
                + "JOIN address a ON c.address_id = a.address_id "
                + "JOIN city ci ON a.city_id = ci.city_id "
                + "JOIN country co ON ci.country_id = co.country_id "
                + "ORDER BY c.last_name, c.first_name";
        try (Connection conn = Database.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public static void insert(Customer cust) throws SQLException {
        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int countryId = findOrCreateCountry(conn, cust.getCountry());
                int cityId = findOrCreateCity(conn, cust.getCity(), countryId);
                int addressId = insertAddress(conn, cust, cityId);

                String sql = "INSERT INTO customer (store_id, first_name, last_name, email, address_id, active, created_date) "
                        + "VALUES (?, ?, ?, ?, ?, ?, NOW())";
                try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, cust.getStoreId());
                    ps.setString(2, cust.getFirstName());
                    ps.setString(3, cust.getLastName());
                    ps.setString(4, cust.getEmail());
                    ps.setInt(5, addressId);
                    ps.setBoolean(6, cust.isActive());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) cust.setCustomerId(keys.getInt(1));
                    }
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public static void delete(int customerId) throws SQLException {
        String sql = "DELETE FROM customer WHERE customer_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ps.executeUpdate();
        }
    }

    private static int findOrCreateCountry(Connection conn, String countryName) throws SQLException {
        String find = "SELECT country_id FROM country WHERE country = ?";
        try (PreparedStatement ps = conn.prepareStatement(find)) {
            ps.setString(1, countryName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        String ins = "INSERT INTO country (country, last_update) VALUES (?, NOW())";
        try (PreparedStatement ps = conn.prepareStatement(ins, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, countryName);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    private static int findOrCreateCity(Connection conn, String cityName, int countryId) throws SQLException {
        String find = "SELECT city_id FROM city WHERE name = ? AND country_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(find)) {
            ps.setString(1, cityName);
            ps.setInt(2, countryId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        String ins = "INSERT INTO city (name, country_id, last_update) VALUES (?, ?, NOW())";
        try (PreparedStatement ps = conn.prepareStatement(ins, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cityName);
            ps.setInt(2, countryId);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    private static int insertAddress(Connection conn, Customer cust, int cityId) throws SQLException {
        String sql = "INSERT INTO address (address, district, city_id, postal_code, phone, last_update) "
                + "VALUES (?, ?, ?, ?, ?, NOW())";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cust.getAddress());
            ps.setString(2, cust.getDistrict());
            ps.setInt(3, cityId);
            ps.setString(4, cust.getPostalCode());
            ps.setString(5, cust.getPhone());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    private static Customer mapRow(ResultSet rs) throws SQLException {
        Customer c = new Customer();
        c.setCustomerId(rs.getInt("customer_id"));
        c.setStoreId(rs.getInt("store_id"));
        c.setFirstName(rs.getString("first_name"));
        c.setLastName(rs.getString("last_name"));
        c.setEmail(rs.getString("email"));
        c.setActive(rs.getBoolean("active"));
        c.setPhone(rs.getString("phone"));
        c.setAddress(rs.getString("address"));
        c.setDistrict(rs.getString("district"));
        c.setPostalCode(rs.getString("postal_code"));
        c.setCity(rs.getString("city_name"));
        c.setCountry(rs.getString("country_name"));
        return c;
    }
}

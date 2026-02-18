package com.sakila.db;

import com.sakila.model.Staff;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StaffDao {

    public static List<Staff> findAll() throws SQLException {
        List<Staff> list = new ArrayList<>();
        String sql = "SELECT s.staff_id, s.first_name, s.last_name, s.email, s.store_id, "
                + "s.username, s.active, a.phone, a.address, a.district, a.postal_code, "
                + "ci.name as city, co.name as country "
                + "FROM staff s "
                + "JOIN address a ON s.address_id = a.address_id "
                + "JOIN city ci ON a.city_id = ci.city_id "
                + "JOIN country co ON ci.country_id = co.country_id "
                + "ORDER BY s.last_name, s.first_name";
        try (Connection conn = Database.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public static void insert(Staff staff) throws SQLException {
        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int countryId = findOrCreateCountry(conn, staff.getCountry());
                int cityId = findOrCreateCity(conn, staff.getCity(), countryId);
                int addressId = insertAddress(conn, staff, cityId);

                String sql = "INSERT INTO staff (first_name, last_name, email, store_id, "
                        + "address_id, username, password, active) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, staff.getFirstName());
                    ps.setString(2, staff.getLastName());
                    ps.setString(3, staff.getEmail());
                    ps.setInt(4, staff.getStoreId());
                    ps.setInt(5, addressId);
                    ps.setString(6, staff.getUsername());
                    ps.setString(7, staff.getPassword());
                    ps.setBoolean(8, staff.isActive());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) staff.setStaffId(keys.getInt(1));
                    }
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public static void delete(int staffId) throws SQLException {
        String sql = "DELETE FROM staff WHERE staff_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, staffId);
            ps.executeUpdate();
        }
    }

    private static int findOrCreateCountry(Connection conn, String countryName) throws SQLException {
        String find = "SELECT country_id FROM country WHERE name = ?";
        try (PreparedStatement ps = conn.prepareStatement(find)) {
            ps.setString(1, countryName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        String ins = "INSERT INTO country (name, last_update) VALUES (?, NOW())";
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
        String find = "SELECT city_id FROM city WHERE city = ? AND country_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(find)) {
            ps.setString(1, cityName);
            ps.setInt(2, countryId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        String ins = "INSERT INTO city (city, country_id, last_update) VALUES (?, ?, NOW())";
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

    private static int insertAddress(Connection conn, Staff staff, int cityId) throws SQLException {
        String sql = "INSERT INTO address (address, district, city_id, postal_code, phone, last_update) "
                + "VALUES (?, ?, ?, ?, ?, NOW())";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, staff.getAddress());
            ps.setString(2, staff.getDistrict());
            ps.setInt(3, cityId);
            ps.setString(4, staff.getPostalCode());
            ps.setString(5, staff.getPhone());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    private static Staff mapRow(ResultSet rs) throws SQLException {
        Staff s = new Staff();
        s.setStaffId(rs.getInt("staff_id"));
        s.setFirstName(rs.getString("first_name"));
        s.setLastName(rs.getString("last_name"));
        s.setEmail(rs.getString("email"));
        s.setStoreId(rs.getInt("store_id"));
        s.setUsername(rs.getString("username"));
        s.setActive(rs.getBoolean("active"));
        s.setPhone(rs.getString("phone"));
        s.setAddress(rs.getString("address"));
        s.setDistrict(rs.getString("district"));
        s.setPostalCode(rs.getString("postal_code"));
        s.setCity(rs.getString("city"));
        s.setCountry(rs.getString("country"));
        return s;
    }
}

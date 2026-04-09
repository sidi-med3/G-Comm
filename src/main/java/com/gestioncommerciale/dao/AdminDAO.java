package com.gestioncommerciale.dao;

import com.gestioncommerciale.models.Admin;
import java.sql.*;

public class AdminDAO {

    public Admin getByUsername(String username) {
        String sql = "SELECT * FROM admins WHERE username = ?";

        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToAdmin(rs);
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur getByUsername Admin : " + e.getMessage());
        }
        return null;
    }

    public Admin getById(int id) {
        String sql = "SELECT * FROM admins WHERE id = ?";

        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToAdmin(rs);
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur getById Admin : " + e.getMessage());
        }
        return null;
    }

    public boolean updatePassword(int id, String nouveauPassword) {
        String sql = "UPDATE admins SET password = ? WHERE id = ?";

        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nouveauPassword);
            stmt.setInt(2, id);
            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("❌ Erreur updatePassword Admin : " + e.getMessage());
            return false;
        }
    }

    public boolean updateUsername(int id, String nouveauUsername) {
        String sql = "UPDATE admins SET username = ? WHERE id = ?";

        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nouveauUsername);
            stmt.setInt(2, id);
            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("❌ Erreur updateUsername Admin : " + e.getMessage());
            return false;
        }
    }

    private Admin mapResultSetToAdmin(ResultSet rs) throws SQLException {
        Admin a = new Admin();
        a.setId(rs.getInt("id"));
        a.setUsername(rs.getString("username"));
        a.setPassword(rs.getString("password"));
        return a;
    }

}

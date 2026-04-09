package com.gestioncommerciale.dao;
import com.gestioncommerciale.models.Categorie;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategorieDAO {

    public boolean insert(Categorie categorie) {
        String sql = "INSERT INTO categories (nom) VALUES (?)";
        Connection conn = DatabaseConnection.getConnection();
        try(PreparedStatement stmt = conn.prepareStatement(sql)){
                stmt.setString(1, categorie.getNom());
                stmt.executeUpdate();
                return true;

        }
        catch (SQLException e) {
            System.err.println("❌ Erreur insert Categorie : " + e.getMessage());
            return false;  
        }
    
    }

    public List<Categorie> getAll() {
        List<Categorie> categories = new ArrayList<>();
        String sql = "SELECT * FROM categories ORDER BY nom";
        Connection conn = DatabaseConnection.getConnection();
        try (Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql)) {
                 while (rs.next()) {
                categories.add(mapResultSetToCategorie(rs));
            }
     }  catch (SQLException e) {
     System.err.println("❌ Erreur getAll Categorie : " + e.getMessage());
    }
        return categories;
    }

    public Categorie getById(int id) {
        String sql = "SELECT * FROM categories WHERE id = ?";
        Connection conn = DatabaseConnection.getConnection();
         try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToCategorie(rs);
            }
    } catch (SQLException e) {
            System.err.println("❌ Erreur getById Categorie : " + e.getMessage());
        }
        return null;
    }

    public Categorie getByNom(String nom) {
        String sql = "SELECT * FROM categories WHERE nom = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nom);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToCategorie(rs);
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur getByNom Categorie : " + e.getMessage());
        }
        return null;
    }

    public boolean update(Categorie categorie) {
        String sql = "UPDATE categories SET nom = ? WHERE id = ?";
      
      Connection conn = DatabaseConnection.getConnection();
      try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, categorie.getNom());
            stmt.setInt(2, categorie.getId());

            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("❌ Erreur update Categorie : " + e.getMessage());
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM categories WHERE id = ?";
        Connection conn = DatabaseConnection.getConnection();    
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("❌ Erreur delete Categorie : " + e.getMessage());
            return false;
        }
    }


    private Categorie mapResultSetToCategorie(ResultSet rs) throws SQLException {
        Categorie c = new Categorie();
        c.setId(rs.getInt("id"));
        c.setNom(rs.getString("nom"));
        return c;
    }
    
}

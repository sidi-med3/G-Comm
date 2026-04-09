package com.gestioncommerciale.dao;

import com.gestioncommerciale.models.Fournisseur;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FournisseurDAO {

    public boolean insert(Fournisseur fournisseur) {
        String sql = " INSERT INTO fournisseurs (code, nom, telephone, email, adresse, ville) VALUES (?, ?, ?, ?, ?, ?) ";

        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, fournisseur.getCode());
            stmt.setString(2, fournisseur.getNom());
            stmt.setString(3, fournisseur.getTelephone());
            stmt.setString(4, fournisseur.getEmail());
            stmt.setString(5, fournisseur.getAdresse());
            stmt.setString(6, fournisseur.getVille());

            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("❌ Erreur insert Fournisseur : " + e.getMessage());
            return false;
        }
    }

    public List<Fournisseur> getAll() {
        List<Fournisseur> fournisseurs = new ArrayList<>();
        String sql = "SELECT * FROM fournisseurs ORDER BY nom";

        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                fournisseurs.add(mapResultSetToFournisseur(rs));
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur getAll Fournisseur : " + e.getMessage());
        }
        return fournisseurs;
    }

    public Fournisseur getById(int id) {
        String sql = "SELECT * FROM fournisseurs WHERE id = ?";

        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToFournisseur(rs);
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur getById Fournisseur : " + e.getMessage());
        }
        return null;
    }

    // ===================== READ BY CODE =====================
    public Fournisseur getByCode(String code) {
        String sql = "SELECT * FROM fournisseurs WHERE code = ?";

        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, code);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToFournisseur(rs);
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur getByCode Fournisseur : " + e.getMessage());
        }
        return null;
    }

    public List<Fournisseur> search(String keyword) {
        List<Fournisseur> fournisseurs = new ArrayList<>();
        String sql = " SELECT * FROM fournisseurs WHERE nom LIKE ? OR code LIKE ?  OR telephone LIKE ? OR email LIKE ? ORDER BY nom ";

        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            String pattern = "%" + keyword + "%";
            stmt.setString(1, pattern);
            stmt.setString(2, pattern);
            stmt.setString(3, pattern);
            stmt.setString(4, pattern);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                fournisseurs.add(mapResultSetToFournisseur(rs));
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur search Fournisseur : " + e.getMessage());
        }
        return fournisseurs;
    }

    public boolean update(Fournisseur fournisseur) {
        String sql = " UPDATE fournisseurs SET code = ?, nom = ?, telephone = ?, email = ?, adresse = ?, ville = ? WHERE id = ?  ";

        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, fournisseur.getCode());
            stmt.setString(2, fournisseur.getNom());
            stmt.setString(3, fournisseur.getTelephone());
            stmt.setString(4, fournisseur.getEmail());
            stmt.setString(5, fournisseur.getAdresse());
            stmt.setString(6, fournisseur.getVille());
            stmt.setInt(7, fournisseur.getId());

            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("❌ Erreur update Fournisseur : " + e.getMessage());
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM fournisseurs WHERE id = ?";

        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("❌ Erreur delete Fournisseur : " + e.getMessage());
            return false;
        }
    }

    public Fournisseur getByEmail(String email) {
        String sql = "SELECT * FROM fournisseurs WHERE email = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToFournisseur(rs);
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur getByEmail Fournisseur : " + e.getMessage());
        }
        return null;
    }

    public Fournisseur getByTelephone(String telephone) {
        String sql = "SELECT * FROM fournisseurs WHERE telephone = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, telephone);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToFournisseur(rs);
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur getByTelephone Fournisseur : " + e.getMessage());
        }
        return null;
    }

    private Fournisseur mapResultSetToFournisseur(ResultSet rs) throws SQLException {
        Fournisseur f = new Fournisseur();
        f.setId(rs.getInt("id"));
        f.setCode(rs.getString("code"));
        f.setNom(rs.getString("nom"));
        f.setTelephone(rs.getString("telephone"));
        f.setEmail(rs.getString("email"));
        f.setAdresse(rs.getString("adresse"));
        f.setVille(rs.getString("ville"));
        f.setDateCreation(rs.getString("date_creation"));
        return f;
    }

}

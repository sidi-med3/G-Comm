package com.gestioncommerciale.dao;

import com.gestioncommerciale.models.LigneDevis;
import com.gestioncommerciale.models.Produit;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LigneDevisDAO {
    private ProduitDAO produitDAO = new ProduitDAO();

    public boolean insert(LigneDevis ligne) {
        String sql = " INSERT INTO lignes_devis (devis_id, produit_id, quantite, prix_unitaire, remise, total) VALUES (?, ?, ?, ?, ?, ?) ";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, ligne.getDevisId());
            stmt.setInt(2, ligne.getProduit().getId());
            stmt.setInt(3, ligne.getQuantite());
            stmt.setDouble(4, ligne.getPrixUnitaire());
            stmt.setDouble(5, ligne.getRemise());
            stmt.setDouble(6, ligne.getTotal());

            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("❌ Erreur insert LigneDevis : " + e.getMessage());
            return false;
        }
    }

     public boolean insertAll(List<LigneDevis> lignes) {
        for (LigneDevis ligne : lignes) {
            if (!insert(ligne)) return false;
        }
        return true;
    }

    public List<LigneDevis> getByDevisId(int devisId) {
        List<LigneDevis> lignes = new ArrayList<>();
        String sql = "SELECT * FROM lignes_devis WHERE devis_id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, devisId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                lignes.add(mapResultSetToLigne(rs));
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur getByDevisId : " + e.getMessage());
        }
        return lignes;
    }

    public boolean update(LigneDevis ligne) {
        String sql = "UPDATE lignes_devis SET produit_id = ?, quantite = ?, prix_unitaire = ?, remise = ?, total = ? WHERE id = ? ";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, ligne.getProduit().getId());
            stmt.setInt(2, ligne.getQuantite());
            stmt.setDouble(3, ligne.getPrixUnitaire());
            stmt.setDouble(4, ligne.getRemise());
            stmt.setDouble(5, ligne.getTotal());
            stmt.setInt(6, ligne.getId());

            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("❌ Erreur update LigneDevis : " + e.getMessage());
            return false;
        }
    }


    public boolean delete(int id) {
        String sql = "DELETE FROM lignes_devis WHERE id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("❌ Erreur delete LigneDevis : " + e.getMessage());
            return false;
        }
    }

    public boolean deleteByDevisId(int devisId) {
        String sql = "DELETE FROM lignes_devis WHERE devis_id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, devisId);
            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("❌ Erreur deleteByDevisId : " + e.getMessage());
            return false;
        }
    }

    private LigneDevis mapResultSetToLigne(ResultSet rs) throws SQLException {
        LigneDevis ligne = new LigneDevis();
        ligne.setId(rs.getInt("id"));
        ligne.setDevisId(rs.getInt("devis_id"));
        ligne.setQuantite(rs.getInt("quantite"));
        ligne.setPrixUnitaire(rs.getDouble("prix_unitaire"));
        ligne.setRemise(rs.getDouble("remise"));
        ligne.setTotal(rs.getDouble("total"));

        int produitId = rs.getInt("produit_id");
        Produit produit = produitDAO.getById(produitId);
        ligne.setProduit(produit);

        return ligne;
    }
}

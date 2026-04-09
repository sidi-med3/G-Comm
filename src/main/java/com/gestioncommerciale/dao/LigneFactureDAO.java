package com.gestioncommerciale.dao;

import com.gestioncommerciale.models.LigneFacture;
import com.gestioncommerciale.models.Produit;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LigneFactureDAO {

      private ProduitDAO produitDAO = new ProduitDAO();

      public boolean insert(LigneFacture ligne) {
        String sql = "   INSERT INTO lignes_facture (facture_id, produit_id, quantite, prix_unitaire, remise, total)  VALUES (?, ?, ?, ?, ?, ?)";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, ligne.getFactureId());
            stmt.setInt(2, ligne.getProduit().getId());
            stmt.setInt(3, ligne.getQuantite());
            stmt.setDouble(4, ligne.getPrixUnitaire());
            stmt.setDouble(5, ligne.getRemise());
            stmt.setDouble(6, ligne.getTotal());

            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("❌ Erreur insert LigneFacture : " + e.getMessage());
            return false;
        }
    }

    public boolean insertAll(List<LigneFacture> lignes) {
        for (LigneFacture ligne : lignes) {
            if (!insert(ligne)) return false;
        }
        return true;
    }

    public List<LigneFacture> getByFactureId(int factureId) {
        List<LigneFacture> lignes = new ArrayList<>();
        String sql = "SELECT * FROM lignes_facture WHERE facture_id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, factureId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                lignes.add(mapResultSetToLigne(rs));
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur getByFactureId : " + e.getMessage());
        }
        return lignes;
    }

    public boolean update(LigneFacture ligne) {
        String sql = " UPDATE lignes_facture SET produit_id = ?, quantite = ?, prix_unitaire = ?, remise = ?, total = ? ";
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
            System.err.println("❌ Erreur update LigneFacture : " + e.getMessage());
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM lignes_facture WHERE id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("❌ Erreur delete LigneFacture : " + e.getMessage());
            return false;
        }
    }

    public boolean deleteByFactureId(int factureId) {
        String sql = "DELETE FROM lignes_facture WHERE facture_id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, factureId);
            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("❌ Erreur deleteByFactureId : " + e.getMessage());
            return false;
        }
    }

    private LigneFacture mapResultSetToLigne(ResultSet rs) throws SQLException {
        LigneFacture ligne = new LigneFacture();
        ligne.setId(rs.getInt("id"));
        ligne.setFactureId(rs.getInt("facture_id"));
        ligne.setQuantite(rs.getInt("quantite"));
        ligne.setPrixUnitaire(rs.getDouble("prix_unitaire"));
        ligne.setRemise(rs.getDouble("remise"));
        ligne.setTotal(rs.getDouble("total"));

        // Charger le produit complet via son ID
        int produitId = rs.getInt("produit_id");
        Produit produit = produitDAO.getById(produitId);
        ligne.setProduit(produit);

        return ligne;
    }
    
}

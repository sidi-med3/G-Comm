package com.gestioncommerciale.dao;

import com.gestioncommerciale.models.LigneBonLivraison;
import com.gestioncommerciale.models.Produit;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class LigneBonLivraisonDAO {
    private ProduitDAO produitDAO = new ProduitDAO();

    public boolean insert(LigneBonLivraison ligne) {
        String sql = """
                INSERT INTO lignes_bon_livraison
                (bon_livraison_id, produit_id, quantite, total)
                VALUES (?, ?, ?, ?)
                """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, ligne.getBonLivraisonId());
            stmt.setInt(2, ligne.getProduit().getId());
            stmt.setInt(3, ligne.getQuantite());
            stmt.setDouble(4, ligne.getTotal());
            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("❌ Erreur insert LigneBonLivraison : " + e.getMessage());
            return false;
        }
    }

    public boolean insertAll(List<LigneBonLivraison> lignes) {
        for (LigneBonLivraison ligne : lignes) {
            if (!insert(ligne)) return false;
        }
        return true;
    }

    public List<LigneBonLivraison> getByBonLivraisonId(int bonLivraisonId) {
        List<LigneBonLivraison> lignes = new ArrayList<>();
        String sql = "SELECT * FROM lignes_bon_livraison WHERE bon_livraison_id = ?";
        
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, bonLivraisonId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                lignes.add(mapResultSetToLigne(rs));
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur getByBonLivraisonId : " + e.getMessage());
        }
        return lignes;
    }

    public boolean deleteByBonLivraisonId(int bonLivraisonId) {
        String sql = "DELETE FROM lignes_bon_livraison WHERE bon_livraison_id = ?";

        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, bonLivraisonId);
            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("❌ Erreur deleteByBonLivraisonId : " + e.getMessage());
            return false;
        }
    }

    private LigneBonLivraison mapResultSetToLigne(ResultSet rs) throws SQLException {
        LigneBonLivraison ligne = new LigneBonLivraison();
        ligne.setId(rs.getInt("id"));
        ligne.setBonLivraisonId(rs.getInt("bon_livraison_id"));
        ligne.setQuantite(rs.getInt("quantite"));
        ligne.setTotal(rs.getDouble("total"));

        int produitId = rs.getInt("produit_id");
        Produit produit = produitDAO.getById(produitId);
        ligne.setProduit(produit);

        return ligne;
    }


    
}

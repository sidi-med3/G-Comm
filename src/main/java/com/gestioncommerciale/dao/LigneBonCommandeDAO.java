package com.gestioncommerciale.dao;

import com.gestioncommerciale.models.LigneBonCommande;
import com.gestioncommerciale.models.Produit;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LigneBonCommandeDAO {
    private ProduitDAO produitDAO = new ProduitDAO();

    public boolean insert(LigneBonCommande ligne) {
        String sql = "INSERT INTO lignes_bon_commande (bon_commande_id, produit_id, quantite, prix_unitaire, total) VALUES (?, ?, ?, ?, ?)";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, ligne.getBonCommandeId());
            stmt.setInt(2, ligne.getProduit().getId());
            stmt.setInt(3, ligne.getQuantite());
            stmt.setDouble(4, ligne.getPrixUnitaire());
            stmt.setDouble(5, ligne.getTotal());

            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("❌ Erreur insert LigneBonCommande : " + e.getMessage());
            return false;
        }
    }

    public boolean insertAll(List<LigneBonCommande> lignes) {
        for (LigneBonCommande ligne : lignes) {
            if (!insert(ligne))
                return false;
        }
        return true;
    }

    public List<LigneBonCommande> getByBonCommandeId(int bonCommandeId) {
        List<LigneBonCommande> lignes = new ArrayList<>();
        String sql = "SELECT * FROM lignes_bon_commande WHERE bon_commande_id = ?";

        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, bonCommandeId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                lignes.add(mapResultSetToLigne(rs));
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur getByBonCommandeId : " + e.getMessage());
        }
        return lignes;
    }

    public boolean update(LigneBonCommande ligne) {
        String sql = " UPDATE lignes_bon_commande SET produit_id = ?, quantite = ?, prix_unitaire = ?, total = ? WHERE id = ? ";

        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, ligne.getProduit().getId());
            stmt.setInt(2, ligne.getQuantite());
            stmt.setDouble(3, ligne.getPrixUnitaire());
            stmt.setDouble(4, ligne.getTotal());
            stmt.setInt(5, ligne.getId());

            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("❌ Erreur update LigneBonCommande : " + e.getMessage());
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM lignes_bon_commande WHERE id = ?";

        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("❌ Erreur delete LigneBonCommande : " + e.getMessage());
            return false;
        }
    }

    public boolean deleteByBonCommandeId(int bonCommandeId) {
        String sql = "DELETE FROM lignes_bon_commande WHERE bon_commande_id = ?";

        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, bonCommandeId);
            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("❌ Erreur deleteByBonCommandeId : " + e.getMessage());
            return false;
        }
    }

    private LigneBonCommande mapResultSetToLigne(ResultSet rs) throws SQLException {
        LigneBonCommande ligne = new LigneBonCommande();
        ligne.setId(rs.getInt("id"));
        ligne.setBonCommandeId(rs.getInt("bon_commande_id"));
        ligne.setQuantite(rs.getInt("quantite"));
        ligne.setPrixUnitaire(rs.getDouble("prix_unitaire"));
        ligne.setTotal(rs.getDouble("total"));

        int produitId = rs.getInt("produit_id");
        Produit produit = produitDAO.getById(produitId);
        ligne.setProduit(produit);

        return ligne;
    }

}

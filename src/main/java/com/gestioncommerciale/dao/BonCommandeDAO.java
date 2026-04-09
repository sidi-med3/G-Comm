package com.gestioncommerciale.dao;

import com.gestioncommerciale.models.BonCommande;
import com.gestioncommerciale.models.Fournisseur;
import com.gestioncommerciale.models.LigneBonCommande;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BonCommandeDAO {
    private FournisseurDAO fournisseurDAO = new FournisseurDAO();
    private LigneBonCommandeDAO ligneBonCommandeDAO = new LigneBonCommandeDAO();

    public boolean insert(BonCommande bon) {
        String sql = " INSERT INTO bons_commande (numero, fournisseur_id, date_commande, date_livraison, statut, total_ht, tva, total_ttc, notes)  VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, bon.getNumero());
            stmt.setInt(2, bon.getFournisseur().getId());
            stmt.setString(3, bon.getDateCommande());
            stmt.setString(4, bon.getDateLivraison());
            stmt.setString(5, bon.getStatut());
            stmt.setDouble(6, bon.getTotalHT());
            stmt.setDouble(7, bon.getTva());
            stmt.setDouble(8, bon.getTotalTTC());
            stmt.setString(9, bon.getNotes());

            stmt.executeUpdate();

            ResultSet generatedKeys = stmt.getGeneratedKeys();
            if (generatedKeys.next()) {
                int bonId = generatedKeys.getInt(1);
                bon.setId(bonId);

                for (LigneBonCommande ligne : bon.getLignes()) {
                    ligne.setBonCommandeId(bonId);
                }

                return ligneBonCommandeDAO.insertAll(bon.getLignes());
            }

            return false;

        } catch (SQLException e) {
            System.err.println("❌ Erreur insert BonCommande : " + e.getMessage());
            return false;
        }
    }

    public List<BonCommande> getAll() {
        List<BonCommande> bons = new ArrayList<>();
        String sql = "SELECT * FROM bons_commande ORDER BY date_commande DESC";

        try (Connection conn = DatabaseConnection.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                bons.add(mapResultSetToBon(rs));
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur getAll BonCommande : " + e.getMessage());
        }
        return bons;
    }

    public BonCommande getById(int id) {
        String sql = "SELECT * FROM bons_commande WHERE id = ?";

        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToBon(rs);
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur getById BonCommande : " + e.getMessage());
        }
        return null;
    }

    public List<BonCommande> getByFournisseurId(int fournisseurId) {
        List<BonCommande> bons = new ArrayList<>();
        String sql = "SELECT * FROM bons_commande WHERE fournisseur_id = ? ORDER BY date_commande DESC";

        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, fournisseurId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                bons.add(mapResultSetToBon(rs));
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur getByFournisseurId BonCommande : " + e.getMessage());
        }
        return bons;
    }

    public List<BonCommande> getByStatut(String statut) {
        List<BonCommande> bons = new ArrayList<>();
        String sql = "SELECT * FROM bons_commande WHERE statut = ? ORDER BY date_commande DESC";

        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, statut);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                bons.add(mapResultSetToBon(rs));
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur getByStatut BonCommande : " + e.getMessage());
        }
        return bons;
    }

    public boolean update(BonCommande bon) {
        String sql = " UPDATE bons_commande SET numero = ?, fournisseur_id = ?, date_commande = ?, date_livraison = ?, statut = ?, total_ht = ?, tva = ?, total_ttc = ?, notes = ? WHERE id = ? ";

        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, bon.getNumero());
            stmt.setInt(2, bon.getFournisseur().getId());
            stmt.setString(3, bon.getDateCommande());
            stmt.setString(4, bon.getDateLivraison());
            stmt.setString(5, bon.getStatut());
            stmt.setDouble(6, bon.getTotalHT());
            stmt.setDouble(7, bon.getTva());
            stmt.setDouble(8, bon.getTotalTTC());
            stmt.setString(9, bon.getNotes());
            stmt.setInt(10, bon.getId());

            stmt.executeUpdate();

            ligneBonCommandeDAO.deleteByBonCommandeId(bon.getId());

            for (LigneBonCommande ligne : bon.getLignes()) {
                ligne.setBonCommandeId(bon.getId());
            }

            return ligneBonCommandeDAO.insertAll(bon.getLignes());

        } catch (SQLException e) {
            System.err.println("❌ Erreur update BonCommande : " + e.getMessage());
            return false;
        }
    }

    public boolean updateStatut(int bonId, String nouveauStatut) {
        String sql = "UPDATE bons_commande SET statut = ? WHERE id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nouveauStatut);
            stmt.setInt(2, bonId);
            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("❌ Erreur updateStatut BonCommande : " + e.getMessage());
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM bons_commande WHERE id = ?";

        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("❌ Erreur delete BonCommande : " + e.getMessage());
            return false;
        }
    }

    private BonCommande mapResultSetToBon(ResultSet rs) throws SQLException {
        BonCommande b = new BonCommande();
        b.setId(rs.getInt("id"));
        b.setNumero(rs.getString("numero"));
        b.setDateCommande(rs.getString("date_commande"));
        b.setDateLivraison(rs.getString("date_livraison"));
        b.setStatut(rs.getString("statut"));
        b.setTotalHT(rs.getDouble("total_ht"));
        b.setTva(rs.getDouble("tva"));
        b.setTotalTTC(rs.getDouble("total_ttc"));
        b.setNotes(rs.getString("notes"));

        int fournisseurId = rs.getInt("fournisseur_id");
        Fournisseur fournisseur = fournisseurDAO.getById(fournisseurId);
        b.setFournisseur(fournisseur);

        List<LigneBonCommande> lignes = ligneBonCommandeDAO.getByBonCommandeId(b.getId());
        b.setLignes(lignes);

        return b;
    }

}

package com.gestioncommerciale.dao;

import com.gestioncommerciale.models.BonLivraison;
import com.gestioncommerciale.models.Client;
import com.gestioncommerciale.models.Facture;
import com.gestioncommerciale.models.LigneBonLivraison;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class BonLivraisonDAO {

    private ClientDAO clientDAO = new ClientDAO();
    private FactureDAO factureDAO = new FactureDAO();
    private LigneBonLivraisonDAO ligneBonLivraisonDAO = new LigneBonLivraisonDAO();

    public boolean insert(BonLivraison bon) {
        String sql = """
                INSERT INTO bons_livraison
                (numero, facture_id, client_id, date_livraison,
                 adresse_livraison, statut, notes)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, bon.getNumero());
            stmt.setInt(2, bon.getFacture().getId());
            stmt.setInt(3, bon.getClient().getId());
            stmt.setString(4, bon.getDateLivraison());
            stmt.setString(5, bon.getAdressLivraison());
            stmt.setString(6, bon.getStatus());
            stmt.setString(7, bon.getNotes());

            stmt.executeUpdate();

            ResultSet generatedKeys = stmt.getGeneratedKeys();
            if (generatedKeys.next()) {
                int bonId = generatedKeys.getInt(1);
                bon.setId(bonId);

                for (LigneBonLivraison ligne : bon.getLignes()) {
                    ligne.setBonLivraisonId(bonId);
                }

                return ligneBonLivraisonDAO.insertAll(bon.getLignes());
            }
            return false;

        } catch (SQLException e) {
            System.err.println("❌ Erreur insert BonLivraison : " + e.getMessage());
            return false;
        }
    }

    public List<BonLivraison> getAll() {
        List<BonLivraison> bons = new ArrayList<>();
        String sql = "SELECT * FROM bons_livraison ORDER BY date_livraison DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                bons.add(mapResultSetToBon(rs));
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur getAll BonLivraison : " + e.getMessage());
        }
        return bons;
    }

    public BonLivraison getById(int id) {
        String sql = "SELECT * FROM bons_livraison WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return mapResultSetToBon(rs);

        } catch (SQLException e) {
            System.err.println("❌ Erreur getById BonLivraison : " + e.getMessage());
        }
        return null;
    }

    public List<BonLivraison> getByClientId(int clientId) {
        List<BonLivraison> bons = new ArrayList<>();
        String sql = "SELECT * FROM bons_livraison WHERE client_id = ? ORDER BY date_livraison DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, clientId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) bons.add(mapResultSetToBon(rs));

        } catch (SQLException e) {
            System.err.println("❌ Erreur getByClientId BonLivraison : " + e.getMessage());
        }
        return bons;
    }

    public BonLivraison getByFactureId(int factureId) {
        String sql = "SELECT * FROM bons_livraison WHERE facture_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, factureId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return mapResultSetToBon(rs);

        } catch (SQLException e) {
            System.err.println("❌ Erreur getByFactureId BonLivraison : " + e.getMessage());
        }
        return null;
    }
    public List<BonLivraison> getByStatut(String statut) {
        List<BonLivraison> bons = new ArrayList<>();
        String sql = "SELECT * FROM bons_livraison WHERE statut = ? ORDER BY date_livraison DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, statut);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) bons.add(mapResultSetToBon(rs));

        } catch (SQLException e) {
            System.err.println("❌ Erreur getByStatut BonLivraison : " + e.getMessage());
        }
        return bons;
    }
    public boolean updateStatut(int bonId, String nouveauStatut) {
        String sql = "UPDATE bons_livraison SET statut = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nouveauStatut);
            stmt.setInt(2, bonId);
            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("❌ Erreur updateStatut BonLivraison : " + e.getMessage());
            return false;
        }
    }

    public boolean update(BonLivraison bon) {
        String sql = """
                UPDATE bons_livraison SET
                adresse_livraison = ?, date_livraison = ?, notes = ?
                WHERE id = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, bon.getAdressLivraison());
            stmt.setString(2, bon.getDateLivraison());
            stmt.setString(3, bon.getNotes());
            stmt.setInt(4, bon.getId());

            stmt.executeUpdate();

            ligneBonLivraisonDAO.deleteByBonLivraisonId(bon.getId());
            for (LigneBonLivraison ligne : bon.getLignes()) {
                ligne.setBonLivraisonId(bon.getId());
            }
            return ligneBonLivraisonDAO.insertAll(bon.getLignes());

        } catch (SQLException e) {
            System.err.println("❌ Erreur update BonLivraison : " + e.getMessage());
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM bons_livraison WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("❌ Erreur delete BonLivraison : " + e.getMessage());
            return false;
        }
    }

    private BonLivraison mapResultSetToBon(ResultSet rs) throws SQLException {
        BonLivraison b = new BonLivraison();
        b.setId(rs.getInt("id"));
        b.setNumero(rs.getString("numero"));
        b.setDateLivraison(rs.getString("date_livraison"));
        b.setAdressLivraison(rs.getString("adresse_livraison"));
        b.setStatus(rs.getString("statut"));
        b.setNotes(rs.getString("notes"));

        // Charger le client
        int clientId = rs.getInt("client_id");
        Client client = clientDAO.getById(clientId);
        b.setClient(client);

        // Charger la facture
        int factureId = rs.getInt("facture_id");
        Facture facture = factureDAO.getById(factureId);
        b.setFacture(facture);

        // Charger les lignes
        List<LigneBonLivraison> lignes =
                ligneBonLivraisonDAO.getByBonLivraisonId(b.getId());
        b.setLignes(lignes);

        return b;
    }




    
    
}

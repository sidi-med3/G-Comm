package com.gestioncommerciale.dao;

import com.gestioncommerciale.models.Facture;
import com.gestioncommerciale.models.Client;
import com.gestioncommerciale.models.LigneFacture;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FactureDAO {
    private ClientDAO clientDAO = new ClientDAO();
    private LigneFactureDAO ligneFactureDAO = new LigneFactureDAO();

     public boolean insert(Facture facture) {
        String sql = " INSERT INTO factures (numero, client_id, date_facture, date_echeance, statut, total_ht, tva, total_ttc, notes) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);){
                stmt.setString(1, facture.getNumero());
                stmt.setInt(2, facture.getClient().getId());
                stmt.setString(3, facture.getDateFacture());
                stmt.setString(4, facture.getDateEcheance());
                stmt.setString(5, facture.getStatut());
                stmt.setDouble(6, facture.getTotalHT());
                stmt.setDouble(7, facture.getTva());
                stmt.setDouble(8, facture.getTotalTTC());
                stmt.setString(9, facture.getNotes());
                stmt.executeUpdate();

                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                int factureId = generatedKeys.getInt(1);
                facture.setId(factureId);

                // Mettre à jour le factureId dans chaque ligne
                for (LigneFacture ligne : facture.getLignes()) {
                    ligne.setFactureId(factureId);
                }

                // Insérer les lignes
                return ligneFactureDAO.insertAll(facture.getLignes());
            }
          return false;
            
        } catch (SQLException e) {
             System.err.println("❌ Erreur insert Facture : " + e.getMessage());
            return false;
        }

     }

     public List<Facture> getAll() {
        List<Facture> factures = new ArrayList<>();
        String sql = "SELECT * FROM factures ORDER BY date_facture DESC";
        Connection conn = DatabaseConnection.getConnection();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                factures.add(mapResultSetToFacture(rs));
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur getAll Facture : " + e.getMessage());
        }
        return factures;
    }

    public Facture getById(int id) {
        String sql = "SELECT * FROM factures WHERE id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToFacture(rs);
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur getById Facture : " + e.getMessage());
        }
        return null;
    }

    public List<Facture> getByClientId(int clientId) {
        List<Facture> factures = new ArrayList<>();
        String sql = "SELECT * FROM factures WHERE client_id = ? ORDER BY date_facture DESC";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, clientId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                factures.add(mapResultSetToFacture(rs));
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur getByClientId Facture : " + e.getMessage());
        }
        return factures;
    }

    public List<Facture> getByStatut(String statut) {
        List<Facture> factures = new ArrayList<>();
        String sql = "SELECT * FROM factures WHERE statut = ? ORDER BY date_facture DESC";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, statut);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                factures.add(mapResultSetToFacture(rs));
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur getByStatut Facture : " + e.getMessage());
        }
        return factures;
    }

    public Facture getByNumero(String numero) {
        String sql = "SELECT * FROM factures WHERE numero = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, numero);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToFacture(rs);
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur getByNumero Facture : " + e.getMessage());
        }
        return null;
    }


    public boolean update(Facture facture) {
        String sql = " UPDATE factures SET numero = ?, client_id = ?, date_facture = ?, date_echeance = ?, statut = ?, total_ht = ?, tva = ?, total_ttc = ?, notes = ? WHERE id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, facture.getNumero());
            stmt.setInt(2, facture.getClient().getId());
            stmt.setString(3, facture.getDateFacture());
            stmt.setString(4, facture.getDateEcheance());
            stmt.setString(5, facture.getStatut());
            stmt.setDouble(6, facture.getTotalHT());
            stmt.setDouble(7, facture.getTva());
            stmt.setDouble(8, facture.getTotalTTC());
            stmt.setString(9, facture.getNotes());
            stmt.setInt(10, facture.getId());

            stmt.executeUpdate();

            // Supprimer les anciennes lignes et réinsérer les nouvelles
            ligneFactureDAO.deleteByFactureId(facture.getId());

            for (LigneFacture ligne : facture.getLignes()) {
                ligne.setFactureId(facture.getId());
            }

            return ligneFactureDAO.insertAll(facture.getLignes());

        } catch (SQLException e) {
            System.err.println("❌ Erreur update Facture : " + e.getMessage());
            return false;
        }
    }

    public boolean updateStatut(int factureId, String nouveauStatut) {
        String sql = "UPDATE factures SET statut = ? WHERE id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nouveauStatut);
            stmt.setInt(2, factureId);
            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("❌ Erreur updateStatut Facture : " + e.getMessage());
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM factures WHERE id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("❌ Erreur delete Facture : " + e.getMessage());
            return false;
        }
    }

    private Facture mapResultSetToFacture(ResultSet rs) throws SQLException {
        Facture f = new Facture();
        f.setId(rs.getInt("id"));
        f.setNumero(rs.getString("numero"));
        f.setDateFacture(rs.getString("date_facture"));
        f.setDateEcheance(rs.getString("date_echeance"));
        f.setStatut(rs.getString("statut"));
        f.setTotalHT(rs.getDouble("total_ht"));
        f.setTva(rs.getDouble("tva"));
        f.setTotalTTC(rs.getDouble("total_ttc"));
        f.setNotes(rs.getString("notes"));

        // Charger le client complet
        int clientId = rs.getInt("client_id");
        Client client = clientDAO.getById(clientId);
        f.setClient(client);

        // Charger les lignes de la facture
        List<LigneFacture> lignes = ligneFactureDAO.getByFactureId(f.getId());
        f.setLignes(lignes);

        return f;
    }
}

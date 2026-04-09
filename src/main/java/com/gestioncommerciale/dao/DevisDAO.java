package com.gestioncommerciale.dao;

import com.gestioncommerciale.models.Devis;
import com.gestioncommerciale.models.Facture;
import com.gestioncommerciale.models.Client;
import com.gestioncommerciale.models.LigneDevis;
import com.gestioncommerciale.models.LigneFacture;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class DevisDAO {
    private ClientDAO clientDAO = new ClientDAO();
    private LigneDevisDAO ligneDevisDAO = new LigneDevisDAO();

    public boolean insert(Devis devis) {
        String sql = " INSERT INTO devis (numero, client_id, date_devis, date_validite, statut, total_ht, tva, total_ttc, notes) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
                
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, devis.getNumero());
            stmt.setInt(2, devis.getClient().getId());
            stmt.setString(3, devis.getDateDevis());
            stmt.setString(4, devis.getDateValidite());
            stmt.setString(5, devis.getStatut());
            stmt.setDouble(6, devis.getTotalHT());
            stmt.setDouble(7, devis.getTva());
            stmt.setDouble(8, devis.getTotalTTC());
            stmt.setString(9, devis.getNotes());

            stmt.executeUpdate();

            ResultSet generatedKeys = stmt.getGeneratedKeys();
            if (generatedKeys.next()) {
                int devisId = generatedKeys.getInt(1);
                devis.setId(devisId);

                for (LigneDevis ligne : devis.getLignes()) {
                    ligne.setDevisId(devisId);
                }

                return ligneDevisDAO.insertAll(devis.getLignes());
            }

            return false;

        } catch (SQLException e) {
            System.err.println("❌ Erreur insert Devis : " + e.getMessage());
            return false;
        }
    }

    public List<Devis> getAll() {
        List<Devis> devisList = new ArrayList<>();
        String sql = "SELECT * FROM devis ORDER BY date_devis DESC";
        Connection conn = DatabaseConnection.getConnection();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                devisList.add(mapResultSetToDevis(rs));
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur getAll Devis : " + e.getMessage());
        }
        return devisList;
    }

   
    public Devis getById(int id) {
        String sql = "SELECT * FROM devis WHERE id = ?";
        Connection conn = DatabaseConnection.getConnection();     
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToDevis(rs);
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur getById Devis : " + e.getMessage());
        }
        return null;
    }

    public List<Devis> getByClientId(int clientId) {
        List<Devis> devisList = new ArrayList<>();
        String sql = "SELECT * FROM devis WHERE client_id = ? ORDER BY date_devis DESC";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, clientId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                devisList.add(mapResultSetToDevis(rs));
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur getByClientId Devis : " + e.getMessage());
        }
        return devisList;
    }

    public List<Devis> getByStatut(String statut) {
        List<Devis> devisList = new ArrayList<>();
        String sql = "SELECT * FROM devis WHERE statut = ? ORDER BY date_devis DESC";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, statut);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                devisList.add(mapResultSetToDevis(rs));
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur getByStatut Devis : " + e.getMessage());
        }
        return devisList;
    }

    public boolean update(Devis devis) {
        String sql = " UPDATE devis SET  numero = ?, client_id = ?, date_devis = ?, date_validite = ?, statut = ?, total_ht = ?, tva = ?, total_ttc = ?, notes = ? WHERE id = ? " ;
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, devis.getNumero());
            stmt.setInt(2, devis.getClient().getId());
            stmt.setString(3, devis.getDateDevis());
            stmt.setString(4, devis.getDateValidite());
            stmt.setString(5, devis.getStatut());
            stmt.setDouble(6, devis.getTotalHT());
            stmt.setDouble(7, devis.getTva());
            stmt.setDouble(8, devis.getTotalTTC());
            stmt.setString(9, devis.getNotes());
            stmt.setInt(10, devis.getId());

            stmt.executeUpdate();

            ligneDevisDAO.deleteByDevisId(devis.getId());

            for (LigneDevis ligne : devis.getLignes()) {
                ligne.setDevisId(devis.getId());
            }

            return ligneDevisDAO.insertAll(devis.getLignes());

        } catch (SQLException e) {
            System.err.println("❌ Erreur update Devis : " + e.getMessage());
            return false;
        }
    }


    public boolean updateStatut(int devisId, String nouveauStatut) {
        String sql = "UPDATE devis SET statut = ? WHERE id = ?";

            Connection conn = DatabaseConnection.getConnection();
             try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nouveauStatut);
            stmt.setInt(2, devisId);
            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("❌ Erreur updateStatut Devis : " + e.getMessage());
            return false;
        }
    }


    public Facture convertirEnFacture(Devis devis) {
        Facture facture = new Facture();
        facture.setClient(devis.getClient());
        facture.setTotalHT(devis.getTotalHT());
        facture.setTva(devis.getTva());
        facture.setTotalTTC(devis.getTotalTTC());
        facture.setNotes(devis.getNotes());
        facture.setStatut("Non payée");

        List<LigneFacture> lignesFacture = new ArrayList<>();
        for (LigneDevis ld : devis.getLignes()) {
            LigneFacture lf = new LigneFacture();
            lf.setProduit(ld.getProduit());
            lf.setQuantite(ld.getQuantite());
            lf.setPrixUnitaire(ld.getPrixUnitaire());
            lf.setRemise(ld.getRemise());
            lf.setTotal(ld.getTotal());
            lignesFacture.add(lf);
        }

        facture.setLignes(lignesFacture);
        return facture;
    }


    public boolean delete(int id) {
        String sql = "DELETE FROM devis WHERE id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("❌ Erreur delete Devis : " + e.getMessage());
            return false;
        }
    }

    private Devis mapResultSetToDevis(ResultSet rs) throws SQLException {
        Devis d = new Devis();
        d.setId(rs.getInt("id"));
        d.setNumero(rs.getString("numero"));
        d.setDateDevis(rs.getString("date_devis"));
        d.setDateValidite(rs.getString("date_validite"));
        d.setStatut(rs.getString("statut"));
        d.setTotalHT(rs.getDouble("total_ht"));
        d.setTva(rs.getDouble("tva"));
        d.setTotalTTC(rs.getDouble("total_ttc"));
        d.setNotes(rs.getString("notes"));

        int clientId = rs.getInt("client_id");
        Client client = clientDAO.getById(clientId);
        d.setClient(client);

        List<LigneDevis> lignes = ligneDevisDAO.getByDevisId(d.getId());
        d.setLignes(lignes);

        return d;
    }
}

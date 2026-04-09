package com.gestioncommerciale.dao;

import com.gestioncommerciale.models.Client;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class ClientDAO {

     public boolean insert(Client client) {
        String sql = " INSERT INTO clients (code, nom, telephone, email, adresse, ville, solde) VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection connection = DatabaseConnection.getConnection();
        try(PreparedStatement stmt = connection.prepareStatement(sql)){

                stmt.setString(1, client.getCode());
                stmt.setString(2, client.getNom());
                stmt.setString(3, client.getTelephone());
                stmt.setString(4, client.getEmail());
                stmt.setString(5, client.getAdresse());
                stmt.setString(6, client.getVille());
                stmt.setDouble(7, client.getSolde());

                stmt.executeUpdate();
                return true;
            } catch (SQLException e) {
                 System.err.println("❌ Erreur insert Client : " + e.getMessage());
                  return false;
            }

     }

     public List<Client> getAll() {
        List<Client> clients = new ArrayList<>();
        String sql = "SELECT * FROM clients ORDER BY nom";
        Connection conn = DatabaseConnection.getConnection();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                clients.add(mapResultSetToClient(rs));
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur getAll Client : " + e.getMessage());
        }
        return clients;
    }

    public Client getById(int id) {
        String sql = "SELECT * FROM clients WHERE id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToClient(rs);
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur getById Client : " + e.getMessage());
        }
        return null;
    }

     public Client getByCode(String code) {
        String sql = "SELECT * FROM clients WHERE code = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, code);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToClient(rs);
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur getByCode Client : " + e.getMessage());
        }
        return null;
    }

    public List<Client> search(String keyword) {
        List<Client> clients = new ArrayList<>();
        String sql = " SELECT * FROM clients WHERE nom LIKE ? OR code LIKE ? OR telephone LIKE ? OR email LIKE ? ORDER BY nom ";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            String pattern = "%" + keyword + "%";
            stmt.setString(1, pattern);
            stmt.setString(2, pattern);
            stmt.setString(3, pattern);
            stmt.setString(4, pattern);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                clients.add(mapResultSetToClient(rs));
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur search Client : " + e.getMessage());
        }
        return clients;
    }

    public boolean update(Client client) {
        String sql = " UPDATE clients SET code = ?, nom = ?, telephone = ?,  email = ?, adresse = ?, ville = ?, solde = ? WHERE id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, client.getCode());
            stmt.setString(2, client.getNom());
            stmt.setString(3, client.getTelephone());
            stmt.setString(4, client.getEmail());
            stmt.setString(5, client.getAdresse());
            stmt.setString(6, client.getVille());
            stmt.setDouble(7, client.getSolde());
            stmt.setInt(8, client.getId());

            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("❌ Erreur update Client : " + e.getMessage());
            return false;
        }
    }

    public boolean updateSolde(int clientId, double nouveauSolde) {
        String sql = "UPDATE clients SET solde = ? WHERE id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDouble(1, nouveauSolde);
            stmt.setInt(2, clientId);
            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("❌ Erreur updateSolde Client : " + e.getMessage());
            return false;
        }
    }

     public boolean delete(int id) {
        String sql = "DELETE FROM clients WHERE id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("❌ Erreur delete Client : " + e.getMessage());
            return false;
        }
    }

    public Client getByEmail(String email) {
        String sql = "SELECT * FROM clients WHERE email = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToClient(rs);
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur getByEmail Client : " + e.getMessage());
        }
        return null;
    }

    public Client getByTelephone(String telephone) {
        String sql = "SELECT * FROM clients WHERE telephone = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, telephone);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToClient(rs);
            }
        } catch (SQLException e) {
            System.err.println("❌ Erreur getByTelephone Client : " + e.getMessage());
        }
        return null;
    }


    private Client mapResultSetToClient(ResultSet rs) throws SQLException {
        Client c = new Client();
        c.setId(rs.getInt("id"));
        c.setCode(rs.getString("code"));
        c.setNom(rs.getString("nom"));
        c.setTelephone(rs.getString("telephone"));
        c.setEmail(rs.getString("email"));
        c.setAdresse(rs.getString("adresse"));
        c.setVille(rs.getString("ville"));
        c.setSolde(rs.getDouble("solde"));
        c.setDateCreation(rs.getString("date_creation"));
        return c;
    }
    
}

package com.gestioncommerciale.dao;

import com.gestioncommerciale.models.Produit;
import com.gestioncommerciale.models.Categorie;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProduitDAO {
    private CategorieDAO categorieDAO = new CategorieDAO();

    public boolean insert(Produit produit) {
        String sql = " INSERT INTO produits (reference, nom, description, prix_achat, prix_vente, stock, seuil_alerte, categorie_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
                Connection conn = DatabaseConnection.getConnection();
                try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.setString(1, produit.getReference());
                    stmt.setString(2, produit.getNom());
                    stmt.setString(3, produit.getDescription());
                    stmt.setDouble(4, produit.getPrixAchat());
                    stmt.setDouble(5, produit.getPrixVente());
                    stmt.setInt(6, produit.getStock());
                    stmt.setInt(7, produit.getSeuilAlerte());

                    if (produit.getCategorie() != null) {
                        stmt.setInt(8, produit.getCategorie().getId());
                    } else {
                        stmt.setNull(8, Types.INTEGER);
                    }
                     stmt.executeUpdate();
                     return true;


             } catch (SQLException e) {
                System.err.println("❌ Erreur insert Produit : " + e.getMessage());
                 return false;
             }
    }

     public List<Produit> getAll() {
        List<Produit> produits = new ArrayList<>();
        String sql = "SELECT * FROM produits ORDER BY nom";
         Connection conn = DatabaseConnection.getConnection();
             try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
             while (rs.next()) {
                Produit p = mapResultSetToProduit(rs);
                produits.add(p);
            }
             } catch (SQLException e) {
                System.err.println("❌ Erreur getAll Produit : " + e.getMessage());
          }
          return produits;
     
     }


     public Produit getById(int id) {
        String sql = "SELECT * FROM produits WHERE id = ?";

        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToProduit(rs);
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur getById Produit : " + e.getMessage());
        }
        return null;
    }

    public Produit getByReference(String reference) {
        String sql = "SELECT * FROM produits WHERE reference = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, reference);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToProduit(rs);
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur getByReference Produit : " + e.getMessage());
        }
        return null;
    }

    public List<Produit> getStockFaible(int seuil) {
        List<Produit> produits = new ArrayList<>();
        String sql = "SELECT * FROM produits WHERE stock <= ? ORDER BY stock";
      
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, seuil);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                produits.add(mapResultSetToProduit(rs));
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur getStockFaible Produit : " + e.getMessage());
        }
        return produits;
    }


     public List<Produit> getByCategorie(int categorieId) {
         List<Produit> produits = new ArrayList<>();
        String sql = "SELECT * FROM produits WHERE categorie_id = ? ORDER BY nom";
        Connection conn = DatabaseConnection.getConnection();
        try(PreparedStatement stmt = conn.prepareStatement(sql)) {
                 stmt.setInt(1, categorieId);
                 ResultSet rs = stmt.executeQuery();
                 while (rs.next()) {
                   produits.add(mapResultSetToProduit(rs));
                 }
            } catch (SQLException e) {
                System.err.println("❌ Erreur getByCategorie Produit : " + e.getMessage());
            }
            return produits;

     }

         public List<Produit> getProduitsEnAlerte() {
            List<Produit> produits = new ArrayList<>();
            String sql = "SELECT * FROM produits WHERE stock <= seuil_alerte ORDER BY stock";
            Connection conn = DatabaseConnection.getConnection();
            try(PreparedStatement stmt = conn.prepareStatement(sql)) {
                   ResultSet rs = stmt.executeQuery();
                   while (rs.next()) {
                       produits.add(mapResultSetToProduit(rs));
                   }
               } catch (SQLException e) {
                System.err.println("❌ Erreur getProduitsEnAlerte : " + e.getMessage());
               }
               return produits;

         }
         
         public int countByCategorie(int categorieId) {
            String sql = "SELECT COUNT(*) FROM produits WHERE categorie_id = ?";

            Connection conn = DatabaseConnection.getConnection();
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setInt(1, categorieId);
                ResultSet rs = stmt.executeQuery();

                if (rs.next()) {
                    return rs.getInt(1);
                }

            } catch (SQLException e) {
                System.err.println("❌ Erreur countByCategorie Produit : " + e.getMessage());
            }
            return 0;
        }

          public boolean update(Produit produit) {
            String sql = " UPDATE produits SET reference = ?, nom = ?, description = ?, prix_achat = ?, prix_vente = ?, stock = ?, seuil_alerte = ?, categorie_id = ? WHERE id = ? ";
            Connection conn = DatabaseConnection.getConnection();
            try(PreparedStatement stmt = conn.prepareStatement(sql)) {
                     stmt.setString(1, produit.getReference());
                    stmt.setString(2, produit.getNom());
                    stmt.setString(3, produit.getDescription());
                    stmt.setDouble(4, produit.getPrixAchat());
                    stmt.setDouble(5, produit.getPrixVente());
                    stmt.setInt(6, produit.getStock());
                    stmt.setInt(7, produit.getSeuilAlerte());

                     if (produit.getCategorie() != null) {
                            stmt.setInt(8, produit.getCategorie().getId());
                       } else {
                            stmt.setNull(8, Types.INTEGER);
                        }
                    stmt.setInt(9, produit.getId());
                    stmt.executeUpdate();
                    return true;
                } catch (SQLException e) {
                    System.err.println("❌ Erreur update Produit : " + e.getMessage());
                    return false;
                }


          }

          public boolean updateStock(int produitId, int nouvelleQuantite) {
            String sql = "UPDATE produits SET stock = ? WHERE id = ?";
            Connection conn = DatabaseConnection.getConnection();
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, nouvelleQuantite);
                stmt.setInt(2, produitId);
                stmt.executeUpdate();
                return true;

             } catch (SQLException e) {
                 System.err.println("❌ Erreur updateStock : " + e.getMessage());
                  return false;
             }

          }

           public boolean delete(int id) {
            String sql = "DELETE FROM produits WHERE id = ?";
            Connection conn = DatabaseConnection.getConnection();
             try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, id);
                stmt.executeUpdate();
                return true;
             } catch (SQLException e) {
                System.err.println("❌ Erreur delete Produit : " + e.getMessage());
                return false;
             }
           }


            private Produit mapResultSetToProduit(ResultSet rs) throws SQLException {
                Produit p = new Produit();
                p.setId(rs.getInt("id"));
                p.setReference(rs.getString("reference"));
                p.setNom(rs.getString("nom"));
                p.setDescription(rs.getString("description"));
                p.setPrixAchat(rs.getDouble("prix_achat"));
                p.setPrixVente(rs.getDouble("prix_vente"));
                p.setStock(rs.getInt("stock"));
                p.setSeuilAlerte(rs.getInt("seuil_alerte"));
                p.setDateCreation(rs.getString("date_creation"));

                int categorieId = rs.getInt("categorie_id");
                if(!rs.wasNull()){
                    Categorie categorie = categorieDAO.getById(categorieId);
                    p.setCategorie(categorie);
                }
                return p;
            }
}

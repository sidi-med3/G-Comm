package com.gestioncommerciale.dao;

import java.sql.Connection;
import java.sql.Statement;

public class DatabaseInitializer {
    public static void initialize() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(" CREATE TABLE IF NOT EXISTS admins ( " + 
            "id  INTEGER PRIMARY KEY AUTOINCREMENT," +
            "username TEXT NOT NULL UNIQUE, "+
            "password TEXT NOT NULL) ");
        
            stmt.execute("INSERT OR IGNORE INTO admins (username, password) "+
            "VALUES ('admin', 'admin123')"
             );

             // Création des tables
             // Catégories
             stmt.execute("CREATE TABLE IF NOT EXISTS categories ( "+
                 "id   INTEGER PRIMARY KEY AUTOINCREMENT, "+
                 "nom  TEXT NOT NULL UNIQUE ) "
             );
             stmt.execute(
                "CREATE TABLE IF NOT EXISTS produits ( " +
                "id   INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "reference TEXT NOT NULL UNIQUE, " +
                "nom TEXT NOT NULL, " +
                "description TEXT, " +
                "prix_achat REAL DEFAULT 0, " +
                "prix_vente REAL DEFAULT 0, " +
                "stock  INTEGER DEFAULT 0, " +
                "seuil_alerte INTEGER DEFAULT 0, " +
                "date_creation TEXT DEFAULT CURRENT_TIMESTAMP, " +
                "categorie_id INTEGER DEFAULT NULL " +
                ")"
             );

             // Clients
             stmt.execute(
                "CREATE TABLE IF NOT EXISTS clients ( "+
                "id  INTEGER PRIMARY KEY AUTOINCREMENT," +
                "code          TEXT NOT NULL UNIQUE,"+
                "nom           TEXT NOT NULL,"+
                "telephone     TEXT NOT NULL,"+
                "email         TEXT ,"+
                "adresse       TEXT,"+
                "ville         TEXT,"+
                "solde         REAL DEFAULT 0,"+
                "date_creation TEXT DEFAULT (datetime('now')))"


             );

             // Fournisseurs
             stmt.execute(
                "CREATE TABLE IF NOT EXISTS fournisseurs ( "+
                "id  INTEGER PRIMARY KEY AUTOINCREMENT,"+
                "code          TEXT NOT NULL UNIQUE,"+
                "nom           TEXT NOT NULL,"+
                "telephone     TEXT NOT NULL,"+
                "email         TEXT ,"+
                "adresse       TEXT,"+
                "ville         TEXT,"+
                "date_creation TEXT DEFAULT (datetime('now')))"


             );

             // Factures
             stmt.execute(
                "CREATE TABLE IF NOT EXISTS factures ( "+
                "id  INTEGER PRIMARY KEY AUTOINCREMENT,"+
                "numero         TEXT NOT NULL UNIQUE,"+
                "client_id      INTEGER NOT NULL,"+
                "date_facture   TEXT DEFAULT (datetime('now')),"+
                "date_echeance  TEXT,"+
                "statut         TEXT DEFAULT 'Non payée',"+
                "total_ht       REAL DEFAULT 0,"+
                "tva            REAL DEFAULT 0,"+
                "total_ttc      REAL DEFAULT 0,"+
                "notes          TEXT," +
                "FOREIGN KEY (client_id) REFERENCES clients(id))"


             );

             // Lignes facture
             stmt.execute(
                "CREATE TABLE IF NOT EXISTS lignes_facture ( "+
                "id  INTEGER PRIMARY KEY AUTOINCREMENT,"+
                "facture_id     INTEGER NOT NULL,"+
                "produit_id     INTEGER NOT NULL,"+
                "quantite       INTEGER DEFAULT 1,"+
                "prix_unitaire  REAL DEFAULT 0,"+
                "remise         REAL DEFAULT 0,"+
                "total          REAL DEFAULT 0,"+
                "FOREIGN KEY (facture_id) REFERENCES factures(id) ON DELETE CASCADE,"+
                "FOREIGN KEY (produit_id) REFERENCES produits(id))"
             );

             // Devis
             stmt.execute(
                "CREATE TABLE IF NOT EXISTS devis ( "+
                "id  INTEGER PRIMARY KEY AUTOINCREMENT,"+
                "numero         TEXT NOT NULL UNIQUE,"+
                "client_id      INTEGER NOT NULL,"+
                "date_devis     TEXT DEFAULT (datetime('now')),"+
                "date_validite  TEXT,"+
                "statut         TEXT DEFAULT 'En attente',"+
                "total_ht       REAL DEFAULT 0,"+
                "tva            REAL DEFAULT 0,"+
                "total_ttc      REAL DEFAULT 0,"+
                "notes          TEXT," +
                "FOREIGN KEY (client_id) REFERENCES clients(id))"


             );
             stmt.execute(
                "CREATE TABLE IF NOT EXISTS lignes_devis ( "+
                "id  INTEGER PRIMARY KEY AUTOINCREMENT,"+
                "devis_id       INTEGER NOT NULL,"+
                "produit_id     INTEGER NOT NULL,"+
                "quantite       INTEGER DEFAULT 1,"+
                "prix_unitaire  REAL DEFAULT 0,"+
                "remise         REAL DEFAULT 0,"+
                "total          REAL DEFAULT 0,"+
                "FOREIGN KEY (devis_id) REFERENCES devis(id) ON DELETE CASCADE,"+
                "FOREIGN KEY (produit_id) REFERENCES produits(id))"
             );

             // Bons de commande
             stmt.execute(
                "CREATE TABLE IF NOT EXISTS bons_commande ( "+
                "id  INTEGER PRIMARY KEY AUTOINCREMENT,"+
                "numero         TEXT NOT NULL UNIQUE,"+
                "fournisseur_id INTEGER NOT NULL,"+
                "date_commande  TEXT DEFAULT (datetime('now')),"+
                "date_livraison TEXT,"+
                "statut         TEXT DEFAULT 'En attente',"+
                "total_ht       REAL DEFAULT 0,"+
                "tva            REAL DEFAULT 0,"+
                "total_ttc      REAL DEFAULT 0,"+
                "notes          TEXT," +
                "FOREIGN KEY (fournisseur_id) REFERENCES fournisseurs(id))"


             );
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS lignes_bon_commande ( "+
                "id  INTEGER PRIMARY KEY AUTOINCREMENT,"+
                "bon_commande_id       INTEGER NOT NULL,"+
                "produit_id     INTEGER NOT NULL,"+
                "quantite       INTEGER DEFAULT 1,"+
                "prix_unitaire  REAL DEFAULT 0,"+
                "total          REAL DEFAULT 0,"+
                "FOREIGN KEY (bon_commande_id) REFERENCES bons_commande(id) ON DELETE CASCADE,"+
                "FOREIGN KEY (produit_id) REFERENCES produits(id))"
            );


            stmt.execute("""
               CREATE TABLE IF NOT EXISTS bons_livraison (
                  id                INTEGER PRIMARY KEY AUTOINCREMENT,
                  numero            TEXT NOT NULL UNIQUE,
                  facture_id        INTEGER NOT NULL,
                  client_id         INTEGER NOT NULL,
                  date_livraison    TEXT DEFAULT (datetime('now')),
                  adresse_livraison TEXT,
                  statut            TEXT DEFAULT 'En cours',
                  notes             TEXT,
                  FOREIGN KEY (facture_id) REFERENCES factures(id),
                  FOREIGN KEY (client_id)  REFERENCES clients(id)
               )
            """);

           
            stmt.execute("""
               CREATE TABLE IF NOT EXISTS lignes_bon_livraison (
                  id                INTEGER PRIMARY KEY AUTOINCREMENT,
                  bon_livraison_id  INTEGER NOT NULL,
                  produit_id        INTEGER NOT NULL,
                  quantite          INTEGER DEFAULT 1,
                  total             REAL DEFAULT 0,
                  FOREIGN KEY (bon_livraison_id) REFERENCES bons_livraison(id) ON DELETE CASCADE,
                  FOREIGN KEY (produit_id)       REFERENCES produits(id)
               )
             """);
             
             
              } catch (Exception e) {
            System.err.println("❌ Erreur : " + e.getMessage());
        }
    }
}

package com.gestioncommerciale.services;

import com.gestioncommerciale.dao.ProduitDAO;
import com.gestioncommerciale.dao.CategorieDAO;
import com.gestioncommerciale.models.Produit;
import java.util.List;

public class ProduitService {
    private ProduitDAO produitDAO = new ProduitDAO();
    private CategorieDAO categorieDAO = new CategorieDAO();

    private static final int SEUIL_STOCK_FAIBLE = 5;

    public boolean ajouter(Produit produit) {
        String erreur = valider(produit);
        if (erreur != null) {
            System.err.println("❌ " + erreur);
            return false;
        }
       if (produitDAO.getByReference(produit.getReference()) != null) {
            System.err.println("❌ Un produit avec cette référence existe déjà.");
            return false;
        }

        return produitDAO.insert(produit);
    }

    public boolean modifier(Produit produit) {
        String erreur = valider(produit);
        if (erreur != null) {
            System.err.println("❌ " + erreur);
            return false;
        }

        // Vérifier unicité de la référence (sauf pour lui-même)
        Produit existant = produitDAO.getByReference(produit.getReference());
        if (existant != null && existant.getId() != produit.getId()) {
            System.err.println("❌ Un autre produit avec cette référence existe déjà.");
            return false;
        }

        return produitDAO.update(produit);
    }

    public boolean supprimer(int id) {
        Produit produit = produitDAO.getById(id);
        if (produit == null) {
            System.err.println("❌ Produit introuvable.");
            return false;
        }
        return produitDAO.delete(id);
    }

    public List<Produit> listerTous() {
        return produitDAO.getAll();
    }

    public List<Produit> listerParCategorie(int categorieId) {
        return produitDAO.getByCategorie(categorieId);
    }

    public Produit trouverParId(int id) {
        return produitDAO.getById(id);
    }

    public Produit trouverParReference(String reference) {
        return produitDAO.getByReference(reference);
    }

     public boolean diminuerStock(int produitId, int quantite) {
        Produit produit = produitDAO.getById(produitId);
        if (produit == null) {
            System.err.println("❌ Produit introuvable.");
            return false;
        }

        if (produit.getStock() < quantite) {
            System.err.println("❌ Stock insuffisant pour : "
                    + produit.getNom()
                    + " (disponible : " + produit.getStock()
                    + ", demandé : " + quantite + ")");
            return false;
        }

        int nouveauStock = produit.getStock() - quantite;
        boolean ok = produitDAO.updateStock(produitId, nouveauStock);

        if (ok && nouveauStock <= SEUIL_STOCK_FAIBLE) {
            System.out.println("⚠️ Alerte stock faible : "
                    + produit.getNom()
                    + " (stock restant : " + nouveauStock + ")");
        }

        return ok;
    }

    public boolean augmenterStock(int produitId, int quantite) {
        Produit produit = produitDAO.getById(produitId);
        if (produit == null) {
            System.err.println("❌ Produit introuvable.");
            return false;
        }

        int nouveauStock = produit.getStock() + quantite;
        return produitDAO.updateStock(produitId, nouveauStock);
    }

     public boolean retournerStock(int produitId, int quantite) {
        return augmenterStock(produitId, quantite);
    }

    public List<Produit> getProduitsStockFaible() {
        return produitDAO.getStockFaible(SEUIL_STOCK_FAIBLE);
    }
    
    public boolean estDisponible(int produitId, int quantiteRequise) {
        Produit produit = produitDAO.getById(produitId);
        if (produit == null) return false;
        return produit.getStock() >= quantiteRequise;
    }

    public double calculerPrixTTC(double prixHT, double tauxTva) {
        return prixHT * (1 + tauxTva / 100);
    }

    public double calculerValeurStock(Produit produit) {
        return produit.getPrixAchat() * produit.getStock();
    }

    public double calculerValeurTotaleStock() {
        List<Produit> produits = produitDAO.getAll();
        double total = 0;
        for (Produit p : produits) {
            total += calculerValeurStock(p);
        }
        return total;
    }

    
    private String valider(Produit produit) {
        if (produit.getNom() == null || produit.getNom().isBlank()) {
            return "Le nom du produit est obligatoire.";
        }
        if (produit.getReference() == null || produit.getReference().isBlank()) {
            return "La référence du produit est obligatoire.";
        }
        if (produit.getPrixVente() < 0) {
            return "Le prix de vente ne peut pas être négatif.";
        }
        if (produit.getPrixAchat() < 0) {
            return "Le prix d'achat ne peut pas être négatif.";
        }
        if (produit.getStock() < 0) {
            return "Le stock ne peut pas être négatif.";
        }
        if (produit.getCategorie() == null) {
            return "La catégorie est obligatoire.";
        }
        return null;
    }

}

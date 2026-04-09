package com.gestioncommerciale.services;

import com.gestioncommerciale.dao.CategorieDAO;
import com.gestioncommerciale.dao.ProduitDAO;
import com.gestioncommerciale.models.Categorie;
import java.util.List;

public class CategorieService {
    
    private CategorieDAO categorieDAO = new CategorieDAO();
    private ProduitDAO produitDAO = new ProduitDAO();

    public boolean ajouter(Categorie categorie) {
        // Validation
        String erreur = valider(categorie);
        if (erreur != null) {
            System.err.println("❌ " + erreur);
            return false;
        }

        // Vérifier unicité du nom
        if (categorieDAO.getByNom(categorie.getNom()) != null) {
            System.err.println("❌ Une catégorie avec ce nom existe déjà.");
            return false;
        }

        return categorieDAO.insert(categorie);
    }

    public boolean modifier(Categorie categorie) {
        // Validation
        String erreur = valider(categorie);
        if (erreur != null) {
            System.err.println("❌ " + erreur);
            return false;
        }

        // Vérifier unicité du nom (sauf pour elle-même)
        Categorie existante = categorieDAO.getByNom(categorie.getNom());
        if (existante != null && existante.getId() != categorie.getId()) {
            System.err.println("❌ Une autre catégorie avec ce nom existe déjà.");
            return false;
        }

        return categorieDAO.update(categorie);
    }
   

    public boolean supprimer(int id) {
        // Vérifier si des produits utilisent cette catégorie
        int nbProduits = produitDAO.countByCategorie(id);
        if (nbProduits > 0) {
            System.err.println("❌ Impossible de supprimer : " + nbProduits
                    + " produit(s) utilisent cette catégorie.");
            return false;
        }

        return categorieDAO.delete(id);
    }

    public List<Categorie> listerToutes() {
        return categorieDAO.getAll();
    }

     public Categorie trouverParId(int id) {
        return categorieDAO.getById(id);
    }

    public Categorie trouverParNom(String nom) {
        return categorieDAO.getByNom(nom);
    }

    private String valider(Categorie categorie) {
        if (categorie.getNom() == null || categorie.getNom().isBlank()) {
            return "Le nom de la catégorie est obligatoire.";
        }
        if (categorie.getNom().length() > 100) {
            return "Le nom ne peut pas dépasser 100 caractères.";
        }
        return null;
    }

}

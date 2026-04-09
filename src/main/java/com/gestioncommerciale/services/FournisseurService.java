package com.gestioncommerciale.services;

import java.util.List;

import com.gestioncommerciale.dao.BonCommandeDAO;
import com.gestioncommerciale.dao.FournisseurDAO;
import com.gestioncommerciale.models.BonCommande;
import com.gestioncommerciale.models.Fournisseur;

public class FournisseurService {
    private FournisseurDAO fournisseurDAO = new FournisseurDAO();
    private BonCommandeDAO bonCommandeDAO = new BonCommandeDAO();
    
    public boolean ajouter(Fournisseur fournisseur) {
        String erreur = valider(fournisseur);
        if (erreur != null) {
            System.err.println("❌ " + erreur);
            return false;
        }

        // Vérifier unicité de l'email
        if (fournisseur.getEmail() != null && !fournisseur.getEmail().isBlank()) {
            if (fournisseurDAO.getByEmail(fournisseur.getEmail()) != null) {
                System.err.println("❌ Un fournisseur avec cet email existe déjà.");
                return false;
            }
        }

        // Vérifier unicité du numéro de téléphone
        if (fournisseur.getTelephone() != null && !fournisseur.getTelephone().isBlank()) {
            if (fournisseurDAO.getByTelephone(fournisseur.getTelephone()) != null) {
                System.err.println("❌ Un fournisseur avec ce numéro de téléphone existe déjà.");
                return false;
            }
        }


        return fournisseurDAO.insert(fournisseur);
    }

    public boolean modifier(Fournisseur fournisseur) {
        String erreur = valider(fournisseur);
        if (erreur != null) {
            System.err.println("❌ " + erreur);
            return false;
        }

        // Vérifier unicité de l'email (sauf pour lui-même)
        if (fournisseur.getEmail() != null && !fournisseur.getEmail().isBlank()) {
            Fournisseur existant = fournisseurDAO.getByEmail(fournisseur.getEmail());
            if (existant != null && existant.getId() != fournisseur.getId()) {
                System.err.println("❌ Un autre fournisseur avec cet email existe déjà.");
                return false;
            }
        }
        if (fournisseur.getTelephone() != null && !fournisseur.getTelephone().isBlank()) {
            Fournisseur existant = fournisseurDAO.getByTelephone(fournisseur.getTelephone());
            if (existant != null && existant.getId() != fournisseur.getId()) {
                System.err.println("❌ Un autre fournisseur avec ce numéro de téléphone existe déjà.");
                return false;
            }
        }

        

        return fournisseurDAO.update(fournisseur);
    }

    public boolean supprimer(int id) {
        // Vérifier si le fournisseur a des bons de commande
        List<BonCommande> bons = bonCommandeDAO.getByFournisseurId(id);
        if (!bons.isEmpty()) {
            System.err.println("❌ Impossible de supprimer : ce fournisseur possède "
                    + bons.size() + " bon(s) de commande.");
            return false;
        }

        return fournisseurDAO.delete(id);
    }

    public List<Fournisseur> listerTous() {
        return fournisseurDAO.getAll();
    }

    public Fournisseur trouverParId(int id) {
        return fournisseurDAO.getById(id);
    }

    public Fournisseur trouverParEmail(String email) {
        return fournisseurDAO.getByEmail(email);
    }

    public List<Fournisseur> rechercher(String motCle) {
        return fournisseurDAO.search(motCle);
    }

     public List<BonCommande> getHistoriqueBonsCommande(int fournisseurId) {
        return bonCommandeDAO.getByFournisseurId(fournisseurId);
    }
    public double calculerTotalAchats(int fournisseurId) {
        List<BonCommande> bons = bonCommandeDAO.getByFournisseurId(fournisseurId);
        double total = 0;
        for (BonCommande b : bons) {
            total += b.getTotalTTC();
        }
        return total;
    }

    public List<BonCommande> getBonsEnAttente(int fournisseurId) {
        List<BonCommande> bons = bonCommandeDAO.getByFournisseurId(fournisseurId);
        return bons.stream()
                .filter(b -> "En attente".equals(b.getStatut()))
                .toList();
    }

    private String valider(Fournisseur fournisseur) {
        if (fournisseur.getNom() == null || fournisseur.getNom().isBlank()) {
            return "Le nom du fournisseur est obligatoire.";
        }
        if (fournisseur.getNom().length() > 100) {
            return "Le nom ne peut pas dépasser 100 caractères.";
        }
        if (fournisseur.getEmail() != null && !fournisseur.getEmail().isBlank()) {
            if (!fournisseur.getEmail().matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
                return "L'adresse email n'est pas valide.";
            }
        }
        if (fournisseur.getTelephone() != null && !fournisseur.getTelephone().isBlank()) {
            if (!fournisseur.getTelephone().matches("^[+0-9\\s\\-]{6,20}$")) {
                return "Le numéro de téléphone n'est pas valide.";
            }
        }
        return null;
    }

}

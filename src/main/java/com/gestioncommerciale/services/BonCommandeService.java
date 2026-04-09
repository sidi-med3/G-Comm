package com.gestioncommerciale.services;

import com.gestioncommerciale.dao.BonCommandeDAO;
import com.gestioncommerciale.dao.FournisseurDAO;
import com.gestioncommerciale.models.BonCommande;
import com.gestioncommerciale.models.LigneBonCommande;
import java.time.LocalDate;
import java.util.List;

public class BonCommandeService {
    private BonCommandeDAO bonCommandeDAO = new BonCommandeDAO();
    private FournisseurDAO fournisseurDAO = new FournisseurDAO();
    private ProduitService produitService = new ProduitService();

    private static final double TVA_DEFAULT = 20.0;

    public boolean creer(BonCommande bon) {
        // Validation
        String erreur = valider(bon);
        if (erreur != null) {
            System.err.println("❌ " + erreur);
            return false;
        }

        // Générer le numéro automatiquement si absent
        if (bon.getNumero() == null || bon.getNumero().isBlank()) {
            bon.setNumero(genererNumero());
        }

        // Définir la date du jour si absente
        if (bon.getDateCommande() == null || bon.getDateCommande().isBlank()) {
            bon.setDateCommande(LocalDate.now().toString());
        }

        // Statut par défaut
        if (bon.getStatut() == null || bon.getStatut().isBlank()) {
            bon.setStatut("En attente");
        }

        // Calculer les totaux
        calculerTotaux(bon);

        return bonCommandeDAO.insert(bon);
    }

    public boolean modifier(BonCommande bon) {
        // Validation
        String erreur = valider(bon);
        if (erreur != null) {
            System.err.println("❌ " + erreur);
            return false;
        }

        // Vérifier que le bon existe
        BonCommande existant = bonCommandeDAO.getById(bon.getId());
        if (existant == null) {
            System.err.println("❌ Bon de commande introuvable.");
            return false;
        }

        // Un bon reçu ou annulé ne peut plus être modifié
        if ("Reçu".equals(existant.getStatut())
                || "Annulé".equals(existant.getStatut())) {
            System.err.println("❌ Un bon " + existant.getStatut()
                    + " ne peut plus être modifié.");
            return false;
        }

        // Recalculer les totaux
        calculerTotaux(bon);

        return bonCommandeDAO.update(bon);
    }

    public boolean supprimer(int id) {
        BonCommande bon = bonCommandeDAO.getById(id);
        if (bon == null) {
            System.err.println("❌ Bon de commande introuvable.");
            return false;
        }

        // Un bon reçu ne peut pas être supprimé
        if ("Reçu".equals(bon.getStatut())) {
            System.err.println("❌ Un bon de commande reçu ne peut pas être supprimé.");
            return false;
        }

        return bonCommandeDAO.delete(id);
    }

    public boolean receptionner(int bonId) {
        BonCommande bon = bonCommandeDAO.getById(bonId);
        if (bon == null) {
            System.err.println("❌ Bon de commande introuvable.");
            return false;
        }

        // Vérifier que le bon est en attente
        if (!"En attente".equals(bon.getStatut())) {
            System.err.println("❌ Seul un bon en attente peut être réceptionné.");
            return false;
        }

        // Augmenter le stock pour chaque ligne
        for (LigneBonCommande ligne : bon.getLignes()) {
            boolean ok = produitService.augmenterStock(
                ligne.getProduit().getId(),
                ligne.getQuantite()
            );
            if (!ok) {
                System.err.println("❌ Erreur lors de la mise à jour du stock pour : "
                        + ligne.getProduit().getNom());
                return false;
            }
        }

        // Marquer comme reçu
        return bonCommandeDAO.updateStatut(bonId, "Reçu");
    }

    public boolean annuler(int bonId) {
        BonCommande bon = bonCommandeDAO.getById(bonId);
        if (bon == null) {
            System.err.println("❌ Bon de commande introuvable.");
            return false;
        }

        if ("Reçu".equals(bon.getStatut())) {
            System.err.println("❌ Un bon déjà reçu ne peut pas être annulé.");
            return false;
        }

        if ("Annulé".equals(bon.getStatut())) {
            System.err.println("⚠️ Ce bon est déjà annulé.");
            return false;
        }

        return bonCommandeDAO.updateStatut(bonId, "Annulé");
    }

    public List<BonCommande> listerTous() {
        return bonCommandeDAO.getAll();
    }

    public BonCommande trouverParId(int id) {
        return bonCommandeDAO.getById(id);
    }

    public List<BonCommande> listerParFournisseur(int fournisseurId) {
        return bonCommandeDAO.getByFournisseurId(fournisseurId);
    }

    public List<BonCommande> listerParStatut(String statut) {
        return bonCommandeDAO.getByStatut(statut);
    }

    public List<BonCommande> listerEnAttente() {
        return bonCommandeDAO.getByStatut("En attente");
    }

    public void calculerTotaux(BonCommande bon) {
        double totalHT = 0;

        for (LigneBonCommande ligne : bon.getLignes()) {
            // Pas de remise sur les bons de commande
            double totalLigne = ligne.getQuantite() * ligne.getPrixUnitaire();
            ligne.setTotal(totalLigne);
            totalHT += totalLigne;
        }

        double tva = totalHT * (TVA_DEFAULT / 100);
        double totalTTC = totalHT + tva;

        bon.setTotalHT(Math.round(totalHT * 100.0) / 100.0);
        bon.setTva(Math.round(tva * 100.0) / 100.0);
        bon.setTotalTTC(Math.round(totalTTC * 100.0) / 100.0);
    }

    public double calculerTotalEnAttente() {
        List<BonCommande> bons = bonCommandeDAO.getByStatut("En attente");
        double total = 0;
        for (BonCommande b : bons) {
            total += b.getTotalTTC();
        }
        return total;
    }

    public String genererNumero() {
        int annee = LocalDate.now().getYear();
        List<BonCommande> bons = bonCommandeDAO.getAll();

        long count = bons.stream()
                .filter(b -> b.getNumero() != null
                        && b.getNumero().startsWith("BC-" + annee))
                .count();

        return String.format("BC-%d-%03d", annee, count + 1);
    }

    private String valider(BonCommande bon) {
        if (bon.getFournisseur() == null) {
            return "Le fournisseur est obligatoire.";
        }
        if (bon.getLignes() == null || bon.getLignes().isEmpty()) {
            return "Le bon de commande doit contenir au moins une ligne.";
        }
        for (LigneBonCommande ligne : bon.getLignes()) {
            if (ligne.getProduit() == null) {
                return "Chaque ligne doit avoir un produit.";
            }
            if (ligne.getQuantite() <= 0) {
                return "La quantité doit être supérieure à zéro.";
            }
            if (ligne.getPrixUnitaire() < 0) {
                return "Le prix unitaire ne peut pas être négatif.";
            }
        }
        return null;
    }
}

package com.gestioncommerciale.services;

import com.gestioncommerciale.dao.BonLivraisonDAO;
import com.gestioncommerciale.dao.FactureDAO;
import com.gestioncommerciale.models.BonLivraison;
import com.gestioncommerciale.models.Facture;
import com.gestioncommerciale.models.LigneBonLivraison;
import com.gestioncommerciale.models.LigneFacture;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BonLivraisonService {

    private final BonLivraisonDAO bonLivraisonDAO = new BonLivraisonDAO();
    private final FactureDAO factureDAO = new FactureDAO();

    public boolean creer(BonLivraison bon) {
        String erreur = valider(bon);
        if (erreur != null) {
            System.err.println("❌ " + erreur);
            return false;
        }

        // Vérifier qu'il n'existe pas déjà un BL pour cette facture
        BonLivraison existant = bonLivraisonDAO.getByFactureId(bon.getFacture().getId());
        if (existant != null) {
            System.err.println("❌ Un bon de livraison existe déjà pour cette facture.");
            return false;
        }

      
        if (bon.getNumero() == null || bon.getNumero().isBlank()) {
            bon.setNumero(genererNumero());
        }

        if (bon.getDateLivraison() == null || bon.getDateLivraison().isBlank()) {
            bon.setDateLivraison(LocalDate.now().toString());
        }

        if (bon.getStatus() == null || bon.getStatus().isBlank()) {
            bon.setStatus("En cours");
        }

        bon.setClient(bon.getFacture().getClient());


        if (bon.getLignes() == null || bon.getLignes().isEmpty()) {
            bon.setLignes(copierLignesDepuisFacture(bon.getFacture()));
        }

        return bonLivraisonDAO.insert(bon);
    }

    public boolean modifier(BonLivraison bon) {
        BonLivraison existant = bonLivraisonDAO.getById(bon.getId());
        if (existant == null) {
            System.err.println("❌ Bon de livraison introuvable.");
            return false;
        }
        if ("Livré".equals(existant.getStatus())
                || "Annulé".equals(existant.getStatus())) {
            System.err.println("❌ Un bon " + existant.getStatus()
                    + " ne peut plus être modifié.");
            return false;
        }
        return bonLivraisonDAO.update(bon);
    }

    public boolean marquerLivre(int bonId) {
        BonLivraison bon = bonLivraisonDAO.getById(bonId);
        if (bon == null) {
            System.err.println("❌ Bon de livraison introuvable.");
            return false;
        }
        if (!"En cours".equals(bon.getStatus())) {
            System.err.println("❌ Seul un bon 'En cours' peut être marqué comme livré.");
            return false;
        }
        // Juste un changement de statut — stock déjà diminué à la création de la facture
        return bonLivraisonDAO.updateStatut(bonId, "Livré");
    }

    public boolean annuler(int bonId) {
        BonLivraison bon = bonLivraisonDAO.getById(bonId);
        if (bon == null) {
            System.err.println("❌ Bon de livraison introuvable.");
            return false;
        }
        if ("Livré".equals(bon.getStatus())) {
            System.err.println("❌ Un bon déjà livré ne peut pas être annulé.");
            return false;
        }
        if ("Annulé".equals(bon.getStatus())) {
            System.err.println("⚠️ Ce bon est déjà annulé.");
            return false;
        }
        return bonLivraisonDAO.updateStatut(bonId, "Annulé");
    }

    public boolean supprimer(int id) {
        BonLivraison bon = bonLivraisonDAO.getById(id);
        if (bon == null) {
            System.err.println("❌ Bon de livraison introuvable.");
            return false;
        }
        if ("Livré".equals(bon.getStatus())) {
            System.err.println("❌ Un bon livré ne peut pas être supprimé.");
            return false;
        }
        return bonLivraisonDAO.delete(id);
    

    
}

public List<BonLivraison> listerTous() {
        return bonLivraisonDAO.getAll();
    }

    public BonLivraison trouverParId(int id) {
        return bonLivraisonDAO.getById(id);
    }

    public List<BonLivraison> listerParClient(int clientId) {
        return bonLivraisonDAO.getByClientId(clientId);
    }

    public List<BonLivraison> listerParStatut(String statut) {
        return bonLivraisonDAO.getByStatut(statut);
    }

    public List<BonLivraison> listerEnCours() {
        return bonLivraisonDAO.getByStatut("En cours");
    }

    public BonLivraison trouverParFacture(int factureId) {
        return bonLivraisonDAO.getByFactureId(factureId);
    }

    public long compterEnCours() {
        return bonLivraisonDAO.getByStatut("En cours").size();
    }

    public long compterLivres() {
        return bonLivraisonDAO.getByStatut("Livré").size();
    }

    public List<LigneBonLivraison> copierLignesDepuisFacture(Facture facture) {
        List<LigneBonLivraison> lignes = new ArrayList<>();
        if (facture.getLignes() == null) return lignes;

        for (LigneFacture lf : facture.getLignes()) {
            LigneBonLivraison lbl = new LigneBonLivraison();
            lbl.setProduit(lf.getProduit());
            lbl.setQuantite(lf.getQuantite());
            lbl.setTotal(lf.getTotal());
            lignes.add(lbl);
        }
        return lignes;
    }

    public String genererNumero() {
        int annee = LocalDate.now().getYear();
        List<BonLivraison> bons = bonLivraisonDAO.getAll();
        long count = bons.stream()
                .filter(b -> b.getNumero() != null
                        && b.getNumero().startsWith("BL-" + annee))
                .count();
        return String.format("BL-%d-%03d", annee, count + 1);
    }

    private String valider(BonLivraison bon) {
        if (bon.getFacture() == null) {
            return "La facture est obligatoire.";
        }
        return null;
    }
}
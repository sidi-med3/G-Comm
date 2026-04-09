package com.gestioncommerciale.services;

import com.gestioncommerciale.dao.FactureDAO;
import com.gestioncommerciale.dao.BonLivraisonDAO;
import com.gestioncommerciale.dao.ClientDAO;
import com.gestioncommerciale.models.Facture;
import com.gestioncommerciale.models.LigneFacture;
import com.gestioncommerciale.models.BonLivraison;
import com.gestioncommerciale.models.Client;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class FactureService {
    private FactureDAO factureDAO = new FactureDAO();
    private ClientDAO clientDAO = new ClientDAO();
    private ProduitService produitService = new ProduitService();
    private BonLivraisonDAO bonLivraisonDAO = new BonLivraisonDAO();
    private static final double TVA_DEFAULT = 20.0;
    private static final int DELAI_ECHEANCE_JOURS = 30;

    public boolean creer(Facture facture) {
        // Validation
        String erreur = valider(facture);
        if (erreur != null) {
            System.err.println("❌ " + erreur);
            return false;
        }

        // Générer le numéro automatiquement si absent
        if (facture.getNumero() == null || facture.getNumero().isBlank()) {
            facture.setNumero(genererNumero());
        }

        // Définir la date du jour si absente
        if (facture.getDateFacture() == null || facture.getDateFacture().isBlank()) {
            facture.setDateFacture(LocalDate.now().toString());
        }

        // Définir la date d'échéance automatiquement si absente
        if (facture.getDateEcheance() == null || facture.getDateEcheance().isBlank()) {
            facture.setDateEcheance(
                LocalDate.now().plusDays(DELAI_ECHEANCE_JOURS).toString()
            );
        }

        // Statut par défaut
        if (facture.getStatut() == null || facture.getStatut().isBlank()) {
            facture.setStatut("Non payée");
        }

        // Calculer les totaux
        calculerTotaux(facture);

        // Vérifier et diminuer le stock pour chaque ligne
        for (LigneFacture ligne : facture.getLignes()) {
            boolean ok = produitService.diminuerStock(
                ligne.getProduit().getId(),
                ligne.getQuantite()
            );
            if (!ok) {
                System.err.println("❌ Création annulée : stock insuffisant pour "
                        + ligne.getProduit().getNom());
                return false;
            }
        }

        return factureDAO.insert(facture);
    }

     public boolean modifier(Facture facture) {
        // Validation
        String erreur = valider(facture);
        if (erreur != null) {
            System.err.println("❌ " + erreur);
            return false;
        }

        // Récupérer l'ancienne version pour ajuster le stock
        Facture ancienne = factureDAO.getById(facture.getId());
        if (ancienne == null) {
            System.err.println("❌ Facture introuvable.");
            return false;
        }

        // Remettre l'ancien stock avant de recalculer
        for (LigneFacture ligne : ancienne.getLignes()) {
            produitService.augmenterStock(
                ligne.getProduit().getId(),
                ligne.getQuantite()
            );
        }

        // Recalculer les totaux
        calculerTotaux(facture);

        // Appliquer le nouveau stock
        for (LigneFacture ligne : facture.getLignes()) {
            boolean ok = produitService.diminuerStock(
                ligne.getProduit().getId(),
                ligne.getQuantite()
            );
            if (!ok) {
                // Annuler — remettre l'ancien stock
                for (LigneFacture ancienneLigne : ancienne.getLignes()) {
                    produitService.diminuerStock(
                        ancienneLigne.getProduit().getId(),
                        ancienneLigne.getQuantite()
                    );
                }
                System.err.println("❌ Modification annulée : stock insuffisant pour "
                        + ligne.getProduit().getNom());
                return false;
            }
        }

        return factureDAO.update(facture);
    }

    public boolean supprimer(int id) {
        Facture facture = factureDAO.getById(id);
        if (facture == null) {
            System.err.println("❌ Facture introuvable.");
            return false;
        }

        // Remettre le stock des produits
        for (LigneFacture ligne : facture.getLignes()) {
            produitService.augmenterStock(
                ligne.getProduit().getId(),
                ligne.getQuantite()
            );
        }

        return factureDAO.delete(id);
    }

     public boolean marquerPayee(int factureId) {
        Facture facture = factureDAO.getById(factureId);
        if (facture == null) {
            System.err.println("❌ Facture introuvable.");
            return false;
        }
        if ("Payée".equals(facture.getStatut())) {
            System.err.println("⚠️ Cette facture est déjà payée.");
            return false;
        }
        return factureDAO.updateStatut(factureId, "Payée");
    }

    public boolean marquerAnnulee(int factureId) {
        Facture facture = factureDAO.getById(factureId);
        if (facture == null) {
            System.err.println("❌ Facture introuvable.");
            return false;
        }
        if ("Annulée".equals(facture.getStatut())) {
            System.err.println("⚠️ Cette facture est déjà annulée.");
            return false;
        }

        // Remettre le stock si on annule
        for (LigneFacture ligne : facture.getLignes()) {
            produitService.augmenterStock(
                ligne.getProduit().getId(),
                ligne.getQuantite()
            );
        }

        return factureDAO.updateStatut(factureId, "Annulée");
    }

    public List<Facture> listerToutes() {
        return factureDAO.getAll();
    }

    public Facture trouverParId(int id) {
        return factureDAO.getById(id);
    }

    public Facture trouverParNumero(String numero) {
        return factureDAO.getByNumero(numero);
    }

    public List<Facture> listerParClient(int clientId) {
        return factureDAO.getByClientId(clientId);
    }

    public List<Facture> listerParStatut(String statut) {
        return factureDAO.getByStatut(statut);
    }

    public List<Facture> listerImpayees() {
        return factureDAO.getByStatut("Non payée");
    }

    public void calculerTotaux(Facture facture) {
        double totalHT = 0;

        for (LigneFacture ligne : facture.getLignes()) {
            // Total ligne = quantité × prix unitaire × (1 - remise/100)
            double totalLigne = ligne.getQuantite()
                    * ligne.getPrixUnitaire()
                    * (1 - ligne.getRemise() / 100);
            ligne.setTotal(totalLigne);
            totalHT += totalLigne;
        }

        double tva = totalHT * (TVA_DEFAULT / 100);
        double totalTTC = totalHT + tva;

        facture.setTotalHT(Math.round(totalHT * 100.0) / 100.0);
        facture.setTva(Math.round(tva * 100.0) / 100.0);
        facture.setTotalTTC(Math.round(totalTTC * 100.0) / 100.0);
    }

    public double calculerTotalImpaye() {
        List<Facture> impayees = factureDAO.getByStatut("Non payée");
        double total = 0;
        for (Facture f : impayees) {
            total += f.getTotalTTC();
        }
        return total;
    }

    public double calculerChiffreAffaires() {
        List<Facture> payees = factureDAO.getByStatut("Payée");
        double total = 0;
        for (Facture f : payees) {
            total += f.getTotalTTC();
        }
        return total;
    }

    public String genererNumero() {
        int annee = LocalDate.now().getYear();
        List<Facture> factures = factureDAO.getAll();

        // Compter les factures de l'année en cours
        long count = factures.stream()
                .filter(f -> f.getNumero() != null
                        && f.getNumero().startsWith("FAC-" + annee))
                .count();

        return String.format("FAC-%d-%03d", annee, count + 1);
    }


      private String valider(Facture facture) {
        if (facture.getClient() == null) {
            return "Le client est obligatoire.";
        }
        if (facture.getLignes() == null || facture.getLignes().isEmpty()) {
            return "La facture doit contenir au moins une ligne.";
        }
        for (LigneFacture ligne : facture.getLignes()) {
            if (ligne.getProduit() == null) {
                return "Chaque ligne doit avoir un produit.";
            }
            if (ligne.getQuantite() <= 0) {
                return "La quantité doit être supérieure à zéro.";
            }
            if (ligne.getPrixUnitaire() < 0) {
                return "Le prix unitaire ne peut pas être négatif.";
            }
            if (ligne.getRemise() < 0 || ligne.getRemise() > 100) {
                return "La remise doit être entre 0 et 100.";
            }
        }
        return null;
    }

    




    
}

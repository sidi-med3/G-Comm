package com.gestioncommerciale.services;

import com.gestioncommerciale.dao.DevisDAO;
import com.gestioncommerciale.dao.FactureDAO;
import com.gestioncommerciale.models.Devis;
import com.gestioncommerciale.models.Facture;
import com.gestioncommerciale.models.LigneDevis;
import java.time.LocalDate;
import java.util.List;

public class DevisService {

    private DevisDAO devisDAO = new DevisDAO();
    private FactureDAO factureDAO = new FactureDAO();
    private FactureService factureService = new FactureService();

    private static final double TVA_DEFAULT = 20.0;
    private static final int DELAI_VALIDITE_JOURS = 30;

    public boolean creer(Devis devis) {
        // Validation
        String erreur = valider(devis);
        if (erreur != null) {
            System.err.println("❌ " + erreur);
            return false;
        }

        // Générer le numéro automatiquement si absent
        if (devis.getNumero() == null || devis.getNumero().isBlank()) {
            devis.setNumero(genererNumero());
        }

        // Définir la date du jour si absente
        if (devis.getDateDevis() == null || devis.getDateDevis().isBlank()) {
            devis.setDateDevis(LocalDate.now().toString());
        }

        // Définir la date de validité automatiquement si absente
        if (devis.getDateValidite() == null || devis.getDateValidite().isBlank()) {
            devis.setDateValidite(
                LocalDate.now().plusDays(DELAI_VALIDITE_JOURS).toString()
            );
        }

        // Statut par défaut
        if (devis.getStatut() == null || devis.getStatut().isBlank()) {
            devis.setStatut("En attente");
        }

        // Calculer les totaux
        calculerTotaux(devis);

        return devisDAO.insert(devis);
    }


    public boolean modifier(Devis devis) {
        // Validation
        String erreur = valider(devis);
        if (erreur != null) {
            System.err.println("❌ " + erreur);
            return false;
        }

        // Vérifier que le devis existe
        Devis existant = devisDAO.getById(devis.getId());
        if (existant == null) {
            System.err.println("❌ Devis introuvable.");
            return false;
        }

        // Un devis accepté ou refusé ne peut plus être modifié
        if ("Accepté".equals(existant.getStatut())
                || "Refusé".equals(existant.getStatut())) {
            System.err.println("❌ Un devis " + existant.getStatut()
                    + " ne peut plus être modifié.");
            return false;
        }

        // Recalculer les totaux
        calculerTotaux(devis);

        return devisDAO.update(devis);
    }

    public boolean supprimer(int id) {
        Devis devis = devisDAO.getById(id);
        if (devis == null) {
            System.err.println("❌ Devis introuvable.");
            return false;
        }

        // Un devis accepté ne peut pas être supprimé
        if ("Accepté".equals(devis.getStatut())) {
            System.err.println("❌ Un devis accepté ne peut pas être supprimé.");
            return false;
        }

        return devisDAO.delete(id);
    }

    public boolean marquerAccepte(int devisId) {
        Devis devis = devisDAO.getById(devisId);
        if (devis == null) {
            System.err.println("❌ Devis introuvable.");
            return false;
        }
        if (!"En attente".equals(devis.getStatut())) {
            System.err.println("❌ Seul un devis en attente peut être accepté.");
            return false;
        }
        if (estExpire(devis)) {
            System.err.println("❌ Ce devis est expiré, il ne peut plus être accepté.");
            return false;
        }
        return devisDAO.updateStatut(devisId, "Accepté");
    }

    public boolean marquerRefuse(int devisId) {
        Devis devis = devisDAO.getById(devisId);
        if (devis == null) {
            System.err.println("❌ Devis introuvable.");
            return false;
        }
        if (!"En attente".equals(devis.getStatut())) {
            System.err.println("❌ Seul un devis en attente peut être refusé.");
            return false;
        }
        return devisDAO.updateStatut(devisId, "Refusé");
    }

    public boolean marquerExpire(int devisId) {
        Devis devis = devisDAO.getById(devisId);
        if (devis == null) {
            System.err.println("❌ Devis introuvable.");
            return false;
        }
        if (!estExpire(devis)) {
            System.err.println("❌ Ce devis n'est pas encore expiré.");
            return false;
        }
        return devisDAO.updateStatut(devisId, "Expiré");
    }

     public Facture convertirEnFacture(int devisId) {
        // Récupérer le devis
        Devis devis = devisDAO.getById(devisId);
        if (devis == null) {
            System.err.println("❌ Devis introuvable.");
            return null;
        }

        // Vérifier que le devis est accepté
        if (!"Accepté".equals(devis.getStatut())) {
            System.err.println("❌ Seul un devis accepté peut être converti en facture.");
            return null;
        }

        // Vérifier qu'il n'a pas déjà été converti
        if (devis.getNumero() != null) {
            String numeroFactureAttendu = devis.getNumero().replace("DEV-", "FAC-");
            if (factureDAO.getByNumero(numeroFactureAttendu) != null) {
                System.err.println("❌ Ce devis a déjà été converti en facture.");
                return null;
            }
        }

        // Préparer la facture depuis le devis (via DevisDAO)
        Facture facture = devisDAO.convertirEnFacture(devis);

        // Compléter les informations manquantes
        facture.setNumero(factureService.genererNumero());
        facture.setDateFacture(LocalDate.now().toString());
        facture.setDateEcheance(
            LocalDate.now().plusDays(30).toString()
        );

        // Créer la facture via FactureService (gère le stock et la validation)
        boolean ok = factureService.creer(facture);
        if (!ok) {
            System.err.println("❌ Échec de la conversion en facture.");
            return null;
        }

        return facture;
    }

    public List<Devis> listerTous() {
        return devisDAO.getAll();
    }

    public Devis trouverParId(int id) {
        return devisDAO.getById(id);
    }

    public List<Devis> listerParClient(int clientId) {
        return devisDAO.getByClientId(clientId);
    }

    public List<Devis> listerParStatut(String statut) {
        return devisDAO.getByStatut(statut);
    }

    public List<Devis> listerEnAttente() {
        return devisDAO.getByStatut("En attente");
    }

    public List<Devis> listerExpires() {
        return devisDAO.getByStatut("Expiré");
    }

      public boolean estExpire(Devis devis) {
        if (devis.getDateValidite() == null || devis.getDateValidite().isBlank()) {
            return false;
        }
        LocalDate dateValidite = LocalDate.parse(devis.getDateValidite());
        return LocalDate.now().isAfter(dateValidite);
    }

    public void verifierEtMarquerExpires() {
        List<Devis> enAttente = devisDAO.getByStatut("En attente");
        for (Devis devis : enAttente) {
            if (estExpire(devis)) {
                devisDAO.updateStatut(devis.getId(), "Expiré");
                System.out.println("⚠️ Devis " + devis.getNumero()
                        + " marqué expiré automatiquement.");
            }
        }
    }

    public void calculerTotaux(Devis devis) {
        double totalHT = 0;

        for (LigneDevis ligne : devis.getLignes()) {
            double totalLigne = ligne.getQuantite()
                    * ligne.getPrixUnitaire()
                    * (1 - ligne.getRemise() / 100);
            ligne.setTotal(totalLigne);
            totalHT += totalLigne;
        }

        double tva = totalHT * (TVA_DEFAULT / 100);
        double totalTTC = totalHT + tva;

        devis.setTotalHT(Math.round(totalHT * 100.0) / 100.0);
        devis.setTva(Math.round(tva * 100.0) / 100.0);
        devis.setTotalTTC(Math.round(totalTTC * 100.0) / 100.0);
    }

    public String genererNumero() {
        int annee = LocalDate.now().getYear();
        List<Devis> devisList = devisDAO.getAll();

        long count = devisList.stream()
                .filter(d -> d.getNumero() != null
                        && d.getNumero().startsWith("DEV-" + annee))
                .count();

        return String.format("DEV-%d-%03d", annee, count + 1);
    }


    private String valider(Devis devis) {
        if (devis.getClient() == null) {
            return "Le client est obligatoire.";
        }
        if (devis.getLignes() == null || devis.getLignes().isEmpty()) {
            return "Le devis doit contenir au moins une ligne.";
        }
        for (LigneDevis ligne : devis.getLignes()) {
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

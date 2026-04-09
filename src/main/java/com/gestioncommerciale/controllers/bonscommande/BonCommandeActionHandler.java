package com.gestioncommerciale.controllers.bonscommande;

import com.gestioncommerciale.models.BonCommande;
import com.gestioncommerciale.services.BonCommandeService;
import com.gestioncommerciale.controllers.shared.UIHelper;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.util.function.Consumer;

public class BonCommandeActionHandler {
    
    private final BonCommandeService bonCommandeService;
    private final Object cssContext;
    private final Consumer<Void> onRefresh;

    public BonCommandeActionHandler(
            BonCommandeService bonCommandeService,
            Object cssContext,
            Consumer<Void> onRefresh) {
        this.bonCommandeService = bonCommandeService;
        this.cssContext = cssContext;
        this.onRefresh = onRefresh;
    }
    public void confirmerReception(BonCommande b) {
        if (!"En attente".equals(b.getStatut())) {
            UIHelper.afficherAlerte(cssContext, Alert.AlertType.WARNING,
                    "Seul un bon en attente peut être réceptionné.");
            return;
        }
        Alert confirm = UIHelper.creerConfirmation(cssContext,
                "Réceptionner le bon",
                "Confirmer la réception du bon " + b.getNumero()
                        + " ?\nLe stock des produits sera mis à jour automatiquement.");
        confirm.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                boolean ok = bonCommandeService.receptionner(b.getId());
                if (ok) {
                    onRefresh.accept(null);
                    UIHelper.afficherAlerte(cssContext, Alert.AlertType.INFORMATION,
                            "Bon réceptionné. Stock mis à jour.");
                } else {
                    UIHelper.afficherAlerte(cssContext, Alert.AlertType.ERROR,
                            "Opération échouée.");
                }
            }
        });
    }

    public void confirmerAnnulation(BonCommande b) {
        if ("Annulé".equals(b.getStatut())) {
            UIHelper.afficherAlerte(cssContext, Alert.AlertType.WARNING,
                    "Ce bon est déjà annulé.");
            return;
        }
        if ("Reçu".equals(b.getStatut())) {
            UIHelper.afficherAlerte(cssContext, Alert.AlertType.WARNING,
                    "Un bon déjà reçu ne peut pas être annulé.");
            return;
        }
        Alert confirm = UIHelper.creerConfirmation(cssContext,
                "Annuler le bon",
                "Annuler le bon " + b.getNumero() + " ?");
        confirm.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                boolean ok = bonCommandeService.annuler(b.getId());
                if (ok) {
                    onRefresh.accept(null);
                    UIHelper.afficherAlerte(cssContext, Alert.AlertType.INFORMATION,
                            "Bon annulé.");
                } else {
                    UIHelper.afficherAlerte(cssContext, Alert.AlertType.ERROR,
                            "Opération échouée.");
                }
            }
        });
    }

    public void confirmerSuppression(BonCommande b) {
        Alert confirm = UIHelper.creerConfirmation(cssContext,
                "Supprimer le bon",
                "Supprimer le bon " + b.getNumero()
                        + " ?\nCette action est irréversible.");
        confirm.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                boolean ok = bonCommandeService.supprimer(b.getId());
                if (ok) {
                    onRefresh.accept(null);
                    UIHelper.afficherAlerte(cssContext, Alert.AlertType.INFORMATION,
                            "Bon supprimé.");
                } else {
                    UIHelper.afficherAlerte(cssContext, Alert.AlertType.ERROR,
                            "Suppression échouée.");
                }
            }
        });
    }

}

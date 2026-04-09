package com.gestioncommerciale.controllers.bonslivraison;

import com.gestioncommerciale.models.BonLivraison;
import com.gestioncommerciale.services.BonLivraisonService;
import com.gestioncommerciale.controllers.shared.UIHelper;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import java.util.function.Consumer;

public class BonLivraisonActionHandler {

    private final BonLivraisonService bonLivraisonService;
    private final Object cssContext;
    private final Consumer<Void> onRefresh;

    public BonLivraisonActionHandler(
            BonLivraisonService bonLivraisonService,
            Object cssContext,
            Consumer<Void> onRefresh) {
        this.bonLivraisonService = bonLivraisonService;
        this.cssContext = cssContext;
        this.onRefresh = onRefresh;
    }

    public void confirmerLivraison(BonLivraison b) {
        if (!"En cours".equals(b.getStatus())) {
            UIHelper.afficherAlerte(cssContext, Alert.AlertType.WARNING,
                    "Seul un bon 'En cours' peut être marqué comme livré.");
            return;
        }
        Alert confirm = UIHelper.creerConfirmation(cssContext,
                "Confirmer la livraison",
                "Marquer le bon " + b.getNumero() + " comme livré ?");
        confirm.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                boolean ok = bonLivraisonService.marquerLivre(b.getId());
                if (ok) {
                    onRefresh.accept(null);
                    UIHelper.afficherAlerte(cssContext, Alert.AlertType.INFORMATION,
                            "Bon marqué comme livré.");
                } else {
                    UIHelper.afficherAlerte(cssContext, Alert.AlertType.ERROR,
                            "Opération échouée.");
                }
            }
        });
    }

    public void confirmerAnnulation(BonLivraison b) {
        if ("Livré".equals(b.getStatus())) {
            UIHelper.afficherAlerte(cssContext, Alert.AlertType.WARNING,
                    "Un bon déjà livré ne peut pas être annulé.");
            return;
        }
        if ("Annulé".equals(b.getStatus())) {
            UIHelper.afficherAlerte(cssContext, Alert.AlertType.WARNING,
                    "Ce bon est déjà annulé.");
            return;
        }
        Alert confirm = UIHelper.creerConfirmation(cssContext,
                "Annuler le bon",
                "Annuler le bon de livraison " + b.getNumero() + " ?");
        confirm.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                boolean ok = bonLivraisonService.annuler(b.getId());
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


    public void confirmerSuppression(BonLivraison b) {
        Alert confirm = UIHelper.creerConfirmation(cssContext,
                "Supprimer le bon",
                "Supprimer le bon " + b.getNumero()
                        + " ?\nCette action est irréversible.");
        confirm.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                boolean ok = bonLivraisonService.supprimer(b.getId());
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

package com.gestioncommerciale.controllers.factures;

 
import com.gestioncommerciale.models.Facture;
import com.gestioncommerciale.services.FactureService;
import com.gestioncommerciale.controllers.shared.UIHelper;
 
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
 
import java.util.function.Consumer;

public class FactureActionHandler {

    private final FactureService factureService;
    private final Object         cssContext;
    private final Consumer<Void> onRefresh;

    public FactureActionHandler(
        FactureService factureService,
        Object         cssContext,
        Consumer<Void> onRefresh
    ) {
       this.factureService = factureService;
       this.cssContext     = cssContext;
       this.onRefresh      = onRefresh;
    }

    public void confirmerPaiement(Facture f) {
         if (!"Non payée".equals(f.getStatut())) {
            UIHelper.afficherAlerte(cssContext, Alert.AlertType.WARNING,
                "Seule une facture non payee peut etre marquee comme payee.");
            return;
        }

        Alert confirm = UIHelper.creerConfirmation(cssContext,
            "Marquer comme payee",
            "Confirmer le paiement de la facture " + f.getNumero() + " ?"
        );

        confirm.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                boolean ok = factureService.marquerPayee(f.getId());
                if (ok) {
                    onRefresh.accept(null);
                    UIHelper.afficherAlerte(cssContext, Alert.AlertType.INFORMATION,
                        "Facture marquee comme payee.");
                } else {
                    UIHelper.afficherAlerte(cssContext, Alert.AlertType.ERROR,
                        "Operation echouee.");
                }
            }
        });
    }

    public void confirmerAnnulation(Facture f) {
        if ("Annulée".equals(f.getStatut())) {
            UIHelper.afficherAlerte(cssContext, Alert.AlertType.WARNING,
                "Cette facture est deja annulee.");
            return;
        }
        Alert confirm = UIHelper.creerConfirmation(cssContext,
            "Annuler la facture",
            "Annuler la facture " + f.getNumero()
            + " ?\nLe stock des produits sera remis a jour."
        );
        confirm.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                boolean ok = factureService.marquerAnnulee(f.getId());
                if (ok) {
                    onRefresh.accept(null);
                    UIHelper.afficherAlerte(cssContext, Alert.AlertType.INFORMATION,
                        "Facture annulee. Stock remis a jour.");
                } else {
                    UIHelper.afficherAlerte(cssContext, Alert.AlertType.ERROR,
                        "Operation echouee.");
                }
            }
        });
    }


    public void confirmerSuppression(Facture f) {
        Alert confirm = UIHelper.creerConfirmation(cssContext,
            "Supprimer la facture",
            "Supprimer la facture " + f.getNumero()
            + " ?\nCette action est irreversible."
        );
        confirm.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                boolean ok = factureService.supprimer(f.getId());
                if (ok) {
                    onRefresh.accept(null);
                    UIHelper.afficherAlerte(cssContext, Alert.AlertType.INFORMATION,
                        "Facture supprimee.");
                } else {
                    UIHelper.afficherAlerte(cssContext, Alert.AlertType.ERROR,
                        "Suppression echouee.");
                }
            }
        });
    }

    
}

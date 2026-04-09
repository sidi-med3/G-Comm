package com.gestioncommerciale.controllers.devis;

import com.gestioncommerciale.models.Devis;
import com.gestioncommerciale.services.DevisService;
import com.gestioncommerciale.controllers.shared.UIHelper;
 
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
 
import java.util.function.Consumer;

public class DevisActionHandler {
     private final DevisService   devisService;
    private final Object         cssContext;
    private final Consumer<Void> onRefresh;
 
    public DevisActionHandler(
        DevisService   devisService,
        Object         cssContext,
        Consumer<Void> onRefresh
    ) {
        this.devisService = devisService;
        this.cssContext   = cssContext;
        this.onRefresh    = onRefresh;
    }
 
    // ── Conversion en facture ────────────────────────────────────
 
    public void confirmerConversion(Devis d) {
        if (!"Accepté".equals(d.getStatut())) {
            UIHelper.afficherAlerte(cssContext, Alert.AlertType.WARNING,
                "Seul un devis accepte peut etre converti en facture.");
            return;
        }
        Alert confirm = UIHelper.creerConfirmation(cssContext,
            "Convertir en facture",
            "Convertir le devis " + d.getNumero()
            + " en facture ?\nCette action est irreversible."
        );
        confirm.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                var facture = devisService.convertirEnFacture(d.getId());
                if (facture != null) {
                    onRefresh.accept(null);
                    UIHelper.afficherAlerte(cssContext, Alert.AlertType.INFORMATION,
                        "Facture creee avec succes : " + facture.getNumero());
                } else {
                    UIHelper.afficherAlerte(cssContext, Alert.AlertType.ERROR,
                        "Conversion echouee. Verifiez le stock des produits.");
                }
            }
        });
    }
 
    // ── Suppression ───────────────────────────────────────────────
 
    public void confirmerSuppression(Devis d) {
        Alert confirm = UIHelper.creerConfirmation(cssContext,
            "Supprimer le devis",
            "Supprimer le devis " + d.getNumero()
            + " ?\nImpossible si le devis est accepte."
        );
        confirm.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                boolean ok = devisService.supprimer(d.getId());
                if (ok) {
                    onRefresh.accept(null);
                    UIHelper.afficherAlerte(cssContext, Alert.AlertType.INFORMATION,
                        "Devis supprime.");
                } else {
                    UIHelper.afficherAlerte(cssContext, Alert.AlertType.ERROR,
                        "Suppression impossible : devis accepte.");
                }
            }
        });
    }
    
}

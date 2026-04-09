package com.gestioncommerciale.controllers.bonscommande;

import com.gestioncommerciale.models.BonCommande;
import com.gestioncommerciale.models.Fournisseur;
import com.gestioncommerciale.controllers.shared.UIHelper;

import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;

import org.kordamp.ikonli.javafx.FontIcon;

import java.util.function.Consumer;

public class BonCommandeTableConfig {
    private final TableView<BonCommande> table;

    public BonCommandeTableConfig(TableView<BonCommande> table) {
        this.table = table;
    }

    public void configurer(
            TableColumn<BonCommande, String> colNumero,
            TableColumn<BonCommande, String> colFournisseur,
            TableColumn<BonCommande, String> colDateCommande,
            TableColumn<BonCommande, String> colDateLivraison,
            TableColumn<BonCommande, String> colStatut,
            TableColumn<BonCommande, Double> colTotalHT,
            TableColumn<BonCommande, Double> colTotalTTC,
            TableColumn<BonCommande, Void> colActions,
            Consumer<BonCommande> onVoir,
            Consumer<BonCommande> onEdit,
            Consumer<BonCommande> onReceptionner,
            Consumer<BonCommande> onAnnuler,
            Consumer<BonCommande> onDelete) {

        colNumero.setCellValueFactory(new PropertyValueFactory<>("numero"));
        colDateCommande.setCellValueFactory(new PropertyValueFactory<>("dateCommande"));
        colDateLivraison.setCellValueFactory(new PropertyValueFactory<>("dateLivraison"));
        colTotalHT.setCellValueFactory(new PropertyValueFactory<>("totalHT"));
        colTotalTTC.setCellValueFactory(new PropertyValueFactory<>("totalTTC"));

        colFournisseur.setCellValueFactory(data -> {
            Fournisseur f = data.getValue().getFournisseur();
            return new SimpleStringProperty(f != null ? f.getNom() : "—");
        });

        // Colonne Statut — badge coloré
        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));
        colStatut.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String statut, boolean empty) {
                super.updateItem(statut, empty);
                setText(null);
                setGraphic(null);
                if (empty || statut == null)
                    return;
                Label pill = new Label(statut);
                pill.setStyle(getPillStyle(statut));
                setGraphic(pill);
                setAlignment(Pos.CENTER);
            }
        });

        // Colonne Total HT
        colTotalHT.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double val, boolean empty) {
                super.updateItem(val, empty);
                setText(empty || val == null ? null : String.format("%.0f DT", val));
                setAlignment(Pos.CENTER_RIGHT);
                setStyle("-fx-text-fill: #475569;");
            }
        });

        // Colonne Total TTC
        colTotalTTC.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double val, boolean empty) {
                super.updateItem(val, empty);
                setText(empty || val == null ? null : String.format("%.0f DT", val));
                setAlignment(Pos.CENTER_RIGHT);
                setStyle("-fx-font-weight: bold; -fx-text-fill: #6366f1;");
            }
        });

        // Colonne Actions
        colActions.setCellFactory(col -> new TableCell<>() {
            private final Button btnVoir = new Button();
            private final Button btnEdit = new Button();
            private final Button btnReceptionner = new Button();
            private final Button btnAnnuler = new Button();
            private final Button btnDelete = new Button();
            private final HBox box = new HBox(6,
                    btnVoir, btnEdit, btnReceptionner, btnAnnuler, btnDelete);

            {
                FontIcon iVoir = new FontIcon("mdi2e-eye-outline");
                FontIcon iEdit = new FontIcon("mdi2p-pencil-outline");
                FontIcon iReceptionner = new FontIcon("mdi2c-check-circle-outline");
                FontIcon iAnnuler = new FontIcon("mdi2c-close-circle-outline");
                FontIcon iDelete = new FontIcon("mdi2d-delete-outline");

                for (FontIcon ic : new FontIcon[] { iVoir, iEdit, iReceptionner, iAnnuler, iDelete })
                    ic.setIconSize(16);

                iVoir.setIconColor(javafx.scene.paint.Color.web("#3b82f6"));
                iEdit.setIconColor(javafx.scene.paint.Color.web("#6366f1"));
                iReceptionner.setIconColor(javafx.scene.paint.Color.web("#10b981"));
                iAnnuler.setIconColor(javafx.scene.paint.Color.web("#f59e0b"));
                iDelete.setIconColor(javafx.scene.paint.Color.web("#ef4444"));

                btnVoir.setGraphic(iVoir);
                btnEdit.setGraphic(iEdit);
                btnReceptionner.setGraphic(iReceptionner);
                btnAnnuler.setGraphic(iAnnuler);
                btnDelete.setGraphic(iDelete);

                btnVoir.setTooltip(new Tooltip("Voir le bon"));
                btnEdit.setTooltip(new Tooltip("Modifier"));
                btnReceptionner.setTooltip(new Tooltip("Marquer comme reçu"));
                btnAnnuler.setTooltip(new Tooltip("Annuler le bon"));
                btnDelete.setTooltip(new Tooltip("Supprimer"));

                String styleBase = """
                        -fx-background-color: #f8fafc;
                        -fx-background-radius: 8;
                        -fx-border-color: #e2e8f0;
                        -fx-border-radius: 8;
                        -fx-border-width: 1;
                        -fx-padding: 6 9;
                        -fx-cursor: hand;
                        """;

                for (Button b : new Button[] { btnVoir, btnEdit, btnReceptionner, btnAnnuler, btnDelete })
                    b.setStyle(styleBase);

                // Hover
                UIHelper.ajouterHover(btnVoir, "#eef2ff", "#c7d2fe", styleBase);
                UIHelper.ajouterHover(btnEdit, "#eef2ff", "#c7d2fe", styleBase);
                UIHelper.ajouterHover(btnReceptionner, "#ecfdf5", "#a7f3d0", styleBase);
                UIHelper.ajouterHover(btnAnnuler, "#fffbeb", "#fde68a", styleBase);
                UIHelper.ajouterHover(btnDelete, "#fef2f2", "#fecaca", styleBase);

                box.setPadding(new Insets(4, 0, 4, 0));
                box.setAlignment(Pos.CENTER);

                btnVoir.setOnAction(e -> onVoir.accept(courant()));
                btnEdit.setOnAction(e -> onEdit.accept(courant()));
                btnReceptionner.setOnAction(e -> onReceptionner.accept(courant()));
                btnAnnuler.setOnAction(e -> onAnnuler.accept(courant()));
                btnDelete.setOnAction(e -> onDelete.accept(courant()));
            }

            private BonCommande courant() {
                return getTableView().getItems().get(getIndex());
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                    return;
                }

                BonCommande b = courant();
                boolean recu = "Reçu".equals(b.getStatut());
                boolean annule = "Annulé".equals(b.getStatut());
                boolean terminal = recu || annule;

                String disabledStyle = """
                        -fx-background-color: #f1f5f9;
                        -fx-background-radius: 8;
                        -fx-border-color: #e2e8f0;
                        -fx-border-radius: 8;
                        -fx-border-width: 1;
                        -fx-padding: 6 9;
                        -fx-opacity: 0.5;
                        -fx-cursor: default;
                        """;

                btnEdit.setDisable(terminal);
                btnReceptionner.setDisable(terminal);
                btnAnnuler.setDisable(terminal);

                if (btnEdit.isDisabled())
                    btnEdit.setStyle(disabledStyle);
                if (btnReceptionner.isDisabled())
                    btnReceptionner.setStyle(disabledStyle);
                if (btnAnnuler.isDisabled())
                    btnAnnuler.setStyle(disabledStyle);

                setGraphic(box);
            }
        });
    }

    private String getPillStyle(String statut) {
        return switch (statut) {
            case "En attente" -> """
                    -fx-background-color: #fffbeb;
                    -fx-text-fill: #d97706;
                    -fx-background-radius: 20;
                    -fx-padding: 3 10;
                    -fx-font-size: 11px;
                    -fx-font-weight: bold;
                    """;
            case "Reçu" -> """
                    -fx-background-color: #ecfdf5;
                    -fx-text-fill: #059669;
                    -fx-background-radius: 20;
                    -fx-padding: 3 10;
                    -fx-font-size: 11px;
                    -fx-font-weight: bold;
                    """;
            case "Annulé" -> """
                    -fx-background-color: #fef2f2;
                    -fx-text-fill: #dc2626;
                    -fx-background-radius: 20;
                    -fx-padding: 3 10;
                    -fx-font-size: 11px;
                    -fx-font-weight: bold;
                    """;
            default -> """
                    -fx-background-color: #f1f5f9;
                    -fx-text-fill: #64748b;
                    -fx-background-radius: 20;
                    -fx-padding: 3 10;
                    -fx-font-size: 11px;
                    """;
        };
    }

}

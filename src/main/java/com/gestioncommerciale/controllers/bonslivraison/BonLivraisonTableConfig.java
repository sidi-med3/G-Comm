package com.gestioncommerciale.controllers.bonslivraison;

import com.gestioncommerciale.models.BonLivraison;
import com.gestioncommerciale.controllers.shared.UIHelper;

import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import org.kordamp.ikonli.javafx.FontIcon;

import java.util.function.Consumer;

public class BonLivraisonTableConfig {
    private final TableView<BonLivraison> table;

    public BonLivraisonTableConfig(TableView<BonLivraison> table) {
        this.table = table;
    }

    public void configurer(
            TableColumn<BonLivraison, String> colNumero,
            TableColumn<BonLivraison, String> colClient,
            TableColumn<BonLivraison, String> colFacture,
            TableColumn<BonLivraison, String> colDateLivraison,
            TableColumn<BonLivraison, String> colAdresse,
            TableColumn<BonLivraison, String> colStatut,
            TableColumn<BonLivraison, Void>   colActions,
            Consumer<BonLivraison> onVoir,
            Consumer<BonLivraison> onEdit,
            Consumer<BonLivraison> onLivrer,
            Consumer<BonLivraison> onAnnuler,
            Consumer<BonLivraison> onDelete) {

        colNumero.setCellValueFactory(new PropertyValueFactory<>("numero"));
        colDateLivraison.setCellValueFactory(new PropertyValueFactory<>("dateLivraison"));
        colAdresse.setCellValueFactory(new PropertyValueFactory<>("adressLivraison"));

        colClient.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getClient() != null
                        ? data.getValue().getClient().getNom() : "—"));

        colFacture.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getFacture() != null
                        ? data.getValue().getFacture().getNumero() : "—"));

        // Badge statut
        colStatut.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatut.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String statut, boolean empty) {
                super.updateItem(statut, empty);
                setText(null); setGraphic(null);
                if (empty || statut == null) return;
                Label pill = new Label(statut);
                pill.setStyle(getPillStyle(statut));
                setGraphic(pill);
                setAlignment(Pos.CENTER);
            }
        });

        // Colonne Actions
        colActions.setCellFactory(col -> new TableCell<>() {
            private final Button btnVoir    = new Button();
            private final Button btnEdit    = new Button();
            private final Button btnLivrer  = new Button();
            private final Button btnAnnuler = new Button();
            private final Button btnDelete  = new Button();
            private final HBox box = new HBox(6,
                    btnVoir, btnEdit, btnLivrer, btnAnnuler, btnDelete);

            {
                FontIcon iVoir    = new FontIcon("mdi2e-eye-outline");
                FontIcon iEdit    = new FontIcon("mdi2p-pencil-outline");
                FontIcon iLivrer  = new FontIcon("mdi2t-truck-check-outline");
                FontIcon iAnnuler = new FontIcon("mdi2c-close-circle-outline");
                FontIcon iDelete  = new FontIcon("mdi2d-delete-outline");

                for (FontIcon ic : new FontIcon[]{iVoir, iEdit, iLivrer, iAnnuler, iDelete})
                    ic.setIconSize(16);

                iVoir.setIconColor(javafx.scene.paint.Color.web("#3b82f6"));
                iEdit.setIconColor(javafx.scene.paint.Color.web("#6366f1"));
                iLivrer.setIconColor(javafx.scene.paint.Color.web("#10b981"));
                iAnnuler.setIconColor(javafx.scene.paint.Color.web("#f59e0b"));
                iDelete.setIconColor(javafx.scene.paint.Color.web("#ef4444"));

                btnVoir.setGraphic(iVoir);
                btnEdit.setGraphic(iEdit);
                btnLivrer.setGraphic(iLivrer);
                btnAnnuler.setGraphic(iAnnuler);
                btnDelete.setGraphic(iDelete);

                btnVoir.setTooltip(new Tooltip("Voir le bon"));
                btnEdit.setTooltip(new Tooltip("Modifier"));
                btnLivrer.setTooltip(new Tooltip("Marquer comme livré"));
                btnAnnuler.setTooltip(new Tooltip("Annuler"));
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

                for (Button b : new Button[]{btnVoir, btnEdit, btnLivrer, btnAnnuler, btnDelete})
                    b.setStyle(styleBase);

                UIHelper.ajouterHover(btnVoir,    "#eef2ff", "#c7d2fe", styleBase);
                UIHelper.ajouterHover(btnEdit,    "#eef2ff", "#c7d2fe", styleBase);
                UIHelper.ajouterHover(btnLivrer,  "#ecfdf5", "#a7f3d0", styleBase);
                UIHelper.ajouterHover(btnAnnuler, "#fffbeb", "#fde68a", styleBase);
                UIHelper.ajouterHover(btnDelete,  "#fef2f2", "#fecaca", styleBase);

                box.setPadding(new Insets(4, 0, 4, 0));
                box.setAlignment(Pos.CENTER);

                btnVoir.setOnAction(e -> onVoir.accept(courant()));
                btnEdit.setOnAction(e -> onEdit.accept(courant()));
                btnLivrer.setOnAction(e -> onLivrer.accept(courant()));
                btnAnnuler.setOnAction(e -> onAnnuler.accept(courant()));
                btnDelete.setOnAction(e -> onDelete.accept(courant()));
            }

            private BonLivraison courant() {
                return getTableView().getItems().get(getIndex());
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) { setGraphic(null); return; }

                BonLivraison b = courant();
                boolean livre  = "Livré".equals(b.getStatus());
                boolean annule = "Annulé".equals(b.getStatus());
                boolean terminal = livre || annule;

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
                btnLivrer.setDisable(terminal);
                btnAnnuler.setDisable(terminal);

                if (btnEdit.isDisabled())    btnEdit.setStyle(disabledStyle);
                if (btnLivrer.isDisabled())  btnLivrer.setStyle(disabledStyle);
                if (btnAnnuler.isDisabled()) btnAnnuler.setStyle(disabledStyle);

                setGraphic(box);
            }
        });
    }


    private String getPillStyle(String statut) {
        return switch (statut) {
            case "En cours" -> """
                    -fx-background-color: #eff6ff;
                    -fx-text-fill: #2563eb;
                    -fx-background-radius: 20;
                    -fx-padding: 3 10;
                    -fx-font-size: 11px;
                    -fx-font-weight: bold;
                    """;
            case "Livré" -> """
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

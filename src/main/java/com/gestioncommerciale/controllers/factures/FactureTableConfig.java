package com.gestioncommerciale.controllers.factures;

import com.gestioncommerciale.models.Client;
import com.gestioncommerciale.models.Facture;
import com.gestioncommerciale.controllers.shared.UIHelper;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import org.kordamp.ikonli.javafx.FontIcon;

public class FactureTableConfig {
    private final Runnable[] actions;
    private ObservableList<Facture> items;
    private TableView<Facture> table;

    public FactureTableConfig(TableView<Facture> table) {
        this.table = table;
        this.actions = null;
    }

    public void configurer(
            TableColumn<Facture, String> colNumero,
            TableColumn<Facture, String> colClient,
            TableColumn<Facture, String> colDateFacture,
            TableColumn<Facture, String> colDateEcheance,
            TableColumn<Facture, String> colStatut,
            TableColumn<Facture, Double> colTotalHT,
            TableColumn<Facture, Double> colTotalTTC,
            TableColumn<Facture, Void> colActions,
            java.util.function.Consumer<Facture> onVoir,
            java.util.function.Consumer<Facture> onEdit,
            java.util.function.Consumer<Facture> onPayer,
            java.util.function.Consumer<Facture> onAnnuler,
            java.util.function.Consumer<Facture> onDelete) {

        colNumero.setCellValueFactory(new PropertyValueFactory<>("numero"));
        colDateFacture.setCellValueFactory(new PropertyValueFactory<>("dateFacture"));
        colDateEcheance.setCellValueFactory(new PropertyValueFactory<>("dateEcheance"));
        colTotalHT.setCellValueFactory(new PropertyValueFactory<>("totalHT"));
        colTotalTTC.setCellValueFactory(new PropertyValueFactory<>("totalTTC"));

        colClient.setCellValueFactory(data -> {
            Client c = data.getValue().getClient();
            return new SimpleStringProperty(c != null ? c.getNom() : "—");
        });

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
                pill.setStyle(UIHelper.getPillStyleFacture(statut));
                setGraphic(pill);
                setAlignment(Pos.CENTER);
            }
        });

        colTotalHT.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double val, boolean empty) {
                super.updateItem(val, empty);
                setText(empty || val == null ? null : String.format("%.0f DT", val));
                setAlignment(Pos.CENTER_RIGHT);
                setStyle("-fx-text-fill: #475569;");
            }
        });

        colTotalTTC.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double val, boolean empty) {
                super.updateItem(val, empty);
                setText(empty || val == null ? null : String.format("%.0f DT", val));
                setAlignment(Pos.CENTER_RIGHT);
                setStyle("-fx-font-weight: bold; -fx-text-fill: #6366f1;");
            }
        });

        colActions.setCellFactory(col -> new TableCell<>() {
            private final Button btnVoir = new Button();
            private final Button btnEdit = new Button();
            private final Button btnPayer = new Button();
            private final Button btnAnnuler = new Button();
            private final Button btnDelete = new Button();
            private final HBox box = new HBox(6, btnVoir, btnEdit, btnPayer, btnAnnuler, btnDelete);

            {
                // Création des icônes
                FontIcon iVoir = new FontIcon("mdi2e-eye-outline");
                FontIcon iEdit = new FontIcon("mdi2p-pencil-outline");
                FontIcon iPayer = new FontIcon("mdi2c-check-circle-outline");
                FontIcon iAnnuler = new FontIcon("mdi2c-close-circle-outline");
                FontIcon iDelete = new FontIcon("mdi2d-delete-outline");

                iVoir.setIconSize(16);
                iEdit.setIconSize(16);
                iPayer.setIconSize(16);
                iAnnuler.setIconSize(16);
                iDelete.setIconSize(16);

                // Couleurs des icônes (thème clair)
                iVoir.setIconColor(javafx.scene.paint.Color.web("#3b82f6"));
                iEdit.setIconColor(javafx.scene.paint.Color.web("#6366f1"));
                iPayer.setIconColor(javafx.scene.paint.Color.web("#10b981"));
                iAnnuler.setIconColor(javafx.scene.paint.Color.web("#f59e0b"));
                iDelete.setIconColor(javafx.scene.paint.Color.web("#ef4444"));

                btnVoir.setGraphic(iVoir);
                btnEdit.setGraphic(iEdit);
                btnPayer.setGraphic(iPayer);
                btnAnnuler.setGraphic(iAnnuler);
                btnDelete.setGraphic(iDelete);

                // Tooltips
                btnVoir.setTooltip(new Tooltip("Voir la facture"));
                btnEdit.setTooltip(new Tooltip("Modifier"));
                btnPayer.setTooltip(new Tooltip("Marquer comme payée"));
                btnAnnuler.setTooltip(new Tooltip("Annuler la facture"));
                btnDelete.setTooltip(new Tooltip("Supprimer"));

                // Style moderne des boutons (thème clair)
                String styleBase = """
                        -fx-background-color: #f8fafc;
                        -fx-background-radius: 8;
                        -fx-border-color: #e2e8f0;
                        -fx-border-radius: 8;
                        -fx-border-width: 1;
                        -fx-padding: 6 9;
                        -fx-cursor: hand;
                        -fx-transition: all 0.2s ease;
                        """;

                for (Button b : new Button[] { btnVoir, btnEdit, btnPayer, btnAnnuler, btnDelete }) {
                    b.setStyle(styleBase);
                }

                // Effets hover personnalisés
                btnVoir.setOnMouseEntered(e -> btnVoir.setStyle("""
                        -fx-background-color: #eef2ff;
                        -fx-background-radius: 8;
                        -fx-border-color: #c7d2fe;
                        -fx-border-radius: 8;
                        -fx-border-width: 1;
                        -fx-padding: 6 9;
                        -fx-cursor: hand;
                        """));
                btnVoir.setOnMouseExited(e -> btnVoir.setStyle(styleBase));

                btnEdit.setOnMouseEntered(e -> btnEdit.setStyle("""
                        -fx-background-color: #eef2ff;
                        -fx-background-radius: 8;
                        -fx-border-color: #c7d2fe;
                        -fx-border-radius: 8;
                        -fx-border-width: 1;
                        -fx-padding: 6 9;
                        -fx-cursor: hand;
                        """));
                btnEdit.setOnMouseExited(e -> btnEdit.setStyle(styleBase));

                btnPayer.setOnMouseEntered(e -> btnPayer.setStyle("""
                        -fx-background-color: #ecfdf5;
                        -fx-background-radius: 8;
                        -fx-border-color: #a7f3d0;
                        -fx-border-radius: 8;
                        -fx-border-width: 1;
                        -fx-padding: 6 9;
                        -fx-cursor: hand;
                        """));
                btnPayer.setOnMouseExited(e -> btnPayer.setStyle(styleBase));

                btnAnnuler.setOnMouseEntered(e -> btnAnnuler.setStyle("""
                        -fx-background-color: #fffbeb;
                        -fx-background-radius: 8;
                        -fx-border-color: #fde68a;
                        -fx-border-radius: 8;
                        -fx-border-width: 1;
                        -fx-padding: 6 9;
                        -fx-cursor: hand;
                        """));
                btnAnnuler.setOnMouseExited(e -> btnAnnuler.setStyle(styleBase));

                btnDelete.setOnMouseEntered(e -> btnDelete.setStyle("""
                        -fx-background-color: #fef2f2;
                        -fx-background-radius: 8;
                        -fx-border-color: #fecaca;
                        -fx-border-radius: 8;
                        -fx-border-width: 1;
                        -fx-padding: 6 9;
                        -fx-cursor: hand;
                        """));
                btnDelete.setOnMouseExited(e -> btnDelete.setStyle(styleBase));

               

                box.setPadding(new Insets(4, 0, 4, 0));
                box.setAlignment(Pos.CENTER);

                btnVoir.setOnAction(e -> onVoir.accept(courant()));
                btnEdit.setOnAction(e -> onEdit.accept(courant()));
                btnPayer.setOnAction(e -> onPayer.accept(courant()));
                btnAnnuler.setOnAction(e -> onAnnuler.accept(courant()));
                btnDelete.setOnAction(e -> onDelete.accept(courant()));
               
            }

            private Facture courant() {
                return getTableView().getItems().get(getIndex());
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                    return;
                }
                Facture f = courant();
                boolean payeeOuAnnulee = "Payée".equals(f.getStatut()) || "Annulée".equals(f.getStatut());
                boolean estPayee = "Payée".equals(f.getStatut());
                boolean estAnnulee = "Annulée".equals(f.getStatut());

                btnEdit.setDisable(payeeOuAnnulee);
                btnPayer.setDisable(estPayee || estAnnulee);
                btnAnnuler.setDisable(estAnnulee);

                // Style des boutons désactivés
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

                if (btnEdit.isDisabled())
                    btnEdit.setStyle(disabledStyle);
                if (btnPayer.isDisabled())
                    btnPayer.setStyle(disabledStyle);
                if (btnAnnuler.isDisabled())
                    btnAnnuler.setStyle(disabledStyle);

                setGraphic(box);
            }
        });
    }
}
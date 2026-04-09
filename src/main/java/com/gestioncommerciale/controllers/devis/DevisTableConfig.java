package com.gestioncommerciale.controllers.devis;

import com.gestioncommerciale.models.Client;
import com.gestioncommerciale.models.Devis;
import com.gestioncommerciale.controllers.shared.UIHelper;

import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import org.kordamp.ikonli.javafx.FontIcon;

import java.util.function.Consumer;

public class DevisTableConfig {
    private final TableView<Devis> table;

    public DevisTableConfig(TableView<Devis> table) {
        this.table = table;
    }

    public void configurer(
            TableColumn<Devis, String> colNumero,
            TableColumn<Devis, String> colClient,
            TableColumn<Devis, String> colDateDevis,
            TableColumn<Devis, String> colDateValidite,
            TableColumn<Devis, String> colStatut,
            TableColumn<Devis, Double> colTotalHT,
            TableColumn<Devis, Double> colTotalTTC,
            TableColumn<Devis, Void> colActions,
            Consumer<Devis> onVoir,
            Consumer<Devis> onEdit,
            Consumer<Devis> onStatut,
            Consumer<Devis> onConvertir,
            Consumer<Devis> onDelete) {
        // Colonnes simples
        colNumero.setCellValueFactory(new PropertyValueFactory<>("numero"));
        colDateDevis.setCellValueFactory(new PropertyValueFactory<>("dateDevis"));
        colDateValidite.setCellValueFactory(new PropertyValueFactory<>("dateValidite"));
        colTotalHT.setCellValueFactory(new PropertyValueFactory<>("totalHT"));
        colTotalTTC.setCellValueFactory(new PropertyValueFactory<>("totalTTC"));

        centrerColonne(colNumero);
        centrerColonne(colDateDevis);
        centrerColonne(colDateValidite);

        // Colonne Client
        colClient.setCellValueFactory(data -> {
            Client c = data.getValue().getClient();
            return new SimpleStringProperty(c != null ? c.getNom() : "—");
        });
        centrerColonne(colClient);

        // Colonne Statut — pill colorée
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
                pill.setStyle(UIHelper.getPillStyleDevis(statut));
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

        // Colonne Actions — icônes
        colActions.setCellFactory(col -> new TableCell<>() {
            private final Button btnVoir = new Button();
            private final Button btnEdit = new Button();
            private final Button btnStatut = new Button();
            private final Button btnConvertir = new Button();
            private final Button btnDelete = new Button();
            private final HBox box = new HBox(5,
                    btnVoir, btnEdit, btnStatut, btnConvertir, btnDelete);

            private final String styleBase = """
                    -fx-background-color: #f8fafc;
                    -fx-background-radius: 8;
                    -fx-border-color: #e2e8f0;
                    -fx-border-radius: 8;
                    -fx-border-width: 1;
                    -fx-padding: 6 9;
                    -fx-cursor: hand;
                    """;

            private final String styleDisabled = """
                    -fx-background-color: #f1f5f9;
                    -fx-border-color: #e2e8f0;
                    -fx-border-radius: 8;
                    -fx-background-radius: 8;
                    -fx-border-width: 1;
                    -fx-padding: 6 9;
                    -fx-opacity: 0.5;
                    -fx-cursor: default;
                    """;

            {
                FontIcon iVoir = new FontIcon("mdi2e-eye-outline");
                FontIcon iEdit = new FontIcon("mdi2p-pencil-outline");
                FontIcon iStatut = new FontIcon("mdi2c-check-circle-outline");
                FontIcon iConvertir = new FontIcon("mdi2f-file-document-outline");
                FontIcon iDelete = new FontIcon("mdi2d-delete-outline");

                iVoir.setIconSize(16);
                iEdit.setIconSize(16);
                iStatut.setIconSize(16);
                iConvertir.setIconSize(16);
                iDelete.setIconSize(16);

                iVoir.setIconColor(javafx.scene.paint.Color.web("#3b82f6"));
                iEdit.setIconColor(javafx.scene.paint.Color.web("#6366f1"));
                iStatut.setIconColor(javafx.scene.paint.Color.web("#10b981"));
                iConvertir.setIconColor(javafx.scene.paint.Color.web("#f59e0b"));
                iDelete.setIconColor(javafx.scene.paint.Color.web("#ef4444"));

                btnVoir.setGraphic(iVoir);
                btnEdit.setGraphic(iEdit);
                btnStatut.setGraphic(iStatut);
                btnConvertir.setGraphic(iConvertir);
                btnDelete.setGraphic(iDelete);

                btnVoir.setTooltip(new Tooltip("Voir le devis"));
                btnEdit.setTooltip(new Tooltip("Modifier"));
                btnStatut.setTooltip(new Tooltip("Changer le statut"));
                btnConvertir.setTooltip(new Tooltip("Convertir en facture"));
                btnDelete.setTooltip(new Tooltip("Supprimer"));

                for (Button b : new Button[] { btnVoir, btnEdit, btnStatut, btnConvertir, btnDelete }) {
                    b.setStyle(styleBase);
                }

                // Effets hover
                appliquerHover(btnVoir, "#eef2ff", "#c7d2fe");
                appliquerHover(btnEdit, "#eef2ff", "#c7d2fe");
                appliquerHover(btnStatut, "#ecfdf5", "#a7f3d0");
                appliquerHover(btnConvertir, "#fffbeb", "#fde68a");
                appliquerHover(btnDelete, "#fef2f2", "#fecaca");

                box.setPadding(new Insets(4, 0, 4, 0));
                box.setAlignment(Pos.CENTER);

                btnVoir.setOnAction(e -> onVoir.accept(courant()));
                btnEdit.setOnAction(e -> onEdit.accept(courant()));
                btnStatut.setOnAction(e -> onStatut.accept(courant()));
                btnConvertir.setOnAction(e -> onConvertir.accept(courant()));
                btnDelete.setOnAction(e -> onDelete.accept(courant()));
            }

            private Devis courant() {
                return getTableView().getItems().get(getIndex());
            }

            private void appliquerHover(Button btn, String bgHover, String borderHover) {
                btn.setOnMouseEntered(e -> btn.setStyle(String.format("""
                        -fx-background-color: %s;
                        -fx-border-color: %s;
                        -fx-background-radius: 8;
                        -fx-border-radius: 8;
                        -fx-border-width: 1;
                        -fx-padding: 6 9;
                        -fx-cursor: hand;
                        """, bgHover, borderHover)));
                btn.setOnMouseExited(e -> {
                    if (!btn.isDisabled())
                        btn.setStyle(styleBase);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                    return;
                }
                Devis d = courant();
                boolean accepteOuRefuse = "Accepté".equals(d.getStatut())
                        || "Refusé".equals(d.getStatut());
                boolean estAccepte = "Accepté".equals(d.getStatut());

                btnEdit.setDisable(accepteOuRefuse);
                btnConvertir.setDisable(!estAccepte);

                if (btnEdit.isDisabled())
                    btnEdit.setStyle(styleDisabled);
                if (btnConvertir.isDisabled())
                    btnConvertir.setStyle(styleDisabled);

                setGraphic(box);
            }
        });
    }

    private <S, T> void centrerColonne(TableColumn<S, T> col) {
        col.setCellFactory(c -> {
            TableCell<S, T> cell = new TableCell<>() {
                @Override
                protected void updateItem(T item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty || item == null ? null : item.toString());
                }
            };
            cell.setAlignment(Pos.CENTER);
            return cell;
        });
    }

}

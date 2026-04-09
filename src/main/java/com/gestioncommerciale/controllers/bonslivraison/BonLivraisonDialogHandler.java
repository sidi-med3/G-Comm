
package com.gestioncommerciale.controllers.bonslivraison;

import com.gestioncommerciale.models.*;
import com.gestioncommerciale.services.BonLivraisonService;
import com.gestioncommerciale.services.FactureService;
import com.gestioncommerciale.controllers.shared.UIHelper;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import org.kordamp.ikonli.javafx.FontIcon;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class BonLivraisonDialogHandler {

    private final BonLivraisonService bonLivraisonService;
    private final FactureService factureService;
    private final Object cssContext;
    private final Consumer<Void> onRefresh;

    public BonLivraisonDialogHandler(
            BonLivraisonService bonLivraisonService,
            FactureService factureService,
            Object cssContext,
            Consumer<Void> onRefresh) {
        this.bonLivraisonService = bonLivraisonService;
        this.factureService = factureService;
        this.cssContext = cssContext;
        this.onRefresh = onRefresh;
    }

    public void ouvrirDialog(BonLivraison bonExistant) {
        boolean isEdit = (bonExistant != null);

        Dialog<BonLivraison> dialog = new Dialog<>();
        dialog.setTitle(isEdit ? "Modifier le bon de livraison" : "Nouveau bon de livraison");
        dialog.setHeaderText(null);
        appliquerCss(dialog.getDialogPane());
        dialog.getDialogPane().getStyleClass().add("dialog-pane");
        dialog.getDialogPane().setPrefWidth(680);
        dialog.getDialogPane().setPrefHeight(580);

        ComboBox<Facture> cbFacture = construireComboFacture();

        TextField tfAdresse = new TextField();
        tfAdresse.setPromptText("Adresse de livraison (optionnel)");
        tfAdresse.getStyleClass().add("form-field");
        tfAdresse.setPrefWidth(200);

        TextField tfDateLivraison = new TextField();
        tfDateLivraison.setPromptText("AAAA-MM-JJ (optionnel)");
        tfDateLivraison.getStyleClass().add("form-field");
        tfDateLivraison.setPrefWidth(140);

        TextField tfNotes = new TextField();
        tfNotes.setPromptText("Notes (optionnel)");
        tfNotes.getStyleClass().add("form-field");
        tfNotes.setPrefWidth(200);

        ObservableList<LigneBonLivraison> lignes = FXCollections.observableArrayList();
        TableView<LigneBonLivraison> tableLignes = construireTableLignes(lignes);

        cbFacture.valueProperty().addListener((obs, old, facture) -> {
            lignes.clear();
            if (facture != null) {
                lignes.addAll(bonLivraisonService.copierLignesDepuisFacture(facture));
                if (facture.getClient() != null
                        && facture.getClient().getAdresse() != null) {
                    tfAdresse.setText(facture.getClient().getAdresse()
                            + ", " + facture.getClient().getVille());
                }
            }
        });

        GridPane entete = new GridPane();
        entete.setHgap(12);
        entete.setVgap(10);
        entete.setPadding(new Insets(16, 16, 8, 16));
        entete.addRow(0,
                UIHelper.creerLabel("Facture *"), cbFacture,
                UIHelper.creerLabel("Date livraison"), tfDateLivraison);
        entete.addRow(1,
                UIHelper.creerLabel("Adresse"), tfAdresse);
        entete.addRow(2,
                UIHelper.creerLabel("Notes"), tfNotes);

        Label lblInfo = new Label(
                "ℹ Les lignes sont copiées automatiquement depuis la facture sélectionnée.");
        lblInfo.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b; -fx-padding: 0 0 4 4;");

        Label lblErreur = new Label();
        lblErreur.getStyleClass().add("login-error");
        lblErreur.setVisible(false);

        VBox content = new VBox(10,
                entete, new Separator(), lblInfo, tableLignes, lblErreur);
        content.setPadding(new Insets(10));
        dialog.getDialogPane().setContent(content);

        if (isEdit) {
            cbFacture.setValue(bonExistant.getFacture());
            cbFacture.setDisable(true); // on ne change pas la facture liée
            tfAdresse.setText(bonExistant.getAdressLivraison() != null
                    ? bonExistant.getAdressLivraison()
                    : "");
            tfDateLivraison.setText(bonExistant.getDateLivraison() != null
                    ? bonExistant.getDateLivraison()
                    : "");
            tfNotes.setText(bonExistant.getNotes() != null
                    ? bonExistant.getNotes()
                    : "");
            if (bonExistant.getLignes() != null) {
                lignes.setAll(bonExistant.getLignes());
            }
        }

        ButtonType btnSauvegarder = new ButtonType(
                isEdit ? "Enregistrer" : "Créer", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnAnnulerDialog = new ButtonType(
                "Annuler", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(btnSauvegarder, btnAnnulerDialog);
        ((Button) dialog.getDialogPane().lookupButton(btnSauvegarder))
                .getStyleClass().add("btn-primary");

        dialog.setResultConverter(bt -> {
            if (bt != btnSauvegarder)
                return null;
            lblErreur.setVisible(false);
            if (cbFacture.getValue() == null) {
                lblErreur.setText("La facture est obligatoire.");
                lblErreur.setVisible(true);
                return null;
            }
            BonLivraison bon = isEdit ? bonExistant : new BonLivraison();
            bon.setFacture(cbFacture.getValue());
            bon.setClient(cbFacture.getValue().getClient());
            bon.setAdressLivraison(tfAdresse.getText().trim());
            bon.setDateLivraison(tfDateLivraison.getText().trim());
            bon.setNotes(tfNotes.getText().trim());
            bon.setLignes(lignes);
            return bon;
        });
        Optional<BonLivraison> result = dialog.showAndWait();
        result.ifPresent(bon -> {
            boolean ok = isEdit
                    ? bonLivraisonService.modifier(bon)
                    : bonLivraisonService.creer(bon);
            if (ok) {
                onRefresh.accept(null);
                UIHelper.afficherAlerte(cssContext, Alert.AlertType.INFORMATION,
                        isEdit ? "Bon modifié avec succès."
                                : "Bon créé. Numéro : " + bon.getNumero());
            } else {
                UIHelper.afficherAlerte(cssContext, Alert.AlertType.ERROR,
                        "Opération échouée. Vérifiez qu'un BL n'existe pas déjà pour cette facture.");
            }
        });

    }

    public void afficherDetail(BonLivraison b) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Bon de livraison — " + b.getNumero());
        dialog.setHeaderText(null);
        appliquerCss(dialog.getDialogPane());
        dialog.getDialogPane().getStyleClass().add("dialog-pane-modern");
        dialog.getDialogPane().setPrefWidth(600);
        dialog.getDialogPane().setPrefHeight(520);

        VBox content = new VBox(20);
        content.setPadding(new Insets(24));
        content.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 16;");

        // Avatar client
        String cNom = b.getClient() != null ? b.getClient().getNom() : "?";
        StackPane avatarContainer = new StackPane();
        avatarContainer.setStyle("""
                -fx-background-color: linear-gradient(135deg, #3b82f6, #2563eb);
                -fx-background-radius: 28;
                -fx-min-width: 56px; -fx-min-height: 56px;
                -fx-max-width: 56px; -fx-max-height: 56px;
                """);
        Label avatar = new Label(cNom.length() >= 2
                ? String.valueOf(cNom.charAt(0)).toUpperCase()
                        + String.valueOf(cNom.charAt(1)).toUpperCase()
                : cNom.toUpperCase());
        avatar.setStyle(
                "-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: white;");
        avatarContainer.getChildren().add(avatar);

        VBox infosHeader = new VBox(4);
        Label lblNumero = new Label(b.getNumero());
        lblNumero.setStyle(
                "-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        Label lblClient = new Label("Client : " + cNom);
        lblClient.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");
        Label lblFacture = new Label("Facture : "
                + (b.getFacture() != null ? b.getFacture().getNumero() : "—"));
        lblFacture.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");
        infosHeader.getChildren().addAll(lblNumero, lblClient, lblFacture);

        HBox header = new HBox(16, avatarContainer, infosHeader);
        header.setAlignment(Pos.CENTER_LEFT);

        Label lblStatut = new Label(b.getStatus());
        lblStatut.setStyle(getPillStyle(b.getStatus()));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox headerRow = new HBox(header, spacer, lblStatut);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Separator sep = new Separator();

        // Infos
        GridPane infos = new GridPane();
        infos.setHgap(20);
        infos.setVgap(14);
        infos.addRow(0,
                creerInfoBox("mdi2c-calendar-outline", "#6366f1", "#eef2ff",
                        "Date : " + (b.getDateLivraison() != null ? b.getDateLivraison() : "—")),
                creerInfoBox("mdi2m-map-marker-outline", "#10b981", "#ecfdf5",
                        "Adresse : " + (b.getAdressLivraison() != null
                                && !b.getAdressLivraison().isBlank()
                                        ? b.getAdressLivraison()
                                        : "—")));
        if (b.getNotes() != null && !b.getNotes().isBlank()) {
            infos.addRow(1,
                    creerInfoBox("mdi2f-file-document-outline", "#8b5cf6", "#f3e8ff",
                            "Notes : " + b.getNotes()));
        }

        // Table lignes
        TableView<LigneBonLivraison> tbl = new TableView<>(
                FXCollections.observableArrayList(
                        b.getLignes() != null ? b.getLignes() : List.of()));
        tbl.setPrefHeight(180);
        tbl.setStyle("-fx-background-color: #f8fafc; -fx-background-radius: 12;");
        tbl.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<LigneBonLivraison, String> cp = new TableColumn<>("Produit");
        TableColumn<LigneBonLivraison, Integer> cq = new TableColumn<>("Qté");
        TableColumn<LigneBonLivraison, Double> ct = new TableColumn<>("Total");

        cp.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getProduit() != null
                        ? d.getValue().getProduit().getNom()
                        : "—"));
        cq.setCellValueFactory(new PropertyValueFactory<>("quantite"));
        ct.setCellValueFactory(new PropertyValueFactory<>("total"));
        ct.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : String.format("%.0f DT", v));
                setStyle("-fx-text-fill: #6366f1; -fx-font-weight: bold;");
            }
        });
        tbl.getColumns().addAll(cp, cq, ct);

        content.getChildren().addAll(headerRow, sep, infos, tbl);
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        Button closeBtn = (Button) dialog.getDialogPane().lookupButton(ButtonType.CLOSE);
        closeBtn.setStyle("""
                -fx-background-color: #f1f5f9; -fx-text-fill: #475569;
                -fx-font-size: 13px; -fx-font-weight: 600;
                -fx-cursor: hand; -fx-background-radius: 10; -fx-padding: 8 20;
                """);

        dialog.showAndWait();
    }

    private ComboBox<Facture> construireComboFacture() {
        List<Facture> factures = factureService.listerToutes().stream()
                .filter(f -> {
                    BonLivraison bl = bonLivraisonService.trouverParFacture(f.getId());
                    return bl == null;
                })
                .collect(Collectors.toList());
        ComboBox<Facture> cb = new ComboBox<>();
        cb.setItems(FXCollections.observableArrayList(factures));
        cb.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Facture f, boolean empty) {
                super.updateItem(f, empty);
                setText(empty || f == null ? ""
                        : f.getNumero()
                                + " — " + (f.getClient() != null ? f.getClient().getNom() : "")
                                + " (" + f.getStatut() + ")");
            }
        });
        cb.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Facture f, boolean empty) {
                super.updateItem(f, empty);
                setText(empty || f == null ? "" : f.getNumero());
            }
        });
        cb.getStyleClass().add("form-field");
        cb.setPrefWidth(240);
        return cb;
    }

    private TableView<LigneBonLivraison> construireTableLignes(
            ObservableList<LigneBonLivraison> lignes) {

        TableView<LigneBonLivraison> tbl = new TableView<>(lignes);
        tbl.setPrefHeight(180);
        tbl.setEditable(false);
        tbl.setStyle("-fx-background-color: #f8fafc; -fx-background-radius: 12;");
        tbl.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<LigneBonLivraison, String> colProd = new TableColumn<>("Produit");
        TableColumn<LigneBonLivraison, Integer> colQte = new TableColumn<>("Qté");
        TableColumn<LigneBonLivraison, Double> colTotal = new TableColumn<>("Total");

        colProd.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getProduit() != null
                        ? data.getValue().getProduit().getNom()
                        : "—"));
        colQte.setCellValueFactory(new PropertyValueFactory<>("quantite"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));

        colTotal.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : String.format("%.0f DT", v));
                setStyle("-fx-text-fill: #6366f1; -fx-font-weight: bold;");
            }
        });

        tbl.getColumns().addAll(colProd, colQte, colTotal);
        return tbl;
    }

    private HBox creerInfoBox(String icon, String couleur, String bg, String texte) {
        HBox box = new HBox(10);
        box.setAlignment(Pos.CENTER_LEFT);
        StackPane sp = new StackPane();
        sp.setStyle("-fx-background-color: " + bg
                + "; -fx-background-radius: 10; -fx-padding: 6;");
        FontIcon fi = new FontIcon(icon);
        fi.setIconSize(14);
        fi.setIconColor(javafx.scene.paint.Color.web(couleur));
        sp.getChildren().add(fi);
        Label lbl = new Label(texte);
        lbl.setStyle("-fx-font-size: 13px; -fx-text-fill: #1e293b;");
        box.getChildren().addAll(sp, lbl);
        return box;
    }

    private String getPillStyle(String statut) {
        return switch (statut) {
            case "En cours" -> "-fx-background-color: #eff6ff; -fx-text-fill: #2563eb;"
                    + "-fx-background-radius: 20; -fx-padding: 3 10;"
                    + "-fx-font-size: 11px; -fx-font-weight: bold;";
            case "Livré" -> "-fx-background-color: #ecfdf5; -fx-text-fill: #059669;"
                    + "-fx-background-radius: 20; -fx-padding: 3 10;"
                    + "-fx-font-size: 11px; -fx-font-weight: bold;";
            case "Annulé" -> "-fx-background-color: #fef2f2; -fx-text-fill: #dc2626;"
                    + "-fx-background-radius: 20; -fx-padding: 3 10;"
                    + "-fx-font-size: 11px; -fx-font-weight: bold;";
            default -> "-fx-background-color: #f1f5f9; -fx-text-fill: #64748b;"
                    + "-fx-background-radius: 20; -fx-padding: 3 10; -fx-font-size: 11px;";
        };
    }

    private void appliquerCss(DialogPane pane) {
        try {
            pane.getStylesheets().add(
                    cssContext.getClass()
                            .getResource("/com/gestioncommerciale/css/style.css")
                            .toExternalForm());
        } catch (Exception ignored) {
        }
    }

}
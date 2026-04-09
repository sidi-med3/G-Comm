package com.gestioncommerciale.controllers.factures;

import com.gestioncommerciale.models.Client;
import com.gestioncommerciale.models.Facture;
import com.gestioncommerciale.models.LigneFacture;
import com.gestioncommerciale.models.Produit;
import com.gestioncommerciale.services.ClientService;
import com.gestioncommerciale.services.FactureService;
import com.gestioncommerciale.services.ProduitService;
import com.gestioncommerciale.controllers.shared.UIHelper;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import org.kordamp.ikonli.javafx.FontIcon;

public class FactureDialogHandler {
    private final FactureService factureService;
    private final ClientService clientService;
    private final ProduitService produitService;
    private final Object cssContext; // utilisé pour charger le CSS
    private final Consumer<Void> onRefresh;

    public FactureDialogHandler(
            FactureService factureService,
            ClientService clientService,
            ProduitService produitService,
            Object cssContext,
            Consumer<Void> onRefresh) {
        this.factureService = factureService;
        this.clientService = clientService;
        this.produitService = produitService;
        this.cssContext = cssContext;
        this.onRefresh = onRefresh;
    }

    public void ouvrirDialog(Facture factureExistante) {
        boolean isEdit = (factureExistante != null);

        Dialog<Facture> dialog = new Dialog<>();
        dialog.setTitle(isEdit ? "Modifier la facture" : "Nouvelle facture");
        dialog.setHeaderText(null);
        appliquerCss(dialog.getDialogPane());
        dialog.getDialogPane().getStyleClass().add("dialog-pane");
        dialog.getDialogPane().setPrefWidth(720);
        dialog.getDialogPane().setPrefHeight(620);

        // Déclarés EN PREMIER — capturés dans les lambdas
        Label labelTotalHT = new Label("HT : 0 DT");
        Label labelTVA = new Label("TVA (20%) : 0 DT");
        Label labelTotalTTC = new Label("TTC : 0 DT");
        labelTotalHT.setStyle("-fx-text-fill: #64748b; -fx-font-size: 12px;");
        labelTVA.setStyle("-fx-text-fill: #64748b; -fx-font-size: 12px;");
        labelTotalTTC.setStyle(
                "-fx-text-fill: #6366f1; -fx-font-size: 15px; -fx-font-weight: bold;");

        ObservableList<LigneFacture> lignes = FXCollections.observableArrayList();

        // ── En-tête ──
        ComboBox<Client> cbClient = construireComboClient();
        TextField tfEcheance = new TextField();
        tfEcheance.setPromptText("AAAA-MM-JJ (optionnel)");
        tfEcheance.getStyleClass().add("form-field");
        tfEcheance.setPrefWidth(140);

        TextField tfNotes = new TextField();
        tfNotes.setPromptText("Notes (optionnel)");
        tfNotes.getStyleClass().add("form-field");
        tfNotes.setPrefWidth(200);

        // ── Table des lignes ──
        TableView<LigneFacture> tableLignes = construireTableLignes(
                lignes, labelTotalHT, labelTVA, labelTotalTTC);

        // ── Barre ajout ──
        TextField tfPrixUnitaire = new TextField();
        tfPrixUnitaire.setPromptText("0.00");
        tfPrixUnitaire.getStyleClass().add("form-field");
        tfPrixUnitaire.setPrefWidth(80);

        ComboBox<Produit> cbProduit = construireComboProduitsAvecListener(tfPrixUnitaire);

        TextField tfQte = new TextField("1");
        TextField tfRemise = new TextField("0");
        for (TextField tf : new TextField[] { tfQte, tfRemise }) {
            tf.getStyleClass().add("form-field");
            tf.setPrefWidth(60);
        }

        Button btnAjouterLigne = new Button("+ Ajouter");
        btnAjouterLigne.getStyleClass().add("btn-primary-pro");
        btnAjouterLigne.setStyle("""
                -fx-background-color: #6366f1;
                -fx-background-radius: 10;
                -fx-text-fill: white;
                -fx-font-size: 12px;
                -fx-font-weight: bold;
                -fx-cursor: hand;
                -fx-padding: 6 14;
                """);
        btnAjouterLigne.setOnAction(e -> ajouterLigne(
                cbProduit, tfQte, tfPrixUnitaire, tfRemise,
                lignes, labelTotalHT, labelTVA, labelTotalTTC));

        HBox barreAjout = new HBox(8,
                UIHelper.creerLabel("Produit"), cbProduit,
                UIHelper.creerLabel("Qte"), tfQte,
                UIHelper.creerLabel("PU"), tfPrixUnitaire,
                UIHelper.creerLabel("Remise %"), tfRemise,
                btnAjouterLigne);
        barreAjout.setAlignment(Pos.CENTER_LEFT);
        barreAjout.setPadding(new Insets(8, 0, 8, 0));

        HBox zoneTotaux = new HBox(24, labelTotalHT, labelTVA, labelTotalTTC);
        zoneTotaux.setAlignment(Pos.CENTER_RIGHT);
        zoneTotaux.setPadding(new Insets(8, 4, 0, 0));

        GridPane entete = new GridPane();
        entete.setHgap(12);
        entete.setVgap(10);
        entete.setPadding(new Insets(16, 16, 8, 16));
        entete.addRow(0, UIHelper.creerLabel("Client *"), cbClient,
                UIHelper.creerLabel("Echeance"), tfEcheance);
        entete.addRow(1, UIHelper.creerLabel("Notes"), tfNotes);

        Label lblErreur = new Label();
        lblErreur.getStyleClass().add("login-error");
        lblErreur.setVisible(false);

        VBox content = new VBox(10,
                entete, new Separator(), barreAjout, tableLignes, zoneTotaux, lblErreur);
        content.setPadding(new Insets(10));
        dialog.getDialogPane().setContent(content);

        // Pré-remplir si modification
        if (isEdit) {
            cbClient.setValue(factureExistante.getClient());
            tfEcheance.setText(factureExistante.getDateEcheance() != null
                    ? factureExistante.getDateEcheance()
                    : "");
            tfNotes.setText(factureExistante.getNotes() != null
                    ? factureExistante.getNotes()
                    : "");
            if (factureExistante.getLignes() != null) {
                lignes.addAll(factureExistante.getLignes());
                recalculerTotaux(lignes, labelTotalHT, labelTVA, labelTotalTTC);
            }
        }

        ButtonType btnSauvegarder = new ButtonType(
                isEdit ? "Enregistrer" : "Creer", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnAnnuler = new ButtonType("Annuler", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(btnSauvegarder, btnAnnuler);
        ((Button) dialog.getDialogPane().lookupButton(btnSauvegarder))
                .getStyleClass().add("btn-primary");

        dialog.setResultConverter(bt -> {
            if (bt != btnSauvegarder)
                return null;
            lblErreur.setVisible(false);
            lblErreur.setText("");
            if (cbClient.getValue() == null) {
                lblErreur.setText("Le client est obligatoire.");
                lblErreur.setVisible(true);
                return null;
            }
            if (lignes.isEmpty()) {
                lblErreur.setText("Ajoutez au moins une ligne.");
                lblErreur.setVisible(true);
                return null;
            }
            Facture f = isEdit ? factureExistante : new Facture();
            f.setClient(cbClient.getValue());
            f.setDateEcheance(tfEcheance.getText().trim());
            f.setNotes(tfNotes.getText().trim());
            f.setLignes(new ArrayList<>(lignes));
            return f;
        });

        Optional<Facture> result = dialog.showAndWait();
        result.ifPresent(f -> {
            boolean ok = isEdit
                    ? factureService.modifier(f)
                    : factureService.creer(f);
            if (ok) {
                onRefresh.accept(null);
                UIHelper.afficherAlerte(cssContext, Alert.AlertType.INFORMATION,
                        isEdit ? "Facture modifiee avec succes."
                                : "Facture creee. Numero : " + f.getNumero());
            } else {
                UIHelper.afficherAlerte(cssContext, Alert.AlertType.ERROR,
                        "Operation echouee. Verifiez le stock ou les donnees.");
            }
        });
    }

    public void afficherDetail(Facture f) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Facture — " + f.getNumero());
        dialog.setHeaderText(null);
        appliquerCss(dialog.getDialogPane());
        dialog.getDialogPane().getStyleClass().add("dialog-pane-modern");
        dialog.getDialogPane().setPrefWidth(620);
        dialog.getDialogPane().setPrefHeight(580);

        VBox content = new VBox(20);
        content.setPadding(new Insets(24));
        content.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 16;");

        // ── En-tête avec avatar client ──
        HBox header = new HBox(16);
        header.setAlignment(Pos.CENTER_LEFT);

        // Avatar client
        String clientName = f.getClient() != null ? f.getClient().getNom() : "?";
        StackPane avatarContainer = new StackPane();
        avatarContainer.setStyle("""
                -fx-background-color: linear-gradient(135deg, #6366f1, #4f46e5);
                -fx-background-radius: 28;
                -fx-min-width: 56px;
                -fx-min-height: 56px;
                -fx-max-width: 56px;
                -fx-max-height: 56px;
                """);

        Label avatar = new Label(
                clientName.length() >= 2
                        ? String.valueOf(clientName.charAt(0)).toUpperCase()
                                + String.valueOf(clientName.charAt(1)).toUpperCase()
                        : clientName.toUpperCase());
        avatar.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");
        avatarContainer.getChildren().add(avatar);

        VBox infosHeader = new VBox(6);
        Label lblNumero = new Label(f.getNumero());
        lblNumero.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        Label lblClient = new Label(
                f.getClient() != null ? "Client : " + f.getClient().getNom() : "—");
        lblClient.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");

        infosHeader.getChildren().addAll(lblNumero, lblClient);
        header.getChildren().addAll(avatarContainer, infosHeader);

        // Badge statut
        Label lblStatut = new Label(f.getStatut());
        lblStatut.setStyle(UIHelper.getPillStyleFacture(f.getStatut()));

        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);
        headerRow.getChildren().addAll(header, new Region(), lblStatut);
        HBox.setHgrow(new Region(), Priority.ALWAYS);

        // ── Séparateur ──
        Separator sep = new Separator();
        sep.setStyle("-fx-background-color: #e2e8f0;");

        // ── Grille d'informations modernisée ──
        GridPane infos = new GridPane();
        infos.setHgap(20);
        infos.setVgap(14);
        infos.setStyle("-fx-padding: 8 0 0 0;");

        // Date facture
        HBox dateBox = new HBox(10);
        dateBox.setAlignment(Pos.CENTER_LEFT);
        StackPane dateIcon = new StackPane();
        dateIcon.setStyle("-fx-background-color: #eef2ff; -fx-background-radius: 10; -fx-padding: 6;");
        FontIcon iconDate = new FontIcon("mdi2c-calendar-outline");
        iconDate.setIconSize(14);
        iconDate.setIconColor(javafx.scene.paint.Color.web("#6366f1"));
        dateIcon.getChildren().add(iconDate);
        Label dateVal = new Label(f.getDateFacture() != null ? f.getDateFacture() : "—");
        dateVal.setStyle("-fx-font-size: 13px; -fx-text-fill: #1e293b;");
        dateBox.getChildren().addAll(dateIcon, dateVal);

        // Date échéance
        HBox echeanceBox = new HBox(10);
        echeanceBox.setAlignment(Pos.CENTER_LEFT);
        StackPane echeanceIcon = new StackPane();
        echeanceIcon.setStyle("-fx-background-color: #fffbeb; -fx-background-radius: 10; -fx-padding: 6;");
        FontIcon iconEcheance = new FontIcon("mdi2c-clock-outline");
        iconEcheance.setIconSize(14);
        iconEcheance.setIconColor(javafx.scene.paint.Color.web("#f59e0b"));
        echeanceIcon.getChildren().add(iconEcheance);
        Label echeanceVal = new Label(f.getDateEcheance() != null ? f.getDateEcheance() : "—");
        echeanceVal.setStyle("-fx-font-size: 13px; -fx-text-fill: #1e293b;");
        echeanceBox.getChildren().addAll(echeanceIcon, echeanceVal);

        // Notes
        HBox notesBox = new HBox(10);
        notesBox.setAlignment(Pos.CENTER_LEFT);
        StackPane notesIcon = new StackPane();
        notesIcon.setStyle("-fx-background-color: #f3e8ff; -fx-background-radius: 10; -fx-padding: 6;");
        FontIcon iconNotes = new FontIcon("mdi2f-file-document-outline");
        iconNotes.setIconSize(14);
        iconNotes.setIconColor(javafx.scene.paint.Color.web("#8b5cf6"));
        notesIcon.getChildren().add(iconNotes);
        Label notesVal = new Label(f.getNotes() != null && !f.getNotes().isBlank() ? f.getNotes() : "—");
        notesVal.setStyle("-fx-font-size: 13px; -fx-text-fill: #1e293b;");
        notesBox.getChildren().addAll(notesIcon, notesVal);

        infos.addRow(0, dateBox, echeanceBox);
        infos.addRow(1, notesBox);

        // ── Table des lignes ──
        TableView<LigneFacture> tbl = new TableView<>(
                FXCollections.observableArrayList(f.getLignes() != null ? f.getLignes() : List.of()));
        tbl.setPrefHeight(200);
        tbl.setStyle("-fx-background-color: #f8fafc; -fx-background-radius: 12;");
        tbl.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<LigneFacture, String> cp = new TableColumn<>("Produit");
        TableColumn<LigneFacture, Integer> cq = new TableColumn<>("Qté");
        TableColumn<LigneFacture, Double> cpu = new TableColumn<>("P.U.");
        TableColumn<LigneFacture, Double> cr = new TableColumn<>("Remise %");
        TableColumn<LigneFacture, Double> ct = new TableColumn<>("Total");

        cp.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getProduit() != null ? data.getValue().getProduit().getNom() : "—"));
        cq.setCellValueFactory(new PropertyValueFactory<>("quantite"));
        cpu.setCellValueFactory(new PropertyValueFactory<>("prixUnitaire"));
        cr.setCellValueFactory(new PropertyValueFactory<>("remise"));
        ct.setCellValueFactory(new PropertyValueFactory<>("total"));

        ct.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : String.format("%.0f DT", v));
                setStyle("-fx-text-fill: #6366f1; -fx-font-weight: bold;");
            }
        });

        cp.setStyle("-fx-alignment: CENTER_LEFT;");
        cq.setStyle("-fx-alignment: CENTER;");
        cpu.setStyle("-fx-alignment: CENTER_RIGHT;");
        cr.setStyle("-fx-alignment: CENTER;");
        ct.setStyle("-fx-alignment: CENTER_RIGHT;");

        tbl.getColumns().addAll(cp, cq, cpu, cr, ct);

        // ── Totaux ──
        HBox totaux = new HBox(24);
        totaux.setAlignment(Pos.CENTER_RIGHT);
        totaux.setPadding(new Insets(12, 4, 0, 0));

        VBox totalBox = new VBox(4);
        totalBox.setAlignment(Pos.CENTER_RIGHT);
        totalBox.setStyle("-fx-background-color: #f8fafc; -fx-background-radius: 12; -fx-padding: 12 20;");

        Label lblHT = new Label("Total HT : " + String.format("%.0f DT", f.getTotalHT()));
        Label lblTVA = new Label("TVA (20%) : " + String.format("%.0f DT", f.getTva()));
        Label lblTTC = new Label("Total TTC : " + String.format("%.0f DT", f.getTotalTTC()));

        lblHT.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");
        lblTVA.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");
        lblTTC.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #6366f1;");

        totalBox.getChildren().addAll(lblHT, lblTVA, lblTTC);
        totaux.getChildren().add(totalBox);

        content.getChildren().addAll(headerRow, sep, infos, tbl, totaux);
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        // Style du bouton de fermeture
        Button closeBtn = (Button) dialog.getDialogPane().lookupButton(ButtonType.CLOSE);
        closeBtn.setStyle("""
                -fx-background-color: #f1f5f9;
                -fx-text-fill: #475569;
                -fx-font-size: 13px;
                -fx-font-weight: 600;
                -fx-cursor: hand;
                -fx-background-radius: 10;
                -fx-padding: 8 20;
                """);
        closeBtn.setOnMouseEntered(e -> closeBtn.setStyle("""
                -fx-background-color: #e2e8f0;
                -fx-text-fill: #1e293b;
                -fx-background-radius: 10;
                -fx-padding: 8 20;
                """));
        closeBtn.setOnMouseExited(e -> closeBtn.setStyle("""
                -fx-background-color: #f1f5f9;
                -fx-text-fill: #475569;
                -fx-background-radius: 10;
                -fx-padding: 8 20;
                """));

        dialog.showAndWait();
    }

    private ComboBox<Client> construireComboClient() {
        ComboBox<Client> cb = new ComboBox<>();
        cb.setItems(FXCollections.observableArrayList(clientService.listerTous()));
        cb.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Client c, boolean empty) {
                super.updateItem(c, empty);
                setText(empty || c == null ? "" : c.getNom() + " (" + c.getCode() + ")");
            }
        });
        cb.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Client c, boolean empty) {
                super.updateItem(c, empty);
                setText(empty || c == null ? "" : c.getNom() + " (" + c.getCode() + ")");
            }
        });
        cb.getStyleClass().add("form-field");
        cb.setPrefWidth(220);
        return cb;
    }

    private ComboBox<Produit> construireComboProduitsAvecListener(TextField tfPrix) {
        ComboBox<Produit> cb = new ComboBox<>();
        cb.setItems(FXCollections.observableArrayList(produitService.listerTous()));
        cb.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Produit p, boolean empty) {
                super.updateItem(p, empty);
                setText(empty || p == null ? ""
                        : p.getNom() + " (" + p.getReference() + ") — stock: " + p.getStock());
            }
        });
        cb.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Produit p, boolean empty) {
                super.updateItem(p, empty);
                setText(empty || p == null ? "" : p.getNom());
            }
        });
        cb.getStyleClass().add("form-field");
        cb.setPrefWidth(200);
        cb.valueProperty().addListener((obs, old, val) -> {
            if (val != null)
                tfPrix.setText(String.valueOf(val.getPrixVente()));
        });
        return cb;
    }

    private TableView<LigneFacture> construireTableLignes(
            ObservableList<LigneFacture> lignes,
            Label labelTotalHT, Label labelTVA, Label labelTotalTTC) {
        TableView<LigneFacture> tbl = new TableView<>(lignes);
        tbl.setPrefHeight(220);
        tbl.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 12;");
        tbl.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<LigneFacture, String> colProd = new TableColumn<>("Produit");
        TableColumn<LigneFacture, Integer> colQte = new TableColumn<>("Qte");
        TableColumn<LigneFacture, Double> colPU = new TableColumn<>("Prix Unit.");
        TableColumn<LigneFacture, Double> colRemise = new TableColumn<>("Remise %");
        TableColumn<LigneFacture, Double> colTotal = new TableColumn<>("Total");
        TableColumn<LigneFacture, Void> colSuppr = new TableColumn<>("");

        colProd.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getProduit() != null
                        ? data.getValue().getProduit().getNom()
                        : "—"));
        colQte.setCellValueFactory(new PropertyValueFactory<>("quantite"));
        colPU.setCellValueFactory(new PropertyValueFactory<>("prixUnitaire"));
        colRemise.setCellValueFactory(new PropertyValueFactory<>("remise"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));

        colTotal.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : String.format("%.0f DT", v));
                setStyle("-fx-text-fill: #6366f1; -fx-font-weight: bold;");
            }
        });

        colSuppr.setCellFactory(c -> new TableCell<>() {
            private final Button btn = new Button();
            {
                FontIcon icon = new FontIcon("mdi2d-delete-outline");
                icon.setIconSize(14);
                icon.setIconColor(javafx.scene.paint.Color.web("#ef4444"));
                btn.setGraphic(icon);
                // CHANGER : style moderne
                btn.setStyle("""
                        -fx-background-color: #fef2f2;
                        -fx-border-color: #fecaca;
                        -fx-border-radius: 8;
                        -fx-background-radius: 8;
                        -fx-padding: 6 10;
                        -fx-cursor: hand;
                        """);
                btn.setOnMouseEntered(e -> btn.setStyle("""
                        -fx-background-color: #fee2e2;
                        -fx-border-color: #fca5a5;
                        -fx-border-radius: 8;
                        -fx-background-radius: 8;
                        -fx-padding: 6 10;
                        -fx-cursor: hand;
                        """));
                btn.setOnMouseExited(e -> btn.setStyle("""
                        -fx-background-color: #fef2f2;
                        -fx-border-color: #fecaca;
                        -fx-border-radius: 8;
                        -fx-background-radius: 8;
                        -fx-padding: 6 10;
                        -fx-cursor: hand;
                        """));
                btn.setOnAction(e -> {
                    LigneFacture l = getTableView().getItems().get(getIndex());
                    lignes.remove(l);
                    recalculerTotaux(lignes, labelTotalHT, labelTVA, labelTotalTTC);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btn);
            }
        });
        tbl.getColumns().addAll(colProd, colQte, colPU, colRemise, colTotal, colSuppr);
        return tbl;
    }

    private void ajouterLigne(
            ComboBox<Produit> cbProduit,
            TextField tfQte, TextField tfPU, TextField tfRemise,
            ObservableList<LigneFacture> lignes,
            Label labelHT, Label labelTVA, Label labelTTC) {
        Produit produit = cbProduit.getValue();
        if (produit == null)
            return;
        try {
            int qte = Integer.parseInt(tfQte.getText().trim());
            double pu = Double.parseDouble(tfPU.getText().replace(",", ".").trim());
            double remise = Double.parseDouble(tfRemise.getText().replace(",", ".").trim());

            if (qte <= 0) {
                UIHelper.afficherAlerte(cssContext, Alert.AlertType.WARNING,
                        "La quantite doit etre > 0.");
                return;
            }
            if (remise < 0 || remise > 100) {
                UIHelper.afficherAlerte(cssContext, Alert.AlertType.WARNING,
                        "La remise doit etre entre 0 et 100.");
                return;
            }
            if (qte > produit.getStock()) {
                UIHelper.afficherAlerte(cssContext, Alert.AlertType.WARNING,
                        "Stock insuffisant pour " + produit.getNom()
                                + " (disponible : " + produit.getStock() + ")");
                return;
            }

            LigneFacture ligne = new LigneFacture();
            ligne.setProduit(produit);
            ligne.setQuantite(qte);
            ligne.setPrixUnitaire(pu);
            ligne.setRemise(remise);
            ligne.setTotal(qte * pu * (1 - remise / 100));
            lignes.add(ligne);

            recalculerTotaux(lignes, labelHT, labelTVA, labelTTC);

            cbProduit.setValue(null);
            tfQte.setText("1");
            tfPU.clear();
            tfRemise.setText("0");

        } catch (NumberFormatException ex) {
            UIHelper.afficherAlerte(cssContext, Alert.AlertType.WARNING,
                    "Quantite, prix et remise doivent etre des nombres valides.");
        }
    }

    private void recalculerTotaux(ObservableList<LigneFacture> lignes,
            Label lblHT, Label lblTVA, Label lblTTC) {
        double ht = lignes.stream().mapToDouble(LigneFacture::getTotal).sum();
        double tva = ht * 0.20;
        lblHT.setText(String.format("HT : %.0f DT", ht));
        lblTVA.setText(String.format("TVA (20%%) : %.0f DT", tva));
        lblTTC.setText(String.format("TTC : %.0f DT", ht + tva));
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

package com.gestioncommerciale.controllers.devis;

import com.gestioncommerciale.models.Client;
import com.gestioncommerciale.models.Devis;
import com.gestioncommerciale.models.LigneDevis;
import com.gestioncommerciale.models.Produit;
import com.gestioncommerciale.services.ClientService;
import com.gestioncommerciale.services.DevisService;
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
import org.kordamp.ikonli.javafx.FontIcon;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public class DevisDialogHandler {

    private final DevisService devisService;
    private final ClientService clientService;
    private final ProduitService produitService;
    private final Object cssContext;
    private final Consumer<Void> onRefresh;

    public DevisDialogHandler(
            DevisService devisService,
            ClientService clientService,
            ProduitService produitService,
            Object cssContext,
            Consumer<Void> onRefresh) {
        this.devisService = devisService;
        this.clientService = clientService;
        this.produitService = produitService;
        this.cssContext = cssContext;
        this.onRefresh = onRefresh;
    }

    // ── Dialog Créer / Modifier ──────────────────────────────────

    public void ouvrirDialog(Devis devisExistant) {
        boolean isEdit = (devisExistant != null);

        Dialog<Devis> dialog = new Dialog<>();
        dialog.setTitle(isEdit ? "Modifier le devis" : "Nouveau devis");
        dialog.setHeaderText(null);
        appliquerCss(dialog.getDialogPane());
        dialog.getDialogPane().getStyleClass().add("dialog-pane-modern");
        dialog.getDialogPane().setPrefWidth(720);
        dialog.getDialogPane().setPrefHeight(620);

        // Déclarés EN PREMIER — capturés dans les lambdas
        Label labelTotalHT = new Label("HT : 0 DT");
        Label labelTVA = new Label("TVA (20%) : 0 DT");
        Label labelTotalTTC = new Label("TTC : 0 DT");
        labelTotalHT.setStyle("-fx-text-fill: #64748b; -fx-font-size: 12px;");
        labelTVA.setStyle("-fx-text-fill: #64748b; -fx-font-size: 12px;");
        labelTotalTTC.setStyle(
                "-fx-text-fill: #6366f1; -fx-font-size: 16px; -fx-font-weight: bold;");

        ObservableList<LigneDevis> lignes = FXCollections.observableArrayList();

        // ── En-tête ──
        ComboBox<Client> cbClient = construireComboClient();
        TextField tfNotes = new TextField();
        tfNotes.setPromptText("Notes (optionnel)");
        tfNotes.getStyleClass().add("form-field");
        tfNotes.setPrefWidth(200);

        // ── Table des lignes ──
        TableView<LigneDevis> tableLignes = construireTableLignes(
                lignes, labelTotalHT, labelTVA, labelTotalTTC);

        // ── Barre d'ajout ──
        TextField tfPrixUnitaire = new TextField();
        tfPrixUnitaire.setPromptText("0.00");
        tfPrixUnitaire.getStyleClass().add("form-field");
        tfPrixUnitaire.setPrefWidth(80);

        ComboBox<Produit> cbProduit = construireComboProduitsAvecListener(tfPrixUnitaire);

        TextField tfQte = new TextField("1");
        TextField tfRemise = new TextField("0");
        for (TextField tf : new TextField[] { tfQte, tfRemise }) {
            tf.getStyleClass().add("form-field");
            tf.setPrefWidth(80);
        }

        Button btnAjouterLigne = new Button("+ Ajouter");
        btnAjouterLigne.setStyle("""
                -fx-background-color: #6366f1;
                -fx-background-radius: 10;
                -fx-text-fill: white;
                -fx-font-size: 12px;
                -fx-font-weight: bold;
                -fx-cursor: hand;
                -fx-padding: 6 16;
                """);
        btnAjouterLigne.setOnMouseEntered(e -> btnAjouterLigne.setStyle("""
                -fx-background-color: #4f46e5;
                -fx-background-radius: 10;
                -fx-text-fill: white;
                -fx-font-size: 12px;
                -fx-font-weight: bold;
                -fx-cursor: hand;
                -fx-padding: 6 16;
                """));
        btnAjouterLigne.setOnMouseExited(e -> btnAjouterLigne.setStyle("""
                -fx-background-color: #6366f1;
                -fx-background-radius: 10;
                -fx-text-fill: white;
                -fx-font-size: 12px;
                -fx-font-weight: bold;
                -fx-cursor: hand;
                -fx-padding: 6 16;
                """));
        btnAjouterLigne.setOnAction(e -> ajouterLigne(
                cbProduit, tfQte, tfPrixUnitaire, tfRemise,
                lignes, labelTotalHT, labelTVA, labelTotalTTC));

        HBox barreAjout = new HBox(10,
                UIHelper.creerLabel("Produit"), cbProduit,
                UIHelper.creerLabel("Qte"), tfQte,
                UIHelper.creerLabel("PU"), tfPrixUnitaire,
                UIHelper.creerLabel("Remise %"), tfRemise,
                btnAjouterLigne);
        barreAjout.setAlignment(Pos.CENTER_LEFT);
        barreAjout.setPadding(new Insets(12, 0, 12, 0));

        HBox zoneTotaux = new HBox(24, labelTotalHT, labelTVA, labelTotalTTC);
        zoneTotaux.setAlignment(Pos.CENTER_RIGHT);
        zoneTotaux.setPadding(new Insets(12, 4, 0, 0));

        GridPane entete = new GridPane();
        entete.setHgap(12);
        entete.setVgap(12);
        entete.setPadding(new Insets(20, 20, 12, 20));
        entete.addRow(0,
                UIHelper.creerLabel("Client *"), cbClient,
                UIHelper.creerLabel("Notes"), tfNotes);

        Label lblErreur = new Label();
        lblErreur.getStyleClass().add("login-error");
        lblErreur.setVisible(false);
        lblErreur.setStyle("-fx-text-fill: #ef4444; -fx-font-size: 11px;");

        Separator sep = new Separator();
        sep.setStyle("-fx-background-color: #e2e8f0;");

        VBox content = new VBox(12,
                entete, sep, barreAjout, tableLignes, zoneTotaux, lblErreur);
        content.setPadding(new Insets(12));
        dialog.getDialogPane().setContent(content);

        // Pré-remplir si modification
        if (isEdit) {
            cbClient.setValue(devisExistant.getClient());
            tfNotes.setText(devisExistant.getNotes() != null ? devisExistant.getNotes() : "");
            if (devisExistant.getLignes() != null) {
                lignes.addAll(devisExistant.getLignes());
                recalculerTotaux(lignes, labelTotalHT, labelTVA, labelTotalTTC);
            }
        }

        // Boutons
        ButtonType btnSauvegarder = new ButtonType(
                isEdit ? "Enregistrer" : "Creer", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnAnnuler = new ButtonType("Annuler", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(btnSauvegarder, btnAnnuler);

        Button saveBtn = (Button) dialog.getDialogPane().lookupButton(btnSauvegarder);
        saveBtn.setStyle("""
                -fx-background-color: #6366f1;
                -fx-background-radius: 10;
                -fx-text-fill: white;
                -fx-font-size: 13px;
                -fx-font-weight: bold;
                -fx-cursor: hand;
                -fx-padding: 8 20;
                """);

        Button cancelBtn = (Button) dialog.getDialogPane().lookupButton(btnAnnuler);
        cancelBtn.setStyle("""
                -fx-background-color: #f1f5f9;
                -fx-text-fill: #475569;
                -fx-font-size: 13px;
                -fx-font-weight: 600;
                -fx-cursor: hand;
                -fx-background-radius: 10;
                -fx-padding: 8 20;
                """);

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
            Devis d = isEdit ? devisExistant : new Devis();
            d.setClient(cbClient.getValue());
            d.setNotes(tfNotes.getText().trim());
            d.setLignes(new ArrayList<>(lignes));
            return d;
        });

        Optional<Devis> result = dialog.showAndWait();
        result.ifPresent(d -> {
            boolean ok = isEdit ? devisService.modifier(d) : devisService.creer(d);
            if (ok) {
                onRefresh.accept(null);
                UIHelper.afficherAlerte(cssContext, Alert.AlertType.INFORMATION,
                        isEdit ? "Devis modifie avec succes."
                                : "Devis cree avec succes. Numero : " + d.getNumero());
            } else {
                UIHelper.afficherAlerte(cssContext, Alert.AlertType.ERROR,
                        "Operation echouee. Verifiez les donnees.");
            }
        });
    }

    // ── Dialog Statut ────────────────────────────────────────────

    public void ouvrirDialogStatut(Devis d) {
        if (!"En attente".equals(d.getStatut())) {
            UIHelper.afficherAlerte(cssContext, Alert.AlertType.WARNING,
                    "Seul un devis \"En attente\" peut changer de statut.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Changer le statut");
        alert.setHeaderText("Devis " + d.getNumero());
        alert.setContentText("Choisissez la nouvelle action :");
        appliquerCss(alert.getDialogPane());

        ButtonType btnAccepter = new ButtonType("Accepter");
        ButtonType btnRefuser = new ButtonType("Refuser");
        ButtonType btnAnnuler = new ButtonType("Annuler", ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(btnAccepter, btnRefuser, btnAnnuler);

        alert.showAndWait().ifPresent(bt -> {
            boolean ok = false;
            if (bt == btnAccepter)
                ok = devisService.marquerAccepte(d.getId());
            else if (bt == btnRefuser)
                ok = devisService.marquerRefuse(d.getId());
            if (ok)
                onRefresh.accept(null);
        });
    }

    // ── Dialog Détail ────────────────────────────────────────────

    public void afficherDetail(Devis d) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Devis — " + d.getNumero());
        dialog.setHeaderText(null);
        appliquerCss(dialog.getDialogPane());
        dialog.getDialogPane().getStyleClass().add("dialog-pane");
        dialog.getDialogPane().setPrefWidth(580);

        VBox content = new VBox(14);
        content.setPadding(new Insets(20));

        Label lblNumero = new Label(d.getNumero());
        lblNumero.setStyle(
                "-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        Label lblClient = new Label(
                d.getClient() != null ? "Client : " + d.getClient().getNom() : "—");
        lblClient.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748b;");
        Label pillStatut = new Label(d.getStatut());
        pillStatut.setStyle(UIHelper.getPillStyleDevis(d.getStatut()));

        VBox header = new VBox(4, lblNumero, lblClient, pillStatut);

        GridPane dates = new GridPane();
        dates.setHgap(16);
        dates.setVgap(6);
        dates.addRow(0, UIHelper.creerLabelMuted("Date devis"),
                UIHelper.creerLabelValeur(d.getDateDevis()));
        dates.addRow(1, UIHelper.creerLabelMuted("Validite"),
                UIHelper.creerLabelValeur(d.getDateValidite()));
        dates.addRow(2, UIHelper.creerLabelMuted("Notes"),
                UIHelper.creerLabelValeur(d.getNotes()));

        TableView<LigneDevis> tbl = new TableView<>(
                FXCollections.observableArrayList(
                        d.getLignes() != null ? d.getLignes() : List.of()));
        tbl.setPrefHeight(180);
        tbl.setStyle("-fx-background-color: #f8fafc; -fx-background-radius: 12;");
        tbl.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<LigneDevis, String> cp = new TableColumn<>("Produit");
        TableColumn<LigneDevis, Integer> cq = new TableColumn<>("Qte");
        TableColumn<LigneDevis, Double> cpu = new TableColumn<>("P.U.");
        TableColumn<LigneDevis, Double> cr = new TableColumn<>("Remise");
        TableColumn<LigneDevis, Double> ct = new TableColumn<>("Total");

        cp.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getProduit() != null
                        ? data.getValue().getProduit().getNom()
                        : "—"));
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
        tbl.getColumns().addAll(cp, cq, cpu, cr, ct);

        HBox totaux = new HBox(24);
        totaux.setAlignment(Pos.CENTER_RIGHT);
        totaux.getChildren().addAll(
                UIHelper.creerLabelMuted("HT : " + String.format("%.0f DT", d.getTotalHT())),
                UIHelper.creerLabelMuted("TVA : " + String.format("%.0f DT", d.getTva())),
                new Label("TTC : " + String.format("%.0f DT", d.getTotalTTC())) {
                    {
                        setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #6366f1;");
                    }
                });

        content.getChildren().addAll(header, new Separator(), dates, tbl, totaux);
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.showAndWait();
    }

    // ── Privés ───────────────────────────────────────────────────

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
                        : p.getNom() + " (" + p.getReference() + ")");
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

    private TableView<LigneDevis> construireTableLignes(
            ObservableList<LigneDevis> lignes,
            Label labelTotalHT, Label labelTVA, Label labelTotalTTC) {
        TableView<LigneDevis> tbl = new TableView<>(lignes);
        tbl.setPrefHeight(220);
        tbl.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 12;");
        tbl.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<LigneDevis, String> colProduit = new TableColumn<>("Produit");
        TableColumn<LigneDevis, Integer> colQte = new TableColumn<>("Qte");
        TableColumn<LigneDevis, Double> colPU = new TableColumn<>("Prix Unit.");
        TableColumn<LigneDevis, Double> colRemise = new TableColumn<>("Remise %");
        TableColumn<LigneDevis, Double> colTotal = new TableColumn<>("Total");
        TableColumn<LigneDevis, Void> colSuppr = new TableColumn<>("");

        colProduit.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getProduit() != null
                        ? data.getValue().getProduit().getNom()
                        : "—"));
        colQte.setCellValueFactory(new PropertyValueFactory<>("quantite"));
        colQte.setStyle("-fx-alignment: CENTER;");
        colPU.setCellValueFactory(new PropertyValueFactory<>("prixUnitaire"));
        colPU.setStyle("-fx-alignment: CENTER_RIGHT;");
        colRemise.setCellValueFactory(new PropertyValueFactory<>("remise"));
        colRemise.setStyle("-fx-alignment: CENTER;");
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));
        colTotal.setStyle("-fx-alignment: CENTER_RIGHT;");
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
                String styleBtn = """
                        -fx-background-color: #fef2f2;
                        -fx-border-color: #fecaca;
                        -fx-border-radius: 8;
                        -fx-background-radius: 8;
                        -fx-padding: 6 10;
                        -fx-cursor: hand;
                        """;
                btn.setStyle(styleBtn);
                btn.setOnMouseEntered(e -> btn.setStyle("""
                        -fx-background-color: #fee2e2;
                        -fx-border-color: #fca5a5;
                        -fx-border-radius: 8;
                        -fx-background-radius: 8;
                        -fx-padding: 6 10;
                        -fx-cursor: hand;
                        """));
                btn.setOnMouseExited(e -> btn.setStyle(styleBtn));
                btn.setOnAction(e -> {
                    LigneDevis l = getTableView().getItems().get(getIndex());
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

        tbl.getColumns().addAll(colProduit, colQte, colPU, colRemise, colTotal, colSuppr);
        return tbl;
    }

    private void ajouterLigne(
            ComboBox<Produit> cbProduit,
            TextField tfQte, TextField tfPU, TextField tfRemise,
            ObservableList<LigneDevis> lignes,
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

            LigneDevis ligne = new LigneDevis();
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

    private void recalculerTotaux(ObservableList<LigneDevis> lignes,
            Label lblHT, Label lblTVA, Label lblTTC) {
        double ht = lignes.stream().mapToDouble(LigneDevis::getTotal).sum();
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

package com.gestioncommerciale.controllers.bonscommande;

import com.gestioncommerciale.models.BonCommande;
import com.gestioncommerciale.models.Fournisseur;
import com.gestioncommerciale.models.LigneBonCommande;
import com.gestioncommerciale.models.Produit;
import com.gestioncommerciale.services.BonCommandeService;
import com.gestioncommerciale.services.FournisseurService;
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

public class BonCommandeDialogHandler {
    private final BonCommandeService bonCommandeService;
    private final FournisseurService fournisseurService;
    private final ProduitService produitService;
    private final Object cssContext;
    private final Consumer<Void> onRefresh;

    public BonCommandeDialogHandler(
            BonCommandeService bonCommandeService,
            FournisseurService fournisseurService,
            ProduitService produitService,
            Object cssContext,
            Consumer<Void> onRefresh) {
        this.bonCommandeService = bonCommandeService;
        this.fournisseurService = fournisseurService;
        this.produitService = produitService;
        this.cssContext = cssContext;
        this.onRefresh = onRefresh;
    }

    public void ouvrirDialog(BonCommande bonExistant) {
        boolean isEdit = (bonExistant != null);

        Dialog<BonCommande> dialog = new Dialog<>();
        dialog.setTitle(isEdit ? "Modifier le bon de commande" : "Nouveau bon de commande");
        dialog.setHeaderText(null);
        appliquerCss(dialog.getDialogPane());
        dialog.getDialogPane().getStyleClass().add("dialog-pane");
        dialog.getDialogPane().setPrefWidth(720);
        dialog.getDialogPane().setPrefHeight(620);

        // Totaux
        Label labelTotalHT = new Label("HT : 0 DT");
        Label labelTVA = new Label("TVA (20%) : 0 DT");
        Label labelTotalTTC = new Label("TTC : 0 DT");
        labelTotalHT.setStyle("-fx-text-fill: #64748b; -fx-font-size: 12px;");
        labelTVA.setStyle("-fx-text-fill: #64748b; -fx-font-size: 12px;");
        labelTotalTTC.setStyle(
                "-fx-text-fill: #6366f1; -fx-font-size: 15px; -fx-font-weight: bold;");

        ObservableList<LigneBonCommande> lignes = FXCollections.observableArrayList();

        // ── En-tête ──
        ComboBox<Fournisseur> cbFournisseur = construireComboFournisseur();

        TextField tfDateLivraison = new TextField();
        tfDateLivraison.setPromptText("AAAA-MM-JJ (optionnel)");
        tfDateLivraison.getStyleClass().add("form-field");
        tfDateLivraison.setPrefWidth(150);

        TextField tfNotes = new TextField();
        tfNotes.setPromptText("Notes (optionnel)");
        tfNotes.getStyleClass().add("form-field");
        tfNotes.setPrefWidth(200);

        // ── Table des lignes ──
        TableView<LigneBonCommande> tableLignes = construireTableLignes(lignes, labelTotalHT, labelTVA, labelTotalTTC);

        // ── Barre ajout ──
        TextField tfPrixUnitaire = new TextField();
        tfPrixUnitaire.setPromptText("0.00");
        tfPrixUnitaire.getStyleClass().add("form-field");
        tfPrixUnitaire.setPrefWidth(90);

        ComboBox<Produit> cbProduit = construireComboProduitsAvecListener(tfPrixUnitaire);

        TextField tfQte = new TextField("1");
        tfQte.getStyleClass().add("form-field");
        tfQte.setPrefWidth(60);

        Button btnAjouterLigne = new Button("+ Ajouter");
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
                cbProduit, tfQte, tfPrixUnitaire,
                lignes, labelTotalHT, labelTVA, labelTotalTTC));

        HBox barreAjout = new HBox(8,
                UIHelper.creerLabel("Produit"), cbProduit,
                UIHelper.creerLabel("Qté"), tfQte,
                UIHelper.creerLabel("Prix U."), tfPrixUnitaire,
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
        entete.addRow(0,
                UIHelper.creerLabel("Fournisseur *"), cbFournisseur,
                UIHelper.creerLabel("Date livraison"), tfDateLivraison);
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
            cbFournisseur.setValue(bonExistant.getFournisseur());
            tfDateLivraison.setText(
                    bonExistant.getDateLivraison() != null ? bonExistant.getDateLivraison() : "");
            tfNotes.setText(bonExistant.getNotes() != null ? bonExistant.getNotes() : "");
            if (bonExistant.getLignes() != null) {
                lignes.addAll(bonExistant.getLignes());
                recalculerTotaux(lignes, labelTotalHT, labelTVA, labelTotalTTC);
            }
        }

        ButtonType btnSauvegarder = new ButtonType(
                isEdit ? "Enregistrer" : "Créer", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnAnnulerDialog = new ButtonType("Annuler", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(btnSauvegarder, btnAnnulerDialog);
        ((Button) dialog.getDialogPane().lookupButton(btnSauvegarder))
                .getStyleClass().add("btn-primary");

        dialog.setResultConverter(bt -> {
            if (bt != btnSauvegarder)
                return null;
            lblErreur.setVisible(false);
            if (cbFournisseur.getValue() == null) {
                lblErreur.setText("Le fournisseur est obligatoire.");
                lblErreur.setVisible(true);
                return null;
            }
            if (lignes.isEmpty()) {
                lblErreur.setText("Ajoutez au moins une ligne.");
                lblErreur.setVisible(true);
                return null;
            }
            BonCommande bon = isEdit ? bonExistant : new BonCommande();
            bon.setFournisseur(cbFournisseur.getValue());
            bon.setDateLivraison(tfDateLivraison.getText().trim());
            bon.setNotes(tfNotes.getText().trim());
            bon.setLignes(new ArrayList<>(lignes));
            return bon;
        });

        Optional<BonCommande> result = dialog.showAndWait();
        result.ifPresent(bon -> {
            boolean ok = isEdit
                    ? bonCommandeService.modifier(bon)
                    : bonCommandeService.creer(bon);
            if (ok) {
                onRefresh.accept(null);
                UIHelper.afficherAlerte(cssContext, Alert.AlertType.INFORMATION,
                        isEdit ? "Bon modifié avec succès."
                                : "Bon créé. Numéro : " + bon.getNumero());
            } else {
                UIHelper.afficherAlerte(cssContext, Alert.AlertType.ERROR,
                        "Opération échouée. Vérifiez les données.");
            }
        });
    }

    public void afficherDetail(BonCommande b) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Bon de commande — " + b.getNumero());
        dialog.setHeaderText(null);
        appliquerCss(dialog.getDialogPane());
        dialog.getDialogPane().getStyleClass().add("dialog-pane-modern");
        dialog.getDialogPane().setPrefWidth(620);
        dialog.getDialogPane().setPrefHeight(560);

        VBox content = new VBox(20);
        content.setPadding(new Insets(24));
        content.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 16;");

        // Avatar fournisseur
        String fNom = b.getFournisseur() != null ? b.getFournisseur().getNom() : "?";
        StackPane avatarContainer = new StackPane();
        avatarContainer.setStyle("""
                -fx-background-color: linear-gradient(135deg, #10b981, #059669);
                -fx-background-radius: 28;
                -fx-min-width: 56px; -fx-min-height: 56px;
                -fx-max-width: 56px; -fx-max-height: 56px;
                """);
        Label avatar = new Label(
                fNom.length() >= 2
                        ? String.valueOf(fNom.charAt(0)).toUpperCase()
                                + String.valueOf(fNom.charAt(1)).toUpperCase()
                        : fNom.toUpperCase());
        avatar.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: white;");
        avatarContainer.getChildren().add(avatar);

        VBox infosHeader = new VBox(6);
        Label lblNumero = new Label(b.getNumero());
        lblNumero.setStyle(
                "-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        Label lblFourn = new Label(
                b.getFournisseur() != null ? "Fournisseur : " + b.getFournisseur().getNom() : "—");
        lblFourn.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");
        infosHeader.getChildren().addAll(lblNumero, lblFourn);

        HBox header = new HBox(16, avatarContainer, infosHeader);
        header.setAlignment(Pos.CENTER_LEFT);

        Label lblStatut = new Label(b.getStatut());
        lblStatut.setStyle(getPillStyleBC(b.getStatut()));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox headerRow = new HBox(header, spacer, lblStatut);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Separator sep = new Separator();

        // Infos dates + notes
        GridPane infos = new GridPane();
        infos.setHgap(20);
        infos.setVgap(14);

        infos.addRow(0,
                creerInfoBox("mdi2c-calendar-outline", "#6366f1", "#eef2ff",
                        b.getDateCommande() != null ? b.getDateCommande() : "—"),
                creerInfoBox("mdi2t-truck-delivery-outline", "#10b981", "#ecfdf5",
                        b.getDateLivraison() != null ? b.getDateLivraison() : "—"));
        infos.addRow(1,
                creerInfoBox("mdi2f-file-document-outline", "#8b5cf6", "#f3e8ff",
                        b.getNotes() != null && !b.getNotes().isBlank() ? b.getNotes() : "—"));

        // Table lignes
        TableView<LigneBonCommande> tbl = new TableView<>(
                FXCollections.observableArrayList(
                        b.getLignes() != null ? b.getLignes() : List.of()));
        tbl.setPrefHeight(190);
        tbl.setStyle("-fx-background-color: #f8fafc; -fx-background-radius: 12;");
        tbl.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<LigneBonCommande, String> cp = new TableColumn<>("Produit");
        TableColumn<LigneBonCommande, Integer> cq = new TableColumn<>("Qté");
        TableColumn<LigneBonCommande, Double> cpu = new TableColumn<>("Prix U.");
        TableColumn<LigneBonCommande, Double> ct = new TableColumn<>("Total");

        cp.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getProduit() != null ? d.getValue().getProduit().getNom() : "—"));
        cq.setCellValueFactory(new PropertyValueFactory<>("quantite"));
        cpu.setCellValueFactory(new PropertyValueFactory<>("prixUnitaire"));
        ct.setCellValueFactory(new PropertyValueFactory<>("total"));
        ct.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : String.format("%.0f DT", v));
                setStyle("-fx-text-fill: #6366f1; -fx-font-weight: bold;");
            }
        });
        tbl.getColumns().addAll(cp, cq, cpu, ct);

        // Totaux
        VBox totalBox = new VBox(4);
        totalBox.setAlignment(Pos.CENTER_RIGHT);
        totalBox.setStyle(
                "-fx-background-color: #f8fafc; -fx-background-radius: 12; -fx-padding: 12 20;");
        Label lblHT = new Label("Total HT  : " + String.format("%.0f DT", b.getTotalHT()));
        Label lblTVA = new Label("TVA (20%) : " + String.format("%.0f DT", b.getTva()));
        Label lblTTC = new Label("Total TTC : " + String.format("%.0f DT", b.getTotalTTC()));
        lblHT.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");
        lblTVA.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");
        lblTTC.setStyle(
                "-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #6366f1;");
        totalBox.getChildren().addAll(lblHT, lblTVA, lblTTC);

        HBox totaux = new HBox(totalBox);
        totaux.setAlignment(Pos.CENTER_RIGHT);
        totaux.setPadding(new Insets(8, 4, 0, 0));

        content.getChildren().addAll(headerRow, sep, infos, tbl, totaux);
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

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

        dialog.showAndWait();
    }

    private ComboBox<Fournisseur> construireComboFournisseur() {
        ComboBox<Fournisseur> cb = new ComboBox<>();
        cb.setItems(FXCollections.observableArrayList(fournisseurService.listerTous()));
        cb.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Fournisseur f, boolean empty) {
                super.updateItem(f, empty);
                setText(empty || f == null ? "" : f.getNom() + " (" + f.getCode() + ")");
            }
        });
        cb.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Fournisseur f, boolean empty) {
                super.updateItem(f, empty);
                setText(empty || f == null ? "" : f.getNom() + " (" + f.getCode() + ")");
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
        // Pré-remplir le prix d'achat (pas de vente — c'est un bon de commande
        // fournisseur)
        cb.valueProperty().addListener((obs, old, val) -> {
            if (val != null)
                tfPrix.setText(String.valueOf(val.getPrixAchat()));
        });
        return cb;
    }

    private TableView<LigneBonCommande> construireTableLignes(
            ObservableList<LigneBonCommande> lignes,
            Label labelTotalHT, Label labelTVA, Label labelTotalTTC) {

        TableView<LigneBonCommande> tbl = new TableView<>(lignes);
        tbl.setPrefHeight(200);
        tbl.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 12;");
        tbl.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<LigneBonCommande, String> colProd = new TableColumn<>("Produit");
        TableColumn<LigneBonCommande, Integer> colQte = new TableColumn<>("Qté");
        TableColumn<LigneBonCommande, Double> colPU = new TableColumn<>("Prix U.");
        TableColumn<LigneBonCommande, Double> colTotal = new TableColumn<>("Total");
        TableColumn<LigneBonCommande, Void> colSuppr = new TableColumn<>("");

        colProd.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getProduit() != null
                        ? data.getValue().getProduit().getNom()
                        : "—"));
        colQte.setCellValueFactory(new PropertyValueFactory<>("quantite"));
        colPU.setCellValueFactory(new PropertyValueFactory<>("prixUnitaire"));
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
                btn.setStyle("""
                        -fx-background-color: #fef2f2;
                        -fx-border-color: #fecaca;
                        -fx-border-radius: 8;
                        -fx-background-radius: 8;
                        -fx-padding: 6 10;
                        -fx-cursor: hand;
                        """);
                btn.setOnAction(e -> {
                    LigneBonCommande l = getTableView().getItems().get(getIndex());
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

        tbl.getColumns().addAll(colProd, colQte, colPU, colTotal, colSuppr);
        return tbl;
    }

    private void ajouterLigne(
            ComboBox<Produit> cbProduit,
            TextField tfQte, TextField tfPU,
            ObservableList<LigneBonCommande> lignes,
            Label labelHT, Label labelTVA, Label labelTTC) {

        Produit produit = cbProduit.getValue();
        if (produit == null)
            return;
        try {
            int qte = Integer.parseInt(tfQte.getText().trim());
            double pu = Double.parseDouble(tfPU.getText().replace(",", ".").trim());

            if (qte <= 0) {
                UIHelper.afficherAlerte(cssContext, Alert.AlertType.WARNING,
                        "La quantité doit être > 0.");
                return;
            }
            if (pu < 0) {
                UIHelper.afficherAlerte(cssContext, Alert.AlertType.WARNING,
                        "Le prix unitaire ne peut pas être négatif.");
                return;
            }

            LigneBonCommande ligne = new LigneBonCommande();
            ligne.setProduit(produit);
            ligne.setQuantite(qte);
            ligne.setPrixUnitaire(pu);
            ligne.setTotal(qte * pu);
            lignes.add(ligne);

            recalculerTotaux(lignes, labelHT, labelTVA, labelTTC);

            cbProduit.setValue(null);
            tfQte.setText("1");
            tfPU.clear();

        } catch (NumberFormatException ex) {
            UIHelper.afficherAlerte(cssContext, Alert.AlertType.WARNING,
                    "Quantité et prix doivent être des nombres valides.");
        }
    }

    private void recalculerTotaux(ObservableList<LigneBonCommande> lignes,
            Label lblHT, Label lblTVA, Label lblTTC) {
        double ht = lignes.stream().mapToDouble(LigneBonCommande::getTotal).sum();
        double tva = ht * 0.20;
        lblHT.setText(String.format("HT : %.0f DT", ht));
        lblTVA.setText(String.format("TVA (20%%) : %.0f DT", tva));
        lblTTC.setText(String.format("TTC : %.0f DT", ht + tva));
    }

    private HBox creerInfoBox(String icon, String couleur, String bg, String valeur) {
        HBox box = new HBox(10);
        box.setAlignment(Pos.CENTER_LEFT);
        StackPane sp = new StackPane();
        sp.setStyle("-fx-background-color: " + bg
                + "; -fx-background-radius: 10; -fx-padding: 6;");
        FontIcon fi = new FontIcon(icon);
        fi.setIconSize(14);
        fi.setIconColor(javafx.scene.paint.Color.web(couleur));
        sp.getChildren().add(fi);
        Label lbl = new Label(valeur);
        lbl.setStyle("-fx-font-size: 13px; -fx-text-fill: #1e293b;");
        box.getChildren().addAll(sp, lbl);
        return box;
    }

    private String getPillStyleBC(String statut) {
        return switch (statut) {
            case "En attente" -> "-fx-background-color: #fffbeb; -fx-text-fill: #d97706;"
                    + "-fx-background-radius: 20; -fx-padding: 3 10;"
                    + "-fx-font-size: 11px; -fx-font-weight: bold;";
            case "Reçu" -> "-fx-background-color: #ecfdf5; -fx-text-fill: #059669;"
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

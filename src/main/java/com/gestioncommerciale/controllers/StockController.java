package com.gestioncommerciale.controllers;

import com.gestioncommerciale.models.Produit;
import com.gestioncommerciale.models.Categorie;
import com.gestioncommerciale.services.ProduitService;
import com.gestioncommerciale.services.CategorieService;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.geometry.Insets;

import java.util.List;
import java.util.Optional;

public class StockController {

    private final ProduitService produitService = new ProduitService();
    private final CategorieService categorieService = new CategorieService();

    // ══════════════════════════════════════════════════════════════
    // FXML — ONGLETS
    // ══════════════════════════════════════════════════════════════

    @FXML
    private TabPane tabPane;
    @FXML
    private Tab tabProduits;
    @FXML
    private Tab tabCategories;

    // ══════════════════════════════════════════════════════════════
    // FXML — PRODUITS : KPI labels
    // ══════════════════════════════════════════════════════════════

    @FXML
    private Label lblTotalProduits;
    @FXML
    private Label lblValeurStock;
    @FXML
    private Label lblAlertes;
    @FXML
    private Label lblCategories;

    // ══════════════════════════════════════════════════════════════
    // FXML — PRODUITS : barre de recherche / filtres
    // ══════════════════════════════════════════════════════════════

    @FXML
    private TextField searchProduit;
    @FXML
    private ComboBox<Categorie> filterCategorie;

    // ══════════════════════════════════════════════════════════════
    // FXML — PRODUITS : TableView
    // ══════════════════════════════════════════════════════════════

    @FXML
    private TableView<Produit> tableProduits;
    @FXML
    private TableColumn<Produit, String> colReference;
    @FXML
    private TableColumn<Produit, String> colNom;
    @FXML
    private TableColumn<Produit, String> colCategorie;
    @FXML
    private TableColumn<Produit, Double> colPrixAchat;
    @FXML
    private TableColumn<Produit, Double> colPrixVente;
    @FXML
    private TableColumn<Produit, Integer> colStock;
    @FXML
    private TableColumn<Produit, Integer> colSeuil;
    @FXML
    private TableColumn<Produit, String> colStatut;
    @FXML
    private TableColumn<Produit, Void> colActions;

    // ══════════════════════════════════════════════════════════════
    // FXML — CATEGORIES : TableView
    // ══════════════════════════════════════════════════════════════

    @FXML
    private TableView<Categorie> tableCategories;
    @FXML
    private TableColumn<Categorie, Integer> colCatId;
    @FXML
    private TableColumn<Categorie, String> colCatNom;
    @FXML
    private TableColumn<Categorie, Void> colCatActions;

    @FXML
    private TextField searchCategorie;

    // ══════════════════════════════════════════════════════════════
    // DONNÉES OBSERVABLES
    // ══════════════════════════════════════════════════════════════

    private ObservableList<Produit> produitsList = FXCollections.observableArrayList();
    private FilteredList<Produit> filteredProduits;

    private ObservableList<Categorie> categoriesList = FXCollections.observableArrayList();
    private FilteredList<Categorie> filteredCategories;

    // ══════════════════════════════════════════════════════════════
    // INITIALISATION
    // ══════════════════════════════════════════════════════════════

    @FXML
    public void initialize() {
        tableProduits.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tableCategories.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        configurerColonnesProduits();
        configurerColonnesCategories();
        configurerRechercheProduits();
        configurerRechercheCategories();
        chargerDonnees();
    }

    // ══════════════════════════════════════════════════════════════
    // CONFIGURATION DES COLONNES — PRODUITS
    // ══════════════════════════════════════════════════════════════

    private void configurerColonnesProduits() {
        colReference.setCellValueFactory(new PropertyValueFactory<>("reference"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrixAchat.setCellValueFactory(new PropertyValueFactory<>("prixAchat"));
        colPrixVente.setCellValueFactory(new PropertyValueFactory<>("prixVente"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));
        colSeuil.setCellValueFactory(new PropertyValueFactory<>("seuilAlerte"));

        centrerColonne(colReference);
        centrerColonne(colNom);
        centrerColonne(colCategorie);
        centrerColonne(colPrixAchat);
        centrerColonne(colPrixVente);
        centrerColonne(colStock);
        centrerColonne(colSeuil);
        centrerColonne(colStatut);

        // Colonne Catégorie (objet imbriqué)
        colCategorie.setCellValueFactory(data -> {
            Categorie cat = data.getValue().getCategorie();
            return new SimpleStringProperty(cat != null ? cat.getNom() : "—");
        });

        // Colonne Statut (calculée depuis stock vs seuil)
        colStatut.setCellValueFactory(data -> {
            Produit p = data.getValue();
            if (p.getStock() == 0)
                return new SimpleStringProperty("Rupture");
            if (p.getStock() <= p.getSeuilAlerte())
                return new SimpleStringProperty("Alerte");
            return new SimpleStringProperty("OK");
        });

        // Style de la cellule Statut
        colStatut.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String statut, boolean empty) {
                super.updateItem(statut, empty);

                // ✅ Toujours nettoyer en premier
                setText(null);
                setGraphic(null);
                getStyleClass().removeAll("pill-green", "pill-amber", "pill-red");

                if (empty || statut == null) {
                    return;
                }

                // ✅ Créer un Label séparé pour la pill (pas la cellule elle-même)
                Label pill = new Label(statut);
                pill.getStyleClass().add("table-cell-center");

                switch (statut) {
                    case "OK":
                        pill.getStyleClass().add("pill-green");
                        break;

                    case "Alerte":
                        pill.getStyleClass().add("pill-amber");
                        break;
                    case "Rupture":
                        pill.getStyleClass().add("pill-red");
                        break;
                }

                setGraphic(pill);
                setAlignment(javafx.geometry.Pos.CENTER);
            }
        });

        // Colonne Actions — Modifier / Supprimer
        colActions.setCellFactory(col -> new TableCell<>() {
            private final Button btnEdit = new Button("Modifier");
            private final Button btnDelete = new Button("Supprimer");
            private final HBox box = new HBox(6, btnEdit, btnDelete);

            {
                btnEdit.getStyleClass().add("btn-secondary");
                btnDelete.getStyleClass().add("btn-danger");
                btnEdit.setStyle("-fx-padding: 4 10; -fx-font-size: 11px;");
                btnDelete.setStyle("-fx-padding: 4 10; -fx-font-size: 11px;");
                box.setPadding(new Insets(4, 0, 4, 0));

                btnEdit.setOnAction(e -> {
                    Produit p = getTableView().getItems().get(getIndex());
                    ouvrirDialogProduit(p);
                });

                btnDelete.setOnAction(e -> {
                    Produit p = getTableView().getItems().get(getIndex());
                    confirmerSuppression(p);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });

        // Alignements
        colPrixAchat.setStyle("-fx-alignment: CENTER_RIGHT;");
        colPrixVente.setStyle("-fx-alignment: CENTER_RIGHT;");
        colStock.setStyle("-fx-alignment: CENTER;");
        colSeuil.setStyle("-fx-alignment: CENTER;");
        colStatut.setStyle("-fx-alignment: CENTER;");
    }

    // ══════════════════════════════════════════════════════════════
    // CONFIGURATION DES COLONNES — CATEGORIES
    // ══════════════════════════════════════════════════════════════

    private void configurerColonnesCategories() {
        colCatId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colCatNom.setCellValueFactory(new PropertyValueFactory<>("nom"));

        centrerColonne(colCatId);
        centrerColonne(colCatNom);

        colCatActions.setCellFactory(col -> new TableCell<>() {
            private final Button btnEdit = new Button("Modifier");
            private final Button btnDelete = new Button("Supprimer");
            private final HBox box = new HBox(6, btnEdit, btnDelete);

            {
                btnEdit.getStyleClass().add("btn-secondary");
                btnDelete.getStyleClass().add("btn-danger");
                btnEdit.setStyle("-fx-padding: 4 10; -fx-font-size: 11px;");
                btnDelete.setStyle("-fx-padding: 4 10; -fx-font-size: 11px;");
                box.setPadding(new Insets(4, 0, 4, 0));

                btnEdit.setOnAction(e -> {
                    Categorie c = getTableView().getItems().get(getIndex());
                    ouvrirDialogCategorie(c);
                });

                btnDelete.setOnAction(e -> {
                    Categorie c = getTableView().getItems().get(getIndex());
                    confirmerSuppressionCategorie(c);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });
    }

    // ══════════════════════════════════════════════════════════════
    // RECHERCHE / FILTRES — PRODUITS
    // ══════════════════════════════════════════════════════════════

    private void configurerRechercheProduits() {
        filteredProduits = new FilteredList<>(produitsList, p -> true);

        // Filtre texte
        searchProduit.textProperty().addListener((obs, old, val) -> appliquerFiltres());

        // Filtre catégorie
        filterCategorie.valueProperty().addListener((obs, old, val) -> appliquerFiltres());

        tableProduits.setItems(filteredProduits);
    }

    private void appliquerFiltres() {
        String texte = searchProduit.getText().toLowerCase().trim();
        Categorie catFil = filterCategorie.getValue();

        filteredProduits.setPredicate(p -> {
            boolean matchTexte = texte.isEmpty()
                    || p.getNom().toLowerCase().contains(texte)
                    || p.getReference().toLowerCase().contains(texte)
                    || (p.getDescription() != null && p.getDescription().toLowerCase().contains(texte));

            boolean matchCat = catFil == null
                    || catFil.getId() == 0 // "Toutes" sentinel
                    || (p.getCategorie() != null && p.getCategorie().getId() == catFil.getId());

            return matchTexte && matchCat;
        });
    }

    // ══════════════════════════════════════════════════════════════
    // RECHERCHE — CATEGORIES
    // ══════════════════════════════════════════════════════════════

    private void configurerRechercheCategories() {
        filteredCategories = new FilteredList<>(categoriesList, c -> true);

        searchCategorie.textProperty().addListener((obs, old, val) -> {
            String t = val.toLowerCase().trim();
            filteredCategories.setPredicate(c -> t.isEmpty() || c.getNom().toLowerCase().contains(t));
        });

        tableCategories.setItems(filteredCategories);
    }

    // ══════════════════════════════════════════════════════════════
    // CHARGEMENT DES DONNÉES
    // ══════════════════════════════════════════════════════════════

    private void chargerDonnees() {
        chargerProduits();
        chargerCategories();
        chargerKPI();
    }

    private void chargerProduits() {
        produitsList.setAll(produitService.listerTous());
    }

    private void chargerCategories() {
        List<Categorie> cats = categorieService.listerToutes();
        categoriesList.setAll(cats);

        // ComboBox filtre : ajouter "Toutes les catégories" en tête
        ObservableList<Categorie> filterItems = FXCollections.observableArrayList();
        Categorie toutes = new Categorie();
        toutes.setId(0);
        toutes.setNom("Toutes les categories");
        filterItems.add(toutes);
        filterItems.addAll(cats);
        filterCategorie.setItems(filterItems);
        filterCategorie.setValue(toutes);

        // Affichage dans la ComboBox
        filterCategorie.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Categorie c, boolean empty) {
                super.updateItem(c, empty);
                setText(empty || c == null ? "" : c.getNom());
            }
        });
        filterCategorie.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Categorie c, boolean empty) {
                super.updateItem(c, empty);
                setText(empty || c == null ? "" : c.getNom());
            }
        });
    }

    private void chargerKPI() {
        List<Produit> tous = produitService.listerTous();
        List<Produit> alertes = produitService.getProduitsStockFaible();
        List<Categorie> cats = categorieService.listerToutes();
        double valeur = produitService.calculerValeurTotaleStock();

        lblTotalProduits.setText(String.valueOf(tous.size()));
        lblValeurStock.setText(String.format("%.0f DT", valeur));
        lblAlertes.setText(String.valueOf(alertes.size()));
        lblCategories.setText(String.valueOf(cats.size()));
    }

    // ══════════════════════════════════════════════════════════════
    // ACTIONS — BOUTONS DU FXML
    // ══════════════════════════════════════════════════════════════

    /** Bouton "+ Nouveau produit" */
    @FXML
    public void handleNouveauProduit() {
        ouvrirDialogProduit(null);
    }

    /** Bouton "+ Nouvelle catégorie" */
    @FXML
    public void handleNouvelleCategorie() {
        ouvrirDialogCategorie(null);
    }

    /** Bouton "Actualiser" */
    @FXML
    public void handleActualiser() {
        chargerDonnees();
    }

    /** Bouton "Réinitialiser filtre" */
    @FXML
    public void handleResetFiltre() {
        searchProduit.clear();
        if (!filterCategorie.getItems().isEmpty()) {
            filterCategorie.setValue(filterCategorie.getItems().get(0));
        }
    }

    // ══════════════════════════════════════════════════════════════
    // DIALOG — PRODUIT (Ajouter / Modifier)
    // ══════════════════════════════════════════════════════════════

    private void ouvrirDialogProduit(Produit produitExistant) {
        boolean isEdit = (produitExistant != null);
        Dialog<Produit> dialog = new Dialog<>();
        dialog.setTitle(isEdit ? "Modifier le produit" : "Nouveau produit");
        dialog.setHeaderText(null);

        // Appliquer le style dark
        dialog.getDialogPane().getStylesheets().add(
                getClass().getResource("/com/gestioncommerciale/css/style.css").toExternalForm());
        dialog.getDialogPane().getStyleClass().add("dialog-pane");

        // ── Champs ──
        TextField tfReference = new TextField();
        TextField tfNom = new TextField();
        TextArea taNom = new TextArea();
        TextField tfDescription = new TextField();
        TextField tfPrixAchat = new TextField();
        TextField tfPrixVente = new TextField();
        TextField tfStock = new TextField();
        TextField tfSeuil = new TextField();
        ComboBox<Categorie> cbCategorie = new ComboBox<>();

        tfReference.setPromptText("ex: PRD-001");
        tfNom.setPromptText("Nom du produit");
        tfDescription.setPromptText("Description (optionnel)");
        tfPrixAchat.setPromptText("0.00");
        tfPrixVente.setPromptText("0.00");
        tfStock.setPromptText("0");
        tfSeuil.setPromptText("5");

        // Catégories dans la ComboBox
        ObservableList<Categorie> cats = FXCollections.observableArrayList(
                categorieService.listerToutes());
        cbCategorie.setItems(cats);
        cbCategorie.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Categorie c, boolean empty) {
                super.updateItem(c, empty);
                setText(empty || c == null ? "" : c.getNom());
            }
        });
        cbCategorie.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Categorie c, boolean empty) {
                super.updateItem(c, empty);
                setText(empty || c == null ? "" : c.getNom());
            }
        });

        // Pré-remplir si modification
        if (isEdit) {
            tfReference.setText(produitExistant.getReference());
            tfNom.setText(produitExistant.getNom());
            tfDescription.setText(produitExistant.getDescription());
            tfPrixAchat.setText(String.valueOf(produitExistant.getPrixAchat()));
            tfPrixVente.setText(String.valueOf(produitExistant.getPrixVente()));
            tfStock.setText(String.valueOf(produitExistant.getStock()));
            tfSeuil.setText(String.valueOf(produitExistant.getSeuilAlerte()));
            if (produitExistant.getCategorie() != null) {
                cats.stream()
                        .filter(c -> c.getId() == produitExistant.getCategorie().getId())
                        .findFirst()
                        .ifPresent(cbCategorie::setValue);
            }
        }

        // ── Layout ──
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        // Appliquer styles
        for (TextField tf : new TextField[] { tfReference, tfNom, tfDescription,
                tfPrixAchat, tfPrixVente, tfStock, tfSeuil }) {
            tf.getStyleClass().add("form-field");
            tf.setPrefWidth(200);
        }
        cbCategorie.getStyleClass().add("form-field");
        cbCategorie.setPrefWidth(200);

        Label lbRef = creerLabel("Reference");
        Label lbNom = creerLabel("Nom");
        Label lbDesc = creerLabel("Description");
        Label lbPA = creerLabel("Prix achat");
        Label lbPV = creerLabel("Prix vente");
        Label lbSt = creerLabel("Stock initial");
        Label lbSeuil = creerLabel("Seuil alerte");
        Label lbCat = creerLabel("Categorie");

        grid.addRow(0, lbRef, tfReference, lbNom, tfNom);
        grid.addRow(1, lbDesc, tfDescription);
        GridPane.setColumnSpan(tfDescription, 3);
        grid.addRow(2, lbPA, tfPrixAchat, lbPV, tfPrixVente);
        grid.addRow(3, lbSt, tfStock, lbSeuil, tfSeuil);
        grid.addRow(4, lbCat, cbCategorie);

        // Message d'erreur
        Label lblErreur = new Label();
        lblErreur.getStyleClass().add("login-error");
        lblErreur.setVisible(false);

        VBox content = new VBox(12, grid, lblErreur);
        content.setPadding(new Insets(10));
        dialog.getDialogPane().setContent(content);

        // ── Boutons ──
        ButtonType btnSauvegarder = new ButtonType(
                isEdit ? "Enregistrer" : "Ajouter",
                ButtonBar.ButtonData.OK_DONE);
        ButtonType btnAnnuler = new ButtonType("Annuler", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(btnSauvegarder, btnAnnuler);

        // Style des boutons
        Button okBtn = (Button) dialog.getDialogPane().lookupButton(btnSauvegarder);
        okBtn.getStyleClass().add("btn-primary");

        // ── Résultat ──
        dialog.setResultConverter(bt -> {
            if (bt != btnSauvegarder)
                return null;

            // Validation UI
            if (tfReference.getText().isBlank() || tfNom.getText().isBlank()) {
                lblErreur.setText("Reference et Nom sont obligatoires.");
                lblErreur.setVisible(true);
                return null;
            }
            if (cbCategorie.getValue() == null) {
                lblErreur.setText("Veuillez selectionner une categorie.");
                lblErreur.setVisible(true);
                return null;
            }

            Produit p = isEdit ? produitExistant : new Produit();
            p.setReference(tfReference.getText().trim());
            p.setNom(tfNom.getText().trim());
            p.setDescription(tfDescription.getText().trim());
            p.setCategorie(cbCategorie.getValue());

            try {
                p.setPrixAchat(Double.parseDouble(tfPrixAchat.getText().replace(",", ".")));
                p.setPrixVente(Double.parseDouble(tfPrixVente.getText().replace(",", ".")));
                p.setStock(Integer.parseInt(tfStock.getText().trim()));
                p.setSeuilAlerte(Integer.parseInt(tfSeuil.getText().trim()));
            } catch (NumberFormatException ex) {
                lblErreur.setText("Veuillez saisir des valeurs numeriques valides.");
                lblErreur.setVisible(true);
                return null;
            }
            return p;
        });

        Optional<Produit> result = dialog.showAndWait();
        result.ifPresent(p -> {
            boolean ok = isEdit
                    ? produitService.modifier(p)
                    : produitService.ajouter(p);

            if (ok) {
                chargerDonnees();
                afficherAlerte(Alert.AlertType.INFORMATION,
                        isEdit ? "Produit modifie avec succes." : "Produit ajoute avec succes.");
            } else {
                afficherAlerte(Alert.AlertType.ERROR,
                        "Operation echouee. Verifiez les donnees.");
            }
        });
    }

    // ══════════════════════════════════════════════════════════════
    // DIALOG — CATEGORIE (Ajouter / Modifier)
    // ══════════════════════════════════════════════════════════════

    private void ouvrirDialogCategorie(Categorie catExistante) {
        boolean isEdit = (catExistante != null);
        TextInputDialog dialog = new TextInputDialog(isEdit ? catExistante.getNom() : "");
        dialog.setTitle(isEdit ? "Modifier la categorie" : "Nouvelle categorie");
        dialog.setHeaderText(null);
        dialog.setContentText("Nom de la categorie :");

        dialog.getDialogPane().getStylesheets().add(
                getClass().getResource("/com/gestioncommerciale/css/style.css").toExternalForm());
        dialog.getDialogPane().getStyleClass().add("dialog-pane");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(nom -> {
            if (nom.isBlank()) {
                afficherAlerte(Alert.AlertType.WARNING, "Le nom ne peut pas etre vide.");
                return;
            }

            Categorie c = isEdit ? catExistante : new Categorie();
            c.setNom(nom.trim());

            boolean ok = isEdit
                    ? categorieService.modifier(c)
                    : categorieService.ajouter(c);

            if (ok) {
                chargerDonnees();
                afficherAlerte(Alert.AlertType.INFORMATION,
                        isEdit ? "Categorie modifiee." : "Categorie ajoutee.");
            } else {
                afficherAlerte(Alert.AlertType.ERROR,
                        "Operation echouee. Ce nom existe peut-etre deja.");
            }
        });
    }

    // ══════════════════════════════════════════════════════════════
    // CONFIRMATIONS DE SUPPRESSION
    // ══════════════════════════════════════════════════════════════

    private void confirmerSuppression(Produit p) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Supprimer le produit");
        confirm.setHeaderText(null);
        confirm.setContentText("Supprimer \"" + p.getNom() + "\" ? Cette action est irreversible.");
        confirm.getDialogPane().getStylesheets().add(
                getClass().getResource("/com/gestioncommerciale/css/style.css").toExternalForm());

        confirm.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                boolean ok = produitService.supprimer(p.getId());
                if (ok) {
                    chargerDonnees();
                    afficherAlerte(Alert.AlertType.INFORMATION, "Produit supprime.");
                } else {
                    afficherAlerte(Alert.AlertType.ERROR, "Suppression echouee.");
                }
            }
        });
    }

    private void confirmerSuppressionCategorie(Categorie c) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Supprimer la categorie");
        confirm.setHeaderText(null);
        confirm.setContentText("Supprimer \"" + c.getNom()
                + "\" ?\nImpossible si des produits y sont lies.");
        confirm.getDialogPane().getStylesheets().add(
                getClass().getResource("/com/gestioncommerciale/css/style.css").toExternalForm());

        confirm.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                boolean ok = categorieService.supprimer(c.getId());
                if (ok) {
                    chargerDonnees();
                    afficherAlerte(Alert.AlertType.INFORMATION, "Categorie supprimee.");
                } else {
                    afficherAlerte(Alert.AlertType.ERROR,
                            "Suppression impossible : des produits utilisent cette categorie.");
                }
            }
        });
    }

    // ══════════════════════════════════════════════════════════════
    // UTILITAIRES
    // ══════════════════════════════════════════════════════════════

    private Label creerLabel(String texte) {
        Label lbl = new Label(texte);
        lbl.getStyleClass().add("form-label");
        return lbl;
    }

    private void afficherAlerte(Alert.AlertType type, String message) {
        Alert alert = new Alert(type);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.getDialogPane().getStylesheets().add(
                getClass().getResource("/com/gestioncommerciale/css/style.css").toExternalForm());
        alert.showAndWait();
    }

    private <S, T> void centrerColonne(TableColumn<S, T> colonne) {
        colonne.setCellFactory(col -> {
            TableCell<S, T> cell = new TableCell<>() {
                @Override
                protected void updateItem(T item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                    } else {
                        setText(item.toString());
                    }
                }
            };
            cell.setAlignment(javafx.geometry.Pos.CENTER);
            cell.setStyle("-fx-alignment: CENTER;");
            return cell;
        });
    }
}

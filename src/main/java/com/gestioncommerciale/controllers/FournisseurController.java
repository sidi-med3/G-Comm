package com.gestioncommerciale.controllers;

import com.gestioncommerciale.models.Fournisseur;
import com.gestioncommerciale.models.BonCommande;
import com.gestioncommerciale.services.FournisseurService;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import org.kordamp.ikonli.javafx.FontIcon;

import java.util.List;
import java.util.Optional;

public class FournisseurController {

    private final FournisseurService fournisseurService = new FournisseurService();

    @FXML
    private Label lblTotalFournisseurs;
    @FXML
    private Label lblTotalAchats;
    @FXML
    private Label lblBonsEnAttente;
    @FXML
    private Label lblNouveauxFournisseurs;

    @FXML
    private TextField searchFournisseur;

    @FXML
    private TableView<Fournisseur> tableFournisseurs;
    @FXML
    private TableColumn<Fournisseur, String> colCode;
    @FXML
    private TableColumn<Fournisseur, String> colNom;
    @FXML
    private TableColumn<Fournisseur, String> colTelephone;
    @FXML
    private TableColumn<Fournisseur, String> colEmail;
    @FXML
    private TableColumn<Fournisseur, String> colVille;
    @FXML
    private TableColumn<Fournisseur, String> colDateCreation;
    @FXML
    private TableColumn<Fournisseur, Void> colActions;

    private ObservableList<Fournisseur> fournisseursList = FXCollections.observableArrayList();
    private FilteredList<Fournisseur> filteredFournisseurs;

    @FXML
    public void initialize() {
        configurerColonnes();
        configurerRecherche();
        tableFournisseurs.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        chargerDonnees();
    }

    private void configurerColonnes() {
        colCode.setCellValueFactory(new PropertyValueFactory<>("code"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colTelephone.setCellValueFactory(new PropertyValueFactory<>("telephone"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colVille.setCellValueFactory(new PropertyValueFactory<>("ville"));
        colDateCreation.setCellValueFactory(new PropertyValueFactory<>("dateCreation"));

        centrerColonne(colCode);
        centrerColonne(colNom);
        centrerColonne(colTelephone);
        centrerColonne(colEmail);
        centrerColonne(colVille);
        centrerColonne(colDateCreation);

        // Colonne Actions avec icônes
        colActions.setCellFactory(col -> new TableCell<>() {
            private final Button btnVoir = new Button();
            private final Button btnEdit = new Button();
            private final Button btnDelete = new Button();
            private final HBox box = new HBox(6, btnVoir, btnEdit, btnDelete);

            {
                FontIcon iconVoir = new FontIcon("mdi2e-eye-outline");
                FontIcon iconEdit = new FontIcon("mdi2p-pencil-outline");
                FontIcon iconDelete = new FontIcon("mdi2d-delete-outline");

                iconVoir.setIconSize(16);
                iconEdit.setIconSize(16);
                iconDelete.setIconSize(16);

                iconVoir.setIconColor(javafx.scene.paint.Color.web("#60a5fa"));
                iconEdit.setIconColor(javafx.scene.paint.Color.web("#a5b4fc"));
                iconDelete.setIconColor(javafx.scene.paint.Color.web("#f87171"));

                btnVoir.setGraphic(iconVoir);
                btnEdit.setGraphic(iconEdit);
                btnDelete.setGraphic(iconDelete);

                btnVoir.setTooltip(new Tooltip("Voir la fiche"));
                btnEdit.setTooltip(new Tooltip("Modifier"));
                btnDelete.setTooltip(new Tooltip("Supprimer"));

                String styleBase = """
                             -fx-background-color: #f1f5f9;
                            -fx-background-radius: 8;
                            -fx-border-color: #e2e8f0;
                            -fx-border-radius: 8;
                            -fx-border-width: 1;
                            -fx-padding: 6 8;
                            -fx-cursor: hand;
                        """;

                for (Button btn : new Button[] { btnVoir, btnEdit, btnDelete }) {
                    btn.setStyle(styleBase);
                }

                btnVoir.setOnMouseEntered(e -> btnVoir.setStyle("""
                        -fx-background-color: #eef2ff;
                        -fx-background-radius: 8;
                        -fx-border-color: #bfdbfe;
                        -fx-border-radius: 8;
                        -fx-border-width: 1;
                        -fx-padding: 6 8;
                        -fx-cursor: hand;
                        """));
                btnVoir.setOnMouseExited(e -> btnVoir.setStyle(styleBase));

                btnEdit.setOnMouseEntered(e -> btnEdit.setStyle("""
                        -fx-background-color: #eef2ff;
                        -fx-background-radius: 8;
                        -fx-border-color: #c7d2fe;
                        -fx-border-radius: 8;
                        -fx-border-width: 1;
                        -fx-padding: 6 8;
                        -fx-cursor: hand;
                        """));
                btnEdit.setOnMouseExited(e -> btnEdit.setStyle(styleBase));

                btnDelete.setOnMouseEntered(e -> btnDelete.setStyle("""
                        -fx-background-color: #fef2f2;
                        -fx-background-radius: 8;
                        -fx-border-color: #fecaca;
                        -fx-border-radius: 8;
                        -fx-border-width: 1;
                        -fx-padding: 6 8;
                        -fx-cursor: hand;
                        """));
                btnDelete.setOnMouseExited(e -> btnDelete.setStyle(styleBase));

                box.setPadding(new Insets(4, 0, 4, 0));
                box.setAlignment(Pos.CENTER);

                btnVoir.setOnAction(e -> {
                    Fournisseur f = getTableView().getItems().get(getIndex());
                    afficherDetailFournisseur(f);
                });
                btnEdit.setOnAction(e -> {
                    Fournisseur f = getTableView().getItems().get(getIndex());
                    ouvrirDialogFournisseur(f);
                });
                btnDelete.setOnAction(e -> {
                    Fournisseur f = getTableView().getItems().get(getIndex());
                    confirmerSuppression(f);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });
    }

    private void configurerRecherche() {
        filteredFournisseurs = new FilteredList<>(fournisseursList, f -> true);

        searchFournisseur.textProperty().addListener((obs, old, val) -> {
            String t = val.toLowerCase().trim();
            filteredFournisseurs.setPredicate(f -> {
                if (t.isEmpty())
                    return true;
                return f.getNom().toLowerCase().contains(t)
                        || (f.getCode() != null && f.getCode().toLowerCase().contains(t))
                        || (f.getTelephone() != null && f.getTelephone().contains(t))
                        || (f.getEmail() != null && f.getEmail().toLowerCase().contains(t))
                        || (f.getVille() != null && f.getVille().toLowerCase().contains(t));
            });
        });

        tableFournisseurs.setItems(filteredFournisseurs);
    }

    private void chargerDonnees() {
        fournisseursList.setAll(fournisseurService.listerTous());
        chargerKPI();
    }

    private void chargerKPI() {
        List<Fournisseur> tous = fournisseurService.listerTous();

        // Total fournisseurs
        lblTotalFournisseurs.setText(String.valueOf(tous.size()));

        // Total achats global
        double totalAchats = tous.stream()
                .mapToDouble(f -> fournisseurService.calculerTotalAchats(f.getId()))
                .sum();
        lblTotalAchats.setText(String.format("%.0f DT", totalAchats));

        // Bons en attente global
        long bonsEnAttente = tous.stream()
                .mapToLong(f -> fournisseurService.getBonsEnAttente(f.getId()).size())
                .sum();
        lblBonsEnAttente.setText(String.valueOf(bonsEnAttente));

        // Nouveaux fournisseurs ce mois-ci
        String moisCourant = java.time.LocalDate.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM"));
        long nouveaux = tous.stream()
                .filter(f -> f.getDateCreation() != null
                        && f.getDateCreation().startsWith(moisCourant))
                .count();
        lblNouveauxFournisseurs.setText(String.valueOf(nouveaux));
    }

    @FXML
    public void handleNouveauFournisseur() {
        ouvrirDialogFournisseur(null);
    }

    @FXML
    public void handleActualiser() {
        chargerDonnees();
    }

    @FXML
    public void handleResetRecherche() {
        searchFournisseur.clear();
    }

    private void ouvrirDialogFournisseur(Fournisseur fournisseurExistant) {
        boolean isEdit = (fournisseurExistant != null);

        Dialog<Fournisseur> dialog = new Dialog<>();
        dialog.setTitle(isEdit ? "Modifier le fournisseur" : "Nouveau fournisseur");
        dialog.setHeaderText(null);
        dialog.getDialogPane().getStylesheets().add(
                getClass().getResource("/com/gestioncommerciale/css/style.css").toExternalForm());
        dialog.getDialogPane().getStyleClass().add("dialog-pane");
        dialog.getDialogPane().setPrefWidth(520);

        // ── Champs ──
        TextField tfCode = new TextField();
        TextField tfNom = new TextField();
        TextField tfTelephone = new TextField();
        TextField tfEmail = new TextField();
        TextField tfAdresse = new TextField();
        TextField tfVille = new TextField();

        tfCode.setPromptText("ex: FRN-001");
        tfNom.setPromptText("Nom du fournisseur");
        tfTelephone.setPromptText("ex: +222 XX XX XX XX");
        tfEmail.setPromptText("email@exemple.com");
        tfAdresse.setPromptText("Adresse (optionnel)");
        tfVille.setPromptText("Ville (optionnel)");

        if (isEdit) {
            tfCode.setText(fournisseurExistant.getCode());
            tfNom.setText(fournisseurExistant.getNom());
            tfTelephone.setText(fournisseurExistant.getTelephone());
            tfEmail.setText(fournisseurExistant.getEmail());
            tfAdresse.setText(fournisseurExistant.getAdresse());
            tfVille.setText(fournisseurExistant.getVille());
        }

        // ── Layout ──
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        for (TextField tf : new TextField[] { tfCode, tfNom, tfTelephone,
                tfEmail, tfAdresse, tfVille }) {
            tf.getStyleClass().add("form-field");
            tf.setPrefWidth(210);
        }

        grid.addRow(0, creerLabel("Code"), tfCode,
                creerLabel("Nom *"), tfNom);
        grid.addRow(1, creerLabel("Telephone"), tfTelephone,
                creerLabel("Email"), tfEmail);
        grid.addRow(2, creerLabel("Adresse"), tfAdresse,
                creerLabel("Ville"), tfVille);

        Label lblErreur = new Label();
        lblErreur.getStyleClass().add("login-error");
        lblErreur.setVisible(false);
        lblErreur.setWrapText(true);

        VBox content = new VBox(12, grid, lblErreur);
        content.setPadding(new Insets(10));
        dialog.getDialogPane().setContent(content);

        // ── Boutons ──
        ButtonType btnSauvegarder = new ButtonType(
                isEdit ? "Enregistrer" : "Ajouter",
                ButtonBar.ButtonData.OK_DONE);
        ButtonType btnAnnuler = new ButtonType(
                "Annuler", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(btnSauvegarder, btnAnnuler);

        Button okBtn = (Button) dialog.getDialogPane().lookupButton(btnSauvegarder);
        okBtn.getStyleClass().add("btn-primary");

        // ── Résultat ──
        dialog.setResultConverter(bt -> {
            if (bt != btnSauvegarder)
                return null;

            if (tfNom.getText().isBlank()) {
                lblErreur.setText("Le nom est obligatoire.");
                lblErreur.setVisible(true);
                return null;
            }

            Fournisseur f = isEdit ? fournisseurExistant : new Fournisseur();
            f.setCode(tfCode.getText().trim());
            f.setNom(tfNom.getText().trim());
            f.setTelephone(tfTelephone.getText().trim());
            f.setEmail(tfEmail.getText().trim());
            f.setAdresse(tfAdresse.getText().trim());
            f.setVille(tfVille.getText().trim());
            return f;
        });

        Optional<Fournisseur> result = dialog.showAndWait();
        result.ifPresent(f -> {
            boolean ok = isEdit
                    ? fournisseurService.modifier(f)
                    : fournisseurService.ajouter(f);

            if (ok) {
                chargerDonnees();
                afficherAlerte(Alert.AlertType.INFORMATION,
                        isEdit ? "Fournisseur modifié avec succès."
                                : "Fournisseur ajouté avec succès.");
            } else {
                afficherAlerte(Alert.AlertType.ERROR,
                        "Opération échouée. Email ou téléphone déjà utilisé.");
            }
        });
    }

    private void afficherDetailFournisseur(Fournisseur f) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Fiche fournisseur — " + f.getNom());
        dialog.setHeaderText(null);
        dialog.getDialogPane().getStylesheets().add(
                getClass().getResource("/com/gestioncommerciale/css/style.css").toExternalForm());
        dialog.getDialogPane().getStyleClass().add("dialog-pane-modern");
        dialog.getDialogPane().setPrefWidth(520);
        dialog.getDialogPane().setPrefHeight(520);

        // Calculs
        double totalAchats = fournisseurService.calculerTotalAchats(f.getId());
        int nbBons = fournisseurService.getHistoriqueBonsCommande(f.getId()).size();
        int nbEnAttente = fournisseurService.getBonsEnAttente(f.getId()).size();

        VBox content = new VBox(20);
        content.setPadding(new Insets(24));
        content.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 16;");

        // En-tête avec initiales
        HBox header = new HBox(16);
        header.setAlignment(Pos.CENTER_LEFT);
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
                f.getNom().length() >= 2
                        ? String.valueOf(f.getNom().charAt(0)).toUpperCase()
                                + String.valueOf(f.getNom().charAt(1)).toUpperCase()
                        : f.getNom().toUpperCase());
        avatar.setStyle("""
                -fx-text-fill: #ffffff;
                -fx-font-size: 20px;
                -fx-font-weight: bold;
              
                """);
        avatarContainer.getChildren().add(avatar);

        VBox infosHeader = new VBox(6);
        Label lblNom = new Label(f.getNom());
       
        lblNom.setStyle(
                "-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        
        HBox codeBox = new HBox(6);
        Label lblCodeLabel = new Label("Code :");
        lblCodeLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b; -fx-font-weight: bold;");

        Label lblCode = new Label(f.getCode() != null ? f.getCode() : "—");
        lblCode.setStyle("-fx-font-size: 11px; -fx-text-fill: #6366f1; -fx-font-weight: 600;");
        codeBox.getChildren().addAll(lblCodeLabel, lblCode);

        infosHeader.getChildren().addAll(lblNom, codeBox);
        header.getChildren().addAll(avatarContainer, infosHeader);

        HBox statusBox = new HBox(8);
        statusBox.setAlignment(Pos.CENTER_RIGHT);
        statusBox.setStyle("""
            -fx-background-color: #f0fdf4;
            -fx-background-radius: 20;
            -fx-padding: 4 12;
            -fx-border-color: #bbf7d0;
            -fx-border-radius: 20;
            -fx-border-width: 1;
            """);
        
        // FontIcon statusIcon = new FontIcon("mdi2c-check-circle");
        // statusIcon.setIconSize(14);
        // statusIcon.setIconColor(javafx.scene.paint.Color.web("#10b981"));
        // Label statusLabel = new Label("Actif");
        // statusLabel.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #16a34a;");
        // statusBox.getChildren().addAll(statusIcon, statusLabel);

        HBox headerRow = new HBox();
        headerRow.setAlignment(Pos.CENTER_LEFT);
        headerRow.getChildren().addAll(header, new Region());
        HBox.setHgrow(new Region(), Priority.ALWAYS);

        Separator sep = new Separator();
        sep.setStyle("-fx-background-color: #1e2130;");

        GridPane infos = new GridPane();
        infos.setHgap(20);
        infos.setVgap(14);
        infos.setStyle("-fx-padding: 8 0 0 0;");


        HBox phoneBox = new HBox(10);
        phoneBox.setAlignment(Pos.CENTER_LEFT);
        StackPane phoneIcon = new StackPane();
        phoneIcon.setStyle("-fx-background-color: #eef2ff; -fx-background-radius: 10; -fx-padding: 6;");
        FontIcon iconPhone = new FontIcon("mdi2p-phone-outline");
        iconPhone.setIconSize(14);
        iconPhone.setIconColor(javafx.scene.paint.Color.web("#6366f1"));
        phoneIcon.getChildren().add(iconPhone);
        Label phoneVal = new Label(f.getTelephone() != null ? f.getTelephone() : "—");
        phoneVal.setStyle("-fx-font-size: 13px; -fx-text-fill: #1e293b;");
        phoneBox.getChildren().addAll(phoneIcon, phoneVal);

        // Email
        HBox emailBox = new HBox(10);
        emailBox.setAlignment(Pos.CENTER_LEFT);
        StackPane emailIcon = new StackPane();
        emailIcon.setStyle("-fx-background-color: #ecfdf5; -fx-background-radius: 10; -fx-padding: 6;");
        FontIcon iconEmail = new FontIcon("mdi2e-email-outline");
        iconEmail.setIconSize(14);
        iconEmail.setIconColor(javafx.scene.paint.Color.web("#10b981"));
        emailIcon.getChildren().add(iconEmail);
        Label emailVal = new Label(f.getEmail() != null ? f.getEmail() : "—");
        emailVal.setStyle("-fx-font-size: 13px; -fx-text-fill: #1e293b;");
        emailBox.getChildren().addAll(emailIcon, emailVal);

        // Ville
        HBox villeBox = new HBox(10);
        villeBox.setAlignment(Pos.CENTER_LEFT);
        StackPane villeIcon = new StackPane();
        villeIcon.setStyle("-fx-background-color: #fffbeb; -fx-background-radius: 10; -fx-padding: 6;");
        FontIcon iconVille = new FontIcon("mdi2m-map-marker-outline");
        iconVille.setIconSize(14);
        iconVille.setIconColor(javafx.scene.paint.Color.web("#f59e0b"));
        villeIcon.getChildren().add(iconVille);
        Label villeVal = new Label(f.getVille() != null ? f.getVille() : "—");
        villeVal.setStyle("-fx-font-size: 13px; -fx-text-fill: #1e293b;");
        villeBox.getChildren().addAll(villeIcon, villeVal);

        // Adresse
        HBox adresseBox = new HBox(10);
        adresseBox.setAlignment(Pos.CENTER_LEFT);
        StackPane adresseIcon = new StackPane();
        adresseIcon.setStyle("-fx-background-color: #f3e8ff; -fx-background-radius: 10; -fx-padding: 6;");
        FontIcon iconAdresse = new FontIcon("mdi2h-home-outline");
        iconAdresse.setIconSize(14);
        iconAdresse.setIconColor(javafx.scene.paint.Color.web("#8b5cf6"));
        adresseIcon.getChildren().add(iconAdresse);
        Label adresseVal = new Label(f.getAdresse() != null && !f.getAdresse().isBlank() ? f.getAdresse() : "—");
        adresseVal.setStyle("-fx-font-size: 13px; -fx-text-fill: #1e293b;");
        adresseBox.getChildren().addAll(adresseIcon, adresseVal);

        // Date inscription
        HBox dateBox = new HBox(10);
        dateBox.setAlignment(Pos.CENTER_LEFT);
        StackPane dateIcon = new StackPane();
        dateIcon.setStyle("-fx-background-color: #f1f5f9; -fx-background-radius: 10; -fx-padding: 6;");
        FontIcon iconDate = new FontIcon("mdi2c-calendar-outline");
        iconDate.setIconSize(14);
        iconDate.setIconColor(javafx.scene.paint.Color.web("#64748b"));
        dateIcon.getChildren().add(iconDate);
        Label dateVal = new Label(f.getDateCreation() != null ? f.getDateCreation() : "—");
        dateVal.setStyle("-fx-font-size: 13px; -fx-text-fill: #1e293b;");
        dateBox.getChildren().addAll(dateIcon, dateVal);

        infos.addRow(0, phoneBox, emailBox);
        infos.addRow(1, villeBox, adresseBox);
        infos.addRow(2, dateBox);

        // ── KPI Cards modernes ──
        HBox kpis = new HBox(16);
        kpis.setAlignment(Pos.CENTER);
        kpis.setPadding(new Insets(8, 0, 0, 0));

        // Carte Bons commande
        VBox card1 = new VBox(8);
        card1.setAlignment(Pos.CENTER);
        card1.setStyle("""
            -fx-background-color: #f8fafc;
            -fx-background-radius: 14;
            -fx-border-color: #e2e8f0;
            -fx-border-radius: 14;
            -fx-border-width: 1;
            -fx-padding: 14 20;
            -fx-pref-width: 130;
            """);
        StackPane card1Icon = new StackPane();
        card1Icon.setStyle("-fx-background-color: #eef2ff; -fx-background-radius: 10; -fx-padding: 6;");
        FontIcon iconCard1 = new FontIcon("mdi2f-file-document-outline");
        iconCard1.setIconSize(18);
        iconCard1.setIconColor(javafx.scene.paint.Color.web("#6366f1"));
        card1Icon.getChildren().add(iconCard1);
        Label card1Val = new Label(String.valueOf(nbBons));
        card1Val.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        Label card1Label = new Label("Bons commande");
        card1Label.setStyle("-fx-font-size: 10px; -fx-text-fill: #64748b;");
        card1.getChildren().addAll(card1Icon, card1Val, card1Label);

        // Carte Total achats
        VBox card2 = new VBox(8);
        card2.setAlignment(Pos.CENTER);
        card2.setStyle("""
            -fx-background-color: #f8fafc;
            -fx-background-radius: 14;
            -fx-border-color: #e2e8f0;
            -fx-border-radius: 14;
            -fx-border-width: 1;
            -fx-padding: 14 20;
            -fx-pref-width: 130;
            """);
        StackPane card2Icon = new StackPane();
        card2Icon.setStyle("-fx-background-color: #ecfdf5; -fx-background-radius: 10; -fx-padding: 6;");
        FontIcon iconCard2 = new FontIcon("mdi2c-currency-usd");
        iconCard2.setIconSize(18);
        iconCard2.setIconColor(javafx.scene.paint.Color.web("#10b981"));
        card2Icon.getChildren().add(iconCard2);
        Label card2Val = new Label(String.format("%.0f DT", totalAchats));
        card2Val.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        Label card2Label = new Label("Total achats");
        card2Label.setStyle("-fx-font-size: 10px; -fx-text-fill: #64748b;");
        card2.getChildren().addAll(card2Icon, card2Val, card2Label);

        // Carte En attente
        VBox card3 = new VBox(8);
        card3.setAlignment(Pos.CENTER);
        card3.setStyle("""
            -fx-background-color: #f8fafc;
            -fx-background-radius: 14;
            -fx-border-color: #e2e8f0;
            -fx-border-radius: 14;
            -fx-border-width: 1;
            -fx-padding: 14 20;
            -fx-pref-width: 130;
            """);
        StackPane card3Icon = new StackPane();
        card3Icon.setStyle("-fx-background-color: #fffbeb; -fx-background-radius: 10; -fx-padding: 6;");
        FontIcon iconCard3 = new FontIcon("mdi2c-clock-outline");
        iconCard3.setIconSize(18);
        iconCard3.setIconColor(javafx.scene.paint.Color.web("#f59e0b"));
        card3Icon.getChildren().add(iconCard3);
        Label card3Val = new Label(String.valueOf(nbEnAttente));
        card3Val.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        Label card3Label = new Label("En attente");
        card3Label.setStyle("-fx-font-size: 10px; -fx-text-fill: #64748b;");
        card3.getChildren().addAll(card3Icon, card3Val, card3Label);

        kpis.getChildren().addAll(card1, card2, card3);

        // ── Assemblage final ──
        content.getChildren().addAll(headerRow, sep, infos, kpis);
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
            -fx-font-size: 13px;
            -fx-font-weight: 600;
            -fx-cursor: hand;
            -fx-background-radius: 10;
            -fx-padding: 8 20;
            """));
        closeBtn.setOnMouseExited(e -> closeBtn.setStyle("""
            -fx-background-color: #f1f5f9;
            -fx-text-fill: #475569;
            -fx-font-size: 13px;
            -fx-font-weight: 600;
            -fx-cursor: hand;
            -fx-background-radius: 10;
            -fx-padding: 8 20;
            """));

        dialog.showAndWait();
    }

    private void confirmerSuppression(Fournisseur f) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Supprimer le fournisseur");
        confirm.setHeaderText(null);
        confirm.setContentText("Supprimer \"" + f.getNom()
                + "\" ?\nImpossible si ce fournisseur a des bons de commande.");
        confirm.getDialogPane().getStylesheets().add(
                getClass().getResource("/com/gestioncommerciale/css/style.css").toExternalForm());

        confirm.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                boolean ok = fournisseurService.supprimer(f.getId());
                if (ok) {
                    chargerDonnees();
                    afficherAlerte(Alert.AlertType.INFORMATION, "Fournisseur supprimé.");
                } else {
                    afficherAlerte(Alert.AlertType.ERROR,
                            "Suppression impossible : ce fournisseur a des bons de commande.");
                }
            }
        });
    }

    private Label creerLabel(String texte) {
        Label lbl = new Label(texte);
        lbl.getStyleClass().add("form-label");
        return lbl;
    }

    private Label creerLabelMuted(String texte) {
        Label lbl = new Label(texte);
        lbl.setStyle(
                "-fx-font-size: 11px; -fx-text-fill: #64748b; -fx-font-weight: bold;");
        lbl.setMinWidth(90);
        return lbl;
    }

    private Label creerLabelValeur(String texte) {
        Label lbl = new Label(texte != null && !texte.isBlank() ? texte : "—");
        lbl.setStyle("-fx-font-size: 13px; -fx-text-fill: #cbd5e1;");
        return lbl;
    }

    private VBox creerMiniKPI(String label, String valeur, String couleur) {
        VBox box = new VBox(4);
        box.setAlignment(Pos.CENTER);
        box.setStyle("""
                -fx-background-color: #1a1f2e;
                -fx-background-radius: 10;
                -fx-border-color: #1e2130;
                -fx-border-radius: 10;
                -fx-border-width: 1;
                -fx-padding: 12 16;
                """);
        HBox.setHgrow(box, Priority.ALWAYS);

        Label lblVal = new Label(valeur);
        lblVal.setStyle(
                "-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + couleur + ";");
        Label lblLbl = new Label(label);
        lblLbl.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");

        box.getChildren().addAll(lblVal, lblLbl);
        return box;
    }

    private void afficherAlerte(Alert.AlertType type, String message) {
        Alert alert = new Alert(type);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.getDialogPane().getStylesheets().add(
                getClass().getResource("/com/gestioncommerciale/css/style.css").toExternalForm());
        alert.showAndWait();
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

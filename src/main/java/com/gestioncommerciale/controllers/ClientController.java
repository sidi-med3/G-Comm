package com.gestioncommerciale.controllers;

import com.gestioncommerciale.models.Client;
import com.gestioncommerciale.services.ClientService;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;

import java.util.Optional;

import org.kordamp.ikonli.javafx.FontIcon;

public class ClientController {
    private final ClientService clientService = new ClientService();

    @FXML
    private Label lblTotalClients;
    @FXML
    private Label lblChiffreAffaires;
    @FXML
    private Label lblMontantImpaye;
    @FXML
    private Label lblNouveauxClients;

    @FXML
    private TextField searchClient;

    @FXML
    private TableView<Client> tableClients;
    @FXML
    private TableColumn<Client, String> colCode;
    @FXML
    private TableColumn<Client, String> colNom;
    @FXML
    private TableColumn<Client, String> colTelephone;
    @FXML
    private TableColumn<Client, String> colEmail;
    @FXML
    private TableColumn<Client, String> colVille;
    @FXML
    private TableColumn<Client, Double> colSolde;
    @FXML
    private TableColumn<Client, String> colDateCreation;
    @FXML
    private TableColumn<Client, Void> colActions;

    private ObservableList<Client> clientsList = FXCollections.observableArrayList();
    private FilteredList<Client> filteredClients;

    @FXML
    public void initialize() {
        configurerColonnes();
        configurerRecherche();
        tableClients.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        chargerDonnees();
    }

    private void configurerColonnes() {

        colCode.setCellValueFactory(new PropertyValueFactory<>("code"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colTelephone.setCellValueFactory(new PropertyValueFactory<>("telephone"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colVille.setCellValueFactory(new PropertyValueFactory<>("ville"));
        colSolde.setCellValueFactory(new PropertyValueFactory<>("solde"));
        colDateCreation.setCellValueFactory(new PropertyValueFactory<>("dateCreation"));

        centrerColonne(colCode);
        centrerColonne(colNom);
        centrerColonne(colTelephone);
        centrerColonne(colEmail);
        centrerColonne(colVille);
        centrerColonne(colDateCreation);

        colCode.setStyle("-fx-alignment: CENTER;");
        colNom.setStyle("-fx-alignment: CENTER;");
        colTelephone.setStyle("-fx-alignment: CENTER;");
        colEmail.setStyle("-fx-alignment: CENTER;");
        colVille.setStyle("-fx-alignment: CENTER;");
        colDateCreation.setStyle("-fx-alignment: CENTER;");

        colSolde.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double val, boolean empty) {
                super.updateItem(val, empty);
                if (empty || val == null) {
                    setText(null);
                    return;
                }
                setText(String.format("%.0f DT", val));
                // setAlignment(javafx.geometry.Pos.CENTER);
                if (val < 0) {
                    setStyle("-fx-text-fill: #fca5a5;");
                } else if (val > 0) {
                    setStyle("-fx-text-fill: #86efac;");
                } else {
                    setStyle("-fx-text-fill: #94a3b8;");
                }
            }

        });

        colActions.setCellFactory(col -> new TableCell<>() {
            private final Button btnEdit = new Button();
            private final Button btnDelete = new Button();
            private final Button btnVoir = new Button();
            private final HBox box = new HBox(6, btnVoir, btnEdit, btnDelete);

            {

                FontIcon iconVoir = new FontIcon("mdi2e-eye-outline");
                FontIcon iconEdit = new FontIcon("mdi2p-pencil-outline");
                FontIcon iconDelete = new FontIcon("mdi2d-delete-outline");

                iconVoir.setIconSize(16);
                iconEdit.setIconSize(16);
                iconDelete.setIconSize(16);

                iconVoir.setIconColor(javafx.scene.paint.Color.web("#0ea5e9"));
                iconEdit.setIconColor(javafx.scene.paint.Color.web("#6366f1"));
                iconDelete.setIconColor(javafx.scene.paint.Color.web("#ef4444"));

                btnVoir.setGraphic(iconVoir);
                btnEdit.setGraphic(iconEdit);
                btnDelete.setGraphic(iconDelete);
                // box.setPadding(new Insets(4, 0, 4, 0));
                // box.setAlignment(Pos.CENTER);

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
                        -fx-background-color: #eff6ff;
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
                    Client c = getTableView().getItems().get(getIndex());
                    afficherDetailClient(c);
                });

                btnEdit.setOnAction(e -> {
                    Client c = getTableView().getItems().get(getIndex());
                    ouvrirDialogClient(c);
                });

                btnDelete.setOnAction(e -> {
                    Client c = getTableView().getItems().get(getIndex());
                    confirmerSuppression(c);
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
        filteredClients = new FilteredList<>(clientsList, c -> true);
        searchClient.textProperty().addListener((obs, old, val) -> {
            String t = val.toLowerCase().trim();
            filteredClients.setPredicate(c -> {
                if (t.isEmpty())
                    return true;
                return c.getNom().toLowerCase().contains(t)
                        || (c.getCode() != null && c.getCode().toLowerCase().contains(t))
                        || (c.getTelephone() != null && c.getTelephone().contains(t))
                        || (c.getEmail() != null && c.getEmail().toLowerCase().contains(t))
                        || (c.getVille() != null && c.getVille().toLowerCase().contains(t));
            });
        });

        tableClients.setItems(filteredClients);

    }

    private void chargerDonnees() {
        clientsList.setAll(clientService.listerTous());
        chargerKPI();
    }

    private void chargerKPI() {
        var tous = clientService.listerTous();

        // Total clients
        lblTotalClients.setText(String.valueOf(tous.size()));

        // Chiffre d'affaires global
        double ca = tous.stream()
                .mapToDouble(c -> clientService.calculerChiffreAffaires(c.getId()))
                .sum();
        lblChiffreAffaires.setText(String.format("%.0f DT", ca));

        // Montant impayé global
        double impaye = tous.stream()
                .mapToDouble(c -> clientService.calculerMontantImpaye(c.getId()))
                .sum();
        lblMontantImpaye.setText(String.format("%.0f DT", impaye));

        // Nouveaux clients — ceux créés ce mois-ci
        String moisCourant = java.time.LocalDate.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM"));
        long nouveaux = tous.stream()
                .filter(c -> c.getDateCreation() != null
                        && c.getDateCreation().startsWith(moisCourant))
                .count();
        lblNouveauxClients.setText(String.valueOf(nouveaux));
    }

    @FXML
    public void handleNouveauClient() {
        ouvrirDialogClient(null);
    }

    @FXML
    public void handleActualiser() {
        chargerDonnees();
    }

    @FXML
    public void handleResetRecherche() {
        searchClient.clear();
    }

    private void ouvrirDialogClient(Client clientExistant) {
        boolean isEdit = (clientExistant != null);

        Dialog<Client> dialog = new Dialog<>();
        dialog.setTitle(isEdit ? "Modifier le client" : "Nouveau client");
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
        TextField tfSolde = new TextField();

        tfCode.setPromptText("ex: CLT-001");
        tfNom.setPromptText("Nom complet");
        tfTelephone.setPromptText("ex: +222 XX XX XX XX");
        tfEmail.setPromptText("email@exemple.com");
        tfAdresse.setPromptText("Adresse (optionnel)");
        tfVille.setPromptText("Ville (optionnel)");
        tfSolde.setPromptText("0");
        tfSolde.setText("0");

        // Pré-remplir si modification
        if (isEdit) {
            tfCode.setText(clientExistant.getCode());
            tfNom.setText(clientExistant.getNom());
            tfTelephone.setText(clientExistant.getTelephone());
            tfEmail.setText(clientExistant.getEmail());
            tfAdresse.setText(clientExistant.getAdresse());
            tfVille.setText(clientExistant.getVille());
            tfSolde.setText(String.valueOf(clientExistant.getSolde()));
        }

        // ── Layout ──
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        for (TextField tf : new TextField[] { tfCode, tfNom, tfTelephone,
                tfEmail, tfAdresse, tfVille, tfSolde }) {
            tf.getStyleClass().add("form-field");
            tf.setPrefWidth(210);
        }

        grid.addRow(0, creerLabel("Code"), tfCode,
                creerLabel("Nom *"), tfNom);
        grid.addRow(1, creerLabel("Telephone"), tfTelephone,
                creerLabel("Email"), tfEmail);
        grid.addRow(2, creerLabel("Adresse"), tfAdresse,
                creerLabel("Ville"), tfVille);
        grid.addRow(3, creerLabel("Solde (DT)"), tfSolde);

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

            Client c = isEdit ? clientExistant : new Client();
            c.setCode(tfCode.getText().trim());
            c.setNom(tfNom.getText().trim());
            c.setTelephone(tfTelephone.getText().trim());
            c.setEmail(tfEmail.getText().trim());
            c.setAdresse(tfAdresse.getText().trim());
            c.setVille(tfVille.getText().trim());

            try {
                c.setSolde(Double.parseDouble(
                        tfSolde.getText().replace(",", ".").trim()));
            } catch (NumberFormatException ex) {
                lblErreur.setText("Le solde doit être un nombre valide.");
                lblErreur.setVisible(true);
                return null;
            }

            return c;
        });

        Optional<Client> result = dialog.showAndWait();
        result.ifPresent(c -> {
            boolean ok = isEdit
                    ? clientService.modifier(c)
                    : clientService.ajouter(c);

            if (ok) {
                chargerDonnees();
                afficherAlerte(Alert.AlertType.INFORMATION,
                        isEdit ? "Client modifié avec succès."
                                : "Client ajouté avec succès.");
            } else {
                afficherAlerte(Alert.AlertType.ERROR,
                        "Opération échouée. Email ou téléphone déjà utilisé.");
            }
        });
    }

    private void afficherDetailClient(Client c) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Fiche client — " + c.getNom());
        dialog.setHeaderText(null);
        dialog.getDialogPane().getStylesheets().add(
                getClass().getResource("/com/gestioncommerciale/css/style.css").toExternalForm());
        dialog.getDialogPane().getStyleClass().add("dialog-pane");
        dialog.getDialogPane().setPrefWidth(480);

        // Calculs
        double ca = clientService.calculerChiffreAffaires(c.getId());
        double impaye = clientService.calculerMontantImpaye(c.getId());
        int nbFact = clientService.getHistoriqueFactures(c.getId()).size();

        // Layout
        VBox content = new VBox(16);
        content.setPadding(new Insets(20));

        // En-tête avec initiales
        HBox header = new HBox(14);
        header.setAlignment(Pos.CENTER_LEFT);

        Label avatar = new Label(
                c.getNom().length() >= 2
                        ? String.valueOf(c.getNom().charAt(0)).toUpperCase()
                                + String.valueOf(c.getNom().charAt(1)).toUpperCase()
                        : c.getNom().toUpperCase());
        avatar.setStyle("""
                -fx-background-color: #eef2ff;
                -fx-text-fill: #6366f1;
                -fx-font-size: 18px;
                -fx-font-weight: bold;
                -fx-background-radius: 50;
                -fx-min-width: 52px;
                -fx-min-height: 52px;
                -fx-max-width: 52px;
                -fx-max-height: 52px;
                -fx-alignment: CENTER;
                """);

        VBox infosHeader = new VBox(4);
        Label lblNom = new Label(c.getNom());
        Label lblCode = new Label(c.getCode() != null ? c.getCode() : "—");
        lblNom.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");
        lblCode.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b;");
        infosHeader.getChildren().addAll(lblNom, lblCode);
        header.getChildren().addAll(avatar, infosHeader);

        // Infos contact
        GridPane infos = new GridPane();
        infos.setHgap(16);
        infos.setVgap(8);
        infos.addRow(0, creerLabelMuted("Téléphone"),
                creerLabelValeur(c.getTelephone()));
        infos.addRow(1, creerLabelMuted("Email"),
                creerLabelValeur(c.getEmail()));
        infos.addRow(2, creerLabelMuted("Ville"),
                creerLabelValeur(c.getVille()));
        infos.addRow(3, creerLabelMuted("Adresse"),
                creerLabelValeur(c.getAdresse()));
        infos.addRow(4, creerLabelMuted("Inscrit le"),
                creerLabelValeur(c.getDateCreation()));

        // KPI financiers
        HBox kpis = new HBox(12);
        kpis.getChildren().addAll(
                creerMiniKPI("Factures", String.valueOf(nbFact), "#60a5fa"),
                creerMiniKPI("CA Total", String.format("%.0f DT", ca), "#86efac"),
                creerMiniKPI("Impayés", String.format("%.0f DT", impaye), "#fca5a5"));

        Separator sep = new Separator();
        sep.setStyle("-fx-background-color: #1e2130;");

        content.getChildren().addAll(header, sep, infos, kpis);
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        dialog.showAndWait();
    }

    private void confirmerSuppression(Client c) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Supprimer le client");
        confirm.setHeaderText(null);
        confirm.setContentText("Supprimer \"" + c.getNom()
                + "\" ?\nImpossible si ce client a des factures.");
        confirm.getDialogPane().getStylesheets().add(
                getClass().getResource("/com/gestioncommerciale/css/style.css").toExternalForm());

        confirm.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.OK) {
                boolean ok = clientService.supprimer(c.getId());
                if (ok) {
                    chargerDonnees();
                    afficherAlerte(Alert.AlertType.INFORMATION, "Client supprimé.");
                } else {
                    afficherAlerte(Alert.AlertType.ERROR,
                            "Suppression impossible : ce client a des factures.");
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
        lbl.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b; -fx-font-weight: bold;");
        lbl.setMinWidth(90);
        return lbl;
    }

    private Label creerLabelValeur(String texte) {
        Label lbl = new Label(texte != null && !texte.isBlank() ? texte : "—");
        lbl.setStyle("-fx-font-size: 13px; -fx-text-fill: #334155;");
        return lbl;
    }

    private VBox creerMiniKPI(String label, String valeur, String couleur) {
        VBox box = new VBox(4);
        box.setAlignment(Pos.CENTER);
        box.setStyle("""
                 -fx-background-color: #f8fafc;
                -fx-background-radius: 12;
                -fx-border-color: #e2e8f0;
                -fx-border-radius: 12;
                -fx-border-width: 1;
                -fx-padding: 14 20;
                """);
        box.setPrefWidth(130);
        HBox.setHgrow(box, Priority.ALWAYS);

        Label lblVal = new Label(valeur);
        lblVal.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: "
                + couleur + ";");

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

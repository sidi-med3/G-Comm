package com.gestioncommerciale.controllers;

import com.gestioncommerciale.models.Facture;
import com.gestioncommerciale.services.FactureService;
import com.gestioncommerciale.services.ClientService;
import com.gestioncommerciale.services.ProduitService;
import com.gestioncommerciale.controllers.factures.FactureActionHandler;
import com.gestioncommerciale.controllers.factures.FactureDialogHandler;
import com.gestioncommerciale.controllers.factures.FactureTableConfig;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;

public class FactureController {

    private final FactureService factureService = new FactureService();
    private final ClientService clientService = new ClientService();
    private final ProduitService produitService = new ProduitService();

    private FactureTableConfig tableConfig;
    private FactureDialogHandler dialogService;
    private FactureActionHandler actionService;

    @FXML
    private Label lblTotalFactures;
    @FXML
    private Label lblNonPayees;
    @FXML
    private Label lblPayees;
    @FXML
    private Label lblChiffreAffaires;

    @FXML
    private TextField searchFacture;
    @FXML
    private ComboBox<String> filterStatut;

    @FXML
    private TableView<Facture> tableFactures;
    @FXML
    private TableColumn<Facture, String> colNumero;
    @FXML
    private TableColumn<Facture, String> colClient;
    @FXML
    private TableColumn<Facture, String> colDateFacture;
    @FXML
    private TableColumn<Facture, String> colDateEcheance;
    @FXML
    private TableColumn<Facture, String> colStatut;
    @FXML
    private TableColumn<Facture, Double> colTotalHT;
    @FXML
    private TableColumn<Facture, Double> colTotalTTC;
    @FXML
    private TableColumn<Facture, Void> colActions;

    private final ObservableList<Facture> facturesList = FXCollections.observableArrayList();
    private FilteredList<Facture> filteredFactures;

    @FXML
    public void initialize() {
        dialogService = new FactureDialogHandler(
                factureService, clientService, produitService,
                this, v -> chargerDonnees());
        actionService = new FactureActionHandler(
                factureService, this, v -> chargerDonnees());
        tableConfig = new FactureTableConfig(tableFactures);

        configurerFiltreStatut();
        configurerColonnes();
        configurerRecherche();
        tableFactures.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        chargerDonnees();
    }

    private void configurerFiltreStatut() {
        filterStatut.setItems(FXCollections.observableArrayList(
                "Toutes", "Non payée", "Payée", "Annulée"));
        filterStatut.setValue("Toutes");
        filterStatut.valueProperty().addListener((obs, old, val) -> appliquerFiltres());
    }

    private void configurerColonnes() {
        tableConfig.configurer(
                colNumero, colClient, colDateFacture, colDateEcheance,
                colStatut, colTotalHT, colTotalTTC, colActions,
                dialogService::afficherDetail,
                dialogService::ouvrirDialog,
                actionService::confirmerPaiement,
                actionService::confirmerAnnulation,
                actionService::confirmerSuppression);
    }

    private void configurerRecherche() {
        filteredFactures = new FilteredList<>(facturesList, f -> true);
        searchFacture.textProperty().addListener((obs, old, val) -> appliquerFiltres());
        tableFactures.setItems(filteredFactures);
    }

    private void appliquerFiltres() {
        String texte = searchFacture.getText().toLowerCase().trim();
        String statut = filterStatut.getValue();
        filteredFactures.setPredicate(f -> {
            boolean matchTexte = texte.isEmpty()
                    || f.getNumero().toLowerCase().contains(texte)
                    || (f.getClient() != null
                            && f.getClient().getNom().toLowerCase().contains(texte));
            boolean matchStatut = "Toutes".equals(statut) || statut.equals(f.getStatut());
            return matchTexte && matchStatut;
        });
    }

    private void chargerDonnees() {
        List<Facture> toutes = factureService.listerToutes();
        facturesList.setAll(toutes);
        chargerKPI(toutes);
    }

    private void chargerKPI(List<Facture> toutes) {
        long nonPayees = toutes.stream()
                .filter(f -> "Non payée".equals(f.getStatut())).count();
        long payees = toutes.stream()
                .filter(f -> "Payée".equals(f.getStatut())).count();
        double ca = factureService.calculerChiffreAffaires();
        lblTotalFactures.setText(String.valueOf(toutes.size()));
        lblNonPayees.setText(String.valueOf(nonPayees));
        lblPayees.setText(String.valueOf(payees));
        lblChiffreAffaires.setText(String.format("%.0f DT", ca));
    }

    @FXML
    public void handleNouvelleFacture() {
        dialogService.ouvrirDialog(null);
    }

    @FXML
    public void handleActualiser() {
        chargerDonnees();
    }

    @FXML
    public void handleResetFiltres() {
        searchFacture.clear();
        filterStatut.setValue("Toutes");
    }

}

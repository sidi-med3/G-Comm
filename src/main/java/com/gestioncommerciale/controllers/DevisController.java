package com.gestioncommerciale.controllers;

import com.gestioncommerciale.models.Devis;
import com.gestioncommerciale.services.ClientService;
import com.gestioncommerciale.services.DevisService;
import com.gestioncommerciale.services.ProduitService;
import com.gestioncommerciale.controllers.devis.DevisActionHandler;
import com.gestioncommerciale.controllers.devis.DevisDialogHandler;
import com.gestioncommerciale.controllers.devis.DevisTableConfig;
 
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
 
import java.util.List;

public class DevisController {

     private final DevisService   devisService   = new DevisService();
    private final ClientService  clientService  = new ClientService();
    private final ProduitService produitService = new ProduitService();
    
    private DevisTableConfig   tableConfig;
    private DevisDialogHandler dialogHandler;
    private DevisActionHandler actionHandler;
 
    // ── FXML — KPI ───────────────────────────────────────────────
    @FXML private Label lblTotalDevis;
    @FXML private Label lblEnAttente;
    @FXML private Label lblAcceptes;
    @FXML private Label lblExpires;
 
    // ── FXML — Filtres ───────────────────────────────────────────
    @FXML private TextField        searchDevis;
    @FXML private ComboBox<String> filterStatut;
 
    // ── FXML — TableView ─────────────────────────────────────────
    @FXML private TableView<Devis>              tableDevis;
    @FXML private TableColumn<Devis, String>    colNumero;
    @FXML private TableColumn<Devis, String>    colClient;
    @FXML private TableColumn<Devis, String>    colDateDevis;
    @FXML private TableColumn<Devis, String>    colDateValidite;
    @FXML private TableColumn<Devis, String>    colStatut;
    @FXML private TableColumn<Devis, Double>    colTotalHT;
    @FXML private TableColumn<Devis, Double>    colTotalTTC;
    @FXML private TableColumn<Devis, Void>      colActions;
 
    // ── Données ──────────────────────────────────────────────────
    private final ObservableList<Devis> devisList      = FXCollections.observableArrayList();
    private FilteredList<Devis>         filteredDevis;
 
    // ════════════════════════════════════════════════════════════
    // INITIALISATION
    // ════════════════════════════════════════════════════════════
 
    @FXML
    public void initialize() {
        devisService.verifierEtMarquerExpires();
 
        dialogHandler = new DevisDialogHandler(
            devisService, clientService, produitService,
            this, v -> chargerDonnees()
        );
        actionHandler = new DevisActionHandler(
            devisService, this, v -> chargerDonnees()
        );
        tableConfig = new DevisTableConfig(tableDevis);
 
        configurerFiltreStatut();
        configurerColonnes();
        configurerRecherche();
        tableDevis.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );
        chargerDonnees();
    }
 
    // ── Filtre statut ────────────────────────────────────────────
 
    private void configurerFiltreStatut() {
        filterStatut.setItems(FXCollections.observableArrayList(
            "Tous", "En attente", "Accepté", "Refusé", "Expiré"
        ));
        filterStatut.setValue("Tous");
        filterStatut.valueProperty().addListener((obs, old, val) -> appliquerFiltres());
    }
 
    // ── Colonnes — délégué à DevisTableConfig ────────────────────
 
    private void configurerColonnes() {
        tableConfig.configurer(
            colNumero, colClient, colDateDevis, colDateValidite,
            colStatut, colTotalHT, colTotalTTC, colActions,
            dialogHandler::afficherDetail,
            dialogHandler::ouvrirDialog,
            dialogHandler::ouvrirDialogStatut,
            actionHandler::confirmerConversion,
            actionHandler::confirmerSuppression
        );
    }
 
    // ── Recherche ────────────────────────────────────────────────
 
    private void configurerRecherche() {
        filteredDevis = new FilteredList<>(devisList, d -> true);
        searchDevis.textProperty().addListener((obs, old, val) -> appliquerFiltres());
        tableDevis.setItems(filteredDevis);
    }
 
    private void appliquerFiltres() {
        String texte  = searchDevis.getText().toLowerCase().trim();
        String statut = filterStatut.getValue();
        filteredDevis.setPredicate(d -> {
            boolean matchTexte = texte.isEmpty()
                || d.getNumero().toLowerCase().contains(texte)
                || (d.getClient() != null
                    && d.getClient().getNom().toLowerCase().contains(texte));
            boolean matchStatut = "Tous".equals(statut) || statut.equals(d.getStatut());
            return matchTexte && matchStatut;
        });
    }
 
    // ── Chargement ───────────────────────────────────────────────
 
    private void chargerDonnees() {
        List<Devis> tous = devisService.listerTous();
        devisList.setAll(tous);
        chargerKPI(tous);
    }
 
    private void chargerKPI(List<Devis> tous) {
        long enAttente = tous.stream()
            .filter(d -> "En attente".equals(d.getStatut())).count();
        long acceptes = tous.stream()
            .filter(d -> "Accepté".equals(d.getStatut())).count();
        long expires = tous.stream()
            .filter(d -> "Expiré".equals(d.getStatut())).count();
 
        lblTotalDevis.setText(String.valueOf(tous.size()));
        lblEnAttente.setText(String.valueOf(enAttente));
        lblAcceptes.setText(String.valueOf(acceptes));
        lblExpires.setText(String.valueOf(expires));
    }
 
    // ── Actions FXML ─────────────────────────────────────────────
 
    @FXML public void handleNouveauDevis()  { dialogHandler.ouvrirDialog(null); }
    @FXML public void handleActualiser()    { chargerDonnees(); }
    @FXML public void handleResetFiltres() {
        searchDevis.clear();
        filterStatut.setValue("Tous");
    }

}

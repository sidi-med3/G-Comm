package com.gestioncommerciale.controllers;

import com.gestioncommerciale.models.BonCommande;
import com.gestioncommerciale.services.BonCommandeService;
import com.gestioncommerciale.services.FournisseurService;
import com.gestioncommerciale.services.ProduitService;
import com.gestioncommerciale.controllers.bonscommande.BonCommandeActionHandler;
import com.gestioncommerciale.controllers.bonscommande.BonCommandeDialogHandler;
import com.gestioncommerciale.controllers.bonscommande.BonCommandeTableConfig;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;

public class BonCommandeController {

    private final BonCommandeService bonCommandeService = new BonCommandeService();
    private final FournisseurService fournisseurService = new FournisseurService();
    private final ProduitService produitService = new ProduitService();

    private BonCommandeTableConfig tableConfig;
    private BonCommandeDialogHandler dialogHandler;
    private BonCommandeActionHandler actionHandler;

    @FXML
    private Label lblTotalBons;
    @FXML
    private Label lblEnAttente;
    @FXML
    private Label lblRecus;
    @FXML
    private Label lblMontantEnAttente;

    @FXML
    private TextField searchBon;
    @FXML
    private ComboBox<String> filterStatut;

    @FXML
    private TableView<BonCommande> tableBons;
    @FXML
    private TableColumn<BonCommande, String> colNumero;
    @FXML
    private TableColumn<BonCommande, String> colFournisseur;
    @FXML
    private TableColumn<BonCommande, String> colDateCommande;
    @FXML
    private TableColumn<BonCommande, String> colDateLivraison;
    @FXML
    private TableColumn<BonCommande, String> colStatut;
    @FXML
    private TableColumn<BonCommande, Double> colTotalHT;
    @FXML
    private TableColumn<BonCommande, Double> colTotalTTC;
    @FXML
    private TableColumn<BonCommande, Void> colActions;

    private final ObservableList<BonCommande> bonsList = FXCollections.observableArrayList();
    private FilteredList<BonCommande> filteredBons;

    @FXML
    public void initialize() {
        dialogHandler = new BonCommandeDialogHandler(
                bonCommandeService, fournisseurService, produitService,
                this, v -> chargerDonnees());
        actionHandler = new BonCommandeActionHandler(
                bonCommandeService, this, v -> chargerDonnees());
        tableConfig = new BonCommandeTableConfig(tableBons);

        configurerFiltreStatut();
        configurerColonnes();
        configurerRecherche();
        tableBons.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        chargerDonnees();
    }

    private void configurerFiltreStatut() {
        filterStatut.setItems(FXCollections.observableArrayList(
                "Tous", "En attente", "Reçu", "Annulé"));
        filterStatut.setValue("Tous");
        filterStatut.valueProperty().addListener((obs, old, val) -> appliquerFiltres());
    }

    private void configurerColonnes() {
        tableConfig.configurer(
                colNumero, colFournisseur, colDateCommande, colDateLivraison,
                colStatut, colTotalHT, colTotalTTC, colActions,
                dialogHandler::afficherDetail,
                dialogHandler::ouvrirDialog,
                actionHandler::confirmerReception,
                actionHandler::confirmerAnnulation,
                actionHandler::confirmerSuppression);
    }

    private void configurerRecherche() {
        filteredBons = new FilteredList<>(bonsList, b -> true);
        searchBon.textProperty().addListener((obs, old, val) -> appliquerFiltres());
        tableBons.setItems(filteredBons);
    }

    private void appliquerFiltres() {
        String texte = searchBon.getText().toLowerCase().trim();
        String statut = filterStatut.getValue();
        filteredBons.setPredicate(b -> {
            boolean matchTexte = texte.isEmpty()
                    || b.getNumero().toLowerCase().contains(texte)
                    || (b.getFournisseur() != null
                            && b.getFournisseur().getNom().toLowerCase().contains(texte));
            boolean matchStatut = "Tous".equals(statut) || statut.equals(b.getStatut());
            return matchTexte && matchStatut;
        });
    }

    private void chargerDonnees() {
        List<BonCommande> tous = bonCommandeService.listerTous();
        bonsList.setAll(tous);
        chargerKPI(tous);
    }

    private void chargerKPI(List<BonCommande> tous) {
        long enAttente = tous.stream()
                .filter(b -> "En attente".equals(b.getStatut())).count();
        long recus = tous.stream()
                .filter(b -> "Reçu".equals(b.getStatut())).count();
        double montant = bonCommandeService.calculerTotalEnAttente();

        lblTotalBons.setText(String.valueOf(tous.size()));
        lblEnAttente.setText(String.valueOf(enAttente));
        lblRecus.setText(String.valueOf(recus));
        lblMontantEnAttente.setText(String.format("%.0f DT", montant));
    }

    @FXML
    public void handleNouveauBon() {
        dialogHandler.ouvrirDialog(null);
    }

    @FXML
    public void handleActualiser() {
        chargerDonnees();
    }

    @FXML
    public void handleResetFiltres() {
        searchBon.clear();
        filterStatut.setValue("Tous");
    }

}

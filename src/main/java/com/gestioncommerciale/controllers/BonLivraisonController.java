package com.gestioncommerciale.controllers;

import com.gestioncommerciale.models.BonLivraison;
import com.gestioncommerciale.services.BonLivraisonService;
import com.gestioncommerciale.services.FactureService;
import com.gestioncommerciale.controllers.bonslivraison.BonLivraisonActionHandler;
import com.gestioncommerciale.controllers.bonslivraison.BonLivraisonDialogHandler;
import com.gestioncommerciale.controllers.bonslivraison.BonLivraisonTableConfig;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;

public class BonLivraisonController {

    private final BonLivraisonService bonLivraisonService = new BonLivraisonService();
    private final FactureService factureService = new FactureService();

    private BonLivraisonTableConfig tableConfig;
    private BonLivraisonDialogHandler dialogHandler;
    private BonLivraisonActionHandler actionHandler;

    @FXML private Label lblTotalBons;
    @FXML private Label lblEnCours;
    @FXML private Label lblLivres;
    @FXML private Label lblAnnules;

    @FXML private TextField searchBon;
    @FXML private ComboBox<String> filterStatut;

    @FXML private TableView<BonLivraison> tableBons;
    @FXML private TableColumn<BonLivraison, String> colNumero;
    @FXML private TableColumn<BonLivraison, String> colClient;
    @FXML private TableColumn<BonLivraison, String> colFacture;
    @FXML private TableColumn<BonLivraison, String> colDateLivraison;
    @FXML private TableColumn<BonLivraison, String> colAdresse;
    @FXML private TableColumn<BonLivraison, String> colStatut;
    @FXML private TableColumn<BonLivraison, Void>   colActions;

    private final ObservableList<BonLivraison> bonsList = FXCollections.observableArrayList();
    private FilteredList<BonLivraison> filteredBons;

    @FXML
    public void initialize() {
        dialogHandler = new BonLivraisonDialogHandler(
                bonLivraisonService, factureService,
                this, v -> chargerDonnees());
        actionHandler = new BonLivraisonActionHandler(
                bonLivraisonService, this, v -> chargerDonnees());
        tableConfig = new BonLivraisonTableConfig(tableBons);

        configurerFiltreStatut();
        configurerColonnes();
        configurerRecherche();
        tableBons.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        chargerDonnees();
    }

    private void configurerFiltreStatut() {
        filterStatut.setItems(FXCollections.observableArrayList(
                "Tous", "En cours", "Livré", "Annulé"));
        filterStatut.setValue("Tous");
        filterStatut.valueProperty().addListener((obs, old, val) -> appliquerFiltres());
    }

    private void configurerColonnes() {
        tableConfig.configurer(
                colNumero, colClient, colFacture,
                colDateLivraison, colAdresse, colStatut, colActions,
                dialogHandler::afficherDetail,
                dialogHandler::ouvrirDialog,
                actionHandler::confirmerLivraison,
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
                    || (b.getClient() != null
                            && b.getClient().getNom().toLowerCase().contains(texte))
                    || (b.getFacture() != null
                            && b.getFacture().getNumero().toLowerCase().contains(texte));
            boolean matchStatut = "Tous".equals(statut) || statut.equals(b.getStatus());
            return matchTexte && matchStatut;
        });
    }

    private void chargerDonnees() {
        List<BonLivraison> tous = bonLivraisonService.listerTous();
        bonsList.setAll(tous);
        chargerKPI(tous);
    }

    private void chargerKPI(List<BonLivraison> tous) {
        long enCours  = tous.stream().filter(b -> "En cours".equals(b.getStatus())).count();
        long livres   = tous.stream().filter(b -> "Livré".equals(b.getStatus())).count();
        long annules  = tous.stream().filter(b -> "Annulé".equals(b.getStatus())).count();

        lblTotalBons.setText(String.valueOf(tous.size()));
        lblEnCours.setText(String.valueOf(enCours));
        lblLivres.setText(String.valueOf(livres));
        lblAnnules.setText(String.valueOf(annules));
    }
    @FXML public void handleNouveauBon()   { dialogHandler.ouvrirDialog(null); }
    @FXML public void handleActualiser()   { chargerDonnees(); }
    @FXML public void handleResetFiltres() {
        searchBon.clear();
        filterStatut.setValue("Tous");
    }


    
}

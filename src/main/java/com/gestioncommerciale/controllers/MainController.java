package com.gestioncommerciale.controllers;

import com.gestioncommerciale.services.AuthService;
import com.gestioncommerciale.models.Admin;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.scene.Node;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class MainController {
    

    @FXML private Label adminLabel;
    @FXML private Label pageTitle;
    @FXML private Label dateLabel;
    @FXML private StackPane contentArea;

    @FXML private Button btnStock;
    @FXML private Button btnClients;
    @FXML private Button btnFournisseurs;
    @FXML private Button btnFactures;
    @FXML private Button btnDevis;
    @FXML private Button btnBonsCommande;

    @FXML private Label welcomeLabel;
    @FXML private ScrollPane mainScroll;
    private Button activeButton = null;

    // ===================== INITIALISATION =====================
    @FXML
    public void initialize() {
        // Afficher le nom de l'admin connecté
        Admin admin = AuthService.getAdminConnecte();
        if (admin != null) {
            adminLabel.setText("👤 " + admin.getUsername());
        }

        // Afficher la date du jour
        dateLabel.setText(java.time.LocalDate.now().format(
            java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")
        ));

        // Charger Stock par défaut au démarrage
       
        contentArea.setVisible(false);
        contentArea.setManaged(false);
    }

    // ===================== NAVIGATION =====================
    @FXML public void handleStock() { chargerPage("/com/gestioncommerciale/fxml/stock/stock.fxml");  }

    @FXML public void handleClients() { chargerPage("/com/gestioncommerciale/fxml/clients/clients.fxml");}

    @FXML public void handleFournisseurs() { chargerPage("/com/gestioncommerciale/fxml/fournisseurs/fournisseurs.fxml"); }
    

    @FXML public void handleFactures() { chargerPage("/com/gestioncommerciale/fxml/factures/factures.fxml");
    }
    @FXML public void handleDevis()         { chargerPage("/com/gestioncommerciale/fxml/devis/devis.fxml"); }
    @FXML public void handleBonsCommande()  { chargerPage("/com/gestioncommerciale/fxml/bons/bonscommande.fxml"); }
    @FXML public void handleParametres()    { chargerPage("/com/gestioncommerciale/fxml/parametres/parametres.fxml"); }
    public void handleBonsLivraison()       { chargerPage("/com/gestioncommerciale/fxml/bons/bonLivraison.fxml"); }
    public void handleBonsRetour()          { chargerPage("/com/gestioncommerciale/fxml/bons/bonsretour.fxml"); }   
    @FXML public void handleLogout() {
        AuthService authService = new AuthService();
        authService.logout();

        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource(
                    "/com/gestioncommerciale/fxml/login.fxml"
                )
            );
            Scene scene = new Scene(loader.load(), 800, 600);
            scene.getStylesheets().add(
                getClass().getResource(
                    "/com/gestioncommerciale/css/style.css"
                ).toExternalForm()
            );

            Stage stage = (Stage) contentArea.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Gestion Commerciale — Login");
            stage.setResizable(false);
            stage.setMaximized(false);
            stage.show();

        } catch (IOException e) {
            System.err.println("❌ Erreur déconnexion : " + e.getMessage());
        }
    }

    // ===================== CHARGER PAGE =====================
    private void chargerPage(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource(
                    fxmlPath
                )
            );
            Node page = loader.load();
            Button btnRetour = new Button("← Retour");
            btnRetour.getStyleClass().add("btn-retour");
            btnRetour.setOnAction(e -> retourAccueil());
            
            VBox pageAvecRetour = new VBox(0, btnRetour, page);
            VBox.setVgrow(page, Priority.ALWAYS);

            contentArea.getChildren().setAll(pageAvecRetour);

            contentArea.setVisible(true);
            contentArea.setManaged(true);
            mainScroll.setVisible(false);
            mainScroll.setManaged(false);


           

        } catch (IOException e) {
            System.err.println("❌ Erreur chargement page : " + e.getMessage());
            e.printStackTrace();
        }
    }
    private void retourAccueil() {
        contentArea.setVisible(false);
        contentArea.setManaged(false);
        mainScroll.setVisible(true);
        mainScroll.setManaged(true);
    }
}

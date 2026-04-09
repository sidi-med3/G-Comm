package com.gestioncommerciale.controllers;

import com.gestioncommerciale.services.AuthService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    @FXML private Label errorLabel;

    private AuthService authService = new AuthService();


    @FXML
    public void initialize() {
        errorLabel.setVisible(false);

        passwordField.setOnKeyPressed(event -> {
            if (event.getCode().toString().equals("ENTER")) {
                handleLogin();
            }
        });
        usernameField.setOnKeyPressed(event -> {
            if (event.getCode().toString().equals("ENTER")) {
                passwordField.requestFocus();
            }
        });
    }

    @FXML
    public void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        
        if (username.isEmpty()) {
            afficherErreur("Veuillez saisir votre nom d'utilisateur.");
            usernameField.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            afficherErreur("Veuillez saisir votre mot de passe.");
            passwordField.requestFocus();
            return;
        }

        // Désactiver le bouton pendant la vérification
        loginButton.setDisable(true);

        // Tenter la connexion
        boolean succes = authService.login(username, password);

        if (succes) {
            ouvrirFenetrePrincipale();
        } else {
            afficherErreur("Nom d'utilisateur ou mot de passe incorrect.");
            passwordField.clear();
            passwordField.requestFocus();
            loginButton.setDisable(false);
        }
    }

    private void ouvrirFenetrePrincipale() {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/gestioncommerciale/fxml/main.fxml")
            );
            Scene scene = new Scene(loader.load());
            scene.getStylesheets().add(
                getClass().getResource("/com/gestioncommerciale/css/style.css")
                         .toExternalForm()
            );

            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Gestion Commerciale — Dashboard");
            stage.setMaximized(true);
            stage.show();

        } catch (IOException e) {
            System.err.println("❌ Erreur ouverture fenêtre principale : "
                    + e.getMessage());
            e.printStackTrace();
        }
    }

    private void afficherErreur(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }
}


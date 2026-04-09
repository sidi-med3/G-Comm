package com.gestioncommerciale.controllers.shared;

import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

import org.kordamp.ikonli.javafx.FontIcon;

public class UIHelper {
    
    private static final String CSS_PATH =
        "/com/gestioncommerciale/css/style.css";
 
    // ── Labels ──────────────────────────────────────────────────
 
     public static Label creerLabel(String texte) {
        Label lbl = new Label(texte);
        lbl.getStyleClass().add("form-label");
        lbl.setStyle("-fx-font-size: 12px; -fx-font-weight: 600; -fx-text-fill: #475569;");
        return lbl;
    }
 
    public static Label creerLabelMuted(String texte) {
        Label lbl = new Label(texte);
        lbl.setStyle(
            "-fx-font-size: 11px; -fx-text-fill: #64748b; -fx-font-weight: 500;"
        );
        lbl.setMinWidth(100);
        return lbl;
    }
 
    public static Label creerLabelValeur(String texte) {
        Label lbl = new Label(texte != null && !texte.isBlank() ? texte : "—");
        lbl.setStyle("-fx-font-size: 13px; -fx-text-fill: #1e293b;");
        return lbl;
    }
    // ── Alertes ─────────────────────────────────────────────────
       public static HBox creerInfoAvecIcone(String iconeLiteral, String texte, String couleurIcone, String couleurFond) {
        HBox container = new HBox(10);
        container.setAlignment(Pos.CENTER_LEFT);
        
        StackPane iconContainer = new StackPane();
        iconContainer.setStyle("-fx-background-color: " + couleurFond + "; -fx-background-radius: 10; -fx-padding: 6;");
        
        FontIcon icon = new FontIcon(iconeLiteral);
        icon.setIconSize(14);
        icon.setIconColor(javafx.scene.paint.Color.web(couleurIcone));
        iconContainer.getChildren().add(icon);
        
        Label label = new Label(texte);
        label.setStyle("-fx-font-size: 13px; -fx-text-fill: #1e293b;");
        
        container.getChildren().addAll(iconContainer, label);
        return container;
    }
   public static void afficherAlerte(Object context, Alert.AlertType type, String message) {
        Alert alert = new Alert(type);
        alert.setHeaderText(null);
        alert.setContentText(message);
        appliquerCss(alert, context);
        alert.showAndWait();
    }
 
    public static Alert creerConfirmation(Object context, String titre, String message) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle(titre);
        confirm.setHeaderText(null);
        confirm.setContentText(message);
        appliquerCss(confirm, context);
        return confirm;
    }
 
    // ── Pills de statut ──────────────────────────────────────────
 
  public static String getPillStyleFacture(String statut) {
        return switch (statut != null ? statut : "") {
            case "Non payee", "Non payée" ->
                "-fx-background-color: #fffbeb;" +
                " -fx-text-fill: #d97706;" +
                " -fx-background-radius: 20;" +
                " -fx-padding: 4 12;" +
                " -fx-font-size: 11px;" +
                " -fx-font-weight: bold;" +
                " -fx-border-color: #fde68a;" +
                " -fx-border-radius: 20;" +
                " -fx-border-width: 1;";
            case "Payee", "Payée" ->
                "-fx-background-color: #ecfdf5;" +
                " -fx-text-fill: #16a34a;" +
                " -fx-background-radius: 20;" +
                " -fx-padding: 4 12;" +
                " -fx-font-size: 11px;" +
                " -fx-font-weight: bold;" +
                " -fx-border-color: #a7f3d0;" +
                " -fx-border-radius: 20;" +
                " -fx-border-width: 1;";
            case "Annulee", "Annulée" ->
                "-fx-background-color: #fef2f2;" +
                " -fx-text-fill: #dc2626;" +
                " -fx-background-radius: 20;" +
                " -fx-padding: 4 12;" +
                " -fx-font-size: 11px;" +
                " -fx-font-weight: bold;" +
                " -fx-border-color: #fecaca;" +
                " -fx-border-radius: 20;" +
                " -fx-border-width: 1;";
            default ->
                "-fx-background-color: #f1f5f9;" +
                " -fx-text-fill: #64748b;" +
                " -fx-background-radius: 20;" +
                " -fx-padding: 4 12;" +
                " -fx-font-size: 11px;" +
                " -fx-font-weight: bold;" +
                " -fx-border-color: #e2e8f0;" +
                " -fx-border-radius: 20;" +
                " -fx-border-width: 1;";
        };
    }
 
    public static String getPillStyleDevis(String statut) {
        return switch (statut != null ? statut : "") {
            case "En attente" ->
                "-fx-background-color: #fffbeb;" +
                " -fx-text-fill: #d97706;" +
                " -fx-background-radius: 20;" +
                " -fx-padding: 4 12;" +
                " -fx-font-size: 11px;" +
                " -fx-font-weight: bold;" +
                " -fx-border-color: #fde68a;" +
                " -fx-border-radius: 20;" +
                " -fx-border-width: 1;";
            case "Accepté" ->
                "-fx-background-color: #ecfdf5;" +
                " -fx-text-fill: #16a34a;" +
                " -fx-background-radius: 20;" +
                " -fx-padding: 4 12;" +
                " -fx-font-size: 11px;" +
                " -fx-font-weight: bold;" +
                " -fx-border-color: #a7f3d0;" +
                " -fx-border-radius: 20;" +
                " -fx-border-width: 1;";
            case "Refusé" ->
                "-fx-background-color: #fef2f2;" +
                " -fx-text-fill: #dc2626;" +
                " -fx-background-radius: 20;" +
                " -fx-padding: 4 12;" +
                " -fx-font-size: 11px;" +
                " -fx-font-weight: bold;" +
                " -fx-border-color: #fecaca;" +
                " -fx-border-radius: 20;" +
                " -fx-border-width: 1;";
            case "Expiré" ->
                "-fx-background-color: #f1f5f9;" +
                " -fx-text-fill: #64748b;" +
                " -fx-background-radius: 20;" +
                " -fx-padding: 4 12;" +
                " -fx-font-size: 11px;" +
                " -fx-font-weight: bold;" +
                " -fx-border-color: #e2e8f0;" +
                " -fx-border-radius: 20;" +
                " -fx-border-width: 1;";
            default ->
                "-fx-background-color: #f1f5f9;" +
                " -fx-text-fill: #64748b;" +
                " -fx-background-radius: 20;" +
                " -fx-padding: 4 12;" +
                " -fx-font-size: 11px;" +
                " -fx-font-weight: bold;" +
                " -fx-border-color: #e2e8f0;" +
                " -fx-border-radius: 20;" +
                " -fx-border-width: 1;";
        };
    }

       public static HBox creerPillAvecIcone(String statut, String iconeLiteral, String type) {
        HBox pill = new HBox(6);
        pill.setAlignment(Pos.CENTER);
        
        FontIcon icon = new FontIcon(iconeLiteral);
        icon.setIconSize(12);
        
        Label label = new Label(statut);
        label.setStyle("-fx-font-size: 11px; -fx-font-weight: bold;");
        
        String style = switch (type) {
            case "success" -> """
                -fx-background-color: #ecfdf5;
                -fx-text-fill: #16a34a;
                -fx-background-radius: 20;
                -fx-padding: 4 12;
                -fx-border-color: #a7f3d0;
                -fx-border-radius: 20;
                -fx-border-width: 1;
                """;
            case "warning" -> """
                -fx-background-color: #fffbeb;
                -fx-text-fill: #d97706;
                -fx-background-radius: 20;
                -fx-padding: 4 12;
                -fx-border-color: #fde68a;
                -fx-border-radius: 20;
                -fx-border-width: 1;
                """;
            case "danger" -> """
                -fx-background-color: #fef2f2;
                -fx-text-fill: #dc2626;
                -fx-background-radius: 20;
                -fx-padding: 4 12;
                -fx-border-color: #fecaca;
                -fx-border-radius: 20;
                -fx-border-width: 1;
                """;
            default -> """
                -fx-background-color: #f1f5f9;
                -fx-text-fill: #64748b;
                -fx-background-radius: 20;
                -fx-padding: 4 12;
                -fx-border-color: #e2e8f0;
                -fx-border-radius: 20;
                -fx-border-width: 1;
                """;
        };
        
        pill.setStyle(style);
        
        if (type.equals("success")) icon.setIconColor(javafx.scene.paint.Color.web("#16a34a"));
        else if (type.equals("warning")) icon.setIconColor(javafx.scene.paint.Color.web("#d97706"));
        else if (type.equals("danger")) icon.setIconColor(javafx.scene.paint.Color.web("#dc2626"));
        else icon.setIconColor(javafx.scene.paint.Color.web("#64748b"));
        
        pill.getChildren().addAll(icon, label);
        return pill;
    }
 
    // ── Interne ──────────────────────────────────────────────────
 
    private static void appliquerCss(Alert alert, Object context) {
        try {
            String css = context.getClass()
                .getResource(CSS_PATH)
                .toExternalForm();
            alert.getDialogPane().getStylesheets().add(css);
        } catch (Exception ignored) {}
    }

    public static void ajouterHover(Button btn, String bgHover, String borderHover, String styleBase) {
        btn.setOnMouseEntered(e -> btn.setStyle(
            "-fx-background-color: " + bgHover + ";" +
            "-fx-background-radius: 8;" +
            "-fx-border-color: " + borderHover + ";" +
            "-fx-border-radius: 8;" +
            "-fx-border-width: 1;" +
            "-fx-padding: 6 9;" +
            "-fx-cursor: hand;"));
        btn.setOnMouseExited(e -> btn.setStyle(styleBase));
    }
}

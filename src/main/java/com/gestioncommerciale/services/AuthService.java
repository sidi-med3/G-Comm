package com.gestioncommerciale.services;

import com.gestioncommerciale.dao.AdminDAO;
import com.gestioncommerciale.models.Admin;

public class AuthService {

    private AdminDAO adminDAO = new AdminDAO();

    // Instance de l'admin connecté (session)
    private static Admin adminConnecte = null;

     public boolean login(String username, String password) {
        // Validation des champs
        if (username == null || username.isBlank()) {
            System.err.println("❌ Le nom d'utilisateur est obligatoire.");
            return false;
        }
        if (password == null || password.isBlank()) {
            System.err.println("❌ Le mot de passe est obligatoire.");
            return false;
        }

        // Chercher l'admin par username
        Admin admin = adminDAO.getByUsername(username);

        // Vérifier si l'admin existe
        if (admin == null) {
            System.err.println("❌ Nom d'utilisateur introuvable.");
            return false;
        }

        // Vérifier le mot de passe
        if (!admin.getPassword().equals(password)) {
            System.err.println("❌ Mot de passe incorrect.");
            return false;
        }

        // Connexion réussie → stocker la session
        adminConnecte = admin;
        System.out.println("✅ Connexion réussie : " + admin.getUsername());
        return true;
    }

    public void logout() {
        System.out.println("👋 Déconnexion de : " + adminConnecte.getUsername());
        adminConnecte = null;
    }

      public static Admin getAdminConnecte() {
        return adminConnecte;
    }

    public static boolean estConnecte() {
        return adminConnecte != null;
    }

    public boolean changerMotDePasse(String ancienPassword,
                                     String nouveauPassword,
                                     String confirmPassword) {
        // Vérifier qu'un admin est connecté
        if (adminConnecte == null) {
            System.err.println("❌ Aucun admin connecté.");
            return false;
        }

        // Vérifier l'ancien mot de passe
        if (!adminConnecte.getPassword().equals(ancienPassword)) {
            System.err.println("❌ Ancien mot de passe incorrect.");
            return false;
        }

        // Vérifier que le nouveau mot de passe est valide
        if (nouveauPassword == null || nouveauPassword.isBlank()) {
            System.err.println("❌ Le nouveau mot de passe est obligatoire.");
            return false;
        }

        if (nouveauPassword.length() < 6) {
            System.err.println("❌ Le mot de passe doit contenir au moins 6 caractères.");
            return false;
        }

        // Vérifier la confirmation
        if (!nouveauPassword.equals(confirmPassword)) {
            System.err.println("❌ Les mots de passe ne correspondent pas.");
            return false;
        }

        // Mettre à jour en BDD
        boolean ok = adminDAO.updatePassword(adminConnecte.getId(), nouveauPassword);

        if (ok) {
            // Mettre à jour la session
            adminConnecte.setPassword(nouveauPassword);
            System.out.println("✅ Mot de passe changé avec succès.");
        }

        return ok;
    }
     public boolean changerUsername(String nouveauUsername) {
        // Vérifier qu'un admin est connecté
        if (adminConnecte == null) {
            System.err.println("❌ Aucun admin connecté.");
            return false;
        }

        // Validation
        if (nouveauUsername == null || nouveauUsername.isBlank()) {
            System.err.println("❌ Le nom d'utilisateur est obligatoire.");
            return false;
        }

        // Vérifier que le nouveau username n'est pas déjà pris
        if (adminDAO.getByUsername(nouveauUsername) != null) {
            System.err.println("❌ Ce nom d'utilisateur est déjà utilisé.");
            return false;
        }

        // Mettre à jour en BDD
        boolean ok = adminDAO.updateUsername(adminConnecte.getId(), nouveauUsername);

        if (ok) {
            // Mettre à jour la session
            adminConnecte.setUsername(nouveauUsername);
            System.out.println("✅ Nom d'utilisateur changé avec succès.");
        }

        return ok;
    }
    
}

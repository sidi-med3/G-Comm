package com.gestioncommerciale.services;

import com.gestioncommerciale.dao.ClientDAO;
import com.gestioncommerciale.dao.FactureDAO;
import com.gestioncommerciale.models.Client;
import com.gestioncommerciale.models.Facture;
import java.util.List;

public class ClientService {
    private ClientDAO clientDAO = new ClientDAO();
    private FactureDAO factureDAO = new FactureDAO();

    public boolean ajouter(Client client) {
        String erreur = valider(client);
        if (erreur != null) {
            System.err.println("❌ " + erreur);
            return false;
        }

        // Vérifier unicité de l'email
        if (client.getEmail() != null && !client.getEmail().isBlank()) {
            if (clientDAO.getByEmail(client.getEmail()) != null) {
                System.err.println("❌ Un client avec cet email existe déjà.");
                return false;
            }
        }

        // Vérifier unicité du numéro de téléphone
        if (client.getTelephone() != null && !client.getTelephone().isBlank()) {
            if (clientDAO.getByTelephone(client.getTelephone()) != null) {
                System.err.println("❌ Un client avec ce numéro de téléphone existe déjà.");
                return false;
            }
        }

        return clientDAO.insert(client);
    }
    public boolean modifier(Client client) {
        String erreur = valider(client);
        if (erreur != null) {
            System.err.println("❌ " + erreur);
            return false;
        }

        // Vérifier unicité de l'email (sauf pour lui-même)
        if (client.getEmail() != null && !client.getEmail().isBlank()) {
            Client existant = clientDAO.getByEmail(client.getEmail());
            if (existant != null && existant.getId() != client.getId()) {
                System.err.println("❌ Un autre client avec cet email existe déjà.");
                return false;
            }
        }
        if (client.getTelephone() != null && !client.getTelephone().isBlank()) {
            Client existant = clientDAO.getByTelephone(client.getTelephone());
            if (existant != null && existant.getId() != client.getId()) {
                System.err.println("❌ Un autre client avec ce numéro de téléphone existe déjà.");
                return false;
            }
        }

        return clientDAO.update(client);
    }
    public boolean supprimer(int id) {
        // Vérifier si le client a des factures
        List<Facture> factures = factureDAO.getByClientId(id);
        if (!factures.isEmpty()) {
            System.err.println("❌ Impossible de supprimer : ce client possède "
                    + factures.size() + " facture(s).");
            return false;
        }

        return clientDAO.delete(id);
    }
    public List<Client> listerTous() {
        return clientDAO.getAll();
    }

    public Client trouverParId(int id) {
        return clientDAO.getById(id);
    }

    public Client trouverParEmail(String email) {
        return clientDAO.getByEmail(email);
    }
    public Client trouverParTelephone(String telephone) {
        return clientDAO.getByTelephone(telephone);
    }

    public List<Client> rechercher(String motCle) {
        return clientDAO.search(motCle);
    }

    public List<Facture> getHistoriqueFactures(int clientId) {
        return factureDAO.getByClientId(clientId);
    }

     public double calculerChiffreAffaires(int clientId) {
        List<Facture> factures = factureDAO.getByClientId(clientId);
        double total = 0;
        for (Facture f : factures) {
            total += f.getTotalTTC();
        }
        return total;
    }

    public double calculerMontantImpaye(int clientId) {
        List<Facture> factures = factureDAO.getByClientId(clientId);
        double total = 0;
        for (Facture f : factures) {
            if ("Non payée".equals(f.getStatut())) {
                total += f.getTotalTTC();
            }
        }
        return total;
    }


    private String valider(Client client) {
        if (client.getNom() == null || client.getNom().isBlank()) {
            return "Le nom du client est obligatoire.";
        }
        if (client.getNom().length() > 100) {
            return "Le nom ne peut pas dépasser 100 caractères.";
        }
        if (client.getEmail() != null && !client.getEmail().isBlank()) {
            if (!client.getEmail().matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
                return "L'adresse email n'est pas valide.";
            }
        }
        if (client.getTelephone() != null && !client.getTelephone().isBlank()) {
            if (!client.getTelephone().matches("^[+0-9\\s\\-]{6,20}$")) {
                return "Le numéro de téléphone n'est pas valide.";
            }
        }
        return null;
    }

}

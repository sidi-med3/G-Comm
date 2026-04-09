package com.gestioncommerciale.models;

import java.util.List;

// cration de bon de livraison
public class BonLivraison {
    private int id;
    private String numero;
    private String dateLivraison;
    private String adressLivraison;
    private String status; //"En Cours",  "Livré", "Annulé"
    private String notes;
    private Facture facture;
    private Client client;
    List<LigneBonLivraison> lignes;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getDateLivraison() {
        return dateLivraison;
    }

    public void setDateLivraison(String dateLivraison) {
        this.dateLivraison = dateLivraison;
    }

    public String getAdressLivraison() {
        return adressLivraison;
    }

    public void setAdressLivraison(String adressLivraison) {
        this.adressLivraison = adressLivraison;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Facture getFacture() {
        return facture;
    }

    public void setFacture(Facture facture) {
        this.facture = facture;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public List<LigneBonLivraison> getLignes() {
        return lignes;
    }

    public void setLignes(List<LigneBonLivraison> lignes) {
        this.lignes = lignes;
    }   

}

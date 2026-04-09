package com.gestioncommerciale.models;

public class LigneBonCommande {
    private int id;
    private int bonCommandeId; 
    private int quantite;
    private double prixUnitaire;
    private double total;
    private Produit produit;

    // getters et setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getBonCommandeId() {
        return bonCommandeId;
    }

    public void setBonCommandeId(int bonCommandeId) {
        this.bonCommandeId = bonCommandeId;
    }

    public int getQuantite() {
        return quantite;
    }

    public void setQuantite(int quantite) {
        this.quantite = quantite;
    }

    public double getPrixUnitaire() {
        return prixUnitaire;
    }

    public void setPrixUnitaire(double prixUnitaire) {
        this.prixUnitaire = prixUnitaire;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public Produit getProduit() {
        return produit;
    }

    public void setProduit(Produit produit) {
        this.produit = produit;
    }   
}

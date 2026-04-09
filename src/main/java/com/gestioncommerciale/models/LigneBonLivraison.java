package com.gestioncommerciale.models;

public class LigneBonLivraison {
    private int id;
    private int bonLivraisonId;
    private Produit produit;
    private int quantite;
    private double total;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getBonLivraisonId() {
        return bonLivraisonId;
    }

    public void setBonLivraisonId(int bonLivraisonId) {
        this.bonLivraisonId = bonLivraisonId;
    }

    public Produit getProduit() {
        return produit;
    }

    public void setProduit(Produit produit) {
        this.produit = produit;
    }

    public int getQuantite() {
        return quantite;
    }

    public void setQuantite(int quantite) {
        this.quantite = quantite;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }           

    
    
}

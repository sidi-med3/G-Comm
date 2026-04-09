package com.gestioncommerciale.models;

import java.util.List;

public class BonRetour {
    private int id;
    private String numero;      
    private String dateRetour;
    private String motif;
    private String statut;      
    private double total;
    private String notes;
    private Client client;
    private Facture facture;
    private List<LigneBonRetour> lignes;
}

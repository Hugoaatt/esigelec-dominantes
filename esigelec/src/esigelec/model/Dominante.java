package esigelec.model;

public class Dominante {
    private String id;
    private String nom;
    private String code;
    private String departement;
    private int capaciteMax;
    private int inscrits;
    private String statut; // "Active", "En cours", "Clôturée"
    private String couleur; // Hex pour l'UI

    public Dominante(String id, String nom, String code, String departement,
                     int capaciteMax, int inscrits, String statut, String couleur) {
        this.id = id;
        this.nom = nom;
        this.code = code;
        this.departement = departement;
        this.capaciteMax = capaciteMax;
        this.inscrits = inscrits;
        this.statut = statut;
        this.couleur = couleur;
    }

    public String getId()          { return id; }
    public String getNom()         { return nom; }
    public String getCode()        { return code; }
    public String getDepartement() { return departement; }
    public int    getCapaciteMax() { return capaciteMax; }
    public int    getInscrits()    { return inscrits; }
    public String getStatut()      { return statut; }
    public String getCouleur()     { return couleur; }

    public void setInscrits(int n)  { this.inscrits = n; }
    public void setStatut(String s) { this.statut = s; }
    public void setCapaciteMax(int c) { this.capaciteMax = c; }

    public double getTauxRemplissage() {
        if (capaciteMax == 0) return 0;
        return (double) inscrits / capaciteMax * 100;
    }

    public boolean estComplet() { return inscrits >= capaciteMax; }
    public boolean estOuverte() { return !statut.equals("Clôturée"); }

    public void incrementerInscrits() {
        if (inscrits < capaciteMax) inscrits++;
        if (inscrits >= capaciteMax) statut = "Clôturée";
    }

    @Override
    public String toString() { return nom + " (" + code + ")"; }
}

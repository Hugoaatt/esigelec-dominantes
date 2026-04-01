package esigelec.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Inscription {
    public enum Statut { EN_ATTENTE, VALIDEE, REFUSEE }

    private String id;
    private Utilisateur eleve;
    private Dominante dominante;
    private Statut statut;
    private LocalDateTime dateInscription;
    private int rang; // Rang de vœu (1er, 2e, 3e choix)

    public Inscription(String id, Utilisateur eleve, Dominante dominante, int rang) {
        this.id = id;
        this.eleve = eleve;
        this.dominante = dominante;
        this.rang = rang;
        this.statut = Statut.EN_ATTENTE;
        this.dateInscription = LocalDateTime.now();
    }

    public String getId()               { return id; }
    public Utilisateur getEleve()       { return eleve; }
    public Dominante getDominante()     { return dominante; }
    public Statut getStatut()           { return statut; }
    public int getRang()                { return rang; }
    public LocalDateTime getDate()      { return dateInscription; }

    public void setStatut(Statut s)     { this.statut = s; }

    public String getDateFormatee() {
        return dateInscription.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    public String getStatutLabel() {
        return switch (statut) {
            case EN_ATTENTE -> "En attente";
            case VALIDEE    -> "Validée";
            case REFUSEE    -> "Refusée";
        };
    }
}

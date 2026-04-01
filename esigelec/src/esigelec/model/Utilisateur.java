package esigelec.model;

public class Utilisateur {
    public enum Role { ADMIN, ELEVE }

    private String id;
    private String nom;
    private String prenom;
    private String email;
    private String motDePasse;
    private Role role;
    private String promo; // Pour les élèves (ex: "4A TIC")

    public Utilisateur(String id, String nom, String prenom, String email,
                       String motDePasse, Role role, String promo) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.motDePasse = motDePasse;
        this.role = role;
        this.promo = promo;
    }

    public String getId()          { return id; }
    public String getNom()         { return nom; }
    public String getPrenom()      { return prenom; }
    public String getNomComplet()  { return prenom + " " + nom; }
    public String getEmail()       { return email; }
    public String getMotDePasse()  { return motDePasse; }
    public Role   getRole()        { return role; }
    public String getPromo()       { return promo; }
    public boolean isAdmin()       { return role == Role.ADMIN; }
}

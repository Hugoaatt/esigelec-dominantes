package esigelec.data;

import esigelec.model.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Singleton — source de données centrale (remplace une BDD pour la démo).
 */
public class DataStore {

    private static DataStore instance;

    private List<Utilisateur>  utilisateurs  = new ArrayList<>();
    private List<Dominante>    dominantes    = new ArrayList<>();
    private List<Inscription>  inscriptions  = new ArrayList<>();
    private int inscriptionCounter = 1;

    // ── Singleton ──────────────────────────────────────────────
    private DataStore() { init(); }

    public static DataStore getInstance() {
        if (instance == null) instance = new DataStore();
        return instance;
    }

    // ── Initialisation des données ──────────────────────────────
    private void init() {
        // COMPTES
        utilisateurs.add(new Utilisateur("u0", "Admin", "Super", "admin@esigelec.fr",
                "admin123", Utilisateur.Role.ADMIN, null));

        utilisateurs.add(new Utilisateur("u1", "Bernard", "Lucas", "l.bernard@etu.esigelec.fr",
                "lucas123", Utilisateur.Role.ELEVE, "4A TIC"));
        utilisateurs.add(new Utilisateur("u2", "Rousseau", "Emma", "e.rousseau@etu.esigelec.fr",
                "emma123", Utilisateur.Role.ELEVE, "4A GEE"));
        utilisateurs.add(new Utilisateur("u3", "Allard", "Nathan", "n.allard@etu.esigelec.fr",
                "nathan123", Utilisateur.Role.ELEVE, "4A Sys. Emb."));
        utilisateurs.add(new Utilisateur("u4", "Laurent", "Chloé", "c.laurent@etu.esigelec.fr",
                "chloe123", Utilisateur.Role.ELEVE, "4A GEE"));
        utilisateurs.add(new Utilisateur("u5", "Martin", "Pierre", "p.martin@etu.esigelec.fr",
                "pierre123", Utilisateur.Role.ELEVE, "4A TIC"));
        utilisateurs.add(new Utilisateur("u6", "Dupont", "Sarah", "s.dupont@etu.esigelec.fr",
                "sarah123", Utilisateur.Role.ELEVE, "4A TIC"));
        utilisateurs.add(new Utilisateur("u7", "Petit", "Jules", "j.petit@etu.esigelec.fr",
                "jules123", Utilisateur.Role.ELEVE, "4A Sys. Emb."));

        // 14 DOMINANTES ESIGELEC ROUEN
        dominantes.add(new Dominante("d1",  "Intelligence Artificielle & Big Data",
                "IABD", "Info & Télécom",       25, 24, "Active",   "#2ab4a0"));
        dominantes.add(new Dominante("d2",  "Cybersécurité des Réseaux & IoT",
                "CERT", "Info & Télécom",       25, 20, "Active",   "#1a7ac2"));
        dominantes.add(new Dominante("d3",  "Digitalisation, Automatisation, Robotique & IA",
                "DARIA","Systèmes Embarqués",   30, 26, "Active",   "#7c6ef5"));
        dominantes.add(new Dominante("d4",  "Génie Électrique & Transport",
                "GET",  "Génie Élec. & Énergies",25,15,"En cours", "#f5a623"));
        dominantes.add(new Dominante("d5",  "Énergie & Développement Durable",
                "EDD",  "Génie Élec. & Énergies",20,20,"Clôturée", "#27ae60"));
        dominantes.add(new Dominante("d6",  "Mécatronique & Systèmes Embarqués",
                "MSE",  "Systèmes Embarqués",   25, 13, "En cours", "#e85d7a"));
        dominantes.add(new Dominante("d7",  "Ingénierie des Systèmes Embarqués Mobiles Autonomes",
                "ESMA", "Systèmes Embarqués",   25, 11, "En cours", "#0ea5e9"));
        dominantes.add(new Dominante("d8",  "Électronique des Systèmes Automobile & Aéronautique",
                "ESAA", "Élec. & Télécom",      25, 17, "Active",   "#a855f7"));
        dominantes.add(new Dominante("d9",  "Ingénierie des Télécommunications",
                "TLC",  "Élec. & Télécom",      25, 10, "En cours", "#1a7ac2"));
        dominantes.add(new Dominante("d10", "Big Data pour la Transformation Numérique",
                "BDTN", "Info & Télécom",       25, 13, "En cours", "#0ea5e9"));
        dominantes.add(new Dominante("d11", "Développement Logiciel Test & Qualité",
                "DLTQ", "Info & Télécom",       22, 22, "Clôturée", "#27ae60"));
        dominantes.add(new Dominante("d12", "Ingénieur Finance",
                "FIN",  "Humanités, Langues & Gestion", 25, 10, "En cours", "#e85d7a"));
        dominantes.add(new Dominante("d13", "Ingénieur d'Affaires — Informatique & Télécoms",
                "IAIT", "Humanités, Langues & Gestion", 25, 11, "En cours", "#7c6ef5"));
        dominantes.add(new Dominante("d14", "Ingénieur d'Affaires — Distribution Énergie & Signaux",
                "IADES","Humanités, Langues & Gestion", 25,  8, "En cours", "#f5a623"));

        // QUELQUES INSCRIPTIONS INITIALES
        ajouterInscription("u1", "d1", 1);
        ajouterInscription("u2", "d4", 1);
        ajouterInscription("u3", "d3", 1);
    }

    // ── AUTHENTIFICATION ───────────────────────────────────────
    public Optional<Utilisateur> authentifier(String email, String mdp) {
        return utilisateurs.stream()
                .filter(u -> u.getEmail().equalsIgnoreCase(email)
                          && u.getMotDePasse().equals(mdp))
                .findFirst();
    }

    // ── UTILISATEURS ───────────────────────────────────────────
    public List<Utilisateur> getUtilisateurs()   { return Collections.unmodifiableList(utilisateurs); }

    public List<Utilisateur> getEleves() {
        return utilisateurs.stream()
                .filter(u -> !u.isAdmin())
                .collect(Collectors.toList());
    }

    public List<Utilisateur> getElevesSansInscription() {
        Set<String> avecInscription = inscriptions.stream()
                .map(i -> i.getEleve().getId())
                .collect(Collectors.toSet());
        return getEleves().stream()
                .filter(u -> !avecInscription.contains(u.getId()))
                .collect(Collectors.toList());
    }

    public void ajouterUtilisateur(Utilisateur u) { utilisateurs.add(u); }

    public void supprimerUtilisateur(String id) {
        utilisateurs.removeIf(u -> u.getId().equals(id));
        inscriptions.removeIf(i -> i.getEleve().getId().equals(id));
    }

    // ── DOMINANTES ─────────────────────────────────────────────
    public List<Dominante> getDominantes()        { return Collections.unmodifiableList(dominantes); }

    public Optional<Dominante> getDominanteById(String id) {
        return dominantes.stream().filter(d -> d.getId().equals(id)).findFirst();
    }

    public void ajouterDominante(Dominante d)     { dominantes.add(d); }

    public void supprimerDominante(String id) {
        dominantes.removeIf(d -> d.getId().equals(id));
        inscriptions.removeIf(i -> i.getDominante().getId().equals(id));
    }

    public double getTauxRemplissageMoyen() {
        return dominantes.stream()
                .mapToDouble(Dominante::getTauxRemplissage)
                .average().orElse(0);
    }

    public long getNbSessionsCompletes() {
        return dominantes.stream().filter(Dominante::estComplet).count();
    }

    public int getTotalInscrits() {
        return getEleves().size();
    }

    // ── INSCRIPTIONS ───────────────────────────────────────────
    public List<Inscription> getInscriptions()    { return Collections.unmodifiableList(inscriptions); }

    public List<Inscription> getInscriptionsEleve(String eleveId) {
        return inscriptions.stream()
                .filter(i -> i.getEleve().getId().equals(eleveId))
                .sorted(Comparator.comparingInt(Inscription::getRang))
                .collect(Collectors.toList());
    }

    public List<Inscription> getInscriptionsDominante(String domId) {
        return inscriptions.stream()
                .filter(i -> i.getDominante().getId().equals(domId))
                .collect(Collectors.toList());
    }

    public boolean eleveDejaInscrit(String eleveId, String domId) {
        return inscriptions.stream()
                .anyMatch(i -> i.getEleve().getId().equals(eleveId)
                            && i.getDominante().getId().equals(domId));
    }

    public String ajouterInscription(String eleveId, String domId, int rang) {
        Optional<Utilisateur> eleve = utilisateurs.stream()
                .filter(u -> u.getId().equals(eleveId)).findFirst();
        Optional<Dominante> dom = dominantes.stream()
                .filter(d -> d.getId().equals(domId)).findFirst();

        if (eleve.isEmpty() || dom.isEmpty()) return "Erreur : introuvable.";
        if (dom.get().estComplet()) return "Cette dominante est complète.";
        if (eleveDejaInscrit(eleveId, domId)) return "Déjà inscrit à cette dominante.";

        String id = "INS-" + (inscriptionCounter++);
        Inscription ins = new Inscription(id, eleve.get(), dom.get(), rang);
        inscriptions.add(ins);
        dom.get().incrementerInscrits();
        return "OK:" + id;
    }

    public void validerInscription(String inscriptionId) {
        inscriptions.stream()
                .filter(i -> i.getId().equals(inscriptionId))
                .findFirst()
                .ifPresent(i -> i.setStatut(Inscription.Statut.VALIDEE));
    }

    public void refuserInscription(String inscriptionId) {
        inscriptions.stream()
                .filter(i -> i.getId().equals(inscriptionId))
                .findFirst()
                .ifPresent(i -> {
                    i.setStatut(Inscription.Statut.REFUSEE);
                    // Libérer la place
                    i.getDominante().setInscrits(
                        Math.max(0, i.getDominante().getInscrits() - 1)
                    );
                });
    }

    public void supprimerInscription(String inscriptionId) {
        Optional<Inscription> ins = inscriptions.stream()
                .filter(i -> i.getId().equals(inscriptionId)).findFirst();
        ins.ifPresent(i -> {
            i.getDominante().setInscrits(
                Math.max(0, i.getDominante().getInscrits() - 1)
            );
            inscriptions.remove(i);
        });
    }
}

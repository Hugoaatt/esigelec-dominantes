# ESIGELEC — Plateforme de Gestion des Choix de Dominantes

Application de bureau Java (Swing) permettant aux administrateurs de gérer les 14 dominantes
de l'ESIGELEC Rouen et aux étudiants de s'inscrire à leur choix de dominante.

---

## 📁 Arborescence du projet

```
esigelec/
├── run.bat                          ← Lancement Windows (double-clic)
├── run.sh                           ← Lancement Linux / macOS
├── README.md                        ← Ce fichier
└── src/
    └── esigelec/
        ├── Main.java                ← Point d'entrée principal
        │
        ├── model/                   ── Modèles de données
        │   ├── Utilisateur.java     ← Compte (Admin ou Élève)
        │   ├── Dominante.java       ← Une dominante (nom, code, places...)
        │   └── Inscription.java     ← Lien élève ↔ dominante + statut
        │
        ├── data/
        │   └── DataStore.java       ← Base de données en mémoire (Singleton)
        │
        └── ui/
            ├── Theme.java           ← Constantes visuelles + helpers Swing
            │
            ├── auth/
            │   └── LoginFrame.java  ← Écran de connexion
            │
            ├── admin/               ── Interface Administrateur
            │   ├── AdminFrame.java          ← Fenêtre principale + sidebar
            │   ├── DashboardPanel.java      ← Tableau de bord (KPIs + graphique)
            │   ├── BarChartPanel.java       ← Graphique barres (custom paint)
            │   ├── DominantesPanel.java     ← CRUD dominantes
            │   ├── ElevesPanel.java         ← Gestion étudiants
            │   └── InscriptionsPanel.java   ← Valider / refuser inscriptions
            │
            └── eleve/               ── Interface Étudiant
                ├── EleveFrame.java              ← Fenêtre principale + sidebar
                ├── EleveAccueilPanel.java        ← Accueil personnalisé + KPIs
                ├── EleveDominantesPanel.java     ← Catalogue + inscription
                └── EleveInscriptionsPanel.java   ← Suivi des inscriptions
```

---

## 🚀 Lancement rapide

### Prérequis
- **Java 17 ou supérieur** (JDK) — https://adoptium.net/
- Vérifiez : `java -version` et `javac -version` dans un terminal

### Windows
```
Double-cliquer sur run.bat
```
ou en ligne de commande :
```bat
cd esigelec
run.bat
```

### Linux / macOS
```bash
cd esigelec
chmod +x run.sh
./run.sh
```

### Manuel (IntelliJ IDEA / Eclipse)
1. Ouvrir le projet depuis le dossier `esigelec/`
2. Marquer `src/` comme **Sources Root**
3. Lancer `esigelec.Main`

---

## 🔐 Comptes de démonstration

| Rôle        | Email                            | Mot de passe |
|-------------|----------------------------------|--------------|
| Admin       | admin@esigelec.fr                | admin123     |
| Élève       | l.bernard@etu.esigelec.fr        | lucas123     |
| Élève       | e.rousseau@etu.esigelec.fr       | emma123      |
| Élève       | n.allard@etu.esigelec.fr         | nathan123    |
| Élève       | c.laurent@etu.esigelec.fr        | chloe123     |
| Élève       | p.martin@etu.esigelec.fr         | pierre123    |
| Élève       | s.dupont@etu.esigelec.fr         | sarah123     |
| Élève       | j.petit@etu.esigelec.fr          | jules123     |

---

## 🎓 Les 14 Dominantes ESIGELEC Rouen

| Code  | Dominante                                              | Département              |
|-------|--------------------------------------------------------|--------------------------|
| IABD  | Intelligence Artificielle & Big Data                   | Info & Télécom           |
| CERT  | Cybersécurité des Réseaux & IoT                        | Info & Télécom           |
| BDTN  | Big Data pour la Transformation Numérique              | Info & Télécom           |
| DLTQ  | Développement Logiciel Test & Qualité                  | Info & Télécom           |
| DARIA | Digitalisation, Automatisation, Robotique & IA        | Systèmes Embarqués       |
| MSE   | Mécatronique & Systèmes Embarqués                      | Systèmes Embarqués       |
| ESMA  | Ingénierie des Systèmes Embarqués Mobiles Autonomes    | Systèmes Embarqués       |
| GET   | Génie Électrique & Transport                           | Génie Élec. & Énergies   |
| EDD   | Énergie & Développement Durable                        | Génie Élec. & Énergies   |
| ESAA  | Électronique des Systèmes Automobile & Aéronautique   | Élec. & Télécom          |
| TLC   | Ingénierie des Télécommunications                      | Élec. & Télécom          |
| FIN   | Ingénieur Finance                                      | Humanités, Langues & Gest|
| IAIT  | Ingénieur d'Affaires — Informatique & Télécoms        | Humanités, Langues & Gest|
| IADES | Ingénieur d'Affaires — Distribution Énergie & Signaux | Humanités, Langues & Gest|

---

## ✨ Fonctionnalités

### Interface Admin
- **Tableau de bord** : KPIs (14 dominantes, sessions complètes, taux remplissage, étudiants, sans session), graphique barres, liste des étudiants sans session
- **Dominantes** : tableau complet, ajouter/modifier/supprimer, barres de remplissage colorées
- **Étudiants** : liste avec recherche en temps réel, ajouter/supprimer un étudiant, afficher le planning
- **Inscriptions** : valider / refuser / supprimer une inscription, inscription manuelle via sélecteur

### Interface Élève
- **Accueil** : bienvenue personnalisé, mini-KPIs, liste de ses inscriptions avec statuts
- **Dominantes** : grille des 14 cartes avec filtres (recherche + département), taux de remplissage, bouton d'inscription avec choix du rang de vœu
- **Mes Inscriptions** : tableau détaillé, panneau de détail intégré (split), annulation, popup de détail complet

---

## 🏗️ Architecture

- **Pattern Singleton** : `DataStore` centralise toutes les données
- **Pattern MVC** : modèles séparés des vues, pas de logique dans les panneaux UI
- **Swing pure** : aucune dépendance externe, 100% standard Java SE
- **Theme centralisé** : toutes les couleurs, polices et helpers dans `Theme.java`

---

*Projet réalisé dans le cadre du PDL — ESIGELEC Rouen 2025-2026*

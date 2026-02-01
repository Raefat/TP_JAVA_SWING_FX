# Event Manager - Gestionnaire d'Événements

Une application JavaFX complète pour la gestion d'événements, de participants et d'inscriptions.

---

## 📋 Table des Matières

- [Objectif du Projet](#objectif-du-projet)
- [Fonctionnalités du Projet](#fonctionnalités-du-projet)
- [MCD - Modèle Conceptuel de Données](#mcd---modèle-conceptuel-de-données)
- [Architecture du Projet](#architecture-du-projet)
- [Prérequis](#prérequis)
- [Installation](#installation)
- [Utilisation](#utilisation)
- [Vidéo de Démonstration](#vidéo-de-démonstration)

---

## 🎯 Objectif du Projet

L'objectif de **Event Manager** est de fournir une solution complète et intuitive pour la gestion d'événements. Cette application permet aux organisateurs de :

- Gérer efficacement les événements (création, modification, suppression)
- Gérer la base de participants (informations personnelles)
- Gérer les inscriptions aux événements
- Consulter des statistiques en temps réel sur la fréquentation
- Filtrer et rechercher rapidement les informations

L'application vise à simplifier la planification et le suivi d'événements tout en offrant une interface utilisateur moderne et responsive.

---

## ✨ Fonctionnalités du Projet

### 📅 Gestion des Événements

- **Création d'événements** avec :
  - Titre
  - Lieu
  - Date
  - Capacité maximale

- **Modification des événements** existants
- **Suppression d'événements** (avec confirmation)
- **Filtrage par lieu** : Rechercher des événements par leur localisation
- **Filtrage par date** : Trouver des événements à une date spécifique
- **Affichage du taux de remplissage** en temps réel (ex: 45/100 (45%))

### 👥 Gestion des Participants

- **Création de participants** avec :
  - Nom
  - Email

- **Modification des informations participants**
- **Suppression de participants** (avec confirmation)
- **Recherche avancée** par nom, prénom ou email
- **Affichage en tableau** triable

### 📝 Gestion des Inscriptions

- **Inscription de participants aux événements**
- **Filtrage par événement** : Voir tous les inscrits à un événement
- **Filtrage par participant** : Voir tous les événements d'un participant
- **Suppression d'inscriptions**
- **Affichage de la date d'inscription**

- **Validation automatique** :
  - Vérification de la capacité maximale
  - Prévention des doublons (un participant ne peut pas s'inscrire deux fois au même événement)

### 📊 Statistiques

- **Tableau de bord global** affichant :
  - Nombre total d'événements
  - Nombre total de participants
  - Nombre total d'inscriptions

- **Graphique à barres** montrant le nombre de participants par événement
- **Rafraîchissement automatique** des statistiques
- **Visualisation claire** de la popularité des événements

### 🔧 Autres Fonctionnalités

- **Interface en onglets** pour une navigation intuitive
- **Messages de confirmation** pour les actions destructives
- **Gestion d'erreurs** avec messages clairs
- **Design responsive** avec JavaFX
- **Base de données SQLite** intégrée
- **Interface en français**

---

## 🗄️ MCD - Modèle Conceptuel de Données

### Schéma de la Base de Données

![MCD](2.png)

### Relations

- **EVENEMENT (1) ─── (N) INSCRIPTION** : Un événement peut avoir plusieurs inscriptions
- **PARTICIPANT (1) ─── (N) INSCRIPTION** : Un participant peut avoir plusieurs inscriptions
- **INSCRIPTION (N) ─── (1) EVENEMENT** : Une inscription concerne un seul événement
- **INSCRIPTION (N) ─── (1) PARTICIPANT** : Une inscription concerne un seul participant

### Contraintes

- `capacite_max` doit être supérieur à 0
- `email` du participant doit être unique
- Un participant ne peut être inscrit qu'une seule fois à un événement donné
- Le nombre d'inscriptions par événement ne peut pas dépasser `capacite_max`

---

## 🏗️ Architecture du Projet

### Structure du Projet

```
eventmanager/
│
├── pom.xml                                    # Configuration Maven
│
└── src/
    └── main/
        ├── java/
        │   └── com/
        │       └── evenementiel/
        │           ├── MainApp.java              # Point d'entrée de l'application
        │           │
        │           ├── controller/
        │           │   └── MainController.java  # Contrôleur principal JavaFX
        │           │
        │           ├── dao/
        │           │   ├── EvenementDAO.java    # Accès aux données événements
        │           │   ├── ParticipantDAO.java  # Accès aux données participants
        │           │   └── InscriptionDAO.java # Accès aux données inscriptions
        │           │
        │           ├── model/
        │           │   ├── Evenement.java      # Modèle entité Événement
        │           │   ├── Participant.java    # Modèle entité Participant
        │           │   └── Inscription.java   # Modèle entité Inscription
        │           │
        │           └── util/
        │               └── DatabaseManager.java  # Gestion de la connexion BDD
        │
        └── resources/
            ├── styles.css                      # Styles CSS optionnels
            └── eventmanager.db               # Base de données SQLite
```

### Architecture en Couches

![Architecture](1.png)

### Flux de Données

**Exemple : Création d'un événement**

```
Utilisateur
    │
    │ [Clique sur "Ajouter"]
    ▼
MainController.showEvenementDialog()
    │
    │ [Affiche formulaire de saisie]
    ▼
Utilisateur
    │
    │ [Remplit et valide le formulaire]
    ▼
MainController
    │
    │ [Crée objet Evenement]
    ▼
EvenementDAO.create(Evenement)
    │
    │ [Génère SQL INSERT]
    ▼
DatabaseManager.getConnection()
    │
    │ [Retourne connexion SQLite]
    ▼
Base de données
    │
    │ [Exécute et persiste]
    ▼
Confirmation → UI
```

### Pattern Utilisés

1. **MVC (Model-View-Controller)**
   - **Model** : Classes du package `model`
   - **View** : Composants JavaFX dans `MainController`
   - **Controller** : `MainController` gère la logique

2. **DAO (Data Access Object)**
   - Séparation entre logique métier et persistance
   - Chaque entité a son DAO dédié
   - Facilite les tests et maintenance

3. **Singleton Pattern** (DatabaseManager)
   - Une seule instance de connexion à la base
   - Gestion optimisée des ressources

---

## 📦 Prérequis

- **Java 11 ou supérieur** (recommandé : Java 17)
- **JavaFX 17.0.2**
- **Maven 3.6+**
- **Système d'exploitation** : Windows, macOS, ou Linux

---

## 🚀 Installation

### Depuis le code source

1. **Cloner ou télécharger** le projet

2. **Ouvrir le projet** dans NetBeans ou votre IDE préféré

3. **Compiler** avec Maven :
```bash
mvn clean package
```

4. **Exécuter** l'application :
```bash
mvn javafx:run
```

### Depuis l'installateur

1. **Télécharger** l'installateur `EventManager-1.0.0.exe`

2. **Exécuter** l'installateur

3. **Suivre** les instructions d'installation

4. **Lancer** l'application depuis :
   - Le menu Démarrer
   - Le raccourci bureau créé

---

![demo](vid.mp4)

## 📝 Auteurs

**Développé par :** Raefet Ouafiq

**Année :** 2026

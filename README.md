# ZombieHunterApp — Réseau Survivance

Application mobile Android développée en 24h lors du hackathon AMC ApplETS 2025.

L'application met en relation des **chasseurs de zombies** et des **demandeurs** dans une ville post-apocalyptique. Les demandeurs publient des missions géolocalisées (offres), les chasseurs les acceptent, complètent la tâche sur le terrain et soumettent une photo comme preuve.

---

## Fonctionnalités

- **Carte interactive** (OSMDroid / OpenStreetMap) avec marqueurs des offres actives et position GPS en temps réel
- **Système d'offres** : création, consultation et complétion de missions géolocalisées avec photo
- **Classement des chasseurs** : liste triée avec score, côte et statistiques individuelles
- **Authentification** : inscription et connexion avec rôle chasseur ou demandeur
- **Offre d'urgence** : déclenchée par secousse du téléphone via l'accéléromètre, crée automatiquement une offre à la position GPS actuelle

---

## Stack technique

| Couche | Technologie |
|--------|-------------|
| Langage | Kotlin |
| UI | Android natif (XML layouts, CardView, ListView) |
| Carte | OSMDroid 6.1.17 |
| Réseau | Volley 1.2.1 |
| Images | Glide 5.0.5 |
| GPS | Google Play Services Location |
| Backend | API REST PHP (JSON) |
| Build | Gradle / AGP 8.9.2 |

---

## Architecture

Le projet utilise le **patron Observateur** (Subject/Observer) pour synchroniser les données entre le backend et l'interface :

```
ModeleOffre / ModeleUtilisateur  (Singleton — Sujet)
        │
        ├── ObservateurOffres  (interface)
        │       └── OffreActivity, MapActivity
        │
        └── ObservateurUtilisateurs  (interface)
                └── ChasseurActivity, MapActivity
```

Chaque modèle gère sa propre file de requêtes Volley et notifie ses observateurs lors des mises à jour réseau. Les activités se branchent/débranchent dans `onStart` / `onStop`.

---

## Prérequis

- Android Studio Hedgehog ou plus récent
- Android SDK API 26+
- Un appareil ou émulateur avec les Google Play Services (GPS)
- Accès au backend PHP (voir section Configuration)

## Installation

```bash
git clone https://github.com/laframboisemario19/ZombieHunterApp.git
cd ZombieHunterApp/app
```

Ouvrir le dossier `app/` dans Android Studio, synchroniser Gradle, puis lancer sur un appareil ou émulateur.

## Configuration

L'URL du backend est définie dans les modèles (`ModeleOffre`, `ModeleUtilisateur`, `ConnecterDialog`, `InscriptionDialog`, `CreeOffreActivity`). Remplacer l'adresse IP par votre propre serveur si vous souhaitez déployer votre propre instance.

---

## Équipe

Développé en 24h par Mario Laframboise, Julien Lamontagne, Guillaume Foisy, Laurent Dumesnil et Eduardo Torres — AMC ApplETS Hackathon 2025.

# HealthReminder

Application Android de suivi des habitudes de santé, réalisée en Java et XML dans le cadre du projet de développement mobile (4IIR).

## Fonctionnalités

| Écran | Description |
|-------|-------------|
| F1 – Connexion | Connexion avec contrôle du courriel et du mot de passe |
| F2 – Inscription | Création de compte avec confirmation du mot de passe |
| F3 – Accueil | Résumé de la journée, objectifs et habitudes du jour |
| F4 – Habitudes | Ajout, modification, suivi et suppression des habitudes |
| F5, F7, F8 – Suivi | Hydratation, sommeil et activité physique par date |
| F6 – Médicaments | Liste des médicaments, horaires et prises |
| F9 – Rappels | Création, activation et suppression des rappels |
| F10 – Historique | Calendrier et entrées par date |
| F11 – Statistiques | Graphiques sur 7 ou 30 jours |
| F12 – Profil | Informations, objectifs et préférences |

## Structure

```text
app/src/main/
├── java/com/example/healthreminder/
│   ├── data/          HabitStore
│   └── ui/
│       ├── auth/          LoginActivity, RegisterActivity
│       ├── home/          AccueilActivity
│       ├── habits/        HabitudesActivity
│       ├── tracking/      SuiviActivity
│       ├── medications/   MedicamentsActivity
│       ├── reminders/     RappelsActivity
│       ├── history/       HistoriqueActivity
│       ├── statistics/    StatistiquesActivity, ProgressChartView
│       ├── profile/       ProfilActivity
│       └── common/        ScreenActivity, UiKit, UiSession
└── res/               layouts, drawables, textes, couleurs et styles
```

Les données sont conservées en mémoire pendant l'exécution de l'application.

## Lancer le projet

1. Ouvrir le dossier dans Android Studio.
2. Laisser Gradle se synchroniser.
3. Sélectionner le module `app` puis cliquer sur **Run**.

Configuration : SDK 36, Android 8.0 minimum.

# AI Calorie Tracker

Application Android native de suivi des calories, en **Java + XML** (sans Kotlin, Compose ni WebView).
Projet EMSI — Développement Mobile 2026-2027.

Responsables : Haitam Barchichou · Maha Elhouta · Nour Labriki · Sassi Soundous

## Fichier APK

L'APK prêt à installer se trouve ici : **[apk/AI-Calorie-Tracker.apk](apk/AI-Calorie-Tracker.apk)**
(également disponible dans la section *Releases* du dépôt).

Généré depuis Android Studio : *Build → Generate Bundle(s) / APK(s) → Generate APK(s)* (variante debug, signée avec la clé de debug).
Installation : copier l'APK sur un téléphone Android 8.0+ et l'ouvrir (autoriser l'installation depuis des sources inconnues),
ou `adb install AI-Calorie-Tracker.apk`.

## Écrans

Home (dashboard) · Food Journal · Add Food · AI Scanner (mode démo) · Statistics · Profile & Goals

## Lancer le projet

1. Cloner le dépôt et l'ouvrir dans Android Studio.
2. Gradle JDK : le JDK embarqué d'Android Studio (`jbr`).
3. Lancer **Run ▶** sur un émulateur ou un téléphone Android 8.0+ (API 26+).

Tests unitaires : `./gradlew :app:testDebugUnitTest`

## Backend

Le dossier [backend](backend) contient une API REST en **ASP.NET Core (C#)** reliée à une base **SQL Server** :
aliments, profil, journal, résumé du jour et statistiques.

- Lancer l'API et créer la base : [backend/README.md](backend/README.md)
- Liste des endpoints : [backend/API.md](backend/API.md)

L'application envoie le profil et le journal à cette API, et relit les données du serveur en ouvrant l'accueil.
**Le serveur est facultatif :** sans lui, l'APK fonctionne normalement avec les données du téléphone.

## Documentation

Le rapport complet (architecture, fonctionnalités, composants Android utilisés, tests réalisés, limites) est dans [RAPPORT_FINAL.md](RAPPORT_FINAL.md).

> Le scanner « IA » est une **simulation** clairement indiquée dans l'application : aucun modèle de reconnaissance n'est embarqué.

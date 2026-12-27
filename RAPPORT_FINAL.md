# AI Calorie Tracker — Rapport final (version 2, simplifiée)

Projet EMSI · Développement Mobile 2026-2027
Responsables : Haitam Barchichou · Maha Elhouta · Nour Labriki · Sassi Soundous

Application Android native en **Java + XML** (sans Kotlin, Compose ni WebView). Elle fonctionne seule, et se synchronise
avec un backend quand il est allumé (partie 9).
Package : `com.example.ai_tracker` · minSdk 26 (Android 8.0) · targetSdk 34 · compileSdk 37.

## 1. Lancer le projet

1. Ouvrir le dossier dans Android Studio (Gradle JDK : `jbr`, celui d'Android Studio).
2. Synchroniser Gradle, puis **Run ▶** sur un émulateur ou un téléphone Android 8.0+.

## 2. Répartition

| Membre | Partie | Fichiers Java |
|---|---|---|
| Haitam Barchichou | Accueil, onglets, menu, aliments | `MainActivity`, `BaseActivity`, `Food`, `FoodDatabase` |
| Maha Elhouta | Ajout, détail, journal | `AddFoodActivity`, `FoodDetailActivity`, `JournalActivity`, `FoodAdapter` |
| Nour Labriki | Profil, statistiques, lignes du journal | `ProfileActivity`, `StatisticsActivity`, `UserProfile`, `DayTotals`, `EntryAdapter` |
| Sassi Soundous | Sauvegarde, scanner, rappel, serveur | `JournalManager`, `FoodEntry`, `ScannerActivity`, `PhotoAnalyzer`, `ReminderReceiver`, `ServerSync` |

## 3. Fonctionnement

- **Données** : `JournalManager` garde le journal en JSON et `UserProfile` garde le profil, tous deux dans les SharedPreferences. Chaque écran relit les données quand il s'affiche.
- **Navigation** : six onglets écrits une seule fois dans `BaseActivity`. L'accueil reste toujours en dessous : Retour y ramène.
- **Objectif de calories** : formule de Mifflin-St Jeor × activité (1,2 à 1,725), puis −500, 0 ou +300 kcal ; minimum 1 200 kcal.
- **Macronutriments** : 30 % protéines, 45 % glucides, 25 % lipides.
- **Objectif atteint** : entre 85 % et 105 % des calories prévues.
- **Premier lancement** : données de démonstration sur 7 jours.

## 4. Écrans

| Écran | Contenu |
|---|---|
| Home | Anneau des calories et nutriments |
| Food Journal | Choix du jour, total, liste ; modifier, supprimer |
| Add Food | Recherche et catégorie parmi 47 aliments |
| Food details | Quantité en grammes, repas, valeurs recalculées en direct |
| AI Scanner (demo) | Photo de la galerie, analyse simulée, ajout au journal |
| Statistics | Moyenne, objectifs atteints, 7 derniers jours |
| Profile & Goals | Informations, objectif, calcul automatique des calories, rappel |

## 5. Composants Android utilisés

| Composant | Où |
|---|---|
| EditText, Spinner | recherche, quantité, profil |
| RadioButton / RadioGroup, CheckBox | profil |
| ListView + ArrayAdapter | Journal, Add Food |
| TableLayout | détail, statistiques |
| FrameLayout | anneau (Home), photo (Scanner) |
| ConstraintLayout | ligne de liste (`item_row.xml`) |
| ActionBar + Options Menu | écrans à onglets (`menu_main.xml`) |
| PopupMenu | actions sur un aliment du journal |
| AlertDialog | suppression, réinitialisation, À propos |
| DatePickerDialog / TimePickerDialog | date du journal / heure du rappel |
| Intent + putExtra | aliment, date et entrée envoyés au détail |
| Cycle de vie | `MainActivity` |

## 6. Ce qui a été simplifié

De 5 250 à environ 1 860 lignes de Java (en-têtes et liaison au serveur compris). Remplacé ou retiré :
- vues dessinées avec Canvas et animations → `ProgressBar` ;
- tri des aliments, unités (portion, once) et boutons + / − → quantité en grammes ;
- objectif de calories et macros saisis à la main → toujours calculés ;
- copie au lendemain, repas sur l'accueil, répartition des macros dans les statistiques, poids cible → retirés ;
- conseil du jour et progression du poids → retirés ;
- application bloquée en portrait → plus de code de rotation ;
- Android 7 n'est plus pris en charge (minimum Android 8.0), ce qui évite du code de compatibilité.

Les données de l'ancienne version ne sont pas reprises : l'application repart des données de démonstration.

## 7. Tests réellement effectués

- Compilation debug : réussie.
- Tests unitaires : 5 sur 5 réussis (`NutritionCalculationsTest`).
- Lint : 0 erreur, 32 avertissements.
- Émulateur (Android API 37), aucun plantage dans les journaux :
  - les six écrans et le détail s'affichent ;
  - recherche « rice », filtre par catégorie, ajout, modification, suppression ;
  - refus d'une quantité de 0 g et d'un poids vide ;
  - ajout à une date passée choisie dans le calendrier ;
  - poids 68 → 70 kg : objectif 1 730 → 1 760 kcal ;
  - scanner : photo de légumes verts → « Mixed salad », ajoutée au journal ;
  - rappel réglé à 17:10 : notification reçue à 17:10, alarme du lendemain programmée ;
  - données conservées après fermeture forcée ; réinitialisation ; À propos.

**Non testé :** un vrai téléphone, les versions d'Android 8 à 16, la première demande d'autorisation des notifications (déjà accordée sur l'émulateur).

## 8. Limites

- **Le scanner est une simulation**, annoncée dans l'application : l'aliment est choisi selon la couleur moyenne de la photo. Pour une vraie IA, remplacer `PhotoAnalyzer.findFood()`.
- Photo de la galerie uniquement, pas de caméra.
- Le rappel peut arriver avec jusqu'à 10 minutes de retard et doit être réenregistré après un redémarrage du téléphone.
- Interface en anglais.
- Sans compte utilisateur, une nouvelle installation crée un nouveau profil sur le serveur.

## 9. Backend (dossier `backend`)

API REST en ASP.NET Core (C#) avec Entity Framework Core et SQL Server.
Elle est reliée à l'application par une seule classe Java, `ServerSync` :

- après chaque enregistrement sur le téléphone, le profil et tout le journal sont envoyés au serveur ;
- à l'ouverture de l'accueil, l'application relit le serveur et met l'écran à jour ;
- si le serveur est éteint, l'application continue avec ses données, et l'envoi repart plus tard ;
- si les deux ont changé, c'est le téléphone qui gagne ;
- les réglages du rappel sont envoyés mais pas relus, car l'alarme appartient au téléphone.

- **Base `AICalorieTracker`** : 7 tables et 6 clés étrangères. `UserProfiles` et `FoodEntries` contiennent les données
  de l'utilisateur ; `Foods`, `FoodCategories`, `Meals`, `ActivityLevels` et `Goals` sont des listes de référence.
- **14 endpoints** : aliments, profil, journal (ajouter, lire, modifier, supprimer, remplacer), résumé du jour, statistiques.
- **Calculs** : les calories, l'objectif et les statistiques sont calculés, pas stockés.
- **Moteur** : développé sur SQL Server 2025, en niveau de compatibilité 160 (SQL Server 2022).

**Tests réellement effectués :**
- 50 tests de l'API sur 50, avec lecture directe dans SQL Server ;
- 435 calculs identiques à ceux du code Java ;
- réponse 503 quand la base est inaccessible ;
- depuis l'application sur l'émulateur : ajout, modification, suppression, réinitialisation, retrouvés dans SQL Server ;
- changement du nom, du poids et d'une quantité dans SQL Server : visible dans l'application ;
- serveur éteint : l'application marche, et les changements arrivent dans SQL Server une fois le serveur rallumé ;
- profil supprimé du serveur : recréé automatiquement.

**Non testé :** la liaison depuis un vrai téléphone (USB), et un vrai moteur SQL Server 2022.

**Limite :** l'API n'a pas d'authentification, comme l'application. Elle n'est accessible que depuis le PC.

Détails : [backend/README.md](backend/README.md) et [backend/API.md](backend/API.md).

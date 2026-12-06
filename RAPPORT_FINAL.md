# AI Calorie Tracker — Rapport final

Projet EMSI · Développement Mobile 2026-2027
Responsables : [NOM ET PRÉNOM ÉTUDIANT 1] · [NOM ET PRÉNOM ÉTUDIANT 2]

Application Android native, **100 % Java + XML** (aucun Kotlin, Compose, WebView ni serveur).
Package : `com.example.ai_tracker` · minSdk 24 · targetSdk / compileSdk 37 · AGP 9.5.3 · Gradle 9.6.0.

---

## 1. Lancer le projet

1. Ouvrir le dossier `AI-Tracker` dans Android Studio.
2. Gradle JDK : celui d'Android Studio (`File > Settings > Build Tools > Gradle > Gradle JDK = jbr`).
3. Sync Gradle, puis **Run ▶** sur un émulateur ou un téléphone Android 7.0+ (API 24+).

En ligne de commande (PowerShell, depuis le dossier du projet) :

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"; .\gradlew.bat :app:assembleDebug
```

Tests unitaires : `.\gradlew.bat :app:testDebugUnitTest`

> Le projet a été créé à partir du modèle Compose d'Android Studio. Les fichiers Kotlin du modèle
> (`MainActivity.kt`, `ui/theme/*.kt`, tests d'exemple) ont été supprimés, car Kotlin et Compose sont interdits.
> Les plugins Kotlin/Compose ont été retirés de Gradle.

---

## 2. Architecture

```
app/src/main/java/com/example/ai_tracker/
├── activities/  BaseActivity (toolbar, navigation, Options Menu, reset/about)
│                MainActivity (Dashboard), JournalActivity, AddFoodActivity,
│                FoodDetailActivity, ScannerActivity, StatisticsActivity, ProfileActivity
├── adapters/    FoodAdapter, JournalAdapter            (ArrayAdapter + ViewHolder)
├── managers/    NutritionManager (journal, singleton), ProfileManager (SharedPreferences),
│                FoodDatabase (47 aliments), FoodRecognizer (interface) + DemoFoodRecognizer,
│                ReminderManager (AlarmManager) + ReminderReceiver (notification)
├── models/      Food, FoodCategory, FoodEntry, Meal, MealType, NutritionTotals, NutritionGoal,
│                UserProfile, GoalType, ActivityLevel, Gender, DailySummary, ScanResult, EntrySource
├── utils/       Constants, DateUtils, FormatUtils, NutritionCalculator, UiUtils
└── views/       CircularProgressView, BarChartView, DonutChartView   (Canvas personnalisé)
```

**Flux de données.** Toutes les données passent par deux singletons :

- `NutritionManager` stocke le journal en JSON dans SharedPreferences.
- `ProfileManager` stocke le profil et les objectifs.

Chaque écran relit ces managers dans `onResume()`. Un ajout, une modification ou une suppression se répercute donc sur le Dashboard, le Journal et les Statistiques.

Au premier lancement, des données de démo **déterministes** sont créées : 6 jours passés et aujourd'hui, calculés relativement à la date du jour. Aucun calcul nutritionnel n'utilise de valeur aléatoire.

**Calculs** (`NutritionCalculator`) :
- Besoins énergétiques : formule de Mifflin-St Jeor × niveau d'activité (1,2 à 1,9), puis −500 kcal (perte), 0 (maintien) ou +300 kcal (prise). Minimum 1 200 kcal.
- Macronutriments :
  - protéines = poids × 2,0, 1,6 ou 1,8 g/kg selon l'objectif ;
  - lipides = 27 % des kcal ;
  - glucides = le reste des calories.
- Objectif « atteint » : entre 85 % et 105 % de l'objectif calorique. « Dépassé » : au-delà de 105 %.
- Progression du poids : (poids de départ − poids actuel) / (poids de départ − poids cible).

**Navigation.** Une barre de navigation inférieure personnalisée à 6 onglets (`view_bottom_nav.xml`) ; `BottomNavigationView` est limité à 5. Tout passe par des Intents :

- La pile reste `[Dashboard, onglet]`, donc « Retour » ramène toujours au Dashboard.
- Les écrans secondaires (FoodDetail) reçoivent leurs données par `putExtra()` / `getStringExtra()` / `getLongExtra()` : date, repas, aliment, entrée, écran à ouvrir.
- Après un ajout, l'app revient au Dashboard puis ouvre le Journal sur la bonne date, avec la nouvelle entrée mise en évidence (`singleTop` + `onNewIntent`).

---

## 3. Fonctionnalités par écran

| Écran | Contenu |
|---|---|
| **Home / Dashboard** | Date, salutation selon l'heure, avatar (initiales). Carte principale avec anneau de progression animé : kcal restantes, consommé, objectif, % et badge d'état (*Ready to start / On track / Goal reached / Over goal*). La carte passe au rouge en cas de dépassement. Protéines, glucides et lipides avec barres. Accès rapides Ajouter et Scanner. Résumé des 4 repas. Conseil du jour calculé à partir des données. |
| **Food Journal** | Sélecteur de date (◀ ▶ + DatePickerDialog). Carte résumé : anneau et TableLayout « mangé / objectif / reste ». Groupes Petit-déjeuner, Déjeuner, Dîner, En-cas (ListView + ArrayAdapter, 4 types de lignes). PopupMenu par aliment : modifier, copier au lendemain, supprimer. AlertDialog avant suppression. Total du jour. État vide illustré. |
| **Add Food** | Recherche en direct (TextWatcher). Filtres par catégorie (chips). Tri via PopupMenu : nom, kcal, protéines. Base de 47 aliments. Repas pré-sélectionné selon l'heure. |
| **Food Detail** | Valeurs pour la quantité choisie, recalculées en direct. Quantité avec boutons − et +. Spinner d'unité (grammes, portion, once, avec conversion). RadioGroup de repas. Tableau nutritionnel pour 100 g (TableLayout). Mode édition avec suppression dans le menu. Validation de la quantité (1 à 2 000 g). |
| **AI Scanner** | Zone de scan (cadre, coins animés, ligne de balayage). Choix d'une photo dans la galerie (aperçu réduit en mémoire). « Analyze food » lance une analyse en arrière-plan avec étapes et animation. Résultat : nom, kcal, protéines, glucides, lipides, portion estimée, indice de correspondance. Spinner de repas et « Add to journal ». Lien « Search manually ». Bandeau clair « Demo mode ». |
| **Statistics** | 4 cartes : moyenne quotidienne, jours où l'objectif est atteint, aujourd'hui, protéines moyennes. Graphique en barres des 7 jours avec ligne d'objectif et couleurs atteint / dépassé / sous. Donut de répartition des macronutriments avec légende. Historique des 7 jours en tableau (TableRow) avec statut. Tout est calculé à partir du journal. |
| **Profile & Goals** | Carte d'identité vivante : IMC, objectif, progression réelle vers le poids cible. Nom, âge, sexe (RadioGroup), taille, poids, poids cible. Activité (Spinner). Objectif (RadioButtons). Calcul automatique (CheckBox) ou saisie manuelle, avec vérification de cohérence des macros. Préférences en CheckBox : conseils, rappel. Heure du rappel via TimePickerDialog. Validation avec `setError`. Sauvegarde, qui met à jour le Dashboard et les Statistiques. |

**Menus :**
- *Options Menu* présent sur tous les écrans :
  - **Settings** : ouvre le profil directement sur les préférences ;
  - **Reset demo data** : AlertDialog de confirmation ;
  - **About** : AlertDialog d'information.
- Le Journal ajoute **Calendrier** et **Go to today**.
- FoodDetail en mode édition ajoute **Delete**.

---

## 4. Composants Android demandés et où ils sont utilisés

| Composant | Emplacement |
|---|---|
| TextView, Button, ImageView | partout |
| EditText | recherche, quantité, formulaire profil |
| RadioButton / RadioGroup | repas (FoodDetail), sexe et objectif (Profile) |
| CheckBox | calcul auto, conseils, rappel (Profile) |
| Spinner | unité (FoodDetail), repas (Scanner), activité (Profile) |
| ListView + ArrayAdapter | Journal (`JournalAdapter`), Add Food (`FoodAdapter`) |
| LinearLayout, ConstraintLayout, FrameLayout | tous les layouts (Dashboard en ConstraintLayout, zone de scan en FrameLayout) |
| TableLayout | résumé du Journal, tableau nutritionnel, historique des Statistiques |
| Toolbar | `view_toolbar.xml`, avec titre et actions sur chaque écran |
| Options Menu | `menu_main.xml`, `menu_journal.xml`, `menu_food_detail.xml` |
| PopupMenu | actions sur un aliment (`popup_entry.xml`), tri (`popup_sort.xml`) |
| AlertDialog | suppression, réinitialisation, À propos |
| DatePickerDialog | date du Journal |
| TimePickerDialog | heure du rappel de repas |
| Intents + putExtra / getStringExtra | navigation complète |
| SharedPreferences | profil et journal |
| Shape XML personnalisés | `bg_card`, `bg_card_hero`, `bg_button_primary`, `bg_scan_frame`, `bg_chip`, `bg_segment`, etc. (75 drawables) |
| Cycle de vie | `MainActivity` redéfinit onStart, onResume, onPause, onStop et onDestroy, avec commentaires et logs |

Ressources centralisées dans `colors.xml`, `strings.xml`, `dimens.xml` et `themes.xml` (styles de texte, cartes, boutons, champs). Chaque fichier Java et XML créé porte l'en-tête demandé (noms à compléter).

---

## 5. Tests réellement effectués

**Compilation et analyse** (exécutées, dernier passage après toutes les corrections) :
- `gradlew clean :app:assembleDebug` : **BUILD SUCCESSFUL**.
- `gradlew :app:testDebugUnitTest` : **12 tests, 0 échec, 0 erreur**. Fichier `NutritionCalculationsTest.java` :
  - base ≥ 30 aliments, sans doublon et cohérente (4/4/9 kcal) ;
  - proportionnalité des quantités ;
  - totaux d'un repas ;
  - Mifflin-St Jeor (valeurs de référence) ;
  - minimum de 1 200 kcal ;
  - macros égales à l'objectif ;
  - tolérance 85 à 105 % ;
  - répartition à 100 % ;
  - IMC ;
  - progression du poids ;
  - recherche ;
  - formatage.
- `gradlew :app:lintDebug` : **0 erreur**, 45 avertissements non bloquants (suggestions de style, RTL, versions).

**Sur émulateur** (Pixel « Medium Phone », API 37, 1080×2400), vérifiés par capture d'écran et lecture de l'arbre d'interface :
- Dashboard : valeurs cohérentes avec le journal (1 161 kcal / 1 730, 67 %).
- Journal :
  - suppression via PopupMenu, puis AlertDialog : total 1 161 → 1 119 kcal ;
  - « Copy to next day » ;
  - état vide du lendemain ;
  - DatePickerDialog (3 décembre : 1 739 kcal, « 9 kcal over goal ») ;
  - « Go to today ».
- Add Food : recherche « rice » (2 résultats), filtre Protein (8 aliments), tri « protéines ».
- Food Detail :
  - + (1,5 portion = 180 g = 297 kcal) ;
  - passage en grammes ;
  - repas Dîner, ajout, puis redirection vers le Journal sur Dîner ;
  - Dashboard mis à jour (1 119 + 297 = 1 416 kcal).
- Modification d'une entrée (50 → 80 g, 195 → 311 kcal) avec rotation pendant la saisie : valeur conservée.
- Scanner :
  - sélection d'une image via le sélecteur de photos Android ;
  - animation d'analyse ;
  - résultat, ajout au journal (En-cas 95 + 124 = 219 kcal) ;
  - rotation sur le résultat : conservé.
- Statistics : 7 jours, 4/7 objectifs atteints, couleurs correctes (2 133 kcal en rouge, 1 296 kcal en clair), donut à 100 %.
- Profile :
  - poids 68 → 66 : IMC et objectif recalculés en direct (1 700 kcal) ;
  - TimePickerDialog 19:30 ;
  - sauvegarde : alarme quotidienne visible dans `dumpsys alarm` à 19:30, Dashboard passé à 1 700 kcal ;
  - Settings ouvre le profil sur les préférences.
- Options Menu : Reset (AlertDialog, données restaurées) et About.
- Bouton Retour vers le Dashboard. Rotation sur Home, Journal, Add Food, FoodDetail et Scanner sans perte. Données conservées après arrêt forcé de l'app.
- Aucun crash dans `logcat -b crash` pendant toute la session.

**Non testé** : la notification au moment exact du rappel (l'alarme est bien programmée, mais je n'ai pas attendu 19:30), un appareil physique, et Android 7 à 12 (seul l'API 37 a été essayé).

---

## 6. Corrections faites pendant la revue design et les tests

- Scanner : la couleur dominante ignore maintenant l'assiette et le fond neutres. Une photo de légumes verts donnait « yaourt », elle donne maintenant « brocoli ».
- Graphique des calories : étiquettes sur pastille blanche au-dessus de la ligne d'objectif (elles étaient barrées) ; légende « Goal » déplacée en haut ; pistes grises supprimées.
- Dashboard : le badge « Goal 1,730 kcal » (redondant) est remplacé par un état calculé. Le titre « Today » (redondant avec la salutation) est remplacé par le nom de l'app.
- Profil :
  - la barre de poids utilisait une référence arbitraire de 20 kg ; elle mesure maintenant la vraie progression depuis le poids de départ (nouveau champ sauvegardé) ;
  - l'IMC affiché (25,0) et sa catégorie sont maintenant cohérents ;
  - le bouton « Apply » est masqué en mode automatique.
- Journal : l'action « Go to today » est déplacée dans le menu ⋮ (deux icônes calendrier presque identiques).
- Menu Settings : ouvre réellement la section Préférences depuis n'importe quel écran (extra d'Intent).

---

## 7. Limites connues

- **Le scanner IA est une simulation**, annoncée comme telle dans l'app (badge « Demo mode », bandeau explicatif, « Demo match »). Fonctionnement :
  - l'aliment est choisi selon la couleur dominante de la photo, de façon reproductible ;
  - les nutriments viennent de la base de données.
  
  Pour brancher un vrai modèle (TensorFlow Lite, ML Kit…), il suffit d'implémenter l'interface `FoodRecognizer` et de la renvoyer dans `FoodRecognizer.create()`. Rien d'autre ne change.
- Le scanner utilise la galerie, pas la caméra en direct (pas de permission CAMERA, pas de bibliothèque supplémentaire).
- L'orientation EXIF des photos n'est pas corrigée dans l'aperçu.
- Le rappel quotidien est inexact (AlarmManager, économie de batterie) et doit être reprogrammé après un redémarrage du téléphone (pas de BOOT_COMPLETED).
- Interface en anglais (textes centralisés dans `strings.xml`, donc traduisibles via `values-fr/strings.xml`).
- Base de 47 aliments, valeurs moyennes pour 100 g ; pas d'aliments personnalisés.
- Les noms des responsables sont encore des espaces réservés dans les en-têtes de fichiers.

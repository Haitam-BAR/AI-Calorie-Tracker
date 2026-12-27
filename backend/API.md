# Documentation de l'API

Adresse de base : `http://localhost:5080/api` · Format : JSON · Dates : `AAAA-MM-JJ`

## Endpoints

| Méthode | Route | Rôle | Succès |
|---|---|---|---|
| GET | `/foods?search=rice&category=Grains` | Aliments (filtres facultatifs) | 200 |
| GET | `/foods/{id}` | Un aliment | 200 |
| POST | `/profiles` | Créer un profil | 201 |
| GET | `/profiles/{id}` | Lire un profil, son IMC et son objectif | 200 |
| PUT | `/profiles/{id}` | Modifier un profil | 200 |
| GET | `/profiles/{id}/entries?date=2026-12-26` | Journal d'un jour | 200 |
| GET | `/profiles/{id}/entries/{entryId}` | Une ligne du journal | 200 |
| POST | `/profiles/{id}/entries` | Ajouter un aliment | 201 |
| PUT | `/profiles/{id}/entries/{entryId}` | Modifier repas et quantité | 200 |
| DELETE | `/profiles/{id}/entries/{entryId}` | Supprimer une ligne | 204 |
| DELETE | `/profiles/{id}/entries` | Vider le journal | 204 |
| GET | `/profiles/{id}/summary?date=2026-12-26` | Mangé, objectif, reste (date facultative : aujourd'hui) | 200 |
| GET | `/profiles/{id}/statistics?endDate=2026-12-26` | 7 jours, moyenne, objectifs atteints (date facultative) | 200 |

## Données envoyées

**Profil** (POST et PUT, tous les champs sont obligatoires) :

```json
{ "name": "Sara", "age": 22, "isFemale": true, "heightCm": 165, "weightKg": 68,
  "activityLevelId": 2, "goalId": 0, "reminderOn": false, "reminderHour": 12, "reminderMinute": 30 }
```

| Champ | Valeurs |
|---|---|
| `name` | 1 à 100 caractères |
| `age` / `heightCm` / `weightKg` | 13–100 / 100–250 / 30–300 |
| `activityLevelId` | 0 pas actif, 1 légèrement actif, 2 actif, 3 très actif |
| `goalId` | 0 perdre, 1 garder, 2 prendre du poids |

**Ajout au journal** (`mealId` : 0 petit-déjeuner, 1 déjeuner, 2 dîner, 3 snacks ; `grams` : 1 à 2000) :

```json
{ "foodId": 1, "date": "2026-12-26", "mealId": 1, "grams": 200 }
```

**Modification d'une ligne :**

```json
{ "mealId": 2, "grams": 100 }
```

## Exemples de réponses

Profil (extrait) :

```json
{ "id": 1, "name": "Sara", "bmi": 25, "dailyGoal": { "calories": 1730, "protein": 130, "carbs": 195, "fat": 48 } }
```

Ligne du journal :

```json
{ "id": 1, "foodId": 1, "foodName": "Chicken breast (grilled)", "emoji": "🍗", "date": "2026-12-26",
  "mealId": 1, "meal": "Lunch", "grams": 200,
  "nutrition": { "calories": 330, "protein": 62, "carbs": 0, "fat": 7 } }
```

Statistiques (`days` contient toujours 7 jours) :

```json
{ "calorieGoal": 1730, "averageCalories": 1541, "goalsReached": 3,
  "days": [ { "date": "2026-12-20", "calories": 2069, "goalReached": false } ] }
```

## Erreurs

| Code | Signification |
|---|---|
| 400 | Donnée absente ou incorrecte (le détail est dans `errors` ou `detail`) |
| 404 | Profil, aliment ou ligne introuvable |
| 500 | Erreur interne |
| 503 | SQL Server ne répond pas |

## Connecter l'application Android (à faire séparément)

**Adresse du serveur :**
- Émulateur : `http://10.0.2.2:5080/api` (`10.0.2.2` désigne le PC).
- Téléphone en USB : lancer `adb reverse tcp:5080 tcp:5080`, puis utiliser `http://localhost:5080/api`.

**À prévoir côté Android :**
1. Dans le Manifest : la permission `INTERNET`, et `android:usesCleartextTraffic="true"` sur `<application>`,
   car Android bloque le HTTP sans chiffrement par défaut (à réserver au développement).
2. Faire les appels hors du thread principal, sinon Android lève `NetworkOnMainThreadException`.
3. Créer le profil au premier lancement et garder son `id` dans les SharedPreferences.

**Correspondance avec le code existant :**

| Code Java actuel | Endpoint |
|---|---|
| `new UserProfile(context)` | GET `/profiles/{id}` |
| `UserProfile.save()` | PUT `/profiles/{id}` (POST la première fois) |
| `FoodDatabase.getAll()` | GET `/foods` |
| `JournalManager.getEntries(date)` | GET `/profiles/{id}/entries?date=` |
| `JournalManager.getTotals(date)` | GET `/profiles/{id}/summary?date=` |
| `JournalManager.getEntry(id)` | GET `/profiles/{id}/entries/{entryId}` |
| `JournalManager.add(...)` | POST `/profiles/{id}/entries` |
| `JournalManager.update(...)` | PUT `/profiles/{id}/entries/{entryId}` |
| `JournalManager.delete(id)` | DELETE `/profiles/{id}/entries/{entryId}` |
| `JournalManager.reset()` | DELETE `/profiles/{id}/entries` (vide, sans données de démonstration) |
| `StatisticsActivity.showStatistics()` | GET `/profiles/{id}/statistics` |

Les identifiants des aliments, repas, activités et objectifs sont les mêmes que dans l'application.

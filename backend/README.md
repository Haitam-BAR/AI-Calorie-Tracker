# Backend — AI Calorie Tracker

Responsable : Sassi Soundous

API REST en **ASP.NET Core (C#)** avec **Entity Framework Core** et **SQL Server**.
L'application Android s'y connecte avec la classe `ServerSync.java`, mais fonctionne aussi sans serveur.

> **Version de SQL Server.** Le moteur installé sur le PC est SQL Server **2025** Developer. La base est en
> niveau de compatibilité 160, celui de SQL Server 2022, et les scripts n'utilisent rien de propre à 2025.
> SSMS 22 est un numéro de version, pas l'année 2022.

Documentation des endpoints : [API.md](API.md)

## 1. Lancer le backend

**Étape 1 : créer la base (une seule fois).** Dans SSMS :
1. Se connecter : serveur `localhost`, *Authentification Windows*, cocher *Certificat de serveur de confiance*.
2. Ouvrir `sql/01_create_database.sql`, puis **F5**.
3. Ouvrir `sql/02_insert_reference_data.sql`, puis **F5**.

Les deux scripts peuvent être relancés : ils ne suppriment rien.

**Étape 2 : démarrer l'API**, dans PowerShell, depuis le dossier du projet :

```powershell
dotnet run --project backend/CalorieTracker.Api
```

**Étape 3 : tester** sur http://localhost:5080/swagger. `Ctrl + C` arrête l'API.

**Tests automatiques** (l'API doit tourner, dans une autre fenêtre) :

```powershell
powershell -ExecutionPolicy Bypass -File backend/tests/test-api.ps1
```

## 2. Connexion à SQL Server

Dans `CalorieTracker.Api/appsettings.json` :

```
Server=localhost;Database=AICalorieTracker;Trusted_Connection=True;TrustServerCertificate=True;Connect Timeout=5
```

- `Trusted_Connection=True` : on utilise le compte Windows, donc aucun mot de passe dans le code.
- `TrustServerCertificate=True` : accepte le certificat local. Réservé au développement.
- Sur un autre PC avec une instance nommée, remplacer `localhost` par exemple par `localhost\SQLEXPRESS`.

## 3. Organisation du code

| Dossier | Rôle |
|---|---|
| `Models` | Une classe C# par table |
| `Data/AppDbContext.cs` | Lien entre les classes et les tables (Entity Framework) |
| `Dtos` | Données reçues (`Requests`) et renvoyées (`Responses`) en JSON |
| `Services/NutritionCalculator.cs` | Tous les calculs |
| `Controllers` | Les endpoints |
| `Program.cs` | Démarrage, connexion, gestion des erreurs, Swagger |

**Chemin d'une requête :** application → contrôleur → `AppDbContext` → SQL Server → calcul → réponse JSON.

## 4. La base de données

| Table | Contenu | Relations |
|---|---|---|
| `FoodCategories` | 8 catégories | |
| `Meals` | 4 repas (0 à 3) | |
| `ActivityLevels` | 4 niveaux et leur coefficient | |
| `Goals` | 3 objectifs (−500, 0, +300 kcal) | |
| `Foods` | 47 aliments, valeurs pour 100 g | → `FoodCategories` |
| `UserProfiles` | Profil et réglages du rappel | → `ActivityLevels`, `Goals` |
| `FoodEntries` | Journal : aliment, jour, repas, grammes | → `UserProfiles`, `Foods`, `Meals` |

- Un profil a plusieurs lignes de journal. Supprimer un profil supprime son journal (`ON DELETE CASCADE`).
- Les calories, l'objectif et les statistiques **ne sont pas stockés** : ils se calculent, donc les stocker serait redondant.
- Les contraintes `CHECK` reprennent les limites du formulaire (par exemple 1 à 2000 g).

**Vérifier dans SSMS :** *Bases de données* → *AICalorieTracker* → *Tables*. Clic droit sur une table →
*Sélectionner les 1000 premières lignes*. Le script `sql/03_view_data.sql` montre les relations, le journal et les totaux.
Pour un schéma : clic droit sur *Schémas de base de données* → *Nouveau schéma*.

## 5. Ce qui reste dans l'application Android

- **Scanner** : l'analyse des couleurs se fait sur le téléphone. L'aliment trouvé s'ajoute avec `POST /entries`.
- **Alarme du rappel** : c'est Android qui la déclenche. Le backend enregistre seulement les réglages.
- **Données de démonstration** : l'application les crée au premier lancement et avec « Reset », puis les envoie comme
  les autres. Les scripts SQL n'en contiennent pas.
- **Comptes** : l'application n'a ni inscription ni connexion, le backend non plus.

## 6. Limites

- Sans connexion par mot de passe, toute personne qui atteint l'API et connaît un id peut lire ce profil.
  L'API n'écoute donc que sur le PC (`localhost`). À ne pas publier sur Internet en l'état.
- L'application envoie tout le journal à chaque changement : simple et sûr, mais peu adapté à des années de données.

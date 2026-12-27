-- Responsable : Sassi Soundous
/*
  AI Calorie Tracker - Étape 1 : création de la base et des tables.
  Peut être relancé sans danger : rien n'est supprimé, seul ce qui manque est créé.
*/
IF DB_ID(N'AICalorieTracker') IS NULL
    CREATE DATABASE AICalorieTracker;
GO

-- 160 = niveau de compatibilité de SQL Server 2022
ALTER DATABASE AICalorieTracker SET COMPATIBILITY_LEVEL = 160;
GO

USE AICalorieTracker;
GO

-- ===== Tables de référence (listes fixes de l'application) =====

IF OBJECT_ID(N'dbo.FoodCategories') IS NULL
CREATE TABLE dbo.FoodCategories
(
    Id   INT          NOT NULL CONSTRAINT PK_FoodCategories PRIMARY KEY,
    Name NVARCHAR(50) NOT NULL CONSTRAINT UQ_FoodCategories_Name UNIQUE
);

IF OBJECT_ID(N'dbo.Meals') IS NULL
CREATE TABLE dbo.Meals
(
    Id   INT          NOT NULL CONSTRAINT PK_Meals PRIMARY KEY,      -- 0 à 3, comme dans l'application
    Name NVARCHAR(50) NOT NULL CONSTRAINT UQ_Meals_Name UNIQUE
);

IF OBJECT_ID(N'dbo.ActivityLevels') IS NULL
CREATE TABLE dbo.ActivityLevels
(
    Id     INT           NOT NULL CONSTRAINT PK_ActivityLevels PRIMARY KEY,
    Name   NVARCHAR(50)  NOT NULL CONSTRAINT UQ_ActivityLevels_Name UNIQUE,
    Factor DECIMAL(4, 3) NOT NULL                                    -- multiplie les calories de base
);

IF OBJECT_ID(N'dbo.Goals') IS NULL
CREATE TABLE dbo.Goals
(
    Id               INT          NOT NULL CONSTRAINT PK_Goals PRIMARY KEY,
    Name             NVARCHAR(50) NOT NULL CONSTRAINT UQ_Goals_Name UNIQUE,
    CalorieAdjustment INT         NOT NULL                           -- -500, 0 ou +300 kcal
);

-- Valeurs nutritionnelles pour 100 g
IF OBJECT_ID(N'dbo.Foods') IS NULL
CREATE TABLE dbo.Foods
(
    Id           INT           NOT NULL CONSTRAINT PK_Foods PRIMARY KEY,   -- même id que dans l'application
    Name         NVARCHAR(100) NOT NULL CONSTRAINT UQ_Foods_Name UNIQUE,
    Emoji        NVARCHAR(10)  NOT NULL,
    CategoryId   INT           NOT NULL CONSTRAINT FK_Foods_FoodCategories REFERENCES dbo.FoodCategories (Id),
    Calories     DECIMAL(6, 2) NOT NULL,
    Protein      DECIMAL(6, 2) NOT NULL,
    Carbs        DECIMAL(6, 2) NOT NULL,
    Fat          DECIMAL(6, 2) NOT NULL,
    ServingGrams INT           NOT NULL,
    CONSTRAINT CK_Foods_Values CHECK (Calories >= 0 AND Protein >= 0 AND Carbs >= 0 AND Fat >= 0 AND ServingGrams > 0)
);

-- ===== Tables des données de l'utilisateur =====

IF OBJECT_ID(N'dbo.UserProfiles') IS NULL
CREATE TABLE dbo.UserProfiles
(
    Id              INT IDENTITY(1, 1) NOT NULL CONSTRAINT PK_UserProfiles PRIMARY KEY,
    Name            NVARCHAR(100) NOT NULL,
    Age             INT           NOT NULL,
    IsFemale        BIT           NOT NULL,
    HeightCm        INT           NOT NULL,
    WeightKg        INT           NOT NULL,
    ActivityLevelId INT           NOT NULL CONSTRAINT FK_UserProfiles_ActivityLevels REFERENCES dbo.ActivityLevels (Id),
    GoalId          INT           NOT NULL CONSTRAINT FK_UserProfiles_Goals REFERENCES dbo.Goals (Id),
    ReminderOn      BIT           NOT NULL,
    ReminderTime    TIME(0)       NOT NULL,
    -- Mêmes limites que le formulaire de l'application
    CONSTRAINT CK_UserProfiles_Name   CHECK (LEN(Name) > 0),
    CONSTRAINT CK_UserProfiles_Age    CHECK (Age BETWEEN 13 AND 100),
    CONSTRAINT CK_UserProfiles_Height CHECK (HeightCm BETWEEN 100 AND 250),
    CONSTRAINT CK_UserProfiles_Weight CHECK (WeightKg BETWEEN 30 AND 300)
);

IF OBJECT_ID(N'dbo.FoodEntries') IS NULL
CREATE TABLE dbo.FoodEntries
(
    Id        INT IDENTITY(1, 1) NOT NULL CONSTRAINT PK_FoodEntries PRIMARY KEY,
    ProfileId INT  NOT NULL CONSTRAINT FK_FoodEntries_UserProfiles REFERENCES dbo.UserProfiles (Id) ON DELETE CASCADE,
    FoodId    INT  NOT NULL CONSTRAINT FK_FoodEntries_Foods REFERENCES dbo.Foods (Id),
    MealId    INT  NOT NULL CONSTRAINT FK_FoodEntries_Meals REFERENCES dbo.Meals (Id),
    EntryDate DATE NOT NULL,
    Grams     INT  NOT NULL CONSTRAINT CK_FoodEntries_Grams CHECK (Grams BETWEEN 1 AND 2000)
);

-- Le journal est toujours lu par profil et par jour
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'IX_FoodEntries_Profile_Date')
    CREATE INDEX IX_FoodEntries_Profile_Date ON dbo.FoodEntries (ProfileId, EntryDate);
GO

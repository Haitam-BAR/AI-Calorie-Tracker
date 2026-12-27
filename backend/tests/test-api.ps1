# Responsable : Sassi Soundous
# Teste l'API et vérifie dans SQL Server que les données sont vraiment enregistrées.
# L'API doit être démarrée. Le profil de test est supprimé à la fin.
param([string]$Api = "http://localhost:5080/api", [string]$SqlServer = "localhost")

$script:failed = 0
$script:passed = 0

function Test-Equal($name, $expected, $actual) {
    if ("$expected" -eq "$actual") { $script:passed++; Write-Host "OK     $name" -ForegroundColor Green }
    else { $script:failed++; Write-Host "ECHEC  $name : attendu '$expected', obtenu '$actual'" -ForegroundColor Red }
}

# Envoie une requête et renvoie le code HTTP et le JSON reçu
function Send-Request($method, $path, $body) {
    $options = @{ Method = $method; Uri = "$Api$path"; UseBasicParsing = $true }
    if ($null -ne $body) {
        if ($body -isnot [string]) { $body = $body | ConvertTo-Json }
        $options.Body = [Text.Encoding]::UTF8.GetBytes($body)
        $options.ContentType = "application/json"
    }
    try {
        $response = Invoke-WebRequest @options
        $json = $null
        if ($response.RawContentStream.Length -gt 0) {
            $json = [Text.Encoding]::UTF8.GetString($response.RawContentStream.ToArray()) | ConvertFrom-Json
        }
        return @{ Status = [int]$response.StatusCode; Json = $json }
    } catch [Net.WebException] {
        if ($null -eq $_.Exception.Response) { throw "L'API ne répond pas sur $Api" }
        return @{ Status = [int]$_.Exception.Response.StatusCode; Json = $null }
    }
}

# Lit une valeur directement dans SQL Server, sans passer par l'API
function Read-Sql($query) {
    return (sqlcmd -S $SqlServer -E -C -d AICalorieTracker -b -h -1 -W -Q "SET NOCOUNT ON; $query" | Out-String).Trim()
}

$profileData = @{ name = "Test API"; age = 22; isFemale = $true; heightCm = 165; weightKg = 68; activityLevelId = 2
                  goalId = 0; reminderOn = $true; reminderHour = 12; reminderMinute = 30 }
$id = 0
try {
    Write-Host "`n--- Aliments"
    Test-Equal "47 aliments" 47 (Send-Request GET "/foods").Json.Count
    Test-Equal "recherche rice" 2 (Send-Request GET "/foods?search=rice").Json.Count
    Test-Equal "categorie Dairy" 4 (Send-Request GET "/foods?category=Dairy").Json.Count
    Test-Equal "aliment 1" "Chicken breast (grilled)" (Send-Request GET "/foods/1").Json.name
    Test-Equal "emoji de la pomme" ([char]::ConvertFromUtf32(0x1F34E)) (Send-Request GET "/foods/19").Json.emoji
    Test-Equal "aliment inconnu : 404" 404 (Send-Request GET "/foods/999").Status

    Write-Host "`n--- Profil"
    $r = Send-Request POST "/profiles" $profileData
    $id = $r.Json.id
    Test-Equal "creation : 201" 201 $r.Status
    Test-Equal "objectif calcule" 1730 $r.Json.dailyGoal.calories
    Test-Equal "macros calculees" "130 195 48" "$($r.Json.dailyGoal.protein) $($r.Json.dailyGoal.carbs) $($r.Json.dailyGoal.fat)"
    Test-Equal "IMC" 25 $r.Json.bmi
    Test-Equal "profil present dans SQL" "Test API 68 12:30:00" (Read-Sql "SELECT CONCAT(Name,' ',WeightKg,' ',ReminderTime) FROM UserProfiles WHERE Id=$id")
    $profileData.weightKg = 70
    Test-Equal "modification : nouvel objectif" 1760 (Send-Request PUT "/profiles/$id" $profileData).Json.dailyGoal.calories
    Test-Equal "poids modifie dans SQL" 70 (Read-Sql "SELECT WeightKg FROM UserProfiles WHERE Id=$id")
    Test-Equal "relecture du profil" 70 (Send-Request GET "/profiles/$id").Json.weightKg
    Test-Equal "profil inconnu : 404" 404 (Send-Request GET "/profiles/999999").Status
    $profileData.age = 5
    Test-Equal "age 5 : 400" 400 (Send-Request POST "/profiles" $profileData).Status
    $profileData.age = 22; $profileData.name = "   "
    Test-Equal "nom vide : 400" 400 (Send-Request PUT "/profiles/$id" $profileData).Status

    Write-Host "`n--- Journal"
    $day = "/profiles/$id/entries?date=2026-12-26"
    $r = Send-Request POST "/profiles/$id/entries" @{ foodId = 1; date = "2026-12-26"; mealId = 1; grams = 200 }
    $entry = $r.Json.id
    Test-Equal "ajout : 201" 201 $r.Status
    Test-Equal "200 g de poulet" 330 $r.Json.nutrition.calories
    Test-Equal "ajout present dans SQL" "1 2026-12-26 1 200" (Read-Sql "SELECT CONCAT(FoodId,' ',EntryDate,' ',MealId,' ',Grams) FROM FoodEntries WHERE Id=$entry")
    $r = Send-Request POST "/profiles/$id/entries" @{ foodId = 11; date = "2026-12-26"; mealId = 0; grams = 48 }
    Test-Equal "petit-dejeuner (repas 0)" "Breakfast" $r.Json.meal
    $list = (Send-Request GET $day).Json
    Test-Equal "2 lignes, rangees par repas" "Breakfast Lunch" "$($list.meal)"
    Test-Equal "autre jour vide" 0 (Send-Request GET "/profiles/$id/entries?date=2026-12-25").Json.Count
    $r = Send-Request PUT "/profiles/$id/entries/$entry" @{ mealId = 2; grams = 100 }
    Test-Equal "modification" "Dinner 165" "$($r.Json.meal) $($r.Json.nutrition.calories)"
    Test-Equal "modification dans SQL" "2 100" (Read-Sql "SELECT CONCAT(MealId,' ',Grams) FROM FoodEntries WHERE Id=$entry")
    Test-Equal "0 g : 400" 400 (Send-Request PUT "/profiles/$id/entries/$entry" @{ mealId = 2; grams = 0 }).Status
    Test-Equal "2001 g : 400" 400 (Send-Request POST "/profiles/$id/entries" @{ foodId = 1; date = "2026-12-26"; mealId = 1; grams = 2001 }).Status
    Test-Equal "repas 9 : 400" 400 (Send-Request POST "/profiles/$id/entries" @{ foodId = 1; date = "2026-12-26"; mealId = 9; grams = 10 }).Status
    Test-Equal "aliment 999 : 400" 400 (Send-Request POST "/profiles/$id/entries" @{ foodId = 999; date = "2026-12-26"; mealId = 1; grams = 10 }).Status
    Test-Equal "champ manquant : 400" 400 (Send-Request POST "/profiles/$id/entries" @{ foodId = 1; date = "2026-12-26"; grams = 10 }).Status
    Test-Equal "date invalide : 400" 400 (Send-Request GET "/profiles/$id/entries?date=26-12-2026x").Status
    Test-Equal "sans date : tout le journal" 2 (Send-Request GET "/profiles/$id/entries").Json.Count
    Test-Equal "JSON invalide : 400" 400 (Send-Request POST "/profiles/$id/entries" "{ pas du json").Status
    Test-Equal "profil inconnu : 404" 404 (Send-Request POST "/profiles/999999/entries" @{ foodId = 1; date = "2026-12-26"; mealId = 1; grams = 10 }).Status
    Test-Equal "ligne d'un autre profil : 404" 404 (Send-Request DELETE "/profiles/999999/entries/$entry").Status

    Write-Host "`n--- Resume et statistiques"
    $r = (Send-Request GET "/profiles/$id/summary?date=2026-12-26").Json
    Test-Equal "mange + reste = objectif" "352 1408 1760" "$($r.eaten.calories) $($r.caloriesLeft) $($r.goal.calories)"
    Send-Request POST "/profiles/$id/entries" @{ foodId = 1; date = "2026-12-24"; mealId = 1; grams = 1000 } | Out-Null
    $r = (Send-Request GET "/profiles/$id/statistics?endDate=2026-12-26").Json
    Test-Equal "7 jours" "7 2026-12-20 2026-12-26" "$($r.days.Count) $($r.days[0].date) $($r.days[6].date)"
    Test-Equal "moyenne (1650 + 352) / 2" 1001 $r.averageCalories
    Test-Equal "1 objectif atteint" 1 $r.goalsReached

    Write-Host "`n--- Synchronisation"
    $sync = '[{"foodId":1,"date":"2026-12-25","mealId":0,"grams":100},{"foodId":2,"date":"2026-12-26","mealId":3,"grams":50}]'
    Test-Equal "remplacer le journal : 204" 204 (Send-Request PUT "/profiles/$id/entries" $sync).Status
    Test-Equal "journal remplace dans SQL" "2 150" (Read-Sql "SELECT CONCAT(COUNT(*),' ',SUM(Grams)) FROM FoodEntries WHERE ProfileId=$id")
    Test-Equal "aliment inconnu : 400" 400 (Send-Request PUT "/profiles/$id/entries" $sync.Replace('"foodId":2','"foodId":999')).Status
    Test-Equal "0 g dans la liste : 400" 400 (Send-Request PUT "/profiles/$id/entries" $sync.Replace('"grams":50','"grams":0')).Status
    Test-Equal "profil inconnu : 404" 404 (Send-Request PUT "/profiles/999999/entries" $sync).Status
    Test-Equal "ancien journal garde apres erreur" 2 (Read-Sql "SELECT COUNT(*) FROM FoodEntries WHERE ProfileId=$id")
    $entry = (Send-Request GET "/profiles/$id/entries?date=2026-12-25").Json[0].id

    Write-Host "`n--- Suppression"
    Test-Equal "suppression : 204" 204 (Send-Request DELETE "/profiles/$id/entries/$entry").Status
    Test-Equal "ligne absente de SQL" 0 (Read-Sql "SELECT COUNT(*) FROM FoodEntries WHERE Id=$entry")
    Test-Equal "deja supprimee : 404" 404 (Send-Request DELETE "/profiles/$id/entries/$entry").Status
    Test-Equal "vider le journal : 204" 204 (Send-Request DELETE "/profiles/$id/entries").Status
    Test-Equal "journal vide dans SQL" 0 (Read-Sql "SELECT COUNT(*) FROM FoodEntries WHERE ProfileId=$id")
}
finally {
    if ($id -gt 0) { Read-Sql "DELETE FROM UserProfiles WHERE Id=$id" | Out-Null }
}

Write-Host "`n$($script:passed) tests reussis, $($script:failed) echecs"
exit $script:failed

# Lot T11-APP (correcteur) : rapport

Branche `eq/lot-t11-app`. Base : 25e225df. Chaque défaut : un commit « rouge » (test ciblé qui échoue) puis un « vert ».

## Faits (6, « tenté » jusqu'au constat d'un testeur)

| Défaut | Phrase d'acceptation | Rouge → vert | Test |
|---|---|---|---|
| G4 | Une partie ajoutée se place avant la Fin et s'entend. | 7ae60463 → 4b490308 | `T11AppPartBeforeEndingTest` |
| G5 | Le texte sous FLAC dit la même chose que la puce choisie. | e66e270c → e1155b64 | `T11AppFlacLimiterTextTest` |
| Ba (format) | Après « Más archivos », le format choisi reste choisi. | 4605febf → 6e46bd0c | `T11AppShareKeepsMixFormatTest` |
| Ba (FLAC 100 %) | L'export FLAC va jusqu'à 100 % et se termine. | 4a3b454c → 56bb4eba | `T11AppFlacStemsProgressTest` |
| G2c | La ligne −/+ d'une partie n'abaisse pas les boutons « + partie » sous le doigt. | 181a130f → e08196a9 | `T11AppTallPartKeepsButtonsTest` |
| G2d | L'aide jaune au-dessus de la courbe ne disparaît pas au premier trait. | a37826dc → 4cd6bf5c | `T11AppFreshNoteStaysTest` |

Notes :
- Ba FLAC : l'export se terminait déjà ; la barre restait figée pendant l'emballage des pistes séparées (le siège a cru à un blocage). La barre avance maintenant pendant l'emballage.
- G2c : seulement quand le titre d'une partie est long (le −/+ passe sur une 2e ligne) ; après l'ajout, l'écran ne défile plus que si la nouvelle partie est hors de vue.
- G2d : la courbe allumée se retrouvait par égalité de la courbe entière ; le premier trait la changeait, la note et le cadre tombaient et tout remontait. Elle se retrouve maintenant par sa cible.

## Bloqués (2) : correctif hors de la liste de fichiers

### G3 « Build-up davor » : « Après Erledigt, une partie Build-up de 4 mesures existe avant B. »
Aujourd'hui, une montée ajoute une **courbe** sur les mesures avant la partie, pas une partie. C'est voulu et figé par l'oracle du banc et des tests hors liste : `Scenarios.kt` `montee()` (l.1702-1726), `partie_montee` (l.2095), `p2_montee_confirme` (l.2174), `ScenariosTest` l.197, `PartIntentsTest.aBuildUpRisesOverTheBarsBeforeThePart`, `SongLanesFollowPartsTest` l.106.
Correctif proposé : `buildUpPartBefore` dans `PartIntents.kt` insère une partie « Montée » de `bars` mesures avant l'index (copie de la partie d'avant, sans kick), puis `buildUpBefore(index + 1)` ; `PartSheet` l'appelle ; réécrire `montee()` et les tests cités. Décision de produit à trancher par le chef (le texte de la fiche « Montée » dit aujourd'hui une courbe).

### G6 (siège Bb) : deux moitiés
1. « Enregistrer ma mélodie change la piste Mélodie existante » : la piste « Ma mélodie » à part est un choix voulu (audit final 01 M3 : jamais par-dessus le riff de l'assistant), figé par `nav/SimpleMelodyTest` l.61, `Tour5BloquantsTest` l.288, `SimpleModeAuditTest` l.90 et `project-model` `SimpleMelodyTest`. Correctif proposé : `simpleMelodyTrack` vise la piste Lead/Mélodie existante, et ces tests sont réécrits.
2. « Chaque piste (dont Acid 303) est dans MES PISTES et le Mix » : la puce Acid 303 du Clavier vient de `A/ui/AppSpaces.kt` l.135 (`acidChip = !tutoWithoutAcid()`, fichier hors liste), alors que MES PISTES et le Mix filtrent par `acidPlays(p)` dans `AppRoot.kt` (l.4933, l.4287, interdit). Correctif proposé : `acidChip = !tutoWithoutAcid() && acidPlays(project)` (ou montrer Acid 303 partout dès qu'il est au Clavier).

## Vérifications
- Tests ciblés T11App* verts ; voisins verts : Tour9AddKeepsPlaceTest, Tour8NewPartShownTest, SpacesTest, Tour9PartsListScrollsTest, CurvesFindTest, Automation*, HiddenDefectsGuardTest, T9S3CurveAbovePanelTest, Tour6WordsOnScreenTest, Tour9AutomationFinishTest, Tour9CurveDrawTest, WhatPlaysTest.
- `:project-model:test` vert ; `scripts/host-tests.sh` ALL PASSED ; `scripts/bench/selftest.sh` vert (382 verts, 0 rouge, 166 sautés).
- Captures : seule `mixer_export` change parmi les écrans touchés (G5 : puce « Sans limiteur » grisée en FLAC, avec sa ligne) ; référence mise à jour. La vérification locale signale aussi 85 autres captures (étagères de la bibliothèque, etc.) sur des écrans que ce lot ne touche pas : non modifiées, la CI tranche.
- Relecture neuve (sous-agent) : rien de grave. Point 1 (format choisi dans le partage écrasé à la réouverture) non reproduit : le Mix suit déjà la mémoire du partage (`RhythmViewModel` l.10876) ; garde-fou `aFormatPickedInTheSheetSurvivesReopening` ajouté. Notes mineures : note « Nouvelle courbe » allumée jusqu'au prochain choix (voulu) ; « Fin » reconnue par son nom.

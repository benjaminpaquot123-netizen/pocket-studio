# BENTEST-V18 : BenStudio Test v18

Source : « Tout tester » de Benjamin sur v16/v17 (82 tests sur 240, Xiaomi, Android 17, 2026-12-04).
Branche `eq/bentest-v18`, base 4e24a16e. Rouge : 6dcf2c3c.

| Défaut | Fait | Preuve |
|---|---|---|
| W1 : un contrôle v15_fix_/v16_fix_/t10_fix_ joue toujours son vrai scénario | `Retest.avecScenarios` ne crée une doublure que pour un contrôle absent de la liste ; `choisir` garde la première étape d'un nom | `V18BenTestTest.aFixControlAlwaysPlaysItsRealScenario`, `standInsComeOnlyForControlsNotInTheList` |
| W2 : la pastille de retours ne cause plus « touché sous une autre fenêtre » | Avant chaque test, `Robot` coupe le mode retours et ferme son menu (rétabli en fin de passage) | `V18BenTestTest.eachTestIsPrecededByTheRobotsCleanUpAfterAFailure` (le crochet `avant` est appelé avant chaque test) |
| W3 : après une marque manquante, retour à un écran connu, pas de cascade | `Passage` appelle `avant(étape, précédent raté)` ; `Remise` rouvre le studio, ferme l'assistant, « retour », puis le studio Pro | `eachTestIsPrecededByTheRobotsCleanUpAfterAFailure`, `aCrashIsFollowedByTheCleanUp` |
| W4 : un plantage note sa raison (carnet et rapport.md) | `Passage.recover` remplit un PLANTAGE vide avec `ApplicationExitInfo` (`Reprise.raisonSortie`) ou « appli tuée sans raison lue » | `aCrashAlwaysNotesItsReason`, `androidsExitReasonsReadInFrench` |
| W5 : reprise : réussi non rejoué, raté robot rejoué une fois, vrai raté compté, accueil « N déjà faits, M à rejouer » | `Reprise.aRejouer` + note `REJOUEE_ROBOT` ; `Passage.remaining`, `Progression.Point.aRejouer/accueil`, libellé `bentest_joues` | `theRobotsOwnFailuresArePlayedAgainOnce`, `aMissingMarkAfterAPassIsARealFailure`, `theHomeSaysHowManyAreDone` |
| W6 : versionCode benTest 18, changelog 5 lignes, réplique neuve | `app/build.gradle.kts`, `changelog.txt` (Arthur, Livre VI) | `versionAndChangelog` |

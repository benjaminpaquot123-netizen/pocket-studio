# REP-RESTES-C : les petits restes des lots Morceau, Aide, Mots et Prises

Rôle : CORRECTEUR. Branche `eq/rep-restes-c`, partie de `eq/paquet-46`, puis fusion de `eq/rep-aide` (relais). Aucun grave. Durée prévue 45 min.
Règles : `CLAUDE.md`, puis `docs/audits/ultra/EN-COURS.md`. Préfixes : A/ = `app/src/main/java/com/pocketstudio/app/`, PM/ et TM/ = `project-model/src/{main,test}/kotlin/com/pocketstudio/model/`, I/ = `project-model/src/main/resources/i18n/`.

## Défauts, dans l'ordre (vert d'emblée = « déjà fait », avec le test en preuve)
1. **REMISE-PRISE** (gêne, banc) La remise à zéro du robot ferme la feuille de prise du Pad Live par son propre bouton, sans rien garder ni bloquer la recette suivante. Où : `app/src/benTest/java/com/pocketstudio/bentest/Remise.kt:138`, `padlive_take_sheet` vaut `emptyList()` ; mettre `listOf("padlive_take_drop")` (vérifier que l'étiquette existe dans l'appli, sur `eq/rep-t17-prises` aussi).
2. **APERCU-TICS** (gêne) Dans la frise du morceau, l'aperçu des notes d'une partie montre chaque note à sa vraie place, du début à la fin. Où : PM/SongTimeline.kt, `notesPreview` prend les tics pour des pas. Regarder d'abord le contournement de REP-MORCEAU dans `Scenes.kt` (interdit ici) : corriger la source ne doit pas compter deux fois la conversion ; sinon « bloqué » pour ce point.
3. **PARTIE-CONTRASTE** (détail) « ×2 » et « OK » de la feuille d'une partie se lisent nettement (4,5 pour 1 au moins, thème clair et sombre). Où : A/session/PartSheet.kt. Mesurer avant de changer.
4. **REGLAGE-MOT** (détail) Le bouton de l'automation dit la même chose que le Guide : « Ouvrir l'écran du réglage ». Où : A/mixer/AutomationCard.kt:566 (« Voir le réglage »). Seulement si le Guide de `eq/rep-aide` parle bien de ce bouton-là et si le texte tient à 360 dp et à 200 % ; sinon le dire et laisser.
5. **CHIMBAL** (détail) En portugais du Brésil, le charleston porte un seul nom partout, celui choisi par REP-T17-MOTS dans `model.json` (`eq/rep-t17-mots`, T17-120). Où : I/pt-BR/{padlive,restes,audit1z56,tuto}.json, « chimbal ».
6. **TECHNO-ZH** (détail) En chinois, chaque style techno porte un seul nom, celui choisi par REP-T17-MOTS (T17-149). Où : I/zh-CN/{guide,tuto_techno}.json, « 工业 techno » et « 复古 techno ». `model.json` est tenu par REP-MOTS : le citer dans le « fini ».
7. **MOTS-MORTS** (détail) `FrenchWords.kt` ne garde aucune entrée morte. Où : PM/i18n/FrenchWords.kt, l. 34, 37, 38 (à revérifier par recherche) ; TM/i18n/L34WordsTest.kt, l. 91 à 95, vérifie encore les vieux mots : ce test change avec eux.

## Fichiers permis
Ceux cités ci-dessus, et I/*/rep_restes.json ou un autre json de lot fini seulement si le défaut 4 veut une phrase neuve (réutiliser d'abord la clé existante).
Neufs : tests `RepRestesC*Test.kt` ; `docs/decisions/rep-restes-c.md` ; `docs/audits/ultra/rep-restes-c-rapport.md` et `docs/audits/ultra/rep-restes-c-relecture.md`.
## Interdits
Tout autre fichier, d'abord `RhythmViewModel.kt`, `AppRoot.kt`, `Scenes.kt`, `I18n.kt`, `scripts/`. Pas de PR, rien sur l'intégration ni `main`, `git add` par chemin, aucun audio ni chanson, aucun test sauté, aucune capture commitée.

## Travail et tests de fin
Commit « rouge: <sujet> », puis « vert: <même sujet> ». État « tenté ». Clé devenue orpheline dans un json d'un autre lot : ne pas la retirer, la citer dans le « fini ».
Fin : tests ciblés (`RepRestesC*`, L34WordsTest, ceux de SongTimeline, PartSheet, AutomationCard et Remise), `:project-model:test` en entier, la compilation du goût benTest, `scripts/bench/garde-transverse.sh` en entier, `scripts/bench/selftest.sh`, puis relecture neuve et `scripts/bench/pre-vol.sh rep restes-c`.

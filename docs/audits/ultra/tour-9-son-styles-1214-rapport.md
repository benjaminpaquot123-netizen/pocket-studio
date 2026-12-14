# Tour 9 : lot « son-styles-1214 » (rapport)

Base : `ccr-80af1a1b-mn0wec`. Branche : `eq/son-styles-1214`. Fiche D de `docs/audits/ultra/TRI-RETOURS-1214.md`. Tout est « tenté » (pas encore constaté par un testeur neuf).

fichiers: project-model/src/main/kotlin/com/pocketstudio/model/StyleRecipes.kt, project-model/src/test/kotlin/com/pocketstudio/model/StyleRecipesListenTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/BodyHeardTest.kt, scripts/packs/recipes/bass.json, scripts/packs/recipes/techno.json

À signaler au chef : `StyleRecipes.kt` est généré (`scripts/packs/recipes_to_kotlin.py`) depuis `scripts/packs/recipes/*.json` ; changer la recette sans changer le JSON serait effacé à la prochaine génération. J'ai donc changé `bass.json` et `techno.json` (hors liste stricte de la fiche, même contenu que `StyleRecipes.kt`). `BodyHeardTest.kt` : un test ancien remplacé (voir D4).

## Défauts

- D1 (pop, kick « bizarre ») : la basse 808 démarrait sur les pas du kick et couvrait chaque frappe. La ligne de basse ne démarre plus jamais sur un pas du kick (refrain et build) ; elle garde son PUMP d'origine (replié dans le bus musique, qui la baisse sous le kick). Le son du kick n'est pas retouché (kicks validés par Benjamin). Le son pack 808 reste joué par pop (exigé par SonReelTest, porté par app/build.gradle.kts, interdit). Un `mix.pump = ["808"]` ajouté au vert fc254a56 ne visait que la ligne 808 de la batterie, que pop ne joue pas : réglage sans effet relevé par la relecture, retiré (le test vérifie qu'il n'y est pas et que le PUMP de la basse reste) ; l'audio n'en change pas. Rouge 27d07d67, vert fc254a56 puis le commit « vert: pop drops the dead 808 pump ».
- D2 (pop, mélodie ringarde) : le motif descendant de comptine est remplacé par un crochet syncopé à notes répétées (`..5.5..6-..5.3--..5.5..6-..5.2--`) ; reste conforme à MelodyRulesTest (motif dreamy) et PopListenTest. Rouge 27d07d67, vert fc254a56.
- D3 (acid techno, 303 inaudible) : niveau de la 303 0,85 (était plus bas), cutoff 0,48, mouvement « groove » du cutoff qui part de 0,48. Rouge 27d07d67, vert fc254a56 puis 7e7eebc3.
- D4 (DnB, salade de percussions) : percussion réduite à 3 frappes par 2 mesures, break à db = −20. Phrase d'acceptation qui change un comportement : remplace l'ancien test `BodyHeardTest` qui exigeait `loop.db == null` pour dnb (dnb rejoint l'exception jungle / liquid_dnb). Rouge 27d07d67, vert fc254a56.

## Mesures (scripts/live-bench.sh puis ps_live, niveaux moyens par canal, 0-40 / 40-80 / 80-120 s)

- mesure avant: acid batterie −11,1/−11,8/−11,5 dB, 303 −17,4/−16,9/−16,0 (303 à −5,1 dB de la batterie) ; dnb batterie −16,3/−16,8/−18,1, break −14,2/−14,1 (après 45 s) ; pop batterie −16,7/−15,2/−16,9, 808 −10,7/−9,6/−10,7.
- mesure après: acid batterie −13,5/−14,2/−13,5, 303 −16,5/−16,0/−15,2 (303 à −1,8 dB de la batterie) ; dnb batterie −15,7/−16,2/−17,5, break −25,9/−25,9 ; pop batterie −17,0/−15,4/−17,2, 808 −10,7/−9,7/−10,6 (niveau moyen inchangé : le gain attendu est le punch du kick, pas le niveau).
- live-bench : 3 styles, 0 alerte (fondu, silence, saut).
- Mesure du punch du kick pop (`scripts/son/kick_punch.sh`) : pas faite, l'outil demande des commandes enregistrées (`--no-record` → « no .pscmd recorded ») ; non bloquant, l'écoute avant-après en tient lieu.
- Audio avant-après (40 s avant, 1 s, 40 s après), pages Artifact privées : pop https://claude.ai/artifact/HZwxRDEeDAtYqEvBVehKrw ; acid techno https://claude.ai/artifact/S9BpBi8376WdshYFpXbLHA ; dnb https://claude.ai/artifact/Da6h3v75FUGtbnYSaL32pu (la page acid est celle du niveau 0,85).

## Vérifications

- `./gradlew :project-model:test` entier : vert (après 7e7eebc3).
- `./scripts/host-tests.sh` : ALL PASSED (0 failures).
- garde-transverse : non lancée, aucun texte touché (les tips des recettes sont gardés mot pour mot ; un texte neuf exigerait les catalogues i18n).

tests: *StyleRecipesListenTest *BodyHeardTest *MelodyRulesTest *PopListenTest *SonReelTest *OneTouchStyleTest

## Chemins

chemin: Projets > un style en un geste (la chanson se construit avec la recette du style) | test: OneTouchStyleTest#aModeChosenOnceOneTouchMakesTheSong

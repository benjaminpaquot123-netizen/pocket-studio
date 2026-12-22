# REP-ROUGES-APPROOT : les tests rouges écrits d'avance pour la chaîne d'`AppRoot.kt`

Rôle : LECTEUR-TRIEUR, tests seulement (essai du tri « rouge d'abord », `docs/REGLES-CHEF.md`, la seule ligne « Tri « rouge d'abord » (V6) »). Base : intégration du moment.
Règles : `CLAUDE.md`, `docs/audits/ultra/EN-COURS.md` ; raison : `docs/audits/ultra/METHODE-RAPIDE.md` (R3) et `docs/audits/ultra/PLAN-ACTION-RAPIDE.md`.

## Pourquoi
La chaîne APPROOT, T17-RETOUR, T17-ANNULER, T17-FEUILLES est la plus longue du plan (171, 138, 138 et 108 min d'écriture prévue, à la file sur un même fichier). Leurs tests rouges peuvent s'écrire dès maintenant, pendant que les lots d'avant travaillent.

## Travail
Pour chaque défaut des fiches `docs/lots/REP-APPROOT.md`, `REP-T17-RETOUR.md`, `REP-T17-ANNULER.md` et `REP-T17-FEUILLES.md`, dans cet ordre : le test rouge de sa phrase d'acceptation. Une branche par fiche, chacune partie de l'intégration et qui ne porte que les rouges de son lot : `eq/rep-rouges-approot`, `eq/rep-rouges-t17-retour`, `eq/rep-rouges-t17-annuler`, `eq/rep-rouges-t17-feuilles` (un correcteur ne doit jamais recevoir les rouges d'un autre lot).

## Phrases d'acceptation
1. Des tests seulement, dans des fichiers neufs ; jamais le code de l'appli, jamais un fichier existant.
2. Chaque test tombe pour la raison que dit sa phrase, avec un message d'échec lisible, sur la tête de l'intégration ; un commit « rouge: <lot> <ids> » par fiche, poussé dès qu'il est prêt : le correcteur le reprend tel quel comme son « rouge: ».
3. Un test vert d'emblée sort le défaut en « déjà fait », avec le test en preuve.
4. Le rapport donne, pour chaque défaut : son test, le fichier et les lignes de la faute.
5. Un défaut dont le test ne peut pas s'écrire avant la fin d'un lot d'avant est nommé, sans test inventé.

## Fichiers permis
Des fichiers de test neufs sous `app/src/test/java/com/pocketstudio/app/`, nommés `Rep<Lot>RougesTest.kt` ; son rapport sous `docs/audits/ultra/`. Pas de siège neuf (`scripts/ci/shards.py` n'est pas dans ta liste). Interdits : `app/src/main/**`, tout fichier existant, `scripts/**`. Hors liste = « bloqué ».

## Preuves
Petit Poucet : le rapport s'écrit au fur et à mesure. Chaque test joué seul : rouge attendu, extrait de l'échec dans le rapport ; `:app:compileDebugUnitTestKotlin` vert sur chaque branche. Relecture neuve en dernier, qui vérifie que chaque rouge tombe pour la bonne raison. Ces branches n'entrent dans aucun paquet : chaque correcteur fusionne la sienne à son ouverture. « fini » : les quatre sha, les « déjà fait », les défauts sans test.

Demander au chef, travailler en silence, regrouper ses lectures : comme dans `docs/audits/ultra/GABARIT-FICHES-V3.md`.

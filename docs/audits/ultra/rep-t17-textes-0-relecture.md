# REP-T17-TEXTES-0 : relecture neuve

Relecteur : agent neuf, lecture seule, qui n'a pas écrit le code. Deux passages : dd3e419b (code), puis 1e53fec9 (rapport seul changé depuis).

relu : 1e53fec9

| N° | Gravité | Constat | État |
|---|---|---|---|
| 1 | grave | Brouillon du rapport : la ligne « chemin: » citait `LangTest`, hors de `app/src/test`, refusé par `rapport-zone.py`. | corrigé (`AppTextsTest#everyDataTextHasItsTranslations`, lancé, vert) |
| 2 | moyen | « tests: » sans filtre lisible par le portail. | corrigé (`*AppTextsTest` ajouté) |
| 3 | moyen | Tant que REP-TEXTES-0 n'est pas entré, le pré-vol voit aussi ses fichiers et refuse. | dit dans le rapport ; ordre d'entrée, au chef |
| 4 | mineur | Conseil trompeur sur les clés déjà traduites ailleurs. | corrigé |
| 5 | mineur | Résultats des tests de fin absents du brouillon. | corrigé |

Vérifié sans rien à signaler : 12 zones, noms et ordre de la fiche ; 168 fichiers `{}` (12 × 14) ; aucun nom en double dans `AREAS` ; `LangTest` inchangé ; hors docs, seul `I18n.kt` modifié ; aucun fichier du tuto ; phrase d'acceptation tenue à la lecture du code.

Non vérifié par le relecteur : le compte « 14 classes, 551 tests » de la garde transverse, affiché à l'écran mais absent du journal gardé.

Verdict : 0 bloquant, 0 grave

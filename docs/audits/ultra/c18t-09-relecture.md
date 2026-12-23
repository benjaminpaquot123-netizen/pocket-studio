# Relecture C18T-09
relu : 377e76c25e56dd86d68673b37cd1a7166b9d8952

Relecture du code seulement : aucun test ni Gradle lancé, aucun résultat de test constaté.

## Les 13 phrases
1. C18-remix-02 : tenue. Au-delà de 64 bouts, rien ne change et l'écran le dit.
2. C18-remix-01 : tenue. L'écran dit jusqu'où « Mesures » a coupé et pourquoi (voir défaut 4).
3. C18-remix-109 : tenue. Temps entiers, jamais sur le voisin, sinon refus dit.
4. C18-remix-150 : tenue. Une mesure au moins, départ sur un temps.
5. C18-remix-06 : tenue. Pas de miette, refus dit.
6. C18-remix-07 : tenue pour les bouts et la piste (voir défaut 2 pour le mot du menu).
7. C18-remix-03 : tenue.
8. C18-remix-04 : tenue.
9. C18-remix-107 : tenue.
10. C18-remix-08 : tenue. La marque « boucle » tombe si la durée n'est plus en temps entiers.
11. C18-remix-05 : tenue.
12. C18-remix-64 : tenue.
13. V1-158 : NON tenue. Toucher la courbe coche encore le bout ; écrit comme non pris dans la décision, à trancher par le chef.

## Défauts
Chemins : `remix/` = `app/src/main/java/com/pocketstudio/app/remix/`.
1. gêne, `remix/CutWave.kt:268-271` (`choosePieceAt`) avec `CutModel.kt:393` (`remove`) : V1-158 non tenue. Scénario : toucher les bouts 3, 7 puis 5 pour écouter, puis « Enlever » : les trois partent (avant ce lot, seul le 5). Ils sont montrés cochés et ↶ les rend. La décision le dit.
2. gêne, `remix/CutModel.kt:661` (`undo`) et `CutScreen.kt` (`pick`) : `pick` change le menu avant que `pushUndo` ne le note. Scénario : « Phrases », puis « Attaques » accepté, puis ↶ : les bouts redeviennent ceux de Phrases, le menu dit encore « Attaques ». Existait avant le lot, mais le refus, lui, remet le menu juste.
3. détail, `remix/CutScreen.kt` (`autoCut`, `found.isEmpty()` et `found == null`) : rien n'est changé, mais le menu garde le nouveau mode. Même incohérence avec le refus. Existait avant.
4. détail, `SongCuts.kt` (`replaceIn`) : « Mesures » sur toute une longue chanson s'arrête à 64 bouts et enlève aussi les anciens bouts placés après l'arrêt ; le message ne dit que « Coupé jusqu'à … ». ↶ les rend. Existait avant.
5. détail, `remix/CutScreen.kt` (`autoCut`, `model.mode = model.auto`) : le menu reste actif pendant la recherche. Scénario : choisir « Attaques », puis « Un bout » avant la fin ; si la coupe est refusée, l'écran quitte « Un bout » tout seul. Même garde à ajouter : ne remettre le menu que s'il vaut encore le mode demandé.
6. détail, `C18t09CutToolsTest.kt:300` : le test du refus part de « Phrases » ; il ne couvre ni le départ de « Un bout » ni le cas 5.

## Points regardés, sans défaut
- Retour du menu après un refus, depuis les bouts : juste (`model.auto` = ce qui a fait les bouts présents). Depuis « Un bout », le menu montre les bouts, pas « Un bout » : cohérent avec le message qui demande d'en enlever.
- `takeBack` : efface le message, et n'arrête le son que si la piste change.
- Architecture : pas de nouveau chemin d'annulation. Fichiers : tous dans la liste. Traductions : 14 langues relues, justes, jokers présents.

Verdict : 0 bloquant, 0 grave

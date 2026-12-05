# Lot SON-BOOMBAP : plus de craquement de fond dans le Boom bap

Branche `eq/son-boombap`, base `7a769a336`. « Basse » = le kick (vocabulaire de Benjamin).
Fichiers touchés : `scripts/packs/recipes/hiphop.json` (bloc `boom_bap` seulement),
`StyleRecipes.kt` (régénéré par `recipes_to_kotlin.py`), `BoomBapQuietBackgroundTest.kt`.

Mesures : rendus `ps_live` des enregistrements de l'écoute en direct (`scripts/live-bench.sh`), 90 s.
« Fond » = niveau des 5 % de fenêtres de 20 ms les plus calmes (aigus seuls : seconde différence ;
« plein » = toute la bande). « Punch » = hausse du niveau du mix au coup de kick (coups lus sur la
batterie seule).

## Cause

L'effet « Vieux vinyle » posé sur la boucle de piano (accords) ajoute en continu des craquements
(Craquements 0,4) et un souffle (Âge 0,5). Les accords jouent du début à la fin : le fond s'entend
tout le morceau. Le moteur n'est pas en cause (l'effet fait ce qu'on lui demande) ; c'est la recette.

## Ce qui change

| Défaut | Changement | Phrase d'acceptation |
|---|---|---|
| B1 | « Vieux vinyle » des accords : Craquements 0, Âge 0 (Pleurage 0,4 et Mélange 1 gardés) | du début à la fin, aucun craquement ni souffle de fond ; quand rien ne joue, on n'entend rien |
| B2 | rien (garde-fou) : kick, caisse, preset « warm_vinyl » inchangés | le kick et la caisse claquent toujours ; punch pas plus bas |

## Trois variantes comparées au banc

| Variante | fond accords seuls (plein, dB) | fond mix (aigus, dB) | punch mix (dB) | alertes |
|---|---|---|---|---|
| avant | −56,4 | −48,7 | 9,24 | 0 |
| A : effet retiré | silence (−180) | −59,1 | 9,14 | 0 |
| **B : Craquements et Âge à 0 (gardée)** | **silence (−180)** | **−61,5** | **9,24** | **0** |
| C : Craquements à 0, Âge gardé | −56,4 | −48,7 | 9,24 | 0 |

- B coupe le fond autant que A, garde le léger pleurage (la couleur boom bap) et le punch exact d'avant.
- C montre que le souffle vient de l'« Âge » : ôter les seuls craquements ne suffit pas.
- A perd 0,1 dB de punch (garde-fou B2) : écartée.

## Pas touché (hors fichiers du lot)

- L'astuce de la nappe « avec ses craquements » et quelques textes du guide parlent encore des
  craquements du Boom bap : à revoir par le lot des textes.

## Vérifications

- `BoomBapQuietBackgroundTest` : rouge avant (`afa2243a`, 2 VINYL bruyants par humeur), vert après.
- `./gradlew :project-model:test` vert (dont `StyleRecipesUpToDateTest`).
- Écoute en direct (90 s) : 0 alerte, gain +0,0..+3,6 dB, niveau −18,8..−11,9 dBFS (identique à avant).
- `./scripts/host-tests.sh` : vert (un premier passage rouge sur le banc CPU `m17_worst_case_live_cpu_bench`
  pendant que la machine était chargée par le banc d'écoute ; vert au second passage, moteur non touché).

## Relecture neuve

Sous-agent neuf, sur `7a769a33..fd7c9739` : OK, rien de grave. Vinyle à Craquements 0 et Âge 0 :
aucun bruit ajouté (pas de terme résiduel ni de plancher, `Effects.cpp` Vinyl) ; paramètres passés dans
l'ordre, sans mise à l'échelle (`StarterWizard.kt`) ; seul le bloc `boom_bap` change ; le test aurait
échoué sur l'ancienne recette. Hors lot, signalé : le Lo-fi garde son vinyle par défaut (craquements et
souffle), à voir si Benjamin s'en plaint.

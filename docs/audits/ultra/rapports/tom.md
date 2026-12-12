# Lot TOM — F060r (synthwave : piste « Tom », pas « Rim »)

Branche `eq/lot-tom` (depuis `eq/lot-fin`).

## Défaut
« En synthwave, la piste que la consigne du tuto nomme porte ce nom à l'écran : « Tom », pas « Rim ». »

Cause : la recette synthwave (`scripts/packs/recipes/bass.json`) posait le roulement de toms
(voix `tom_mid`) sous le rôle `perc`, c'est-à-dire sur le pad 10, nommé « Rim ». Le tuto parle du « pad des toms ».

## Correction
- `bass.json` (recette synthwave seule) : `"role": "perc"` → `"role": "tom"` ; motif, voix et conseil inchangés.
- `StyleRecipes.kt` régénéré par `scripts/packs/recipes_to_kotlin.py` : une seule ligne change (`Role.Perc` → `Role.Tom`).
- `tutos/synthwave.json` : clés `perc` → `tom` (check `lane:tom`, cible des remplissages, listes listen/keep), 8 lignes.
  Les traductions sont indexées par phrase française, sans clé de piste : rien à changer.
- Test `SynthwaveTomTrackTest` : le roulement est sur le pad « Tom médium », aucune ligne sur « Rim ».

Commits : c6f87759 (rouge), c79d2928, 3e895b9f (vert), 37cf71d7 puis 35680d05 (test du Couplet ajouté puis retiré, voir plus bas).

## Vérifications
- Test ciblé : rouge 2/2 avant, vert après.
- `./gradlew :project-model:test` : vert (dont `StyleRecipesUpToDateTest`, `TutoValidation`).
- `python3 scripts/ci/shards.py policy` : OK (11 jobs, 6 lots, limite 50 min).
- Écoute en direct synthwave (`scripts/live-bench.sh`) :
  - avant : ok, gain +0,0..+6,6 dB, niveau −18,2..−9,2 dBFS, courbe min 0,54, basse au téléphone −7,2 / −5,3, 0 alerte ;
  - après : ok, gain +0,0..+6,6 dB, niveau −18,5..−9,2 dBFS, courbe min 0,54, basse au téléphone −7,2 / −5,3, 0 alerte.
- `scripts/bench/tuto-sweep.sh` : 0 chapitre bloqué (validation 0, texte 0) ; 16 graves, tous en techno
  (`grille-cachee`, déjà présents au tour 10 : 24), 0 en synthwave → 0 grave neuf.
- `scripts/bench/selftest.sh` : vert (382 verts, 0 rouge, 0 en quarantaine, 166 sautés connus).

## Effets de bord (piste des toms seulement)
Le rôle Tom n'est pas traité comme Perc dans l'assistant :
- mixage : −18 dB au lieu de −22, panoramique 0,3/0,45 au lieu de 0,35/0,5 (`WizardMix`) ; plus le jeu humain des percussions ;
- arrangement : Tom n'est ni dans CHORUS_LINES ni dans BREAK_KEEPS (`StarterWizard`) : le roulement joue
  désormais aussi au Couplet (donc au Pré-refrain, ce que dit `map_pre` : « les toms roulent ») et plus au Pont
  (`make_pont` ne garde déjà pas les toms) ;
- remplissages : `tomLine` vrai, les remplissages « Toms » prennent le tom grave (pad 7).
L'écoute en direct ne voit ni saut, ni silence, ni fondu.

## Reste à décider (hors liste)
La relecture neuve signale : `make_couplet` dit « sans toms ni charley ouvert » (keep sans tom) alors que le Couplet
de l'exemple joue maintenant le roulement. Pour aligner, il faut soit réécrire la phrase (et ses 14 traductions
dans `i18n/*/tuto_autres.json`, hors liste), soit garder le tom au Refrain pour synthwave dans
`StarterWizard.kt` (hors liste). Le test qui le prouvait (37cf71d7) a été retiré (35680d05).

## Relecture neuve (sous-agent, lecture seule)
- Grave : le Couplet de l'exemple joue désormais le roulement, alors que `make_couplet` dit « sans toms » :
  hors liste, voir « Reste à décider ».
- Mineur : le mixage du roulement change (+4 dB, panoramique), le Pont perd les toms (ce que dit déjà `make_pont`),
  et les remplissages de toms prennent le pad 7. Écoute en direct sans alerte.
- Aucune clé `perc` ne reste dans `synthwave.json`. La clé `tom` est déjà gérée (deep_house, afro_house,
  industrial_techno). Aucun test ne suppose la piste synthwave sur le pad 10.
- Le test vérifie bien le rôle et le nom du pad, mais pas l'arrangement.

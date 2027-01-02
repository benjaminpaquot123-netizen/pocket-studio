relu : 3f56333cbcfe591dfbd3a46ff1b4e3fa361682fe

# Relecture neuve : lot REP-T17-MOTS

Faite par un sous-agent qui n'a pas écrit le code, par lecture seule (tests non lancés par lui). Quatre passages.

1. À 4db78f1c, tout le lot : 0 bloquant, 0 grave, huit mineurs. Deux corrigés : le test de place, trop indulgent avec les voisins de « Refaire », et la phrase trop forte de la décision T17-142.
2. À 8c032eba : test de place resserré (sauf un cas japonais nommé), restes écrits au rapport. Un mineur : le compte de textes réparés était faux, 17 et non 14 ; corrigé.
3. À 7858a3c8 : compte et limites justes, chaque test cité existe. 1 grave pour l'entrée, rien de faux dans l'appli : la ligne « fichiers: » du rapport, écrite avec des accolades, n'était pas lisible par le pré-vol. Corrigé en 3f56333c.
4. À 3f56333c : 25 fichiers du lot hors docs/, 25 dans la liste. Le grave tombe.

## Restes mineurs

- Le test « parenthèse répétée » utilise la même expression que le code : il ne verrait pas un doublon que la règle ne voit pas.
- Coréen : le bouton du .zip dit « enregistrer » là où le français dit « partager » ; l'aide dit pareil.
- Un commentaire de `T11RRecordBarTest.kt:40` (hors liste) cite encore « Opnieuw ».
- Le test du titre du suivi ne lit que le français ; le hindi est hors liste (rapport, « Non pris »).

Verdict : 0 bloquant, 0 grave

# Relecture neuve du lot C18T-01
Relu : ed28aad53425e7c89aae1565c05d2615efd2fd68

Deux relecteurs neufs (sous-agents), en lecture seule, sans lancer de test. Le premier a relu a18a0006 : 0 bloquant, 0 grave, 9 constats, tous corrigés, déclarés bloqués (rapport) ou acceptés (`docs/decisions/c18t-01.md`). Le second a relu tout le lot sur fb4e77ae, puis les corrections sur 9bf45c0b, puis les textes sur ed28aad5.

## Constats du second relecteur

1. Moyen, **corrigé** (607b2d56, 9bf45c0b). Le conseil sur les accords ne parlait que du premier temps, alors que le défaut peut venir de toute la ligne.
2. Moyen, écrit dans « Bloqué ». Deux boutons mal cités en hindi (`I/hi/masterpro.json:43`, `I/hi/restes.json:66`), hors liste ; les dispenses du test sont maintenant expliquées.
3. Détail, écrit. En français, une partie renommée « Cymbale » s'enregistre « Crash », et le Guide la prend pour une mesure de batterie seule. Remède hors liste (`TopBar.kt:346`, `SessionScreen.kt:1503`).
4. Détail, **corrigé** (9bf45c0b). « Remplis 8 mesures » était faux pour une boucle de 16 mesures.
5. Détail, écrit. Un ancien pad enregistré « Ride » garde ce nom.
6. Moyen, **corrigé** (ed28aad5). Le titre du rapport nommait 9bf45c0b avant la fin des mesures ; elles ont ensuite été jouées sur ce commit.
7. Détail, accepté. « Mets plus de notes de l'accord » peut se lire « ajoute des notes ».

## Self-test

`scripts/bench/selftest.sh` sur ed28aad5 : vert, 391 verts, 0 rouge, 0 en quarantaine, 168 sautés (joué en plusieurs reprises, même commit).

## Pas vert

`I18nCatalogTest.noTranslationIsLeftUnused`, donc aussi la partie « langues » de la garde transverse : 5 clés de `home.json` déjà orphelines avant ce lot, et « Ride (cymbale) » de `model.json`, rendue orpheline par lui. À purger à l'entrée du paquet, sinon son pré-vol sera rouge.

## Pas vérifié

Les traductions par des natifs ; le rendu sur un téléphone ; les captures du Guide après a18a0006.

Verdict : 0 bloquant, 0 grave

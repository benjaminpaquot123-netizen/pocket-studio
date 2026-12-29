relu : ce686d4bcb47412d2dc6ca53f45f1c9c7cb0df17

Relecture neuve du lot T18-16 par un sous-agent qui n'a pas écrit le code, en lecture seule, en trois passes : `81168aafe7`, `823453d106`, `55f16323ec`. Après `55f16323ec`, seul le rapport a changé (complété comme la relecture le demandait, non relu par elle).

## Ce qui tient
- V2-119, V2-096, V2-114 : le code fait ce que dit la phrase ; pas de perte de données.
- V1-050, V1-066 : déjà faits ; leurs tests sont des gardes, pas des preuves d'une correction.
- V2-138 : tenu après les deux corrections ci-dessous.

## Constats et suite
1. Moyen, V2-138, prise audio posée sur le morceau : le lien promettait à tort. Corrigé (`14b53c386c`).
2. Moyen, V2-138, fiche d'un pad : le motif pouvait venir d'une partie où ce pad ne joue pas. Corrigé (`14b53c386c`).
3. Mineur, un passage qui jouait déjà le motif repartait du début. Corrigé (`14b53c386c`).
4. Mineur, la liste et le message ne donnaient pas le même nom de partie. Corrigé (`14b53c386c`).
5. Mineur, deux parties du même nom sans leur lettre quand l'une joue déjà le motif. Corrigé (`55f16323ec`).
6. Moyen (preuve), garde transverse à rejouer sur le code corrigé. Rejouée sur `55f16323ec` : VERT.
7. Mineur, textes : « rejoue dans » dit aussi quand la piste y jouait autre chose ; la partie d'où vient le motif n'est pas dite. Laissés, écrits au rapport.

## Réserves
- V2-096 à essayer sur un vrai téléphone ; V2-138 s'entend au prochain passage de la partie ; V2-114 si les accords ou la vue Notes étaient restés ouverts.

Verdict : 0 bloquant, 0 grave

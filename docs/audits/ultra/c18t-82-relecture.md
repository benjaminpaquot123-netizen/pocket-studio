relu : 8f2fa97a5aa270e28d9f3414baf432e07e48366d

# Relecture neuve du lot C18T-82

Relecteur neuf, en lecture seule : ni test ni Gradle lancé. Code lu sur `b1c9f0fb2` (le diff depuis `34fc6bc42`), puis rapport et décisions lus sur `7206a65d6`. Depuis `b1c9f0fb2`, seuls des textes de `docs/` ont changé ; depuis `7206a65d6`, seulement deux lignes du rapport, pour y porter le constat 6. Ce dernier texte n'a pas été relu une seconde fois.

Deux relectures d'avant (sur `18d457e57`, puis `c4c88867e6`), 0 bloquant et 0 grave chacune, ont donné les réparations dites dans « Trouvé en route » du rapport.

## Ce qui tient
- Tous les ids du lot : réparation présente dans le code, test qui la garde. 65 et AIL-18 étaient déjà faits.
- Dernier commit de code : ni relance sans fin, ni course, ni double fermeture vues.
- Moteur non touché ; la phrase neuve est dans les 14 langues, avec son `%s`.
- Rapport : méthodes citées existantes, 43 tests C18t82, états « tenté » ou « déjà fait ».

## Constats, tous mineurs
1. `pushTakeNotes` n'appelle pas `followRoots` : d'avant ce lot, dans les restes.
2. La décision 133/169 disait moins que le code : texte corrigé (`243680ff9`).
3. `readBank` : écran fermé pendant l'ouverture, banque non fermée ; d'avant ce lot, dans les restes.
4. Vieux projet avec une banque posée sur un instrument échantillonné : celui-ci reste sans doute caché ; non prouvé, dans les restes.
5. Deux tests (52 et 133) disent moins que leur phrase : écrit dans le rapport.
6. Deux tests entrés avec leur réparation, sans commit rouge, n'étaient pas nommés : rapport corrigé.

## Non contrôlé
Les résultats de tests annoncés, l'origine des rouges hérités ou instables, le son et la mémoire sur un vrai téléphone, la qualité des traductions, et `RhythmViewModel.kt` hors du diff (lu par tranches).

Verdict : 0 bloquant, 0 grave

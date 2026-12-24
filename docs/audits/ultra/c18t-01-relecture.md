# Relecture neuve du lot C18T-01
relu : 5ed3d7c0f087f715704f3fdd11e70c23f9507fdb

Deux relecteurs neufs (sous-agents), en lecture seule, sans lancer de test. Le premier a relu a18a0006 : 0 bloquant, 0 grave, 9 constats, tous corrigés, déclarés bloqués (rapport) ou acceptés (`docs/decisions/c18t-01.md`). Le second a relu tout le lot sur fb4e77ae, puis les corrections sur 9bf45c0b, puis les textes sur ed28aad5 et d963ed8d.

## Constats du second relecteur

1. Moyen, **corrigé** (607b2d56, 9bf45c0b). Le conseil sur les accords ne parlait que du premier temps, alors que le défaut peut venir de toute la ligne.
2. Moyen, écrit dans « Bloqué ». Deux boutons mal cités en hindi (`I/hi/masterpro.json:43`, `I/hi/restes.json:66`), hors liste ; les dispenses du test sont maintenant expliquées.
3. Détail, écrit. En français, une partie renommée « Cymbale » s'enregistre « Crash », et le Guide la prend pour une mesure de batterie seule. Remède hors liste (`TopBar.kt:346`, `SessionScreen.kt:1503`).
4. Détail, **corrigé** (9bf45c0b). « Remplis 8 mesures » était faux pour une boucle de 16 mesures.
5. Détail, écrit. Un ancien pad enregistré « Ride » garde ce nom.
6. Moyen, **corrigé** (ed28aad5). Le brouillon du rapport attribuait à 9bf45c0b des chiffres mesurés avant les nouveaux textes (51 tests de l'appli, garde transverse) ; tout a été rejoué sur ce commit avant de commiter le rapport.
7. Détail, accepté. « Mets plus de notes de l'accord » peut se lire « ajoute des notes ».

8. Détail, **corrigé** (ed28aad5). « Rien ne le distingue » était faux pour un ancien pad « Ride » : seul le nom ne suffit pas.
9. Détail, **corrigé** (ed28aad5). Les références de la décision « Cymbale » étaient imprécises.

## Self-test

`scripts/bench/selftest.sh` sur ed28aad5 : vert, 391 verts, 0 rouge, 0 en quarantaine, 168 sautés (joué en plusieurs reprises, même commit). Depuis, seul le rapport a changé (d963ed8d, mise en forme demandée par le pré-vol : « détail » de la fiche écrit « mineur », quatre preuves du modèle sorties de la liste « chemin: »).

## Pas vert

`I18nCatalogTest.noTranslationIsLeftUnused`, donc aussi la partie « langues » de la garde transverse : 5 clés de `home.json` déjà orphelines avant ce lot, et « Ride (cymbale) » de `model.json`, rendue orpheline par lui. À purger à l'entrée du paquet, sinon son pré-vol sera rouge.

## Pas vérifié

Les traductions par des natifs ; le rendu sur un téléphone ; les captures du Guide après a18a0006.

## Relecture du 2026-12-23 : la ligne « fichiers: » du rapport

Relecteur neuf, en lecture seule. Tête lue : e04eb921. Depuis d963ed8d, trois commits (78d5a841, 7a59c3ee, e04eb921) : une seule ligne du rapport, « fichiers: », et cette relecture. Aucun code n'a bougé depuis 9bf45c0b.

Vérifié :

- Les 812 fichiers hors `docs/` changés par les commits du lot (563d42d3 à 9bf45c0b, sans les fusions) sont tous couverts par la ligne ; chacun de ses 15 éléments couvre au moins un fichier changé, rien en trop.
- `i18n/*/c18t_*.json` : 563d42d3 crée 798 fichiers vides (57 zones, 14 langues) et les déclare dans `I18n.kt`. Seul `c18t_01.json` est rempli ensuite ; c18t_02 à c18t_57 sont toujours vides (`{}`) dans les 14 langues, soit 784 fichiers.
- `c18t_01.json` : les mêmes 17 clés dans les 14 langues, aucune traduction vide, mêmes emplacements (`%s`, `%1$s`…) que le français.
- Constats anciens non résolus (2, 3, 5, 7, « Bloqué » du rapport) : textes mal cités ou noms de pad, sans plantage ni perte de données. Aucun n'est bloquant ni grave.

Bloquant : aucun. Grave : aucun.

Constats mineurs :

10. Mineur, à savoir. Le motif `c18t_*.json` couvre aussi les zones des autres lots C18T : la garde des fichiers ne verrait pas ce lot écrire dans l'une d'elles. Aujourd'hui il n'y a écrit que des fichiers vides.
11. Mineur, à savoir. `WizardMix.kt:83` reconnaît la cymbale de l'assistant à son nom, devenu « Cymbale » : un son de pack nommé exactement « Cymbale » verrait son niveau réglé comme elle (avant, c'était un son nommé « Ride »). Ni le rapport ni les décisions ne le disent. Lu dans le code, non joué.
12. Mineur, à faire. `eq/c18t-10` est empilé sur 78d5a841, pas sur la tête actuelle : il doit fusionner la nouvelle tête (règle du relais), même si seuls des textes ont changé.
13. Moyen, à savoir avant l'entrée. Le commit des zones est recopié sous d'autres sha dans d'autres branches C18T (`eq/c18t-02` : 7c785905). `scripts/bench/lots-ouverts.sh c18t --branche eq/c18t-01 --base b0c09aeb4f` sort en erreur (`I18n.kt` touché par c18t-01 et c18t-02), et une fusion d'essai avec `origin/eq/c18t-02` donne 14 conflits, un par langue, tous dans `c18t_01.json` : garder la version de ce lot (17 clés), sinon ses textes restent en français. Ce n'est pas un défaut du code du lot. Les autres branches C18T n'ont pas été essayées.

Toujours pas vert : `I18nCatalogTest.noTranslationIsLeftUnused` (voir « Pas vert »), à purger à l'entrée du paquet.

Pas vérifié : aucun test, self-test ni pré-vol relancé ; les chiffres du rapport ne sont pas rejoués ; la qualité des traductions ; rien sur un téléphone.

## Relecture du 2026-12-23 : les zones de textes 58 à 91

Relecteur neuf, en lecture seule. Tête lue : 5ed3d7c0. Depuis e04eb921, deux commits sans fusion : e012ad25 (la relecture précédente) et 5ed3d7c0 (`I18n.kt` et 476 catalogues neufs).

Vérifié par script :

- `I18n.AREAS` : 227 zones, aucun doublon ; c18t_01 à c18t_91 y sont toutes ; chaque zone déclarée a son fichier dans les 14 langues.
- Les 476 fichiers ajoutés sont exactement c18t_58 à c18t_91 dans les 14 langues, tous du JSON valide et vide (`{}`), comme les zones vides d'avant.
- Aucun catalogue existant n'a changé ; `c18t_01.json` reste le seul catalogue c18t rempli.
- Dans `I18n.kt`, seule la liste des zones a changé : `FRENCH_SHOWN` et « Cymbale » sont intacts.
- Lu dans les tests : aucun trouvé qui compte les zones ou interdise un catalogue vide. `I18nCatalogTest` compare les clés à l'anglais (vide partout, donc égal) et `LangTest` demande que chaque fichier existe (c'est le cas).

Bloquant : aucun. Grave : aucun.

Constat, qui complète le 13 :

14. Moyen, à savoir avant l'entrée ; ce n'est pas un défaut du code. Fusions d'essai avec les branches telles que connues dans ce dépôt local (sans nouveau `fetch`) : celles restées à 57 zones (essayées : c18t-02, 11, 20, 25, 92, 93) sont maintenant aussi en conflit sur `I18n.kt` : garder la liste jusqu'à c18t_91. `c18t_01.json` est en conflit avec elles et avec c18t-59 à 62 : garder la version de ce lot. `c18t_60.json` (c18t-60) et `c18t_62.json` (c18t-62) le sont aussi : garder la version de leur lot, car celle d'ici est vide. Aucun conflit avec c18t-10 ni c18t-58. Les autres branches C18T n'ont pas été essayées.

Toujours pas vert : `I18nCatalogTest.noTranslationIsLeftUnused` (voir « Pas vert ») ; ce commit n'y change rien.

Pas vérifié : aucun test, self-test ni pré-vol lancé ; rien sur un téléphone.

Verdict : 0 bloquant, 0 grave

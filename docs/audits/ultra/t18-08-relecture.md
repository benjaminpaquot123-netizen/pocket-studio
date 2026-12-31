# Relecture neuve : lot T18-08

relu : fd7481dee7ef69ab7547145a548f9cac4d100da1

Avant le relais du paquet 54, le lot seul avait été relu sur d345661e94033cb13b6d0e522a53d386d8a84c43.

Relu par des agents neufs qui n'ont pas écrit le code : `347189cfcd..c92c19f74d`, puis par un second `347189cfcd..3c964b45fc` et chaque réparation, `3c964b45fc..ed0865dbe9`, `ed0865dbe9..7cc64b6602`, `7cc64b6602..6738d1c29e`, `6738d1c29e..14dacc2eac`. Après `14dacc2eac`, seul le rapport a changé.
Lecture seule : aucun test, compilation ni capture lancé par la relecture.

## Constats

1. **Grave (V2-055)**, **corrigé** : ajouter une partie dont la première est coupée par un crash ou un fill donnait un bout d'une mesure, avec la batterie du crash (`RvmSongParts.kt`, `withPasses`). Rouge `365f544172`, vert `3c964b45fc`.
2. **Moyen, corrigé (V2-055)** : une voix pas entendue entière faisait perdre l'énergie et les choix de la première partie. Rouge `365f544172`, vert `3c964b45fc`.
3. **Moyen, corrigé (V2-052, V2-158)** : raison fausse quand la 808 n'a plus de partie libre. Mêmes commits.
4. **Moyen, corrigé (V2-158)** : l'énergie 1 refusée alors qu'un enregistrement joue. Mêmes commits.
5. **Moyen, corrigé (V2-079)** : « Nouvelle partie » en copie coupait sa boucle. Mêmes commits.
6. **Mineurs, corrigés** : garde d'enregistrement de « Dupliquer », 128 parties dans la note, noms d'une ligne repliée. Mêmes commits.
7. **Moyen, limite écrite (V2-055)** : « Couper la partie » juste entre deux tours de boucle fait deux parties complètes ; « + » suit la première des deux.
8. **Moyen, corrigé (V2-158)** : énergie 2 dite faite sur batterie et enregistrement, sans basse. Vert `ed0865dbe9` ; en passant par l'énergie 1, vert `7cc64b6602`.
9. **Moyen, corrigé (V2-055)** : un fill devenu une partie perdait sa batterie. Vert `ed0865dbe9`.
10. **Mineurs, corrigés (V2-055, V2-079)** : partie plus longue que sa voix muette, boucle de plus de 16 mesures. Vert `ed0865dbe9`.
11. **Mineurs, corrigés (V2-055)** : une longue partie ajoutée en deux morceaux au lieu d'un, trois cas. Verts `7cc64b6602`, `6738d1c29e`, `14dacc2eac`.

## Vérifié sans constat

- Annuler en un pas, courbes et prises qui suivent, lecture en cours, énergie sur tous les bouts.
- Une partie sans bout, une brique absente du morceau et un morceau plein se comportent comme avant.
- Les 15 textes sont présents dans les 14 langues.

## Fusion de relais du paquet 54, relue par un relecteur neuf

### t18-08 : relecture de la fusion de relais

Tête lue : fd7481dee7 (fusion ; parents 27ec485619 = origin/eq/t18-08, et b3cd34b5af). Pas de commit de compte rendu ajouté.

#### Lu et vu
- Aucun conflit ; hors i18n, aucun fichier ne diffère des deux parents à la fois. `t18_08.json` valide, 14 langues, sans doublon.
- Diff de l'appli lu en entier : `RvmPartIntent.kt`, `RvmSongParts.kt`, `PartSheet.kt`, `SessionScreen.kt`, `PartIntents.kt`, `Scenes.kt`.
- `withWholePartEnergy`, supprimé par le lot : plus aucune référence, tests compris.
- `DuplicateWhole` : traité dans tous les choix sur `PartIntent` (`PartSheet.kt:156,274`).
- `partCutAt` (`PartIntents.kt:293`, appelé `RvmSongParts.kt:102`, `Scenes.kt:888`) et `partPieces` (`PartIntents.kt:744`) : signatures concordantes.
- `SongSections.kt`, changé dessous : seul `sectionBounds` (`:137-139`, durée entendue du remix) change ; `songSections()`, dont dépend `partPieces`, n'est pas touché.
- rep-restes-pistes change la copie d'une scène (`RvmScenes.kt:98-127`), t18-08 celle des parties (`RvmSongParts.kt`) : pas de croisement.
- Ligne « fichiers: » (`t18-08-rapport.md:70`) comparée par script au diff : identique.
- Aucun lien symbolique ; json, kt et md seulement ; ni audio, ni secret vu.

#### Constats
- Bloquant : aucun. Grave : aucun.
- Mineur (empilement) : cette tête ne contient pas trois commits de compte rendu, 075e26f029 (p-05), f06aae65e3 (p-37) et d3dfb3b90c (t18-16). Il faut aussi faire entrer ces têtes, sinon leurs lignes « fichiers: » manquent.

#### Non vérifié
- Aucun test joué, rien compilé, aucune capture regardée. Traductions non jugées. Le code des tests n'a pas été relu ligne à ligne.

Verdict : 0 bloquant, 0 grave

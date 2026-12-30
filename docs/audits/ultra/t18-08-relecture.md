# Relecture neuve : lot T18-08

relu : d345661e94033cb13b6d0e522a53d386d8a84c43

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

Verdict : 0 bloquant, 0 grave

# Relecture neuve du lot C18T-93

relu : 52fab9109fea72dc10c38c36323badf348dd8a25

`MySounds.kt` = `project-model/src/main/kotlin/com/pocketstudio/model/MySounds.kt`. Essais joués avec un test temporaire, effacé ensuite.

## Constats

1. **Moyen, du lot (correction incomplète) : supprimer un son peut encore effacer le fichier d'un autre.** `MySounds.kt:197-200`. Le fichier n'est épargné que si la liste lue à cet instant a perdu quelque chose (`refused`). Deux scénarios joués, « Voix » et « Boucle » gardées :
   - l'entrée « Voix » nomme le fichier de « Boucle » et l'entrée « Boucle » est refusée ; un son est ajouté (la liste est réécrite, donc `refused` redevient faux) ; l'utilisateur supprime « Voix » : le fichier de « Boucle » est effacé, celui de « Voix » reste ;
   - deux entrées fondues sans couture (le cas de `twoEntriesMeltedWithoutASeam`), puis « Voix » supprimée : même perte, tout de suite.

   Le cas 4 quinquies du rapport n'est donc réglé que si la suppression est le premier changement après l'accident. Pas classé grave : il faut une liste abîmée d'une façon précise, puis un geste de suppression, et la tuile supprimée jouait bien ce son. La perte existait avant le lot, qui ne l'aggrave pas.
   Remède : n'effacer le fichier que s'il est aussi celui du son supprimé (`gone.file == "${gone.id}.wav"`), en plus des deux conditions actuelles ; un test rouge par scénario.

2. **Léger, limite du format (ancien) : des octets manquants peuvent laisser une liste parfaite, mais plus courte.** `MySounds.kt:257` (`says`). Liste de 3 sons, tous les trous possibles joués : 899 sur 218 791 (0,4 %) font effacer au moins un son. Le texte restant est mot pour mot celui d'une liste saine : indétectable avec le format actuel. En pratique peu probable : la liste est écrite d'un bloc puis renommée, et un accident de disque met des zéros ou coupe la fin (0 perte dans ces cas).
   Remède possible, hors de ce lot : écrire dans la liste le nombre de sons ou une somme de contrôle.

3. **Léger, du lot : phrases à corriger.**
   - Rapport, « Limites », « une entrée retirée exactement » : trop étroit. Le trou peut commencer au milieu d'une entrée et finir au milieu d'une autre ; il reste alors le nom d'un son avec la durée ou l'origine d'un autre. « Rien dans le fichier ne permet de le voir » est vrai aujourd'hui, mais un nombre de sons écrit dans la liste le permettrait.
   - Rapport, « Limites », « Supprimer un son d'une liste abîmée peut laisser son fichier » : il manque l'inverse, le constat 1.
   - `MySounds.kt:199`, « it stays then » : vrai seulement tant que la liste n'a pas été réécrite.

4. **Remarque, du lot : un futur champ de `MySound` devra être ajouté à `NOT_A_PIECE`** (`MySounds.kt:299`). Sinon toutes les listes existantes paraîtront abîmées jusqu'à leur prochaine écriture. Ce n'est pas une perte de son : le nettoyage s'arrête, puis repart à la première écriture (joué avec un champ en plus), sauf si un vieux reste est là à ce moment : une copie `index-incomplet` est alors gardée et l'arrêt devient définitif (lu, pas joué). Remède : une ligne de commentaire à côté des champs de `MySound`.

5. **Remarque, ancien : une erreur de lecture passagère met de côté une liste saine** (`MySounds.kt:246-248`, tout `Exception`). Les sons restent sur le téléphone et l'avis s'affiche, mais ils quittent la liste. Lu, pas joué.

L'arrêt définitif du nettoyage quand une entrée saine a perdu son fichier est confirmé par essai ; le rapport le dit et c'est un choix assumé.

## Acceptation

- « Aucun son ne disparaît parce que la liste est abîmée » : tenu pour le nettoyage dans tous les cas de la fiche (illisible, coupée, vide, absente, mise de côté puis relancée, entrées refusées), hors constat 2. Pas tout à fait tenu pour la suppression : constat 1.
- « Le nettoyage normal marche encore » : tenu.
- « Aucun test ancien ne change de sens » : tenu, le lot n'ajoute que deux fichiers de tests et n'en modifie aucun.

## Joué

- `C18t93MySoundsCleanUpTest` 27, `C18t06MySoundsTest` 3, `MySoundStoreTest` 11 : tous verts.
- Un octet changé, toutes les positions et toutes les valeurs : 168 555 essais, 0 son perdu.
- Zéros, tous les départs, une longueur sur trois : 73 151 essais, 0 perdu.
- Un à quatre octets changés au hasard, avec ou sans ajout d'un son avant le nettoyage : 20 000 essais, 0 perdu.
- Octets manquants, tous les trous, nettoyage direct : 218 791 essais, 899 avec perte ; avec un son ajouté d'abord : 10 482 essais, 41 avec perte (constat 2).
- Listes saines : 286 essais (accents, emoji, emoji coupé, guillemets, barres obliques, caractères de contrôle, japonais, nombres à virgule extrêmes, morceaux de chanson ou non), avant et après un renommage : le nettoyage marche à chaque fois. Liste ancienne complétée par un son récent : il marche aussi.
- Écriture bloquée après la perte de la liste : l'ajout échoue par une `IOException`, aucun son perdu. Lu : `MySoundLibrary` rattrape les échecs de renommage, de famille et de suppression ; `keep` relance l'erreur et l'appelant regardé (`RhythmViewModel.kt:3136`) la dit à l'utilisateur.
- Conflit annoncé avec l'intégration : confirmé, dans `PadLiveScreen.kt` seulement.

## Pas joué

- `C18t93LibraryCleanUpTest` et les autres tests de l'appli : lus ou non, pas rejoués.
- Les chiffres du rapport (1734 tests de `:project-model:test`, 38 tests de l'appli, self-test 391 verts) : pas vérifiés.
- Les rouges d'avant correction, une vraie coupure pendant l'écriture, un téléphone.

Mise à jour du 2026-12-24 (PRÉPA-50) : `relu` passe de a155557591 à 52fab9109f. Ce n'est pas une nouvelle lecture du code : `git diff` entre les deux ne montre aucun changement hors `docs/` (seulement : `c18t-93-rapport.md`).

Verdict : 0 bloquant, 0 grave

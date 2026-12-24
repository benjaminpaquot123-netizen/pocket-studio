# REP-BANC-LOTS : rapport

Branche `eq/rep-banc-lots`, code `2b79e4c60`. Le lot ne touche que le contrôle « un fichier = un seul lot ouvert » et son test ; rien dans l'appli.

corrige: BANC-LOTS-01 | gravité: moyen

| Phrase de la fiche | État | Rouge → vert |
|---|---|---|
| Deux lots qui portent le même changement, recopié dans deux commits, ne se gênent pas | tenté | 3adf997ad → 8ebd9ed7e |
| Deux lots qui changent chacun autrement le même fichier sont toujours refusés | tenté | 3adf997ad → 8ebd9ed7e, insuffisant ; 52cd9506b → f0c0a5f9a (fusions résolues chacune à sa façon) ; d50a1994c → 9a08b509c (copie annulée, calcul raté) ; 47dd4d22d → c74d696e3 (même texte à deux endroits, réglé à moitié) ; ea94707bc → 985c405dc (l'endroit se reconnaît au texte, plus au numéro de ligne) ; b476dfc92 → 77f9582d3 (bloc ajouté par le lot, octet NUL) ; 9f5111912 → 8664fc709 (renommage caché par une copie, sous-module) ; 829e38bba → e0d25d338 (renommage dans une fusion, renommage défait) ; 6aa0f25fa → 5542c3abd (copie défaite de toute façon : fusion à blanc) ; 9f3c92795 → 76cdc8480 (conflit ailleurs dans le fichier, renommages en chaîne, base fusionnée, panne avec `--libres --depuis`) ; 9e232bb07 → 0674727c0 (renommage en deux commits, outil lancé depuis un lot, droit d'exécution et dernières lignes) ; 604cd19b7 → 782a91f7e (copie défaite après que les deux ont renommé, dernier retour à la ligne) ; f0b140c6f → 578c21f64 (l'ancien nom d'un fichier renommé, trou ancien) ; e07280e6b → af5a5306c (fichier supprimé par les deux mais éclaté autrement par chacun ; renommage copié puis changé par un seul) |

## Ce que fait l'outil
- Un changement n'est mis de côté que si l'autre lot porte le même patch-id de ce fichier (`git patch-id --verbatim`, plus strict que `--stable` : les marges comptent) au même endroit, ou si le fichier est identique à l'octet près dans les deux têtes.
- Un seul lot change le fichier en plus : accepté. Les deux : refusé.
- Dans le doute, il refuse : copie annulée, changement fait dans une fusion, renommage, nom de fichier que git écrit entre guillemets. S'il n'arrive pas à calculer (git en erreur, disque plein), il s'arrête en erreur (sortie 2), jamais en « accepté ».
- Fusion à blanc, avant d'accepter un fichier commun : git fusionne les deux lots dans un dossier temporaire (rien n'est écrit dans le dépôt). Si le lot qui n'a rien en plus change en silence le fichier de l'autre, c'est qu'une copie défaite reviendrait : refus. Un conflit visible ne compte pas, mais le reste du fichier, si.
- « Au même endroit » : `git blame` dit quelles lignes viennent des lots ; les lignes d'où part le changement n'existent qu'une fois dans le fichier, des deux côtés. Si elles se répètent (blocs identiques), il faut le même fichier d'avant et les mêmes numéros de ligne, sinon refus. Une copie décalée par des lignes ajoutées plus haut reste reconnue.
- Un fichier supprimé par les deux lots n'est une copie que si un même commit entier le renomme, ou si l'un des deux n'a aucun autre fichier à lui : sinon son texte peut vivre ailleurs en double, refus.
- Aucun nom de lot, aucun sha, aucune dérogation dans le script.

## Copie déjà dans la base sous un autre sha (précision du chef, 2026-12-23)
Rouge → vert : 8a6057862 puis d7a64be2e (test réparé) → 09431ed1b ; 883ea3bd2 → 56b8f94af (relais qui défait une ligne de son prédécesseur, trouvé par la relecture n° 12) ; da77025ab → 2b79e4c60 (le même, quand un troisième lot ouvert porte le commit partagé). L'ancienne tête af5a5306c ne le faisait pas.
- Règle : si le lot, fusionné à blanc dans la base, laisse un fichier commun tel que la base le tient, sans conflit dedans, il n'y a plus rien à lui. Une seconde fusion à blanc vérifie qu'il ne défait rien chez l'autre lot. Le seul patch-id n'aurait pas suffi : la copie de 59 s'appuie sur une ligne écrite par une autre copie.
- Cas réel rejoué (beda72747 + cherry-pick de 563d42d340 et 2050eff07f) : c18t-01, c18t-10 et c18t-59 acceptés (sortie 0) face à tous les lots c18t ; avant, 01 y était refusé face à 59, 60, 61, 62 et 63.
- Sans ces commits dans la base, 01 reste refusé face à 59 : c'est juste (partie suivante).
- Non essayé : c18t-10 une fois 01 entré dans la base ; il passe déjà avant.
- Pour ces fichiers, l'outil essaie les deux ordres d'entrée : si le fichier ne finit pas pareil, refus.
- Durée sur ce cas réel : 50 s pour 01, 48 s pour 10, 25 s pour 59.
- Limite, ancienne : un relais qui défait un commit de son prédécesseur, quand l'un des deux n'a rien d'autre dans ce fichier, est accepté avant comme après ; si la base tient déjà ce commit sous un autre sha, le résultat dépend alors de l'ordre d'entrée.
- Faux refus restant, par prudence : la base a renommé le fichier après avoir reçu la copie.

## Résultat sur le vrai dépôt (base origin/eq/paquet-49, 2026-12-23, mesuré sur af5a5306c)
c18t-01 (sortie 1) :
```
lots-ouverts : deux lots ouverts touchent « project-model/src/main/kotlin/com/pocketstudio/model/i18n/I18n.kt » : eq/c18t-01 et eq/c18t-59 ; un fichier = un seul lot ouvert, le second attend l'entrée du premier
```
c18t-10 (sortie 1) :
```
lots-ouverts : deux lots ouverts touchent « project-model/src/main/kotlin/com/pocketstudio/model/i18n/I18n.kt » : eq/c18t-10 et eq/c18t-59 ; eq/c18t-10 et eq/c18t-59 ont des commits en commun et ont avancé chacun de leur côté : si eq/c18t-59 est parti de eq/c18t-10, fusionne la tête de eq/c18t-10 dans eq/c18t-59 ; si eq/c18t-10 est parti de eq/c18t-59, fusionne la tête de eq/c18t-59 dans eq/c18t-10 ; si les deux sont partis d'un même troisième lot, ne les fusionne pas entre eux ; sinon, un fichier = un seul lot ouvert, le second attend l'entrée du premier
```
Ces refus sont de **vrais conflits**. Le faux refus face à c18t-02 a disparu ; toutes paires listées, 01 et 10 ne sont plus refusés que face à 59, 60, 61, 62 et 63, sur `I18n.kt` seul. c18t-01 y change une ligne en plus (a18a00064, « Crash » → « Cymbale » dans `FRENCH_SHOWN` ; c18t-10 la tient par sa fusion de 01), et 59 à 63 y ajoutent les zones 58 à 91. `git merge-tree` donne un CONFLICT dans `I18n.kt` pour les dix paires. Un lot 59 à 63 qui fusionne la tête de c18t-01 (comme 58 et 73, qui tiennent a18a00064) ne le gêne plus.

À savoir pour les fusions : même entre lots acceptés, git signale des conflits « add/add » sur les fichiers JSON des zones, absents de la base (01 avec 02 : 14 fichiers `c18t_01.json` ; 10 avec 02 : 14 `c18t_01` et 14 `c18t_10` ; 01 avec 25 : 14 `c18t_01` et 14 `c18t_25`). Il faut garder le fichier rempli, pas la copie vide `{}`.

## Vitesse, sur le vrai dépôt (ancien mesuré quelques heures avant le neuf, même machine)
| Commande (base origin/eq/paquet-49) | Avant | Après |
|---|---|---|
| c18t, `--branche eq/c18t-01` | 10,1 s | 35,1 s |
| c18t, `--branche eq/c18t-10` | 10,0 s | 34,3 s |
| rep, toutes les paires | 1,4 s | 1,3 s |
| son, toutes les paires | 6,5 s | 6,3 s |
| tour-9, toutes les paires | 7,9 s | 8,3 s |

Une mesure par case. Sur c18t, l'ancien s'arrêtait au premier faux refus : le neuf va plus loin dans la liste et paie `git blame` et les fusions à blanc, d'où trois fois plus de temps. Rien ne change pour un tour sans fichier commun.

## Contrôles
Les résultats joués sur ce code sont dans `rep-banc-lots-relecture.md`, écrit après eux ; `scripts/bench/test_lots_ouverts.sh` : 166 verts, 0 rouge.

## Ce qui n'est pas vert ou pas pris
- Ancien, non pris : un fichier dont le nom commence par « commit » suivi d'une espace n'est jamais vu par l'outil.
- c18t-01 et c18t-10 restent refusés (ci-dessus) : le pré-vol de ces lots reste rouge tant que 59 à 63 n'ont pas réglé `I18n.kt`.
- « Accepté » ne promet pas une fusion sans conflit visible : un lot peut avoir rechangé une ligne copiée ; git s'arrête alors et le dit.
- Vraies copies encore refusées, par prudence : découpées autrement en commits, défaites puis refaites, faites à côté d'une ligne déjà changée, faites après un renommage, avec un droit d'exécution changé d'un seul côté, dans un bloc répété décalé, dans un nom de fichier que git écrit entre guillemets, suppressions du même fichier par deux lots qui ont chacun d'autres fichiers à eux.
- Chaque fichier est jugé seul : le même bout de texte retiré d'un fichier par les deux lots, puis rangé ailleurs autrement par chacun, passe pour une copie. L'ancien refusait ; ici le texte peut se trouver en double sans que git le dise (rien n'est perdu). Si le fichier entier disparaît, c'est refusé, sauf deux exceptions : le commit copié supprime ce fichier et en crée un autre sans rapport ; ou l'un des lots range tout dans un fichier que les deux touchent déjà par une copie et n'a aucun autre fichier à lui : accepté, texte en double (relecture n° 11, constats 2 et 4).
- Une simple suppression recopiée est donc refusée dès que chaque lot a un autre fichier à lui : la première phrase de la fiche n'est pas tenue dans ce cas, par prudence.
- Anciens, non pris : si `awk`, `comm`, `sort`, `grep` ou `sed` tombe en panne, l'outil peut dire « aucun fichier commun » (git et python3 en panne : jamais) ; deux lots qui changent la même ligne puis fusionnent chacun l'ancienne tête de l'autre en gardant leur côté : accepté, avec le conseil « à savoir » (les fusions ne comptent pas comme un changement propre).
- Plus sévère qu'avant, exprès : un fichier renommé compte aussi sous son ancien nom ; un lot qui le renomme et un lot qui le change sont donc refusés, là où l'outil les laissait passer.
- Il faut un clone assez profond : dans un clone superficiel, l'outil a refusé à tort ce lot face à `eq/rep-t17-prises` ; réglé par `git fetch --deepen=300 origin eq/rep-t17-prises eq/paquet-49`.
- Le script a pris environ 350 lignes de plus : c'est le prix des cas de renommage et de copie défaite trouvés par les relectures.
- Aucun test de l'appli n'exerce ce script : la preuve est `scripts/bench/test_lots_ouverts.sh`, joué par le self-test.
- Les commits 3adf997ad et 8ebd9ed7e portent une ligne « Co-Authored-By » qui nomme un modèle, contre la fiche ; ni amend ni force-push : ils restent.
- Pendant sa lecture, un relecteur a créé par erreur `/scripts/bench/` (deux copies de ces scripts) à la racine de la machine jetable, hors du dépôt. Sans effet, laissé en place. Un autre a écrit puis déplacé ou effacé quelques-uns de ses propres fichiers à la racine et dans `/root`.

## Pour le portail
tests: aucun : lot du banc seul, aucun code de l'appli touché (preuve : scripts/bench/test_lots_ouverts.sh)
fichiers: scripts/bench/lots-ouverts.sh, scripts/bench/test_lots_ouverts.sh
chemin: scripts/bench/lots-ouverts.sh, contrôle des lots ouverts | test: scripts/bench/test_lots_ouverts.sh

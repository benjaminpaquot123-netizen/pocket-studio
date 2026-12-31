# Relecture REP-TUTO-7
relu : 7a0bb034dc4afd65615dc874bc3d237f44f58ea1

Le passage précédent portait sur a9adac605954d6a5ccc1a5b27f294d6a34cfdbfd ; tout ce qui suit jusqu'à la section « Relecture neuve de la fusion » vient de lui.

## Méthode
- Relecteur neuf, lecture seule. Rien n'a été compilé ni lancé : tout ce qui suit est **lu**, jamais joué par moi.
- Lu : la différence 9a8678bd63..HEAD (code, tests), la fusion 9a8678bd63 avec ses deux bases, le rapport, la fiche, les rapports des quatre sièges, la règle de gravité du banc.
- Entre 6bcf5a84b (code final annoncé) et HEAD, seuls des fichiers de `docs/` changent : vérifié.
- Deuxième passage : `git diff 1369020ce HEAD` ne touche que `rep-tuto-7-rapport.md` (15 lignes ajoutées, 1 retirée). Chaque phrase ajoutée a été comparée au code, aux sièges et à `fuse-reports.py`. « Avoué depuis » = absent du rapport au premier passage, écrit maintenant.

Pour la gravité, « grave » veut dire : l'utilisateur est bloqué, perd du travail, ou est trompé sérieusement. Le banc a une règle plus dure (plus de trois gestes = grave) : voir le constat 1.

## Constats
1. **Moyen** : `tuto/TutoController.kt:905` (`doIt`) et `:978`. « Y aller » n'amène pas au graphique quand la courbe existe déjà ; seul le bouton de besoin le fait. L'utilisateur cherche seul : 7 gestes au siège a (2e série, 230). Avoué. Le mot du testeur vaut grave (plus de 3 gestes), mais `gravity_of` le ramène à moyen, car « revu: non » : mon premier passage disait à tort « grave selon la règle du banc ». `doIt` est identique mot pour mot à la base 9a8678bd63 : ancien à la lecture, pas rejoué.
2. **Moyen** : RT6-4 en « Par partie ». Une bosse sur un tiers donne « Bravo » (a 243) ; une montée seule est refusée sans un mot (a 193, 238). Validé trop tôt d'un côté, muet de l'autre. Avoué.
3. **Moyen** : RT6-5, la consigne est encore coupée avant toute courbe. Avoué.
4. **Moyen, avoué depuis** : `ui/AppSpaces.kt:581-586`. Sous 200 dp multipliés par la taille des lettres, la pastille « ↓ n autres » disparaît, **tuto ou pas**. À 200 %, le seuil est 400 dp : tout téléphone couché y tombe. Si une tuile finit pile au bord de la page « + », rien ne dit qu'il y a une suite. L'exigence V2-013 (tout voir, ou un signe qu'il y a une suite) n'est plus garantie. Lu.
5. **Moyen à mon avis, grave pour le banc** : siège a 202, baisser les Accords de 2 dB coûte 6 gestes, « revu: oui », donc `gravity_of` garde grave. Avoué. Je reste à moyen : l'utilisateur y arrive, rien n'est perdu, et le testeur doute de son glissé simulé. Le lot ne touche pas la console : ancien à la lecture, pas rejoué.
6. **Mineur** : `ui/UnderTopBar.kt:69-83`. Debout, en très grandes lettres, la bande de lecture s'efface 12 s après un changement de tempo, sur tous les onglets. Elle revient au bout du délai, par « Annuler » ou à un message ; la feuille du tempo n'est pas perdue. Avoué.
7. **Mineur, avoué depuis** : `ui/AppRootTutoLine.kt:187-198` (`PlusFoldsTuto`). L'ouverture de « + » replie le panneau sans les gardes de l'autre appel (fin, démo, « Bravo ») : un « Bravo » ou l'écran de fin peut se replier si la place manque.
8. **Mineur** : `ui/AppRootTutoState.kt:203-214`, l'effet de 0,7 s. Pas de boucle, rien pendant une démo, un seul déplacement par bouton réglé. Un doigt posé immobile voit la page bouger (avoué). Avoué depuis : quelqu'un qui fait défiler la page à ce moment aussi, car défiler ne repousse pas le délai.
9. **Mineur, avoué depuis** : `ui/AppRootTabAudio.kt:124`, `ui/AppSpaces.kt:149`. En très grandes lettres debout, les lettres des barres de l'onglet Audio et des pistes sont plafonnées à 1,6, **hors du tuto aussi**. « Retour » n'y est plus qu'une flèche (48 dp, avec sa description).
10. **Mineur, avoué depuis** : `tuto/TutoPanel.kt:3311` (`noteLeads`). La note passe avant la consigne, en ambre, debout comme couché, et aussi à toutes les étapes d'envoi et d'automation.
11. **Mineur, avoués** : `session/SessionScreen.kt:646`, `addedHere` ne revient jamais à faux, donc retirer ou annuler une partie fait défiler ; un bouton déjà à 95 ou plus compte comme réglé (`knobsStarted`).
12. **Mineur, preuves courtes** : le test de RT6-7b change le projet par le code, pas par un doigt : « jamais sous le doigt » n'est prouvé que pour des changements rapprochés. Les tests de la bande de tempo posent l'état à la main. Le test du graphique ne joue pas « Y aller », d'où le constat 1. `RepTuto7CurveCardTest` était vert d'emblée et ne mesure qu'une hauteur (avoué).

### Cherché, rien trouvé
- Plantage, projet perdu, étape infranchissable, boucle sans fin : `NEXT_PART_WAIT` borne l'attente de la partie suivante.
- État resté dans `TutoHints` : `nextPart` n'est pas vidé par `close()`, mais l'écran exige un tuto actif et la valeur est réécrite à chaque étape.
- `curveAway`, `curveOf`, `nextPartOf`, `TutoKind.requires` : corrects à la lecture.
- Tests affaiblis : aucun. `exact = true` se justifie (la ligne repliée cite le même bouton) ; L31 et `SimuConsignesTest` sont plus durs qu'avant.
- Fusion 9a8678bd63 : un seul conflit, `ui/AppRootTracks.kt`, résolu du côté 8d251b2a97 ; rien de perdu à la lecture.
- Rouge avant vert : bon ordre pour les 8 couples. Les 28 fichiers hors sièges sont tous dans la liste du rapport.
- Dépôt public : ni secret, ni audio, ni lien, ni nom de modèle dans les lignes ajoutées, d'après une recherche par mots. Les messages de commit portent le lien de session prévu par l'attribution.

### Le rapport face aux sièges
Les erreurs et les oublis du premier passage sont corrigés. Contrôle des phrases ajoutées :

La mention « graves neufs: 0 » est maintenant expliquée (aucun grave apporté par le lot), avec la réserve « aucun n'a été rejoué sur la base » : juste.

- 202 grave pour le banc, 230 moyen au plus par `gravity_of` : juste. Dans `mixer/`, seul `AutomationCard.kt` change depuis 9a8678bd63, et `doIt` ne change pas : vérifié.

La phrase d'entrée, inexacte au passage précédent, est corrigée : deux constats du siège a dépassent 3 gestes, dont un seul que la fusion du banc garde grave (202). La règle de `GABARIT-FICHES-V3.md:105` est citée. Juste.

La section Pré-vol cite huit preuves de rouge sans ligne de constat. Les huit commits sont ancêtres de 9a8678bd63, mais tous par la seule base 8d251b2a97, aucun par d59f1528b7 : « viennent des deux bases » est inexact, sans conséquence. Le lot n'ajoute aucun fichier dans `rouges-constates/` : vérifié. Je n'en ai rejoué aucune, donc je n'en atteste aucune. Que ces refus tombent à l'entrée des bases se tient, mais je n'ai pas lancé le pré-vol.

- `corrige:` : le rapport dit maintenant que RT6-4 et RT6-5 sont « encore là » pour le siège a, et que RT6-6 ne tient que par les boutons de besoin. Juste.
- Les quatre oublis y sont, conformes aux sièges : « Fa » (geste 10, 2 gestes), la pompe (journal, 93 à 97 : 4 glissés et 1 touche, soit 5 gestes), « Garde-le léger », œil neuf q9 (a 251 et b 155).
- Les cinq constats de relecture recopiés (`AppSpaces.kt:581`, `AppRootTutoLine.kt:187`, `AppRootTutoState.kt:203`, `TutoPanel.kt:3311`, barres plafonnées) : lignes justes, gravités inchangées, tous absents de la base 9a8678bd63, donc bien des effets du lot.

## Point par point
- RT6-1 : **en partie**. La tuile se voit et s'ouvre (test) ; le signe de suite est perdu, hors tuto aussi (constat 4).
- RT6-2 : **tenu**, par test.
- RT6-4 : **en partie**. Tenu sur le morceau, pas en « Par partie » (constat 2).
- RT6-5 : **en partie** (constat 3).
- RT6-6 : **en partie**. Tenu par les boutons de besoin, pas par « Y aller » (constat 1).
- RT6-7a : **tenu**, par test et par les deux sièges.
- RT6-7b : **tenu**, par test et par le siège a ; limites au constat 8.
- RT6-8 : **tenu**.
- RT7-1 : **tenu**, par test seulement, pas par un siège.
- RT7-2 : **tenu**, par test ; le cas exact n'a pas été vu par un siège.

## Pas vérifié
- Aucun test, aucune capture, aucune CI rejoués : « vert » repose sur le rapport.
- L'ancienneté de 230 et 202 à l'écran : il faudrait les rejouer sur 9a8678bd63.
- Le constat 4 à l'écran : il faudrait la page « + » couchée, à 200 %, hors tuto.
- L'effet de 0,7 s sous un vrai doigt, sur un téléphone.

Le passage précédent concluait à aucun bloquant et aucun grave.

## Relecture neuve de la fusion avec le paquet 55 (2026-12-31)
Relecteur neuf, lecture seule : rien n'a été compilé ni lancé, tout est **lu**. Fusion 7a0bb034dc, parents 767d357ecb (le lot) et 4cb6fbbcb2 (le paquet).

### Contrôlé
- Un seul fichier diffère des deux parents à la fois : `scripts/bench/garde-classes.txt`. Les quatre lignes `RepTuto7*` et les quatre lignes du paquet y sont. Tout autre fichier est identique à l'un des deux parents.
- Fichiers du lot : aucun n'a été changé par le paquet depuis les bases communes (d59f1528b7 et 8d251b2a97). `AppRootTracks.kt` est identique chez les deux parents. Le lot n'ajoute ni ne change aucun texte i18n.
- Dépendances : le code du lot n'appelle rien des principaux écrans changés par le paquet (barre de prise, bibliothèque, clavier flottant, potards), et les fichiers changés par le paquet ne citent aucun des noms du tuto ou des barres cherchés. Pas de déclaration en double parmi les fonctions neuves du lot. Les trois phrases retirées des catalogues par le paquet ne sont plus dans le code Kotlin.
- Tests : aucun fichier supprimé face à l'un ou l'autre parent, aucun `@Ignore`, `assume` ni saut ajouté. Les cinq tests existants que le paquet a changés suivent un comportement voulu, écrit dans le test, ou deviennent plus précis ; `CountWordsTest` y gagne deux phrases permises. `CountWordsTest.kt` et `scripts/bench/test_portes_bases.py` sont ceux du paquet, à l'identique.
- Aucun lien symbolique ni fichier audio ajouté ; aucun secret trouvé par recherche de mots.
- Entre a9adac6059 et 767d357ecb : un seul commit, qui ne touche que ce fichier de relecture.

### Pas contrôlé
- Compilation, tests, captures et sièges sur la tête fusionnée.
- Le code du paquet n'a pas été relu pour lui-même : seulement ce qui pouvait toucher le lot. Une partie de ses différences a été parcourue, pas lue ligne à ligne.
- L'effet à l'écran des deux côtés réunis, par exemple l'en-tête du clavier flottant (`synth/FloatingKeyboard.kt:134`, changé par le paquet à toutes les tailles) sous l'étape des boutons du tuto.

### REP-TUTO-6
Son code a été lu dans son état final, tel qu'il est dans la fusion, pas commit par commit : règles du tuto (`TutoChecks.kt`, `TutoKind.kt`), ajout des parties, courbe, page « + », onglet Audio, panneau. Pas de défaut bloquant ni grave. Un défaut mineur que la relecture de REP-TUTO-7 n'avait pas relevé (constat 1 ci-dessous). Ses autres limites sont déjà aux constats 1 à 4, 7 et 9 à 11 du passage précédent, ou avouées dans son rapport.

### Constats
- **Bloquant** : aucun.
- **Grave** : aucun.
- **Moyen** : aucun neuf. Les moyens du passage précédent restent, la fusion n'y change rien.
- **Mineur**
  1. `app/src/main/java/com/pocketstudio/app/session/SessionScreen.kt:662` (REP-TUTO-6). À l'étape du tuto qui pose les parties, si l'écran ne peut pas montrer à la fois la partie ajoutée et le bouton de la suivante, la page ne va plus à la partie ajoutée. Sur un écran bas, on peut donc toucher « + » sans voir la ligne qui vient d'arriver. L'ancienne règle « une partie hors de vue passe d'abord » (Tour 8, R) cède ici. C'est voulu et écrit dans le code, mais absent du rapport. Hors de cette étape, rien ne change.
  2. `scripts/bench/garde-classes.txt:42` : seules les classes `RepTuto7*` y sont. Les classes `RepTuto6*` n'y sont pas : le pré-vol par cette liste ne les joue pas, il faut les demander.

### Tests à jouer en plus, sur la tête fusionnée
- `*RepTuto6*` (application et project-model), `*RepTuto7*`, `*L31PlusTilesSeenTest`, `*SimuCma47EtatsTest`, `*SimuConsignesTest`.
- Mêmes écrans vus par les deux côtés : `*RepEtage1cAudioBigTextTest`, `*Cma89RecordStaysPutTest`, `*RepRestesEcransNotice*`, `*T1811BarsTest`, `*P06ClavierTest`, `*T1817KitTest`, `*L31GuideMelodyInReachTest`.
- `*Tour9AddKeepsPlaceTest`, `*T9S4AddButtonsStayTest`, `*F14AddPartsInARowTest` pour le constat 1.

Verdict : 0 bloquant, 0 grave

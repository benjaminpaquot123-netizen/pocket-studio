# Relecture neuve : lot C18T-26

relu : d54b796fc465abbc79121da1474f1045ae9d20bb

## Relecture à la porte du paquet 50
Tête d54b796fc4, comparée à l'intégration 61c819afe5, entièrement contenue. Lecture seule : aucun test joué par cette relecture.
- Fusion d'absorption refaite à blanc : résultat identique. Aucun marqueur de conflit, 91 zones de textes, chacune une fois.
- Catalogues des 14 langues : fichiers valides, aucune clé en double, aucune phrase perdue, vidée ou changée face à l'intégration. Les 8 phrases par langue disparues du lot ont été retirées par l'intégration ; plus aucun code ne s'en sert.
- Code de l'appli et du modèle relu en entier (bouton Auto, Pad Live, modes des pads) : rien du travail de l'intégration n'est défait, rien n'est ajouté deux fois, aucune clé de texte manquante.
- Détail : « Annuler » ne remet pas la marque d'un coup tenu, gardée en mémoire seulement (déjà noté avant).
- Détail : les anciennes feuilles du Live règlent la durée par un autre chemin que le nouveau (déjà noté avant).
- Liste des fichiers exacte, hors rapport et relecture. Aucun secret, son ni lien symbolique repéré.

## Relecture d'avant l'absorption
relu alors sur f818d1db125eae9a1c78b4d1da235ad9668f5eb4

## Relecture à la porte du paquet 50

- Lu : fusion `f818d1db12` (lot `afe07c6cba` + paquet `47eb06370f`) et code propre du lot (`eaf28b9fb5..afe07c6cba`). Lecture seule, aucun test joué.
- Fusion refaite : un seul conflit, `PadLiveScreen.kt`. `SOUNDS_LAND_MS` puis `padWithRoom`, une fois chacun, dans l'ordre du paquet. Rien d'autre n'a bougé.
- Textes : 14 langues valides, aucune phrase perdue, 91 zones une fois chacune. Aucun secret, son ni lien symbolique vu dans les ajouts.
- Code propre du lot : les fonctions appelées existent avec la bonne forme, le moteur audio n'est pas touché. Rien de bloquant ni de grave trouvé.
- Ordre d'entrée : le lot ne repose pas que sur 39, 40, 64 et 73. Il porte aussi 13, 14, 19, 20, 21, 31, 36, 48, 51, 58, 59, 61, 67, 75, 92 et 93, tous absents du paquet (464 fichiers d'écart, moteur compris). Il doit entrer après eux ou avec eux.
- Le code de ces lots n'est pas relu ici.
- Il les porte à des têtes plus anciennes. Pour 20, 21, 39, 40, 51, 64, 73 et 75, le code n'a pas changé depuis, hors catalogues. Fusion à blanc avec les têtes du jour de 13, 20, 21, 36, 39, 40, 48, 51, 64, 73, 75 : aucun conflit hors catalogues ; avec 31 : aucun conflit.
- Il retire l'ancien test que le lot 31 rend rouge : les faire entrer ensemble règle ce rouge.
- Détails : « Annuler » ne rend pas la marque du coup tenu ; les anciennes feuilles du Live évitent `setBeats` ; `RepPadliveMessageTest.kt:146` mesure une phrase que l'appli ne dit plus ; rapport et relecture absents de la ligne des fichiers.

## Relecture d'avant l'absorption
relu alors sur cd87835ffa363afa7307873e06d370ad547d6eb3

## Méthode

Lecture seule, par un relecteur qui n'a pas écrit le lot. Rien n'a été rejoué : ni test, ni compilation, ni script. Ce qui suit est lu dans le code, jamais mesuré ni entendu.

Lu : la fiche, `docs/decisions/c18t-26.md`, tout le diff du lot (eaf28b9f → 03b7f0c67), les tests neufs, les 14 traductions, et par tranches les appelants : `RhythmViewModel.kt` (lancement et arrêt des pads, ▶, prises), `AppRoot.kt` (contrôleur MIDI, écran courant), `NameField.kt`, `NativeEngine.kt`, `ClipLauncher.cpp` et la file de commandes d'`Engine.cpp`.

Le rapport du lot n'existait pas encore au moment de cette lecture.

## Défauts (premier passage, sur 03b7f0c67 ; leur suite est au second passage)

1. **Bloquant (règle, pas panne)** : un ancien test est supprimé dans un fichier hors de la liste. `app/src/test/java/com/pocketstudio/app/padlive/RepT17PadliveStillPadsTest.kt`, méthode `thePadsOnlyGrowWhilePlusFolds`, retirée par cdef0579. Depuis : **corrigé** sans toucher au code, par l'accord du chef (sa consigne ordonne ce retrait) et la ligne datée de `docs/decisions/c18t-26.md` qui cite l'ancien texte.
   - La fiche interdit « Tout autre fichier » que ses fichiers permis. `docs/DECISIONS.md:2184` dit ce test « gardé ». Ni le message du commit ni `docs/decisions/c18t-26.md` ne parlent du retrait, et aucun accord du chef n'a été trouvé dans le dépôt.
   - Sur le fond, le retrait se défend. Ce test veut la ligne des deux prises absente à 360 × 780 en texte à 130 % ; `C18t31PadLiveCoucheTest#theLineDoesNotFlashWhilePlusFolds`, déjà dans la base, la veut présente à la même taille. Les deux ne peuvent pas être verts ensemble, et le second vérifie aussi que les pads ne font que grandir. `docs/audits/ultra/c18t-31-rapport.md:81` demandait au chef de le retirer ou de le réécrire.
   - Pour lever : l'accord du chef et une ligne datée qui cite l'ancien texte, ou remettre le test et signaler le rouge au chef.

2. **Grave** : une rangée coupée en morceaux peut partir décalée d'une mesure. `PadLiveController.kt:213-215`, avec `ClipLauncher.cpp:176-178`. Depuis : **corrigé** par aff739db (un seul ordre pour toute la rangée).
   - Scénario : lecture arrêtée, rien ne sonne. Dans une rangée, les pads 1 et 2 sont dans le même groupe « un seul à la fois », les pads 3 et 4 sont libres. On touche le ▶ de la rangée. Deux commandes partent : [1], puis [3, 4]. La première remet l'horloge à zéro et le pad 1 part tout de suite. Si le moteur a rendu un bloc entre les deux, l'horloge a avancé et la seconde vise la mesure suivante : les pads 3 et 4 entrent une mesure après.
   - Entre les deux commandes, `launchLiveRow` note les touches et démarre le service de lecture (`RhythmViewModel.kt:1034-1041`, `1070-1077`), ce qui allonge l'intervalle. La fréquence sur un téléphone n'est pas mesurée.
   - Avant le lot, une seule commande partait et la rangée démarrait ensemble : c'est une régression, sur le cas même de C18-live-61. Lecture en marche, le risque se limite à une barre de mesure tombant entre les deux commandes.
   - Les tests neufs regardent quels pads sont demandés, pas l'instant où ils partent.

3. **Mineur** : l'échec d'un pack peut être effacé avant d'être lu. `PadLiveController.kt:372` puis `:316`. Scénario : projet « Live » de l'accueil ; un pack se prépare sur la page B, on ouvre la page C encore vide, le pack de B échoue. Le remplissage de C démarre aussitôt et `loadPack` vide le message ; si C réussit, rien n'a été dit.

4. **Mineur** : une longueur choisie à la main peut se perdre. `PadLiveController.kt:276-295` : `heldHits` n'est jamais remis à zéro. Scénario : un Coup passe en « Tenir », puis en « Boucle » (une mesure) ; on choisit « 1 temps » ; on repasse en « Tenir », puis en « Boucle » : la boucle dure de nouveau une mesure.

5. **Mineur** : la note de ▶ promet parfois une rangée qui ne part pas. `PadLiveScreen.kt:291` et `PadLiveController.kt:149`. Scénario : un Coup résonne encore, on touche ▶. La note annonce la première ligne qui a une boucle, car elle ignore les Coups ; `play()`, qui les compte, ne la lance pas. Le comportement est ancien, la phrase est neuve.

6. **Mineur** : un pack automatique qui a échoué peut être relancé seul, contre la décision écrite. `PadLiveController.kt:372` et `fillShownPage`. Scénario : la page B se remplit, on va sur C puis on revient sur B avant la fin ; si le pack de B échoue, il est relancé une fois.

## Constats (premier passage)

« Tenu » veut dire : le code lu répond à la phrase de la fiche. Rien n'a été constaté sur un téléphone.

- C18-live-61 : non tenu en entier. Un seul pad par groupe part et le ■ suit, mais la rangée peut se décaler (défaut 2).
- C18-live-58 : tenu, sauf le détour du défaut 4.
- C18-live-63 : tenu.
- C18-live-48 : tenu.
- C18-live-49 : tenu.
- C18-live-98 : tenu.
- C18-live-50 : tenu, sauf quand une autre page attend son pack (défaut 3).
- C18-live-117 : tenu. Le pack « Fête » reste à part, comme la décision le dit.
- C18-live-33 : tenu.
- C18-live-32 : tenu. `AppRoot.kt:1893` compte bien Pad Live comme écran de direct, donc le ● du contrôleur y arrive.
- V1-007 : tenu selon la décision du chef (le comportement reste, la note et l'aide changent), avec la réserve du défaut 5.
- C18-live-60 : tenu.
- C18-live-64 : tenu.
- C18-notes-19 : tenu.
- V1-181 : tenu pour la part de `PadLive.kt`. Les projets déjà enregistrés gardent leurs noms, comme la décision le dit.
- Traductions : 14 langues présentes, aucun faux sens vu.

## Second passage : corrections 88042810 (rouge) et aff739db (vert)

Lu dans les commits, rien rejoué. Le moteur a été suivi commande par commande (`toggle`, `launchRow`, `stopSlot`, `render`), y compris avec un bloc audio entre deux commandes.

1. Bloquant 1 : **corrigé**, levé par l'accord du chef et la ligne datée, sans changement de code. La consigne d'ouverture du lot autorise bien ce fichier et ordonne ce retrait ; la dernière ligne de `docs/decisions/c18t-26.md` est datée, cite l'ancien texte de `docs/DECISIONS.md` et nomme les deux tests qui remplacent. La consigne demande aussi d'écrire ce remplacement dans le rapport et d'y dire ces deux tests verts : pas encore vérifiable ici.
2. Grave 2 : **corrigé** par aff739db. Un seul ordre part pour la rangée : tous ses pads reçoivent le même départ. Le pad laissé de côté est éteint, qu'il attende encore ou qu'il ait déjà démarré ; dans ce cas il n'a joué qu'à volume nul, au début d'une montée de 2 s, et ses réglages reviennent ensuite. Le test neuf prouve l'ordre unique et les réglages rendus, pas le son du moteur.
3. Mineur 3 : **tenu**. Un remplissage automatique n'efface plus le mot d'échec.
4. Mineur 4 : **tenu** pour le scénario décrit ; voir le défaut neuf 8 pour « Annuler ».
5. Mineur 5 : **tenu**. ▶ et sa note ignorent tous deux un Coup qui résonne.
6. Mineur 6 : **tenu**. Revenir sur la page en cours de remplissage n'en redemande pas un second.

### Défauts neufs

7. **Mineur** : `PadLiveController.kt:222` (`muteForRow`). Un pad laissé de côté, arrêté juste avant mais dont la fin longue s'éteint encore, est « éteint » pour le moteur : son volume passe à zéro. Si un bloc audio passe avant `outOfRow`, cette fin a un trou très bref. Scénario : pad 2 avec un relâchement de 3 s, on l'arrête, puis on touche aussitôt le ▶ de sa rangée où le pad 1 est du même groupe.
8. **Mineur** : `PadLiveController.kt:301`. La marque du Coup est effacée en quittant « Tenir », mais « Annuler » ne la rend pas. Scénario : Coup, « Tenir », « Boucle », « Annuler » (retour à « Tenir »), puis « Boucle » : la boucle dure un temps au lieu d'une mesure.

### Constats qui changent

- C18-live-61, C18-live-50 et V1-007 : tenus, sans réserve.
- C18-live-58 et C18-live-63 : tenus, sauf le détour par « Annuler » du défaut 8.

## Troisième passage : corrections d360b443 (rouge) et 5eb4c70d (vert)

Lu dans les commits, rien rejoué ; les chemins ci-dessous sont suivis à la main dans `setMode`.

- Défaut 7 : **tenu**. Le volume du pad laissé de côté ne bouge plus, sa fin de son reste entière. S'il démarre avant `outOfRow`, la montée de 2 s le garde presque muet (environ 1 % après 20 ms), puis il s'éteint en 5 ms.
- Défaut 8 : **tenu** pour le scénario décrit. Il reste un détour plus long (défaut 10).
- Mineur 4 : **tenu** pour son scénario, mais la même perte revient par « Coup » (défaut 9).

### Défauts neufs

9. **Mineur**, ramené par 5eb4c70d : `PadLiveController.kt:299-301`. Coup, « Tenir », « Boucle », on choisit « 1 temps », « Coup », « Tenir », « Boucle » : la boucle dure une mesure au lieu du temps choisi. En revenant de « Coup » avec une longueur retenue, aucune des deux branches ne s'applique et la vieille marque reste. Dans aff739db, ce chemin gardait 1 temps.
10. **Mineur**, déjà là dans aff739db : même endroit. Coup, « Tenir », « Boucle », « Tenir », « Annuler » deux fois (retour au premier « Tenir »), « Boucle » : 1 temps au lieu d'une mesure.
11. **Mineur**, déjà là avant ces corrections : `PadLiveController.kt:295`. Coup, « Tenir », on choisit « 1 mesure » puis « 1 temps » dans la feuille, « Boucle » : une mesure au lieu du temps choisi.

### Constats qui changent

- C18-live-58 et C18-live-63 : tenus, sauf les détours 9, 10 et 11.

## Quatrième passage : corrections 29927f5a (rouge) et 0cf629ea (vert)

Lu dans les commits, rien rejoué ; les scénarios sont suivis à la main dans `setBeats` et `setMode`.

- Défauts 9, 10 et 11 : **tenus**.
- Mineur 4 et défaut 8 : toujours **tenus**.

### Défauts neufs

12. **Mineur**, `PadLiveController.kt:291` : « Annuler » ne rend pas la marque retirée par « 1 temps ». Coup, « Tenir », « Boucle », « 1 temps », « Annuler » deux fois (retour au premier « Tenir »), « Boucle » : 1 temps au lieu d'une mesure. Ce chemin donnait une mesure dans 5eb4c70d.
13. **Mineur**, `AppRoot.kt:3304` et `3491` : la feuille des pads de l'ancien écran Live et celle de la session règlent les mêmes pads sans passer par `setBeats`. Dans Pad Live : Coup, « Tenir », « Boucle » ; dans l'une de ces feuilles : « 1 temps » ; retour dans Pad Live : « Tenir », « Boucle » : une mesure au lieu du temps choisi. Ce chemin gardait 1 temps dans 5eb4c70d.

Les tests neufs appellent `padLive.setBeats` directement : aucun ne prouve le branchement de `PadLiveRoute.kt:148`, qui est juste à la lecture.

### Constats qui changent

- C18-live-58 et C18-live-63 : tenus, sauf les détours 12 et 13.

## Cinquième passage : le rapport

Lu : `docs/audits/ultra/c18t-26-rapport.md`, face au code de 0cf629ea, aux tests, à `docs/decisions/c18t-26.md` et aux sorties de la garde et du self-test. Rien rejoué.

À corriger, tout est mineur :

- **Faux**, ligne 81 : « Les `CaptureMatrix*` […] n'ont pas été rejouées en entier depuis » (cdef0579). La ligne 84 les dit rejouées sur aff739db. L'une des deux est fausse.
- **Inexact**, défaut 13 : il manque la condition. Seul un pad « Coup » déjà passé par « Tenir » puis « Boucle » dans Pad Live est touché, pas une boucle ordinaire.
- **Manque**, ligne « fichiers: » : `docs/decisions/c18t-26.md`, modifié par le lot. `pre-vol.sh` excepte `docs/`, donc rien ne bloque.
- **Manque**, clés orphelines : `RepPadliveMessageTest.kt:146` cite encore « ▶ joue la musique du projet… Touche un pad pour le lancer. », que l'appli ne dit plus. Ce test mesure donc une phrase morte ; la clé retirée des traductions, il la mesurera en français partout.

Justes : défaut 12 ; noms des tests et des classes, chemins, autres fichiers ; test retiré ; rouges hérités ; 13 clés dont 11 d'avant le lot ; garde (48 classes, 757 tests, 0 rouge, langues rouge pour le seul I18nCatalogTest) ; self-test (401 verts, 0 rouge, 168 sautés), joué sur un code identique à 0cf629ea hors `docs/`.

Non vérifiés, faute de sortie retrouvée : les totaux 677, 1152 et 656 tests, les rouges comptés par correction (seulement cohérents avec les tests ajoutés) et les valeurs mesurées sur le ClipLauncher (le programme existe, pas sa sortie).

Relu dans le rapport commité (cd87835f) : les quatre points sont **tenus**. Ce commit n'ajoute que le rapport ; le code est celui de 0cf629ea.

Verdict d'alors : 0 bloquant, 0 grave

Verdict d'alors : 0 bloquant, 0 grave

Verdict : 0 bloquant, 0 grave

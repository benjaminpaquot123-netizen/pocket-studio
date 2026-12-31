# Relecture T18-14
relu : dac443de8f56c629775895ae1e78972c43a6b3f1

Avant la fusion avec le paquet 55, la fusion de relais du paquet 54 avait été relue sur 82d992d1c9131b485de6eb50dd4ec252212a6d94.

Avant le relais du paquet 54, le lot seul avait été relu sur 276c1a8a10b1a104cddf15cd54345e4ee99bc3d7.

Méthode : lecture seule du code propre au lot (aa65d93999..HEAD, premier parent, sans les fusions), des tests T1814* et TutoSocleTest, du rapport, des décisions et des deux rapports de sièges ; comparaison par script des textes des 14 langues ; affirmations relues dans les écrans texte. **Aucun test lancé** : « tenue par ses tests » veut dire que le test, lu, prouve la phrase ; son résultat vert est celui que dit le rapport. Les images des sièges ne sont pas commitées : non vues.

## Constats
1. **Moyen** (avoué, « Restes ») · `app/src/main/java/com/pocketstudio/app/tuto/TutoController.kt:1175`. Au mix, « Poser ce qui manque » écrit « Posé : … » ; « Accords » est baissé ; la suite automatique ne remplace que la ligne « Glisse vers le bas… », donc le panneau garde « Posé : … » et ne nomme pas « Mélodie » (couché, 107, 108). « Y aller » débloque (113). L'étape reste faisable.
2. **Mineur, corrigé** dans 276c1a8a10 · `docs/audits/ultra/t18-14-rapport.md:153`. Le rapport ne disait pas que le banc a jugé les deux missions « partielles ». La ligne ajoutée est exacte, comparée aux deux `mesures.json` : couché, 39 étapes, 10 chapitres sur 16 ; debout, 19 étapes, 4 chapitres sur 13, comptés en Facile ; fin d'un tuto pas vue. Ce commit n'ajoute que cette ligne : le code relu est celui de a6e4da1ece.
3. **Mineur** (fragilité, aucun cas observé) · `app/src/main/java/com/pocketstudio/app/ui/AppRootTutoState.kt:300`. L'attente « tant que l'anneau défile » n'a pas de durée limite. Les deux compteurs (`learn/Spotlight.kt:243-301` et `739-751`) redescendent aussi en cas d'annulation, et l'attente s'arrête quand l'étape change : pas de boucle trouvée. Un futur oubli de décompte laisserait seulement le curseur non placé.
4. **Mineur** (avoué) · `app/src/main/java/com/pocketstudio/app/ui/AppRootTutoState.kt:262-281`. Piano roll défilé par l'utilisateur, puis panneau qui change de hauteur : s'il reste moins de 40 dp de rangées, la page se remet en place. `synth/PianoRoll.kt` le faisait déjà. Au mix, la page déplacée par l'utilisateur est respectée (`learn/Spotlight.kt`, `faderOverThePanel`).
5. **Mineur** (tests seulement) · `app/src/main/java/com/pocketstudio/app/tuto/TutoPanel.kt:345`. `TutoHints.reset()` n'efface ni `stripAsked` (l. 213) ni `kitSeen` (l. 216). L'appli ne l'appelle pas et `kitSeen` se remet à faux en quittant l'étape (l. 1445) : seul un test pourrait hériter de l'état d'un autre.
6. **Mineur** (avoué, au chef de trancher) · 37 commits sur 37 portent un lien de session privé dans un dépôt public. Aucun secret, mail ni nom de modèle trouvé dans les messages et les ajouts du lot ; aucun audio ni image.

Cherché sans rien trouver : plantage, geste volé, projet modifié ou perdu, étape infranchissable ou réussie à tort. Langues : mêmes clés dans les 14 langues, aucun paramètre perdu, aucune valeur vide ou restée en français ; notes corrigées justes (dix consignes de sept tutos). Offset : la consigne, « Montre-moi » et le contrôle demandent les mêmes coups dans les quatre tutos concernés. Fichiers : hors de la liste du rapport, seulement lui-même et les pièces des sièges.

## Phrases d'acceptation
1. V2-102, cases en paysage : **en partie**. Tenue par ses tests à 100 et 130 % ; à 200 % les cases restent cachées (avoué).
2. V2-101, consigne entière : **tenue** (tests à 100, 130, 200 % ; couché, 60, 61).
3. V2-157, carte des parties : **tenue** (tests aux trois tailles ; couché, 69).
4. V2-154, doigt de « Montre-moi » : **en partie**. Cases (couché, 8 à 10), « Coupure » (62 à 64), lead et volume (tests) ; pas de doigt sur le piano roll, « Reverb » ni « Tempo » (avoué).
5. V1-023, case à adoucir : **tenue** (tests ; debout, 11, 14, 24, 25, 28, puis « Réussi » en 30).
6. V2-103, chaque coup décalé : **tenue** (tests ; debout, consigne encore là en 51, 54, 61, « Réussi » en 63).
7. V2-159, tuto fini relu : **tenue par ses tests seuls**, pas vue en siège.
8. V2-104, pointillés sur la note nommée : **tenue** (test d'octave ; debout, Ré1 en 87). Les tests de vue mesurent des rangées, pas les pointillés (avoué).
9. V2-098, carte du kit : **tenue par ses tests seuls** sur le code final ; catalogue injoignable en siège (avoué ; debout, 1, 2).
10. V2-097, « Acid 303 » : **tenue par ses tests seuls**, pas vue en siège.
11. p01a-D13, ligne « Mesure » : **tenue** (tests ; debout, 109, 113, 114). Réserve avouée : kick à 130 %, définitions repliées sans « Lire la suite ».

## Affirmations vérifiées dans les écrans texte
Couché, exactes : doigt sur les cases (8 à 10) ; « Quitter le tuto » au bout de la liste (31) ; « Exemple passé sans l'écouter. » à la place de la consigne (35, 37, 46) ; huit pointillés, grille vide (44) ; « Montre-moi » absent (60) puis revenu (61) ; « Coupure » de 65 à 35 (62, 64) ; carte (69) ; « Les effets » 0/2 (71) puis coché (100) ; consigne passée à « Mélodie » au premier passage (79 à 89), « Réussi » (90) ; « Déjà fait ! » (95) ; « Posé : … » (107, 108, 111), « Mélodie » après « Y aller » (113).
Debout, exactes : pas de carte du kit (1, 2) ; « Encore 2 cases » (11, 13, 14, 24, 25), « Encore 1 case » (28) ; « Réussi » (30, 63, 90) ; Ré1 et Do1 au clavier (87, 92), Ré4, La3, Fa3 (98) ; passage en Simple vu en 102 ; « Lire la suite » et « Réduire » (108 à 114) ; « Reprendre le tuto » (125).
Nombre d'écrans : 115 et 125, exact.
Fausse : aucune trouvée. Incomplète : plus aucune ; le résumé des sièges l'était, il est complété (constat 2).

## Fusion de relais du paquet 54, relue par un relecteur neuf

### t18-14 : relecture de la fusion posée sur eq/t18-13 et eq/p-39
Tête lue : `82d992d1c9131b485de6eb50dd4ec252212a6d94` (parents `13e87287d897c1cb1170cece868967dcc2ee4da0` et eq/p-39 `1202f2e2b10fb52b45ebfb3074849ee492353e31`) ; elle n'ajoute que docs/audits/ultra/p-39-relecture.md. Ancienne tête, lue en détail ci-dessous : `13e87287d897c1cb1170cece868967dcc2ee4da0` (parents `3b42e9a7c9` et `65c0079f14` = eq/p-39, qui porte déjà `994ba92724` (eq/t18-13, 16 lots))

Lu et vu :
- Un seul conflit, CutScreen.kt : identique à la version de `6a07889175` (diff vide), avec `if (!CutHand.undo()) takeBack()` dans AutoRow ; les apports du train y sont (SendBar, CappedText, `whereToSee` internal). C'est aussi le seul fichier de code changé des deux côtés.
- Parents conformes. Textes : JSON lisibles, aucune clé en double dans un fichier, mêmes clés d'une langue à l'autre dans les fichiers changés, chaque fichier inscrit une fois dans I18n.kt.
- Format de projet `FORMAT_VERSION = 1` des deux côtés ; aucun lien symbolique, aucun fichier audio, aucun marqueur de conflit ; recherche de secrets par motifs (jetons, clés privées, mots de passe) dans les lignes ajoutées : rien.
- Déclarations retirées ou changées d'un côté et noms employés de l'autre (par script, puis relus) : aucun appel cassé vu ; les paramètres ajoutés ont une valeur par défaut.
- Anciennes clés « La boucle est pleine (%d notes)… » (c18t_91.json) et trois phrases de copie de mesure (c18t_54.json) disparues : retirées par le train, plus employées dans le code fusionné.
- Le lot remplace les ↶ ↷ locaux par `barHistory` / `CutHand` : aucun reste de `topUndo` / `topRedo` appelé par le train.
- Dernière relecture du lot : `276c1a8a10` ; après elle, un seul commit, sa relecture, aucun code.

Constats :
- bloquant : aucun ; grave : aucun.
- mineur : docs/audits/ultra/rep-restes-notes-rapport.md:6, une espace en fin de ligne, sans effet.
- déjà avoué par la relecture du lot, pas dû à la fusion (non compté) : moyen, TutoController.kt:1175, « Posé : … » reste affiché au mix.

Pas vérifié : aucune compilation, aucun test, aucun Gradle ; la recherche d'appels cassés est textuelle, seul le compilateur la prouve ; le rendu des écrans et les captures ; la fin de PianoRoll.kt, NoteEdits.kt, TutoPanel.kt, TutoController.kt, TopBar.kt et UnderTopBar.kt pas lus en entier ; les plafonds d'ArchitectureRulesTest et de GestureBudgetTest, changés par le lot, contre le code fusionné ; le balayage du tuto.

Verdict : 0 bloquant, 0 grave

## Relecture neuve de la fusion avec le paquet 55 (2026-12-31)
Commit lu : `dac443de8f56c629775895ae1e78972c43a6b3f1`, parents `ab2dff43c9` (le lot) et `039e2c1b41` (le paquet 55). Lecture seule : **aucun test, aucune compilation lancés**.

### Contrôlé
- Fusion : `git show --cc` sans morceau à conflit, `--remerge-diff` vide. Chaque fichier est mot pour mot celui d'un des deux parents ; aucun fichier de l'un ni de l'autre n'a disparu ; aucun marqueur de conflit.
- `RhythmScreen.kt` : contre le paquet, il ne reste que les ajouts du lot (cases « à adoucir ») ; rien du paquet n'y manque.
- Barre du haut, bande de lecture, barre du pouce (`TopBar.kt`, `UnderTopBar.kt`, `PlayStrip.kt`, `ThumbBar.kt`) : aucun écart entre le lot et la fusion.
- « Montre-moi » : le paquet ignore les images suivantes quand un changement coupe la démonstration (`rhythm/RvmGuide.kt`, `demosLeft`), jusqu'à l'appel de fin. `tuto/TutoController.kt` fait cet appel à la fin, à l'arrêt et à l'interruption (l. 1014 à 1072), et le lot n'y touche pas.
- Mix : le paquet écrit le niveau sur deux lignes et ajoute une note de courbe sous les volumes (`mixer/SimpleMix.kt`). Le lot vise le curseur par ses repères `mix_fader_`, `mix_pad_fader_` et `volume_`, tous encore là ; il ne lit pas le texte du niveau.
- Écrans visés par le tuto : aucun repère de test perdu. Aucune étiquette retirée par le paquet n'est citée entre « » par un tuto.
- Textes : JSON lisibles, aucune clé en double dans un fichier, `t18_14` inscrit dans `I18n.kt`. Les 3 500 textes relevés dans les tutos ont leur clé complète dans chaque langue. Les clés disparues ne servent plus dans le code.
- Tests : aucun retiré ni sauté par la fusion. `CountWordsTest` et `scripts/bench/test_portes_bases.py` sont ceux du paquet. Dans `TutoSocleTest`, le lot inverse une attente (un seul coup décalé sur deux ne réussit plus) : c'est V2-103, voulu, et le cas des deux coups décalés est ajouté.
- Aucun lien symbolique, audio, archive ni clé ajouté ; recherche de secrets par motifs : rien.

### Pas contrôlé
- La compilation : l'accord des appels entre les deux côtés est cherché par texte, seul le compilateur le prouve.
- Le rendu : captures, hauteur du mix, clavier flottant et page « Ma voix » en très grandes lettres sous le panneau du tuto, balayage du tuto.
- Les gros fichiers du paquet sans lien vu avec le tuto (`record/RecordBar.kt`, `padlive/`, `library/`, `midi/`) : pas lus en entier ; ils sont identiques à ceux du paquet.
- La justesse des traductions, et les constats du lot ci-dessus, non rejoués.

### Constats
- Bloquant : aucun.
- Grave : aucun.
- Moyen : aucun dû à la fusion.
- Mineur : espaces en fin de ligne venues du paquet, sans effet (`docs/audits/ultra/bentest-neuf-rapport.md:149`, `docs/audits/ultra/rep-release-demandee-rouge.txt:3-4`).
- À rejouer, pas dû à la fusion (non compté) : `L31PlusTilesSeenTest#hindiSmallPhoneAt200WithTheTuto`, dit rouge hérité par `docs/audits/ultra/t18-14-rapport.md:196`. Ni ce test ni les quatre barres (`TopBar.kt` et voisins) n'ont changé depuis `3c3aa359b4`, où il était rouge : rien ne montre qu'il soit réparé.

Verdict : 0 bloquant, 0 grave

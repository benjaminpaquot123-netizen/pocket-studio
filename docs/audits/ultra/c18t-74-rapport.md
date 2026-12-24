# C18T-74 : rapport

Branche `eq/c18t-74`, partie des têtes finies de C18T-31, 51, 55, 64, 66, 68, 70 et 80 fusionnées (`8172048379`). Rouge : `2abd53c652`, `dd011b089e`, `59cb85e4ac`, `f8f268d2fe`. Vert : `112b7a6589`, `04a3effbeb`, `a87a7d54de`, `ad4214e2d9`, `843a54ca12`, `e26865130a`. État des 11 défauts de la fiche et des 4 points en plus : « tenté », sauf la moitié Remix du reste de C18T-68, « non prise ». Aucun « déjà fait ».

Retour du chef (2026-12-24, relecture neuve de PORTE-50 : 1 grave), depuis `694c056bd7`. Rouge : `b102e5447f`, `8aa18534f0`. Vert : `310d8d6cc3`, `39d9537e79`. État : « tenté » ; **un grave reste ouvert, hors de mes fichiers** (premier point des limites).

## Ce qui change
- Sur une boucle étirée au tempo du morceau, « Recaler sur le tempo » se montre dès que « Refaire » le demande ; une fois touché, la boucle est au tempo du morceau, avec le même décalage et le même nombre de pas, et « Refaire » s'allume (retour du chef ; `offTempo`, une seule condition pour le bouton, « Refaire » et `realignTake`).
- Une boucle qui suit le tempo n'est plus dite « pas au tempo » et compte pour les mesures qu'elle joue ; trop loin du tempo pour être étirée, elle est encore dite « pas au tempo » (22).
- En 5 temps, un son très long mis en boucle revient sur un premier temps (23).
- « Garder la sélection » sur une boucle qui suit le tempo laisse ce qui reste là où on l'entendait (379).
- Un bout de piste de la chanson ne recule que d'une mesure entière ; sans mesure devant lui, « Déplacer ce bout d'une mesure plus tôt » est gris (200).
- Une piste gelée se dit périmée quand une partie change de longueur (323) ou quand le kick qui la fait baisser bouge (459). Une piste gelée avant ce lot n'est pas dite périmée par la mise à jour.
- Geler une piste coupée la laisse coupée ; seule, elle reste seule dans la chanson ; au dégel, les deux boutons reviennent avec les notes. « Seule » s'éteint d'un seul bouton (343).
- Une voix enregistrée garde sa vitesse quand le tempo change, même à la place d'une boucle (326). Un passage rechanté sur une boucle étirée n'est plus promis avant « Recaler sur le tempo » : le bouton « Refaire » y est gris (`AudioTracksScreen.kt`, `PunchRow` seulement, fichier ajouté à ma fiche par le chef le 2026-12-23) ; un passage déjà en route va dans « Prises », la boucle reste.
- Une octave plus haut puis plus bas rend la hauteur d'avant, aussi pour les couches et après une sauvegarde (382).
- Quand une partie reprend le fil de la précédente, la frise ne dessine la voix que là où elle s'entend, avec la bonne partie de l'onde (165).
- Les noms de sons que le projet coupe le sont sur un signe entier, emoji compris (13) ; le nom d'un pad garde 60 lettres au lieu de 40, aussi pour un son importé.
- Une piste ajoutée ou dupliquée en 3/4 ou 2/4 n'allonge plus la partie (139, grave).
- Une prise faite sur la scène d'une variation s'entend dans sa partie (sauf rangée directement dans « Prises », voir les limites) ; « Prise précédente » lui rend la voix d'avant ; une voix que l'utilisateur a fait taire dans une partie le reste, aussi dans les projets déjà enregistrés (reste de C18T-68).
- Un passage rechanté porte le nom de la nouvelle prise (reste de V1-231).

## Limites et restes, non pris
- **grave, déjà là, non pris (hors liste), et ce lot l'ouvre aux boucles étirées une fois recalées** : « Refaire » jusqu'à la dernière mesure d'une boucle l'allonge de 10 ms, donc d'un pas (33 au lieu de 32). Une boucle « une fois par partie » se tait alors une passe sur deux dans une partie de sa longueur, et « Refaire » propose une mesure qui n'existe pas. Mesuré par un test temporaire sur `AudioEdits.passage`, à 100, 110 et 120 BPM : 32 → 33 pas, `engineLoopSteps` 32 → 64. Cause : `AudioEdits.punch`, `val end = maxOf(…)`, garde la place du fondu après la fin du passage. Proposition : dans `AudioEdits.kt`, ne pas dépasser la fin de la boucle quand le passage finit sur elle, avec un test à décalage 0 qui contrôle `steps`.
- gêne, vient de ce lot : recaler une boucle étirée pendant la lecture la coupe jusqu'à sa prochaine passe (comme « Normaliser »).
- détail, vient de ce lot : une boucle recalée suit encore le tempo ; s'il change ensuite, c'est le son déjà étiré qui l'est de nouveau. Annuler rend l'original.
- détail, vient de ce lot : pour une boucle étirée, le bouton « Recaler » n'a pas de phrase au-dessus de lui ; la raison est dite sous « Refaire ».
- détail, déjà là : une boucle dont le fichier compte déjà un pas de trop peut le garder après « Recaler ».
- `RhythmViewModel.kt` : hors de `realignTake`, une ligne d'import (`offTempo`).
- Reste de C18T-68, moitié Remix : une case Remix posée sur la scène d'une variation reste muette dans cette partie. Hors liste. Proposition : effacer `play["remix"]` des parties de la scène à la pose, dans `LiveRemixCells.kt`.
- gêne, vient de ce lot : `RhythmViewModel.freezeTrack` (interdit) note la signature du projet d'avant le rendu, mais le contexte (longueur des parties, kick) est celui d'après : un changement fait pendant le gel n'est pas vu. Proposition : prendre aussi `Freeze.context(p, id)` avant, et l'écrire avec `frozenSignature`.
- gêne, vient de ce lot : une piste « Seule » gelée donne un silence total quand on joue une partie seule : le son gelé est un clip de chanson, et « Seule » tait tout le reste, ses notes comprises. Avant ce lot, c'était la chanson qui était muette. Dans la chanson, elle s'entend. Proposition : jouer les notes d'une piste gelée hors de la chanson même si « Seule » est sur le son gelé (`RhythmViewModel.kt`, interdit).
- gêne, déjà là : un passage rechanté sur une boucle dont le tempo est celui du projet entre dans la boucle, qui suit encore le tempo ; ces mesures s'étirent donc si le tempo change ensuite. Proposition : le demander à Benjamin, les deux choix coûtent (la boucle cesse de suivre, ou le passage va dans « Prises »).
- détail : une prise faite sur une scène dont toutes les parties étaient réglées exprès sur une autre scène s'y entend de nouveau ; le menu de la frise le dit.
- détail : « Prise précédente » ne rend pas sa voix à la variation si une prise d'une troisième scène a été choisie entre-temps, ou si la prise de la variation est passée en « Tout le morceau » ; le menu de la frise le règle, Annuler aussi.
- détail, vient de ce lot : une piste coupée (ou « Seule ») puis gelée avec l'ancienne version s'entend gelée, et revient audible au dégel au lieu de coupée : elle reste comme on l'entendait. Un appui sur « Couper » suffit.
- détail, vient de ce lot : « Prise précédente » ne rend pas à la partie sa reprise du fil quand la voix d'avant était en « Toutes les parties » ou « Tout le morceau » (elle repart du début) ; et avec plusieurs sons importés sur une même piste, elle peut prendre l'un pour l'autre. Annuler rend tout.
- détail : une prise rangée directement dans « Prises » puis choisie à la main reste muette dans une partie qui joue une autre scène ; le menu de la frise le règle.
- détail, déjà là : un ancien projet dont une prise est muette sur une variation le reste jusqu'à une nouvelle prise ou un choix dans le menu.
- détail, déjà là, hors liste : des noms sont encore coupés à 40, parfois au milieu d'un emoji, dans `DefaultNames.kt:98`, `Remix.kt:288`, `SoundLibraryViewModel.kt:1393,1445`, `RhythmViewModel.kt:572`, `TakeVault.kt:142`. Proposition : `takeWhole`.
- détail, déjà là, hors liste : les traits de mesure sur l'onde d'une boucle étirée sont au tempo du morceau, pas au sien (`AudioTracksScreen.kt:663`).
- détail : le reste de coupe plus court qu'une demi-croche, gardé en millisecondes, n'est pas étiré à un autre tempo (379).
- détail : une piste gelée avant ce lot ne se dit périmée ni pour la longueur d'une partie ni pour le kick ; la geler de nouveau suffit.
- Clés orphelines de ce lot : aucune. Aucun texte neuf, pas de catalogue `c18t_74.json`.
## Tests du retour (code `39d9537e79`)
- `C18t74RealignTest` : 6 tests par le vrai écran et le vrai modèle, 4 rouges sur l'ancien code, 2 témoins verts ; tous verts après. L'étirement du son y est imité (il rend la longueur demandée) : le son natif n'est pas prouvé ici.
- `:project-model:test` entier et les mêmes classes de l'appli : 2873 tests, 2 rouges. `I18nCatalogTest#noTranslationIsLeftUnused` : 10 traductions sans emploi, héritées (ce retour ne change aucun texte). `C18t13RemixSonSurPisteTest#aTakeSungAfterTheTempoChangedInTheCountInIsNotSaidOutOfTempo` : rouge une fois à la charge, vert rejoué.
- `garde-transverse.sh` : 48 classes, 757 tests de l'appli verts ; côté langues, le même rouge hérité.
- Self-test du banc : **pas rejoué en entier sur ce code**, à refaire une fois le grave tranché.
- Écran regardé en capture (bouton « Recaler » et « Refaire ») ; aucune capture commitée.

## Tests du premier passage (code `ff0f8e90e`, intégration avec le paquet 49 fusionnée ; les fichiers du lot n'ont pas changé depuis `e26865130a`)
- `:project-model:test` entier et l'appli `*C18t74* *Take* *C18t68* *C18t55* *Punch* *Opening* *Passage* *AudioTracks* *Freeze* *PadSamples* *SamplerLogicTest *C18t72*` : 2786 tests, 1 rouge hérité, `I18nCatalogTest#noTranslationIsLeftUnused` (6 traductions que les lots d'avant n'emploient plus ; aucune de ce lot, qui ne retire aucun texte).
- `garde-transverse.sh` : 48 classes, 757 tests de l'appli verts ; côté langues, le même rouge hérité.
- Self-test du banc : vert, 401 verts, 0 rouge, 168 sautés.
- Rouge d'abord : `C18t74PunchTest`, 2 rouges et 2 témoins verts sur l'ancien code ; de même pour chaque commit « rouge: ».
- 76 classes voisines de l'appli sur `112b7a6589` : `C18t04LiveKeysTest#theNamesShowUnderTheBlackKeysInBigLetters`, rouge aussi sur la base, et `C18t13RemixSonSurPisteTest`, instable à la charge, vert seul.
- Frise et menu regardés en capture ; aucune capture commitée. Le bouton « Refaire » gris est vu par son test, pas en capture.

tests: *C18t74RhythmTest, *C18t74TimelineTest, *C18t74PunchTest, *C18t74RealignTest
fichiers: app/src/main/java/com/pocketstudio/app/audiotracks/AudioTracksScreen.kt, app/src/main/java/com/pocketstudio/app/instruments/SampledPanel.kt, app/src/main/java/com/pocketstudio/app/rhythm/PadSamples.kt, app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt, app/src/main/java/com/pocketstudio/app/rhythm/Slicer.kt, app/src/main/java/com/pocketstudio/app/session/TimelineScreen.kt, app/src/test/java/com/pocketstudio/app/audiotracks/C18t74PunchTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t74RealignTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t74RhythmTest.kt, app/src/test/java/com/pocketstudio/app/session/C18t74TimelineTest.kt, docs/decisions/c18t-74.md, project-model/src/main/kotlin/com/pocketstudio/model/AudioTracks.kt, project-model/src/main/kotlin/com/pocketstudio/model/Freeze.kt, project-model/src/main/kotlin/com/pocketstudio/model/Project.kt, project-model/src/main/kotlin/com/pocketstudio/model/StemEdits.kt, project-model/src/main/kotlin/com/pocketstudio/model/Takes.kt, project-model/src/main/kotlin/com/pocketstudio/model/Tracks.kt, project-model/src/test/kotlin/com/pocketstudio/model/C18t74AudioTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/C18t74FreezeTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/C18t74OctaveTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/C18t74PartsTest.kt, docs/audits/ultra/c18t-74-rapport.md, docs/audits/ultra/c18t-74-relecture.md
chemin: Pistes audio, « Garder la sélection » sur une boucle qui suit le tempo | test: C18t74RhythmTest#theHalfKeptOfALoopThatFollowsTheTempoStaysOnItsBar
chemin: Morceau, bout de piste déplacé d'une mesure | test: C18t74RhythmTest#aPieceNeverMovesByAFractionOfABar
chemin: Morceau, menu d'un bout de piste, « plus tôt » gris | test: C18t74TimelineTest#aPieceWithoutABarBeforeItCannotGoEarlier
chemin: Pads, nom d'un son long avec emoji | test: C18t74RhythmTest#aLongNameIsNeverCutInTheMiddleOfAnEmoji
chemin: Découpe, nom d'une tranche | test: C18t74RhythmTest#aSliceNameIsNeverCutInTheMiddleOfAnEmoji
chemin: Pads, son ajouté, nom de 60 lettres | test: C18t74RhythmTest#aSoundAddedKeepsSixtyLetters
chemin: Pistes audio, « Refaire un passage » sur une boucle étirée | test: C18t74PunchTest#noPassageIsPromisedInAStretchedLoop
chemin: Pistes audio, « Recaler sur le tempo » puis « Refaire » sur une boucle étirée | test: C18t74RealignTest#aStretchedLoopIsRealignedThenTakesAPassage
corrige: C18-rythme-139 | gravité: grave | rejeu impossible : trouvé par un test de recherche, aucun siège à rejouer ; preuve rouge puis vert par C18t74PartsTest#aTrackAddedInThreeFourLengthensNoPart et #aTrackDuplicatedInThreeFourLengthensNoPart
corrige: C18-rythme-22 | gravité: moyen
corrige: C18-rythme-200 | gravité: moyen
corrige: C18-rythme-323 | gravité: moyen
corrige: C18-rythme-326 | gravité: moyen
corrige: C18-rythme-343 | gravité: moyen
corrige: C18-rythme-379 | gravité: moyen
corrige: C18-rythme-382 | gravité: moyen
corrige: C18-rythme-459 | gravité: moyen
corrige: C18-rythme-13 | gravité: mineur
corrige: C18-rythme-23 | gravité: mineur
corrige: C18-rythme-165 | gravité: mineur

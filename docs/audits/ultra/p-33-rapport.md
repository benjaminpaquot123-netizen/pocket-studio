# P-33 : rapport (geler une piste, prises et passages refaits)

Branche `eq/p-33`, base `416929e213` (tête de `eq/t18-06`, qui contient le paquet 52 `78733ee77a`), aucune fusion, un cherry-pick (`ba13e4e6f9`, zones de textes `p_01` à `p_40`). Dernier code : `14d1d3d314`.
État : 18 points. 13 réparés (« tenté » jusqu'au testeur neuf), 4 déjà faits et prouvés, 1 non pris (N-02-3, hors liste).

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| S-n1-1 | Je décale une prise : son attaque sort aussi fort qu'avant. | tenté |
| S-16-1 | En mode simple, je veux geler une piste sans morceau : le message nomme l'onglet que je vois, « Morceau », pas « Structure ». | tenté |
| S-66-6 | Je gèle plusieurs pistes à la suite : l'écran ne ralentit pas. | tenté |
| S-81-3 | Je change d'instrument pendant un gel : le son gelé garde l'instrument d'avant. | tenté |
| S-86-8 | Une piste gelée garde la fin d'un son long, et un enregistrement ordinaire s'arrête à la dernière mesure comme les autres. | tenté |
| S-74-7 | Je change la partie ou le kick pendant un gel : l'appli me dit que le son gelé n'est plus à jour. | tenté |
| S-74-11 | Une piste que j'avais coupée puis gelée avec une ancienne version revient coupée quand je la dégèle. | tenté |
| S-02-1 | Je refais une mesure d'une voix qui ne commence pas au début de la boucle : la reprise tombe au bon endroit, sans retard. | tenté |
| S-02-7 | `withTakes`, qui ne sert qu'aux tests, disparaît, et les tests passent par le chemin de l'ouverture. | fait |
| S-74-9 | Je rechante un passage sur une boucle puis je change le tempo : ma voix ne s'étire pas. | tenté |
| S-67-6 | J'enregistre sur une boucle raccourcie qui cache des notes : la prise n'a pas de trou. | tenté |
| N-02-1 | Je refais la première mesure d'une boucle qui commence au milieu d'une mesure : elle garde sa longueur, et ses tours restent au même écart. | tenté |
| N-02-3 | J'inverse ma voix pendant que je refais une de ses mesures : la mesure refaite est à l'endroit voulu, inversée comme le reste. | **non pris** (hors liste, ligne voulue plus bas) |
| N-n1-1 | Une prise coupée net ne claque pas à sa fin. | tenté |
| S-92-1 | En Simple, chaque texte de la ligne du temps et des messages m'envoie vers un onglet qui existe à l'écran. | déjà fait, sauf les deux messages du gel, réparés avec S-16-1 |
| S-37-2 | J'avance une prise dans le temps : elle démarre sans claquement. | déjà fait, prouvé |
| S-55-2 | Je refais un passage de ma prise : elle garde son nom avec son heure. | déjà fait, prouvé |
| S-23-2 | Je rejoue seulement des coups dans une autre partie : l'écran me montre la partie de ma prise. | déjà fait, prouvé ; le journal : non pris (hors liste) |

## Rouge puis vert
```
e524468f82 rouge: a moved take's attack, a take cut dead, the song's end (S-n1-1, N-n1-1, S-86-8; P33MoteurTest#aMovedTakeKeepsItsAttackRightOnItsNewStart)
26070d9b1f rouge: a track frozen, its name, instrument, tail, mute and context (S-16-1, S-66-6, S-81-3, S-86-8, S-74-7, S-74-11; P33GelTest#anInstrumentChangedDuringTheFreezeIsStillTheFrozenOne)
e2a837465a rouge: a voice's bar sung again and moved, in a loop, at another tempo (S-02-1, N-02-1, S-74-9; P33TakesTest#aVoiceMovedToTheFirstBarWhileItsBarIsSungAgainIsNotLate)
6fcf70d6b4 rouge: the take over a shortened loop has no gap (S-67-6; P33TakeLoopTest#theTakeOverAShortenedLoopHasNoGap)
5dd9a24ce4 vert: a moved take's attack, a take cut dead, the song's end (S-n1-1, N-n1-1, S-86-8; P33MoteurTest#aMovedTakeKeepsItsAttackRightOnItsNewStart)
694417c2c0 vert: a track frozen, its name, instrument, tail, mute and context (S-16-1, S-66-6, S-81-3, S-86-8, S-74-7, S-74-11; P33GelTest#anInstrumentChangedDuringTheFreezeIsStillTheFrozenOne)
49c3e383e6 vert: a voice's bar sung again and moved, in a loop, at another tempo (S-02-1, N-02-1, S-74-9; P33TakesTest#aVoiceMovedToTheFirstBarWhileItsBarIsSungAgainIsNotLate)
6cdc2a82cd vert: the take over a shortened loop has no gap (S-67-6; P33TakeLoopTest#theTakeOverAShortenedLoopHasNoGap)
b3d7a69a80 rouge: a long freeze's memory, a frozen track moved rings on (S-86-8; P33FreezeTest#aLongSongIsNotCopied)
ab16974756 vert: a long freeze's memory, a frozen track moved rings on (S-86-8; P33FreezeTest#aLongSongIsNotCopied)
efcf3696ce rouge: a song made shorter after a freeze stops at its end (S-86-8; P33MoteurTest#aSongMadeShorterAfterTheFreezeStopsAtItsEnd)
feecb39875 vert: a song made shorter after a freeze stops at its end (S-86-8; P33MoteurTest#aSongMadeShorterAfterTheFreezeStopsAtItsEnd)
0468b05cc0 rouge: a frozen track normalised or faded at its end (S-86-8; P33MoteurTest#aFrozenTracksFadeIsHeardAtTheSongsEnd)
ff82e784b5 vert: a frozen track normalised or faded at its end (S-86-8; P33MoteurTest#aFrozenTracksFadeIsHeardAtTheSongsEnd)
f4419e6c5f rouge: a frozen track cut at its start rings on (S-86-8; P33MoteurTest#aFrozenTrackCutAtItsStartRingsOnToo)
14d1d3d314 vert: a frozen track cut at its start rings on (S-86-8; P33MoteurTest#aFrozenTrackCutAtItsStartRingsOnToo)
9469891c1b test: hits played again alone show their part, already so (S-23-2; P33CoupsRejouesTest#theScreenShowsThePartWhoseHitsWerePlayedAgain)
```
- `P33MoteurTest` a changé après son premier rouge : ses pistes gelées finissent maintenant comme celles que `Freeze.withoutSilence` écrit (10 ms de silence et la marque, refaite sur neuf trames avec la dernière paire), et un enregistrement ordinaire y a deux cas de plus (il dépasse de 2 s tout rond, en chantant encore ou en finissant en silence : coupé).
- Les quatre dernières paires viennent de quatre premières relectures. La première a trouvé que le gel d'un long morceau tenait deux fois le son en mémoire (défaut de ce lot), qu'une piste gelée puis décalée perdait sa queue, et qu'une banque SoundFont pouvait se fermer juste avant le rendu (corrigé par lecture, sans test : la fenêtre dure quelques dizaines de ms). La deuxième, qu'un morceau raccourci après un gel sonnait encore après sa fin (défaut de ce lot). La troisième, que « Normaliser » coupait la queue d'un gel et que « Fondu à la fin » ne s'entendait plus dans le morceau (défauts de ce lot). La quatrième, qu'une piste gelée dont on coupe le début perdait sa dernière note (défaut de ce lot).
- S-02-7 n'a pas de rouge possible : c'est un retrait. `withTakes` n'existe plus nulle part.

## Mesure du moteur
Mesure faite après coup, au paquet 54, et non avant le changement : le programme de `P33MoteurTest` (`14d1d3d314`), compilé avec `AudioTracks.cpp` d'avant le lot (`416929e213`), puis avec celui du lot.

mesure avant: attaque d'une prise décalée -4,80 dB (après : 0,00) ; saut à la fin d'une prise coupée net 0,40 (après : 0,0017) ; queue gelée de 2 s et de 8 s coupée à la fin du morceau, 0 (après : 1) ; enregistrement ordinaire qui déborde de 0,25 s, encore entendu, 1 (après : 0) ; fondu de fin sur une queue de 2 s, 0,30 (après : 0,15)

## Points laissés, avec la ligne voulue
- **N-02-3, non pris** : la couture est dans `RvmPlaceTake.kt`, `placePunch` (interdit). Prouvé rouge par un test local, non commité : une voix de 8 s inversée pendant qu'on refait la mesure 2 (2 à 4 s) reçoit la reprise à 3 s, à l'endroit, au lieu de 5 s, à l'envers. Voulu dans `placePunch`, avant `AudioEdits.passage` : si `voice.file != punch.clip.file` et que `old` est l'inverse exact (`AudioEdits.reverse`) du son `punch.clip.file`, coudre dans le son chanté, puis `AudioEdits.reverse` du tout ; ce qui a été ajouté devant (`leadSeconds`) devient alors une queue, donc 0 pour `withPassage`. Même chose à l'ouverture du projet, dans `ProjectOpening.withWaitingPassage`.
- **S-23-2, le journal** : `RvmNoteTakes.kt`, `takeEnded` (interdit) écrit « 0 coups » quand on ne fait que rejouer des coups. Ligne voulue : remplacer `${takeHits.size} coups` par `${takeHitCount()} coups`. Rien ne se voit à l'écran.
- **`AudioTracks.h:115`** (interdit) : `kTailDeclicks` ne sert plus. Ligne à retirer : `static constexpr int kTailDeclicks = 250;`.
- **« Inverser » une piste gelée** : sa queue passe devant, 1 à 8 s au lieu de 1 s avant ce lot, et le morceau inversé part d'autant plus tard. Réparation hors liste, dans `RvmAudioEdit.kt`, `reverseAudioBody` : pour un clip gelé, n'inverser que le morceau (`songFrames(p)`) et laisser la queue de côté. À prendre dans un prochain lot.

## À savoir
- Restent, vus par la relecture, mineurs, non corrigés : une boucle déplacée de plusieurs mesures pendant qu'on rechante sa première mesure peut encore s'allonger d'une mesure (`Takes.kt`, `sameLoop`, déjà là avant) ; une prise dont le son finit pendant les 5 ms de fondu sous le passage suivant s'arrête net (`AudioTracks.cpp`, `play`, comme avant).
- S-n1-1 et S-37-2 se tiennent : un départ dans le silence, ou sur une valeur presque nulle, sort entier ; un départ en plein son monte en 5 ms, sans saut (`moved_jump` < 0,02).
- S-86-8 : la queue gelée va jusqu'à 8 s, par secondes entières, puis descend. Ses neuf dernières valeurs disent combien de secondes (à −113 dB au plus, inaudibles), par leurs rapports, donc « Normaliser » ne les efface pas, et un morceau raccourci depuis s'arrête à sa fin. Limites : un enregistrement ordinaire posé au début du morceau, qui dépasserait d'une seconde tout rond (à 7 ms près), sonnerait encore après la fin, parce qu'un gel d'une ancienne version (une seconde, sans marque) doit marcher comme avant ; une piste gelée par une ancienne version, puis coupée au début, perd sa fin ; et un son gelé rééchantillonné perdrait sa marque, donc sa queue au-delà d'une seconde.
- S-86-8 : le rendu calcule 8 s de plus que le morceau ; ce silence n'est pas gardé dans le fichier. Au-delà d'une minute de morceau, le couper tiendrait le son deux fois en mémoire : si rien ne sonne après la première seconde, le rendu est refait avec elle seule (ce gel dure deux fois plus longtemps) ; sinon les 8 s restent. 
- Non corrigé, mineur : exporter et changer d'instrument pendant un même gel (`holdingSounds`, l'export prend la place du gel dans ce qui est retenu).
- S-86-8 : La mémoire n'est pas mesurée sur un téléphone.
- S-81-3 : l'instrument d'avant reste en mémoire le temps du gel ; s'il manque de la mémoire pour rouvrir sa banque, le gel se fait sans elle, comme avant.
- S-66-6 : prouvé sur la cause (un seul « ❄ » par nom, chacun doublait le temps de traduction), pas chronométré sur un téléphone.
- S-16-1 : en Simple, « Geler » n'est pas proposé aujourd'hui (`AppRoot.kt`) ; le message ne se voit que si le mode change en route. Phrase reprise du catalogue, « Mon morceau », comme l'export et le Mix (T18-06) ; la barre du bas dit « Morceau », le titre de la page « Mon morceau ».
- S-66-6 : une piste dont le nom n'est fait que de « ❄ » donne un gel nommé « ❄ » tout court ; laissé, cosmétique.
- S-74-9, N-02-1, S-02-1 : les choix sont dans `docs/decisions/p-33.md`.
- Textes : aucun nouveau, `p_33.json` reste vide dans les 14 langues. Aucune clé orpheline. Aucun écran modifié : pas de capture.
- Rien n'a été écouté ni essayé sur un téléphone.

## Anciens tests changés
- `TakeLoopTest` : S-67-6, les tours sans note cachée rejouent la boucle au lieu de rester vides.
- `C18t02TakesTest` : N-02-1, la boucle qui s'allonge est maintenant celle qui commence une mesure plus tard ; S-02-7, deux lectures par `withWaitingTake`.
- `TakesTest`, `TakeVaultTest` : S-02-7, par `withWaitingTake` et par `ProjectOpener`.
- Pour S-02-7, dans `TakesTest` et `C18t02TakesTest`, seule la fonction retirée est remplacée, mêmes attentes ; la phrase est citée à côté.

## Vérifications
- `scripts/host-tests.sh` : tout vert, sortie 0, tests chronométrés compris.
- `:project-model:test` en entier : 0 rouge.
- P33 et anciens tests des fichiers touchés, gel, prises, export, Mix, onglets en Simple : 310 tests, 0 rouge, sur `7b5bff8933`.
- Après la dernière correction (`14d1d3d314`) : moteur rejoué en entier, 0 rouge ; `:project-model:test` 2472 tests, 0 rouge ; P33, gel, prises, C18t74, 81, 85 et 86 : 191 tests, 0 rouge.
- Vu une fois rouge, sur `feecb39875`, avec les tests du moteur à côté : `C18t85DeuxTravauxTest#theFailureOfAPackIsStillSaidAfterAFreezeEnds` ; rejouée seule, verte 9 fois sur 9, et verte sur le code final. Cause probable, par lecture, non reproduite : `awaitSoundsLoaded` n'attend que 300 pas de 50 ms simulés, soit environ 3 s réelles dans ce test ; cette limite était là avant le lot.
- `garde-transverse.sh` : VERT sur `f12ce319b5` (48 classes, 757 tests, 14 min).
- `selftest.sh` : vert sur `f12ce319b5` (401 verts, 0 rouge, 0 en quarantaine, 168 sautés).

## Tests
Dans `project-model` (hors des lignes « chemin » plus bas, réservées à l'appli) : `C18t74AudioTest#aPassageSungAgainHasItsOwnName` (S-55-2), `P33TakesTest` (S-02-1, N-02-1, S-74-9, S-55-2) et `P33FreezeTest` (S-74-11 ; S-86-8, la queue gardée et la mémoire).

tests: *P33* *TakeLoopTest *TakeVaultTest
fichiers: app/src/main/java/com/pocketstudio/app/rhythm/RvmFreeze.kt, app/src/main/java/com/pocketstudio/app/synth/TakeLoop.kt, app/src/test/java/com/pocketstudio/app/audio/P33MoteurTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P33CoupsRejouesTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P33GelTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/TakeVaultTest.kt, app/src/test/java/com/pocketstudio/app/synth/P33TakeLoopTest.kt, app/src/test/java/com/pocketstudio/app/synth/TakeLoopTest.kt, docs/decisions/p-33.md, engine/src/main/cpp/core/AudioTracks.cpp, project-model/src/main/kotlin/com/pocketstudio/model/Freeze.kt, project-model/src/main/kotlin/com/pocketstudio/model/Takes.kt, project-model/src/test/kotlin/com/pocketstudio/model/C18t02TakesTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/P33FreezeTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/P33TakesTest.kt, project-model/src/test/kotlin/com/pocketstudio/model/TakesTest.kt
chemin: Audio, une prise décalée, son attaque | test: P33MoteurTest#aMovedTakeKeepsItsAttackRightOnItsNewStart
chemin: Audio, une prise avancée, sans claquement | test: P33MoteurTest#aTakeMovedEarlierStartsWithoutAClick
chemin: Audio, la fin d'une prise coupée net | test: P33MoteurTest#aTakeCutDeadEndsWithoutAClick
chemin: Audio, la fin du morceau, piste gelée | test: P33MoteurTest#aFrozenTracksLongTailRingsOnAfterTheSong
chemin: Audio, la fin du morceau, piste gelée puis décalée | test: P33MoteurTest#aFrozenTrackMovedALittleRingsOnToo
chemin: Audio, la fin du morceau, piste gelée coupée au début | test: P33MoteurTest#aFrozenTrackCutAtItsStartRingsOnToo
chemin: Audio, la fin du morceau, raccourci après un gel | test: P33MoteurTest#aSongMadeShorterAfterTheFreezeStopsAtItsEnd
chemin: Audio, la fin du morceau, piste gelée puis normalisée | test: P33MoteurTest#aFrozenTrackMadeLouderRingsOnToo
chemin: Audio, la fin du morceau, fondu à la fin d'une piste gelée | test: P33MoteurTest#aFrozenTracksFadeIsHeardAtTheSongsEnd
chemin: Audio, la fin du morceau, enregistrement ordinaire | test: P33MoteurTest#anOrdinaryRecordingStopsWithTheSong
chemin: Mode simple, geler sans morceau, message | test: P33GelTest#withoutASongTheModeSimpleNamesItsOwnTab
chemin: Geler, nom de la piste | test: P33GelTest#aNameNeverPilesUpItsSnowflakes
chemin: Geler, instrument changé pendant le gel | test: P33GelTest#anInstrumentChangedDuringTheFreezeIsStillTheFrozenOne
chemin: Geler, la fin d'un son long | test: P33GelTest#aFrozenTrackKeepsTheEndOfALongSound
chemin: Geler, la fin d'un long morceau | test: P33GelTest#aLongSongKeepsOnlyTheTailThatRings
chemin: Geler, kick changé pendant le gel | test: P33GelTest#aKickMovedDuringTheFreezeIsSaid
chemin: Enregistrer sur une boucle raccourcie | test: P33TakeLoopTest#theTakeOverAShortenedLoopHasNoGap
chemin: Prise de coups rejoués, partie montrée | test: P33CoupsRejouesTest#theScreenShowsThePartWhoseHitsWerePlayedAgain
chemin: Mode simple, ligne du temps vide | test: C18tN7StructureTest#theEmptyTimelineNamesTheSimpleTab
chemin: Mode simple, page voix | test: C18t92SongTabNameTest#theModeSimpleNamesItsOwnTab
chemin: Mode simple, Mix | test: C18t16MixerTest#theSimpleModeNamesItsOwnTab
chemin: Mode simple, export d'un morceau vide | test: T1806MixTest#anEmptySongSendsToAnAreaTheModeSimpleHas
corrige: S-n1-1 | gravité: moyen
corrige: S-16-1 | gravité: mineur
corrige: S-66-6 | gravité: mineur
corrige: S-81-3 | gravité: mineur
corrige: S-86-8 | gravité: mineur
corrige: S-74-7 | gravité: mineur
corrige: S-74-11 | gravité: mineur
corrige: S-02-1 | gravité: mineur
corrige: S-74-9 | gravité: mineur
corrige: S-67-6 | gravité: mineur
corrige: N-02-1 | gravité: mineur
corrige: N-n1-1 | gravité: mineur

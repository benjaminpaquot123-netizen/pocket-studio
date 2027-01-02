# C18T-23 : rapport (la note tenue du Live et les prises de la zone remix)

Branche `eq/c18t-23`, partie de `60fdc7149`. L'intégration 9b03ff265 y est déjà : aucune fusion à faire. Code `847568c8d`.
État : dix points tentés, un déjà fait.

## Phrases d'acceptation et état
| N° | Phrase | État |
|---|---|---|
| C18-live-123 (grave) | Une note va dans la brique qui jouait quand j'ai appuyé. | tenté |
| C18-remix-41 | Quand je rejoue par-dessus un rythme déjà écrit, ma prise n'est pas dite vide, et je peux la garder ou la refaire. | tenté |
| C18-remix-44 | Ce que je joue avec « Sustain » allumé se réécoute tenu, comme je l'ai entendu. | tenté |
| C18-remix-49 | Quand j'enlève ce que je viens de garder, ma boucle redevient comme avant, sa longueur aussi. | tenté |
| C18-remix-53 | « Refaire » n'enlève que ce que ma prise a écrit. | tenté |
| C18-remix-55 | « Refaire » enlève ma prise là où elle est, même si j'ai déplacé sa brique, et ne touche à rien d'autre. | tenté ; un cas voisin reste, voir « Non pris » |
| C18-remix-66 | Après avoir retouché mes notes, « Refaire » enlève bien ma prise et « Remettre en rythme » la cale, ou la carte s'en va. | tenté |
| C18-remix-84 | « Refaire » réenregistre sur la piste de ma prise. | tenté |
| C18-remix-91 | Un « 1 » frappé un cheveu trop tôt s'écrit au début de la partie qui commence. | tenté |
| C18-remix-92 | Une note tenue pendant que je change de piste est écrite sur la piste où je l'ai commencée. | déjà fait : `C18t23BordsDePriseTest#aNoteHeldWhileAnotherTrackIsChosenIsWritten`, vert d'emblée |
| C18-remix-98 | Quoi que je fasse de ma prise, la piste liée joue les mêmes notes. | tenté |

## Rouge puis vert
- `44baafc17` rouge : 19 tests, 13 rouges, au moins un par défaut sauf remix-92. `4ae2f32e2` vert (live-123), `13d59b5b5` vert (les autres).
- `847568c8d` : neuf tests de bords ajoutés APRÈS la correction. Ils n'ont jamais été vus rouges sur le code de départ : ce sont des garde-fous. L'un d'eux a montré un manque de mon correctif de remix-66 (les notes d'avant, répétées quand la prise allonge la boucle, pouvaient passer pour des notes de la prise) : corrigé dans le même commit.

## Choix (détail : `docs/decisions/c18t-23.md`)
- remix-98, « Garder » : ce geste vit dans `RvmPlayed.kt`, interdit. La piste liée suit depuis `pushTakeNotes`, que « Garder » appelle avant de montrer sa carte ; un seul pas d'annulation. Plus net, si le fichier s'ouvre : appeler `LinkedNotes.sync` dans le `session.edit` de `keepPlayedBody` et retirer les lignes `kept` de `pushTakeNotes`.
- remix-41 : un coup rejoué sur un coup déjà écrit compte maintenant dans « N coups » de la carte.

## Non pris
- C18-remix-42, 45, 46, 93 : non pris (détail, consigne du 24/12).
- Cas voisin de remix-55, « en partie » : supprimer une partie vide placée avant celle de la prise renumérote les parties sans que la carte le sache, et « Refaire » peut alors viser la mauvaise brique. Il faut `RvmSceneFollow.kt`, interdit. Lu dans le code, pas rejoué. Lignes voulues, ni compilées ni testées, à la fin de `followSceneMove(map)` (l. 40), à ne poser que pour `removeEmptySceneBody` (le déplacement passe déjà par `takeFollowsMove`) :
  - `takeNotes = takeNotes.mapKeysTo(HashMap()) { map(it.key.first) to it.key.second }`
  - `takeReplaced = takeReplaced.mapKeysTo(HashMap()) { map(it.key.first) to it.key.second }`
  - `takeHits = takeHits.mapTo(ArrayList()) { it.copy(first = map(it.first)) }`
  - `takeReplacedHits = takeReplacedHits.mapKeysTo(HashMap()) { it.key.copy(first = map(it.key.first)) }`
  - et, avec `index` à la main dans `removeEmptySceneBody` : `takeStartProject = takeStartProject?.let { it.removeEmptyScene(index) ?: it }`, la même pour `takeEndProject`.

## À savoir
- remix-66 : une note retouchée est reconnue à sa ressemblance. Si j'efface une note de ma prise puis en dessine une autre de même durée, à la même place, hauteur ou force, « Refaire » peut l'enlever aussi. À l'inverse, une note dont on change d'un coup la durée et la place n'est plus reconnue : elle reste.
- remix-91 ne vaut que pour les coups de pads, quand le morceau joue. Avant la fin du morceau (pas de partie suivante), ou pour une partie lancée à la main hors du morceau, rien ne change.
- Vus par la relecture, laissés (aucun grave) :
  - `RvmKeepNoteTake.kt:16` (interdit), `showTheTakesPart` ne regarde pas `takeReplacedHits` : une prise faite seulement de coups rejoués dans une autre partie montre sa carte, mais l'écran reste sur la partie affichée. Il faut y ajouter les parties de `takeReplacedHits.keys`. Ni compilé ni testé.
  - `takeEnded` écrit `takeHits.size` au journal, la carte dit `takeHitCount()` : pour une prise toute rejouée, le journal dit 0 coup.
  - Changer de piste avec la puce « Sustain » allumée et la pédale enfoncée en même temps lâche aussi la pédale pour la prise (`RvmMovePlay.kt:13`).
  - Le test de remix-41 ne joue pas « Refaire » : le retour du coup d'origine n'est prouvé que par lecture.
- Aucun texte neuf, aucun catalogue touché. Clés orphelines à cause de ce lot : aucune.
- Aucun ancien test n'exigeait un de ces défauts : aucun n'est remplacé.
- Aucune capture faite (aucun écran changé), rien essayé sur un vrai téléphone, rien écouté.

## Vérifications sur `847568c8d`
- Tests de la zone : 1390 tests, 2 rouges annoncés par la fiche : `C18t04LiveKeysTest#theNamesShowUnderTheBlackKeysInBigLetters` et `C18tN6LiveRemixTest#theCellPutOnTheFirstPartMadeItsOwnIsTheOnePlayed`.
- Voisins (scènes, remix, versions, arrangement) : 132 tests, 0 rouge.
- `scripts/bench/garde-transverse.sh` : partie appli verte, 48 classes, 757 tests. Partie langues rouge sur le seul `I18nCatalogTest#noTranslationIsLeftUnused`, annoncé par la fiche (17 traductions orphelines). Le script sort donc en erreur.
- `scripts/bench/selftest.sh` : 401 verts, 0 rouge, 0 en quarantaine, 168 sautés.

## Tests
tests: *C18t23*, *C18t80*, *C18t78FantomeTest, *C18t79*, *C18t22*, *RecordWithoutFearTest, *HeldKeysTest, *NotesLotTest, *RepRvm*, *TakeOnTheEngineClockTest, *MutedPartEditTest, *C01UndoLastNoteTest, *F18MelodyTakeTest, *RepT17PrisesKeepTest, *RecordZone4Test, *Take*, *Sustain*, *SceneMove*, *Played*

fichiers: app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmExpression.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmMovePlay.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmMoveScene.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmNoteTakes.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmRecordPad.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmWriteLiveNote.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t23*.kt

chemin: Pad Live, prise du Live | test: C18t23LiveNoteTest#aKeyHeldOverALaunchStaysInItsBrick
chemin: Rythme, carte de prise | test: C18t23PriseRejoueeTest#aTakeThatReplaysHitsAlreadyThereIsNotSaidToBeEmpty
chemin: Notes, bouton Sustain | test: C18t23SustainTest#theSustainOfTheScreenHoldsTheTakesNotesLikeThePedal
chemin: Notes, « Garder ce que je viens de jouer » puis « Enlever » | test: C18t23GarderBoucleTest#takingAwayWhatWasKeptGivesTheLoopBack
chemin: Notes, prise acid puis « Refaire » | test: C18t23RefaireCourbesTest#redoingAnAcidTakeKeepsTheCurvesDrawnSince
chemin: Parties, brique déplacée puis « Refaire » | test: C18t23PriseDeplaceeTest#redoingATakeAfterMovingItsBrickTouchesTheRightBrick
chemin: Notes, prise retouchée puis « Refaire » | test: C18t23PriseRetoucheeTest#recordAgainTakesAwayTheEditedTake
chemin: Notes, prise retouchée puis « Remettre en rythme » | test: C18t23PriseRetoucheeTest#putInTimeMovesTheEditedTakeOrDoesNotSayIt
chemin: Notes, autre piste choisie puis « Refaire » | test: C18t23RefairePisteTest#redoRecordsOnTheTrackOfTheTake
chemin: Rythme, coup de pad juste avant la partie suivante | test: C18t23BordsDePriseTest#aHitAHairBeforeTheNextPartIsOnItsFirstStep
chemin: Notes, piste liée et « Remettre en rythme » | test: C18t23PisteLieeTest#theSubFollowsTheTakePutInTime
chemin: Notes, piste liée et « Refaire » | test: C18t23PisteLieeTest#theSubLetsGoOfTheTakeRedone
chemin: Notes, piste liée et « Garder » | test: C18t23PisteLieeTest#theSubFollowsWhatIsKeptAfterwards

(« moyen » ci-dessous = « gêne » dans la fiche.)

corrige: C18-live-123 | gravité: grave | rejeu impossible : le dossier des rejeux est hors de la liste de la fiche ; le test cité refait le geste
corrige: C18-remix-41 | gravité: moyen
corrige: C18-remix-44 | gravité: moyen
corrige: C18-remix-49 | gravité: moyen
corrige: C18-remix-53 | gravité: moyen
corrige: C18-remix-55 | gravité: moyen
corrige: C18-remix-66 | gravité: moyen
corrige: C18-remix-84 | gravité: moyen
corrige: C18-remix-91 | gravité: moyen
corrige: C18-remix-98 | gravité: moyen

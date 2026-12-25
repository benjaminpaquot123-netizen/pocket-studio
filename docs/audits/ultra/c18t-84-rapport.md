# Rapport du lot C18T-84 « écouter seul et chanson séparée » (correcteur, 2026-12-25)

État : « tenté », jamais « corrigé » (un testeur neuf doit le constater). Branche `eq/c18t-84`, partie de `ef619d13b2`, une seule fusion en route (`cc4fc393d7`, tête de T18-04, pour C18-rythme-124).

| Défaut | Phrase d'acceptation | Gravité | État | Preuve |
|---|---|---|---|---|
| C18-rythme-83 | J'exporte seulement une partie du morceau : le niveau que j'entends en direct ne change pas. | gêne | **en partie** (ligne hors du lot, plus bas) | rouge prouvé, non gardé : 3.5 attendu, 9.0 obtenu |
| C18-rythme-125 | Supprimer la piste écoutée seule arrête l'écoute seule : les autres sons reviennent. | gêne | tenté | `C18t84AloneTest#deletingTheTrackHeardAloneGivesTheOthersBack` |
| C18-rythme-126 | Passer d'un son écouté seul à un autre fait toujours entendre le nouveau, dans une partie où il joue. | gêne | tenté | `C18t84AloneTest#theClapAloneAfterTheKickGoesToItsPart` |
| C18-rythme-155 | Une case Remix qui montre un passage le joue, après ↶ comme après l'ouverture du projet. | gêne | tenté | `C18t84RemixCellTest#aRemixCellIsHeardWhenItsSoundIsReadAfterTheSong` |
| C18-rythme-162 | « Les pistes ne sont plus sur l'appareil » est dit une fois à l'ouverture ; changer de scène ne le redit pas. | gêne | tenté | `C18t84RemixCellTest#theSongsAbsenceIsNotSaidAgainAtEachScene` |
| C18-rythme-236 | Tenir puis lâcher une ambiance ne lance jamais la chanson plus tard, et n'annule pas un ▶ qui attend. | gêne | tenté | `C18t84AmbienceLoadTest#anAmbienceLetGoDoesNotStartTheSongLater` |
| C18-rythme-246 | Un pad écouté seul s'entend toujours seul après l'essai d'une ambiance. | gêne | tenté | `C18t84EngineTest#aPadHeardAloneIsStillHeardOnceTheAmbienceIsLetGo` |
| C18-rythme-248 | Changer le son d'une couche écoutée seule : la puce « Écouter seule » et ce qu'on entend disent la même chose. | gêne | **en partie** (ligne hors du lot, plus bas) | rouge prouvé, non gardé : 15 attendu, 2 obtenu |
| C18-rythme-124 | « Écouter seule » une prise posée sur le morceau la fait entendre. | gêne | tenté | `C18t84AloneTest#aSongsTakeIsHeardAlone` |

tests: C18t84AloneTest, C18t84RemixCellTest, C18t84AmbienceLoadTest, C18t84EngineTest, C18t84MeterTest

fichiers: app/src/main/java/com/pocketstudio/app/rhythm/AloneListen.kt, app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmAlone.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmAuditionFx.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmRemixLoad.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmRemixPush.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmTracks.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t84AloneTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t84AmbienceLoadTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t84EngineTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t84MeterTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t84RemixCellTest.kt, docs/audits/ultra/c18t-84-rapport.md, docs/audits/ultra/c18t-84-relecture.md, docs/decisions/c18t-84.md

mesure avant: 125 : la musique tournait dans le silence ; 126 : la partie restait celle du premier son, où le nouveau ne joue pas ; 155 : la case montrait son passage et ne jouait rien ; 162 : le message revenait à chaque changement de scène ; 236 : la chanson partait seule une fois chargée, ou le ▶ qui attendait était oublié ; 246 : le pad n'avait plus sa propre tranche, il se taisait ; 124 : la musique tournait, la prise restait muette

mesure après: toutes les méthodes des classes C18t84* sont vertes

chemin: Rythme, piste écoutée seule puis supprimée | test: C18t84AloneTest#deletingTheTrackHeardAloneGivesTheOthersBack
chemin: Morceau en lecture, copie d'une piste écoutée seule, puis ↶ | test: C18t84AloneTest#undoingTheTrackHeardAloneLeavesNoNotesOfItsPart
chemin: Pistes audio, « Écouter seule » d'une prise d'une autre partie | test: C18t84AloneTest#aTakeAloneGoesToItsPart
chemin: Pistes audio, prise écoutée seule puis supprimée | test: C18t84AloneTest#deletingTheTakeHeardAloneGivesTheOthersBack
chemin: Rythme, 303 écoutée seule puis retirée | test: C18t84AloneTest#deletingThe303HeardAloneGivesTheOthersBack
chemin: Rythme, « Écouter seul » d'un son puis d'un autre | test: C18t84AloneTest#theClapAloneAfterTheKickGoesToItsPart
chemin: « ▶ le morceau », deux sons écoutés seuls, puis plus aucun | test: C18t84AloneTest#theSongGoesOnAfterTheKickThenTheClapAlone
chemin: Live, case Remix après l'ouverture du projet | test: C18t84RemixCellTest#aRemixCellIsHeardWhenItsSoundIsReadAfterTheSong
chemin: Live, case Remix, chanson absente de l'appareil | test: C18t84RemixCellTest#aRemixCellIsHeardAfterOpeningWithoutTheSong
chemin: Changer de scène, chanson absente de l'appareil | test: C18t84RemixCellTest#theSongsAbsenceIsNotSaidAgainAtEachScene
chemin: Essai d'une ambiance pendant « Chargement des pistes… » | test: C18t84AmbienceLoadTest#anAmbienceLetGoDoesNotStartTheSongLater
chemin: Live, case Remix rendue par ↶ à côté d'une case perdue | test: C18t84RemixCellTest#aRemixCellBroughtBackIsHeardBesideALostOne
chemin: Mix, batterie dépliée, essai d'une ambiance sur un son | test: C18t84MeterTest#theAmbienceLeavesThePadWhoseMeterShows
chemin: ▶ en attente, puis essai d'une ambiance | test: C18t84AmbienceLoadTest#anAmbienceHeldDoesNotCallOffAWaitingPlay
chemin: Pad écouté seul, essai d'une ambiance | test: C18t84EngineTest#aPadHeardAloneIsStillHeardOnceTheAmbienceIsLetGo
chemin: Pistes audio, « Écouter seule » d'une prise du morceau | test: C18t84AloneTest#aSongsTakeIsHeardAlone
chemin: Prise posée au milieu du morceau, écoutée seule en boucle | test: C18t84AloneTest#aSongsTakeAloneLoopsWhereItIsLaid
chemin: Boucle en lecture, prise du morceau écoutée seule, puis retour | test: C18t84AloneTest#thePartsLoopGoesOnAfterASongsTakeAlone

corrige: C18-rythme-125 | gravité: moyen
corrige: C18-rythme-126 | gravité: moyen
corrige: C18-rythme-155 | gravité: moyen
corrige: C18-rythme-162 | gravité: moyen
corrige: C18-rythme-236 | gravité: moyen
corrige: C18-rythme-246 | gravité: moyen
corrige: C18-rythme-124 | gravité: moyen

## Comment c'est réparé
- **125** : quand tout ce qu'on écoutait seul a disparu du projet, l'écoute seule s'arrête, pour une piste, une prise, la première piste ou la 303. L'arrêt attend la fin de l'envoi en cours : avec ↶ pendant le morceau, des notes de la partie quittée restaient sous la suivante (trouvé en relecture neuve : `C18t84AloneTest#undoingTheTrackHeardAloneLeavesNoNotesOfItsPart`, rouge puis vert).
- **126** : si le nouveau son ne joue pas dans la partie en boucle, on va dans une partie où il joue, comme à la première écoute. Le morceau qui jouait avant reprend toujours à la fin. Une prise enregistrée dans une seule partie y est cherchée aussi ; elle restait muette ailleurs (défaut d'avant le lot, trouvé en relecture neuve : `C18t84AloneTest#aTakeAloneGoesToItsPart`, rouge puis vert).
- **155** : une case dont le son arrive du disque après coup est envoyée au moteur dès qu'il est lu, même si une autre case a perdu son fichier (trouvé en relecture neuve : `#aRemixCellBroughtBackIsHeardBesideALostOne`, rouge puis vert). Le cas « après ↶ » (`#aRemixCellBroughtBackByUndoIsHeardAgain`) était déjà vert au départ : le son y était relu à temps.
- **162** : le message est retenu par projet ouvert. Il revient si l'utilisateur attend la chanson (▶, coupe d'une piste, fichier à faire).
- **236** : pendant le chargement, l'essai d'une ambiance ne touche plus à ▶.
- **246** : au relâchement, le pad garde sa propre tranche tant qu'il est écouté seul ; un pad coupé, écouté seul, reste entendu. Une première version laissait sonner l'ambiance sur un pad dont le Mix montre le niveau (trouvé en relecture neuve : `C18t84MeterTest#theAmbienceLeavesThePadWhoseMeterShows`, rouge puis vert).
- **124** : la prise joue à sa place dans le morceau, de sa première mesure à la fin de sa dernière, en boucle. À la fin, la musique ressort du morceau, même si la prise a été supprimée entre-temps (cas trouvé à la relecture de l'auteur, rouge puis vert à part). Contrôlé aussi dans le vrai moteur, par un petit programme non commité : prise de 32 pas posée au pas 36, entendue à chaque tour de 48 pas, silence après l'arrêt.

## Tests anciens
Aucun test ancien n'est modifié : aucun ne contredisait ces phrases. Les tests à garder verts de la fiche le sont.

## Captures
Aucune : aucun fichier d'écran n'est touché, aucun texte ni aucune forme ne change.

## Non pris
- C18-rythme-191, C18-rythme-193, C18-rythme-243 : non pris (détail, consigne du 24/12).
- C18-rythme-417 : non pris (détail, consigne du 24/12), mais réglé par la réparation de 246 sans une ligne de plus : `C18t84MeterTest#theMeterStillMovesOnceTheAmbienceIsLetGo`, rouge au départ, vert maintenant.
- Clés de traduction orphelines : aucune due à ce lot (aucun texte neuf, `c18t_84.json` n'est pas créé).

## En partie
Rien n'est changé dans l'appli pour ces deux points : la ligne fautive est dans un fichier hors du lot. Leurs tests rouges ne sont pas gardés sur la branche ; ils se reprennent des méthodes de `origin/eq/cherche-rythme`.
- **C18-rythme-83**, `app/src/main/java/com/pocketstudio/app/rhythm/RvmExport.kt`, ligne 405. Ligne voulue :
  `report?.takeIf { p.mixVersion >= Project.MIX_V2 && it.loudLufs != null && settings.what == ExportWhat.Song && !settings.pro.ranged }`
- **C18-rythme-248**, `app/src/main/java/com/pocketstudio/app/rhythm/RvmTrackPush.kt`, `pushLayersChange`, ligne 134. Ligne voulue :
  `if (now.size != before.size || now.indices.any { now[it].sound != before[it].sound || now[it].role != before[it].role }) {`

## Restes
- 124 : la prise boucle sur des mesures entières ; une prise courte est suivie d'un silence jusqu'à la fin de sa mesure.
- 124 : deux prises du morceau écoutées ensemble et très éloignées gardent entre elles tout l'espace qui les sépare.
- 124 : d'une prise du morceau à un autre son écouté seul, la boucle repart du début.
- 124 : le retour au début est redemandé cinq fois par seconde par l'appli. Si elle se fige plus d'une boucle entière, la prise peut manquer un tour.
- 124 : la prise suit les courbes du morceau à sa place ; posée sous un fondu, elle s'entend en fondu.
- 124 : morceau vidé alors qu'une prise y reste posée : après son écoute seule, la boucle de la partie garde la position du morceau (relecture neuve, détail, laissé).
- 124 : si le morceau est lancé d'une partie pendant qu'une prise posée dessus est écoutée seule, la boucle de la prise continue de tirer le morceau à sa place (relecture neuve, gêne, vu dans le code, laissé). À l'écran, la barre de lecture ne propose pas ce geste pendant que ça joue.
- 124 : choisir une autre prise de la piste pendant son écoute seule peut laisser un silence, au plus la durée de la nouvelle prise (relecture neuve, gêne, laissé ; avant le lot, silence tout le temps).
- 236 : une ambiance essayée pendant le chargement ne s'entend pas, faute de musique.
- Rien écouté sur un téléphone.

## Vérifications jouées
- Au départ : 16 rouges sur les 28 premiers tests C18t84*, témoins verts. Chaque réparation venue ensuite a son rouge puis son vert.
- Sur `de809938c7` : classes C18t84*, C18t83* et tests anciens de l'écoute seule, des pistes audio, de l'annulation et des ambiances : 217 tests, 0 rouge. Sur les commits d'avant, en plus : cases Remix du Live, ▶ pendant le chargement, vumètres du Mix, 0 rouge.
- Garde transverse sur `de809938c7` : 48 classes, 757 tests, verte. Sa partie « langues » est rouge sur `I18nCatalogTest#noTranslationIsLeftUnused` seulement : trois clés de `en/tuto_house.json`, rouge hérité (ce lot ne touche aucun texte).
- Deux relectures neuves avant la dernière ont trouvé chacune un défaut grave (ambiance qui sonnait encore, prise d'une autre partie muette) et une gêne : les quatre sont réparés, rouge puis vert.
- Tests du moteur sur Linux : pas joués, aucun fichier du moteur n'est modifié.

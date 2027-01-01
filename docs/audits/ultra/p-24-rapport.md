# P-24 : rapport (voix et pistes audio)
Branche `eq/p-24`, base `731fa005c24812084d938644a1f0c4355fca087d`. Dernier code : `717f385ef30a34463fda2620cbdd17b6cbf37c22`.
État : 19 points ; 14 tentés, dont 1 partiel ; 2 déjà faits ; 3 non pris.

tests: P24DernierCoupTest, P24FeuilleMicroTest, P24GuideOuvertTest, P24MotDeLaPriseTest, P24NiveauRefaitTest, P24PackIllisibleTest, P24PageVoixTest, P24RecalerEnJouantTest, P24VolumeApresNormaliserTest
fichiers: app/src/main/java/com/pocketstudio/app/audio/AudioEdits.kt, app/src/main/java/com/pocketstudio/app/audiotracks/AudioTracksScreen.kt, app/src/main/java/com/pocketstudio/app/record/RecordBar.kt, app/src/main/java/com/pocketstudio/app/record/RecordChoice.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmAudioEdit.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmAudioTracks.kt, app/src/main/java/com/pocketstudio/app/rhythm/RvmSampleJob.kt, app/src/test/java/com/pocketstudio/app/audiotracks/P24PageVoixTest.kt, app/src/test/java/com/pocketstudio/app/audiotracks/RepMotsAudioTracksTest.kt, app/src/test/java/com/pocketstudio/app/nav/P24GuideOuvertTest.kt, app/src/test/java/com/pocketstudio/app/record/P24DernierCoupTest.kt, app/src/test/java/com/pocketstudio/app/record/P24FeuilleMicroTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P24MotDeLaPriseTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P24NiveauRefaitTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P24PackIllisibleTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P24RecalerEnJouantTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/P24VolumeApresNormaliserTest.kt, project-model/src/main/resources/i18n/ar/p_24.json, project-model/src/main/resources/i18n/de/p_24.json, project-model/src/main/resources/i18n/en/p_24.json, project-model/src/main/resources/i18n/es/p_24.json, project-model/src/main/resources/i18n/hi/p_24.json, project-model/src/main/resources/i18n/id/p_24.json, project-model/src/main/resources/i18n/it/p_24.json, project-model/src/main/resources/i18n/ja/p_24.json, project-model/src/main/resources/i18n/ko/p_24.json, project-model/src/main/resources/i18n/nl/p_24.json, project-model/src/main/resources/i18n/pl/p_24.json, project-model/src/main/resources/i18n/pt-BR/p_24.json, project-model/src/main/resources/i18n/tr/p_24.json, project-model/src/main/resources/i18n/zh-CN/p_24.json

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| C18-rythme-310 | « Un pack illisible : son message d'erreur reste lisible même si j'importe ensuite un son de pad. » | partiel : le moteur de l'import garde le message, mais les vrais boutons l'effacent avant (`RvmPadSamples.kt`, hors de la fiche) |
| C18-rythme-374 | « Je normalise ma voix puis je monte son volume : elle ne sature pas. » | tenté : le volume demandé est gardé et la saturation se dit au moment où elle commence ; l'appli ne bride pas le volume |
| C18-rythme-378 | « Je normalise ma voix, je la coupe ou la recale, puis je refais une mesure : elle est aussi forte que ses voisines. » | tenté ; le niveau n'est qu'en mémoire : appli fermée puis rouverte, il est estimé, comme avant |
| R-normalize | « Rien ne change à l’écran : « Normaliser » marche comme avant (code mort retiré). » | tenté ; aucun rouge possible pour un retrait, entré avec le commit de C18-rythme-378 |
| V2-223 | « Je touche ma prise : ses actions apparaissent. » | tenté ; une prise pas en place est choisie au premier toucher, ses actions viennent au second |
| V2-251 | « Sous « Joue », je vois quel choix est en place avant de toucher. » | tenté |
| V2-355 | « J’enregistre à partir de la partie C : l’écran dit « à partir de C, mesure 9 ». » | tenté |
| V2-354 | « Guide ouvert, je vois « Fichier son » en entier et je peux le toucher. » | non pris en mode complet (`AppRootTabVoice.kt`, interdit) ; déjà fait en mode simple, preuve : `P24GuideOuvertTest#inSimple`, `#inSimpleAt130` |
| V2-253 | « Je touche « Volume au max » ou « À l’envers » : un mot me dit que ma prise a changé. » | tenté |
| V2-226 | « Je lis le bouton du micro sur deux lignes : les deux lignes sont alignées. » | tenté |
| V2-358 | « Pendant une prise, je lis sous ↶ ce qu’il enlève : le dernier coup. » | tenté |
| S-02-5 | « Je finis une prise : « Ta prise est gardée » s’affiche à chaque fois, même si l’écriture tarde. » | tenté ; au-delà de 2 secondes d'attente, le mot ne vient plus |
| S-74-2 | « Une boucle recalée garde ses derniers instants. » | non pris : « Recaler » garde la fin (déjà fait, preuve : `P24RecalerEnJouantTest#aRecalledLoopKeepsItsLastMoments`, avec un étirement simulé) ; la perte vient de « Refaire », dans le modèle, hors de la fiche |
| S-74-4 | « Je recale une boucle pendant la lecture : elle ne se coupe pas. » | tenté |
| S-74-6 | « Au-dessus du bouton « Recaler », une phrase me dit à quoi il sert pour une boucle étirée. » | tenté |
| V2-252 | « Chaque passage se distingue par son numéro. » | déjà fait, preuve : `P24PageVoixTest#partsOfTheSameNameReadByTheirNumber`, vert d’emblée |
| V2-356 | « Je lis « Mets des écouteurs » avant le décompte. » | tenté |
| V1-126 | « Le décompte démarre : le mot « Décompte » accompagne le chiffre. » | déjà fait, preuve : `C18tN3DecompteTest`, vert d’emblée |
| V1-249 | « Je touche « 90 » : le tempo change et la feuille reste ouverte. » | non pris : contraire à la décision du 2026-10-23 (« un toucher et la feuille se ferme : 2 gestes ») |

corrige: C18-rythme-310 | gravité: mineur
corrige: C18-rythme-374 | gravité: mineur
corrige: C18-rythme-378 | gravité: mineur
corrige: R-normalize | gravité: mineur
corrige: V2-223 | gravité: mineur
corrige: V2-251 | gravité: mineur
corrige: V2-355 | gravité: mineur
corrige: V2-253 | gravité: mineur
corrige: V2-226 | gravité: mineur
corrige: V2-358 | gravité: mineur
corrige: S-02-5 | gravité: mineur
corrige: S-74-4 | gravité: mineur
corrige: S-74-6 | gravité: mineur
corrige: V2-356 | gravité: mineur

## Chemins
chemin: Voix, mes prises | test: P24PageVoixTest#myTakeTouchedShowsItsActions
chemin: Voix, « Joue » | test: P24PageVoixTest#theChoiceInPlaceIsInSight
chemin: Voix, fin d'une prise | test: P24PageVoixTest#aTakeWrittenLateIsSaidKept
chemin: Voix, « Volume au max » et « À l'envers » | test: P24MotDeLaPriseTest#theTakeAtItsLoudestIsSaid
chemin: Voix, volume | test: P24VolumeApresNormaliserTest#aVoiceNormalisedThenTurnedUpSaysItSaturates
chemin: Voix, « Recaler » | test: P24RecalerEnJouantTest#aLoopRecalledWhilePlayingCarriesOn
chemin: Enregistrer, feuille du micro | test: P24FeuilleMicroTest#theSheetSaysToPutHeadphonesOn
chemin: Enregistrer, pendant la prise, ↶ | test: P24DernierCoupTest#theArrowSaysWhatItTakesAway

## Rouge puis vert
- `3a27241558` rouge: a voice normalised then cut or recalled takes a bar as loud as its neighbours (C18-rythme-378, R-normalize, P24NiveauRefaitTest#aVoiceNormalisedThenCutTakesABarAsLoudAsItsNeighbours)
- `b943dfc6c4` vert: a voice normalised then cut or recalled takes a bar as loud as its neighbours (C18-rythme-378, R-normalize, P24NiveauRefaitTest#aVoiceNormalisedThenCutTakesABarAsLoudAsItsNeighbours)
- `fca536362f` rouge: a pack that could not be read is still said after a sound put on a pad (C18-rythme-310, P24PackIllisibleTest#aPackThatCouldNotBeReadIsStillSaidAfterASoundPutOnAPad)
- `5e96955136` vert: a pack that could not be read is still said after a sound put on a pad (C18-rythme-310, P24PackIllisibleTest#aPackThatCouldNotBeReadIsStillSaidAfterASoundPutOnAPad)
- `7a39a13b15` rouge: a loop recalled while playing carries on (S-74-4, P24RecalerEnJouantTest#aLoopRecalledWhilePlayingCarriesOn)
- `fa057afe43` vert: a loop recalled while playing carries on (S-74-4, P24RecalerEnJouantTest#aLoopRecalledWhilePlayingCarriesOn)
- `a0b1773614` rouge: a take put at its loudest or played backwards is said (V2-253, P24MotDeLaPriseTest#theTakeAtItsLoudestIsSaid)
- `a9b4af5264` vert: a take put at its loudest or played backwards is said (V2-253, P24MotDeLaPriseTest#theTakeAtItsLoudestIsSaid)
- `2a50c0d473` rouge: a voice normalised then turned up says it saturates (C18-rythme-374, P24VolumeApresNormaliserTest#aVoiceNormalisedThenTurnedUpSaysItSaturates)
- `6545d90d72` vert: a voice normalised then turned up says it saturates (C18-rythme-374, P24VolumeApresNormaliserTest#aVoiceNormalisedThenTurnedUpSaysItSaturates)
- `310c6ebb49` rouge: my take touched shows its actions (V2-223, P24PageVoixTest#myTakeTouchedShowsItsActions)
- `a5de8e0430` vert: my take touched shows its actions (V2-223, P24PageVoixTest#myTakeTouchedShowsItsActions)
- `3fc20fa690` rouge: the choice in place under « Joue » is lit and in sight (V2-251, P24PageVoixTest#theChoiceInPlaceIsInSight)
- `0ceffdb26e` vert: the choice in place under « Joue » is lit and in sight (V2-251, P24PageVoixTest#theChoiceInPlaceIsInSight)
- `6c18df62d5` rouge: a take recorded from a part says the part and its bar (V2-355, P24PageVoixTest#aTakeFromPartCSaysWhereItStarts)
- `6561d47c10` vert: a take recorded from a part says the part and its bar (V2-355, P24PageVoixTest#aTakeFromPartCSaysWhereItStarts)
- `6806f80da0` rouge: a take written late is said kept (S-02-5, P24PageVoixTest#aTakeWrittenLateIsSaidKept)
- `0028e57e72` vert: a take written late is said kept (S-02-5, P24PageVoixTest#aTakeWrittenLateIsSaidKept)
- `eb9a9bfbe4` rouge: a stretched loop says what « Recaler » is for (S-74-6, P24PageVoixTest#aStretchedLoopSaysWhatRecalerIsFor)
- `3111758959` vert: a stretched loop says what « Recaler » is for (S-74-6, P24PageVoixTest#aStretchedLoopSaysWhatRecalerIsFor)
- `da8678f0de` rouge: the two lines of the microphone button start together (V2-226, P24FeuilleMicroTest#theMicrophonesLinesStartTogether)
- `a4bfbd5501` vert: the two lines of the microphone button start together (V2-226, P24FeuilleMicroTest#theMicrophonesLinesStartTogether)
- `df82fc0f6b` rouge: the microphone sheet says to put headphones on before the count (V2-356, P24FeuilleMicroTest#theSheetSaysToPutHeadphonesOn)
- `0b09446673` vert: the microphone sheet says to put headphones on before the count (V2-356, P24FeuilleMicroTest#theSheetSaysToPutHeadphonesOn)
- `c109a3ca8c` rouge: the arrow of a take says what it takes away (V2-358, P24DernierCoupTest#theArrowSaysWhatItTakesAway)
- `d936cf667e` vert: the arrow of a take says what it takes away (V2-358, P24DernierCoupTest#theArrowSaysWhatItTakesAway)
- `5ed0420bb9` test: parts of the same name read by their number (V2-252, already done)
- `d3570e689b` test: with the Guide open, « Fichier son » is whole and reachable in simple mode (V2-354)
- `7b5ed89cae` docs: red seen for the 13 greens of P-24, and its decisions
- `5ebc4aafc2` rouge: a voice loudest under the line says it saturates too (C18-rythme-374)
- `3cd06182d1` vert: a voice loudest under the line says it saturates too (C18-rythme-374)
- `57e245202f` rouge: a silent take is not said louder (V2-253)
- `2670087460` vert: a silent take is not said louder (V2-253)
- `b8047b2307` rouge: the take after a passage sung again says where it starts (V2-355)
- `5e711f73e3` vert: the take after a passage sung again says where it starts (V2-355)
- `3160bbb0cc` rouge: the arrow is read aloud with what it takes away (V2-358)
- `82dae2756f` vert: the arrow is read aloud with what it takes away (V2-358)
- `cba3f66bd0` revert: the arrow is read aloud with what it takes away (V2-358), made again below
- `8358868d22` revert: the take after a passage sung again says where it starts (V2-355), made again below
- `2495a7c2c8` vert: the take after a passage sung again says where it starts (V2-355)
- `5e1dae7da6` vert: the arrow is read aloud with what it takes away (V2-358)
- `d4a4c7dae8` docs: red seen for the four greens that answer the review of P-24
- `bd5df0e0fe` docs: comments and decisions of P-24 say what the code does
- `35b562e913` test: P-24's tests check the words said and the whole heights
- `4d65782d8f` i18n: P-24's two Hindi texts say volume with the everyday word (F58HindiSimpleTest)
- `6660d2a551` rouge: a take turned down is not said louder (V2-253)
- `92a21ac60c` vert: a take turned down is not said louder (V2-253)
- `d51f91c0b9` i18n: the arrow shows the word it is read with, in six languages (V2-358)
- `b826afb51e` Revert "vert: a take turned down is not said louder (V2-253)"
- `04ee89b64a` rouge: a take turned down is not said at its loudest (V2-253)
- `e0860e6e45` vert: a take turned down is not said at its loudest (V2-253)
- `0e8fca8cbe` docs: P-24, the evidence of the last pair and the decisions of the points left
- `c671ba7c59` rouge: a loud file turned down is not said to have saturated (V2-253, P24MotDeLaPriseTest#aLoudFileTurnedDownIsNotSaidToHaveSaturated)
- `e04dcb3c3d` vert: a loud file turned down is not said to have saturated (V2-253, P24MotDeLaPriseTest#aLoudFileTurnedDownIsNotSaidToHaveSaturated)
- `6c155f71a0` docs: P-24, the word of a take turned down
- `7c050b41cf` docs: red seen for the last green of P-24
- `fcfb63fd06` test: P-24's tests check the words of the stretched loop, the permission's wait and the second sheet
- `c348ab294f` docs: P-24 report
- `717f385ef3` test: the four lit chips of the voice page are named for what they are

Preuves des rouges : `docs/audits/ultra/rouges-constates/<sha du vert>/`, une par vert gardé (19), chacun rejoué pour de vrai, la classe entière, sur son parent puis avec la correction.

Trois verts annulés et refaits, sans réécrire l'histoire :
- `5e711f73e3` ne compilait pas (un import oublié) : annulé avec `82dae2756f`, qui le suivait ; refaits en `2495a7c2c8` et `5e1dae7da6`.
- `92a21ac60c` ne rendait pas son test vert : le test montait le volume à 2,2, où cette voix monte encore. Annulé (`b826afb51e`), test corrigé (`04ee89b64a`), refait en `e0860e6e45`.

V2-251 : le rouge de `theChoiceInPlaceIsInSight` s'arrête avant la question du défilement (ni le début ni la boucle n'étaient allumés : 2 puces sur 4). La partie « en vue » a été vérifiée à part : défilement retiré à la main, le test rougit en français et en arabe (essai non gardé).

## Ancien test changé
- `RepMotsAudioTracksTest` : le bord gauche se mesure à la rangée qui défile, plus à chaque puce. Phrase qui le remplace : V2-251, « Sous « Joue », je vois quel choix est en place avant de toucher. » Le haut et le bas restent vérifiés comme avant.

## Points laissés, avec la ligne voulue
- **C18-rythme-310** (`RvmPadSamples.kt`, l. 68, hors de la fiche) : `dismissSampleErrorBody`, appelé avant un son de pad, ne doit effacer que ce qui est `ofThePads` ; effacement complet seulement pour `import_folder`, `import_zip` et une fermeture voulue (appels dans `RhythmScreen.kt`, `AppRootTabRythme.kt` et les pages Live). `RvmPlaceOnLive`, `RvmStemToLive`, `RvmStemToPad` et `RvmStartRecording` écrasent aussi le message sans passer par `soundPlaced`.
- **C18-rythme-374, fichier stéréo chargé d'un seul côté** (`PadSamples.kt`, l. 252 à 264, hors de la fiche) : l'alerte lit le sommet affiché, moyenne des canaux, et vient trop tard. Voulu : garder le sommet par canal dans `SampleInfo`. Une prise au micro est mono : pas touchée.
- **C18-rythme-378** (`project-model`, hors de la fiche) : pour survivre à la fermeture, le niveau de la prise doit être écrit dans l'`AudioClip`.
- **S-74-2, « Refaire »** (`project-model/src/main/kotlin/com/pocketstudio/model/AudioTracks.kt`, l. 219, hors de la fiche) : `steps` doit compter `seconds + min(0, offsetMs) / 1000` pour un clip qui n'est pas une chanson ; `AudioEdits.passage` pourra alors aller jusqu'à la barre de mesure.
- **V2-354, mode complet** (`ui/AppRootTabVoice.kt`, interdit) : 360 × 780 dp, Guide ouvert, à 1,0 et à 1,3, la page n'a plus aucune hauteur et « Fichier son » fait 0 px. Voulu : `voicePageScrollsWhole()` vrai aussi quand il reste moins de 200 dp environ ; à 1,3, les onglets de `AppRootTabAudio.kt` (l. 129) doivent aussi céder de la place.

## À savoir
- V2-253 a demandé quatre paires gardées, plus une annulée ; C18-rythme-374, V2-355 et V2-358 deux chacune : les relectures neuves y avaient trouvé des cas oubliés.
- « Volume au max » peut faire descendre une prise (trop forte pour son volume, ou fichier au-dessus de -1 dBFS). L'appli dit alors « Ta prise est moins forte : elle ne sature pas. »
- Les tests ajoutés après coup (commits `test:`) n'ont pas de rouge commité. L'attente de la permission du micro et le conseil sur la feuille « Où va ta prise » ont été vérifiés en retirant leur ligne à la main : les deux tests rougissent (essai non gardé).
- **`P44OpeningTest` est instable, sans rapport avec ce lot** : il écrit son journal de prise sans attendre la fin, puis le relit ailleurs. Sur la base `731fa005c2` : 14 passages verts sur 14, mais 3 tests rouges, même message vide, dès que l'écriture est ralentie de 300 ms. Voulu : `.get()` après `j.write(…)`, `P44OpeningTest.kt`, l. 173 ; avec lui, tout est vert malgré la même lenteur.

## Vérifications de fin
- Appli, P24 et classes des fichiers touchés (`7c050b41cf`) : 920 tests, 4 rouges : deux `CountWordsTest` (base), `P44OpeningTest#aPadTooBigForTheMemoryIsNotSaidUnreadable` et `P57FermeSansMemoireTest#aMarkCutShortStillSaysIt` (instables).
- `:project-model:test` en entier (`7c050b41cf`) : 2 727 tests, 0 rouge, 1 sauté (`VoiceNotesFileCheck`, pas du lot).
- `scripts/bench/garde-transverse.sh` (`7c050b41cf`) : verte, 48 classes, 757 tests.
- Depuis, deux fichiers de tests seulement ont changé. Rejoué sur `fcfb63fd06` : P24, `P44OpeningTest` et `P57FermeSansMemoireTest` : 89 tests, 0 rouge. Puis un seul libellé de `P24PageVoixTest` a changé (`717f385ef3`) : classe rejouée, verte.
- `scripts/bench/selftest.sh` sur `fcfb63fd06` : vert, 401 verts, 0 rouge, 168 sautés (liste connue du banc).
- Pas vu : aucun siège IA, aucun balayage du tuto, rien sur un vrai téléphone.

## Ce qui n'est pas vert
- `CountWordsTest#aCountedWordGoesThroughThePluralRule` et `#everyCountHasItsFormsInEveryLanguage` : déjà rouges sur la base `731fa005c2`, rejoués dessus (2 tests, 2 rouges). `plurals.json` et `RvmPackImport.kt` sont hors de la fiche.
- `P44OpeningTest` et `P57FermeSansMemoireTest#aMarkCutShortStillSaysIt` : instables, verts au rejeu.

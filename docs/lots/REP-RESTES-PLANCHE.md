# REP-RESTES-PLANCHE : planche des morceaux, atelier, remix (correcteur)

Branche : `eq/rep-restes-planche`, partie de 737f119eb (tête finie de T18-03, qui contient 49, 28B, 24, 76b). Fusion à faire en premier : 78733ee77a (paquet 52) si la base ne le contient pas.
Consignes : `98e7d8c29:docs/audits/ultra/CONSIGNES-REPRISE-29-12.md` (elles font foi), puis `c53b7dabd:docs/audits/ultra/CONSIGNES-C18T.md`.

## Les restes à finir, dans cet ordre
1. **V2-045** (t18-03-rapport.md et relecture) : « garde l'ancien » reste affiché à tort si le morceau est remis dans la même partie après 6 s, ou remis dans le Live. StemBoardRouter.kt, PadPick.kt.
2. **V1-120** (c18t-49-rapport.md) : lignes voulues dans StemBoardScreen.kt.
3. **C18-remix-35**, ouvert. Source et phrase d'acceptation : `git grep -n 'remix-35' 0445a416f` (jamais fusionner cette branche) et docs/lots/. WorkshopScreen, WorkshopPieceSheet, StemBoard, CutShelfStore.
4. **V1-035** (t18-03-rapport.md) : les vieux morceaux d'atelier restent dans la liste. Aucun son de l'utilisateur ne s'efface : on trie ou on range, on ne supprime pas.
5. **V2-090** et **V2-046**, téléphone couché : les envois demandent encore de défiler (t18-03-relecture.md). Seulement si l'écran en cause est dans remix/ ; sinon « en partie » avec la ligne voulue.
6. **C18-remix-125** (c18t-28b-rapport.md) : RemixScreen.kt vers 968, gris au lieu d'ambre selon `r.followTempo` ; SongSections.kt vers 139 appelle encore `stretchFor`.
7. Détails jamais pris : **C18-remix-189** et **177** (`5962f9357:docs/lots/C18T-49.md`), **C18-rythme-54** et **143** (lot 28B : `5962f9357:docs/lots/C18T-28.md`). Un détail qui demande un fichier hors liste : « en partie ».

## Fichiers permis
app/…/remix/ : StemBoardRouter, StemBoardScreen, StemBoard, PadPick, WorkshopScreen, WorkshopPieceSheet, CutShelfStore, RemixScreen, CutScreen .kt ; rhythm/ : RvmStemBoard, RvmStemToPad, RvmLiveRemix, RvmRestage .kt ; project-model SongSections.kt ; textes neufs dans c18t_49.json (14 langues) ; tests neufs RepRestesPlanche*Test ; docs/decisions/rep-restes-planche.md ; docs/audits/ultra/rep-restes-planche-rapport.md et rep-restes-planche-relecture.md.

## Interdits
Tout le reste, dont AppRoot.kt, SessionScreen.kt, SoundBrowser.kt, RhythmViewModel.kt et les fichiers des autres discussions ouvertes : C18T-54, T18-07 (LiveScreen.kt et les Rvm du Live), REP-RESTES-PISTES (RvmTrackPush, RvmRecordNotes, RvmScenes, RvmAutomationPush, RvmAlone, RvmStemSolo, RvmMixer).

## Fin
`ANDROID_HOME=/opt/android-sdk scripts/bench/pre-vol.sh rep restes-planche`. Un seul message au chef : « fini <sha> » avec les points laissés, ou « bloqué : … ».

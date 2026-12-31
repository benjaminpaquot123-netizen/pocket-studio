# Lot REP-RESTES-PISTES

Tu es une équipe CORRECTEUR de Pocket Studio, lot REP-RESTES-PISTES (notes, pistes, automations, écoute seule). Ton chef d'orchestre est la session session_01NqonxZBBysqqWBbnsC2VTP. Ta branche : eq/rep-restes-pistes, partie de 416929e213668b13ae5b532a9c678155c65207dd (tête finie de T18-06, qui contient 49, 84, 86, 91B, T18-04, T18-05 et le paquet 52). Fusion à faire en premier : aucune.

Première lecture après CLAUDE.md : `git fetch origin ccr-80af1a1b-mn0wec eq/consignes-c18t`, puis `git show 98e7d8c2955f418f2568d4220f1ca7673a5c68f2:docs/audits/ultra/CONSIGNES-REPRISE-29-12.md` (consignes communes, elles font foi) et `git show c53b7dabda2dddf6ef1db8d580fbc62ddbd62d97:docs/audits/ultra/CONSIGNES-C18T.md`. Ta fiche est ce message ; copie-la dans docs/lots/REP-RESTES-PISTES.md au premier commit.

Les restes à finir, dans cet ordre (preuves et lignes voulues : les rapports et relectures nommés, dans docs/audits/ultra/ de ta base ; fiches C18T 58 à 91 : `git show 7bb06313e776686b82f630ad7c5c6b3e0fc6ee3b:docs/lots/C18T-NN.md`) :
1. C18-rythme-248 (c18t-84-rapport.md) : RvmTrackPush.kt vers 134.
2. Les deux gênes laissées par le lot 84 sur l'écoute seule d'une prise posée dans le morceau (c18t-84-rapport.md et relecture).
3. S06 (t18-04-rapport.md) : RvmRecordNotes.kt.
4. V2-056 (t18-04-rapport.md) : `spreadMelody`, RvmRecordNotes.kt.
5. V2-066 (t18-04-rapport.md) : ce qui reste.
6. S23, reste du lot 86 (c18t-86-rapport.md).
7. AIL-13, ce qui reste (RvmScenes.kt) : test et geste dans e0d85794f373027a5cfaa257e207e4d85e594c88 (`git fetch origin eq/c18t-ailleurs` ; copie la seule méthode utile, ne fusionne jamais) et doutes dans `1e5c44a77dc8775938638bc2b5889efa964144f3:docs/audits/ultra/c18t-doutes-rapport.md` (eq/c18t-doutes).
8. RvmAutomationPush.kt vers la ligne 15 : même lecture que celle corrigée par les lots 41 et 86 (c18t-86-rapport.md) ; prouve d'abord qu'un défaut s'entend ou se voit.
9. Limites connues du lot 86 (c18t-86-rapport.md) : C18-rythme-420, après annuler puis refaire, ou projet rouvert, enlever la courbe laisse le filtre ; C18-rythme-314, l'« Annuler » général laisse la bannière.
10. Détails jamais pris : C18-rythme-191, 193, 243 (fiche C18T-84), 429, 451 (fiche C18T-86), 316, 319, 405 (fiche C18T-83). Un détail qui demande un fichier hors liste : « en partie ».

Fichiers permis, dans app/…/rhythm/ : RvmTrackPush, RvmRecordNotes, RvmScenes, RvmAutomationPush, RvmAutomation, RvmAutomationRecord, RvmFilterSweep, RvmAlone, AloneListen, RvmStemSolo, RvmMixer, RvmMixerStrip, RvmMixerPush, RvmAuditionFx, RvmTogglePlay, RvmPerformanceListen, RvmTakePick .kt ; textes neufs dans c18t_84.json (14 langues) ; tests neufs RepRestesPistes*Test ; docs/decisions/rep-restes-pistes.md ; docs/audits/ultra/rep-restes-pistes-rapport.md et rep-restes-pistes-relecture.md. Pré-vol : `ANDROID_HOME=/opt/android-sdk scripts/bench/pre-vol.sh rep restes-pistes`.

Interdits : tout le reste, dont AppRoot.kt, RhythmScreen.kt, AcidScreen.kt, SessionScreen.kt, RhythmViewModel.kt, le moteur C++, et les fichiers des autres discussions ouvertes : C18T-54 (RvmAcidPages, RvmApplyChords, RvmAudioEdit, RvmClearTrackNotes, RvmPartIntent, RvmSongParts, RvmStartRecording, RvmTrackMaker, RvmUseInstrument, RvmWholeSong, PlayStrip, TrackBar), T18-07 (LiveScreen, RvmLiveCells, RvmStage, RvmLiveGrid, RvmLiveLaunch, RvmPerformance, RvmUndoDone, RvmHistory, RvmLiveReset, RvmPlaceOnLive), REP-RESTES-PLANCHE (dossier remix/).

Un seul message au chef par send_message : « fini <sha> » avec les points laissés, ou « bloqué : … ». Fins de tour : « ok ».

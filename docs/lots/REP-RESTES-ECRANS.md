# REP-RESTES-ECRANS : trois restes (Découper, barre du haut, message du moteur audio)

Rôle : CORRECTEUR. Branche `eq/rep-restes-ecrans`. Base : `eq/rep-filtre` `6a07889175a6cfcee5f639033a6373d80c5423a6`, plus `eq/rep-page-audio` `c943e4e56713bdbf69a083fbfeef4f74ef4463d9`.

## Points de la fiche
1. Écran Découper. « Même pendant ce message, je vois « ↓ N autres » et je peux appuyer dessus. »
2. « En hindi, petit téléphone, lettres à 200 %, tuto ouvert, je vois les tuiles du « + ». »
3. Interface à 130 %, message « moteur audio non démarré » ouvert. « Même avec ce message, j'atteins « Enregistrer ». »

Restes, si c'est petit : « Sauvegardé » agrandit la barre du haut en Mode complet ; à 130 % la phrase d'attente ne se lit pas quand « Sauvegardé » s'affiche.

## Fichiers
- `remix/CutScreen.kt`, `ui/AppRootTopBar.kt`, `ui/AppRootNotices.kt` (`ui/TopBar.kt` permis, non touché).
- Tests neufs : `RepRestesEcransCutChipTest.kt`, `RepRestesEcransNoticeTest.kt`, `RepRestesEcransNoticeBarsTest.kt`.
- `scripts/bench/garde-classes.txt` : + ces trois classes.

Base déplacée en cours de lot (2026-12-30, consigne du chef) : `eq/t18-14` ab2dff43c9f3461195b3ce03edb39ab523b3e68d (paquet 54) est fusionné par 2730c795d2a5a51d439adddcd73b10b02902bd66. Dix conflits : `mixer/QuickFx.kt`, `mixer/SimpleMix.kt`, `rhythm/RvmAutomation.kt`, `rhythm/RvmAutomationRecord.kt`, `ui/AppRootTopBar.kt`, `ui/AppRootTabVoice.kt` et `ui/AppRootTracks.kt` gardent la version de cette branche (plus récente, elle contient l'autre) ; `rhythm/RvmRecordNotes.kt`, `docs/PROGRESS.md` et `EN-COURS.md` prennent celle de `eq/t18-14`.

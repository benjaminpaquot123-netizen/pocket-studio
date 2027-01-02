# Lot REP-RESTES-MIX : les restes du mixage, des effets et des courbes

Correcteur ; branche `eq/rep-restes-mix`, partie de eda73f2c51021600f6fceae1c8d39460b6c60993, avec `eq/p-02` et `eq/p-37` fusionnés.

## Points, avec leur phrase d'acceptation
1. S23 (moyen) « Un volume qui suit une courbe me le dit en Mode simple. » mixer/SimpleMix.kt, dans StripBody sous MixFader, et près de mix_reset quand au moins une piste est concernée : le texte déjà traduit de ControlSpot.kt « Une courbe fait bouger ce réglage pendant la lecture. ». SimpleTrack (ui/AppSpaces.kt) doit savoir que le volume a une courbe ; il est rempli dans ui/AppRootTracks.kt.
2. C18-rythme-420, reste (moyen) « Après avoir fermé et rouvert le projet, enlever la courbe enlève aussi le filtre qu'elle avait posé. » L'origine du filtre vit aujourd'hui dans curveMemory.sweptFilters (RvmAutomation.kt, RvmAutomationRecord.kt, RvmFilterSweep.kt) et se perd à la fermeture : il faut un champ enregistré dans Insert (project-model Effects.kt), avec une valeur par défaut. Un filtre posé ou retouché à la main reste.
3. S-60-1 « Je change d'ambiance d'effets ou je touche « Aucun » : l'appli ne me demande confirmation que si j'ai réglé des effets moi-même. » mixer/QuickFx.kt : marque enregistrée dans Channel (project-model Project.kt), vraie quand l'assistant pose ses effets, fausse à toute retouche. Regarde docs/DECISIONS.md et docs/decisions/ pour C18-rythme-390 ; si ta réparation remplace cette décision, cite l'ancien texte dans docs/decisions/rep-restes-mix.md.
4. V2-382, reste : dans live/LiveFx.kt, MacroKnobs reçoit les mêmes `defaults` que dans QuickFx.kt.
5. V2-165, reste : le Mode simple du mixage écrit « +3 » tout seul ; il faut un mot compréhensible (voir levelWords dans mixer/MixerScreen.kt), sans dB : SimpleNoDecibelTest l'interdit.
6. Tour7MixEntryAboveGuideTest#phoneAt100, rouge hérité : trouve la cause ; répare l'appli si c'est un vrai défaut, ou réaligne le test avec la phrase qui remplace l'ancienne. Si la cause est hors de tes fichiers, écris la ligne voulue dans le rapport.

Un ancien projet doit s'ouvrir sans perte avec les deux champs neufs : un test pour chacun. Première étape : le test rouge de chaque point ; vert d'emblée = « déjà fait », avec le test en preuve.

## Fichiers permis (sous app/src/main/java/com/pocketstudio/app/)
mixer/SimpleMix.kt, QuickFx.kt, MixerScreen.kt, ControlSpot.kt ; live/LiveFx.kt ; ui/AppSpaces.kt et ui/AppRootTracks.kt (pour SimpleTrack seulement) ; rhythm/RvmAutomation.kt, RvmAutomationRecord.kt, RvmFilterSweep.kt, RvmInserts.kt, RvmMixer.kt ; RhythmViewModel.kt pour un champ ou une façade seulement ; project-model : Effects.kt, et Project.kt pour Channel seulement. Si l'assistant pose ses effets dans un autre fichier, la marque peut y être posée, sauf fichier interdit ; à dire dans le rapport.

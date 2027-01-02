# Lot RESTES-2 (correcteur, branche eq/lot-restes-2)

| Défaut | État | Preuve / cause |
|---|---|---|
| CMA-62 | fait | `Restes2CurveStepsTest.aCurveOfEightBarsIsSentWhole` : `NativeEngine.setAutomationMode` coupait `loopSteps` à 64 ; borne = `CURVE_STEPS` (128, comme `AutomationLane.STEPS` et `Automation::kSteps`, tient sur les 8 bits de la commande). Commentaires « 64 » mis à jour (`AutomationCard.kt:144`, `Engine.cpp:1439`). |
| DIALOG-126 (reste) | fait | `Restes2OutlineTest.theWizardsChorusIsOneRefrainInThePlan` (et `aPartPlacedTwiceByHandStillCountsTwice`) : les lignes de Morceau étaient déjà groupées par section (`songSections`) ; c'est le « Plan : » qui comptait chaque morceau (Refrain ×2 → Refrain 2 ×2…). `songPlanNames` (SessionScreen.kt) le compte par section, une partie posée deux fois à la main reste « Couplet ×2 » (F39PartsTest vert). |
| SONS-01 | déjà fait | `Restes2AcidKeyNamesTest.everyNoteATutoAsksOnThe303IsAKeysName` : dans techno, acid_techno, jungle et drill, en toutes les langues, chaque note qu'une étape de la 303 nomme (La#, A#) est le nom d'une touche du clavier de la 303. Les Si♭, Mi♭, Fa♯ de jungle, drill et techno sont des étapes de piano roll (basse, accords, mélodie), pas de la 303 ; le Fa# d'acidcore.json:128 (guide, kick) est aussi le nom de la touche. |

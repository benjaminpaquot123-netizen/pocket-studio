# Lot SON-TUTO

Guides et tuto des 4 styles dont la mélodie a changé de son (SON-INTÉGRATION M2) :
trap « Basse pincée », phonk « Voix robot », grime « Supersaw », reggaeton « Arpège ».

## Fichiers touchés (liste exacte)
- `scripts/guides/make_guides.py`
- `project-model/src/main/resources/guides/{trap,phonk,grime,reggaeton}.json` (régénérés)
- `project-model/src/main/resources/i18n/<langue>/guide.json` (en, nl régénérés ; ar, de, es, hi, id, it, ja, ko, pl, pt-BR, tr, zh-CN : mêmes 5 phrases, à la main, car `GuideParcoursTest` exige toutes les langues)
- `project-model/src/main/resources/tutos/{trap,phonk,grime,reggaeton}.json`
- `project-model/src/main/resources/i18n/<langue>/tuto_hiphop.json` et `tuto_autres.json` (reggaeton) : 13 langues, textes du tuto de ces 4 styles
- `project-model/src/test/kotlin/com/pocketstudio/model/guide/GuideActionsTest.kt`
- `docs/lots/SON-TUTO.md`

## Test
`GuideActionsTest.theGuideAndTheTutorialNameTheMelodysNewSound` : la carte « sound.lead » nomme le son entendu, aucun titre « La 2e basse », ni le guide ni le tuto ne citent l'ancien son (trap cloche, phonk cowbell, grime chiptune, reggaeton cuatro).

Correction : `aCopyPastTheLongEffectsLimitIsRefused` pose lui-même une réverbe sur la piste de la mélodie, car le préréglage « Petite pièce » de la mélodie du grime n'en pose plus.

## Relecture neuve
Verdict OK. Points laissés (cosmétiques) :
- phonk, carte du pad « sous la cloche » : juste (la cloche reste le contre-chant), mais le tuto dit « sous la voix robot ».
- grime, carte « Le lead : Petite pièce » : la phrase générique « L'écho s'entend entre les notes » reste (même texte pour tous les styles, déjà là avant).
- EN : « icy and square » (guide) contre « icy and tight » (tuto).

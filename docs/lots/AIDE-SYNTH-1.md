# Lot AIDE-SYNTH-1

Branche `eq/lot-aide-synth-1`. Textes neufs dans `i18n/<langue>/aide1.json` (zone `aide1`, ajoutée par le chef, cdaf9a8ff).

| Défaut | Phrase d'acceptation | Correction | Test |
|---|---|---|---|
| CMA-96 | En Mode simple, l'aide ne cite que des boutons du Mode simple. | `Glossary.BRICK` lit le mode : en simple, texte sans « Structure › Parties » ni carré, qui cite « Mon morceau » (idée reprise d'a4bda9317, textes neufs). | `AideSynth1HelpTest.theBrickHelpFollowsTheMode` |
| DIALOG-137 (fr) | Quand j'ouvre l'aide « Pages et packs », elle parle des boutons que je vois. | Texte neuf : le bouton au nom du style (▾), « Annuler » sous les pads quelques secondes après un changement. | `AideSynth1HelpTest.thePagesHelpNamesTheButtonsOnScreen` |
| SONS-37 (fr) | Quand je vois Legato ou Humaniser dans le piano roll, une étiquette me dit ce qu'ils font. | Étiquettes « Legato (notes liées) » et « Humaniser (temps moins raide) » (anglais inchangé). | `AideSynth1RollLabelsTest` |

Note : l'ancien texte de « Pages et packs » reste traduit dans `ultra3z5.json` (fichier hors lot) ; il est cité dans le commentaire de `ScreenHelp.PADLIVE_PAGES` pour que `noTranslationIsLeftUnused` reste vert. Un lot de ménage pourra retirer la clé et le commentaire ensemble.

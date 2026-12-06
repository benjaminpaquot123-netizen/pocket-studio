# Lot L02-MIXAGE (correcteur, branche eq/l02-mixage, base 3a47cd5a)

Textes du Mix : ils vivent dans `project-model/src/main/resources/i18n/*/mixer.json` (14 langues), pas dans l'appli.

| Défaut | État | Test | Rouge | Vert |
|---|---|---|---|---|
| CMA-51 | laissé | (retiré) | ee9f8f14 | 198c4dd8, annulé par 25f03d28 |
| CMA-50 | corrigé | L02MixTest#cma50_aTouchOnAStripsHeadColourBarAndNameOpensItsSheet | 03f61148 | 02cba45f |
| CMA-72 | corrigé | L02MixTest#cma72_theDrumsStripLeadsToEachPadAndItsReverbSend | aa850a32 | 2ae37097 |
| CMA-73 | laissé (pas reproduit : la flèche « › » se voit, un glissé de côté sur un fader amène les tranches) | L02MixTest#cma73_moreStripsAreToldAndASideSlideOnAFaderBringsThem | 6fccc1c6 (déjà vert) | — |
| DIALOG-85 | corrigé | L02MixTest#dialog85_anAmbienceOverAHandSetChainAsksFirst, #dialog85_anAmbienceOverNothingHandSetIsTakenAtOnce | 0ed102fb | 1285ee09 |
| CMA-69 | corrigé | L02MixTest#cma69_aMutedStripsMeterStaysAtZero | 6fccc1c6 | 91e1c2f9 |
| DIALOG-04 | laissé | — | — | — |
| DIALOG-07 | laissé | — | — | — |
| DIALOG-08 | laissé | — | — | — |
| DIALOG-87 | corrigé | L02MixTest#dialog87_anAmbienceOfQuickControlsOnlyIsCountedOnTheStrip | 291de915 | e366828c |
| DIALOG-89 | corrigé | L02MixTest#dialog89_aTouchOnThePadAwayFromItsDotSetsNothing | 816d810d | 084aad05 |
| CMA-64 | corrigé | L02MixTest#cma64_atTwiceTheTextTheMovesButtonReadsWhole | 9580409a | 7fb5789c |
| DIALOG-88 | corrigé | L02MixTest#dialog88_panAndColourValuesShowTheirScale | dfaa9853 | cbb59997 |
| SONS-52 | laissé | — | — | — |

Corrigés : 9/14. Partiels : aucun. Laissés : CMA-51, CMA-73, DIALOG-04, DIALOG-07, DIALOG-08, SONS-52.

## Demandes
- CMA-51 : arbitrage du chef. « Glisser depuis le milieu du fader le bouge » contredit F024 option A (`Tour9MixScrollTest#f024_aSlideFromTheProFadersMiddleScrollsAndMovesNothing` : depuis le milieu, la page défile). Le Mix défile en hauteur, donc les deux ne tiennent pas ensemble ; essais : prise lente (60 ms), puis « la page d'abord » au passage final. Pour le tuto : `app/.../tuto/TutoPanel.kt`, `TutoController.kt` : l'étape doit accepter le volume réglé par un toucher sur le bouton du fader (ou le décrire : « pose le doigt sur le bouton blanc »).
- DIALOG-04 : `TutoController.kt` (`sendNote`, réglé depuis `AppRoot.kt:2145`) : l'aide de l'envoi nomme l'instrument du tuto, pas la piste ouverte.
- DIALOG-07 : `AppRoot.kt` : la « Pompe » posée d'office vient de là, pas de la boîte d'effets.
- DIALOG-08 : `TutoPanel.kt` : la carte du tuto se cache quand la boîte d'effets s'ouvre.
- SONS-52 : `app/.../mixer/SimpleMix.kt:529` (hors liste) : graduations à passer par `ltrNumber`.

## Captures
`app/screenshots/tour9/mix_pro.png` réenregistrée (coins de la barre de couleur, désormais dans la tête cliquable de la tranche, CMA-50) ; écran entier regardé, rien d'autre ne bouge.

## Relecture neuve (sous-agent)
Rien de grave. Repris : une ambiance prévient aussi quand seuls les réglages rapides ont été touchés à la main, et « Annuler » est prouvé (`L02MixTest#dialog85_cancelKeepsHandSetQuickControls`).
Notés, hors lot :
- `RhythmScreen.kt:1646` affiche encore « Gauche %d » / « Droite %d » sans « % ». Demande : ce fichier, pour le raccord avec DIALOG-88.
- Une piste coupée par le solo d'une autre garde son vumètre (CMA-69 ne couvre que la piste muette).
- Le badge compte chaque réglage rapide déplacé (voulu par DIALOG-87).
- La tranche du pad suppose que la batterie est sur le canal 0.
- CMA-72 prouve que l'envoi s'affiche, pas qu'on le règle.

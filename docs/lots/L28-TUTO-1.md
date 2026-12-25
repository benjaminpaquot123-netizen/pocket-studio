# L28-TUTO-1 (tuto 2/6) : rapport

Branche `eq/l28-tuto-1`, base `e8060c80e`.

| Défaut | État | Preuve |
|---|---|---|
| CMA-51 | corrigé (rouge puis vert) | test ciblé L28 du fader pendant le tuto |
| DIALOG-04 | corrigé (rouge puis vert) | aide de la bande de droite |
| DIALOG-08 | corrigé (rouge puis vert) | fiche du tuto dans la boîte d'effets |
| CMA-70 | corrigé (rouge puis vert) | bouton « Je le fais » après « Montre-moi » (14 langues) |
| SEA-09 | corrigé (rouge puis vert) | `L28TutoPartLengthSpotTest` : le cadre est sur la partie, plus sur ▶ |
| SONS-16 | corrigé (rouge puis vert) | `L28TutoTwoStrengthsTest` : « à deux forces » compte comme une demande de nuance |
| SONS-30 | pas reproduit | `L28TutoAnalogBassTest` vert sur la base, gardé comme garde-fou |
| SEA-37 | laissé | l'ordre vient de l'assistant (WizardScreen, SongShape), hors liste |

Tests de fin : `:project-model:test` vert (I18nCatalogTest compris), `:app:testDebugUnitTest --tests '*Tuto*' '*L28*' '*KoreanRegisterTest'` vert,
captures tuto/mixer/session réenregistrées sans changement, `selftest.sh --cas` vert,
`tuto-sweep.sh` : 0 chapitre bloqué, 3 graves `velocite-non-verifiee` déjà connus (afro_house, disco, liquid_dnb), aucun neuf.

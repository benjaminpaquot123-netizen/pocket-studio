# REP-BANC-INSTABLES : rapport et pages de cause

Branche `eq/rep-banc-instables`, partie de `ccr-80af1a1b-mn0wec`. Écrit au fil de l'eau (Petit Poucet).

## I2 : `WizardPlainWordsTest#inTheModeSimpleTheKickStepExplainsTwoStepAndHidesTheLetters`

### Constat (mesuré, 2026-12-22)
- `./gradlew :app:testDebugUnitTest --tests '*Wizard*' --offline` : 76 tests, 1 rouge :
  `WizardPlainWordsTest.kt:91`, « The component with TestTag = 'wizard_plain_words' is not displayed! ».
  La classe seule : verte.
- Rejeu dans une seule JVM (`JUnitCore.runClasses`), les dix classes « Wizard » jouées avant elle : rouge, même message.
- Bissection : chaque classe seule devant elle : 0 rouge sur 10. Retrait une à une : il en faut deux, dans cet ordre.
  Ordre minimal fautif : `L35WizardFoldsTest` → `Restes4WizardPreviewTest` → `WizardPlainWordsTest`.

### Cause (prouvée par sonde, pas par impression)
Sonde jetable (non commitée) : même écran que le test, lecture du magasin de plis et du cache des titres.

| Classes jouées avant | pli « Kick (grosse caisse) » dans le magasin | cache du titre avant / après | hauteur de la carte |
|---|---|---|---|
| L35 seule | plié | 64 / 64 | 411 dp (ouverte) |
| Restes4 seule | ouvert | 192 / 64 | 411 dp (ouverte) |
| L35 puis Restes4 | plié | 192 / 64 | 80 dp (pliée) : les mots simples sont coupés |

1. `app/src/test/java/com/pocketstudio/app/library/L35WizardFoldsTest.kt:46` (`aFoldedLineCardStillShowsItsSwitch`) plie la
   carte du kick par un clic sur son titre. Elle ne fournit pas de magasin de plis : le pli va dans le défaut de
   `LocalFoldStore` (`ui-components/src/main/java/com/pocketstudio/ui/Components.kt:110`), un seul magasin en mémoire
   pour tout le processus. Rien ne le remet à zéro entre deux tests (`BenchPristine` ne connaît pas les plis).
2. `app/src/test/java/com/pocketstudio/app/library/Restes4WizardPreviewTest.kt:22` montre la même carte en xxhdpi : elle
   laisse la hauteur du titre en pixels (192) dans le cache statique `headerBottoms` (`Components.kt:157` et `:162`).
3. `WizardPlainWordsTest` (densité 1) montre l'assistant sans magasin de plis à lui : la carte part avec 192, le
   titre se mesure à 64, la valeur change, la carte se recompose et se plie (`Components.kt:181`).
   `wizard_plain_words` existe mais il est coupé : « is not displayed ».

Classes qui salissent : **`L35WizardFoldsTest`** (le pli fuit) avec la complicité de **`Restes4WizardPreviewTest`**
(le cache en pixels d'une autre densité). Les deux sont hors de ma liste de fichiers.

### Trouvaille hors lot (à trier par le chef, non touchée : `ui-components/src/main/**`)
Ligne « L35 seule » du tableau : le pli est bien dans le magasin, le cache vaut la mesure (64), et la carte s'affiche
**ouverte** (411 dp). Elle ne se plie que si la hauteur mesurée diffère du cache. Hypothèse, non prouvée : la clé du pli
est écrite pendant la composition du titre (`Components.kt:288-290`), après que la carte l'a lue (`:181`), et cette
écriture ne recompose pas la carte. Si c'est aussi vrai dans l'appli, une carte pliée par l'utilisateur peut se rouvrir
à l'affichage suivant. À vérifier par un test d'appli avant d'en dire plus.

### Rouge
`app/src/test/java/com/pocketstudio/app/library/WizardPlainWordsOrderTest.kt` joue les trois classes dans l'ordre
fautif, dans sa JVM : rouge (1 test, 1 échec, 17 s).

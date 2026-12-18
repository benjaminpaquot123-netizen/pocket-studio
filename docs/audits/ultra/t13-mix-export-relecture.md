# Relecture T13 MIX-EXPORT
Relu : 75c2758b

Périmètre : `git diff origin/ccr-80af1a1b-mn0wec...HEAD -- app/` (lecture seule, sans compilation). Aucun code audio temps réel touché : rien à signaler côté callback (ni allocation ni verrou).

## Bloquant
- Aucun.

## Grave
- Aucun.

## Mineur
- `AutomationCard.kt:883-946` (P-G1/S-g1) : la zone de dessin couvre maintenant aussi l'échelle des valeurs (56 dp à gauche). Avant, cette bande servait de poignée pour faire défiler la page dans la carte « Courbes » ; désormais un glissé vertical qui part de l'échelle dessine sur les premières cases (detectDragGestures prend toutes les directions). Avec plusieurs courbes empilées, il ne reste pour défiler que les rangées d'outils et l'axe du temps. Choix assumé par le lot, mais à surveiller au prochain tour de testeurs (risque d'un point posé par erreur en voulant défiler). Le calcul des positions reste juste : `unitAt` retire bien `leadPx` et divise par la largeur du seul Canvas.
- `Console.kt:345` : `CAP_GRAB_Y` (20 dp) remplace `FADER_GRAB` (32 dp) dans `capDrag`, donc aussi pour les faders du Mix Simple (`SimpleMix.kt:565`, sans `capX`). Le Simple, pensé pour les débutants, a une prise verticale plus étroite sans que ce soit dans la liste du lot ni prouvé par un test du Simple. Le capuchon (14 dp de haut) reste bien couvert ; seulement une prise moins généreuse. `FADER_GRAB` reste utilisé par `QuickFx.kt:291` (32 dp) : deux tailles de prise coexistent.
- `ExportOptions.kt:55` : un `bits` choisi auparavant (16 ou 24, par exemple quand le limiteur était actif) s'applique maintenant aussi sans limiteur en WAV, alors qu'avant le WAV sans limiteur sortait toujours en 32 flottants. Un utilisateur qui coupe le limiteur après avoir touché « 24 bits » exporte en 24 bits (pics au-dessus de 0 dB écrêtés). C'est le but de S-g20, l'avertissement « Le son risque de saturer » le dit, mais seulement dans le panneau déplié ; le résumé replié passe en orange, sans le mot « saturer ».
- `ExportOptions.kt:162` : en FLAC sans limiteur, l'avertissement s'affiche en permanence (FLAC plafonné à 24 bits, aucun choix ne le fait disparaître sauf rallumer le limiteur). Message vrai, mais un peu insistant.
- `Console.kt:241-250` (S-g11) : le badge FX cliquable fait environ 18 × 14 dp, bien sous les 48 dp conseillés ; la description d'accessibilité est là, la cible tactile reste petite.
- `MyExports.kt:98` : un `openFileDescriptor` par ligne de la liste (sur `Dispatchers.IO`, erreurs rattrapées) ; correct, juste un peu plus lent avec beaucoup de fichiers.
- `StemExports.kt:46-58` : noms de fichiers avec accents et lettres non latines (`\p{L}`), préfixe `%02d-` gardé par `RhythmViewModel.kt:11528`, donc aucun écrasement possible même si deux étiquettes coïncident après traduction (piste « Drums » et batterie traduite « drums » en anglais). Rien à corriger.

## Tests
- `T13MixFaderScrollTest` : rouge sans la correction (glissé 24 dp sous le capuchon, pris avec l'ancienne prise de 32 dp ; glissé sur le vumètre à la hauteur du capuchon, pris sans `capX`). Bonne preuve.
- `T13MyFilesSizeTest` : fournisseur factice avec SIZE = 0 et vrai fichier de 69 Mo ; rouge sans `bytesOf`. Bonne preuve.
- `T13StemBitsTest` : le premier test échouait avant (24 forcé à 32 et rangée masquée) ; le second vérifie l'apparition et la disparition de l'avertissement. Bonne preuve.
- `T13AutomationDrawTest`, `T13AutomationCountTest`, `T13StemNamesTest` : lus en surface, cohérents avec le code changé.

Verdict : 0 bloquant, 0 grave

# C18T-92 : relecture neuve
relu : c8e51ac1986930a8fe8c9c5b05c7f0e6d47e93b2

## Méthode
- Lu : le diff `c5d88f6b~1..a381794f`, la fusion `10d069e9` comparée à ses deux parents, le rapport, les écrans appelants, les 14 fichiers de langue.
- Lu aussi : les résultats de tests déjà présents sur la machine (écrits après la fusion). Les trois classes du lot : 8, 5 et 2 tests, 0 rouge.
- Pas joué par moi : aucun test, aucune capture, aucun appareil. Les rouges d'avant correction, les captures de référence, la garde transverse et le self-test sont repris du rapport, non revérifiés.

## 1. Clavier zoomé : tenue
- `synth/SynthScreen.kt:487` : texte du téléphone × taille de l'interface (jamais comptée sous 100 %), seuil 1,15.
- Mesures lues dans les résultats, sur 360 × 780 dp : à 130 %, touche de 330 à 480 dp pour un sol à 520 ; à 115 %, sol à 598 ; sur 360 × 740 à 130 %, sol à 489. Le test joue le pied de la touche et vérifie qu'elle ne bouge pas après la note.
- À 100 % et à 85 % avec un texte normal, la condition donne le même résultat qu'avant. Un texte de téléphone à 115 % ou plus la remplit toujours, à toute taille d'interface.
- Paysage, tablette droite et mode complet ne passent pas par cette ligne ou en sont exclus (`simple && !tabletUpright`).
- `Tour8KeyboardBigFontTest` : son résultat n'était pas parmi ceux que j'ai lus ; à confirmer par le passage en cours.

## 2. V1-246 : tenue sur la page « Ma voix »
- `audiotracks/AudioTracksScreen.kt:318` : « Mon morceau » est bien le nom de l'onglet (`ui/Spaces.kt:119`). Les 14 traductions de la phrase contiennent le nom de l'onglet dans leur langue, comparé une à une, arabe compris.
- `audiotracks/AudioTracksScreen.kt:246` : « Réglages › Latence » existe en Simple (`settings/SettingsScreen.kt:136`, `ui/AppSpaces.kt:404`), avec la même phrase dessous.
- Aucun autre texte de ces trois fichiers visible en Simple ne nomme un onglet absent (tous les textes de `AudioTracksScreen.kt` relus). Hors de ces fichiers : non cherché ici, le rapport nomme deux restes.

## 3. C18-morceau-34 : tenue
- `synth/PlayPanel.kt:105` et `107` : le chiffre écrit et le chiffre lu à voix haute ont le même arrondi. Ce réglage n'est affiché nulle part ailleurs dans l'appli. Plus aucun pourcentage tronqué dans ce fichier.
- Texte entier à 100 et 200 % : vérifié par le test sur le panneau seul, pas dans l'écran complet.

## Constats
1. Mineur. `AudioTracksScreen.kt:246` : le chemin ne dit pas que « Réglages » se trouve derrière « ⋮ » ; ce n'est pas un onglet visible. Le but (des prises calées) est dit, mais plus le mot « Astuce ». Choix imposé par « aucun texte neuf », dit au rapport.
2. Mineur. `AudioTracksScreen.kt:318` : en Simple, la carte ne relie plus « Tout le morceau » grisé au morceau vide. Dit au rapport.
3. Mineur. `synth/FloatingKeyboard.kt:135` (hors liste) : le même seuil `BIG_LETTERS` y ignore encore la taille de l'interface ; le titre du clavier flottant peut se couper à 130 %. Existait avant le lot, absent du rapport ; effet non mesuré.
4. Mineur. `SynthScreen.kt:729` : le commentaire du seuil parle encore de la seule taille du texte.
5. Mineur, non testé. Interface à 130 % avec texte du téléphone à 130 ou 200 % : aucun test du lot ne croise les deux agrandissements. La disposition y était déjà la même avant le lot, donc pas un recul, mais rien ne prouve que la touche y reste entière.
6. Mineur, non testé. Tutoriel ouvert à 115 ou 130 % : l'ordre du Clavier change aussi là, sans test du lot.

## Tests
- Les tests du zoom à 115 et 130 %, de la page voix en Simple et de la longueur (0,296 et 0,999) exigent des valeurs que l'ancien code ne donne pas : ils rougiraient sans la correction.
- `at100TheKeyboardKeepsItsOrder`, `theWayOfTheTipExists` et `theFullAppKeepsStructure` sont des témoins, verts aussi sans elle. Le rapport ne le dit que du dernier.
- Le test de la page voix ne joue que le français et l'anglais ; les autres langues sont vérifiées ici par lecture seulement.

## Fusion, rapport et périmètre
- `padlive/PadLiveScreen.kt:538-542` : `SOUNDS_LAND_MS` et `padWithRoom` gardés tous les deux ; les autres écarts avec chaque parent viennent de l'autre. Rien de perdu ni d'ajouté.
- Les trois fichiers de code sont identiques entre `a381794f` et la tête.
- Périmètre respecté : trois fichiers, trois tests neufs, le rapport, le conflit. Aucune clé neuve. Aucun nom de modèle dans les commits du lot.
- Rapport : mesures du Clavier conformes aux résultats lus. Garde transverse, `:project-model:test` et self-test datent de `a381794f`, pas de la tête fusionnée ; le rapport le dit.

Mise à jour du 2026-12-24 (PRÉPA-50) : `relu` passe de e74aabd528 à c8e51ac198. Ce n'est pas une nouvelle lecture du code : `git diff` entre les deux ne montre aucun changement hors `docs/` (seulement : `c18t-92-rapport.md`).

Verdict : 0 bloquant, 0 grave

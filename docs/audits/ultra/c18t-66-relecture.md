# Relecture C18T-66

relu : b235a4903dd2232fe1785394cb10981072db7b55

## Méthode

Relecteur neuf (`66ca53e7a..b235a4903`).
Relecture par lecture seule : aucun test ni Gradle lancé. Les « rouge avant » sont déduits de l'ancien code, pas rejoués. Les numéros de ligne sont ceux de b235a4903.

## Défauts

- **C18-rythme-253 : tenu.** `DefaultNames.kitPad` garde le nom entier jusqu'à 23 lettres ; au-delà, il finit par « … » après un mot entier. La limite est la même pour les 16 pads, donc le nom ne devient pas « Perso ». Avant, `take(18)` coupait dans le mot : le test échouait pour la bonne raison. Un kit chargé avant cette version reste coupé jusqu'à son rechargement (dit dans le rapport). Voir aussi le constat 2.
- **C18-rythme-299 : tenu.** « Reste 2 » et « Reste · chanson » se traduisent sur un pad de rythme comme sur un pad live. Une piste nommée « Reste » n'est pas traduite. Avant, « Reste » manquait dans `STEMS` : bonne raison. Reste d'une piste nommée par l'appli : constat 3.
- **C18-rythme-300 : tenu.** `RemixVoice.isCut` reconnaît « Reste N » et « Reste · … », et `kitName` les écarte. Avant, le kit devenait « Perso » : bonne raison.
- **C18-rythme-301 : tenu.** Le test fabrique le nom avec `stemPad` puis lit `shownOnPad`, sans passer par le vrai bouton. J'ai suivi le vrai chemin par lecture : `RhythmViewModel.kt:7487-7494`, puis `padName`, puis `shownOnPad`. Il donne le même résultat.
- **C18-rythme-303 : tenu.** « Autres sons du kit » enregistre le nom français (`LibraryScreen.kt:434-435`), et « (pad N) » est relu et traduit. En Mode simple aussi, car les mots du kit n'y sont pas remplacés. Avant, « Charley ouvert (pad 9) » restait en français : bonne raison.
- **C18-rythme-304 : tenu.** « ❄ » suivi d'un nom de l'appli, enregistré dans n'importe quelle langue, suit la langue du moment. « ❄ Ma basse » ne change pas.
- **V1-150 : en partie.** Tenu dans « Effets du pad » du Mix (`Console.kt:556, 590, 596`). Le numéro est encore dit deux fois dans le menu du pad (`KitAndPadSheets.kt:271` et `:276`), dans la bibliothèque (`AppRoot.kt:896`) et dans les effets ouverts depuis l'appli (`AppRoot.kt:981`). Ces fichiers sont interdits au lot, et le rapport le dit. La phrase d'acceptation, prise telle quelle, n'est donc pas encore vraie partout. Le « corrige: V1-150 » de l'en-tête du rapport doit se lire avec sa réserve « en partie ailleurs ».

Règles du dépôt : rien à signaler. Seuls les 9 fichiers annoncés changent, aucun n'est interdit. Je n'ai vu ni nom de vendeur, ni secret, ni audio, ni nom de modèle d'IA dans les commits. Les commentaires de code sont en anglais. Les numéros de ligne de « Non pris » (`KitAndPadSheets.kt:271` et `:276`, `AppRoot.kt:896` et `:981`, `PadSamples.kt:38`) sont exacts. Le diff contient bien 26 tests, et mon décompte par lecture donne aussi 16 rouges et 10 verts sur l'ancien code.

Nom affiché réenregistré : le lot n'ajoute aucun cas. Les champs de renommage (`TrackBar.kt:309`, `AudioTracksScreen.kt:500`, `ProjectsScreen.kt:305`) étaient déjà préremplis avec le nom affiché, et « OK » sans rien changer l'enregistre. Un nom entier de l'appli, avec ou sans « ❄ », reste reconnu ensuite dans toutes les langues. `LibraryScreen.kt:400` n'enregistre que si le nom a changé, et `PadModes.kt:124` seulement à la frappe.

## Constats restants

1. **Mineur, ancien, absent de « Non pris »** : `RhythmViewModel.kt:2374`. Poser sur le pad 5 un son dont le nom est déjà pris par un autre pad affiche « « Clap (pad 5) » est sur le pad 5, à la place de… » : le numéro est dit deux fois, comme dans V1-150. Correction : `besideItsNumber(…, lane)`. Le fichier est interdit au lot ; à ajouter à « Non pris ».
2. **Mineur, ancien, réduit par le lot** : `DefaultNames.kt:117` et `:214`. Le pack « Sélection Reggaeton et afro » (27 lettres, `scripts/packs/libraries.json:3745`) s'enregistre « Sélection Reggaeton… ». Ce nom raccourci n'est pas une clé de traduction : appli en anglais, le bouton du kit reste en français, alors que « Reggaeton and afro selection » existe. Avant, il montrait « Sélection Reggaeto », déjà en français. C'est le seul pack du catalogue à la fois traduit, de type « Sélection » et trop long ; je n'ai pas vérifié les noms des kits des banques de sons.
3. **Mineur, ancien, choix en partie assumé** : `StemBoardRouter.kt:285, 299, 597`. Envoyer « Reste » vers une piste crée une piste « Reste 1 », nommée par l'appli. Elle reste en français dans l'appli en anglais, alors que « Voix 1 » s'y traduit. La décision le dit (« une piste « Reste » ou « Reste 1 » reste telle quelle »), mais pas que l'appli donne elle-même ce nom.
4. **Mineur, neuf** : `DefaultNames.kt:225-234`. Un son de l'utilisateur dont le nom est exactement un mot du kit peut être traduit à tort. Scénario : appli en anglais, fichier « Snare » posé sur le pad 9 alors que le pad 3 montre déjà « Snare ». Il s'enregistre « Snare (pad 9) » et devient « Caisse (pad 9) » en français. Sans le « (pad 9) », il ne serait pas traduit. Seul l'affichage change, le nom enregistré reste intact.
5. **Mineur, neuf** : `DefaultNames.kt:183`. `shown(base)` est appelé deux fois à chaque « ❄ ». Un nom fabriqué avec beaucoup de « ❄ » à la suite (jusqu'à une quinzaine ou un peu plus dans un nom de projet de 40 signes) double le calcul à chaque niveau et peut ralentir l'affichage. Pas de récursion infinie, pas de plantage, et aucun usage normal n'y mène. Correction : garder le résultat dans une variable.
6. **Mineur, neuf, théorique** : `DefaultNames.kt:124`. `trimEnd { !isLetterOrDigit() … }` retire aussi un signe combinant final. Un nom de kit en hindi de plus de 23 signes pourrait perdre la dernière voyelle avant « … ». Aucun kit du catalogue n'est dans ce cas.

Verdict : 0 bloquant, 0 grave

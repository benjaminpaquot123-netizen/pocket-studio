# Relecture neuve : lot REP-T17-MIX
relu : 2048af0215428fe0a7365625ebc957a87c3fca8f

Relecteur : sous-agent neuf, n'a pas écrit le code. Lecture seule : aucun test lancé par lui, aucune capture regardée, rien essayé sur un téléphone. Sept passes ; le code final est `ba2eb1cff`, les deux dernières ne portent que sur le rapport et les décisions.

| N° | Gravité | Constat | État |
|---|---|---|---|
| 1 | Grave | « Voir ses sons » (Pro) montrait les noms d'usine des pads, pas ceux du projet. | corrigé en `f7648aca3`, revu : `RepT17MixConsoleTest#aSoundIPutOnAPadIsListedByItsName` |
| 2 | Mineur | Dans la feuille « Automatiser », la grille descendait au premier point. | tenté, `f7648aca3` |
| 3 | Mineur | Une courbe créée par « Automatiser » sur un bouton dit encore « Écrite depuis la page Live ». | limite notée |
| 4 | Mineur | Une prise Live par-dessus une courbe de l'assistant ne dit plus qu'elle vient du Live. | limite notée |
| 5 | Mineur | La barre changeait de hauteur au décompte et à la première note ; elle grandit encore au toucher d'« Enregistrer » (12 à 35 dp). | tenté pour la phrase, `f7648aca3` ; le reste noté en limite |
| 6 | Mineur | « Effets » d'un son n'avait pas de retour vers la liste des sons. | tenté, `f7648aca3` |
| 7 | Mineur | Les résultats des tests manquaient au rapport. | fait, `5526f872c`, mis à jour en `667df2a4c` |
| 8 | Mineur | Une courbe prenant la place d'une courbe vide retirée gardait un blanc sous sa grille. | tenté, `25a9a2335` |
| 9 | Mineur | Téléphone tourné pendant une prise : la barre gardait l'ancienne hauteur. | tenté, `25a9a2335` (largeur simulée, pas une vraie rotation) |
| 10 | Grave | « Garder ce que je viens de jouer » n'était plus qu'une horloge sans mot. | corrigé en `1357a66dd`, revu : `RepT17MixBarHeightTest#theSquareInTheRowSaysItsWord` |
| 11 | Mineur | Le test assoupli de la barre ne protège pas la phrase entière là où elle tient. | tenté pour l'essentiel, `1357a66dd` ; le cas large manque, écrit au rapport |
| 12 | Mineur | À 200 % sur un écran étroit, les mots les plus longs gardent une deuxième ligne au clavier. | tenté en partie, `1357a66dd` ; le reste noté en limite |
| 13 | Mineur | Après une prise vide, il ne restait qu'un ⓘ sans mot. | tenté (« Vide »), `1357a66dd` |
| 14 | Mineur | La décision T17-26 citait une astuce qui n'existe pas. | fait, `667df2a4c` |
| 15 | Mineur | Deux « Garder » de sens différents sur la page de la 303 en mode Simple. | limite notée |
| 16 | Mineur | Le test du mot sous l'horloge laisserait passer un mot coupé à moitié, et ne joue que trois langues. | ouvert, écrit au rapport |
| 17 | Mineur | Commentaire périmé sur `TIGHT_ROOM` dans `RecordBar.kt`. | fait, `ba2eb1cff` |
| 18 | Mineur | Page Mix de moins de 280 dp (Guide ouvert ; sans doute téléphone couché ou écran partagé) : fondu seul, sans puce « ↓ La suite ». | limite notée |
| 19 | Mineur | Le curseur ramené au-dessus du Guide finit dans le fondu du bas. | limite notée |

## Huitième passe : le test de hauteur de la barre (relecteur neuf)

Lu : `d40c5b411` (`RepT17MixBarHeightTest.kt` et une ligne du rapport ; aucun code d'appli). Lecture seule, aucun Gradle.

- Compile à la lecture : `I18n`, `Lang` et `assertEquals` sont importés, `I18n.table(Lang)` est publique et rend une `Map`.
- Pas affaibli : mêmes 4 pages, 3 langues, 4 largeurs, 3 tailles de texte, avec et sans aide (288 cas), même tolérance de 0,5 dp, même contrôle de la place du bouton. En plus, une page non traduite en allemand ou en anglais rend le test rouge.
- Avant le renommage, le test prend « Enregistrer les boutons » (traduit dans `de/record.json` et `en/record.json`). Après, il prend « Enregistrer les mouvements de réglage » (traduit en allemand et en anglais dans `rep_t17_annuler.json`), que l'ancienne clé soit encore là ou non. Si les deux manquent, il échoue.
- `eq/rep-t17-annuler` (`ac83f1c06`) garde l'ancienne version du test, sans l'avoir changée : la fusion à blanc des deux branches passe sans conflit.
- Les 24 « chemin: » pointent un `@Test` existant, sans `@Ignore`. « fichiers: » couvre tous les fichiers propres au lot.

| N° | Gravité | Constat | État |
|---|---|---|---|
| 20 | Mineur | La ligne ajoutée au rapport (« Entrée au paquet 49 ») ne donne aucun résultat pour le test changé, et le nouveau mot, plus long, n'a pas de mesure connue dans la barre. | fait : 5 tests sur 5 verts sur la tête du paquet 49 et `19cd164954` (résultat XML lu le 2026-12-23) |

Non vérifié : le test n'a pas été joué, ni ici ni sur la tête fusionnée.

Verdict de cette passe : aucun bloquant, aucun grave.

## 2026-12-23, neuvième passe : T17-24 à 130 % sur la tête du paquet 49 (relecteur neuf)

Lu : `2f63224001`, soit la fusion du paquet 49 (`2d7a7ad01c`, non relue ici), `19cd164954` (une condition, `SynthScreen.kt:475-477`) et le rapport. Lecture seule : ni Gradle, ni self-test.

**La phrase T17-24 est tenue dans le test à 130 %.** `RepT17MixKeepTest` : 5 tests sur 5 verts. À 130 % sur 360 × 780, la touche va de 329,6 à 479,6 dp avant et après la première note ; à 100 %, de 408 à 558 dp avant et après.

Effet de la ligne sur les autres réglages (à la lecture), page Clavier du mode Simple, téléphone debout :

| Réglage | Effet |
|---|---|
| Interface 85 ou 100 %, lettres normales | inchangé |
| Lettres du téléphone à 115 % ou plus | inchangé, même à 85 % d'interface (`coerceAtLeast(1f)`) |
| Interface 115 ou 130 % | nouveau : les touches passent au-dessus de « Clavier / Notes », du titre et des puces |
| Lettres et interface un peu grandes (110 % et 115 %) | nouveau aussi : leur produit passe 115 % |
| Mode complet, téléphone couché, tablette debout | hors de la condition |

Aucun autre usage cassé vu à la lecture : l'ordre nouveau est celui qui existait déjà pour les grandes lettres.

Rapport comparé aux résultats XML (écrits après la modification du code, 17 classes) : « 63 tests, 1 rouge » est exact. « La seule condition de C18T-92, rien d'autre » est exact. « fichiers: » couvre `SynthScreen.kt`. Les fusions à blanc avec `eq/c18t-10` et `eq/c18t-92` passent sans conflit.

| N° | Gravité | Constat | État |
|---|---|---|---|
| 21 | **Grave** | `Tour8KeyboardBigFontTest#phone360At200` est rouge sur la tête lue : à 360 dp et lettres 200 %, un tiers de la hauteur des touches (110 px visibles sur 165) est caché. La ligne neuve n'y est pour rien (interface à 100 %, lettres à 200 % : condition vraie avant comme après). Cause probable à la lecture, dans ce lot : `RecordBar.kt:170` et `:188` gardent toujours la ligne « Garder ce que je viens de jouer » quand le carré ne tient pas ; avant le lot, sur les touches, elle ne venait que s'il y avait quelque chose à garder ou à dire. Or le rapport (`:50`) ajoute cette classe à « tests: », que la porte joue, et dit que sa réparation (C18T-10) entre après ; la classe est aussi dans `scripts/bench/garde-classes.txt:6`, jouée au pré-vol. | corrigé en `1caf67997f` (C18T-10 : à 150 % et plus, la ligne « Garder » de `RecordBar.kt` passe à 48 dp), entré ici par la fusion `6b1e9afea5` ; `phone360At200` vert après elle |
| 22 | Mineur | `rep-t17-mix-rapport.md:47` dit ce rouge antérieur à la ligne neuve, sans dire qu'il vient probablement de la barre de ce lot, ni qu'un des 63 tests a été sauté (dans la même classe). | ouvert |
| 23 | Mineur | Le rapport ne dit pas qu'à 115 et 130 % « Clavier / Notes », le titre et les puces passent sous les touches. À 115 %, aucun test de ce lot. | ouvert |
| 24 | Mineur | Aucune ligne « chemin: » ne nomme `RepT17MixKeepTest#myFirstNoteMovesNoKeyInBigText`, le test du défaut réparé. | ouvert |
| 25 | Mineur | `FloatingKeyboard.kt:135` compare encore les seules lettres du téléphone au même seuil, et le commentaire de `BIG_LETTERS` (`SynthScreen.kt:704`) ne parle pas de la taille de l'interface. | ouvert, ancien |
| 26 | Mineur | Des tests voisins à 130 % n'ont pas été rejoués sur cette tête : `Tour6GuideCoversTest`, `SimpleModeAuditTest`, `ThumbBarBigTextTest`, `TabletUprightTest`, ni le reste de « tests: » (dont `RepMix*` et `BenchTour1Test`). Rien à la lecture n'annonce un rouge. | ouvert |

Non vérifié :
- rien n'a été joué par moi ; je n'ai regardé aucune capture, ni essayé sur un téléphone ;
- la cause du n° 21 est lue dans le code, pas prouvée par un test sans `RecordBar.kt` du lot ; aucun résultat d'avant `19cd164954` n'est sur le disque ;
- que C18T-10 rend ce test vert vient de son rapport, pas d'un essai sur cette tête ;
- l'interface à 115 %, et l'interface à 130 % avec les lettres à 130 ou 200 %, n'ont pas de mesure ici ;
- le contenu du paquet 49, déjà relu lot par lot.

Verdict de cette passe : 0 bloquant, 1 grave (levé à la passe suivante).

## 2026-12-23 (seconde passe) : le lot posé sur C18T-10 (relecteur neuf)

Lu : `2048af0215`, soit la fusion `6b1e9afea5` de `eq/c18t-10` (`3f60507002`, lot relu à part, non relu ici) et trois lignes du rapport. Lecture seule : ni Gradle, ni self-test.

**La fusion n'a rien perdu.** Refaite à blanc, elle donne exactement le même arbre, sans conflit.
- `SynthScreen.kt:475-477` : la réparation T17-24 est là, inchangée. C'est le seul fichier d'appli qui sépare cette tête de `3f60507002`.
- `RecordBar.kt` : identique à celui de C18T-10, qui partait déjà de la barre de ce lot. Le carré « Garder », la hauteur gardée du décompte à la première note et la ligne raccourcie à 150 % et plus y sont tous.

**Le grave n° 21 est levé.** Résultats XML datés de 14:56 à 14:59 UTC, après la fusion (14:55:44) ; aucune source n'a changé depuis.
- `Tour8KeyboardBigFontTest` : `phone360At100`, `At130`, `At200` et `tablet8At200` verts ; seul `drive`, un siège du banc, est sauté.
- `RepT17MixKeepTest` : 5 sur 5 ; à 130 % d'interface la touche reste de 329,6 à 479,6 dp avant et après la première note.
- Appli : 30 classes, 122 tests, 0 rouge, 1 sauté : la phrase du rapport est exacte.

Effets croisés, à la lecture, téléphone de 360 dp, page Clavier du mode Simple :

| Réglage | Effet de la réunion des deux lots |
|---|---|
| Interface 130 %, lettres normales | touches en haut (ce lot) ; la barre ne change pas (la branche de C18T-10 ne regarde que les lettres du téléphone) |
| Lettres 150 et 200 % | les touches étaient déjà en haut ; la ligne « Garder » passe à 48 dp (C18T-10). Même hauteur avec « Garder » et « Vide » |
| Interface 130 % et lettres 130 % | voir n° 27 |

Mineurs anciens :

| N° | État |
|---|---|
| 22 | levé : le rapport nomme la barre comme cause et compte le test sauté |
| 23 | levé pour l'essentiel : l'ordre nouveau et l'absence de test à 115 % sont écrits (le titre et les puces ne sont pas cités) |
| 24 | levé : la ligne « chemin: » neuve pointe `RepT17MixKeepTest#myFirstNoteMovesNoKeyInBigText`, un vrai `@Test`, sans `@Ignore`. Les 25 lignes « chemin: » sont justes |
| 25 | ouvert : `FloatingKeyboard.kt:135` et le commentaire de `BIG_LETTERS` (`SynthScreen.kt:704`) inchangés, rien au rapport |
| 26 | levé en partie : `Tour6GuideCoversTest`, `ThumbBarBigTextTest` et `TabletUprightTest` verts. Pas rejoués : `SimpleModeAuditTest` (dont `theKeysAreAboveTheGuidesBarAt130`, qui passe par la ligne changée) et, dans « tests: », `RepMix*`, `MixDrumsExpandVisibleTest`, `DisclosureEverywhereTest`, `T11AppFlacLimiterTextTest`, `Coquille7GuideOnMixTest`, `SonsKeyboardTakeTest`, `HelpCoverageTest`, `BenchTour1Test` |

Constats neufs :

| N° | Gravité | Constat | État |
|---|---|---|---|
| 27 | Mineur | Les deux lots ne comptent pas la grande taille pareil : `SynthScreen.kt:477` multiplie lettres et interface, `RecordBar.kt:191` ne regarde que les lettres. À 130 % et 130 % (soit 169 % à l'œil, environ 277 dp de large), la ligne à part garde la phrase entière et reste haute. Pas pire qu'avant, mais aucun test ne joue ce mélange. | ouvert |
| 28 | Mineur | Ordre d'entrée : le rapport le dit bien (`:48`, « posé sur C18T-10 et entre après lui »), mais la ligne d'avant (`:47`) dit encore que C18T-10 « entre après », et l'en-tête (`:3`) nomme toujours l'ancien code `ba2eb1cff` et l'ancienne tête fusionnée, sans C18T-10. C'est `:48` qui fait foi. | ouvert |
| 29 | Mineur | Le rapport tait le rouge de `:project-model` sur cette tête : 30 tests, 1 rouge, `I18nCatalogTest#noTranslationIsLeftUnused`, huit clés orphelines (il en annonce sept ; la huitième, « Ride (cymbale) », vient de C18T-01). Aucune n'est de ce lot. | ouvert |
| 30 | Mineur | « À savoir » annonce que la barre grandit de 12 à 35 dp au toucher d'« Enregistrer ». Avec C18T-10, à 360 dp et lettres 200 %, c'est 120 dp (147 à 267, mesure de son rapport) : les touches ne sont prouvées entières qu'au repos. Déjà déclaré par C18T-10 et confié à un lot à part ; à citer ici. | ouvert |

À savoir pour l'entrée : `eq/c18t-10` a avancé d'un commit depuis la fusion (`f95c7eaffb`, son rapport seul, aucun code). À blanc, il se fusionne ici sans conflit.

Non vérifié :
- rien n'a été joué par moi, aucune capture regardée, rien sur un téléphone ;
- les classes non rejouées du n° 26, `garde-transverse.sh` et le self-test sur cette tête ;
- l'interface à 115 %, les lettres à 150 % exactement, et l'interface à 130 % avec de grandes lettres : lus, pas mesurés ;
- les captures de référence `*simple_keys.png` à 130 %, faites avant l'ordre nouveau : sans doute à refaire ;
- le contenu de C18T-10, de C18T-01 et du paquet 49.

2026-12-23, contrôle du n° 21 par un autre relecteur neuf (tête `dc4f0d61d1`) : seule la dernière case de sa ligne change, de « ouvert » à « corrigé ».
- Vérifié : `3f60507002` est dans l'historique ; `RecordBar.kt:191` porte la réparation ; le résultat XML de `Tour8KeyboardBigFontTest` (joué à 14:57:47 UTC, après la fusion de 14:55:44 et la compilation de 14:57:30) donne 5 tests, 0 rouge, 1 sauté (`drive`, un siège du banc), et `phone360At200` exige des touches entières ; depuis la fusion, seuls le rapport et cette relecture ont bougé. Aucune autre ligne grave ou bloquante n'est ouverte.
- Non vérifié : rien n'a été rejoué ni compilé, aucune capture regardée ; `eq/c18t-10` a encore avancé depuis (`8069dbc63a`), sans être fusionné ici ni relu.

Verdict : 0 bloquant, 0 grave

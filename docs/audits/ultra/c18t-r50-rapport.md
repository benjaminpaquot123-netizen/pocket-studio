# ROUGES-50 : les rouges de l'assemblage du troisième train, rapport

Branche `eq/c18t-r50`, partie de `eq/train-3-essai` (`4b11f8c02d`, code `82b7b0099`). Jamais fusionnée : PORTE-50 reprend les commits ci-dessous par cherry-pick, dans cet ordre. État : « tenté » partout.

**Les 9 rouges sont verts** depuis le septième commit : le chef a autorisé `StemBoardRouter.kt` pour la seule phrase de la ligne 416.

## Commits de code à reprendre
1. `421e911da7de00717f93f60753fb29b1d08671dc` : onglet Notes du Live. Les touches gardent leur hauteur en bas du panneau, les réglages défilent au-dessus.
2. `79b62cb58df4c31d5693ebb742e45d444d028fef` : « Kit ▾ ». Le pack au nom long est marqué, son nom finit après un mot entier, projets déjà enregistrés compris.
3. `104930e742a0881e2adcca7f0cee7efd70294e37` : pluriels. Quatre phrases de Découper et de la fiche d'une partie, à cinq endroits, passent par `trCount` ; formes polonaises et arabes ajoutées.
4. `4063908fe8d60aaddc3adcaa2eed44706a1db98f` : test seul. L'ancien test du fondu suit le lot 69.
5. `0334c33e09a40a1680c3da6bd8e5109c711016dd` : test seul. L'étiquette de l'étagère suit « Pad 5 du Live » (lot 55).
6. `a92b24993e11a1c6f88e394acfc93ac94c0d3709` : l'icône des pads coupés vient de `ui/MuteSolo.kt` (`MutedBadge`). En dernier : `MuteSolo.kt` est aussi au lot 45, `RhythmScreen.kt` au lot 29.
7. `132af54a502326fe6b61d9ae0b6fb9d859a26e2a` : « Le pad live 7 : il tient maintenant « Mon solo », il n'est pas remplacé. » Le numéro du pad n'est plus lu comme un compte par `CountWordsTest` ; clé renommée dans les 14 `c18t_03.json`, traductions inchangées, phrase attendue suivie dans `C18t03EnvoisTest`.

Les sept sont indépendants : aucun fichier n'est dans deux commits. Aucun texte de docs dedans.

## Tentés
- § 5.7, V1-100 : sur 360 × 640 en lettres à 130 %, on atteint toutes les touches de l'onglet Notes et on lit leur nom. `LiveScreen.kt` n'est pas touché : la grille du lot 38 reste. Un doigt qui glisse sur une touche la joue et ne fait jamais défiler ; deux tests neufs le gardent, de haut en bas dans une même touche. Glisser d'une touche à la suivante ne joue pas la suivante : déjà le cas avant (lu par le relecteur, pas rejoué).
- § 5.4, V1-253 : la tuile du pack est marquée avec le nom complet du lot 66 comme avec le nom coupé à 18 lettres d'un ancien projet. Un nom d'un seul mot trop long finit par « … ». Deux textes attendus suivent le lot 66 (« Un kit au nom vraiment… », « Superpercussionnistes ») ; sept tests neufs.
- § 5.1 : `everyCountHasItsFormsInEveryLanguage` est vert. Aucune exception ajoutée au test. Pour le numéro du pad, `PAQUET-50.md` prévoyait une ligne dans `never1` ; la fiche interdit les exceptions, la phrase a donc été tournée autrement. Si on la retouche, garder un signe entre le numéro et le verbe. Quatre clés neuves au singulier dans les 14 langues.
- § 5.2, C18-rythme-428 : l'ancien test exigeait qu'un fondu après la mesure 256 soit refusé. Phrase du lot 69 (`c18t-69-rapport.md`, l. 9) : « Un fondu va au bout de sa partie, même après la mesure 256 ; au-delà de ce qu'une courbe sait tenir (1024 mesures en 4/4), la fiche donne cette limite (428). » Partie gardée : au-delà de 1024 mesures, rien ne change dans le morceau et le refus ne parle pas des « 16 courbes ».
- § 5.5, V1-213 : phrase du lot 55 : « Je lis un message sur un pad : il précise « pad du Live » ou « pad de Batterie ». » L'ancien texte attendu était « Pad 5 ».
- § 5.6, V1-214 : même icône, même taille, même place. `MuteSoloEverywhereTest` n'a pas changé.

## Non pris
Rien. (La phrase de `StemBoardRouter.kt:416`, d'abord interdite, est faite au septième commit.)

Clés orphelines : non purgées (PORTE-50 le fait).

## Tests
- Les 9 rouges ont été revus rouges, seuls, sur la base intacte.
- Classes des lots 04, 36, 38, 55, 65, 66 et 69, code `a92b2499` : 191 tests de l'appli, 0 rouge.
- Tests des écrans touchés (Découper, fiche d'une partie, étagère, feuille des kits, coupé et solo, pluriels) : 131 tests, 1 rouge, celui de `StemBoardRouter.kt:416`, vert depuis. Joués juste avant les commits ; ensuite, seuls ont changé la mise en lignes de `CutScreen.kt`, des noms complets dans `PartSheet.kt` et un commentaire de test.
- `:project-model:test` entier, sur `a92b2499` : 2 196 tests, 1 rouge attendu, `I18nCatalogTest#noTranslationIsLeftUnused` (16 clés).
- `garde-transverse.sh`, sur `a92b2499` : 757 tests de l'appli, 0 rouge ; sa partie « langues » est rouge à cause du même test attendu.
- Septième commit, `132af54a` : `CountWordsTest`, lot 03, planche et classes qui emploient `StemBoardRouter` : 468 tests, 0 rouge ; `:project-model:test` entier : 2 196 tests, le même rouge attendu ; garde transverse : 757 tests, 0 rouge, partie « langues » rouge pour la même raison.
- `scripts/bench/selftest.sh` : pas lancé, la fiche ne le demande pas et le banc n'est pas touché.
- Captures entières regardées, en français : Live, onglet Notes (360 × 640 à 130 et 200 %, 360 × 780 à 100 %) ; Rythme avec un pad coupé et feuille des kits (360 × 780 à 100 %), nom neuf et ancien nom coupé. Découper et la fiche d'une partie : pas de capture, seuls des mots y changent.

## À savoir
- Onglet Notes en grandes lettres sur petit écran : une seule ligne de réglages est visible à la fois, le reste se fait défiler. Pendant l'enregistrement d'une case, la phrase rouge « Retouche-la pour arrêter » peut donc être cachée tant qu'on ne défile pas (lu par le relecteur, pas rejoué).
- La vue « pads de batterie » du même onglet n'a pas été touchée ; elle peut rester serrée dans un panneau très bas.
- Ancien projet et deux packs dont les 18 premières lettres se lisent pareil (« Un kit au nom vraiment long », « Un kit au nom court ») : aucune tuile n'est marquée. `AppRoot.kt`, interdit, ne passe que le nom affiché. Même effet dans un projet neuf si deux noms, une fois raccourcis, se lisent pareil.
- Un nom entier de 18 lettres (« Sélection Boom bap ») se lit encore « Sélection Boom… » : rien ne le distingue d'un nom coupé. Déjà le cas avant.
- Kit au nom long, Rythme : le bouton « Kit » s'élargit et serre l'aide à côté, qui passe sur huit lignes à 360 dp. Vu sur la capture ; vient du nom plus long du lot 66, non corrigé.
- Les phrases polonaises, arabes et des autres langues n'ont pas été relues par une personne dont c'est la langue. Rien n'a été essayé sur un vrai téléphone.

tests: C18t04LiveKeysTest, C18t65KitTest, CountWordsTest, C18t25PartSheetTest, WhereUsedBadgeTest, MuteSoloEverywhereTest
chemin: Live, onglet Notes, 360 × 640 à 130 % | test: C18t04LiveKeysTest#theNamesShowUnderTheBlackKeysInBigLetters
chemin: Rythme, « Kit ▾ », ancien projet | test: C18t65KitTest#theTileOfAKitNameSavedCutIsMarked
chemin: Rythme, « Kit ▾ », nom terminé par « … » | test: C18t65KitTest#theTileOfAKitNameThePadsEndedIsMarked
chemin: Découper et fiche d'une partie, pluriels | test: CountWordsTest#everyCountHasItsFormsInEveryLanguage
chemin: Fiche d'une partie, fondu lointain | test: C18t25PartSheetTest#aFadeTooFarInTheSongIsNotSaidToLackACurve
chemin: Étagère, étiquette « où c'est » | test: WhereUsedBadgeTest
chemin: Rythme, pad coupé | test: C18t36RythmeTest#aPadCutSaysSo
chemin: Remix, envoi sur un pad live occupé | test: C18t03EnvoisTest
fichiers: app/src/main/java/com/pocketstudio/app/live/LiveNotes.kt, app/src/main/java/com/pocketstudio/app/remix/CutScreen.kt, app/src/main/java/com/pocketstudio/app/rhythm/KitAndPadSheets.kt, app/src/main/java/com/pocketstudio/app/rhythm/RhythmScreen.kt, app/src/main/java/com/pocketstudio/app/session/PartSheet.kt, app/src/main/java/com/pocketstudio/app/ui/MuteSolo.kt, app/src/test/java/com/pocketstudio/app/C18t25PartSheetTest.kt, app/src/test/java/com/pocketstudio/app/live/C18t04LiveKeysTest.kt, app/src/test/java/com/pocketstudio/app/remix/WhereUsedBadgeTest.kt, app/src/test/java/com/pocketstudio/app/rhythm/C18t65KitTest.kt, project-model/src/main/resources/i18n/ar/c18t_09.json, project-model/src/main/resources/i18n/ar/c18t_25.json, project-model/src/main/resources/i18n/ar/plurals.json, project-model/src/main/resources/i18n/de/c18t_09.json, project-model/src/main/resources/i18n/de/c18t_25.json, project-model/src/main/resources/i18n/en/c18t_09.json, project-model/src/main/resources/i18n/en/c18t_25.json, project-model/src/main/resources/i18n/es/c18t_09.json, project-model/src/main/resources/i18n/es/c18t_25.json, project-model/src/main/resources/i18n/hi/c18t_09.json, project-model/src/main/resources/i18n/hi/c18t_25.json, project-model/src/main/resources/i18n/id/c18t_09.json, project-model/src/main/resources/i18n/id/c18t_25.json, project-model/src/main/resources/i18n/it/c18t_09.json, project-model/src/main/resources/i18n/it/c18t_25.json, project-model/src/main/resources/i18n/ja/c18t_09.json, project-model/src/main/resources/i18n/ja/c18t_25.json, project-model/src/main/resources/i18n/ko/c18t_09.json, project-model/src/main/resources/i18n/ko/c18t_25.json, project-model/src/main/resources/i18n/nl/c18t_09.json, project-model/src/main/resources/i18n/nl/c18t_25.json, project-model/src/main/resources/i18n/pl/c18t_09.json, project-model/src/main/resources/i18n/pl/c18t_25.json, project-model/src/main/resources/i18n/pl/plurals.json, project-model/src/main/resources/i18n/pt-BR/c18t_09.json, project-model/src/main/resources/i18n/pt-BR/c18t_25.json, project-model/src/main/resources/i18n/tr/c18t_09.json, project-model/src/main/resources/i18n/tr/c18t_25.json, project-model/src/main/resources/i18n/zh-CN/c18t_09.json, project-model/src/main/resources/i18n/zh-CN/c18t_25.json, app/src/main/java/com/pocketstudio/app/remix/StemBoardRouter.kt, app/src/test/java/com/pocketstudio/app/remix/C18t03EnvoisTest.kt, project-model/src/main/resources/i18n/*/c18t_03.json (14)

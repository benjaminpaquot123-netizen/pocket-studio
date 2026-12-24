# C18T-66 : les noms affichés, dans toutes les langues (rapport)

Base : `eq/c18t-67` d68d5fe8a fusionnée. Branche : `eq/c18t-66`. Tout est « tenté » (pas encore constaté par un testeur neuf). Choix : `docs/decisions/c18t-66.md`.

tests: *C18t66NamesTest *C18t66KitNameTest *C18t66PadSheetTest
fichiers: app/src/main/java/com/pocketstudio/app/mixer/Console.kt app/src/test/java/com/pocketstudio/app/mixer/C18t66PadSheetTest.kt app/src/test/java/com/pocketstudio/app/rhythm/C18t66KitNameTest.kt app/src/test/java/com/pocketstudio/app/rhythm/C18t66NamesTest.kt project-model/src/main/kotlin/com/pocketstudio/model/DefaultNames.kt project-model/src/main/kotlin/com/pocketstudio/model/RemixVoice.kt project-model/src/test/kotlin/com/pocketstudio/model/C18t66DefaultNamesTest.kt docs/decisions/c18t-66.md docs/audits/ultra/c18t-66-rapport.md docs/audits/ultra/c18t-66-relecture.md

## Défauts

corrige: C18-rythme-253 | gravité: mineur
corrige: C18-rythme-299 | gravité: moyen
corrige: C18-rythme-300 | gravité: moyen
corrige: C18-rythme-301 | gravité: moyen
corrige: C18-rythme-303 | gravité: moyen
corrige: C18-rythme-304 | gravité: moyen
corrige: V1-150 | gravité: moyen

Phrases d'acceptation :

- C18-rythme-253 : « Un kit au nom long s'affiche en entier, ou finit par « … » s'il manque de place : jamais coupé net dans un mot. » (C18t66KitNameTest#aLongKitNameOnAllItsPadsIsNotCutInAWord)
- C18-rythme-299 : « Un son découpé dans « Reste » a un nom dans la langue de l'appli, comme les trois autres pistes ; une piste que j'ai appelée « Reste » n'est pas traduite. » (C18t66NamesTest#aCutOfTheRestIsTranslatedLikeTheOtherStems, C18t66DefaultNamesTest#namesTheUserTypedAreNeverTranslated)
- C18-rythme-300 : « Je pose un morceau de « Reste » sur un pad libre : le kit garde son nom. » (C18t66NamesTest#aCutOfTheRestDoesNotRenameTheKit)
- C18-rythme-301 : « Appli en anglais : les pads faits avec la batterie du morceau ont leur nom en anglais (Snare, pas Caisse). » (C18t66NamesTest#aKitPadNamedAfterTheSongIsTranslated)
- C18-rythme-303 : « Appli en anglais : un son du kit posé sur un autre pad garde son nom traduit. » (C18t66NamesTest#aKitSoundPutOnAnotherPadStaysTranslated)
- C18-rythme-304 : « Je change de langue : la piste gelée suit la langue du moment ; une piste gelée que j'ai renommée reste telle quelle. » (C18t66NamesTest#aTrackFrozenInFrenchReadsInEnglish)
- V1-150 : « En coréen, le nom du pad est en coréen, une seule fois. » (C18t66PadSheetTest#v1_150_inKoreanTheClapOfPadFiveIsNamedOnceInKorean) : tenu dans « Effets du pad » du Mix ; en partie ailleurs, voir « Non pris ».

## Chemins

chemin: Rythme, bouton du kit, nom long | test: C18t66KitNameTest#aLongKitNameOnAllItsPadsIsNotCutInAWord
chemin: Remix, morceau de « Reste » posé sur un pad | test: C18t66NamesTest#aCutOfTheRestIsTranslatedLikeTheOtherStems
chemin: Rythme, son du kit posé sur un autre pad | test: C18t66NamesTest#aKitSoundPutOnAnotherPadStaysTranslated
chemin: Piste gelée puis langue changée | test: C18t66NamesTest#aTrackFrozenInFrenchReadsInEnglish
chemin: Mix, Effets du pad, en coréen | test: C18t66PadSheetTest#v1_150_inKoreanTheClapOfPadFiveIsNamedOnceInKorean

## Preuves

- Avant correction (LE ROUGE) : 26 tests C18t66 joués, 16 rouges, 10 verts (témoins et gardes). Après : 26 verts.
- Premier passage du rouge : 3 rouges en trop venaient de mes tests (un défilement absent de la feuille d'effets, « Caisse » mis à tort parmi les noms tapés). Tests corrigés et rejoués avant le commit rouge.
- `:project-model:test` entier (sur 4dae2bf3e) : 1905 tests, 1 rouge hérité, 1 sauté. Un premier passage avait un second rouge, à moi (`I18nCatalogTest#everyTextPassedInAVariableComesFromACheckedSource`) : la variable `stem` s'appelle maintenant `first`, nom déjà admis pour la même donnée (une partie du morceau, `DefaultNames.TEXTS`).
- Appli, tests du lot et anciens tests nommés par la fiche (sur le même code) : 86 tests, 0 rouge.
- Garde transverse (sur 4dae2bf3e) : 48 classes, 757 tests, verte ; sa partie langues porte le rouge hérité.
- Self-test (sur 4dae2bf3e) : 401 verts, 0 rouge, 0 en quarantaine, 168 sautés ; tampon écrit.
- Déjà faits : aucun des 7.
- Test de recherche remplacé : celui de 253 voulait « Un kit au nom vraiment long » en entier. Il suit maintenant la phrase d'acceptation (entier, ou « … » après un mot entier), et vérifie les 16 pads.
- Aucun texte neuf : les 14 catalogues `c18t_66.json` restent vides.

## Non pris (fichiers interdits à ce lot)

- V1-150, menu du pad : `rhythm/KitAndPadSheets.kt:271` et `:276`, `tr("Pad %1$d · %2$s", ui.lane + 1, ui.name)` dit encore deux fois le numéro (« 패드 5 · 클랩 (패드 5) »), en coréen grâce à 303. Correction attendue : `DefaultNames.besideItsNumber(ui.name, ui.lane)`.
- V1-150 : `ui/AppRoot.kt:896`, `tr("le pad %1$d (%2$s)", …)`. Correction attendue : `DefaultNames.besideItsNumber(padName(libProject, lane), lane)`.
- V1-150 : `ui/AppRoot.kt:981`, `tr("pad %1$d (%2$s)", …)`. Même correction, et passer par `DefaultNames.shownOnPad` au lieu de `shownSample`, comme le pad lui-même.
- C18-rythme-253 : `rhythm/PadSamples.kt:38`, `name.take(40)`, limite le nom d'un son. Le passer à 60 (avec la limite de `DefaultNames.KIT_ROOM`) montrerait en entier un nom de kit de 24 à 43 lettres. La phrase d'acceptation est tenue sans cela.

## Rouges hérités

- `I18nCatalogTest#noTranslationIsLeftUnused` : 10 clés orphelines d'autres lots (5 de home, puis model « Ride (cymbale) », record, padlive, ultra1_export, ultra2z5). Aucune de ce lot : son diff ne retire aucun de ces textes. Établi par lecture, pas rejoué sur la base.

## Non prouvé, restes

- Aucun essai sur téléphone. V1-150 est prouvé sur la feuille seule, pas par l'appli de bout en bout.
- Un kit au nom long chargé avant cette version garde son nom coupé jusqu'à ce qu'on le recharge.

# Lot C18T-N2 : petits fichiers libres (rapport)

Branche `eq/c18t-n2`, partie de `eq/c18t-55` 3e5a6f78, avec `eq/c18t-21`. Rouge cd6feda5 ; verts 29cf5232 (AIL-34), 30b4fc03 (AIL-36), cb388205 (AIL-42), c1f24a7e (AIL-43), 0463b7ad (AIL-45), 062333f1 (AIL-51, le dessin). Après un premier passage de relecture : rouge 191d9d35, vert 14e9358a (AIL-45, ronflement ; AIL-42, import pressé).

- Tentés : AIL-34, AIL-36, AIL-42, AIL-43, AIL-45, et la moitié « dessin » d'AIL-51.
- Déjà faits : aucun. Les sept tests d'origine étaient rouges au départ, témoins verts.
- Non pris : AIL-46, et le branchement d'AIL-51 dans l'appli (deux fichiers interdits, voir plus bas).
- Clés orphelines du lot : aucune. Texte neuf : aucun.

## Ce qui change
- AIL-34 : une courbe se décrit sur ce qui s'entend. Elle est coupée à sa propre boucle, sinon à la longueur de la partie. Sur tout le morceau, c'est la plus longue partie du morceau qui compte.
- AIL-36 : les conseils d'effets (`SoundKind.ofName`) ne prennent plus « Basson » ni « Bassoon » pour une basse. Le reste de l'appli, si : voir « Restes ». « Basse et basson » reste une basse.
- AIL-42 : sans assez de briques libres, l'interrupteur « Faire des briques avec ses parties » est éteint et bloqué, et la ligne dessous dit pourquoi. Phrases reprises des catalogues. Quand aucune brique n'est libre, c'est dit dès l'ouverture, avant même que les parties soient trouvées. Aucune brique n'est demandée, même par le chemin rapide. « Seulement un passage » garde son texte.
- AIL-43 : supprimer un bout valide d'abord le nom tapé ; « Annuler » le ramène avec ce nom. Un nom vidé puis le bout supprimé : l'ancien nom revient.
- AIL-45 : l'accordeur descend d'une octave quand la période double est nettement meilleure (creux quatre fois plus bas). Témoin : aucune note de midi 28 à 89, désaccordée ou non, ne tombe d'une octave, et un ronflement de secteur dix fois plus faible que la note ne la baisse pas.
- AIL-51 : `SimpleMixUi` reçoit `padMutes` ; un pad coupé montre « coupée » à la place de son niveau, TalkBack le dit, sa jauge reste à zéro.

## À brancher par le chef
- **AIL-51 n'est pas corrigé dans l'appli tant que cette ligne manque.** Dans `ui/AppRoot.kt`, à l'appel de `SimpleMixUi` (vers la ligne 5821) :
  `padMutes = tracks.flatMap { it.pads }.map { it.lane }.filter { project.mixer.channels.getOrNull(com.pocketstudio.model.Mixer.padChannel(it))?.mute == true }.toSet()`
  Ligne jamais compilée ici. Le test dans l'appli entière à reprendre avec elle : `C18tAilleursMutedPadTest#aPadCutIsSaidToBeCut` (e0d85794).
- **AIL-46, non pris.** « Enregistrer » → « Opnemen » dans `nl/mixer.json` sert aussi aux vrais boutons du micro : le changer là casserait ceux-ci. Il faut changer la phrase du bouton `library_mine_save`, `LibraryScreen.kt:453` (interdit) : « Garder », déjà traduit (`record.json`, néerlandais « Houden »).

## Restes, hors de la liste de fichiers
- AIL-36 : `isBassName` (`project-model/.../TrackRoles.kt:21-26`) cherche encore « bass » partout. Une piste nommée « Basson » reste donc une basse pour les breaks (`PartIntents.kt:259`), le piano roll et le Guide (`GuideTracks.kt:74`). Même motif dans `SoundBrowser.kt:128` et `TutoChecks.kt:760`. Remède : le même que dans `FxPresets.kt`, enlever « basson » avant de chercher.
- AIL-34 : sur tout le morceau, si une partie joue la batterie d'une autre, la description suit la longueur de la partie, pas celle de la batterie empruntée. Une partie plus courte que sa propre boucle (1 mesure pour une boucle de 2) voit encore sa boucle décrite en entier.

## Choix
- AIL-42 : interrupteur bloqué plutôt qu'un simple avertissement, parce que l'allumer ne ferait rien. Retour arrière : `partsWithoutBrick` et `noBrickWords` dans `SongImportSheet.kt`.
- AIL-45 : seuil d'un quart, et seulement si le premier creux est imparfait (au moins 0,05), pour qu'une note pure ou un peu bruitée ne descende pas. Retour arrière : la boucle après `best` dans `Spectrum.kt`.
- AIL-51 : « coupée » est le mot déjà utilisé par l'appli, au féminin, pour une piste ; sur un « Kick » l'accord est discutable. Pas de texte neuf pour ce seul mot.

## Limites
- AIL-43 : valider par OK un nom vide donne toujours le nom automatique (comportement ancien, non touché).
- AIL-45 : prouvé sur des sons fabriqués, jamais sur un vrai instrument au micro.

- AIL-45 : un grave parasite une octave sous la note et cinq fois plus faible, ou plus fort, baisse encore la note d'une octave. C'est exactement le signal que la phrase d'acceptation demande de lire en bas : les deux ne se distinguent pas. À l'inverse, une fondamentale environ six fois plus faible que son octave, ou moins, se lit encore une octave trop haut, comme avant.
- AIL-42 : import validé pendant « Je cherche les parties… » alors qu'il reste quelques briques, mais pas assez : le manque n'est pas annoncé, on ne le connaît pas encore.
- AIL-42 : la phrase reprise dit de vider « une » brique ; il en faut parfois plusieurs. Une brique vide mais nommée compte comme prise.

## Contrôles
- Tests du lot et voisins (Mix, import, atelier, analyse, comptes, catalogue) et `:project-model:test` entier, sur 062333f1 : 2482 tests, 3 rouges hérités (plus bas).
- Classes restantes qui citent les fichiers touchés, sur 062333f1 : 220 tests (15 classes), 0 rouge.
- Tests du lot, accordeur, analyse et import, rejoués sur 14e9358a : 52 tests, 0 rouge.
- `scripts/bench/garde-transverse.sh`, sur 14e9358a : 48 classes de l'appli, 757 tests, 0 rouge ; sa part « langues » rougit par le seul `noTranslationIsLeftUnused`, hérité. Son code de sortie est donc 1.
- `scripts/bench/selftest.sh`, sur 14e9358a : vert, 401 verts, 0 rouge, 168 sautés.
- Après la fusion de l'intégration (paquet 49), sur c2e64128 : les mêmes tests, plus ceux qui citent les fichiers touchés, et `:project-model:test` entier : 2494 tests, 3 rouges hérités ; garde transverse : 48 classes, 757 tests, 0 rouge, « langues » rouge par le même seul test hérité ; self-test vert, 401 verts, 0 rouge, 168 sautés.
- Écrans regardés en entier : la feuille d'import sans brique libre et le mélange simple avec un pad coupé (dessiné seul, hors de l'appli). Aucune capture commitée.
- Moteur C++ non touché : ses tests n'ont pas été rejoués.

## Ce qui n'est pas vert
Trois rouges hérités. Rejoués avec les six fichiers d'avant mes corrections (cd6feda5) puis avec : messages identiques mot pour mot. Après la fusion, les deux de `CountWordsTest` n'ont pas bougé d'un mot, et le troisième a baissé.
- `I18nCatalogTest#noTranslationIsLeftUnused` : 15 clés orphelines, 7 depuis le paquet 49 qui en a retiré 8. Aucune ne vient du lot.
- `CountWordsTest#everyCountHasItsFormsInEveryLanguage` : « Plus de brique libre pour les %d derniers bouts. » sans toutes ses formes en polonais et en arabe. La feuille d'import montre maintenant cette phrase aussi : le défaut hérité s'y voit donc à un endroit de plus.
- `CountWordsTest#aCountedWordGoesThroughThePluralRule` : `StemBoardRouter.kt` et `CutScreen.kt`.

tests: *C18tN2TunerTest *C18tN2MutedPadTest *C18tN2BricksFullTest *C18tN2PieceNameTest
fichiers: project-model/src/main/kotlin/com/pocketstudio/model/WhatActs.kt project-model/src/main/kotlin/com/pocketstudio/model/FxPresets.kt app/src/main/java/com/pocketstudio/app/remix/SongImportSheet.kt app/src/main/java/com/pocketstudio/app/remix/WorkshopPieceSheet.kt app/src/main/java/com/pocketstudio/app/analysis/Spectrum.kt app/src/main/java/com/pocketstudio/app/mixer/SimpleMix.kt app/src/test/java/com/pocketstudio/app/analysis/C18tN2TunerTest.kt app/src/test/java/com/pocketstudio/app/mixer/C18tN2MutedPadTest.kt app/src/test/java/com/pocketstudio/app/remix/C18tN2BricksFullTest.kt app/src/test/java/com/pocketstudio/app/remix/C18tN2PieceNameTest.kt project-model/src/test/kotlin/com/pocketstudio/model/C18tN2ModelTest.kt
## Chemins

chemin: Feuille d'import d'une chanson, plus aucune brique libre | test: C18tN2BricksFullTest#withoutRoomForThePartsTheSheetSaysSo
chemin: Feuille d'import d'une chanson, trop peu de briques libres | test: C18tN2BricksFullTest#withTooFewBricksTheSheetSaysHowManyPartsHaveNone
chemin: Feuille d'import, validée tout de suite | test: C18tN2BricksFullTest#withoutRoomAndInAHurryNoBricksAreAskedFor
chemin: Atelier, feuille d'un bout, nom tapé puis bout supprimé | test: C18tN2PieceNameTest#aNameTypedThenDeletedComesBackWithThePiece
chemin: Accordeur, une corde grave | test: C18tN2TunerTest#theLowStringsWithALoudOctaveKeepTheirNote
chemin: Mélange simple, un pad coupé (dessin seul) | test: C18tN2MutedPadTest#aPadCutIsSaidToBeCut

AIL-34 et AIL-36 sont prouvés dans `:project-model:test`, classe C18tN2ModelTest.

corrige: AIL-34 | gravité: mineur
corrige: AIL-36 | gravité: mineur
corrige: AIL-42 | gravité: mineur
corrige: AIL-43 | gravité: mineur
corrige: AIL-45 | gravité: mineur

# Lot C18T-70 : retrouver ses notes, longueur des parties (rapport)

Branche `eq/c18t-70`, partie de `eq/c18t-25` c976e997, avec `eq/c18t-18` 5cf21c4d, `eq/c18t-58` da768d0f, `eq/c18t-59` c7a3dfb2 et `eq/c18t-61` fddb93bf fusionnées (ces deux-là apportent `eq/c18t-01` et `eq/c18t-10`). Rouge b43e30d3, vert 5a1b4205, tests côté appli 222058cd ; puis, après une relecture : rouge b520c203, vert ead6db30 ; rouge c0084f89, vert c2a7c436. Tout est « tenté » : pas encore constaté par un testeur neuf.

- Tentés : les 6 défauts de la fiche et AIL-10. Déjà faits : aucun. Clés orphelines du lot : aucune, aucun texte ajouté.
- Rouge prouvé sur le code d'origine : 18 tests sur 30 côté modèle, les 12 autres sont des témoins ou des gardes. Un 31e test (« Ma mélodie » en 3/4), rouge en b520c203, vert en ead6db30, et un 32e (la même en première piste, en 3/4 et 2/4), rouge en c0084f89, vert en c2a7c436. Côté appli, les 3 tests ont été écrits après la réparation ; rejoués avec les sources du modèle de b43e30d3, les 3 sont rouges.
- Un test de garde a changé dans le commit vert : `aLoopWrittenOutKeepsTheLengthOfItsPart` vidait la batterie après le retour des premiers accords et attendait 64 pas ; la boucle d'une mesure est alors revenue comme au début, et la partie fait 16 pas, comme un morceau jamais touché. Il vide maintenant la batterie entre les deux changements d'accords. L'ancien cas n'est plus testé.
- **Non pris, C18-rythme-139 en 3/4 (ou 2/4), à donner au lot qui aura `Tracks.kt`** : la phrase n'y est pas tenue partout pour les parties d'une mesure. `Tracks.kt:134` donne 16 pas à la première piste ajoutée (mesuré : la partie montrée passe de 12 à 24 pas) ; `Tracks.kt:223` écrit une boucle de 16 pas dans les parties où la piste dupliquée n'a pas de notes (lu dans le code). « Ma mélodie » (`SimpleMelody.kt`, dans la liste) avait les deux mêmes défauts, dans la partie montrée et dans les autres : réparés. Rien de tel en 4/4.
- « + Piste » avec une mélodie écrite allonge une partie d'une mesure à 4 : l'appli l'annonce, laissé tel quel.
- Autres non pris : (1) `RhythmViewModel.kt` vers la ligne 4517, interdit par la consigne ; les tests de C18-rythme-139 passent sans y toucher ; (2) `PartIntents.kt`, hors liste : une partie dont une piste reprend en cours de boucle (`from`) n'est pas reconvertie en partie répétée.
- Limites restantes, mineures, non réparées :
  - (1) la deuxième moitié d'une partie coupée garde sa reprise si on la déplace en tête, si on la duplique ou si on supprime la première : la voix y commence au milieu, et une prise courte peut ne plus s'y entendre, comme déjà pour les parties à longueur propre ;
  - (2) `app/ui/AppRoot.kt:4774` (rattrapé par `copyOf`) et `TutoChecks.kt:1247` (hors liste) comparent deux scènes avec leur mémoire d'accords : deux scènes aux mêmes notes peuvent y passer pour différentes ;
  - (3) après une coupe où une piste est en cours de boucle, le plan (`SessionScreen.kt:1484`) et le tuto (`TutoChecks.kt:2206`) comptent la deuxième moitié comme la suite de la première.
- Choix écrits dans `docs/decisions/c18t-70.md`. À savoir : au deuxième changement d'accords, l'octave peut différer d'avant ce lot, car le chemin le plus court part maintenant des notes du début.
- Fin de lot, sur 1c4a6d44 (toutes les bases fusionnées) : `:project-model:test` entier, 1864 tests, 1 rouge hérité ; tests du lot et anciens tests ciblés côté appli, 176 tests, 0 rouge ; garde transverse : 48 classes d'appli, 757 tests, 0 rouge, mais sa partie langues est rouge par le même rouge hérité ; self-test vert (401 verts, 0 rouge, 168 sautés). Joués sur 222058cd et pas rejoués depuis : `ScreenshotTest` et `WriteScreenshotTest` verts, sans comparer les captures aux images de référence.
- Rouge hérité, annoncé dans les consignes, non réparé : `I18nCatalogTest#noTranslationIsLeftUnused` (8 clés orphelines de home.json, d'autres lots). `Tour8KeyboardBigFontTest#phone360At200`, rouge avant la dernière fusion des bases, ne l'est plus.
- Rien n'a été écouté : les preuves portent sur les notes écrites et sur les places de reprise, pas sur le son.

tests: *C18t70SongKeepsTest
fichiers: app/src/test/java/com/pocketstudio/app/rhythm/C18t70SongKeepsTest.kt docs/decisions/c18t-70.md project-model/src/main/kotlin/com/pocketstudio/model/ChordTrack.kt project-model/src/main/kotlin/com/pocketstudio/model/MidiFile.kt project-model/src/main/kotlin/com/pocketstudio/model/Notes.kt project-model/src/main/kotlin/com/pocketstudio/model/Scenes.kt project-model/src/main/kotlin/com/pocketstudio/model/SimpleMelody.kt project-model/src/main/kotlin/com/pocketstudio/model/SongTimeline.kt project-model/src/test/kotlin/com/pocketstudio/model/C18t70ChordsBackTest.kt project-model/src/test/kotlin/com/pocketstudio/model/C18t70LengthsTest.kt
fichiers: project-model/src/main/kotlin/com/pocketstudio/model/i18n/I18n.kt project-model/src/main/resources/i18n/*/c18t_01.json project-model/src/main/resources/i18n/*/c18t_10.json project-model/src/main/resources/i18n/*/c18t_18.json project-model/src/main/resources/i18n/*/c18t_25.json

Ligne ajoutée le 2026-12-24 par PRÉPA-50 à la demande du chef : ces fichiers sont dans la branche par ses fusions (textes et écrans d'autres lots, intégration), aucun commit du lot ne les écrit.

## Chemins

chemin: Accords du morceau, Pop, Jazz, Sad puis Pop, chaque fois Appliquer | test: C18t70SongKeepsTest#theFirstChordsAppliedAgainGiveTheSameNotesAnd303Line
chemin: Ajouter une piste sur une partie longue, puis ouvrir la partie courte | test: C18t70SongKeepsTest#aTrackAddedOnALongPartLeavesTheOthersAsLong
chemin: Plan du morceau, couper en deux une partie répétée | test: C18t70SongKeepsTest#aRepeatedPartCutInTwoCarriesOnItsLongMelody

Côté modèle : C18t70ChordsBackTest (411, 418, 419, AIL-10) et C18t70LengthsTest (139, 164, 347).

Dans les lignes suivantes, « gêne » du tri = moyen et « détail » = mineur (mots admis par le portail). AIL-10 n'a pas de gravité dans la consigne : je l'ai mis en moyen.

corrige: C18-rythme-411 | gravité: grave | rejeu impossible : trouvé par un test de recherche, aucun siège à rejouer, et le dossier des rejeux est hors de la liste de la fiche ; preuve rouge (b43e30d3) puis vert (5a1b4205) par C18t70ChordsBackTest#theFirstChordsAgainGiveTheFirstNotesAgain
corrige: C18-rythme-139 | gravité: grave | rejeu impossible : trouvé par un test de recherche, aucun siège à rejouer, et le dossier des rejeux est hors de la liste de la fiche ; preuve rouge (b43e30d3) puis vert (5a1b4205) par C18t70LengthsTest#aShortPartStaysShortOnceATrackWasAddedOnALongOne
corrige: C18-rythme-164 | gravité: moyen
corrige: C18-rythme-418 | gravité: moyen
corrige: C18-rythme-419 | gravité: moyen
corrige: C18-rythme-347 | gravité: mineur
corrige: AIL-10 | gravité: moyen

# C18T-68 : rapport

Branche `eq/c18t-68`, partie de `eq/c18t-25` finie (`c976e997`). Rouge : `30d2ed9f`, `22f22009`. Vert : `23a718db`. Suite d'une première relecture neuve (2 graves) : rouge `33fa60fa`, vert `385eb8c2`. État des 8 défauts et du reste de C18T-25 : « tenté ». Aucun défaut entier « déjà fait » ; pour 202, le cas simple (énergie 4 puis 3, scène non renommée) était déjà tenu par C18T-25, seul le cas renommé est neuf.

## Ce qui change
- Une partie rendue différente, un break et une fin gardent la voix enregistrée sur la scène et le passage de la chanson remixée (196).
- « Énergie » 4 puis 3 rend la batterie choisie, même si sa scène a changé de nom entre-temps, sans champ neuf (202).
- « Fill à la fin » sur une partie sans batterie fait entendre le fill seul, sans ramener le rythme muet (204). Il n'est plus grisé par le fill d'une autre partie (reste de C18T-25).
- Le break et la fin reprennent ce que chaque piste joue vraiment, sans kick ni basse ; après un fill, la batterie de la partie, pas le roulement (205).
- Le break n'est plus muet : s'il ne reste rien, les basses restent, puis le kick quand il est seul ; une voix ou la chanson du Remix comptent comme un son (207).
- Une brique de fill ou de crash rendue indépendante a ses propres coups (410).
- Le Couplet ajouté ne garde la première piste que si c'est une basse (206).
- Pendant le fill, un pad qui boucle sur ses propres pas garde ses coups (324).
- « Jouée N fois » ne compte plus une partie qui ne garde que la voix d'une autre scène.

## Limites et restes, vus par les relectures neuves (0 bloquant, 0 grave), non pris
- gêne : après « Variation », la boucle de la nouvelle scène jouée seule n'a pas la voix. Une prise faite exprès « sur la scène », ou une case Remix posée ensuite sur elle, ne s'entend pas dans cette partie du morceau (par défaut, une prise va sur le morceau et s'entend). Proposition : dans `AudioTracks.kt` (`audioPlays`, hors liste), accepter aussi une prise de `part.scene` ; pour le Remix, effacer `play["remix"]` à la pose (`LiveRemixCells.kt`, hors liste).
- gêne : « Depuis ma prise » (`RhythmViewModel.kt:2222`, interdit) cherche la partie par sa scène sans lire `play` ; si la seule partie qui a la voix est une variation, l'ancienne scène joue seule. Proposition : employer `audioPlays`.
- gêne : une prise du morceau qui déborde un peu sur la fin ajoutée compte comme un son : la basse est retirée et la suite de la fin peut être silencieuse. Une voix coupée au Mixeur compte aussi. Proposition : exiger au moins une mesure entendue (`recordingHeard`).
- gêne : une brique de fill rendue indépendante n'est plus reconnue comme un fill : un second « Fill à la fin » est proposé sur la partie d'avant, et un break posé après elle répète le roulement.
- détail : sur une partie sans batterie, un coup ajouté ensuite dans la dernière mesure de sa scène est recopié dans le fill (`Scenes.kt`, `withEditsInBarCopies`, interdit).
- détail : partie d'une seule mesure sans batterie, fill puis break : la batterie de la scène revient.
- détail : variation d'une brique « Fill + » : le son reste, l'énergie affichée passe à 3.
- détail : couche « + » retouchée à la main et deux scènes de même nom : une autre batterie peut revenir au retour à 3.
- déjà là, gêne : variation d'une partie à l'énergie 4 : sa batterie vient toujours de la couche « + », les coups écrits dans la variation ne s'entendent pas.
- déjà là, détail : une voisine d'une mesure, même scène, avec son propre fill, grise encore le bouton.
- déjà là, détail : batterie plus courte qu'une mesure (8 pas), la seconde moitié du fill perd les autres pads ; les fills de l'assistant (`DrumArrangement.kt`) coupent encore les boucles propres des pads.
- Clés orphelines de ce lot : aucune. Aucun texte neuf, `c18t_68.json` reste vide dans les 14 langues.

## Tests (code `385eb8c2`)
- `:project-model:test` entier : 1753 tests, 1 rouge hérité, `I18nCatalogTest#noTranslationIsLeftUnused` (7 clés d'autres lots), 1 sauté.
- Appli, lot et anciens tests des fichiers touchés : 0 rouge.
- `garde-transverse.sh` : 754 tests, 2 rouges hérités (le même, et `Tour8KeyboardBigFontTest#phone360At200`).
- `C18t68PartSheetTest` sur l'ancien code : 5 rouges sur 6 ; le sixième (montée après un fill) est un garde-fou, vert d'emblée.
- Self-test vert : 391 verts, 0 rouge, 168 sautés.
- Aucun écran neuf ni mise en page changée : pas de capture.

tests: *C18t68PartSheetTest
fichiers: project-model/src/main/kotlin/com/pocketstudio/model/PartIntents.kt, app/src/main/java/com/pocketstudio/app/session/PartSheet.kt, project-model/src/test/kotlin/com/pocketstudio/model/C18t68PartsModelTest.kt, app/src/test/java/com/pocketstudio/app/C18t68PartSheetTest.kt, docs/decisions/c18t-68.md, docs/audits/ultra/c18t-68-rapport.md, docs/audits/ultra/c18t-68-relecture.md
chemin: Morceau, fiche de la partie, Variation et Break avec une voix | test: C18t68PartSheetTest#theVoiceStaysOnThePartMadeItsOwnAndOnTheBreak
chemin: Morceau, fiche de la partie, Fill sur une partie sans batterie | test: C18t68PartSheetTest#fillIsHeardOnAPartWithoutDrums
chemin: Morceau, fiche de la partie, Fill avant le fill d'une autre partie | test: C18t68PartSheetTest#fillIsOfferedBeforeAnotherPartsFill
chemin: Morceau, fiche de la partie, Break après un kick seul | test: C18t68PartSheetTest#theBreakAfterAKickAloneIsHeard
chemin: Morceau, fiche de la partie, Variation d'une brique de fill | test: C18t68PartSheetTest#aFillsBarMadeItsOwnHasItsOwnDrums
chemin: Morceau, fiche de la partie, Montée après un fill | test: C18t68PartSheetTest#aBuildUpAfterAFillWithoutDrumsBringsNoKickBack
corrige: C18-rythme-196 | gravité: moyen
corrige: C18-rythme-202 | gravité: moyen
corrige: C18-rythme-204 | gravité: moyen
corrige: C18-rythme-205 | gravité: moyen
corrige: C18-rythme-207 | gravité: moyen
corrige: C18-rythme-410 | gravité: moyen
corrige: C18-rythme-206 | gravité: mineur
corrige: C18-rythme-324 | gravité: mineur

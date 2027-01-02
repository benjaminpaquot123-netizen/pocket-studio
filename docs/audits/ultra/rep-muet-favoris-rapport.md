# REP-MUET-FAVORIS : rapport
Branche `eq/rep-muet-favoris`, base `1ab1646bd9` + fusion de `7c9cd2c3adb3ae72f27c26d524bbb959fc3d2edc`. Dernier code : `021af667f233e8f58cfef5c40b6879f5dfc315df`.
État : 4 défauts ; 3 tentés ; 1 « déjà fait » pour ce qui s'affiche, partiel pour deux endroits hors de la fiche. Aucun texte neuf : `c18t_19.json` reste vide.

tests: RepMuetGelTest, RepMuetStarsTest, RepMuetBrowserStarTest, RepMuetPieceNamesTest
fichiers: app/src/main/java/com/pocketstudio/app/rhythm/RvmMixerPush.kt, app/src/main/java/com/pocketstudio/app/library/LibraryScreen.kt, app/src/main/java/com/pocketstudio/app/sounds/SoundBrowser.kt, app/src/main/java/com/pocketstudio/app/ui/AppRootPadLivePick.kt, app/src/main/java/com/pocketstudio/app/ui/AppRootWizard.kt

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| MUET-GEL | « Une piste gelée puis coupée reste muette quand je reprends la main dans le Live ou quand je lance une prise. » | tenté ; le défaut, lu seulement jusqu'ici, est prouvé. Le dégel et le solo d'une autre piste d'instrument étaient déjà justes (verts d'emblée dans `RepMuetGelTest`) |
| V1-168 (reste) | « J'ôte un favori : un message le dit et propose « Annuler ». » | tenté, aux trois endroits |
| S-76-4 (reste) | « Deux sons du même nom : seul celui qui joue est coché. » | tenté |
| NOM-BOUT | « Un bout s'appelle pareil dans la bibliothèque, dans le choix d'un son du Pad Live et dans l'atelier, dans ma langue. » | déjà fait : `RepMuetPieceNamesTest#aPieceHasOneNameInTheLibraryThePadLiveAndTheWorkshop`, vert sur le code d'avant ; partiel pour les deux endroits nommés plus bas |

corrige: MUET-GEL | gravité: moyen
corrige: V1-168 | gravité: mineur
corrige: S-76-4 | gravité: mineur

## Chemins
chemin: piste gelée coupée, un pad lancé dans le Live | test: RepMuetGelTest#aFrozenTrackCutInTheMixStaysSilentWhenILaunchAPad
chemin: choix d'un son du Pad Live, une étoile ôtée | test: RepMuetStarsTest#aStarTakenOffInThePadLiveChooserIsSaidAndCanBeGivenBack
chemin: assistant, une ligne de batterie, une étoile ôtée | test: RepMuetStarsTest#aStarTakenOffInTheAssistantIsSaidAndCanBeGivenBack
chemin: assistant, un son tout prêt d'une piste, une étoile ôtée | test: RepMuetStarsTest#aReadyMadeSoundsStarTakenOffInTheAssistantIsSaidByItsName
chemin: navigateur de sons d'une piste, une étoile ôtée | test: RepMuetBrowserStarTest#aStarTakenOffIsSaidAndCanBeGivenBack
chemin: navigateur de sons d'une piste, le message s'en va | test: RepMuetBrowserStarTest#onlyAStarTakenOffIsSaidAndNotForLong
chemin: choix d'un son du Pad Live, deux « Kick » | test: RepMuetStarsTest#ofTwoSoundsOfOneNameOnlyTheOneOnThePadIsChecked
chemin: bibliothèque, Pad Live et atelier, le nom d'un bout | test: RepMuetPieceNamesTest#aPieceHasOneNameInTheLibraryThePadLiveAndTheWorkshop

## Rouge puis vert
- `adc458d3c6` rouge: RepMuetGelTest#aFrozenTrackCutInTheMixStaysSilentWhenILaunchAPad une piste gelée puis coupée reste muette dans le Live et pendant une prise
- `fd258c0c50` vert: RepMuetGelTest#aFrozenTrackCutInTheMixStaysSilentWhenILaunchAPad une piste gelée puis coupée reste muette dans le Live et pendant une prise
- `786a8f8b3b` rouge: RepMuetStarsTest#aStarTakenOffInThePadLiveChooserIsSaidAndCanBeGivenBack un favori ôté est dit et se rend, dans le Pad Live, l'assistant et le navigateur de sons
- `c60156d3b0` rouge: RepMuetStarsTest#ofTwoSoundsOfOneNameOnlyTheOneOnThePadIsChecked deux sons du même nom, seul celui du pad est coché
- `343af77524` vert: RepMuetStarsTest#aStarTakenOffInThePadLiveChooserIsSaidAndCanBeGivenBack un favori ôté est dit et se rend, dans le Pad Live, l'assistant et le navigateur de sons
- `021af667f2` vert: RepMuetStarsTest#ofTwoSoundsOfOneNameOnlyTheOneOnThePadIsChecked deux sons du même nom, seul celui du pad est coché

Les preuves (XML du rouge) sont dans `rouges-constates/<sha du vert>/`. Le commit `6681590f88` corrige, avant les deux verts, la fin du test des homonymes (il pose maintenant les deux sons l'un après l'autre) ; les rouges ont été rejoués sur lui.

## Ce qui a été changé
- MUET-GEL : `RvmMixerPush.kt`. Le réglage d'un instrument gelé part au moteur avec la coupure et le solo de sa piste audio ; il est renvoyé quand l'un des deux change. Autre façon, plus simple mais hors de la fiche : faire envoyer aussi la tranche de l'instrument par `RvmMixerStrip.kt` l. 28-29.
- V1-168 : le message de la bibliothèque est sorti de son écran et partagé (`StarUndo`, `rememberStarUndo`, `UnstarredNotice`, dans `LibraryScreen.kt`) ; un seul composant. Il flotte en bas de la page et ne déplace rien ; dans l'assistant, au-dessus de « Retour » et « Suivant ».
- S-76-4 : la règle `lastUsed` de la bibliothèque, partagée elle aussi. Un son à moi n'est coché que par son propre nom exact.
- NOM-BOUT : rien. Les noms d'`AppRootLibrary.kt` l. 132 et d'`AppRootPadLivePick.kt` sont ceux qui s'**enregistrent** : ils restent en français, pour être redits dans toute langue (le test le vérifie en arabe puis en allemand). Y mettre `shownPiece` les figerait dans la langue du jour. `tr("Bout")` y est un dernier recours jamais atteint : un bout sans nom reprend son nom automatique (`CutShelf.kt` l. 253-258).

## Points laissés, avec la ligne voulue
1. **NOM-BOUT, non pris** : une fois posé, le son d'un bout garde à l'écran son nom français. `project-model/src/main/kotlin/com/pocketstudio/model/DefaultNames.kt` l. 347-356 (`shownSample`) ne traduit que « Voix » ; voulu, avant `if (first in STEMS …)` : `shownPiece(name).let { if (it != name) return it }`.
2. **NOM-BOUT, non pris** : `remix/WorkshopDrag.kt` l. 188, `p.name.ifBlank { tr("Bout") }` ; voulu `DefaultNames.shownPiece(p.name).ifBlank { tr("Bout") }`.
3. **MUET-GEL, non pris, lu et pas essayé** : `rhythm/RvmLiveMute.kt` l. 22-27 lit la coupure et le solo de l'instrument, pas ceux de sa piste audio. La colonne du Live ne dit donc pas « coupée » quand la piste gelée l'est. Voulu : lire la tranche de `Freeze.audioOf(p, id)`.

## Vérifications de fin
- Voisins du Live, du gel, du mixeur, de la bibliothèque, de l'assistant et du navigateur, avec les quatre classes neuves : 235 tests, 0 rouge.
- Les six classes `CaptureMatrix*` (et `PairwiseTest`) : 471 tests, 0 rouge.
- `scripts/bench/garde-transverse.sh` : VERT, 48 classes, 757 tests.
- `scripts/bench/selftest.sh` : vert, 401 verts, 0 rouge, 168 sautés ; joué après le dernier code, avec les preuves déjà rangées.
- `:project-model:test` pas joué : ni modèle ni catalogue touché.
- Captures des trois écrans touchés, regardées en entier (non commitées) : message lisible, au-dessus des boutons, rien ne bouge.
- Pas fait : siège de testeur IA, écoute réelle, téléphone. Le muet et le solo sont prouvés sur le moteur simulé seulement.

## Ce qui n'est pas vert
Rien dans ce qui a été joué. Les rouges hérités nommés par la consigne n'ont pas été recherchés un par un.

# P-31 : rapport (bibliothèque de sons)
Branche `eq/p-31`, base `7532a51fc00bac5adec343ef11dfbbf95f9881fd`. Dernier code : `cee2cdcbef6d2cbf20ebb7614584fe98f1ba05fd`.
État : 19 points ; 10 tentés, dont 2 partiels (V1-168, S-76-4) ; 7 déjà faits, dont 1 partiel (V1-055) ; 2 non pris (S-26-2, S-n10-6).

tests: P31BibliothequeTest, P31FavorisTest, P31TelechargementTest
fichiers: app/src/main/java/com/pocketstudio/app/library/LibraryScreen.kt, app/src/main/java/com/pocketstudio/app/library/SoundLibraryViewModel.kt, app/src/test/java/com/pocketstudio/app/library/C18t76aFavorisTest.kt, app/src/test/java/com/pocketstudio/app/library/C18tN10FavorisTest.kt, app/src/test/java/com/pocketstudio/app/library/P31BibliothequeTest.kt, app/src/test/java/com/pocketstudio/app/library/P31FavorisTest.kt, app/src/test/java/com/pocketstudio/app/library/P31TelechargementTest.kt, app/src/test/java/com/pocketstudio/app/library/RepAssistantScreenTest.kt, project-model/src/main/kotlin/com/pocketstudio/model/SoundMarks.kt, project-model/src/main/resources/i18n/ar/p_31.json, project-model/src/main/resources/i18n/de/p_31.json, project-model/src/main/resources/i18n/en/p_31.json, project-model/src/main/resources/i18n/es/p_31.json, project-model/src/main/resources/i18n/hi/p_31.json, project-model/src/main/resources/i18n/id/p_31.json, project-model/src/main/resources/i18n/it/p_31.json, project-model/src/main/resources/i18n/ja/p_31.json, project-model/src/main/resources/i18n/ko/p_31.json, project-model/src/main/resources/i18n/nl/p_31.json, project-model/src/main/resources/i18n/pl/p_31.json, project-model/src/main/resources/i18n/pt-BR/p_31.json, project-model/src/main/resources/i18n/tr/p_31.json, project-model/src/main/resources/i18n/zh-CN/p_31.json

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| V1-055 | « Un téléchargement échoue puis réussit : le message d'échec s'en va, et l'appli dit que l'instrument est donné à ma piste. » | partiel : la première moitié était déjà faite, preuve `P31TelechargementTest#aFailureGoesWhenTheSamePackComes`, vert d'emblée ; la seconde est hors de la fiche |
| AIL-46 | « En néerlandais, le bouton qui garde mon son ne dit pas « enregistrer au micro ». » | tenté |
| V2-295 | « Je lis les packs dans l'ordre alphabétique de ma langue. » | tenté |
| V2-350 | « Je rouvre la bibliothèque : la tuile des favoris est à la même place qu'avant. » | tenté |
| V2-372 | « Un téléchargement finit : les packs de la liste ne bougent pas. » | tenté |
| V1-168 | « J'ôte un favori : un message le dit et propose « Annuler ». » | partiel : dans la bibliothèque, oui ; dans le choix d'un son du Pad Live, l'assistant et le navigateur de sons, non |
| R-32-16 | « Je rouvre la feuille des sons pendant un téléchargement : aucun paquet déjà là n'est repris de zéro. » | tenté |
| S-26-2 | « Je charge le pack « Fête » depuis la bibliothèque de sons : il se pose comme depuis Pad Live. » | non pris : la cause est dans des fichiers hors de la fiche |
| S-57-5 | « Fermer un message de « Mes projets » n'efface pas une nouvelle de la bibliothèque que je n'ai pas lue. » | tenté |
| S-76-4 | « Deux sons du même nom : seul celui qui joue est coché. » | partiel : dans la bibliothèque, oui ; dans le choix d'un son du Pad Live, non |
| S-n10-2 | « Un téléchargement rate : je lis l'échec sur sa page, même si j'en lance un autre. » | tenté |
| S-n10-6 | « En anglais, « : » suit le nom de l'instrument sans espace. » | non pris : la cause est dans `RealInstruments.kt`, hors de la fiche |
| S-n3-2 | « Un téléchargement a raté, je fais Suivant puis Retour : le message d'erreur est encore là. » | déjà fait, preuve : `P31TelechargementTest#theFailureIsThereAfterNextThenBack`, vert d'emblée |
| S-n10-4 | « Une ☆ refusée me dit pourquoi, et une ☆ d'un son disparu ne compte plus. » | tenté |
| V1-150 | « En coréen, le nom du pad Clap s'affiche en coréen, une seule fois. » | déjà fait, preuve : `C18t24LibraryTest#aSoundTheAssistantPutsOnAPadIsSaidInTheInterfacesLanguage`, ancien test, vert |
| V1-139 | « Je touche « Annuler » pendant un téléchargement : il s'arrête, et rien d'autre n'est choisi sous mon doigt. » | déjà fait, preuve : `C18t32AssistantTest#cancellingADownloadPutsNoOtherChoiceUnderTheFinger`, ancien test, vert |
| V1-141 | « J'ouvre l'assistant : le texte suit le titre de près, sans grand vide. » | déjà fait, preuve : `C18t32AssistantTest#theTextFollowsTheTitleClosely`, ancien test, vert |
| S-76-6 | « Un son de la bibliothèque nommé par l'appli s'affiche dans ma langue. » | déjà fait : `DefaultNames.ofLibrary` dans `songFrom`, vu dans le code, sans test neuf |
| S-assistant-3 | « Je tourne le téléphone : les nouveautés restent à leur place dans la bibliothèque. » | déjà fait, preuve : `P31BibliothequeTest#turningThePhoneLeavesTheNewsWhereTheyAre`, vert d'emblée |

corrige: AIL-46 | gravité: mineur
corrige: V2-295 | gravité: mineur
corrige: V2-350 | gravité: mineur
corrige: V2-372 | gravité: mineur
corrige: V1-168 | gravité: mineur
corrige: R-32-16 | gravité: mineur
corrige: S-57-5 | gravité: mineur
corrige: S-76-4 | gravité: mineur
corrige: S-n10-2 | gravité: mineur
corrige: S-n10-4 | gravité: mineur

## Chemins
chemin: Bibliothèque de sons, liste des packs | test: P31BibliothequeTest#aDownloadEndsAndThePacksDoNotMove
chemin: Bibliothèque de sons, ☆ | test: P31BibliothequeTest#aStarTakenOffIsSaidAndCanBeGivenBack
chemin: Assistant, téléchargement raté | test: P31TelechargementTest#theFailureIsThereAfterNextThenBack
chemin: Mes projets, « Compris » | test: P31TelechargementTest#closingTheProjectsMessageKeepsTheNewsOfTheLibrary

## Rouge puis vert
- `7a1d7cabe6` rouge: in Dutch the button that keeps my sound does not say record (AIL-46, P31BibliothequeTest#inDutchTheButtonThatKeepsMySoundDoesNotSayRecord)
- `ec7bc6abdc` rouge: the packs are in the alphabetical order of my language (V2-295, P31BibliothequeTest#thePacksAreInTheAlphabeticalOrderOfMyLanguage)
- `4cba0a762b` rouge: opened again, the favourites are where they were (V2-350, P31BibliothequeTest#openedAgainTheFavouritesAreWhereTheyWere)
- `141a13bb07` rouge: a download ends and the packs do not move (V2-372, P31BibliothequeTest#aDownloadEndsAndThePacksDoNotMove)
- `56b4280aac` rouge: of two sounds of the same name only the one that plays is checked (S-76-4, P31BibliothequeTest#ofTwoSoundsOfTheSameNameOnlyTheOneThatPlaysIsChecked)
- `7edc3db6b3` rouge: a star taken off is said and can be given back (V1-168, P31BibliothequeTest#aStarTakenOffIsSaidAndCanBeGivenBack)
- `0e11f938fa` rouge: a star refused says why, a sound gone takes no room (S-n10-4, P31FavorisTest#theStarOfASoundGoneFromItsPackTakesNoRoom)
- `cfb04709f4` rouge: a pack already there is never fetched again (R-32-16, P31TelechargementTest#aPackAlreadyThereIsNeverFetchedAgainOneByOne)
- `aa58c3bde6` rouge: closing the projects' message keeps the news of the library (S-57-5, P31TelechargementTest#closingTheProjectsMessageKeepsTheNewsOfTheLibrary)
- `e6237afeb1` rouge: a failure is still said when another download starts (S-n10-2, P31TelechargementTest#aFailureIsStillSaidWhenAnotherDownloadStarts)
- `b7bb7f598e` test: what the library already did, kept (V1-055, S-n3-2, S-assistant-3)
- `29170e25d5` test: the sounds of the two-sounds and star tests carry their own names
- `71fbc2c972` vert: in Dutch the button that keeps my sound does not say record (AIL-46, P31BibliothequeTest#inDutchTheButtonThatKeepsMySoundDoesNotSayRecord)
- `b4efe72e07` vert: the packs are in the alphabetical order of my language (V2-295, P31BibliothequeTest#thePacksAreInTheAlphabeticalOrderOfMyLanguage)
- `83a3a96bd4` vert: opened again, the favourites are where they were (V2-350, P31BibliothequeTest#openedAgainTheFavouritesAreWhereTheyWere)
- `0820dfd2a6` vert: a download ends and the packs do not move (V2-372, P31BibliothequeTest#aDownloadEndsAndThePacksDoNotMove)
- `0aeb230d71` vert: of two sounds of the same name only the one that plays is checked (S-76-4, P31BibliothequeTest#ofTwoSoundsOfTheSameNameOnlyTheOneThatPlaysIsChecked)
- `b2492a1223` vert: a star taken off is said and can be given back (V1-168, P31BibliothequeTest#aStarTakenOffIsSaidAndCanBeGivenBack)
- `fbfccc3bd2` vert: a star refused says why, a sound gone takes no room (S-n10-4, P31FavorisTest#theStarOfASoundGoneFromItsPackTakesNoRoom)
- `c00eb7cfb3` vert: a pack already there is never fetched again (R-32-16, P31TelechargementTest#aPackAlreadyThereIsNeverFetchedAgainOneByOne)
- `d4a6b6755d` vert: closing the projects' message keeps the news of the library (S-57-5, P31TelechargementTest#closingTheProjectsMessageKeepsTheNewsOfTheLibrary)
- `a492d79e40` vert: a failure is still said when another download starts (S-n10-2, P31TelechargementTest#aFailureIsStillSaidWhenAnotherDownloadStarts)
- `7356defb97` docs: P-31 decisions
- `883c049338` docs: red seen for the ten greens of P-31
- `15766a0515` rouge: a download that brings nothing leaves no hole (V2-372) (P31BibliothequeTest#aDownloadThatBringsNothingLeavesNoHole, P31BibliothequeTest#afterTheQueueNoHoleIsLeftUnderThePacks)
- `fa265b2264` rouge: « Tout compléter » only takes away the failures it retries (S-n10-2) (P31TelechargementTest#completingWithoutTheFailedPackKeepsItsFailureSaid, P31TelechargementTest#aFailureRetriedByTheQueueGoesEvenWhileAnotherComes)
- `d1612ab6bf` vert: a download that brings nothing leaves no hole (V2-372) (P31BibliothequeTest#aDownloadThatBringsNothingLeavesNoHole, P31BibliothequeTest#afterTheQueueNoHoleIsLeftUnderThePacks)
- `f86a622081` vert: « Tout compléter » only takes away the failures it retries (S-n10-2) (P31TelechargementTest#completingWithoutTheFailedPackKeepsItsFailureSaid, P31TelechargementTest#aFailureRetriedByTheQueueGoesEvenWhileAnotherComes)
- `12d54de0ca` rouge: what is left of a queue's failure stays on its page (S-n10-2) (P31TelechargementTest#whatIsLeftOfTheQueuesFailureStaysOnItsPage)
- `36bdd5835c` rouge: a sound put on a live pad keeps the unread news (S-57-5) (P31TelechargementTest#aSoundPutElsewhereKeepsTheNewsOfTheLibrary)
- `1e9730fbbd` vert: what is left of a queue's failure stays on its page (S-n10-2) (P31TelechargementTest#whatIsLeftOfTheQueuesFailureStaysOnItsPage)
- `973f5918b1` vert: a sound put on a live pad keeps the unread news (S-57-5) (P31TelechargementTest#aSoundPutElsewhereKeepsTheNewsOfTheLibrary)
- `8d8d44384c` rouge: a new version that does not come leaves no hole (V2-372) (P31BibliothequeTest#aNewVersionThatDoesNotComeLeavesNoHole)
- `0cfe177830` rouge: a message closed, then a sound put, keep the unread news (S-57-5) (P31TelechargementTest#aMessageClosedThenASoundPutKeepTheNews)
- `4661ab2a5a` vert: a new version that does not come leaves no hole (V2-372) (P31BibliothequeTest#aNewVersionThatDoesNotComeLeavesNoHole)
- `cee2cdcbef` vert: a message closed, then a sound put, keep the unread news (S-57-5) (P31TelechargementTest#aMessageClosedThenASoundPutKeepTheNews)
- `ad77b87c12` docs: P-31 decisions, what a pack that does not come gives back
- `6a2b2a170f` docs: red seen for the six last greens of P-31

Preuves des rouges : `docs/audits/ultra/rouges-constates/<sha du vert>/`, une par vert (16), chacun rejoué sur son parent.
Trois tours : les dix premiers verts, puis quatre après la première relecture, puis deux après la seconde.
`d1612ab6bf` (V2-372) porte aussi l'annonce vocale du message « retiré des favoris » et le nom du bandeau lu depuis une source contrôlée (`I18nCatalogTest#everyTextPassedInAVariableComesFromACheckedSource`, rougi par `b2492a1223`, vert depuis).

## Anciens tests changés
- `RepAssistantScreenTest#theNewSoundsKnownAtOpeningStayAtTheTop`, devenu `theNewSoundsKnownAtOpeningAreUnderTheSoundsToo` : remplacé par la phrase de V2-350, « la tuile des favoris est à la même place qu'avant ».
- `C18tN10FavorisTest` : son pack déclare maintenant les 200 sons qui portent une étoile (S-n10-4, « une ☆ d'un son disparu ne compte plus »).
- `C18t76aFavorisTest` : de vrais sons d'un pack au lieu de sons à moi qui n'existaient pas (même phrase).

## Points laissés, avec la ligne voulue
- **S-n10-6** (`instruments/RealInstruments.kt:184`, hors de la fiche) : `tr("Arrêter le téléchargement") + " : " + tr(e.name)` devient `tr("Arrêter le téléchargement : %s", tr(e.name))`, avec la phrase dans les 14 langues.
- **S-26-2** (hors de la fiche) : `liveStarter(bpm)` rend des boucles à quatre temps même dans un morceau à trois temps. Voulu : `liveStarter(bpm, beatsPerBar)`, donné par `AppRootLivePadsPage.kt:35`, `AppRootLivePage.kt:54`, `AppRootTabMorceau.kt:175`, `AppRootPadLivePage.kt:67`, `PadLiveController.kt` et `RvmLiveStarter.kt` (`PadLiveRoute.kt` et `RhythmViewModel.kt` le nomment aussi, à vérifier).
- **V1-055** (`rhythm/RvmUseInstrument.kt:15-27`, hors de la fiche) : au second choix, retour sans un mot. Voulu, avant ce `return`, quand le fichier manquait : `saidDone(tr("Nouveau son : %s", DefaultNames.shown(name)))` ; ou montrer aussi `packs.readyNote` dans `AppRootSounds.kt` (interdit).
- **V1-168** (`AppRootPadLivePick.kt:152`, `AppRootWizard.kt:122`, interdits ; `sounds/SoundBrowser.kt:74`, hors de la fiche) : le même message « retiré des favoris / Annuler » que `library_unstarred`, qui rappelle `toggleFavorite`.
- **S-76-4** (`AppRootPadLivePick.kt:83-89`, interdit) : chercher le son joué avec la même règle que `lastUsed` de `LibraryScreen.kt`, au lieu du premier du même nom.
- **S-57-5** (`AppRootPadLivePick.kt:58`, interdit) : le choix d'un son du Pad Live, ouvert puis fermé, compte encore la nouvelle comme lue sans la montrer. Voulu : y afficher `packs.readyNote`.

## À savoir
- V2-372 : un peu de vide reste sous un pack fini, et là où étaient « Nouveaux sons » et « Tout télécharger », jusqu'à la prochaine ouverture. Un pack arrêté, raté ou supprimé rend sa place : ceux du dessous remontent alors. Cas rare où un vide reste (`LibraryScreen.kt:753`) : « Mettre à jour » un pack, puis « Tout télécharger », et la mise à jour échoue pendant la file ; il part à la prochaine ouverture.
- S-57-5 : une nouvelle lue dans l'assistant est redite une fois dans la bibliothèque (`SoundLibraryViewModel.kt:690`). Rien n'est perdu.
- S-n10-2 : le message d'une file ratée dit toujours « touche « Tout compléter » pour réessayer » (texte ancien). Si les packs qui restent ont déjà été vus, c'est « Télécharger » ou « Tout télécharger » qui les reprend.
- S-76-4 : un morceau ne garde que le nom du son. De deux sons du même nom jamais choisis sur ce téléphone, c'est le premier qui est coché.
- V1-168 : tourner le téléphone fait partir le message ; l'étoile reste ôtée.
- S-n10-4 : à partir de 200 étoiles, chaque ☆ touchée relit la liste des packs et de « Ma bibliothèque » (déjà le cas pour les packs avant le lot).

## Captures regardées en entier (jamais commitées)
360 dp, texte normal : bibliothèque avant, pendant et après un téléchargement seul (avec et sans batterie) et « Tout télécharger » ; ordre des packs ; place des favoris ; deux « Boum » dont un seul coché ; « « Boum » retiré des favoris. Annuler » ; fiche d'un son en néerlandais (« Houden »). Première passe : un grand vide sous chaque pack après « Tout télécharger », réparé par `d1612ab6bf`.

## Vérifications de fin
Passage sur `ad77b87c12` (dernier code `cee2cdcbef`, le reste n'est que texte et preuves) :
- `--tests '*P31*'` : 31 tests, 0 rouge, rejoués trois fois.
- `:project-model:test` entier : 2745 tests, 1 rouge, connu de la base : `I18nCatalogTest#noTranslationIsLeftUnused` (trois vieux textes, aucun de ce lot).
- Les 108 classes voisines de l'appli, avec P14, P44, P47, P55, P57, P58 et RepGel : 2 rouges, aucun revu sur ce code en les rejouant.
  - `P44OpeningTest#aPadTooBigForTheMemoryIsNotSaidUnreadable` : instable, et déjà sur la base (`7532a51f` : rouge 4 fois sur 8 rejeux).
  - `P57PisteMuetteTest#onATrackAtZeroThePadsAreHeard` : rouge une seule fois, dans ce grand passage ; vert 5 fois sur 5 sur ce code et 8 sur 8 sur la base. Cause non trouvée ; il ne passe pas par les fichiers de ce lot.
- `scripts/bench/garde-transverse.sh` : 48 classes, 757 tests, vert ; sa partie langues est rouge pour le seul `noTranslationIsLeftUnused` ci-dessus.
- `scripts/bench/selftest.sh` : 401 verts, 0 rouge, 0 en quarantaine, 168 sautés par le banc lui-même (aucun par ce lot). Joué sur `6a2b2a170f`.
- CI du paquet : pas encore passée, elle appartient au chef.

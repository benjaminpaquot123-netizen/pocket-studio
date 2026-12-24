# C18T-N3 : rapport (restes des lots finis)

Branche `eq/c18t-n3`, posée sur la tête finie de `eq/c18t-44` (83961e208), avec la tête finie de `eq/c18t-32` (3dff0069). L'intégration `ccr-80af1a1b-mn0wec` (9b03ff265) est fusionnée ; rien ne manque de `eq/base-c18t`. Code `14a176ae`.
État : six points tentés, un déjà fait (V1-228), un non pris (la chanson posée sur le Drop). Dans V1-181, une partie était déjà faite.

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| V1-126 | Le décompte démarre : le mot « Décompte » accompagne le chiffre. | tenté, aux deux endroits, dans les 14 langues et en français |
| Reste M2 de 32 | Un téléchargement raté est dit là où il a raté ; quand je continue l'assistant ou que je le rouvre, son message ne me suit plus. | tenté, « Pas téléchargé » compris |
| Reste de 32, TalkBack | TalkBack annonce les messages de l'assistant ; la croix de la recherche dit qu'elle ferme la recherche ; la loupe dit si la recherche est ouverte. | tenté |
| Reste de 93 | Des sons que la liste ne nomme plus sont gardés : l'appli me le dit au lieu de les cacher en silence. | tenté |
| Reste de 25, Drop | La chanson posée sur le Drop : je retire tout ce qui précède, puis j'ajoute une partie devant ; la chanson reste sur le Drop. | non pris (fichiers hors liste) |
| Reste de 25, fill | « Fill à la fin » n'est grisé que si MA partie finit déjà par un fill. | tenté |
| V1-181, reste | Le nom du son s'affiche avec les guillemets de la langue de l'appli. | tenté pour « … est dans ta bibliothèque » ; déjà fait dans `PartySounds.kt` et `LiveStarter.kt` |
| V1-228, `ui/PlayStrip.kt` | Pendant qu'une partie tourne en boucle, le temps affiché ne dépasse jamais la durée affichée. | déjà fait |

## Rouge puis vert
- Fill : `2fab1984` rouge, `4e6b5e00` vert. Quatre cas rouges avant.
- Décompte : `c1008c29` rouge, `e6f35344` vert. Le test a changé dans le commit vert : il comptait aussi le mot dans la phrase du dessous, ce qui le rendait faux en allemand et en hindi. Il cherche maintenant le titre seul, sur une seule ligne, et un cas à 130 % s'est ajouté. Ce cas et la règle « une seule ligne » n'ont pas été vus rouges par un test : le défaut (titre coupé en deux, barre qui grandit) a été vu sur des captures de ma première version.
- Assistant : `8b9044d6` rouge, `a8dd5691` vert. Sept cas rouges avant.
- Sons gardés et guillemets : `c8e13649` rouge, `14a176ae` vert. Trois cas rouges avant. `controlASoundIDeletedIsNotToldAsLost` s'est ajouté avec la correction : c'est un contrôle.
- Déjà faits, verts d'emblée : `C18tN3QuotesTest#aSoundsNameHasTheQuotesOfTheAppsLanguage` (V1-181, modèle) et l'ancien `Barre5PlayPositionTest#aLoopedPartCounterNeverPassesItsLastBar` (V1-228).
- Aucun ancien test ne demandait un défaut : aucun n'est modifié.

## Choix (raison, retour arrière)
- Décompte : « Décompte · Prêt ? » quand les deux tiennent sur une ligne, sinon « Décompte » seul. Raison : la barre ne grandit pas entre le décompte et la prise. En dessous (police à 200 %), « Décompte » seul. Retour arrière : `RecordBar.kt`.
- Téléchargement raté : le message reste sur la page où il est arrivé, puis se tait sur les autres pages et à la réouverture. La bibliothèque, elle, le dit encore une fois l'assistant fermé. Un nouvel échec du même pack se redit. Retour arrière : `SoundLibraryViewModel.kt`.
- Sons hors de la liste : une phrase dans la bibliothèque, une fois par lot de sons ; les noms de fichiers déjà dits sont notés dans `sons-hors-liste.dit`, à côté des sons. Aucun fichier son n'est supprimé. Une liste illisible garde sa propre phrase, seule. Retour arrière : `MySoundLibrary.kt`.
- Fill : la partie suivante n'est le fill de la mienne que si elle continue la même scène plus loin que son début. Retour arrière : `PartIntents.kt`, `endsOnFill`.

## Non pris (hors liste)
- La chanson sur le Drop : `Remix.atStep` vaut 0 dans deux cas que rien ne distingue, « posée au début par moi » et « arrivée au début parce que j'ai retiré ce qui précédait ». Le premier doit rester au début (`C18t25RemixPlaceTest#aSongPlacedAtTheStartStaysThere`). Il faut un champ de plus dans `Remix.kt` (format du projet) et `setRemixAt` dans `RhythmViewModel.kt`, tous deux hors de mes fichiers.
- Guillemets doublés possibles ailleurs, mêmes noms de sons : `LibraryScreen.kt` (vers 389 et 461) et `PadLive.kt` (vers 253). Vu à la lecture, pas testé.

## À savoir
- La ligne « Dans la file d'attente » suit encore de page en page : elle dit ce qui se passe maintenant, pas un échec.
- Une liste illisible déjà dite par une version plus ancienne peut être suivie une fois de la nouvelle phrase.
- Un reste d'enregistrement interrompu, à côté d'une liste lue en partie, peut être compté comme un son gardé.
- Un son écrit depuis moins d'une heure n'est pas annoncé tout de suite : un son en train d'être gardé n'est pas encore dans la liste.
- Traductions des deux phrases neuves relues sans locuteur natif.
- Clés orphelines à cause de ce lot : aucune. « Prêt ? » et « Effacer » servent toujours.
- Captures regardées pour la seule barre d'enregistrement ; `c01_rythme_record_bar.png` et `c01_clavier_take.png` bougeront quand elles seront refaites (non commitées). Rien n'a été essayé sur un vrai téléphone, ni écouté avec TalkBack.

## Vérifications sur `14a176ae`
- `C18tN3*` et les anciens tests des fichiers touchés : 641 tests distincts de l'appli, 0 rouge. Les premiers ont été joués juste avant les commits verts, sur le même code.
- `:project-model:test` en entier : 2035 tests, 1 sauté, 1 rouge, `I18nCatalogTest#noTranslationIsLeftUnused`, hérité : 10 clés inutiles, dont aucune n'est de ce lot ; chacune existe déjà, dans les mêmes conditions, à mon départ (`8a2a0af6`). Les deux rouges annoncés de `CountWordsTest` ne le sont pas ici.
- `scripts/bench/garde-transverse.sh` entière : 48 classes, 757 tests de l'appli verts. Sa partie langues sort en rouge sur ce même test hérité.
- `scripts/bench/selftest.sh` : 401 verts, 0 rouge, 0 en quarantaine, 168 sautés (sièges hors d'un tour).
- L'intégration, fusionnée après ces passes, ne change que le banc, la CI et des textes : rien dans `app/`, `project-model/` ni `engine/`. Les tests de l'appli et le self-test n'ont pas été rejoués dessus ; `test_lots_ouverts.sh`, `test_pre_vol.sh` et `test_controles_parts.py`, oui : verts.

## Tests
tests: *C18tN3*, *C18t32*, *C18t93*, *C18t25*, *C18t10DecompteTest, *RepBarrePriseTest, *RecordBar*, *Wizard*, *MySound*, *Barre5*, *PlayStrip*
fichiers: app/src/main/java/com/pocketstudio/app/library/MySoundLibrary.kt, app/src/main/java/com/pocketstudio/app/library/SoundLibraryViewModel.kt, app/src/main/java/com/pocketstudio/app/library/WizardScreen.kt, app/src/main/java/com/pocketstudio/app/record/RecordBar.kt, app/src/test/java/com/pocketstudio/app/, project-model/src/main/kotlin/com/pocketstudio/model/PartIntents.kt, project-model/src/main/resources/i18n/, project-model/src/test/kotlin/com/pocketstudio/model/
chemin: Enregistrer, décompte, taille normale | test: C18tN3DecompteTest#theCountInIsNamedBesideItsFigure
chemin: Enregistrer, décompte, police à 130 % | test: C18tN3DecompteTest#theCountInIsNamedBesideItsFigureInBigText
chemin: Enregistrer, décompte, police à 200 % | test: C18tN3DecompteTest#theCountInIsNamedUnderItsFigureInHugeText
chemin: Assistant, téléchargement raté, étape suivante | test: C18tN3TelechargementTest#aFailedDownloadDoesNotFollowMeToTheNextPage
chemin: Assistant, téléchargement raté, retour aux styles | test: C18tN3TelechargementTest#aFailedDownloadDoesNotFollowMeBackToTheStyles
chemin: Assistant rouvert après un échec | test: C18tN3TelechargementTest#aFailedDownloadIsNotThereWhenIOpenTheAssistantAgain
chemin: Assistant, « Pas téléchargé » | test: C18tN3TelechargementTest#whatTheQueueLeftOutDoesNotFollowMeEither
chemin: Assistant, messages dits par TalkBack | test: C18tN3AssistantTest#theMessagesAreAnnounced
chemin: Assistant, recherche de style, croix | test: C18tN3AssistantTest#theCrossSaysThatItClosesTheSearch
chemin: Assistant, recherche de style, loupe | test: C18tN3AssistantTest#theMagnifierSaysWhetherTheSearchIsOpen
chemin: Bibliothèque, sons sans leur liste | test: C18tN3SonsHorsListeTest#soundsWithoutTheirListAreToldOnceAndKept
chemin: Bibliothèque, son refusé par la liste | test: C18tN3SonsHorsListeTest#aSoundItsListRefusesIsToldToo
chemin: Garder un son, message | test: C18tN3SonsHorsListeTest#aKeptSoundHasOnePairOfQuotes
corrige: V1-126 | gravité: mineur
corrige: C18T-32-M2 | gravité: moyen
corrige: C18T-32-TALKBACK | gravité: mineur
corrige: C18T-93-RESTE | gravité: moyen
corrige: C18T-25-FILL | gravité: moyen
corrige: V1-181 | gravité: mineur

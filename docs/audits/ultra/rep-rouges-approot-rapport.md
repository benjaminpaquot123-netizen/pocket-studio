# REP-ROUGES-APPROOT : les rouges écrits d'avance

Base : `313705d3` (`ccr-80af1a1b-mn0wec`). Une branche par fiche, chacune ne porte que ses tests ; ce rapport et la relecture vivent sur `eq/rep-rouges-approot`.
Chaque test pose sa mise en place avec `check` (« mise en place : … », une `IllegalStateException`) : seule une `AssertionError` qui commence par l'identifiant du défaut est le défaut lui-même. Préfixes : A/ = `app/src/main/java/com/pocketstudio/app/`, T/ = `app/src/test/java/com/pocketstudio/app/`.

## 1. REP-APPROOT : `eq/rep-rouges-approot`, `T/RepApprootRougesTest.kt`

16 tests, 12 rouges, 4 verts. 14 défauts : 12 ont leur rouge, REV-L1157 et T12-37 sont « déjà fait ».

| Défaut | Test | Où (faute) | Ce que dit l'échec |
|---|---|---|---|
| T12-01 | `t12_01_homeDuringAnExportSaysWhatBecomesOfIt` | A/ui/AppRoot.kt:634-657 | « de retour à l'accueil pendant un export, aucun message ne dit qu'il continue ou qu'il s'arrête » |
| T12-40 | `t12_40_theMixShowsTheAcidAndTheRemixOnlyWhenTheSongHasThem` | A/ui/AppRoot.kt:4716-4729 | « tranches du mixage qui n'existent pas dans mon morceau, sans une phrase… expected:<[]> but was:<[Acid 303, Remix]> » |
| T17-49 | `t17_49_theGreyTimelineSaysAddAPartFirst` | A/ui/AppSpaces.kt:207-240 ; AppRoot.kt:3913, 3925 | « « Ligne du temps » grisée touchée, « Ajoute d'abord une partie au morceau » n'est dit nulle part » |
| T17-74 | `t17_74_goToTheSongShowsTheVoiceJustLaid` | AppRoot.kt:3900-3902, 3925 | « « Aller au morceau » ne montre pas la voix posée (ligne du temps ouverte : false) » |
| T17-50 | `t17_50_theSeparationCardAtHomeShowsTheRemix` | A/remix/RemixFromHome.kt:304 ; AppRoot.kt:1599-1612 | « la carte « Séparation… » touchée, l'accueil reste devant » |
| T17-66 | `t17_66_theVoicePageOpenedAndLeftAddsNothing` | AppRoot.kt:1659-1663 | « page voix ouverte puis quittée sans enregistrer, pistes audio en plus expected:<0> but was:<1> » |
| T17-75 | `t17_75_myLibraryShowsTheSynthSoundsIKept` | AppRoot.kt:706, 802, 4335-4337 ; A/library/SoundShelfBrowser.kt:94, 120 | « « Ma bibliothèque » ne montre pas « Mon son à moi », gardé au synthé » |
| T17-70 | `t17_70_myProjectsInTwoTouchesOfTheThumb` | AppSpaces.kt:306-331 | « « Mes projets » est en haut de la page (y = 211.0), hors du pouce (moitié basse : y > 390.0) » |
| T12-68 (doute levé : vrai) | `t12_68_theTakeSaysTheLoopGotLonger` | AppRoot.kt:4500-4525 ; `takeLoopSong` de RhythmViewModel.kt:9470 lu par aucun écran | « la boucle est passée de 1 à 4 mesures ; ce qui est dit : « Tu as 4 mesures pour jouer ta mélodie, puis elle recommence. » » |
| T12-37 (doute) | `t12_37_goingHomeStopsTheTake`, `t12_37_leavingTheAppStopsTheTakeOrSaysSo` | sans objet | **déjà fait** : vers l'accueil la prise s'arrête ; par le bouton Accueil du téléphone elle continue, mais la notification « ● Enregistrement » le dit |
| REV-L1157 (doute) | `revL1157_theProBarStaysPutFromTabToTab` (411 × 891 dp) | sans objet | **déjà fait** |
| T17-25 (doute levé : vrai) | `t17_25_stopAndCancelStayPutWhenTheTakeStarts` | A/audiotracks/AudioTracksScreen.kt:319-327 : cause trouvée, « Décompte : 4… la prise commence sur le premier temps » passe sur plusieurs lignes, « Enregistrement : 0,4 s » sur une | « « Arrêter et garder » et « Annuler » bougent au début de la prise » : 48 px de moins (316 → 268 et 372 → 324), presque la place d'un bouton |
| T17-21 | `t17_21_openedOnTheFavouritesOneBackCloses` (rouge) et `t17_21_aFolderIWentIntoGoesUpOnBack` (vert : la seconde moitié de la phrase, à garder) | SoundShelfBrowser.kt:379-380 | « ouverte sur Favoris, un seul retour ne ferme pas la fiche expected:<1> but was:<0> » |
| T12-35 (doute levé : vrai) | `t12_35_aStarOnEverySynthSound` | SoundShelfBrowser.kt:411, 528-535 | « sons de synthé montrés 16, étoiles ☆ sur leurs tuiles expected:<16> but was:<0> » |

À savoir pour le correcteur :
- la classe tourne avec les vraies largeurs de texte (`GraphicsMode.NATIVE`) : sans elles T17-25 passe vert à tort.
- T17-66 : T/nav/RecordVoiceWaysTest.kt:55 et 75 exigent encore la piste à l'ouverture. T12-35 : Biblio2StarHintTest cite l'ancien comportement.

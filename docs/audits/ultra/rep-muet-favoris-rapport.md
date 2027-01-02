# REP-MUET-FAVORIS : rapport
Branche `eq/rep-muet-favoris`, base `1ab1646bd9` + fusion de `7c9cd2c3adb3ae72f27c26d524bbb959fc3d2edc`. Dernier code : `0a4410d9f0b5895e1d377bd297ed636931954038`.
**EN PAUSE depuis le 2027-01-02 (demande de Benjamin) : lot inachevé, reprise sur le mot « reprise » du chef.**
- Le blocage est levé (le chef a autorisé `rhythm/RvmLiveMute.kt`) et corrigé : rouge `78b0da1987`, vert `99d3b6c015`, preuve commitée. La page Live suit maintenant la tranche de la piste audio gelée. Elle n'a pas de témoin « solo » : une piste en solo s'y voit aux autres colonnes, montrées coupées, comme pour une piste non gelée.
- Vérifié sur cette correction : `RepMuetGelTest` (18), `C18t41LiveSoloTest`, `Tour3Zone1Test`, `Tour5AppProof4Test` : 31 tests, 0 rouge. Ensuite, `liveCutElsewhereBody` a été remise en forme sans changer la logique : ce code commité n'a PAS été rejoué (essai des voisins arrêté en route, sans résultat).
- **Prochaine étape exacte** : rejouer `*RepMuet*`, `*Freeze*`, `*Gel*`, `*Live*`, `*ArchitectureRulesTest`, `*Tour3Zone1Test` ; puis garde-transverse, self-test du banc, capture de la page Live (piste gelée coupée, puis en solo) ; mettre ce rapport à jour (tout ce qui suit date d'avant cette correction, « Ce qui bloque » compris ; ajouter `RvmLiveMute.kt` à « fichiers: » et la paire rouge/vert) ; pré-vol avant relecture ; relecture neuve en dernier commit ; pré-vol ; « fini » au chef.
État : 4 défauts ; 3 tentés ; 1 « déjà fait » pour ce qui s'affiche, partiel pour deux endroits hors de la fiche. Aucun texte neuf : `c18t_19.json` reste vide.

tests: RepMuetGelTest, RepMuetStarsTest, RepMuetBrowserStarTest, RepMuetPieceNamesTest
fichiers: app/src/main/java/com/pocketstudio/app/rhythm/RvmMixerPush.kt, app/src/main/java/com/pocketstudio/app/library/LibraryScreen.kt, app/src/main/java/com/pocketstudio/app/sounds/SoundBrowser.kt, app/src/main/java/com/pocketstudio/app/ui/AppRootPadLivePick.kt, app/src/main/java/com/pocketstudio/app/ui/AppRootLibrary.kt, app/src/main/java/com/pocketstudio/app/ui/AppRootWizard.kt

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| MUET-GEL | « Une piste gelée puis coupée reste muette quand je reprends la main dans le Live ou quand je lance une prise. » | partiel : tenté pour le son, la page Live ne le dit pas encore ; le défaut, lu seulement jusqu'ici, est prouvé. Le dégel et le solo d'une autre piste d'instrument étaient déjà justes (verts d'emblée dans `RepMuetGelTest`) |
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
chemin: choix d'un son du Pad Live, un « Kick » différent sur deux pads | test: RepMuetStarsTest#withANamesakeOnEachOfTwoPadsEachChecksItsOwn
chemin: bibliothèque, Pad Live et atelier, le nom d'un bout | test: RepMuetPieceNamesTest#aPieceHasOneNameInTheLibraryThePadLiveAndTheWorkshop

## Rouge puis vert
- `adc458d3c6` rouge: RepMuetGelTest#aFrozenTrackCutInTheMixStaysSilentWhenILaunchAPad une piste gelée puis coupée reste muette dans le Live et pendant une prise
- `fd258c0c50` vert: RepMuetGelTest#aFrozenTrackCutInTheMixStaysSilentWhenILaunchAPad une piste gelée puis coupée reste muette dans le Live et pendant une prise
- `786a8f8b3b` rouge: RepMuetStarsTest#aStarTakenOffInThePadLiveChooserIsSaidAndCanBeGivenBack un favori ôté est dit et se rend, dans le Pad Live, l'assistant et le navigateur de sons
- `c60156d3b0` rouge: RepMuetStarsTest#ofTwoSoundsOfOneNameOnlyTheOneOnThePadIsChecked deux sons du même nom, seul celui du pad est coché
- `343af77524` vert: RepMuetStarsTest#aStarTakenOffInThePadLiveChooserIsSaidAndCanBeGivenBack un favori ôté est dit et se rend, dans le Pad Live, l'assistant et le navigateur de sons
- `021af667f2` vert: RepMuetStarsTest#ofTwoSoundsOfOneNameOnlyTheOneOnThePadIsChecked deux sons du même nom, seul celui du pad est coché
- `724950075b` rouge: of two namesakes on two pads, each pad checks its own (S-76-4, RepMuetStarsTest#withANamesakeOnEachOfTwoPadsEachChecksItsOwn)
- `3e98e19f71` vert: of two namesakes on two pads, each pad checks its own (S-76-4, RepMuetStarsTest#withANamesakeOnEachOfTwoPadsEachChecksItsOwn)

Les preuves (XML du rouge) sont dans `rouges-constates/<sha du vert>/`. Le commit `6681590f88` corrige, avant les deux verts, la fin du test des homonymes (il pose maintenant les deux sons l'un après l'autre) ; les rouges ont été rejoués sur lui.

## Ce qui a été changé
- MUET-GEL : `RvmMixerPush.kt`. Le réglage d'un instrument gelé part au moteur avec la coupure et le solo de sa piste audio ; il est renvoyé quand l'un des deux change. Autre façon, plus simple mais hors de la fiche : faire envoyer aussi la tranche de l'instrument par `RvmMixerStrip.kt` l. 28-29.
- V1-168 : le message de la bibliothèque est sorti de son écran et partagé (`StarUndo`, `rememberStarUndo`, `UnstarredNotice`, dans `LibraryScreen.kt`) ; un seul composant. Il flotte en bas de la page et ne déplace rien ; dans l'assistant, au-dessus de « Retour » et « Suivant ».
- S-76-4 : la règle `lastUsed` de la bibliothèque, partagée elle aussi. Un son à moi n'est coché que par son propre nom exact. Trouvé par la relecture : avec un homonyme sur chacun de deux pads, cette règle cochait le mauvais. Le téléphone retient maintenant quel son a donné le fichier de chaque pad (`PadSoundOrigins`, 500 au plus) ; la règle du nom ne sert plus que pour un pad dont on ne sait rien (projet plus ancien, autre téléphone, son venu d'ailleurs).
- NOM-BOUT : rien. Les noms d'`AppRootLibrary.kt` l. 132 et d'`AppRootPadLivePick.kt` sont ceux qui s'**enregistrent** : ils restent en français, pour être redits dans toute langue (le test le vérifie en arabe puis en allemand). Y mettre `shownPiece` les figerait dans la langue du jour. `tr("Bout")` y est un dernier recours jamais atteint : un bout sans nom reprend son nom automatique (`CutShelf.kt` l. 253-258).

## Points laissés, avec la ligne voulue
1. **NOM-BOUT, non pris** : une fois posé, le son d'un bout garde à l'écran son nom français. `project-model/src/main/kotlin/com/pocketstudio/model/DefaultNames.kt` l. 347-356 (`shownSample`) ne traduit que « Voix » ; voulu, avant `if (first in STEMS …)` : `shownPiece(name).let { if (it != name) return it }`.
2. **NOM-BOUT, non pris** : `remix/WorkshopDrag.kt` l. 188, `p.name.ifBlank { tr("Bout") }` ; voulu `DefaultNames.shownPiece(p.name).ifBlank { tr("Bout") }`.

## Ce qui bloque
**GRAVE, effet neuf de ce lot, trouvé par la relecture, lu dans le code et pas joué.** Le son d'un instrument gelé suit maintenant sa piste audio, mais la page Live lit encore l'ancienne tranche : `rhythm/RvmLiveMute.kt` l. 21-35 (`liveCutElsewhereBody`, `silencedBySolo`) et l. 47-67 (`soundBackFromMix`).
- Piste gelée coupée dans Mix : l'instrument se tait, sa colonne ne le montre pas et toucher M ne rend pas le son.
- Piste gelée en solo : l'instrument joue, sa colonne est montrée coupée.
- Instrument coupé avant le gel, son rendu ensuite sur la piste gelée : il joue, sa colonne est montrée coupée.

Voulu, non essayé, avec un test rouge d'abord : autoriser `rhythm/RvmLiveMute.kt`, et pour la tranche d'un instrument gelé
- l. 23 : `val own = frozenSwitches(p)[ch] ?: Switches(c.mute, c.solo)`, puis `own.mute` et `own.solo` à la place de ceux de la tranche, ici et dans `silencedBySolo` ;
- `toggleLiveMuteBody` l. 44 : la même coupure, au lieu de celle de la tranche (sinon un bref « pas muet » part au moteur) ;
- `soundBackFromMix` : rendre le son sur la tranche de la piste audio gelée (`AudioTrack.mixerChannel(Freeze.audioOf(p, id)!!.id)`).
`frozenSwitches` et `Switches` sont déjà `internal` dans `RvmMixerPush.kt`.

## Autres remarques de la relecture, non corrigées
- Mineur : « Annuler » flotte 8 s sur le bas du choix du Pad Live et peut couvrir ses deux derniers boutons ; même comportement que la bibliothèque, comme demandé.
- Doute, non tranché : `rhythm/StemExports.kt` l. 168, l'export piste par piste d'une boucle juge « coupée » sur la tranche de l'instrument seul.

## Vérifications de fin
Sur le dernier code, ou sur le même à un nom de fonction près :
- Voisins du Live, du gel, du mixeur, de la bibliothèque, de l'assistant et du navigateur, classes neuves, `CaptureMatrix*`, `ArchitectureRulesTest` : 719 tests, 1 rouge, causé par ce lot (`ArchitectureRulesTest#oneSoundBrowser`, un nom de fonction), corrigé ; puis 37 tests rejoués après ce renommage, 0 rouge.

Sur le code d'avant la correction des deux pads (`021af667f233e8f58cfef5c40b6879f5dfc315df`), **à rejouer** une fois le blocage levé :
- `scripts/bench/garde-transverse.sh` : VERT, 48 classes, 757 tests.
- `scripts/bench/selftest.sh` : vert, 401 verts, 0 rouge, 168 sautés.
- Captures des trois écrans touchés, regardées en entier (non commitées) : message lisible, au-dessus des boutons, rien ne bouge.

Pas fait : `:project-model:test` (ni modèle ni catalogue touché), siège de testeur IA, écoute réelle, téléphone. Le muet et le solo sont prouvés sur le moteur simulé seulement.

## Ce qui n'est pas vert
1. Le grave de « Ce qui bloque ».
2. La relecture (lue sur `ca01b68c9c`) : 0 bloquant, 2 graves ; un corrigé depuis, un ouvert. Son fichier n'est pas commité : il en faut une neuve sur le code final.
3. Pré-vol avant relecture (`rep muet-favoris`) : RECALÉ, 3 points (décisions d'autres lots, siège du tuto, fichiers hors liste). Les fichiers nommés viennent de la base et de la fusion demandée, absentes de l'intégration `ccr-80af1a1b-mn0wec` ; aucun n'est de ce lot.

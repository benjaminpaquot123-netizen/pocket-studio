# REP-PAGE-AUDIO : la page Audio en très grandes lettres (rapport)

Base : a3c3aae48c7ac169fa8ba37f0ca0b5eba1f528d9 (tête d'`eq/rep-restes-mix`). Branche : `eq/rep-page-audio`. Code testé : da1fa0e7134581cfae140deec97567202e30bd4f. La base contient le paquet 52 (78733ee77a). Tout est « tenté » (pas encore constaté par un testeur neuf). `engine/`, `project-model/` et les textes ne sont pas touchés.

tests: *RepPageAudioReachTest *RepPageAudioWaitingTest *RepPageAudioRemixHeadTest *RepEtage1cAudioBigTextTest *Cma89RecordStaysPutTest *C18t92SongTabNameTest *RythmeHeaderBigTextTest *RepEtage1bRetourOuvertureTest *RemixFindableTest *RemixBothWaysTest *SimpleModeAuditTest
fichiers: app/src/main/java/com/pocketstudio/app/ui/AppRootTabAudio.kt app/src/main/java/com/pocketstudio/app/ui/AppRootTabVoice.kt app/src/main/java/com/pocketstudio/app/ui/AppRootTracks.kt app/src/main/java/com/pocketstudio/app/ui/PartHeader.kt app/src/main/java/com/pocketstudio/app/audiotracks/AudioTracksScreen.kt app/src/test/java/com/pocketstudio/app/ui/RepPageAudioReachTest.kt app/src/test/java/com/pocketstudio/app/ui/RepPageAudioWaitingTest.kt app/src/test/java/com/pocketstudio/app/ui/RepPageAudioRemixHeadTest.kt scripts/bench/garde-classes.txt docs/lots/REP-PAGE-AUDIO.md docs/decisions/rep-page-audio.md

## Liste des chemins

chemin: Audio, interface 130 %, lettres 150 %, carte et « Enregistrer » | test: RepPageAudioReachTest#trackReachedWithTheInterfaceAt130AndTheTextAt150
chemin: Audio, interface 130 %, lettres 200 %, français | test: RepPageAudioReachTest#trackReachedWithTheInterfaceAt130AndTheTextAt200
chemin: Audio, interface 130 %, lettres 200 %, allemand | test: RepPageAudioReachTest#trackReachedWithTheInterfaceAt130AndTheTextAt200InGerman
chemin: Audio, interface 130 %, lettres 200 %, néerlandais | test: RepPageAudioReachTest#trackReachedWithTheInterfaceAt130AndTheTextAt200InDutch
chemin: Audio, message du moteur, lettres 200 %, français | test: RepPageAudioReachTest#recordReachedUnderTheMessageInFrench
chemin: Audio, message du moteur, lettres 200 %, allemand | test: RepPageAudioReachTest#recordReachedUnderTheMessageInGerman
chemin: Audio, message du moteur, lettres 200 %, néerlandais | test: RepPageAudioReachTest#recordReachedUnderTheMessageInDutch
chemin: Audio, message du moteur, interface 130 %, lettres 100 % | test: RepPageAudioReachTest#recordReachedUnderTheMessageWithTheInterfaceAt130
chemin: Audio, message du moteur, interface 130 %, lettres 150 % | test: RepPageAudioReachTest#recordReachedUnderTheMessageWithTheInterfaceAt130AndTheTextAt150
chemin: Audio, une autre partie attend, lettres 150 % | test: RepPageAudioWaitingTest#recordStaysAsAPartWaitsAt150
chemin: Audio, une autre partie attend, lettres 200 % | test: RepPageAudioWaitingTest#recordStaysAsAPartWaitsAt200
chemin: Audio, ▶ puis une autre partie, interface 130 % | test: RepPageAudioWaitingTest#recordStaysWithTheInterfaceAt130
chemin: Audio, ▶ puis une autre partie, interface et lettres 130 % | test: RepPageAudioWaitingTest#recordStaysWithBothAt130
chemin: Audio, une autre partie attend, interface 85 %, lettres 150 % | test: RepPageAudioWaitingTest#recordStaysWithASmallInterfaceAndTheTextAt150
chemin: Audio, page défilée, la phrase d'attente se lit | test: RepPageAudioWaitingTest#theNoteIsReadWhereverThePageIsScrolled
chemin: Remix, Mode simple, en-tête à 100 % | test: RepPageAudioRemixHeadTest#atTheUsualSizeTheTitleStaysBesideTheWayBack
chemin: Remix, Mode simple, en-tête à 130 % × 200 % | test: RepPageAudioRemixHeadTest#titleOnOneLineWithTheInterfaceAt130AndTheTextAt200

## Défauts

corrige: REP-PAGE-AUDIO-1 | gravité: grave | rejeu impossible : un siège du banc n'a pas de réglage « Taille de l'interface » (SeatOptions.kt), et le banc comme le dossier rejeux/ sont hors de la fiche ; preuve par RepPageAudioReachTest rouge puis vert
corrige: REP-PAGE-AUDIO-3 | gravité: moyen
en partie: REP-PAGE-AUDIO-2 | gravité: moyen

| Point | Phrase | État |
|---|---|---|
| 1 | Avec l'interface à 130 % et les lettres à 150 ou 200 %, je peux atteindre la carte de ma piste et « Enregistrer », et appuyer dessus. | tenté : rouge avant, vert après (message du moteur refermé) |
| 2 | Même avec ce message, j'atteins « Enregistrer », dans toutes les langues. | **en partie** : vert en français (déjà vert au départ), allemand et néerlandais à 200 %, et, en Mode simple, avec l'interface à 130 % jusqu'à 150 % de lettres (français, plus allemand et néerlandais à 100 %). **Reste rouge, message ouvert, interface 130 % : lettres 200 % en Mode simple ; lettres 150 et 200 % en Mode complet** |
| 3 | Quand je choisis une autre partie pendant la lecture, « Enregistrer » reste sous mon doigt, et je lis quand même que la partie arrive à la prochaine mesure. | tenté : rouge avant, vert après |

- Cause des points 1 et 2 : le retour, le titre et « Partie : … » restaient au-dessus de la liste et prenaient toute la hauteur.
- Correction : en très grand (lettres × interface au-dessus de 131 %, ou lettres du téléphone seules au-dessus de 130 %, ou interface à 130 %), ils défilent avec la page. Rien n'est caché. Raisons : `docs/decisions/rep-page-audio.md`.
- Trouvé par la relecture et réparé (`da1fa0e713`) : interface 85 %, lettres 150 % : « Enregistrer » descendait encore de 24 dp quand une autre partie attend.
- Trouvé en route et réparé : avec l'interface à 130 % et les lettres à 100 %, le message du moteur ne laissait déjà rien à la liste (0 dp).

## Mesuré (360 × 780 dp, hauteur de la liste en dp ; « avant » : 10e2372b08, avant la correction des points 1 et 2)

| Interface × lettres | Sans message, avant | après | Avec message, avant | après |
|---|---|---|---|---|
| 100 × 100 | 376 | 376 | 256 | 256 |
| 100 × 130 | 326 | 326 | 192 | 192 |
| 100 × 150 | 433 | 481 | 259 | 307 |
| 100 × 200 français | 366 | 450 | 168 | 252 |
| 100 × 200 allemand | 240 | 450 | 4 | 214 |
| 100 × 200 néerlandais | 156 | 450 | 0 | 252 |
| 130 × 100 | 168 | 363 | 0 | 181 |
| 130 × 130 | 269 | 348 | 60 | 139 |
| 130 × 150 | 42 | 312 | 0 | 85 |
| 130 × 200 (les trois langues) | 0 | 253 | 0 | **0** |

« Après » compte aussi l'en-tête, qui est maintenant dans la liste et défile.

## Remix (Mode simple), même en-tête

Écran entier comparé avant et après, au pixel : identique à l'interface 100 % (lettres 100, 130, 150, 200 %) et à 130 % (lettres 100, 130, 150 %). Seul 130 % × 200 % change : « Remix » se lisait en trois morceaux, il est maintenant entier sous « ← Mon morceau ».

## Joué

- Rouges puis verts, avec leur preuve dans `docs/audits/ultra/rouges-constates/` : `10e2372b08` (3 rouges sur 5), `f67513a8ef` (6 rouges sur 7, et 1 sur 4 pour l'en-tête du Remix), `52fa2cbc95` (3 rouges sur 13), `da1fa0e713` (1 rouge sur 9).
- Tests du lot : 13 + 9 + 4, tous verts.
- Les cinq classes de la fiche, les anciens tests du Remix (RemixFindableTest, RemixBothWaysTest, SimpleModeAuditTest) et ceux des écrans touchés, captures et carte de navigation comprises : 129 classes, 5900 tests, 0 rouge, dont 4695 qui se sautent d'eux-mêmes (variantes de langue, d'appareil et sièges) ; 1205 joués. Joués sur `52fa2cbc95` ; `da1fa0e713` ne change ensuite que les lettres au-dessus de 130 % avec une interface sous 100 %. Aucun ancien test changé.
- Rejoués sur le code final `da1fa0e713` : les tests du lot, les cinq classes de la fiche et les anciens tests du Remix, 0 rouge ; et les deux lignes suivantes.
- `scripts/bench/garde-transverse.sh` : vert, 48 classes, 757 tests.
- `scripts/bench/selftest.sh` : vert : 401 verts, 0 rouge, 0 en quarantaine, 168 sautés (sauts connus).
- Écrans entiers regardés à 100, 130, 150 et 200 % de lettres, interface 85, 100 et 130 %, avec et sans message (Mode simple).

## Ce qui n'est pas vert

- **Point 2, moyen, en partie** : interface 130 %, lettres 200 %, message du moteur ouvert : la carte du message prend toute la page, la liste reste à 0 dp. « Compris » referme le message, et « Enregistrer » s'atteint alors. Pas réparable dans les fichiers de la fiche : c'est la hauteur de la carte. Fichier et ligne voulus : `app/src/main/java/com/pocketstudio/app/ui/AppRootNotices.kt`, dans `NoticeDialog` (vers la ligne 287), remplacer `.heightIn(max = 160.dp)` par `.heightIn(max = if (androidx.compose.ui.platform.LocalDensity.current.fontScale * com.pocketstudio.ui.LocalUiScale.current > 2.5f) 48.dp else 160.dp)`. Essayé ici puis annulé, jamais commité : « Enregistrer » s'atteint alors en français, allemand et néerlandais (64 dp ne suffit pas). Prix : la phrase se lit alors en la faisant défiler, une ligne à la fois ; et cette carte sert à tous les messages de l'appli.
- Interface 130 %, lettres 100 ou 130 % : la place gardée pour la phrase de lecture laisse un vide au-dessus de la première carte ; à 130 × 130, « Enregistrer » demande de défiler, comme avant ce lot.
- **Mode complet, téléphone droit, interface 130 %** (vu par le relecteur, pas couvert par les tests du lot, qui jouent le Mode simple) : message ouvert, 2 px d'« Enregistrer » à 130 % de lettres et 0 à 150 %. Message fermé, 200 % : il s'atteint et l'appui est pris (120 px vus sur 139) ; mais quand « Sauvegardé » s'affiche en haut, il ne reste qu'environ 15 dp de page, et la phrase d'attente les remplit sans être lisible. La base montrait 0 px dans ces cas. La place est prise par les barres du haut, hors de la fiche.
- **Point 3 en Mode complet, interface 100 %** (mesuré par le relecteur) : quand une autre partie attend, « Enregistrer » descend encore de 23 px à 150 % de lettres et de 49 px à 200 % ; la base le poussait de 135 et 189 px. Le reste vient de « Sauvegardé », qui agrandit la barre du haut, hors de la fiche. Le bouton reste entier.
- Couché : « Enregistrer » bouge encore quand une autre partie attend, même à 100 % (464 → 556 px), comme avant ce lot ; à 200 % il sort de l'écran, comme avant aussi.
- Lettres 200 %, partie nommée « Crash » : l'explication du nom, quand la partie arrive, pousse « Enregistrer » de 140 dp, comme avant ce lot (`AppRootTracks.kt:93`).
- La phrase d'attente couvre le haut de la page pendant moins d'une mesure (voulu : elle ne pousse rien). Attente mise en scène dans les tests, pas jouée avec le vrai moteur.
- « Dans toutes les langues » : prouvé en français, allemand et néerlandais seulement.
- Hérités, non touchés : `ArchitectureRulesTest#oneSoundBrowser`, `I18nCatalogTest#noTranslationIsLeftUnused`.
- Aucune CI lancée, aucun vrai téléphone, aucun testeur neuf.

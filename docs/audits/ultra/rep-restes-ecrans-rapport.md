# REP-RESTES-ECRANS : trois restes, Découper, « + », message du moteur (rapport)

Base : 6a07889175a6cfcee5f639033a6373d80c5423a6 (`eq/rep-filtre`), plus c943e4e56713bdbf69a083fbfeef4f74ef4463d9 (`eq/rep-page-audio`), puis ab2dff43c9f3461195b3ce03edb39ab523b3e68d (`eq/t18-14`, paquet 54 ; fusionné en cours de lot à la demande du chef). Branche : `eq/rep-restes-ecrans`. Code testé : 4d9dfc4c361bbfdfbd1238caedf8ccceef7345bb. Tout est « tenté » (pas encore constaté par un testeur neuf). Moteur, `project-model/`, tuto et textes : pas touchés par ce lot.

tests: *RepRestesEcransCutChipTest *RepRestesEcransNoticeTest *RepRestesEcransNoticeBarsTest *SimuConsignesTest *L31PlusTilesSeenTest *RepPageAudioReachTest *RepPageAudioWaitingTest *RepPageAudioRemixHeadTest *C18t92SongTabNameTest *RepEtage1cAudioBigTextTest *Cma89RecordStaysPutTest *C18t43NoticeTest *NoticeThumbTest *RemixNoticeOverBarsTest *Tour11RemixNoticeTest *T1811BarsTest *T1811CutTest
fichiers: app/src/main/java/com/pocketstudio/app/remix/CutScreen.kt app/src/main/java/com/pocketstudio/app/ui/AppRootNotices.kt app/src/main/java/com/pocketstudio/app/ui/AppRootTopBar.kt app/src/test/java/com/pocketstudio/app/remix/RepRestesEcransCutChipTest.kt app/src/test/java/com/pocketstudio/app/ui/RepRestesEcransNoticeTest.kt app/src/test/java/com/pocketstudio/app/ui/RepRestesEcransNoticeBarsTest.kt scripts/bench/garde-classes.txt

## Liste des chemins

chemin: Découper, le message se lit en entier | test: RepRestesEcransCutChipTest#theShelvedMessageIsReadWhole
chemin: Découper, petit écran, message court | test: RepRestesEcransCutChipTest#saidOnTheSmallScreen
chemin: Découper, téléphone large, message court | test: RepRestesEcransCutChipTest#saidOnTheWidePhone
chemin: Découper, lettres 150 %, message court | test: RepRestesEcransCutChipTest#saidAt150
chemin: Découper, petit écran, « … rangés dans l'atelier » | test: RepRestesEcransCutChipTest#shelvedOnTheSmallScreen
chemin: Découper, téléphone large, « … rangés dans l'atelier » | test: RepRestesEcransCutChipTest#shelvedOnTheWidePhone
chemin: Découper, téléphone, « … rangés dans l'atelier » | test: RepRestesEcransCutChipTest#shelvedOnThePhone
chemin: Découper, lettres 130 % | test: RepRestesEcransCutChipTest#shelvedAt130
chemin: Découper, lettres 150 % | test: RepRestesEcransCutChipTest#shelvedAt150
chemin: Audio, message du moteur, interface 130 %, Mode simple, lettres 200 %, français | test: RepRestesEcransNoticeTest#simpleAt200InFrench
chemin: Audio, message du moteur, interface 130 %, Mode simple, lettres 200 %, allemand | test: RepRestesEcransNoticeTest#simpleAt200InGerman
chemin: Audio, message du moteur, interface 130 %, Mode simple, lettres 200 %, néerlandais | test: RepRestesEcransNoticeTest#simpleAt200InDutch
chemin: Audio, message du moteur, interface 130 %, Mode complet, lettres 130 %, français | test: RepRestesEcransNoticeTest#fullAt130InFrench
chemin: Audio, message du moteur, interface 130 %, Mode complet, lettres 150 %, français | test: RepRestesEcransNoticeTest#fullAt150InFrench
chemin: Audio, message du moteur, interface 130 %, Mode complet, lettres 150 %, allemand | test: RepRestesEcransNoticeTest#fullAt150InGerman
chemin: Audio, message du moteur, interface 130 %, Mode complet, lettres 150 %, néerlandais | test: RepRestesEcransNoticeTest#fullAt150InDutch
chemin: Audio, message du moteur, interface 130 %, Mode complet, lettres 200 %, français | test: RepRestesEcransNoticeTest#fullAt200InFrench
chemin: Audio, message du moteur, interface 130 %, Mode complet, lettres 200 %, allemand | test: RepRestesEcransNoticeTest#fullAt200InGerman
chemin: Audio, message du moteur, interface 130 %, Mode complet, lettres 200 %, néerlandais | test: RepRestesEcransNoticeTest#fullAt200InDutch
chemin: Message du moteur, 100 %, Mode simple, la carte reste au pouce | test: RepRestesEcransNoticeTest#atTheUsualSizeInSimpleTheCardStaysAtTheThumb
chemin: Message du moteur, 100 %, Mode complet, la carte reste au pouce | test: RepRestesEcransNoticeTest#atTheUsualSizeInFullTheCardStaysAtTheThumb
chemin: Audio, message du moteur, interface 100 %, Mode simple, lettres 200 % | test: RepRestesEcransNoticeTest#simpleAt200WithTheUsualInterface
chemin: Audio, message du moteur, interface 100 %, Mode complet, lettres 200 % | test: RepRestesEcransNoticeTest#fullAt200WithTheUsualInterface
chemin: « Sauvegarde impossible » avec le message, lettres 130 % | test: RepRestesEcransNoticeBarsTest#aFailedSaveStaysReadAt130
chemin: « Tempo calé · Annuler » avec le message, lettres 130 % | test: RepRestesEcransNoticeBarsTest#theTemposUndoStaysTouchableAt130
chemin: « Sauvegarde impossible » avec le message, lettres 150 % | test: RepRestesEcransNoticeBarsTest#aFailedSaveStaysReadAt150
chemin: « Tempo calé · Annuler » avec le message, lettres 150 % | test: RepRestesEcransNoticeBarsTest#theTemposUndoStaysTouchableAt150
chemin: « Sauvegarde impossible » avec le message, lettres 200 % | test: RepRestesEcransNoticeBarsTest#aFailedSaveStaysReadAt200
chemin: « Tempo calé · Annuler » avec le message, lettres 200 % | test: RepRestesEcransNoticeBarsTest#theTemposUndoStaysTouchableAt200
chemin: Ligne de plantage avec le message, lettres 150 % | test: RepRestesEcransNoticeBarsTest#theCrashLineStaysTouchableAt150
chemin: Prise de notes en cours, « Arrêter », avec le message, lettres 200 % | test: RepRestesEcransNoticeBarsTest#theRunningTakesStopStaysTouchableAt200
chemin: Prise de notes finie, « Garder / Refaire », avec le message, lettres 200 % | test: RepRestesEcransNoticeBarsTest#theTakesChoiceStaysTouchableAt200
chemin: « Rien n'a été joué » avec le message, lettres 200 % | test: RepRestesEcransNoticeBarsTest#theEmptyTakeStaysReadAt200
chemin: Découper, Mode simple, message du moteur en très grandes lettres | test: RepRestesEcransNoticeBarsTest#overTheCutTheMessageKeepsItsCard
chemin: Découper, Mode complet, message du moteur en très grandes lettres | test: RepRestesEcransNoticeBarsTest#overTheCutTheMessageKeepsItsCardInTheCompleteMode
chemin: Audio, « Compris » rend la bande de lecture | test: RepRestesEcransNoticeBarsTest#theFoldedStripComesBackWithCompris
chemin: Audio, une ligne entière du message se lit, lettres 130 % | test: RepRestesEcransNoticeBarsTest#aWholeLineIsReadAt130
chemin: Audio, une ligne entière du message se lit, lettres 150 % | test: RepRestesEcransNoticeBarsTest#aWholeLineIsReadAt150

## Défauts

corrige: REP-RESTES-ECRANS-1 | gravité: moyen
corrige: REP-RESTES-ECRANS-3 | gravité: moyen

| Point | Phrase | État |
|---|---|---|
| 1 | Même pendant ce message, je vois « ↓ N autres » et je peux appuyer dessus. | tenté : rouge avant, vert après |
| 2 | En hindi, petit téléphone, lettres à 200 %, tuto ouvert, je vois les tuiles du « + ». | **bloqué** : fichiers interdits, voir plus bas ; le test reste rouge |
| 3 | Même avec ce message, j'atteins « Enregistrer ». | tenté : rouge avant, vert après, en français, allemand et néerlandais (Mode simple 200 % ; Mode complet 150 et 200 %, 130 % en français) |

- **1, cause** : le message de Découper se posait en bas des vagues de couleur, exactement sur la pastille. Il se range maintenant à côté d'elle, ou au-dessus ou au-dessous. La consigne du test « Voix 1 / Voix 2 » n'est pas en cause : les trois tests cma11 passent au vert sans qu'on y touche.
- **3, cause** : la carte du message prenait en bas toute la hauteur qui restait à la page. En très grandes lettres (au-dessus de 160 %, lettres × interface), il se pose sur la bande de lecture, sur une ligne. En Mode complet au-dessus de 220 %, cette bande se replie en plus, page Audio seulement. Deux relectures ont trouvé que ma première version couvrait d'autres lignes de la barre (plantage, sauvegarde ratée, tempo, prise de notes) et visait une barre absente dans Découper : réparé, rouge puis vert (9d789d8e3e, 99ee52131e). Raisons et coûts : `docs/decisions/rep-restes-ecrans.md`.

## Point 2 : bloqué, le détail

Mesuré à aa65d9399 (avant T18-11, test vert) et sur ce lot, écran 540 × 1170 px, densité 1,5 : la page du « + » a 42 px de haut (204 à 246), le panneau du tuto en prend 619 (246 à 865). **La page était déjà illisible avant T18-11** : aucune tuile n'était visible. Le test était vert parce qu'il voyait le cadre vide `plus_tiles_list`. T18-11 a ajouté la ligne de pastilles (environ 84 px), et ce cadre est tombé à 0. Une vraie tuile demande environ 370 px ; cacher la bande de lecture n'en rendrait que 120. Je n'ai donc pas verdi le test par cosmétique.
La vraie réparation est dans deux fichiers hors de ma liste :
- `ui/AppRootTutoLine.kt`, vers la l. 107 (appel de `TutoPanel`) : replier le panneau tant que la page du « + » est ouverte et que la place manque ;
- `ui/AppSpaces.kt`, `PlusSpace`, vers la l. 561 (`ScrollHintBox(hint, Modifier.fillMaxSize(), bottom = 4.dp)`) : pas de ligne de pastilles quand la page est très courte.
Et le test devrait demander une vraie tuile, pas le cadre.

## Joué

Sur 4d9dfc4c361bbfdfbd1238caedf8ccceef7345bb (tête fusionnée, dernier code), sauf mention :

- les tests de ce lot, ceux de la fiche et les anciens tests des écrans touchés (Découper, barre du haut, messages) : 56 classes, 353 tests, **1 rouge** (`L31PlusTilesSeenTest#hindiSmallPhoneAt200WithTheTuto`, point 2), 5 sautés (les sièges `drive`) ;
- `SimuConsignesTest` : vert, ses trois rouges cma11 compris ;
- `scripts/bench/garde-transverse.sh` : verte, 48 classes, 757 tests ;
- `scripts/bench/selftest.sh` : lancé sur le commit de ce rapport ; son résultat est dans la relecture ;
- état de départ (209196e91, avant tout changement) : 4 rouges sur 65, les trois cma11 et l'hindi ;
- preuves des rouges : `docs/audits/ultra/rouges-constates/`, un dossier par vert ;
- captures regardées en entier, pas commitées : page Audio avec le message à 100, 130, 150 et 200 %, dans les trois langues et les deux modes, et avec une prise de notes ; avec tempo, plantage, sauvegarde ratée, et Découper sous le message du moteur, sur 9d789d8e3 ; Découper et sa pastille à 100, 130 et 150 %, sur bbcaba599.

## Ce qui n'est pas vert

- `L31PlusTilesSeenTest#hindiSmallPhoneAt200WithTheTuto` : rouge, point 2.
- **Mode complet, interface 130 %, lettres 200 %, message FERMÉ : « Enregistrer » ne s'atteint pas**, comme avant ce lot. La bande de lecture revient et il ne reste à la liste que 0 px (français, allemand) ou une trentaine (néerlandais) : les barres prennent tout l'écran. Vraie réparation : la barre des pistes (`ui/AppSpaces.kt`, vers la l. 148) et `ui/AppRootTabAudio.kt`, hors de ma liste. Le point 3 ne parle que du message ouvert.
- Tant qu'une autre ligne est sous la barre (tempo calé, 12 s ; plantage ; sauvegarde ratée ; prise de notes), la bande ne se replie pas : dans les plus grandes lettres du Mode complet, message ouvert, « Enregistrer » reste alors hors d'atteinte. Fermer la ligne ou le message.
- Découper, message affiché : si on touche la pastille, elle s'en va et le message reprend sa place habituelle, il bouge donc une fois. Mineur, laissé.
- Paysage, tablette et écriture de droite à gauche : pas testés avec le message.
- Même taille, message ouvert : il couvre les pastilles des pistes ; il faut « Compris » pour changer de piste.
- Un message qui propose un geste (« rallonger », « reprendre un favori ») garde sa carte en bas : il peut encore réduire la page en très grandes lettres. Pas mesuré.
- Reste « Sauvegardé », non réparé, mineur : en Mode complet, il agrandit la barre du haut et fait descendre « Enregistrer » de 23 px (150 %) et 49 px (200 %) (chiffres de REP-PAGE-AUDIO, non remesurés). Ce n'est pas petit : Tour 10 F107 veut le mot lisible sous le nom, et lui réserver sa place prendrait cette hauteur à la page tout le temps (`ui/TopBar.kt`, `top_project_line`).
- Reste non réparé, mineur : à 130 % d'interface, la phrase d'attente ne se lit pas quand « Sauvegardé » s'affiche. Non rejoué.
- À lettres 200 %, Découper n'affiche pas de pastille « ↓ N autres » (mesuré) : le point 1 n'y est pas testé.
- « Enregistrer » prouvé en français, allemand et néerlandais seulement.
- Aucune CI lancée, aucun vrai téléphone, aucun testeur neuf.
- Vu sur les captures, déjà là avant ce lot et hors de ma liste (`record/RecordBar.kt`, vers la l. 693) : en lettres 200 % × 130 %, « Garder » et « Refaire » se coupent au milieu du mot, « Remettre en rythme » finit en « … ».

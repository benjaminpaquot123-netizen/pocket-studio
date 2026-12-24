# Tour 18 : le tri des gênes

Consigne de Benjamin (2026-12-24) : « Classe les fautes par importance et corrige les grosse et les moyennes ». Les grosses ne sont pas dans ce tri : V1-001 à V1-003 sont tentées (REP-V1-GRAVES, 2a62c4572), V2-001 à V2-003 sont chez N12, les trois graves Acid house et V1-256 chez N11 ; voici les moyennes. Les petites sont dans `DETAILS.md`, sans fiche.
Sources : `RAPPORT-VAGUE-1.md` (24ba57d03, 119 gênes) et `RAPPORT-VAGUE-2.md` (a8d797298, 154 gênes). Tri par lecture du code : aucun test d’appli lancé. « Tenté » veut dire : le code du lot fini répond à la phrase ; un testeur neuf doit encore le constater.

## Les comptes

| Quoi | Nombre |
|---|---|
| Gênes des deux rapports (119 + 154) | 273 |
| Détails de la vague 1 revus comme gênes par la vague 2 (V1-133, 145, 168, 171, 176, 188, 191, 199, 233, 242, 246, 256, 259) | 13 |
| **Total trié** | **286** |
| En fiche T18 (dont 28 à rejouer d’abord) | 148 |
| Déjà dans une fiche C18T à venir | 33 |
| Déjà tenté par un lot fini | 85 |
| Doublons, fondus dans une autre ligne | 5 |
| Déjà confié au lot N11 | 1 |
| À part, avec ma recommandation | 14 |
| Détails, dans `DETAILS.md` | 415 |

« 26 vues dans les deux » (fiche du chef) : ce sont 26 défauts vus dans les paquets 2 et 3 de la vague 2, déjà fondus dans son rapport ; ce ne sont pas des doublons entre les deux vagues. Entre les vagues, les défauts revus sont dans la section 6 « connus » du rapport de la vague 2 ; il restait les 5 doublons ci-dessous.

## Les fiches, par importance pour l’utilisateur

| Rang | Fiche | Sujet | Gênes | Pourquoi ce rang |
|---|---|---|---|---|
| 1 | T18-01 | Rien ne se perd | 7 | prise, note ou ligne perdue |
| 2 | T18-04 | Annuler, prises et pistes audio | 9 | « Annuler » qui ne dit pas tout, prises de voix |
| 3 | T18-11 | Barres, et « Annuler » pendant la découpe | 9 | « Annuler » sans effet dans la découpe (V2-020), barres présentes partout |
| 4 | T18-02 | Assistant | 6 | choix de l’assistant perdus sur ✕, pack effacé sans question |
| 5 | T18-07 | Live | 9 | prises et arrêt dans le Live |
| 6 | T18-09 | Morceau, ligne du temps et lecture | 10 | morceau vide, copie qui écarte des parties |
| 7 | T18-08 | Morceau, les parties | 11 | les parties : copie, longueur, énergie |
| 8 | T18-14 | Tuto | 10 | tuto illisible en paysage |
| 9 | T18-03 | Découpe | 6 | découpe en grands caractères |
| 10 | T18-12 | Synthé 303 et batterie | 11 | grilles qui bougent sous le doigt |
| 11 | T18-06 | Partage, courbes et volumes | 9 | partage et courbes |
| 12 | T18-13 | Pad Live et effets du Live | 8 | pads : tempo et réglages changés |
| 13 | T18-15 | Page Remix et atelier | 8 | messages du Remix hors de vue |
| 14 | T18-18 | Clavier | 6 | clavier et notes |
| 15 | T18-17 | Bibliothèque et liste des morceaux | 9 | choix d’un son |
| 16 | T18-10 | Grille des notes | 6 | grille des notes |
| 17 | T18-16 | Guide | 6 | Guide |
| 18 | T18-05 | Mix, les écrans | 8 | Mix : lecture et textes |

## L’ordre d’ouverture

Une fiche attend celles qui touchent les mêmes fichiers (relais). Le détail des fichiers partagés est dans chaque fiche.

- **Tout de suite, côte à côte** : T18-01, T18-02, T18-05, T18-10.
- **Après C18T-49** : T18-03.
- **Relais d’`AppRoot.kt`** (après C18T-89) : T18-11 (et T18-03) → T18-14 (et N11) → T18-17 → T18-16 → T18-18.
- **Relais de `RhythmViewModel.kt`** (après C18T-91, en parallèle du premier) : T18-04 → T18-06 (et T18-05) → T18-07 → T18-08 → T18-09 → T18-12 (et T18-14).
- **Pour finir, les deux fichiers à la fois** : T18-13 (après T18-01, T18-12 et T18-18) → T18-15.

Si le découpage de `RhythmViewModel.kt` (`eq/c18t-rvm`) entre avant, revoir ses fichiers dans T18-04, 06, 07, 08, 09, 12, 13 et 15 : plusieurs pourront alors avancer côte à côte.

## À part : rien à ouvrir sans décision

| N° | Ce que le siège demande | Pourquoi à part | Recommandation |
|---|---|---|---|
| V1-007 | ▶ de Pad Live lance la première boucle de la page, pads éteints compris | DECISIONS.md:2212 (n12) « V1-007 contre C18-live-62 : ▶ garde son départ, seule l'aide est corrigée » ; PadLiveScreen.kt:297 (n8) le dit à l'écran | garder la décision, rien à réparer. Seul reste le constat du siège : il attendait les seuls pads allumés. |
| V1-011 | En gros texte, ↶ ↷ et Partager ne se voient plus dans la barre du bas | Doute écarté par test. relevé de lecture : test v1_011_theThumbBarKeepsItsButtons vert, les boutons restent entiers | clore ; reste une remarque de taille (« Morceaux » énorme à côté). |
| V1-042 | « Enregistrer la note » ne répond pas quand on touche son milieu, seulement tout en haut | Doute écarté par des tests. relevé de lecture : milieu et bas du bouton répondent ; RetoursUi.kt:308 onClick sur tout le Button | ne rien réparer. |
| V1-057 | Cadenas et effet du Live s'éteignent sans un mot en changeant de page | Contredit la décision. DECISIONS.md:282 : « Déverrouiller ou quitter la page relâche tout » ; RhythmViewModel.kt:5665 le fait | garder le relâchement, ajouter un mot. Voisin C18-live-27 (fiche 47). |
| V1-086 | « Extraire la voix » s'ouvre dans le morceau déjà ouvert | Décision contraire : docs/DECISIONS.md:853 (« avec un projet ouvert, le Remix s'ouvre directement »). NewProjectPage.kt:517-521 « The Remix opens on the project already open: no new project » | depuis la page « Nouveau morceau » seulement, créer un morceau « Remix » neuf comme en AppRoot.kt:1660, avec une ligne datée. |
| V2-025 | Le Retour mène à l’accueil et coupe la musique | Contredit deux décisions. docs/decisions/rep-t17-retour.md:3 (la barre du bas n’empile rien, sinon l’accueil) et docs/DECISIONS.md:907 (la musique s’arrête à l’accueil) | garder. |
| V2-061 | Toucher un bout de la ligne du temps l’éteint | Voulu et dit à l’écran. docs/DECISIONS.md:366 et 522, docs/decisions/rep-t17-annuler.md:1 (T17-38) | garder. |
| V2-075 | Le Guide se déplie seul et couvre mon morceau | DECISIONS.md:663 et 667 : ouverture voulue une fois par projet (« Ton morceau est prêt », « Te revoilà ») ; GuideOpensByItself AppRoot.kt:807-839 | garder, ne pas ouvrir de lot |
| V2-076 | Pas de moyen de n’afficher qu’une seule piste | « Ce qui joue » sait déjà montrer une seule piste. docs/DECISIONS.md:351 | garder, demande de confort. |
| V2-094 | Entrer dans Pad Live puis sortir laisse un morceau « Live » | Décision contraire : docs/decisions/c18t-07.md:3 et 6 (Pad Live a son seul morceau « Live », trouvé ou créé avant l'ouverture). AppRoot.kt:5051-5069 trouve ou crée « Live » | garder l'unique « Live » ; un seul morceau apparaît, jamais un par visite. |
| V2-109 | Mes projets : le retour mène à l'accueil, pas à mon morceau | Décision contraire : docs/decisions/tour-6-guidecoquille.md:3 et tour-6-coquille3.md:3 (« ← » de Mes projets mène toujours à « Que veux-tu faire ? »). AppRoot.kt:1506 | garder. |
| V2-110 | De retour sur Mix, la page est remontée tout en haut | Voulu dans le code et par un test ; aucune ligne de DECISIONS.md trouvée. AppRoot.kt:6376-6378 « starts the Mixeur again at the top each time » et 2126-2127 (rapport 0.22.1-5 : le Mix restait sur sa carte d'export) | garder ; V2-028 montrera l'export en cours. |
| V2-139 | La capture du rapport de bug ne montre pas la feuille ouverte à l'écran | Limite acceptée et écrite, défaut toujours là. BugReportSheet.kt:366 « sheets and menus above it are not in it » ; DECISIONS.md:554 « Limite : … pas une autre fiche ouverte par-dessus » | la garder, sauf capture par PixelCopy (piste nommée par la même décision). |
| V2-140 | Appli en hindi, le rapport de bug est tout en français | DECISIONS.md:555 « Le rapport est en français quelle que soit la langue de l'appli (il est lu par le développeur) » | garder ; le résumé « Ce qui sera envoyé » est déjà dans la langue de l'appli (bugSummary, BugReportSheet.kt:373). |

Deux seulement proposent un changement : V1-086, contraire à `docs/DECISIONS.md:853` (il faudrait une ligne datée du chef), et V1-057, un mot à ajouter, à joindre à C18T-47 si le chef le veut.

## À savoir pour le chef

- Chaque fiche écrit ses textes dans une zone neuve `t18_NN` : ajouter la ligne d’`I18n.AREAS` à l’entrée du paquet (`I18n.kt` est interdit aux lots).
- V1-071 est fait par le lot 75 (c8ef785a5) mais figure encore dans C18T-56, défaut 5 : à y retirer.
- V2-155 et V2-156 sont tentés sur N11, encore au travail au moment du tri : à confirmer à sa fin.
- « Tenté » avec une réserve : V1-118 (jamais prouvé de bout en bout), V1-017 (testé en 360 x 800 debout seulement), V1-176 (absent, couché, sous 440 dp), V1-039 (léger doute), V1-100 (la grille défile encore sur un très petit écran ou couché). À donner en priorité aux testeurs.
- Un texte remplacé laisse une clé de traduction inutile, que `I18nCatalogTest#noTranslationIsLeftUnused` refuse : chaque fiche permet de retirer cette seule clé de son ancienne zone. Deux lots côte à côte peuvent donc toucher le même fichier de textes, sur des lignes différentes.
- V1-066 contredit peut-être la règle T12-19 (la page défile d’abord) : T18-16 le rejoue avant tout, et s’arrête si la règle est en jeu.
- Les têtes des lots finis ne se contiennent pas toutes : N12 (8520ff278) n’a ni N8 (b9226922d) ni N11 (5501010f0). Une intégration qui les réunit simplifierait la base des quatre fiches ouvrables tout de suite.
- Connus revus par la vague 2, sans fiche C18T trouvée : T16-04 et T16-07 (tuto), T17-37 (dit déjà fait par eq/rep-accueil), T17-38 et T17-57 (eq/rep-t17-annuler : tests rouges seulement).

## Toutes les lignes (286)

« Lu sur » : la tête où le code a été lu. Pour une ligne en fiche T18, la preuve est dans la fiche.

### Vague 1 (132)

| N° | Défaut | Sort | Lu sur | Preuve |
|---|---|---|---|---|
| V1-004 | Le menu d’une carte ouvre et renomme une autre partie | tenté : c18t-45@71782fe1c + c18t-n7@3623dd23f | n12 | SessionScreen.kt:1138 : la fiche ouverte par la carte prend le nom de la partie de base (named) et « Renommer » renomme named ; ni named ni wholePartNames dans 308c62f |
| V1-005 | Gamme choisie : le verrou éteint se dit à côté | tenté : c18t-48@c86d50b64 | n12 | SynthScreen.kt:832-836 : puce « Verrouiller la gamme » et phrase « Verrou éteint… » ; même phrase dans PianoRoll.kt ; absent de 308c62f (lignes lues en n12) |
| V1-006 | Le message du favori laisse les touches libres | tenté : c18t-43@4856edaf0 | n12 | AppRoot.kt:254 mesure la carte (noticePx), 278-280 réserve sa hauteur au-dessus des barres : elle ne couvre plus la page ; absent de 308c62f (lignes lues en n12) |
| V1-007 | ▶ de Pad Live lance la première boucle de la page, pads éteints compris | à part | n8 |  |
| V1-008 | Dans un tuto tout neuf, le chapitre 15 est coché « Déjà fait ! » alors que rien n'a été fait | tenté : c18t-29@77ed28e58 | n11 | TutoPanel.kt:2463-2465 (n11) : un chapitre n'est coché que si le tuto est commencé ; test C18t29ListeTest#unTutoNeufNaAucunChapitreCoche ; absent de 308c62f |
| V1-009 | La bulle de la première boucle couvre les points à toucher et revient | tenté : c18t-38 (tête n12@8520ff278) | n12 | LiveScreen.kt:1393-1396, 1447, 1482-1492 (n12) : FirstLoopWord a sa propre ligne au-dessus de la grille, ✕ appelle FirstLoop.close(context) qui le retient ; absent de la base |
| V1-010 | Dupliquer : la copie reste hors de l'écran, sans nom dit | tenté : c18t-34@9389e9d2e | n12 | n12@8520ff278 ProjectsViewModel.kt:283-285 message « Copie faite : « … ». Touche-la pour l'ouvrir. » + messageAbout ; ProjectsScreen.kt:309-313 scrollToItem(aboutAt) amène la carte ; absents de 308c62f |
| V1-011 | En gros texte, ↶ ↷ et Partager ne se voient plus dans la barre du bas | à part | n12 |  |
| V1-012 | La chanson importée ne suit pas un changement de tempo | C18T-28 | n12 | C18T-28.md:19 porte V1-012 |
| V1-013 | « Coller » dit que la boucle s'allonge | tenté : c18t-18@ba248d18f | n12 | PianoRoll.kt:513-515 : « La boucle s'est allongée… » ou « Plus de place… » après un collage ; absent de 308c62f (lignes lues en n12) |
| V1-014 | « Coller mes. N » suit la mesure touchée | tenté : c18t-18@ba248d18f | n12 | PianoRoll.kt:827 note la mesure touchée ; le calcul de pasteBar (~676) la prend tant qu'elle est en vue ; absent de 308c62f (lignes lues en n12) |
| V1-015 | Toucher le message « Copie faite… Touche-la pour l'ouvrir » n'ouvre rien | tenté : c18t-34@9389e9d2e | n12 | n12@8520ff278 ProjectsScreen.kt:285-294 le toucher ouvre le morceau messageAbout ; en 308c62f il ne faisait que dismissMessage |
| V1-016 | La force se règle dans le menu de la note | tenté : c18t-48@c86d50b64 | n12 | PianoRoll.kt:1805 : curseur « Force » en tête du menu d'appui long, fenêtre à part au-dessus de la carte du tuto ; absent de 308c62f (lignes lues en n12) |
| V1-017 | « Mélodie écrite » ne couvre plus la 303 | tenté : c18t-43@4856edaf0 | n12 | AppRoot.kt:278-280 : la hauteur du message est retirée à la page ; absent de 308c62f (lignes lues en n12) ; réserve : test joué sur téléphone debout 360x800 seulement |
| V1-018 | Liste des morceaux : la fin des noms longs est coupée | **T18-17** | n12 |  |
| V1-019 | « + » d'un pad vide : aucun chemin pour enregistrer sa voix | tenté : c18t-43 (tête n12@8520ff278) | n12 | AppRoot.kt:6508 (n12) : bouton padlive_pick_voice « Enregistrer ma voix » ; ligne 1124 le relie à la voix ; absent de la base |
| V1-020 | Confirmation « Retirer la partie » ouverte sous le bord de l’écran | tenté : c18t-25@ca79ab53c | n12 | PartSheet.kt:475-478 : la confirmation se fait défiler dans la vue à son ouverture ; absent de 308c62f |
| V1-021 | Le tuto demande d'adoucir 12 coups un par un, trois gestes chacun, et aucun coup fort ne reste | tenté : c18t-29@77ed28e58 | n11 | RhythmScreen.kt:1334 (n11) bouton « Tous doux » → TutoController.kt:1057 softenAll ; TutoChecks.kt:1099-1138 garde des coups forts ; absent de 308c62f |
| V1-022 | Un chapitre à 6/7 se rouvre à l'étape 1 déjà faite, pas à celle qui manque | C18T-56 | n11 | TutoController.kt:451 (n11) goTo(chapter, step=0) : rouvre toujours à l'étape 1 |
| V1-023 | « Je le fais » rouvre le panneau du tuto par-dessus la case à adoucir, qui n'est pas marquée | **T18-14** | n11 |  |
| V1-024 | Le chapitre « Les stabs de piano » crée une piste au son « Hoover » | tenté : c18t-29@77ed28e58 | n11 | TutoChecks.kt:288 et 389 (n11) : la piste créée prend un son de piano ; test C18t29ModeleTest#laPisteDesStabsDePianoEstUnPiano ; absent de 308c62f |
| V1-025 | La visite dit qu'un appui long sur une note règle sa force, le menu n'en parle pas | tenté : c18t-48@c86d50b64 | n12 | PianoRoll.kt:1788 (n12) : l'appui long sur une note offre sa force ; absent de 308c62f |
| V1-026 | Appui long sur un pas : force, pas la note | tenté : c18t-48@c86d50b64 | n12 | AcidScreen.kt:299 : l'appui long appelle accentSwitched, qui ne change que accent et gate (335) ; absent de 308c62f (lignes lues en n12) |
| V1-027 | Un accord joué pendant le décompte sonne mais manque dans la prise, sans explication | C18T-35 | n12 | RhythmViewModel.kt:10450-10463 : at==null, aucun message à l'écran ; C18T-35 défaut 9, sans rapport |
| V1-028 | « + A » raccourcit le morceau : la voix tombe après la fin | C18T-54 | n12 | C18T-54 porte V1-028, pas de rapport 54 |
| V1-029 | « Aller aux pads » ouvre le Live sur « Briques », pas sur les pads | C18T-49 | n12 | C18T-49.md:16 porte V1-029 |
| V1-030 | « Annuler » apparaît à la place exacte de « Fermer » : le son choisi est défait par erreur | **T18-01** | n12 |  |
| V1-031 | Le ↶ de la découpe est vidé dès qu'on change d'onglet | tenté : c18t-39@cb6bc40a1 | n12 | CutScreen.kt:122 garde le passé en quittant, :141 le rend au retour (m::recall) ; absent de 308c62f ; réserve : Gardé en mémoire seulement : perdu si Android ferme l'appli. |
| V1-032 | Après la prise, rien ne montre où elle est gardée | tenté : c18t-02@cbc47425d | n12 | AudioTracksScreen.kt:558 amène la carte à l'écran, :688-691 affiche « Ta prise est gardée sur la piste » ; code absent de 308c62f et de base-c18t ; réserve : Page « Mes pistes » du mode Simple non vérifiée. |
| V1-033 | La carte des vrais sons arrive et pousse les ambiances sous le doigt | tenté : c18t-32@1214e70f7 | n12 | n12@8520ff278 WizardScreen.kt:1146-1147 MoodStep pose StylePacks en dernier, après les ambiances ; 308c62f:961-968 le posait en tête |
| V1-034 | ✕ de l'assistant ouvert depuis l'accueil affiche le dernier morceau au lieu de l'accueil | tenté : c18t-07@6e2f1d1f2 | n12 | n12@8520ff278 AppRoot.kt:1328-1330 closeWizard appelle backHome() (utilisé 1361, 1364, 1374) ; 308c62f:1025 ne rendait pas l'accueil |
| V1-035 | L'atelier montre des bouts de batterie jamais demandés, dans le désordre | **T18-03**, à rejouer | n12 |  |
| V1-036 | ← depuis l'atelier ne ramène pas à la découpe : les coches et ↶ sont perdus | tenté : c18t-33@169683afe | n12 | RemixScreen.kt:342-345 retient la chanson et les coches de la découpe quittée, le Retour de l’atelier y revient ; absent de 308c62f |
| V1-037 | « La chanson dépasse » reste affiché après la coupe ou l'allongement | C18T-57 | n12 | C18T-57.md:17 porte V1-037 |
| V1-038 | « Ma bibliothèque » cache mes sons des autres familles | tenté : c18t-06@32890050c, repris dans c18t-77@6f3fe2631 | n12 | n12@8520ff278 LibraryScreen.kt:201-203 trie tous les sons gardés (famille ouverte d'abord) sans en retirer ; 308c62f:198-199 filtrait par famille |
| V1-039 | « Voix » ou « Bruitages » : la liste ne montre pas ces sons | tenté : c18t-06@32890050c, repris dans c18t-77@6f3fe2631 | n12 | n12@8520ff278 LibraryScreen.kt:233 n'ouvre « Mes sons » que si la famille en contient ; 255-261 « Aucun son de ce type » ; 308c62f:196 ouvrait dès mine.isNotEmpty() ; réserve : Doute léger : la ligne « aucun son » existait déjà en 308c62f:218-219 ; le neuf est l'ouverture sur la bonne étagère. |
| V1-040 | Enregistrer : le son gardé disparaît de la vue, rien ne le confirme | C18T-56 | n12 | fiche 56, point 7 : cite V1-040 |
| V1-041 | Après l’écoute d’un son ou d’une partie seule, la boucle reste | C18T-83 (C18-rythme-371) | n12 | C18T-83 (stopAlone ne rend pas le morceau), pas de rapport 83 ; relevé de lecture confirme par test |
| V1-042 | « Enregistrer la note » ne répond pas quand on touche son milieu, seulement tout en haut | à part | n12 |  |
| V1-043 | Les boutons de bruit sous le curseur Montée sont cachés, seul « Drop » se voit | tenté : c18t-51@f3019655d | n12 | app/live/LiveFx.kt:595 (n12) : boutons de bruit tous à l'écran ; test C18t51PanelTest#theNoiseButtonsAreAllSeen… ; absent de 308c62f |
| V1-044 | La bulle « ↓ de plus » couvre une case à cocher | tenté : c18t-46@8b4fdab06 | n12 | CutScreen.kt:446-449 : la puce est posée au-dessus de la courbe, hors de la liste ; absent de 308c62f |
| V1-045 | « Mettre la chaîne pro » ne montre aucun changement à l'écran | tenté : c18t-16@9783f0f11 | n12 | app/src/main/java/com/pocketstudio/app/mixer/MasterPro.kt:429-436 : « La chaîne pro est en place. » (pro_chain_state) ou « Toutes les places sont prises » ; la base 308c62f n'écrivait rien |
| V1-046 | En paysage, le champ du nom est écrasé en un trait orange : on tape à l'aveugle | tenté : c18t-45@71782fe1c | n12 | SessionScreen.kt:1635 : verticalScroll, le champ garde sa hauteur ; absent de 308c62f ; relevé de lecture : le champ écrasé est celui-là, les autres sont entiers |
| V1-047 | « Changer de partie… » ne change qu’une piste sans le dire | tenté : c18t-45@71782fe1c | n12 | TimelineScreen.kt:2009 : MenuNote « %s seulement » (nom de la piste) sous « Changer de partie… » ; aucun « seulement » dans le fichier de 308c62f ; réserve : La phrase admet cette annonce. |
| V1-048 | « Autres façons de commencer » s'ouvre sous le bord de l'écran, la page ne remonte pas | tenté : c18t-34@9389e9d2e | n12 | n12@8520ff278 NewProjectPage.kt:161-173 défile jusqu'à foldTop à l'ouverture ; rien de tel en 308c62f |
| V1-049 | « Changer le son » de Pad Live coupe le morceau | **T18-13**, à rejouer | n8 |  |
| V1-050 | « Continuer Ma première chanson » s'affiche sans rien de commencé et repart toujours à l'étape 1 | **T18-16** (couvre V2-148) | n12 |  |
| V1-051 | « Copier → 2 » écrase la mesure 2 sans un mot | C18T-54 | n12 | f/C18T-54.md:8, lot sans rapport |
| V1-052 | Découpe ouverte depuis un pad du kit : le bout n'y arrive pas | C18T-49 | n12 | C18T-49.md:14 porte V1-052 |
| V1-053 | « Découper » rouvre l'atelier resté ouvert avec l'ancien message au lieu de la découpe | tenté : c18t-57a@e19c8a555 | n12 | RemixScreen.kt:359-370 : la demande de découpe est traitée avant les pages plein écran et ferme l'atelier (workshopOpen = null) ; absent de 308c62f |
| V1-054 | « Monter » coupe la partie voisine en deux | tenté : c18t-45@71782fe1c + c18t-n7@3623dd23f (couvre V2-053) | n12 | SessionScreen.kt:1144 : « Monter » applique songMoves, qui saute la section voisine entière ; 308c62f faisait movePart(i, i-1) |
| V1-055 | ▶ d'un instrument à télécharger ne joue rien et ne dit rien | C18T-56 | n12 | f/C18T-56.md:13, lot sans rapport |
| V1-056 | L'aide de Pad Live ne dit pas où garder un effet allumé | tenté : c18t-50 (tête n8@b9226922d) | n8 | ScreenHelp.kt:30 (n8) : « Pour le garder allumé : « Plus », puis « Effets » » ; absent de la base |
| V1-057 | Cadenas et effet du Live s'éteignent sans un mot en changeant de page | à part | n12 |  |
| V1-058 | Changer l’énergie d’une partie change celle d’une autre | tenté : c18t-25@ca79ab53c | n12 | PartIntents.kt:737 : l'énergie se pose sur ce seul bout ; 308c62f l'étendait à toute la section (partEnergyOf, old:437) |
| V1-059 | Le rapport d'export disait 48 kHz pour un fichier à 96 kHz | tenté : c18t-27@3866c2c4f | n12 | app/src/main/java/com/pocketstudio/app/export/ExportCheck.kt:250 khz(), utilisé 286-287 ; la base écrivait 44,1 ou 48 seulement |
| V1-060 | Le toucher en cours choisit une carte sous « Pour quoi faire ? » | tenté : c18t-34@9389e9d2e | n12 | n12@8520ff278 NewProjectPage.kt:151, 254-290 avale le doigt déjà posé et le second toucher au même endroit ; absent de 308c62f |
| V1-061 | Gamme ouverte : les touches restent visibles | tenté : c18t-04@a0e2b2026 | n12 | SynthScreen.kt:751 : chooser est posé sous les touches, il ne les pousse plus hors de la page ; absent de 308c62f (lignes lues en n12) |
| V1-062 | « Gros pads » sans bouton ni voyant d'enregistrement | tenté : c18t-50 (tête n8@b9226922d) | n8 | PartyMode.kt:226-229 (n8) : padlive_party_rec pose le bouton d'enregistrement de la page ; 0 occurrence dans la base ; réserve : Réserves du lot : relevé de lecture-106. |
| V1-063 | La bulle « Le réglage est ici » cache « Nouvelle prise » et « Fichier son » | tenté : c18t-43@4856edaf0 | n12 | AppRoot.kt:297-319 et 4966-4972 (n12) : la bulle a sa place réservée en bas de page ; test C18t43GuideTest#theBubbleLeavesTheMicrophonesButtonsFree ; absent de 308c62f |
| V1-064 | « Change de son pour comparer » ne propose aucun autre son dans la carte | tenté : c18t-08@07411230d | n12 | GuidePanel.kt:637-645 (n12) : la carte propose d'autres sons ; absent de 308c62f |
| V1-065 | Guide ouvert, la page Partager est coupée à mi-hauteur et le vide dessous ne défile pas | tenté : c18t-27@3866c2c4f | n12 | app/src/main/java/com/pocketstudio/app/export/ShareSheet.kt:460-463 : toute la feuille est défilable ; absent de la base |
| V1-066 | « ↓ La suite » de la carte du Guide ne fait rien | **T18-16**, à rejouer | n12 |  |
| V1-067 | Le Guide demande « Pose un rythme 14 % » sur un remix fini qui a déjà sa batterie | tenté : c18t-08@07411230d | n12 | GuideStart.kt:128 (n12) : la batterie du remix compte comme rythme ; absent de 308c62f |
| V1-068 | Le bouton « Son de la mélodie » du Guide ouvre le son des accords, dans un morceau sans mélodie | tenté : c18t-08@07411230d | n12 | GuideNav.kt:203 et GuideViewModel.kt:534 (n12) : va au son de la mélodie, rien sans mélodie ; absent de 308c62f |
| V1-069 | ▶ « le morceau » s’arrête seul alors que le haut dit « en boucle » | C18T-54 | n12 | C18T-54 porte V1-069, pas de rapport 54 |
| V1-070 | Mes projets : la liste occupe moins de la moitié de l'écran | tenté : c18t-34@9389e9d2e | n12 | n12@8520ff278 ProjectsScreen.kt:210-216, 232-245 les deux boutons côte à côte, 259 exports compact ; absent de 308c62f ; réserve : En très grand texte, les boutons restent l'un sous l'autre. |
| V1-071 | Tourner un bouton garde la liste des sons en place | tenté : c18t-75@c8ef785a5 | n12 | AcidScreen.kt:492 : la liste de la 303 passe par steadyFamily, qui garde la dernière famille ; en 308c62f seul le synthé l'appelait ; absent de 308c62f (lignes lues en n12) ; réserve : la fiche 56 n°5 le porte encore : à retirer de la fiche 56 |
| V1-072 | « Mes pistes » ne dit pas où est la voix du Remix | tenté : c18t-43@4856edaf0 | n12 | AppSpaces.kt:845-848 : lien « La voix et les pistes de la chanson », « Elles sont dans le Remix », ouvre le Remix ; absent de 308c62f ; réserve : Prouvé par son test sans passer par Partager (rapport 43, ligne 105). |
| V1-073 | Message et barre de sélection cachent la tuile qu'on vient de cocher | tenté : c18t-46@8b4fdab06 | n12 | CutScreen.kt:1229-1248 : la barre garde une hauteur constante, la tuile cochée reste en vue ; absent de 308c62f |
| V1-074 | Le message « La chanson dépasse… » couvre « Début », « Refrain » et « Découper » jusqu'à « Compris » | tenté : c18t-43@4856edaf0 | n12 | AppRoot.kt:239 : NoticePlace donne la hauteur de la carte (asks.noticePx), BarsUnderCard retire cette place à la page ; absent de 308c62f |
| V1-075 | La grille de Pad Live rétrécit à chaque message | tenté : c18t-50 (tête n8@b9226922d) | n8 | PadLiveScreen.kt:407-428, 529-540 (n8) : le mot se pose au-dessus des effets quand la grille ne laisse pas de place, elle garde sa taille ; absent de la base ; réserve : Réserve : un mot très long. |
| V1-076 | « Mélodie écrite » reste après Annuler | C18T-57 | n12 | f/C18T-57.md:9 ; relevé de lecture (partiel) ne le cite pas |
| V1-077 | Un message pousse les boutons du tableau, le toucher tombe à côté | tenté : c18t-46@8b4fdab06 | n12 | StemBoardScreen.kt:266 : la réponse est posée par-dessus la page, les actions ne bougent plus ; absent de 308c62f |
| V1-078 | « Mettre dans mon projet » ouvre la page au milieu de réglages sans titre, pas en haut de la chanson posée | C18T-49 | n12 | C18T-49.md:15 porte V1-078 |
| V1-079 | Micro enregistre tout de suite, sans choisir l'endroit du morceau | C18T-54 | n12 | AppRoot.kt:2103-2113 : prise lancée directement ; C18T-54 défaut 6, sans rapport |
| V1-080 | La voix prise sur un pad tourne en boucle sans prévenir | C18T-57 | n12 |  |
| V1-081 | Le mini clavier fermé reste fermé | tenté : c18t-04@a0e2b2026 | n12 | SynthScreen.kt:577 : le repli choisi à la main est gardé quand le clavier revient ; absent de 308c62f (lignes lues en n12) |
| V1-082 | Le bas du bouton orange du modèle ferme la fenêtre | tenté : c18t-33@169683afe | n12 | RemixScreen.kt:842-849 : les deux boutons sont dans une seule colonne espacée, « Plus tard » ne recouvre plus rien ; absent de 308c62f |
| V1-083 | Le nom proposé est celui du morceau précédent | **T18-02**, à rejouer | n12 |  |
| V1-084 | La note d'origine change seule, sans message | C18T-54 | n12 | f/C18T-54.md:11, lot sans rapport |
| V1-085 | La note en cours d'écriture disparaît sans avertissement quand le panneau de notes se ferme | **T18-01** | n12 |  |
| V1-086 | « Extraire la voix » s'ouvre dans le morceau déjà ouvert | à part | n12 |  |
| V1-087 | « Quoi de neuf » restait en français dans l'appli en arabe | tenté : c18t-44@48fe07da8 | n12 | app/src/main/java/com/pocketstudio/app/recette/RecetteModel.kt TRANSLATED_NEWS + changelog() ; absent de la base ; réserve : À refaire à chaque version : une ligne sans traduction retombe en français. |
| V1-088 | À 200 %, les noms des onglets du bas sont illisibles | tenté : c18t-44@48fe07da8 | n12 | Spaces.kt:358-366 : hauteur de ligne 1.17 em et plancher 11 sp ; absents de 308c62f |
| V1-089 | L'outil de la grille reste choisi | tenté : c18t-48@c86d50b64 | n12 | SynthScreen.kt:381 : SaveableStateProvider("roll") garde l'outil de la grille quand la vue Notes se ferme et revient ; absent de 308c62f (lignes lues en n12) |
| V1-090 | Aucun chemin pour envoyer un son de batterie vers un pad du Live | C18T-49 | n12 |  |
| V1-091 | La moitié basse de Partager ne faisait pas défiler | tenté : c18t-27@3866c2c4f (couvre V2-006) | n12 | app/src/main/java/com/pocketstudio/app/export/ShareSheet.kt:460-463 : `.scrollable(scroll…)` sur toute la feuille ; absent de la base |
| V1-092 | « Génère-moi un pattern » reste à l'écran | tenté : c18t-48@c86d50b64 | n12 | AcidScreen.kt:163-169 : le bouton est sorti du défilement, fixe et pleine largeur ; absent de 308c62f (lignes lues en n12) |
| V1-093 | En mode Simple, impossible de choisir les parties où joue une piste ; rien ne dit de passer en Pro | tenté : c18t-43@4856edaf0 | n12 | AppSpaces.kt:898 (n12) : la ligne simple_track_parts de la fiche de piste envoie aux parties en mode Pro ; test C18t43ShellTest#aTracksSheetSaysWhereItsPartsAreChosen ; absent de 308c62f ; réserve : (fiche de piste en Simple) |
| V1-094 | « Plus » ouvert pousse « Tout couper » et « Enregistrer » hors écran | tenté : c18t-50 (tête n8@b9226922d) | n8 | PadLiveScreen.kt:459-475 (n8) : la rangée rouge (PadLiveBottomRow) reste hors de la colonne qui défile, « Plus » ouvert ; absent de la base ; réserve : Réserve : pads à 31 dp sur 360 × 640. |
| V1-095 | L’onglet « Plus » rouvre les réglages laissés avant | tenté : c18t-43@4856edaf0 | n12 | AppRoot.kt:2134 : toolPage = null à chaque entrée dans « Plus » ; 308c62f ne vidait que si l’onglet était déjà Outils |
| V1-096 | La prise armée part seule en touchant « Notes » | C18T-41 | n12 |  |
| V1-097 | « Garder » range la mélodie sans dire où | C18T-35 | n12 | RhythmViewModel.kt:10814-10816 : aucun message ; C18T-35 défaut 10, sans rapport |
| V1-098 | La prise s'arrête à sa limite sans prévenir | tenté : c18t-05@88e168b78 | n12 | PlayedTake.kt:178 : « La prise s'arrête bientôt (mesures au plus : %d). » ; absent de 308c62f et de base-c18t |
| V1-099 | La rangée des coupes et ↶ monte ou descend selon le message du bas : on touche à côté | tenté : c18t-39@cb6bc40a1 | n12 | CutScreen.kt:604-625 : le message est posé par-dessus, sans prendre de place dans la page ; absent de 308c62f |
| V1-100 | Rangées A à F réduites à un filet, panneau ouvert | tenté : c18t-38 (tête n12@8520ff278) | n12 | LiveScreen.kt:536-556, 711-713, 1339-1343 (n12) : sixRows réserve la hauteur des six rangées et de leur lettre avant le panneau ; absent de la base ; réserve : sur 360 x 640, couché ou en très gros caractères, la grille défile encore (rapport du lot 38, « Limites ») |
| V1-101 | « Depuis ma prise » est tout en bas, il faut défiler | C18T-54 | n12 | AudioTracksScreen.kt:777-779 : bouton toujours en bas ; C18T-54 défaut 3, sans rapport |
| V1-102 | Restaurer : ni message ni carte en vue | tenté : c18t-34@9389e9d2e | n12 | n12@8520ff278 ProjectsViewModel.kt:455-461 message « … est revenu dans tes morceaux. » + messageAbout ; ProjectsScreen.kt:309-313 amène la carte à l'écran ; absents de 308c62f |
| V1-103 | « Retirer du morceau » est tout en bas, après cinq longs défilements | tenté : c18t-33@169683afe | n12 | RemixScreen.kt:956-957 : le bouton est remonté sous le tableau des pistes, avant les réglages ; absent de 308c62f |
| V1-104 | Le retour dans un pack ou une recherche ferme tout le choix du son | **T18-17** | n12 |  |
| V1-105 | La séparation finit sans aucun message : l'accueil ne dit pas que la chanson est prête | tenté : c18t-30@4749cfced | n12 | LaunchChoice.kt:511-512 affiche « … est prête : touche pour l'ouvrir. » ; RemixFromHome.kt:330 l'ouvre au toucher ; absent de 308c62f |
| V1-106 | Pas de recherche de style par nom dans l'assistant | tenté : c18t-32@1214e70f7 | n12 | n12@8520ff278 WizardScreen.kt:395-402 stylesFor, 498-500 résultats hors familles, 240-257 et 478 champ « Chercher un style » ; absents de 308c62f |
| V1-107 | Chanson retenue par un morceau à la corbeille, sans dire comment faire | tenté : c18t-33@169683afe | n12 | RemixScreen.kt:1207-1220 : le message nomme la corbeille et dit comment libérer la chanson ; absent de 308c62f ; réserve : Même correction que C18-remix-173. |
| V1-108 | Supprimer une partie mène ailleurs, sans message | C18T-41 | n12 | C18T-41 porte V1-108, pas de rapport 41 |
| V1-109 | Titre, nom de la chanson et passage coupés dans le tableau des pistes | tenté : c18t-42@f99a20b64 | n12 | StemBoardScreen.kt:326 : le nom se met sous le titre ou sur sa propre ligne, mesuré pour tenir entier ; absent de 308c62f |
| V1-110 | Dans la découpe, le tempo du bas n'ouvre rien avant qu'on quitte | **T18-11** | n12 |  |
| V1-111 | Zoom et position perdus en revenant sur la ligne du temps | C18T-49 | n12 | C18T-49 porte V1-111, pas de rapport 49 |
| V1-112 | « ■ Tout » termine la prise alors que le bandeau le conseille | C18T-41 | n12 |  |
| V1-113 | « Tout remettre » laisse Égaliseur, Brillant et Espace réglés sans le dire | C18T-47 | n12 |  |
| V1-114 | « Y aller » laisse « + B · Intro » caché sous le panneau du tuto : j'ajoute la mauvaise partie | tenté : c18t-53@6b6473f69 | n12 | Spotlight.kt:277 et SessionScreen.kt:769 (n12) : le bouton d'ajout est amené au-dessus du panneau ; test C18t53AddPartsTest ; absent de 308c62f ; réserve : page des parties, pendant un tuto |
| V1-115 | « Bravo, réussi ! » pour le chapitre du partage avec un morceau vide | tenté : c18t-29@77ed28e58 | n11 | TutoChecks.kt:282 et 778, TutoController.kt:1361-1370 (n11) emptyShare : morceau vide refusé ; absent de 308c62f |
| V1-116 | Changer de mode ne change pas le niveau du tuto : appli en Pro, tuto en Facile, et l'inverse | C18T-56 | n12 | fiche 56, encore à venir, sans rapport |
| V1-117 | Le tuto dit « pad du shaker » mais attend « Hi-hat » : remplir le vrai pad Shaker ne valide rien (pareil pour bois et congas) | tenté : c18t-29@77ed28e58 | n11 | TutoChecks.kt:674, 686, 836 (n11) : le pad nommé par la consigne est celui qui valide ; absent de 308c62f ; réserve : restes cités au rapport du 29, lignes 100-105 |
| V1-118 | L'étape rappelée à la fin s'ouvre sur « Drop » : le Charley du Groove reste non corrigé | tenté : c18t-29@77ed28e58 | n11 | TutoController.kt:457-460 (n11) goTo → partToFix → switchScene : ouvre la partie à corriger ; absent de 308c62f ; réserve : pas prouvé de bout en bout (rapport du 29, ligne 108) : à revoir par le siège |
| V1-119 | « Y aller » entoure « Génère-moi un pattern » et laisse les cases à écrire hors de vue | tenté : c18t-29@77ed28e58 | n11 | AcidScreen.kt:154 (n11) : « Y aller » vise les cases à écrire ; test C18t29AcidTest#yAllerEntoureLesCasesAEcrire ; absent de 308c62f |
| V1-120 | « Voir » ouvre la grille de l'Acid 303 au lieu du pad où la voix vient d'être posée | C18T-49 | n12 | C18T-49.md:13 porte V1-120 |
| V1-121 | Rien n'aide à remettre en rythme une prise au même tempo | C18T-54 | n12 | C18T-54 défaut 2, sans rapport |
| V1-122 | Le volume général du Mix ne se voit pas tant que les courbes ne sont pas repliées | **T18-05**, à rejouer | n12 |  |
| V1-133 | Accords écrits plus haut dans la page, sans message | C18T-54 | n12 | C18T-54 porte V1-133, pas de rapport 54 |
| V1-145 | La barre d'outils ne pousse plus la grille | tenté : c18t-18@ba248d18f | n12 | PianoRoll.kt:707 : les outils de sélection prennent la place des autres, à hauteur égale ; absent de 308c62f (lignes lues en n12) |
| V1-168 | Favori ôté sans message ni « Annuler » | C18T-56 | n12 | fiche 56, point 12 : cite V1-168 |
| V1-171 | La flèche des pistes fait avancer la rangée | tenté : c18t-04@a0e2b2026 | n12 | TrackBar.kt:301 et 378 : la flèche est touchable et défile de 80 % de la rangée ; absent de 308c62f (lignes lues en n12) |
| V1-176 | Bouton direct vers « Gamme et accords » | tenté : c18t-04@a0e2b2026 | n12 | SynthScreen.kt:560-565 : bouton « Gamme et accords ↓ » au pied de la grille ; absent de 308c62f (lignes lues en n12) ; réserve : absent téléphone couché de moins de 440 dp de haut et pendant le tuto (choix écrit, decisions/c18t-04.md) |
| V1-188 | La liste « Ajouter » remonte après chaque partie ajoutée | **T18-08**, à rejouer | n12 |  |
| V1-191 | La mélodie enregistrée va sur une autre piste que la piste choisie | doublon de V2-056 | n12 | RhythmViewModel.kt:1187-1213 et 1216-1224 : la piste choisie ne sert qu'à donner le son |
| V1-199 | « Montre-moi » règle le tempo puis le remet à 100 sans dire que c'est à moi de le faire | tenté : c18t-53@6b6473f69 | n12 | TutoController.kt:982 et TutoPanel.kt:1688 (n12) : mot « à toi » après la démonstration ; absent de 308c62f |
| V1-233 | La puce « ↓ autres » couvre « Tout choisir » et une case | tenté : c18t-46@8b4fdab06 | n12 | CutScreen.kt:446-449 : la puce est posée au-dessus de la courbe, hors de la liste ; absent de 308c62f ; réserve : Voisin : V1-044, même correction. |
| V1-242 | « Au hasard » ne dit pas quel son a été choisi | C18T-57 | n12 | fiche 57, point 14 : cite V1-242 |
| V1-246 | En mode Simple, un texte envoie vers « Structure », un nom qui n'existe pas là | **T18-06**, à rejouer | n12 |  |
| V1-256 | « Bravo, chapitre fini » alors que la dernière case de la ligne 303 est fausse | confié à N11 | n11 | un des 3 graves « Acid house » confiés au lot N11 |
| V1-259 | « Encore : Fin » demande une partie qu'aucun bouton ne porte, il faut ajouter Intro | tenté : c18t-53@6b6473f69 | n12 | TutoController.kt:1447 et TutoPanel.kt:1542 (n12) : la fin demandée porte le nom du bouton ; test C18t53TutoWordsTest#theEndingAskedForIsTheIntroButtonWhenNoEndPartExists ; absent de 308c62f |

### Vague 2 (154)

| N° | Défaut | Sort | Lu sur | Preuve |
|---|---|---|---|---|
| V2-004 | « Plus » change de place selon l’onglet, le Guide prend la sienne | **T18-11** | n12 |  |
| V2-005 | Vider une case du Live : aucun « Annuler » visible, case non nommée | **T18-07** | n12 |  |
| V2-006 | Glisser depuis le bas de Partager ne faisait rien | doublon de V1-091 | n12 | app/src/main/java/com/pocketstudio/app/export/ShareSheet.kt:460-463, origin/eq/c18t-27@3866c2c4f |
| V2-007 | Partie ajoutée hors de vue, rien ne le dit | C18T-41 (V1-221) | n12 | C18T-41 porte V1-221, pas de rapport 41 |
| V2-008 | Dans l'atelier, « Sur quel pad ? » s'ouvre sous le bord | **T18-15** | n12 |  |
| V2-009 | Mettre un solo fait descendre toute la liste : mon toucher suivant tombe à côté | **T18-11** | n12 |  |
| V2-010 | « Tout remettre à la normale » laisse la « Sortie » à +5 et annonce que les volumes sont remis | **T18-06** | n12 |  |
| V2-011 | Un son posé dans une case part dans une nouvelle colonne audio, sans un mot | **T18-07** | n12 |  |
| V2-012 | La case en prise est cachée par le panneau ouvert | **T18-07** | n12 |  |
| V2-013 | Pendant un tuto, son panneau couvre la moitié du menu « Plus », et rien ne dit qu'il y a une suite | **T18-11** | n12 |  |
| V2-014 | Copier B : le morceau n’a que B et C, A manque | **T18-09** | n12 |  |
| V2-015 | Morceau vide : créé sans avoir vu ni pu changer son style | **T18-02** | n12 |  |
| V2-016 | « Annuler » du message se pose sur « ▶ cette partie » et retire la ligne | **T18-01** | n12 |  |
| V2-017 | Une case gardée par le cadenas change au toucher | **T18-12** | n12 |  |
| V2-018 | « Tous les pads » s'allume, mais la grille reste repliée | **T18-12** | n12 |  |
| V2-019 | À 130 %, la découpe ne montre aucun bout à cocher | **T18-03**, à rejouer | n12 |  |
| V2-020 | « Annuler » du bas laisse les coupes et change l’aimant dans la découpe | **T18-11** | n12 |  |
| V2-021 | « Annuler : le tempo » retire aussi toute la structure du morceau, sans le dire | **T18-04** | n12 |  |
| V2-022 | « Sons de l’appli » pendant la préparation des pads : choix perdu | **T18-13** | n12 |  |
| V2-023 | Curseurs 303 : deux touchers ne remettent pas le départ | **T18-12** | n12 |  |
| V2-024 | « Enregistrer › Pads » ouvre Rythme sans amener aux pads | **T18-11** | n12 |  |
| V2-025 | Le Retour mène à l’accueil et coupe la musique | à part | n12 |  |
| V2-026 | ✕ à l'étape 2 de l'assistant perd le style et le climat choisis, sans demander | **T18-02** | n12 |  |
| V2-027 | Trop de glissés pour remonter en haut du synthé | **T18-18**, à rejouer | n12 |  |
| V2-028 | Hors de Mix, rien ne dit que la création des fichiers continue | **T18-11** | n12 |  |
| V2-029 | La phrase sous le pad XY ne dit pas de partir du point | **T18-05** | n12 |  |
| V2-030 | Poser une ambiance retire aussi la courbe d’un effet de la piste, et la question n’en parle pas | **T18-06** | n12 |  |
| V2-031 | Rien ne dit comment choisir la boucle au doigt | **T18-09** | n12 |  |
| V2-032 | La partie ouverte en lecture est remplacée seule | **T18-09**, à rejouer | n12 |  |
| V2-033 | « Dupliquer » un bloc n’en copie que le premier bout | **T18-08** | n12 |  |
| V2-034 | « Toutes les 4 » ferme la fiche sans dire que mes changements vaudront pour les quatre | **T18-08** (couvre V2-054) | n12 |  |
| V2-035 | « ■ Tout » attend le prochain départ sans dire que l'arrêt est en attente | **T18-07** | n12 |  |
| V2-036 | REC du Live à l'arrêt fait partir toutes les pistes sans prévenir | **T18-07** | n12 |  |
| V2-037 | Téléphone couché, noms des pistes du Live illisibles | **T18-07** | n12 |  |
| V2-038 | « Pas de mélodie » ôte aussi la ligne acide sans le dire | **T18-02** | n12 |  |
| V2-039 | Allonger la boucle 303 allonge le morceau sans message | **T18-12** | n12 |  |
| V2-040 | Phrase et interrupteur « Renommer aussi le morceau » coupés sous M4A et WAV | **T18-06**, à rejouer | n12 |  |
| V2-041 | Partage annulé, mais le morceau est renommé quand même, sans un mot | **T18-06** | n12 |  |
| V2-042 | Chanson retirée puis « Annuler » : elle joue, la carte montre « Écouter » | **T18-15**, à rejouer | n12 |  |
| V2-043 | L’appui long d’une partie en plusieurs bouts la déplie | **T18-08** | n12 |  |
| V2-044 | Retour pendant la préparation : rien ne dit que l'export s'arrête | **T18-06** | n12 |  |
| V2-045 | « Mettre à jour aussi » laisse l'ancien bout dans la partie sans le redire | **T18-03** | n12 |  |
| V2-046 | « Mettre à jour aussi » est sous le bord : on lit que le pad est ancien sans voir le bouton | **T18-03** | n12 |  |
| V2-047 | « Aller aux pads » rouvre l'ancien panneau du pad par-dessus la grille | **T18-13**, à rejouer | n12 |  |
| V2-048 | L'aide ne dit pas qu'un bout se glisse sur un pad | **T18-15** | n12 |  |
| V2-049 | Panneau d'un pad ouvert, le retour du téléphone sort du Live au lieu de fermer le panneau | **T18-07** | n12 |  |
| V2-050 | En arabe, « Garder la sélection » coupe l'autre bout que celui montré | **T18-04** | n12 |  |
| V2-051 | « → Live » de la page Remix ne répond rien | **T18-15** | n12 |  |
| V2-052 | L’énergie 4 dit « Fait » mais reste à 3 | **T18-08** | n12 |  |
| V2-053 | « Monter » ne déplace que le premier bout d'une partie : son Fill reste derrière | doublon de V1-054 | n12 | Même cause que V1-054 : movePart sur un seul indice dans 308c62f ; tenté par eq/c18t-45@71782fe1c |
| V2-054 | « Toutes les 2 » ferme le panneau et lance une boucle, sans qu'on lise ce qu'on modifie | doublon de V2-034 | n12 | Même branche EditAll sans message que V2-034 |
| V2-055 | « + B » ajoute un couplet d’une mesure, à une autre énergie | **T18-08** | n12 |  |
| V2-056 | Piste « Mélodie » vide choisie : ● refuse à huit pistes ou écrit ailleurs | **T18-04** (couvre V1-191) | n12 |  |
| V2-057 | Au Clavier, rien ne dit que les notes restent | **T18-18** | n12 |  |
| V2-058 | « → Pad » ne marque pas les pads que joue le rythme | **T18-15** | n12 |  |
| V2-059 | En très grands caractères, la découpe ne montre aucun bout à cocher et ne défile pas | **T18-03**, à rejouer | n12 |  |
| V2-060 | En très grands caractères, la page reste bloquée : le bas de la carte des pistes n'est jamais visible | **T18-15**, à rejouer | n12 |  |
| V2-061 | Toucher un bout de la ligne du temps l’éteint | à part | n12 |  |
| V2-062 | « Importer des notes » introuvable depuis ● | **T18-18** | n12 |  |
| V2-063 | Pendant la prise, « Arrêter et garder » est sous le bord de l'écran | **T18-04** | n12 |  |
| V2-064 | « C'est prêt » s'affiche en haut, loin du bouton « Télécharger » | **T18-17** | n12 |  |
| V2-065 | « Voir ses sons » remonte la page mais les sons restent plus bas | **T18-17** | n12 |  |
| V2-066 | Le ✕ supprime une version du morceau sans question ni message | **T18-04** | n12 |  |
| V2-067 | « Nouvelle prise » à un autre passage remplace la première sans le dire | **T18-04** | n12 |  |
| V2-068 | La liste range « Refrain 2 » sous le seul nom « Refrain » | **T18-08** | n12 |  |
| V2-069 | En Simple, on ne dit pas où régler le retard de la voix | tenté : c18t-92@fabbff167 | n12 | AudioTracksScreen.kt:246-254 : texte « Réglages › Latence » en Simple ; absent de 308c62f et de base-c18t |
| V2-070 | Le titre du choix de son ne dit pas où ira le son | **T18-17**, à rejouer | n12 |  |
| V2-071 | « Enregistrer » est sous les textes et réglages de la page | **T18-04** | n12 |  |
| V2-072 | « Dupliquer » ne repart pas au début de mesure | **T18-10** | n12 |  |
| V2-073 | En Simple, les ambiances sont introuvables et rien ne dit où elles sont | **T18-05** | n12 |  |
| V2-074 | « Ils s'ajoutent à la suite », mais l'effet arrive au milieu | **T18-05** | n12 |  |
| V2-075 | Le Guide se déplie seul et couvre mon morceau | à part | n12 |  |
| V2-076 | Pas de moyen de n’afficher qu’une seule piste | à part | n12 |  |
| V2-077 | Accords du refrain changés, « Refrain 2 » garde les anciens sans le dire | **T18-09** | n12 |  |
| V2-078 | « Tu écoutes les nouveaux accords » s'affiche alors que la boucle joue le couplet, pas la partie changée | **T18-09** | n12 |  |
| V2-079 | « + A » pose une seule mesure pour une boucle de trois | **T18-08**, à rejouer | n12 |  |
| V2-080 | Les pads s'arrêtent à la fin du morceau, sans explication | **T18-07** | n12 |  |
| V2-081 | « Jeter la prise » efface la prise de pads sans retour possible | **T18-01** | n12 |  |
| V2-082 | « Annuler » de la prise disparaît quand je supprime une autre version | **T18-04** | n12 |  |
| V2-083 | La question annonce le départ de « Pads live », qui reste | **T18-07** | n12 |  |
| V2-084 | En grands textes, les pads de Pad Live rapetissent | **T18-01** | n8 |  |
| V2-085 | Changer le son de la 303 ne dit rien | **T18-12** | n12 |  |
| V2-086 | ▶ « Morceau » ne joue que la boucle A, sans expliquer pourquoi | **T18-09** | n12 |  |
| V2-087 | Après l'envoi, le choix du volume visé n'est plus visible | **T18-06**, à rejouer | n12 |  |
| V2-088 | Après « Descendre », la fiche montre l'autre partie : un second appui annule le premier | **T18-08**, à rejouer | n12 |  |
| V2-090 | En « Un bout », les boutons d’envoi sont sous le bas | **T18-03** | n12 |  |
| V2-091 | Revenir de « Changer le son » ferme les réglages du pad | **T18-13** | n8 |  |
| V2-092 | « Mettre dans mon projet » ne propose pas de créer un nouveau morceau pour la chanson | **T18-15** | n12 |  |
| V2-093 | Les − et + du défi changent le tempo du morceau sans le dire, et il reste changé après | **T18-13** | n8 |  |
| V2-094 | Entrer dans Pad Live puis sortir laisse un morceau « Live » | à part | n12 |  |
| V2-095 | L'aide tait les deux touches sur une note choisie | **T18-10** | n12 |  |
| V2-096 | Dans la liste des sons d'une couche, le retour ferme tout le panneau des couches | **T18-16** | n12 |  |
| V2-097 | Quitter le tuto fait disparaître sans un mot l'onglet « Acid 303 » tant que la piste est vide | **T18-14** | n12 |  |
| V2-098 | Après « Plus tard », la carte du kit promise « plus loin » ne revient jamais | **T18-14** | n11 |  |
| V2-099 | Pack téléchargé : aucun bouton ne pose le kit entier sur les pads | **T18-17** | n12 |  |
| V2-100 | « Coup en trop » fait descendre la grille | **T18-12** | n12 |  |
| V2-101 | En paysage, « Lire la suite » ouvre un panneau où la consigne n'est plus visible | **T18-14** | n12 |  |
| V2-102 | En paysage, le panneau replié du tuto cache une grande partie de la grille à remplir | **T18-14** | n12 |  |
| V2-103 | « Réussi » s'affiche avant que tous les coups demandés soient décalés | **T18-14** | n11 |  |
| V2-104 | La consigne demande Ré2, mais les pointillés sont sur Ré1 | **T18-14** | n11 |  |
| V2-105 | Toucher « le morceau » vide arrête la boucle sans un mot | **T18-09** | n12 |  |
| V2-106 | « Nouvelle partie vide » crée une partie qui n’entre pas dans le morceau, sans un mot | **T18-09** | n12 |  |
| V2-107 | Le ⋮ d’un groupe replié ne règle que son premier bout | **T18-08** | n12 |  |
| V2-108 | La recherche mêle les familles sans mettre ni nommer la bonne | **T18-17** | n12 |  |
| V2-109 | Mes projets : le retour mène à l'accueil, pas à mon morceau | à part | n12 |  |
| V2-110 | De retour sur Mix, la page est remontée tout en haut | à part | n12 |  |
| V2-111 | Des boucles de pads jouent encore, mais la page Structure ne dit pas ce qui joue et ses deux ▶ semblent à l’arrêt | **T18-11** | n12 |  |
| V2-112 | La page défile à chaque pas touché | **T18-12** | n12 |  |
| V2-113 | « Place » règle un ancien coup | **T18-12** | n12 |  |
| V2-114 | Le Guide promet un clavier qui reste dans la gamme, il ouvre toutes les touches noires | **T18-16** | n12 |  |
| V2-115 | La carte promet d'enregistrer sur la boucle, le volume est refusé | **T18-05** | n12 |  |
| V2-116 | Un geste enregistré sur 8 mesures est replié dans une courbe de 1 mesure | **T18-06** | n12 |  |
| V2-117 | « Espace » porte le même nom pour la piste et pour le morceau | **T18-13** | n8 |  |
| V2-118 | Cadenas ouvert, le pavé « Espace » reste noyé doigt levé | **T18-13** | n8 |  |
| V2-119 | « Retirer » un effet dans le Guide me renvoie à une autre carte | **T18-16** | n12 |  |
| V2-120 | « Groupe d'étouffement » manque sans un mot | **T18-12** | n12 |  |
| V2-121 | La durée de note passe d'une piste à l'autre | **T18-10** | n12 |  |
| V2-122 | Fermer une famille de styles laisse l'extrait jouer sans bouton d'arrêt | **T18-02** | n12 |  |
| V2-123 | Après l'import MIDI, rien ne dit où les notes sont allées | **T18-04** | n12 |  |
| V2-124 | Un bout marqué « A » sert dans un autre morceau | **T18-15** | n12 |  |
| V2-126 | Effets ouverts, les pads perdent leur nom | **T18-01**, à rejouer | n8 |  |
| V2-127 | Le double toucher sur un point de la courbe efface le point d'à côté | **T18-05** | n12 |  |
| V2-128 | Pendant la lecture, la courbe revient seule à l'endroit joué | **T18-05** | n12 |  |
| V2-129 | Après « Annuler » dans le partage, le nom que j'ai tapé est revenu à l'ancien | **T18-06** | n12 |  |
| V2-130 | « Écouter seul » boucle la partie en cours (Intro) alors que la prise commence à la mesure 9 : on ne l'entend pas | C18T-84 (C18-rythme-124) | n12 | RhythmViewModel.kt:11610 et 11708-11740 ; C18T-84 défaut 2, sans rapport |
| V2-131 | La grille s'ouvre à vide, notes une octave plus bas | **T18-10**, à rejouer | n12 |  |
| V2-132 | Enregistrer depuis Notes démarre sans clavier | **T18-18** | n12 |  |
| V2-133 | Téléphone couché, le Mix s'ouvre déjà défilé : les curseurs n'ont pas de nom à l'écran | **T18-05**, à rejouer | n12 |  |
| V2-134 | Notes : il ne reste qu'un filet de grille | **T18-18**, à rejouer | n12 |  |
| V2-135 | Fermer « Changer le son » laisse l'autre piste choisie | **T18-18** | n12 |  |
| V2-136 | « Continuer » rouvre Pad Live sans la prise que je venais de faire à réécouter | **T18-01**, à rejouer | n8 |  |
| V2-137 | Au Live, l’écran annonce une partie, ▶ en joue une autre | **T18-11** | n12 |  |
| V2-138 | « Réutiliser ce motif dans une autre partie » ouvre la page des parties sans emporter le motif ni dire quoi faire | **T18-16** | n12 |  |
| V2-139 | La capture du rapport de bug ne montre pas la feuille ouverte à l'écran | à part | n12 |  |
| V2-140 | Appli en hindi, le rapport de bug est tout en français | à part | n12 |  |
| V2-141 | Changer de famille pendant une recherche efface le mot tapé | **T18-17** | n12 |  |
| V2-142 | « Favoris » disparaît quand mon favori est d'une autre famille | **T18-17** | n12 |  |
| V2-143 | « Tout voir » grossit les lignes et montre moins de notes qu'avant | **T18-10**, à rejouer | n12 |  |
| V2-144 | Changer le son d'un pad en « Coup » le remet en « Boucle » | **T18-13** | n12 |  |
| V2-145 | L'aide de « Choisir » tait qu'il faut tenir | **T18-10** | n12 |  |
| V2-146 | Outil, longueur et pas gardés au retour dans Notes | tenté : c18t-48@c86d50b64 | n12 | SynthScreen.kt:381 : SaveableStateProvider garde selectMode, newSteps et grid quand on passe au clavier ; absent de 308c62f (lignes lues en n12) |
| V2-147 | Glisser un bloc de la ligne du temps ne fait rien | **T18-09** | n12 |  |
| V2-148 | « Reprendre Mon premier morceau » recommence à « Étape 1 : choisis un style » | doublon de V1-050 | n12 | même code : startMissionsNow AppRoot.kt:2300-2306 |
| V2-149 | Couché, la grille des pas est hors de l'écran | **T18-12**, à rejouer | n12 |  |
| V2-150 | « 1/4 » remplit toutes les mesures | **T18-12** | n12 |  |
| V2-151 | Assistant : « Supprimer » un pack l'efface sans confirmation | **T18-02** | n12 |  |
| V2-152 | Après « ▲ octave », les notes restent en vue | tenté : c18t-18@ba248d18f | n12 | PianoRoll.kt:590 : la grille défile juste assez pour garder les notes choisies en vue ; l'octave passe par la même fonction ; absent de 308c62f (lignes lues en n12) ; réserve : test écrit pour les demi-tons ; octave lue dans le code |
| V2-153 | Guide ouvert : une seule piste visible, zoom posé dessus | **T18-09**, à rejouer | n12 |  |
| V2-154 | « Montre-moi » pose le doigt à côté, le vrai bouton est caché sous le panneau | **T18-14**, à rejouer | n12 |  |
| V2-155 | « Montre-moi : l'appli l'écrit pour toi », mais la ligne s'efface et l'étape reste à faire | tenté : n11@5501010f0 | n11 | TutoController.kt:971-979 (n11) kept = true : la ligne 303 montrée reste écrite et l'étape se coche ; absent de 308c62f ; réserve : lot N11 encore ouvert, sans rapport : à confirmer à sa fin |
| V2-156 | Le tuto entoure « Écris-moi une ligne », puis refuse la ligne écrite sans dire quoi toucher | tenté : n11@5501010f0 | n11 | TutoController.kt:71-81 et 1092-1105 (n11) TutoAcidLine / writeAcid : le bouton entouré écrit la ligne attendue ; absent de 308c62f ; réserve : lot N11 encore ouvert, sans rapport : à confirmer à sa fin |
| V2-157 | « Regarde la carte » : le panneau du tuto cache la carte | **T18-14** | n11 |  |
| V2-158 | Énergie « 1 · nappes » : rien ne change, la feuille ne dit rien | **T18-08** | n12 |  |
| V2-159 | Tuto fini, toucher un chapitre ne le rouvre pas | **T18-14** | n11 |  |

# Tour 18, vague 1 : rapport du lecteur-trieur

1. **Graves neufs : 3. Bloquants neufs : 0.** Deux des trois graves ont la même cause (la chanson découpée dans les cases Remix).
2. Autres neufs : 119 gênes et 147 détails.
3. Connus retrouvés : 87 défauts (dont T16-01, grave, sur le banc), aucun compté comme neuf.
4. Missions réussies / en partie / non, par niveau : curieux 1/1/0, débutant motivé 7/6/0, moyen 11/5/2, confirmé 4/11/1, pro 5/6/0.
5. Total des missions : 28 réussies, 29 en partie, 3 non, sur 60. Deux des 29 (Gd, Jd) sont faussées par le banc.
6. Fonctions touchées : 278, avec 358 notes. 42 bonnes, 24 à améliorer, 0 cassée, **212 pas jugées**.
7. Banc : une panne neuve a faussé le partage de 3 sièges dans 3 discussions (Ae, Gd, Jd). À réparer avant la suite.
8. Coût : environ 310 $, estimation (section 13).
9. Règle d'arrêt : 3 graves neufs, elle n'arrête pas la vague 2, mais de justesse (section 1).

Tout vient des 60 sièges du paquet 1, joués sur 2ddcf9692. Les sièges Bb, Eb et Fb ont été coupés par la conduite du testeur puis rejoués : seul leur rejeu est compté.

## 1. Ce que dit la règle d'arrêt

La règle arrête tout si une vague trouve **moins de 3** graves ou bloquants neufs par paquet. Cette vague en trouve **3** pour un paquet : la vague 2 est permise, au plus juste. Comptés par cause, ils ne sont que 2, et la règle arrêterait. Elle parle de défauts, je garde donc 3.

La seconde règle arrête tout si le banc casse dans 2 discussions. Aucun siège n'a été interrompu et les auto-tests étaient verts, mais la même panne du partage a faussé 3 sièges dans 3 discussions (section 12). L'auto-test ne la voit pas.

**Ma proposition : réparer le partage du banc, avec un test rouge d'abord, avant toute vague 2.** Ensuite, la vague 2 (paquets 2 et 3, 120 sièges, environ 555 $) se décide : le chef propose, Benjamin tranche. Les 212 fonctions pas jugées restent dites telles quelles.

## 2. Graves neufs

### V1-002 : Retour pendant la création d'une vidéo rend l'écran muet

- **Ce que voit l'utilisateur** : il touche Retour pendant que la vidéo se crée. Le panneau disparaît, l'appli semble là, mais plus aucune touche ne répond. Même après la fin, la première touche est perdue.
- **Preuve** : Ab #48, écran 48 à 36 % avec « Annuler », puis des écrans vides ; #80 pour la touche perdue.
- **Rejeu** : reproduit. Après Retour, les écrans du rejeu ne montrent plus qu'un panneau vide, encore à l'écran 72 ; l'appli normale est revenue à l'écran 78.
- **Cause, lue dans le code** : `VideoSheet.kt:113-114`. Le panneau se cache d'abord, puis l'appli refuse de le fermer : il reste, invisible, et prend toutes les touches.
- **Phrase d'acceptation** : « Je fais Retour pendant la création de la vidéo : le panneau reste avec sa progression et « Annuler », qui répond. »
- **Fichiers probables** : `VideoSheet.kt`, `Windows.kt:119-153`.

### V1-001 : mettre un passage dans une case vide toutes les autres

- **Ce que voit l'utilisateur** : il pose un passage de la chanson dans une case Remix. Les autres cases, qui montraient la chanson, disent « vide ».
- **Preuve** : Ha #33.
- **Rejeu** : reproduit. Les cases E, F, G et H de « Ma chanson préférée » passent à « vuoto », comme à l'origine.
- **Cause, lue dans le code** : `Live.kt:225-226` (`remixCellEmpty`, dans project-model), utilisé par `LiveScreen.kt:1276-1277`. Dès qu'une case a un passage, toutes celles qui n'en ont pas sont dites vides. C'était voulu (LP-16), mais rien ne l'annonce.
- **Nuance** : la chanson entière continue de sonner, et un seul ↶ répare tout. C'est le moins grave des trois.
- **Phrase d'acceptation** : « Je mets un passage dans la case B : les autres cases Remix gardent la chanson, ou un message dit ce qui change. »
- **Fichiers probables** : `Live.kt`, `LiveScreen.kt`, `LiveRemixCells.kt:161` et `:201`.

### V1-003 : « Toute la chanson ici » laisse la case vide

- **Ce que voit l'utilisateur** : il touche « Toute la chanson ici » pour réparer une case. Elle affiche « vide ».
- **Preuve** : Ha #46.
- **Rejeu** : reproduit, écrans 46 et 47.
- **Cause, lue dans le code** : même cause que le précédent. Le bouton retire seulement le passage (`LiveRemixCells.kt:182`, appelé par `LiveRemixCellMenu.kt:144`) ; tant qu'une autre case en a un, celle-ci redevient « vide ».
- **Phrase d'acceptation** : « Je touche « Toute la chanson ici » : la case affiche la chanson entière et la joue. »
- **Fichiers probables** : les mêmes ; un seul lot pour les deux.

## 3. Rejeux faits par le trieur

Chaque défaut marquant a été rejoué sur 2ddcf9692, avec un auto-test du banc vert pour chaque dossier de rejeux. Les gestes sont ceux du siège ; le banc les a joués sans comparer les écrans, car l'écran d'origine et celui du rejeu diffèrent sur des détails (note du banc, pack chargé plus ou moins vite). C'est donc le trieur qui a lu les écrans du rejeu. Un premier essai en comparaison stricte s'était arrêté dès les premiers gestes pour cette raison ; il ne prouve rien et n'est pas compté.

| Siège #geste | Défaut | Résultat du rejeu |
|---|---|---|
| Ab #48 | V1-002 | reproduit |
| Ha #33 | V1-001 | reproduit |
| Ha #46 | V1-003 | reproduit |
| Ie #62, #106 | V1-049 | reproduit : la musique s'arrête les deux fois à l'ouverture des sons. Cause pas trouvée. |
| Cd #7 | V1-055 | reproduit |
| Cd #39 | C18-rythme-129, connu | même écran qu'à l'origine |
| Db #44 | V1-058 | reproduit |
| Jb #106 | V1-008 | reproduit : écrans identiques à l'origine |
| Jc #148 | V1-117 | reproduit : écrans identiques à l'origine |
| Ac #76 | V1-098 | reproduit : la prise s'arrête à 16 mesures sans prévenir |
| Dd #66 | V1-028 | reproduit : le morceau tombe à « 1 mesure · 0:02 » |
| Ea #73 | V1-085 | reproduit |
| Gd #108, Jd #117 | partage sans menu | **pas reproduit** : le menu s'ouvre. C'est le banc (section 12). |
| Ic #68 | V1-059 | le réglage 96 kHz se reproduit ; le rejeu s'arrête avant l'export, donc le bilan à 48 kHz n'est pas rejoué |
| Eb #23 (rejeu #34) | V1-011 | reproduit : mêmes écrans |
| He #114 | V1-225 | mêmes écrans qu'à l'origine |
| He #55 | « Recaler sur le tempo » sans effet | mêmes écrans ; c'est le banc (section 12) |
| Df #84 | V1-012 | mêmes écrans qu'à l'origine |
| Cc #35, #71 | T17-46 et C18-live-119, connus | mêmes écrans qu'à l'origine |
| Ef #78 | C18-rythme-129, connu | mêmes écrans qu'à l'origine |

Le siège rejoue les mêmes gestes sur le même code figé, après un auto-test vert à chaque lot (361, 361 et 359 verts, 0 rouge). Quelques écrans diffèrent de l'original ailleurs, jamais aux gestes du tableau. Deux premiers essais en rejeu strict ont dérivé dès le début : écartés.

Les autres défauts des sections 4 et 5 n'ont pas été rejoués : leur preuve est l'écran du siège, et la lecture du code quand la note le dit.

## 4. Gênes neuves

Les fichiers suivis de « ? » sont supposés : trouvés en cherchant le texte de l'écran dans le code, pas prouvés.

| N° | Défaut | Preuve (siège #geste) | Phrase d’acceptation | Fichiers probables |
|---|---|---|---|---|
| V1-004 | Le menu de la carte « A · Intro » ouvre une autre partie (« E · Intro 2 ») : c'est elle qui est renommée | Be #111, Ca #59, Hb #40, Id #29 | Je touche le menu de la carte « A · Intro » : la fiche porte ce nom et renomme cette partie. | ?SessionScreen.kt:1199 ; ?PartSheet.kt |
| V1-005 | Gamme choisie, le clavier joue et enregistre quand même une note hors gamme : le verrou est éteint, plus bas. | Bd #95, Cb #20, Ge #58, Hc #20 | Je choisis une gamme : le clavier ne joue que ses notes, ou le verrou visible à côté dit qu'il est éteint. | PianoRoll.kt:1771 ; SynthScreen.kt:678 |
| V1-006 | Le message « ajouté à tes favoris » couvre les touches du clavier et « Compris » ne répond pas toujours | Bf #37, Cb #81, De #81, Hc #107 | J'ajoute un favori : le message laisse les touches libres et « Compris » le ferme du premier coup. | AppRoot.kt:265 ; RhythmViewModel.kt:1582 |
| V1-007 | ▶ de Pad Live lance aussi des pads éteints, alors que l'aide promet les seuls pads allumés. | Ac #82, Cc #13, Dc #22, Fe #86 | Dans Pad Live, je touche ▶ : seuls les pads allumés jouent, les pads éteints restent éteints. | PadLiveScreen.kt:142 ; ?PadLiveController.kt |
| V1-008 | Dans un tuto tout neuf, le chapitre 15 est coché « Déjà fait ! » alors que rien n'a été fait. | Fd #68, Ja #48, Jb #106, Jc #142 | Je commence un tuto neuf : aucun chapitre n'est coché tant que je n'ai rien fait. | TutoController.kt:1187 ; TutoPanel.kt:1198 |
| V1-009 | La bulle « Ta première boucle tourne. Touche un point… » couvre les points à toucher et revient encore. | Dc #77, Fd #32, FbR #38 | Ma première boucle tourne : la bulle laisse les points visibles et ne revient plus une fois fermée. | LiveScreen.kt:1230 |
| V1-010 | Après « Dupliquer », la copie est rangée hors de vue sans message, et on en fait une deuxième. | Eb #6, EbR #5, Ia #13 | Je touche « Dupliquer » : la copie est visible à l'écran et un message la nomme. | ProjectsScreen.kt:404 ; ProjectsViewModel.kt:244 |
| V1-011 | En gros texte, ↶ ↷ et Partager ne se voient plus dans la barre du bas. | Eb #23, EbR #34 | En gros texte, je vois en entier ↶, ↷ et Partager dans la barre du bas. | ThumbBar.kt:76 |
| V1-012 | Après un changement de tempo, la chanson importée ne suit pas : les coupes glissent de plusieurs mesures, le réglage est caché dans Sons › Remix | Df #84, He #52 | Je change le tempo : la chanson importée suit, ou un message propose tout de suite de la caler. | RhythmViewModel.kt:11135 ; RemixScreen.kt:832 |
| V1-013 | « Coller » allonge la boucle de 8 à 9 mesures sans un mot, alors que « Dupliquer » refuse. | Cb #50, Hc #69 | Je touche « Coller » au bout de la boucle : un message dit qu'elle s'allonge, ou que la place manque. | NoteEdits.kt:146 ; PianoRoll.kt:720 |
| V1-014 | Toucher la mesure 3 ne change pas « Coller mes. 4 » ; rien ne dit comment choisir la mesure. | De #49, Hc #57 | Je touche la mesure 3 : le bouton devient « Coller mes. 3 ». | PianoRoll.kt:141 ; PianoRoll.kt:173 |
| V1-015 | Toucher le message « Copie faite… Touche-la pour l'ouvrir » n'ouvre rien. | Eb #38, EbR #44 | Je touche le message « Copie faite » : la copie s'ouvre. | ProjectsViewModel.kt:373 ; ?ProjectsScreen.kt |
| V1-016 | La force est sous la grille, derrière la carte du tuto : six gestes pour l'atteindre. | Jd #191, Je #28 | J'ouvre la grille : la force se règle sans passer sous la carte du tuto, en deux gestes au plus. | ?PianoRoll.kt:829 ; ?RhythmScreen.kt:1236 |
| V1-017 | Le message de la mélodie écrite couvre l'Acid 303 et son bouton « Génère-moi un pattern ». | Fc #81, Ff #51 | « Mélodie écrite » s'affiche : l'Acid 303 et « Génère-moi un pattern » restent visibles et touchables. | AppRoot.kt:229 ; RhythmViewModel.kt:1246 |
| V1-018 | Les noms des morceaux sont coupés : l'original et ses copies se lisent pareil dans la liste. | Eb #16, EbR #25 | Dans la liste, je distingue l'original de ses copies : la fin de chaque nom est lisible. | ?ProjectsScreen.kt:404 |
| V1-019 | Le « + » d'un pad vide de Pad Live n'offre que des sons tout prêts : rien ne dit où enregistrer sa voix. | Dc #28, Fe #21 | Je touche « + » sur un pad vide de Pad Live : « Enregistrer ma voix » est proposé. | AppRoot.kt:715 ; ?PadLiveRoute.kt |
| V1-020 | La confirmation pour retirer une partie s'ouvre sous le bord de l'écran, le bouton semble mort. | Ib #62, Jd #71 | Je touche « Retirer la partie du morceau » : la confirmation apparaît en entier à l'écran, sans défiler. | PartSheet.kt:393 ; PartSheet.kt:317 |
| V1-021 | Le tuto demande d'adoucir 12 coups un par un, trois gestes chacun, et aucun coup fort ne reste. | Jc #56, Jf #56 | À l'étape d'adoucir, je règle plusieurs coups en un seul geste, et des coups forts restent dans le rythme. | TutoController.kt:1437 ; ?TutoChecks.kt |
| V1-022 | Un chapitre à 6/7 se rouvre à l'étape 1 déjà faite, pas à celle qui manque. | Jb #61, Jc #145 | Je rouvre un chapitre à 6/7 : il s'affiche directement sur l'étape qui manque. | TutoController.kt:410 ; AppRoot.kt:2505 |
| V1-023 | « Je le fais » rouvre le panneau du tuto par-dessus la case à adoucir, qui n'est pas marquée. | Ja #31, Jd #30 | Je touche « Je le fais » : le panneau se replie, et la case à adoucir est visible et marquée. | ?AppRoot.kt:2424 ; TutoController.kt:771 |
| V1-024 | Le chapitre « Les stabs de piano » crée une piste au son « Hoover ». | Jd #158, Je #76 | Au chapitre « Les stabs de piano », la piste créée porte un son de piano et je l'entends. | ?StyleRecipes.kt:1256 ; ?TutoKit.kt:141 |
| V1-025 | La visite dit qu'un appui long sur une note règle sa force, le menu n'en parle pas | Cf #103, Ge #16 | Je garde le doigt sur une note comme le dit la visite : le réglage de sa force apparaît. | GuideDialog.kt:74 ; ?PianoRoll.kt |
| V1-026 | Sur un pas de la 303, l'appui long promis pour la force change la note de basse sans le dire. | Ge #84 | J'appuie longtemps sur un pas de la 303 : sa force change, sa note reste la même. | ?AcidScreen.kt:305 ; ?AcidScreen.kt:317 |
| V1-027 | Un accord joué pendant le décompte sonne mais manque dans la prise, sans explication | Bd #24 | Je joue un accord pendant le décompte : il est dans la prise, ou un message dit qu'il n'est pas gardé. | ?RhythmViewModel.kt:9606 ; ?RecordBar.kt:271 |
| V1-028 | « + A » fait passer le morceau de 2 mesures à 1 : la voix enregistrée tombe après la fin, sans un mot | Dd #66 | Je touche « + A » : le morceau s'allonge et ma voix enregistrée s'entend toujours en entier. | SessionScreen.kt:772 ; ?RhythmViewModel.kt |
| V1-029 | « Aller aux pads » ouvre le Live sur « Briques », pas sur les pads | Dd #13 | Je touche « Aller aux pads » : les pads s'affichent, avec mon bout dessus. | WorkshopDock.kt:279 ; RemixScreen.kt:221 |
| V1-030 | « Annuler » apparaît à la place exacte de « Fermer » : le son choisi est défait par erreur. | Je #111 | Je choisis un son : « Fermer » reste à sa place et « Annuler » apparaît ailleurs. | ?AppRoot.kt ; ?SoundShelfBrowser.kt:345 |
| V1-031 | Le ↶ de la découpe est vidé dès qu'on change d'onglet. | Ed #28 | Je change d'onglet puis reviens à la découpe : ↶ défait encore mon dernier geste. | ?CutScreen.kt:125 ; ?CutModel.kt |
| V1-032 | « Arrêter et garder » ne confirme rien et la prise se range sous le bas de l'écran. | Fa #12 | Je touche « Arrêter et garder » : un message confirme la prise et elle est visible à l'écran. | AudioTracksScreen.kt:341 |
| V1-033 | La carte « Les vrais sons du style » arrive en retard et pousse les ambiances sous le doigt. | Ga #70 | La carte « Les vrais sons du style » arrive : les ambiances ne bougent pas sous mon doigt. | WizardScreen.kt:527 ; WizardScreen.kt:600 |
| V1-034 | ✕ de l'assistant ouvert depuis l'accueil affiche le dernier morceau au lieu de l'accueil | Ca #96 | J'ouvre l'assistant depuis l'accueil puis touche ✕ : je reviens à l'accueil. | AppRoot.kt:941 ; SoundLibraryViewModel.kt:1047 |
| V1-035 | L'atelier montre 28 bouts dont une vingtaine de batterie jamais demandés, dans l'ordre 1, 21, 2, 3. | Ed #40 | J'ouvre l'atelier : je vois seulement les bouts que j'ai demandés, dans l'ordre 1, 2, 3. | ?WorkshopScreen.kt ; ?CutShelfStore.kt |
| V1-036 | ← depuis l'atelier ne ramène pas à la découpe : les coches et ↶ sont perdus. | Ed #41 | Je touche ← dans l'atelier : la découpe revient avec mes coches et ↶. | WorkshopScreen.kt:123 ; ?CutScreen.kt:193 |
| V1-037 | « La chanson dépasse de 0:34 » reste affiché alors qu'elle a été coupée ou le morceau allongé. | Ec #45 | Je coupe la chanson ou j'allonge le morceau : « La chanson dépasse » disparaît. | RhythmViewModel.kt:6919 ; AppRoot.kt:1334 |
| V1-038 | « Ma bibliothèque » ne montre que les sons de la famille ouverte (1 au lieu de 2), sans le dire | Ce #46 | J'ouvre « Ma bibliothèque » : tous mes sons gardés sont là, quelle que soit la famille ouverte. | SoundShelfBrowser.kt:409 ; ?AppRoot.kt:808 |
| V1-039 | Les onglets « Voix » et « Bruitages » de la bibliothèque ne changent pas la liste et ne disent rien. | Fe #26 | Je touche « Voix » ou « Bruitages » : la liste montre ces sons, ou dit qu'il n'y en a pas. | ?LibraryScreen.kt:189 ; SoundPacks.kt:31 |
| V1-040 | Après « Enregistrer » dans la bibliothèque, le son et son dossier ne se voient plus, sans message | Ce #37 | Je touche « Enregistrer » : le son reste visible dans son dossier et un message le confirme. | ?LibraryScreen.kt:337 ; ?SoundShelfBrowser.kt:287 |
| V1-041 | Après l'écoute d'une seule partie, elle reste en boucle jusqu'à ce qu'on arrête et relance | Aa #16 | J'écoute une seule partie puis je lance le morceau : il joue en entier, sans rester en boucle. | ?RhythmViewModel.kt:4198 ; ?PlayStrip.kt:457 |
| V1-042 | « Enregistrer la note » ne répond pas quand on touche son milieu, seulement tout en haut. | Ea #51 | Je touche le milieu d'« Enregistrer la note » : la note est enregistrée. | RetoursUi.kt:308 |
| V1-043 | Les boutons de bruit sous le curseur Montée sont cachés, seul « Drop » se voit. | FbR #48 | J'ouvre la Montée : tous les boutons de bruit sont visibles sous le curseur, pas seulement « Drop ». | ?TutoPanel.kt ; ?PadLivePages.kt |
| V1-044 | La bulle « ↓ 6 de plus » couvre la case à cocher : le toucher fait défiler la liste | Da #32 | Je touche une case à cocher en bas de la liste : elle se coche, aucune bulle ne la couvre. | ?StemBoardScreen.kt ; ?CutScreen.kt:454 |
| V1-045 | « Mettre la chaîne pro » ne montre aucun changement à l'écran. | Ic #37 | Je touche « Mettre la chaîne pro » : un message ou un état visible dit qu'elle est en place. | MasterPro.kt:376 |
| V1-046 | En paysage, le champ du nom est écrasé en un trait orange : on tape à l'aveugle. | Ff #108 | En paysage, je tape un nom : je lis ce que j'écris dans un champ de taille normale. | ?NameField.kt ; ?ShareSheet.kt |
| V1-047 | « Changer la partie… » ne change que la batterie. | Ib #50 | Je choisis « Changer de partie… » : tous les instruments passent à la partie choisie, ou le menu annonce « batterie seule ». | TimelineScreen.kt:1832 |
| V1-048 | « Autres façons de commencer » s'ouvre sous le bord de l'écran, la page ne remonte pas. | Ga #2 | Je touche « Autres façons de commencer » : la page remonte et les choix sont visibles. | NewProjectPage.kt:166 |
| V1-049 | Ouvrir « Changer le son » coupe le morceau, qui ne repart pas au retour. | Ie #62-63 | J'ouvre « Changer le son » puis je reviens : le morceau joue toujours. | PadModes.kt:111 ; ?AppRoot.kt:806 |
| V1-050 | « Continuer Ma première chanson » s'affiche sans rien de commencé et repart toujours à l'étape 1. | Gc #74 | Sans rien de commencé, « Continuer » n'apparaît pas ; sinon il reprend à l'étape où j'étais. | LaunchChoice.kt:183 ; ?LaunchChoice.kt:449 |
| V1-051 | « Copier → 2 » écrase les notes de la mesure 2 sans un mot. | Fc #14 | Je touche « Copier → 2 » sur une mesure déjà remplie : un message prévient et permet d'annuler. | AcidScreen.kt:268 |
| V1-052 | Une découpe ouverte depuis un pad du kit pose le bout sur un pad du Live, le pad de départ ne change pas | Dd #44 | J'ouvre la découpe depuis un pad de batterie : le bout choisi arrive sur ce pad. | CutScreen.kt:1052 ; ?PadPick.kt:83 |
| V1-053 | « Découper » rouvre l'atelier resté ouvert avec l'ancien message au lieu de la découpe | Dd #25 | Je touche « Découper » : la découpe de la chanson s'ouvre, sans l'ancien atelier ni son message. | AppRoot.kt:4269 ; RemixScreen.kt:773 |
| V1-054 | « Monter » fait entrer la partie dans les blocs cachés de sa voisine et la coupe en deux (17 appuis pour 6 lignes) | Bc #31 | Je touche « Monter » une fois : la partie passe devant sa voisine entière, sans la couper. | PartSheet.kt:379 ; Scenes.kt:616 |
| V1-055 | ▶ d'un instrument à télécharger ne joue rien et ne dit rien | Cd #22 | Je touche ▶ sur un instrument à télécharger : un extrait joue, ou un message propose de le télécharger. | InstrumentPanel.kt:158 |
| V1-056 | Sur le Pad Live, aucun effet ne reste allumé et l'aide ne dit pas où le faire. | Gf #16 | J'ouvre l'aide de Pad Live : elle dit où garder un effet allumé. | ScreenHelp.kt:38 ; PadLiveScreen.kt:900 |
| V1-057 | Le cadenas et l'effet « À l'envers » du Live s'éteignent sans un mot après un tour dans Structure. | Gf #53 | J'allume le cadenas et « À l'envers », je vais dans Structure et reviens : ils sont encore allumés. | ?LiveFx.kt:267 ; ?LiveScreen.kt:1775 |
| V1-058 | Changer l'énergie d'une partie change aussi celle d'une autre partie, non touchée | Db #44 | Je change l'énergie d'une partie : l'énergie des autres parties affichées ne bouge pas. | PartIntents.kt:437 ; ?PartSheet.kt:259 |
| V1-059 | Le réglage annonce un fichier à 96 kHz, le bilan dit 48 kHz sans avertir (doute du testeur : moteur du banc). | Ic #68 | Je choisis 96 kHz et j'exporte : le bilan annonce 96 kHz, ou un avertissement dit pourquoi non. | ?ExportOptions.kt ; ?MixerScreen.kt:909 |
| V1-060 | La fenêtre « Pour quoi faire ? » s'ouvre sous le doigt : le toucher crée un morceau non voulu | Ad #42 | « Pour quoi faire ? » s'ouvre : mon toucher en cours ne choisit rien, aucun morceau n'est créé. | ?NewProjectPage.kt:200 |
| V1-061 | Le panneau Gamme remplit l'écran : aucune touche visible pendant l'enregistrement | Bd #93 | Pendant l'enregistrement, j'ouvre Gamme : des touches du clavier restent visibles et jouables. | SynthScreen.kt:678 ; ?SynthScreen.kt:572 |
| V1-062 | La page « Gros pads » n'a ni bouton ni voyant d'enregistrement, même pendant une prise | Ac #18 | J'ouvre « Gros pads » : le bouton d'enregistrement est là et s'allume pendant une prise. | PartyMode.kt ; PadLiveScreen.kt:1098 |
| V1-063 | La bulle « Le réglage est ici » cache « Nouvelle prise » et « Fichier son ». | Fa #99 | La bulle « Le réglage est ici » s'affiche : « Nouvelle prise » et « Fichier son » restent visibles et touchables. | GuidePanel.kt:995 ; AppRoot.kt:2690 |
| V1-064 | « Change de son pour comparer » ne propose aucun autre son dans la carte. | Ee #45 | La carte dit « Change de son pour comparer » : elle propose au moins un autre son à toucher. | ?GuideSheets.kt ; ?GuidePanel.kt |
| V1-065 | Guide ouvert, la page Partager est coupée à mi-hauteur et le vide dessous ne défile pas. | Gd #87 | Guide ouvert, je fais glisser la page Partager : elle défile jusqu'à son dernier bouton. | ?ShareSheet.kt ; ?GuidePanel.kt:246 |
| V1-066 | « ↓ La suite » de la carte du Guide ne fait rien. | Fa #83 | Je touche « ↓ La suite » dans la carte du Guide : la carte descend et montre la suite. | GuidePanel.kt:411 |
| V1-067 | Le Guide demande « Pose un rythme 14 % » sur un remix fini qui a déjà sa batterie. | Fd #48 | Mon remix a déjà sa batterie : le Guide ne demande plus « Pose un rythme ». | ?GuideStart.kt ; ?GuideAnalyzer.kt |
| V1-068 | Le bouton « Son de la mélodie » du Guide ouvre le son des accords, dans un morceau sans mélodie. | Ee #33 | Je touche « Son de la mélodie » : le son de la mélodie s'ouvre ; sans mélodie, le bouton n'est pas proposé. | ?GuideTracks.kt ; ?GuideNav.kt |
| V1-069 | ▶ « le morceau » s'arrête seul après une mesure alors que le haut affiche « en boucle ». | Ga #14 | Je touche ▶ « le morceau » : il joue en boucle tant que le haut affiche « en boucle ». | ?PlayStrip.kt:385 ; ?RhythmViewModel.kt:10635 |
| V1-070 | Quatre gros boutons fixes réduisent la liste des morceaux à une bande en bas de l'écran. | Eb #2 | J'ouvre mes projets : la liste occupe au moins la moitié de l'écran. | ProjectsScreen.kt:182 |
| V1-071 | Tourner « Coupure » ou « Env. » ramène la liste des sons à « Classiques » et fait descendre les boutons. | Fc #27 | Je tourne « Coupure » ou « Env. » : la liste des sons et les boutons restent en place. | AcidScreen.kt:423 |
| V1-072 | « Mes pistes » s'ouvre sans aucune piste, alors que Partager y envoie pour la voix coupée. | Fd #76 | Depuis Partager, j'ouvre « Mes pistes » : la voix y est, ou un message dit où la trouver. | AppSpaces.kt:605 ; AppRoot.kt:5421 |
| V1-073 | Le message et la barre de sélection cachent la rangée de tuiles qu'on vient de cocher | Ad #23 | Je coche une tuile en bas : elle reste visible au-dessus du message et de la barre. | StemBoardScreen.kt:695 |
| V1-074 | Le message « La chanson dépasse… » couvre « Début », « Refrain » et « Découper » jusqu'à « Compris ». | He #27 | « La chanson dépasse… » s'affiche : « Début », « Refrain » et « Découper » restent touchables. | AppRoot.kt:229 ; RhythmViewModel.kt:6919 |
| V1-075 | À chaque message, la grille de Pad Live rétrécit et les pads se décalent sous le doigt | Cc #10 | Un message apparaît dans Pad Live : les pads gardent leur taille et leur place. | PadLiveScreen.kt:1144 ; PadLiveScreen.kt:508 |
| V1-076 | Le message « Mélodie écrite… » reste après Annuler, et un second Annuler défait autre chose. | Fc #78 | Je touche Annuler après « Mélodie écrite » : la mélodie part et le message disparaît avec elle. | RhythmViewModel.kt:1246 ; ?AppRoot.kt:229 |
| V1-077 | Un message apparaît et pousse les boutons : « Sur un pad » reçoit le toucher à côté | Da #16 | Un message apparaît : « Sur un pad » reste à sa place et reçoit mon toucher. | StemBoardScreen.kt:695 ; ?CutScreen.kt:1052 |
| V1-078 | « Mettre dans mon projet » ouvre la page au milieu de réglages sans titre, pas en haut de la chanson posée. | Fd #21 | Je touche « Mettre dans mon projet » : la page s'ouvre en haut de la chanson posée, titre visible. | SongImportSheet.kt:154 ; ?RemixScreen.kt:773 |
| V1-079 | L'enregistrement part tout de suite, sans laisser choisir l'endroit du morceau. | Fa #6 | Je touche Micro : je choisis d'abord l'endroit du morceau, puis je lance l'enregistrement. | ?AudioTracksScreen.kt:274 ; ?AppRoot.kt:1747 |
| V1-080 | La voix enregistrée au micro sur un pad tourne en boucle sans fin, sans que rien ne l'annonce. | Fe #44 | J'enregistre ma voix sur un pad : elle joue une fois, ou l'écran annonce « en boucle » avec le choix. | ?PadLiveController.kt:105 ; ?PadModes.kt |
| V1-081 | Le mini clavier fermé se rouvre tout seul à la lecture et couvre le réglage en cours | De #24 | Je ferme le mini clavier puis je lance la lecture : il reste fermé. | SynthScreen.kt:514 ; FloatingKeyboard.kt:63 |
| V1-082 | Toucher le bas du bouton orange du modèle ferme la fenêtre (un « Plus tard » invisible prend le toucher). | Fd #11 | Je touche le bas du bouton orange du modèle : le modèle se télécharge, la fenêtre reste ouverte. | ?RemixFromHome.kt:234 ; ?RemixScreen.kt:625 |
| V1-083 | L'assistant propose pour un morceau neuf le nom du morceau précédent. | Hb #52 | Je crée un morceau neuf avec l'assistant : le nom proposé est nouveau, pas celui du précédent. | ?WizardScreen.kt ; ?SoundLibraryViewModel.kt:1047 |
| V1-084 | La note d'origine du son passe seule de A#3 à A#4 quand on pose la première note, sans message. | Ef #37 | Je pose la première note : la note d'origine du son ne change pas, ou un message l'annonce. | Tracks.kt:278 ; Tracks.kt:300 |
| V1-085 | La note en cours d'écriture disparaît sans avertissement quand le panneau de notes se ferme. | Ea #73 | Je ferme le panneau de notes en pleine phrase : à la réouverture, mon texte est encore là. | RetoursUi.kt:287 |
| V1-086 | « Extraire la voix d'une chanson » rouvre le projet déjà commencé au lieu d'un nouveau morceau | Bb #81 | Je touche « Extraire la voix d'une chanson » : un morceau neuf s'ouvre, l'ancien reste intact. | NewProjectPage.kt:425 ; AppRoot.kt:2010 |
| V1-087 | « Quoi de neuf » reste tout en français, ponctuation du mauvais côté, dans l'appli en arabe. | Ea #29 | Appli en arabe, j'ouvre « Quoi de neuf » : le texte est en arabe, ponctuation du bon côté. | RecetteModel.kt:43 ; RecetteScreen.kt:69 |
| V1-088 | En lettres 200 %, les noms des onglets du bas deviennent des points illisibles après le chapitre 7. | Jf #142 | En lettres 200 %, je lis le nom de chaque onglet du bas. | Spaces.kt:199 |
| V1-089 | L'outil de la grille repasse en « Dessiner » sans le dire et la note touchée est effacée. | Ge #19 | Je choisis un outil de la grille : il reste choisi, et toucher une note ne l'efface pas. | PianoRoll.kt:470 |
| V1-090 | Aucun chemin visible pour envoyer un son de la batterie vers un pad du Live | Dc #66 | J'ouvre la fiche d'un pad de batterie : un bouton l'envoie vers un pad du Live. | KitAndPadSheets.kt ; ?LivePadsCard.kt:232 |
| V1-091 | La page Partager annonce « ↓ La suite » mais ne descend pas quand on glisse. | Ee #100 | Je fais glisser la page Partager : elle descend et montre la suite. | ShareSheet.kt:779 |
| V1-092 | Le bouton « Génère-moi un pattern » glisse hors de l'écran. | Fc #5 | « Génère-moi un pattern » reste visible en entier à l'écran pendant que je règle la 303. | AcidScreen.kt:166 |
| V1-093 | En mode Simple, impossible de choisir les parties où joue une piste ; rien ne dit de passer en Pro. | Id #32 | En mode Simple, j'ouvre une piste : je choisis les parties où elle joue, ou un mot m'envoie vers le mode Pro. | ?TrackSheet.kt:149 ; ?AppSpaces.kt:728 |
| V1-094 | « Plus » ouvert, « Tout couper » et « Enregistrer » sortent de l'écran. | Hf #23 | J'ouvre « Plus » dans Pad Live : « Tout couper » et « Enregistrer » restent visibles en entier. | PadLiveScreen.kt:389 ; PadLiveScreen.kt:577 |
| V1-095 | En Pro, l'onglet « Plus » rouvre les réglages laissés avant au lieu de son menu | Ba #46 | En Pro, je touche l'onglet « Plus » : son menu s'ouvre, même si j'avais laissé une page de réglages ouverte. | ?AppSpaces.kt:287 ; ?AppRoot.kt |
| V1-096 | « Prêt : l'enregistrement part au prochain lancement », mais il part seul en touchant « Notes ». | Ha #55 | Enregistrement prêt, je touche « Notes » : rien ne part ; il démarre seulement quand je lance une case. | LiveScreen.kt:966 ; ?RhythmViewModel.kt |
| V1-097 | « Garder » en fin de prise ne dit ni que la mélodie est gardée ni où elle est. | Gc #23 | Je touche « Garder » : un message dit que la mélodie est gardée et sur quelle piste la retrouver. | ?RhythmViewModel.kt:2843 ; ?RecordBar.kt |
| V1-098 | L'enregistrement du Live s'arrête seul à 16 mesures sans prévenir : un set d'une minute est coupé | Ac #76 | J'enregistre un set d'une minute : il est gardé en entier, ou un message m'annonce la limite avant l'arrêt. | PlayedTake.kt:255 ; PlayedTake.kt:126 |
| V1-099 | La rangée des coupes et ↶ monte ou descend selon le message du bas : on touche à côté. | Ed #38 | Un message s'affiche en bas : la rangée des coupes et ↶ restent exactement à la même place. | CutScreen.kt:984 ; CutScreen.kt:730 |
| V1-100 | Hors plein écran, panneau ouvert, les rangées A à F sont réduites à un filet et la lettre de la partie est coupée. | FbR #79 | Hors plein écran, panneau ouvert : chaque rangée de A à F reste assez haute pour lire sa lettre en entier. | ?LiveScreen.kt:1775 ; ?LiveGridLook.kt |
| V1-101 | ▶ part de la mesure 13 et « Depuis ma prise » est caché sous l'écran : on n'entend pas sa prise. | Fa #16 | Après une prise, « Depuis ma prise » est visible sans défiler ; je le touche : j'entends ma prise. | AudioTracksScreen.kt:653 ; RhythmViewModel.kt:2214 |
| V1-102 | « Restaurer » ne dit rien et le morceau revient hors de vue. | EbR #18 | Je touche « Restaurer » : un message dit que le morceau est revenu, et sa carte apparaît à l'écran. | ProjectsViewModel.kt:401 ; ProjectsScreen.kt:466 |
| V1-103 | « Retirer du morceau » est tout en bas, après cinq longs défilements | Da #89 | J'ouvre la chanson du morceau : « Retirer du morceau » est visible en un défilement au plus. | RemixScreen.kt:922 |
| V1-104 | Le retour depuis un pack ferme tout le choix de son au lieu de rendre la liste des dossiers. | Ie #61, Ie #67 | Dans un pack de sons, je fais retour : la liste des dossiers réapparaît, le choix du son reste ouvert. | SoundShelfBrowser.kt:484 ; AppRoot.kt:5338 |
| V1-105 | La séparation finit sans aucun message : l'accueil ne dit pas que la chanson est prête | BbR #19 | La séparation se termine : un message sur l'accueil dit que la chanson est prête et permet de l'ouvrir. | ?SeparationService.kt ; ?LaunchChoice.kt:611 |
| V1-106 | Pour trouver un style, il faut ouvrir les familles une à une : aucune recherche | Af #6 | Au choix du style, je tape un nom dans la recherche : le style apparaît sans ouvrir de famille. | StyleFamilies.kt:61 ; WizardScreen.kt:349 |
| V1-107 | Supprimer une chanson est refusé parce qu'un morceau à la corbeille s'en sert, sans dire comment faire | Da #100 | Je supprime une chanson utilisée par un morceau à la corbeille : le message le dit et explique comment la libérer. | RemixScreen.kt:1067 ; RemixScreen.kt:1075 |
| V1-108 | Supprimer une partie fait passer sur C · Drop au lieu de revenir sur Break, sans message. | Ff #82 | Je supprime une partie : la partie voisine s'affiche, et un message dit laquelle a été retirée. | RhythmViewModel.kt:4089 ; ?PartSheet.kt:393 |
| V1-109 | Dans le tableau des pistes, le titre, le nom de la chanson et le passage choisi sont coupés (« T… », « M… »). | Fd #27 | Dans le tableau des pistes, le titre, le nom de la chanson et le passage choisi se lisent en entier. | StemBoardScreen.kt:257 |
| V1-110 | Dans « Découper la chanson », toucher le tempo ne fait rien, puis le panneau s'ouvre en quittant l'écran. | He #49 | Dans « Découper la chanson », je touche le tempo : son panneau s'ouvre aussitôt, sur cet écran. | CutScreen.kt:584 ; ?UnderTopBar.kt:83 |
| V1-111 | En revenant sur la ligne du temps, le zoom et la position sont perdus | Df #57 | Je quitte la ligne du temps puis j'y reviens : le zoom et la position sont les mêmes. | TimelineScreen.kt:609 ; TimelineScreen.kt:419 |
| V1-112 | Le bandeau conseille ■ pour un break, mais « ■ Tout » termine la prise. | FbR #37 | Pendant une prise, je touche « ■ Tout » : la musique se coupe et l'enregistrement continue, comme le bandeau le conseille. | LiveScreen.kt:891 ; RhythmViewModel.kt:4740 |
| V1-113 | « Tout remettre » laisse Égaliseur, Brillant et Espace réglés sans le dire. | Gf #69 | Je touche « Tout remettre » : Égaliseur, Brillant et Espace reviennent aussi à zéro, ou un mot dit qu'ils restent. | RhythmViewModel.kt:5132 ; LiveFx.kt:77 |
| V1-114 | « Y aller » laisse « + B · Intro » caché sous le panneau du tuto : j'ajoute la mauvaise partie. | Jf #155 | Je touche « Y aller » : « + B · Intro » est entièrement visible, au-dessus du panneau du tuto. | TutoPanel.kt:820 ; ?AppRoot.kt:2424 |
| V1-115 | « Bravo, réussi ! » pour le chapitre du partage avec un morceau vide. | Ja #72 | Avec un morceau vide, le chapitre du partage reste à faire : « Bravo » n'apparaît qu'avec un vrai morceau. | TutoController.kt:186 ; TutoPanel.kt:1454 |
| V1-116 | Changer de mode ne change pas le niveau du tuto : appli en Pro, tuto en Facile, et l'inverse. | Jd #202 | Je change de mode, Simple ou Pro : le tuto affiche le niveau qui correspond. | TutoController.kt:395 ; AppRoot.kt:1062 |
| V1-117 | Le tuto dit « pad du shaker » mais attend « Hi-hat » : remplir le vrai pad Shaker ne valide rien (pareil pour bois et congas). | Jc #148 | Le tuto demande le pad du shaker : je remplis le pad Shaker, l'étape est validée. Pareil pour bois et congas. | TutoChecks.kt:360 ; TutoCourse.kt:100 |
| V1-118 | L'étape rappelée à la fin s'ouvre sur « Drop » : le Charley du Groove reste non corrigé. | Jf #198 | Je reprends l'étape rappelée à la fin : la partie à corriger s'ouvre, ici Groove, avec le Charley visible. | TutoController.kt:517 ; TutoController.kt:410 |
| V1-119 | « Y aller » entoure « Génère-moi un pattern » et laisse les cases à écrire hors de vue. | Jb #72 | Je touche « Y aller » : les cases à écrire sont visibles et entourées. | TutoController.kt:517 ; ?AcidScreen.kt:166 |
| V1-120 | « Voir » ouvre la grille de l'Acid 303 au lieu du pad où la voix vient d'être posée. | Fd #32 | Je pose la voix sur un pad puis je touche « Voir » : ce pad apparaît, choisi. | CutScreen.kt:1013 ; ?StemBoardRouter.kt |
| V1-121 | Aucun outil ne remet en rythme une prise au micro, et rien ne le dit. | Gb #48 | Après une prise au micro, un bouton la remet en rythme, ou un mot explique comment la recaler. | AudioTracksScreen.kt:576 |
| V1-122 | Le volume général du Mix ne se voit pas tant que les courbes ne sont pas repliées. | Ic #4 | J'ouvre le Mix : le volume général est visible, même avec les courbes ouvertes. | MixerScreen.kt:709 ; ?AutomationCard.kt |

## 5. Détails neufs

| N° | Défaut | Preuve (siège #geste) | Phrase d’acceptation | Fichiers probables |
|---|---|---|---|---|
| V1-123 | L'aide cite « Enregistrer la chanson en .zip », mais le bouton s'appelle « Partager la chanson (.zip) ». | Ae #126, Ec #67, Ia #86 | L'aide cite le bouton du .zip : le même nom, mot pour mot, est écrit sur le bouton. | ?ScreenHelp.kt ; ?AppRoot.kt:1187 |
| V1-124 | Le nom du pad est coupé (« Loop di c… ») et son mode réduit à une lettre (le mode seul : C18-langues-03). | Cf #35, Gf #59, Hf #1 | Je regarde un pad : son nom et son mode se lisent en mots entiers. | PadLiveScreen.kt:710, PadLiveScreen.kt:864 |
| V1-125 | L'aide place ⋮ en haut avec Live et Remix, mais il est en bas et son menu ne les contient pas. | Ee #88, Ee #87, Hb #33, Hb #35, Ia #94 | Je lis la visite : elle place ⋮ là où il est et cite seulement ce que son menu contient. | GuideDialog.kt:104, FrenchWords.kt:29 |
| V1-126 | Le chiffre du décompte change sans explication, pris pour un nombre de mesures | Ba #8, Cf #13 | Le décompte démarre : le mot « Décompte » accompagne le chiffre. | ?PlayStrip.kt ; ?TopBar.kt |
| V1-127 | La copie d'une copie s'appelle « Mon premier rythme ( (avant la séance) » : parenthèse ouverte et mot perdu. | Eb #37, EbR #43 | Je copie une copie : son nom garde ses mots entiers et ses parenthèses fermées. | ProjectCatalog.kt:464, DefaultNames.kt:85 |
| V1-128 | Le message cite la piste « Pads live » en anglais alors que l'écran a un nom traduit | Ac #50, Dc #99 | Appli dans une autre langue : le message nomme la piste avec le même nom que l'écran. | DefaultNames.kt:24, LiveScreen.kt:852 |
| V1-129 | La consigne du kick est coupée, et la déplier cache la deuxième rangée de cases. | Ja #23, Jf #5 | La consigne du kick se lit en entier et les deux rangées de cases restent visibles. | ?TutoPanel.kt |
| V1-130 | Sous « Bravo », « Étape passée sans la faire » parle de l'étape d'avant. | Jb #47, Jf #69 | Je réussis une étape : sous « Bravo », le texte parle de cette étape seulement. | TutoController.kt:485, TutoPanel.kt:1190 |
| V1-131 | Après « Recommencer », le message nomme l'ancien morceau alors que je suis dans le nouveau. | Ja #54, Jd #127 | Je recommence le tuto : le message nomme le nouveau morceau, celui affiché en haut. | ?TutoPanel.kt:2293, ?ProjectsViewModel.kt:222 |
| V1-132 | Le curseur de volume du pad n'affiche aucun chiffre | Cb #57, Dc #11 | Je bouge le volume du pad : son pourcentage s'affiche à côté. | ?LivePadsCard.kt:290, KitAndPadSheets.kt:297 |
| V1-133 | Les accords sont écrits plus haut dans la page, sans message | De #18 | J'applique des accords : un message dit qu'ils sont écrits, et la page les montre. | RhythmViewModel.kt:11627 ; SongChords.kt:128 |
| V1-134 | Le texte d'une case Acid 303 passe sur deux lignes et déborde. | Jb #73 | Dans la grille Acid 303, chaque texte tient dans sa case, sur une seule ligne. | ?AcidScreen.kt |
| V1-135 | Ajouter « Acid 303 » ramène à la page déjà là, sans dire qu'elle existe déjà. | Fc #42 | J'ajoute « Acid 303 » alors qu'elle existe : un message dit qu'elle est déjà là, et sa page s'ouvre. | AppRoot.kt:2187 ; TrackBar.kt:299 |
| V1-136 | Le Live envoie vers « Sons › Acid 303 », mais cette piste n'y est pas tant qu'on ne l'a pas ajoutée. | Ha #65 | Le Live m'envoie écrire une ligne 303 : un bouton m'y amène, même si la piste n'est pas encore ajoutée. | LiveAcid.kt:82 |
| V1-137 | En polonais, « Annuler » est « Anuluj » au bandeau et « Cofnij » ailleurs. | Ia #34 | En polonais, le même geste d'annulation porte le même mot partout, au bandeau comme ailleurs. | home.json:22 (pl) ; nav.json:155 (pl) |
| V1-138 | Après avoir annulé la suppression d'une piste, le message dit « Annulé : de mix », comme pour un volume | Aa #33 | J'annule la suppression d'une piste : le message dit que la piste est revenue. | RhythmViewModel.kt:13122 ; RhythmViewModel.kt:11266 |
| V1-139 | La carte de téléchargement disparaît sous le doigt et « Annuler » choisit une ambiance. | If #15 | Je touche « Annuler » pendant un téléchargement : il s'arrête, et rien d'autre n'est choisi sous mon doigt. | WizardScreen.kt:541 ; ?WizardScreen.kt:534 |
| V1-140 | L'appui long sur un pad plein écran, pour le régler, joue aussi le son | Dc #47 | En plein écran, je garde le doigt sur un pad : ses réglages s'ouvrent sans jouer le son. | ?LivePadsFullScreen.kt ; ?PadLiveScreen.kt:790 |
| V1-141 | Un vide d'un quart d'écran sépare le titre de l'assistant du texte. | If #2 | J'ouvre l'assistant : le texte suit le titre de près, sans grand vide. | WizardScreen.kt:200 ; ?WizardScreen.kt:341 |
| V1-142 | De retour aux styles, le groupe de mon choix est fermé et un autre est ouvert. | If #52 | Je reviens aux styles : le groupe de mon choix est ouvert et mon style est visible. | WizardScreen.kt:349 ; StyleFamilies.kt:61 |
| V1-143 | Au partage, « Tout est prêt » alors que l'écoute est restée sur « B · sans le master ». | Ic #46 | Je partage en écoutant encore « B · sans le master » : la vérification me le signale. | ShareSheet.kt:658 ; MasterPro.kt:387 |
| V1-144 | Le pad affiche « FX » après un simple réglage de volume et de place, alors qu'aucun effet n'est posé | Bf #80 | Je change seulement le volume et la place d'un pad : « FX » n'apparaît pas dessus. | Project.kt:940 ; RhythmScreen.kt:473 |
| V1-145 | Une barre d'outils apparaît, descend la grille et pousse la ligne « Force » hors de l'écran | Cb #47 | La barre d'outils apparaît : la grille reste en place et la ligne « Force » reste visible. | ?PianoRoll.kt |
| V1-146 | Le bilan d'une version sans limiteur dit en orange « plus doux que la cible », comme un raté. | Ic #77 | J'exporte sans limiteur : le bilan dit que c'est normal, sans avertissement orange. | ExportBilan.kt:120 ; MasterLoudness.kt:340 |
| V1-147 | « Dans le morceau » pose le bout à la mesure 1 sans demander où. | He #50 | Je touche « Dans le morceau » : l'appli me demande où poser le bout avant de le placer. | CutScreen.kt:1056 ; StemBoardRouter.kt:281 |
| V1-148 | « Plus tard », « Passer » et « Ne plus proposer » sont cachés au bas d'une petite carte à faire glisser. | Gc #34 | Une carte de conseil s'ouvre : « Plus tard », « Passer » et « Ne plus proposer » sont visibles sans défiler. | GuidePanel.kt:667 ; GuidePanel.kt:671 |
| V1-149 | « Chargement des courbes… » s'écrit par-dessus les noms des pistes. | Fd #27 | Pendant « Chargement des courbes… », les noms des pistes restent lisibles, sans texte par-dessus. | StemBoardScreen.kt:523 |
| V1-150 | En coréen, le pad reste « Clap (pad 16) » en anglais, répété dans le titre. | Ie #88 | En coréen, le nom du pad Clap s'affiche en coréen, une seule fois. | ?DefaultNames.kt:62 ; ?DrumKitInfo.kt:11 |
| V1-151 | Dans le Live, les touches noires du clavier couvrent les blanches et coupent « Do ». | Ha #61 | Dans le Live, les touches blanches restent faciles à toucher et « Do » se lit en entier. | SynthScreen.kt:1013 ; ?FloatingKeyboard.kt |
| V1-152 | Un conseil dit que la basse « passe les vingt règles de la mélodie », sans dire lesquelles ni quoi faire. | Gc #41 | Le conseil sur la basse dit en mots simples ce qui va bien et ce que je peux faire. | GuideAnalyzer.kt:566 |
| V1-153 | En polonais, la deuxième copie s'appelle « (copie 2) », en français. | Ia #17 | En polonais, je copie deux fois un morceau : le nom de la deuxième copie est aussi en polonais. | ProjectCatalog.kt:410 ; DefaultNames.kt:82 |
| V1-154 | « Copier → 2 » copie la mesure sans rien montrer. | Jb #88 | Je touche « Copier → 2 » : un message dit que la mesure est copiée, et la mesure 2 s'affiche. | AcidScreen.kt:268 |
| V1-155 | Après la suppression, « Annuler » et « OK » ne disent pas si c'est déjà fait | Da #97 | Je supprime un morceau : le message dit qu'il est à la corbeille, et un bouton propose de le remettre. | ?ProjectsScreen.kt ; ProjectsViewModel.kt:293 |
| V1-156 | La case marquée « 2 » ouvre un panneau « Coup 5 » : on croit s'être trompé | Cf #19 | Je garde le doigt sur la case marquée « 2 » : le titre du panneau dit « Temps 2 ». | RhythmScreen.kt:1448 |
| V1-157 | « Couper la partie » est gris sans dire pourquoi. | Ib #48 | « Couper la partie » est gris : une ligne dessous dit pourquoi et quoi faire. | TimelineScreen.kt:1851 |
| V1-158 | Toucher la courbe du son coche parfois aussi un bout. | Ed #30 | Je touche la courbe du son : la lecture se place là, et aucun bout ne se coche. | CutWave.kt:173 ; ?CutScreen.kt:899 |
| V1-159 | Le morceau de l'assistant démarre à la mesure 57 sur 176, sans explication. | Hb #19 | L'assistant crée mon morceau : la lecture démarre à la mesure 1, ou un mot dit pourquoi elle part ailleurs. | ?AppRoot.kt:2861 ; ?SoundLibraryViewModel.kt |
| V1-160 | La fiche de la batterie n'a ni « Renommer » ni « Supprimer la piste », sans explication. | Gd #69 | J'ouvre la fiche de la batterie : une ligne explique pourquoi on ne peut ni la renommer ni la supprimer. | AppSpaces.kt:728 ; AppSpaces.kt:749 |
| V1-161 | « Durée fixée (conseillée ou Live) » ne se comprend pas | Be #27 | L'aide des répétitions dit en mots simples pourquoi les boutons − et + sont gris. | SessionScreen.kt:668 |
| V1-162 | Deux durées pour le même choix : « environ 2 min 20 » et « environ 3 minutes ». | Ee #19 | Je choisis une longueur de morceau : une seule durée s'affiche, la même partout. | WizardScreen.kt:1031 ; WizardScreen.kt:1046 |
| V1-163 | Le message d'échec d'écoute apparaît plus tard sur « Fais-moi un morceau », où rien n'a été écouté | Cd #56 | Une écoute échoue : le message apparaît tout de suite, sur la page où j'ai touché ▶, et nulle part ailleurs. | SoundLibraryViewModel.kt:531 ; ?WizardScreen.kt:313 |
| V1-164 | Quand un seul tambour joue, la liste des pistes n'en dit rien. | Gd #70 | Un seul tambour joue : la liste des pistes dit lequel est écouté seul. | ?AppSpaces.kt ; ?AloneListen.kt |
| V1-165 | Depuis Voix, ● enregistre au micro sans poser la question « Que veux-tu enregistrer ? ». | Gb #49 | Dans Voix, je touche ● : « Que veux-tu enregistrer ? » s'affiche, ou l'écran annonce clairement le micro avant de partir. | AppRoot.kt:2874 ; RecordChoice.kt:54 |
| V1-166 | Un sifflet gardé est rangé tout seul dans « Kicks » | Ce #29 | Je garde un sifflet : l'appli ne le range pas dans « Kicks » et me laisse choisir sa famille. | ?MySoundLibrary.kt ; ?SoundBrowser.kt:221 |
| V1-167 | En modifiant un son, la famille où il est rangé n'est pas visible dans la rangée | Ce #70 | Je modifie un son : sa famille est déjà choisie et visible dans la rangée. | ?LibraryScreen.kt ; ?MySoundLibrary.kt |
| V1-168 | Ôter un favori ne donne ni message ni « Annuler ». | Ie #102 | J'ôte un favori : un message le dit et propose « Annuler ». | ?SoundLibraryViewModel.kt ; AppRoot.kt:262 |
| V1-169 | Fermer le panneau du son d'un pad m'amène dans Rythme au lieu du Clavier où j'étais. | Gc #31 | Dans Clavier, je ferme le panneau du son d'un pad : je reste dans Clavier. | ?AppRoot.kt:5338 |
| V1-170 | Glisser pour remonter la liste ferme la feuille de partage. | Ic #96 | Dans la feuille de partage, je glisse pour remonter la liste : la feuille reste ouverte. | ?ShareSheet.kt |
| V1-171 | La flèche au bout des onglets de pistes ne fait rien au toucher | De #37 | Je touche la flèche au bout des onglets de pistes : la rangée avance et montre les pistes suivantes. | TrackBar.kt:343 |
| V1-172 | Sur la ligne B, « × 1 » n'est plus aligné entre − et +. | If #40 | Sur chaque ligne de partie, B comprise, « × 1 » est aligné entre − et +. | ?WizardScreen.kt:1078 ; ?SessionScreen.kt:668 |
| V1-173 | Le fondu choisi n'est pas dessiné sur la ligne du temps | Df #44 | Je règle un fondu : la ligne du temps le dessine sur le bloc, au début ou à la fin. | TimelineScreen.kt:1769 ; ?AudioTracksScreen.kt:660 |
| V1-174 | « Fort » est déjà le maximum : pour accentuer un coup il faut baisser tous les autres | Cf #20 | Je pose un coup puis je choisis « Fort » : il devient plus fort que les coups voisins. | RhythmScreen.kt:1456 |
| V1-175 | Gabber (175 BPM) est dit « le plus rapide » alors qu'Acidcore est à 185 | Ca #9 | La description de Gabber ne dit plus « le plus rapide » tant qu'un autre style va plus vite. | StyleRecipes.kt:777 |
| V1-176 | « Gamme et accords » est trois défilements sous la grille, sans raccourci. | Ge #49 | Depuis la grille des notes, un bouton visible m'amène à « Gamme et accords » en une touche. | SynthScreen.kt:376 |
| V1-177 | L'interrupteur « Le morceau garde son nom » est éteint tout en disant que le nom est gardé. | Ga #54 | L'interrupteur du nom dit ce qu'il fait : allumé, le morceau est renommé ; éteint, il garde son nom. | ShareSheet.kt:544 ; ShareSheet.kt:550 |
| V1-178 | « grave ↔ aigu » montre une flèche horizontale, alors que l'aide dit de monter le doigt. | FbR #5 | « grave ↔ aigu » : je glisse dans le sens de la flèche, le son change, et l'aide dit le même sens. | PadLiveScreen.kt:906 ; ?LiveFx.kt |
| V1-179 | Le Guide reste sur « Change un son » jusqu'à la fin du premier morceau, seul le pourcentage monte | Af #34 | Je change un son : le Guide coche « Change un son » et passe à la suite. | GuideStart.kt:29 ; GuideState.kt:51 |
| V1-180 | En texte 200 %, le compte « 0/6 » du Guide est cassé sur deux lignes ou collé au nom. | Gc #104 | En texte 200 %, « 0/6 » reste sur une ligne, séparé du nom. | GuidePanel.kt:935 |
| V1-181 | Le nom du son s'affiche avec des guillemets français dans des guillemets coréens. | Ef #20 | En coréen, le nom du son s'affiche avec une seule paire de guillemets. | ?I18n.kt ; ?WizardScreen.kt:163 |
| V1-182 | Chanson dépliée, le haut-parleur est écrasé en deux traits illisibles | Df #27 | Chanson dépliée, chaque haut-parleur se reconnaît, entier et non écrasé. | TimelineScreen.kt:1154 ; ?TimelineScreen.kt:1077 |
| V1-183 | L'interrupteur éteint « La chanson garde son nom… » se lit comme un fait, alors que le fichier aura un autre nom. | Ff #93 | Interrupteur éteint : la phrase dit que seul le fichier prend le nouveau nom, et que la chanson garde le sien. | ShareSheet.kt:544 ; ?ShareSheet.kt:550 |
| V1-184 | Le morceau commence par « Intro 2 », « Intro » vient après | Ca #33 | J'ouvre le morceau : la première partie s'appelle « Intro » et « Intro 2 » vient après. | ?SongSections.kt:76, ?Scenes.kt:51 |
| V1-185 | L'extrait de la leçon continue plusieurs secondes sur l'accueil, sans bouton pour l'arrêter. | Hb #92 | Je quitte la leçon pendant l'extrait : le son s'arrête aussitôt sur l'accueil. | ?TutoController.kt:1039, ?LaunchChoice.kt:340 |
| V1-186 | ▶ « le morceau » part du milieu (mesure 33) sans le dire | Bc #61 | Je touche ▶ « le morceau » : la barre écrit la mesure de départ avant de jouer. | ?PlayStrip.kt:101, ?TopBar.kt:638 |
| V1-187 | Les sons s'appellent « 808 1 » à « 808 40 » : 23 gestes sans savoir s'il y a un clap. | Ie #48 | J'ouvre la liste des 808 : chaque son porte un mot qui le décrit, et les claps ont leur rangée. | ?SoundShelfBrowser.kt:121, ?SoundShelfBrowser.kt:497 |
| V1-188 | La liste « Ajouter » remonte après chaque partie ajoutée. | Jf #163 | J'ajoute une partie : la liste « Ajouter » reste à la même hauteur. | ?SessionScreen.kt:777 |
| V1-189 | L'écran Live n'affiche pas le badge de mode présent sur les autres écrans. | Ea #16 | J'ouvre le Live : le badge du mode s'affiche comme sur les autres écrans. | ?LiveScreen.kt:602, ?ModeChoice.kt:373 |
| V1-190 | Quand le nom du pad prend deux lignes, « 4 mesures » est rogné | Dc #53 | Un pad a un nom sur deux lignes : « 4 mesures » se lit en entier dessous. | ?PadLiveScreen.kt:710 |
| V1-191 | « Enregistrer ma mélodie » crée une seconde piste sans demander, celle choisie reste vide. | Hc #16 | Je touche « Enregistrer ma mélodie » : ma prise arrive sur la piste choisie, ou l'appli demande laquelle. | RhythmViewModel.kt:1172, ?RecordBar.kt:412 |
| V1-192 | Redemander une mélodie crée une piste « Mélodie 2 » au dessin identique à la première, sans rien en dire. | Fc #77 | Je redemande une mélodie : la nouvelle a un dessin différent, ou un message dit qu'elle est identique. | ?GenerateViewModel.kt, ?MelodyBuilder.kt |
| V1-193 | Dans Mes fichiers, une vidéo d'une autre durée est dite « ancienne version », sans la partie ni la durée | Ab #94 | J'ouvre Mes fichiers : chaque vidéo affiche sa partie et sa durée. | MyExports.kt:246, MyExports.kt:103 |
| V1-194 | Dans Structure, « 16 mes. » est tranché à droite. | Jb #138 | J'ouvre Structure : « 16 mes. » se lit en entier à droite. | ?SessionScreen.kt:929, Plurals.kt:7 |
| V1-195 | Le message de suppression est coupé avant « corbeille (30 jours) ». | Eb #43 | Je supprime un morceau : le message se lit en entier, jusqu'à « corbeille (30 jours) ». | ProjectsScreen.kt:231 |
| V1-196 | Le message « … est dans ta bibliothèque » revient pour un son qu'on vient de supprimer | Ce #77 | Je supprime un son gardé : le message « est dans ta bibliothèque » disparaît et ne revient plus. | MySoundLibrary.kt:94, ?LibraryScreen.kt:522 |
| V1-197 | Le micro d'un pad enregistre aussitôt, sans décompte ni confirmation à la fin | Dc #49 | Je touche le micro d'un pad : un décompte s'affiche, puis un message confirme la prise à la fin. | ?RhythmViewModel.kt:2324, ?KitAndPadSheets.kt:265 |
| V1-198 | Sur tablette, la pastille du mode est coupée malgré la place. | Jd #193 | Sur tablette, la pastille du mode montre son mot en entier. | ModeChoice.kt:384, TopBar.kt:244 |
| V1-199 | « Montre-moi » règle le tempo puis le remet à 100 sans dire que c'est à moi de le faire. | Ja #56 | « Montre-moi » finit sur le tempo : un message dit « À toi : règle-le maintenant ». | TutoController.kt:921, ?TutoController.kt:837 |
| V1-200 | « Un morceau vide » est promis, la chanson entière y est déjà posée | Da #12 | Je choisis « Un morceau vide » : le morceau s'ouvre sans rien de posé, la chanson attend dans le Remix. | RemixFromHome.kt:138 |
| V1-201 | En allemand à 130 %, « Durchgänge » est coupé, le « e » seul à la ligne. | Gd #96 | En allemand à 130 %, « Durchgänge » tient entier sur une ligne. | TimelineScreen.kt:2023 |
| V1-202 | Le nom de la chanson est coupé partout (« Ma cha… ») | Df #16 | J'ouvre une chanson au nom long : son nom se lit en entier au moins à un endroit de l'écran. | ?StemBoardScreen.kt, ?WorkshopScreen.kt |
| V1-203 | Le nom de l'écran en tête de la note reste en français (« Mixeur ») dans l'appli en arabe. | Ea #48 | Appli en arabe : le nom de l'écran en tête de la note s'écrit en arabe. | ?RetoursUi.kt:288, ?Retours.kt |
| V1-204 | Le message dit 7 bouts rangés, le titre juste au-dessus dit 6 | Ad #23 | Je range des bouts : le message et le titre annoncent le même nombre. | CutScreen.kt:1023, CutScreen.kt:897 |
| V1-205 | Le nombre de mesures entre − et + ne se touche pas pour l'écrire | Db #35 | Je touche le nombre de mesures entre − et + : je peux l'écrire au clavier. | ?AudioTracksScreen.kt:743, ?SessionScreen.kt:674 |
| V1-206 | Toucher le milieu d'une note longue ne l'enlève pas, seule sa première case le fait. | Je #32 | Je touche le milieu d'une note longue : la note entière disparaît. | ?PianoRoll.kt |
| V1-207 | « ▲ ½ ton » fait sortir la note par le haut de la grille, la vue ne suit pas. | Ge #26 | Je touche « ▲ ½ ton » plusieurs fois : la grille défile et la note reste visible. | PianoRoll.kt:695 |
| V1-208 | « Ramener les 2 notes dans la gamme » agit sans dire quelles notes ont bougé, et la page saute. | Ge #54 | Je ramène les notes dans la gamme : les notes déplacées s'allument et la page reste en place. | PianoRoll.kt:1779 |
| V1-209 | La même partie est « 18 » dans la liste et « 22 » dans son panneau | Bc #22 | Je touche la partie 18 dans la liste : son panneau affiche aussi « Partie 18 ». | PartSheet.kt:326, SessionScreen.kt:929 |
| V1-210 | La même partie est « Partie 2 » dans la liste et « Partie 3 » dans sa fiche. | Ib #57 | Je touche « Partie 2 » dans la liste : sa fiche s'intitule « Partie 2 ». | PartSheet.kt:326, SessionScreen.kt:929 |
| V1-211 | En grands caractères, l'onglet « Mon morceau » touche le bord gauche de l'écran | Af #80 | En grands caractères, l'onglet « Mon morceau » garde un espace avec le bord gauche. | ?Spaces.kt:119, ?AppSpaces.kt |
| V1-212 | La catégorie « Voix » montre le même pack « Fête, 22 sons » que les autres. | Hf #34 | J'ouvre « Voix » : seuls des packs qui contiennent des voix sont proposés. | ?LibraryScreen.kt:430, ?SoundShelfBrowser.kt:107 |
| V1-213 | « Pad 1 » ne dit pas s'il s'agit du Live ou de la batterie | Dd #21 | Je lis un message sur un pad : il précise « pad du Live » ou « pad de Batterie ». | ?PlayStrip.kt:514, ?RhythmViewModel.kt:2441 |
| V1-214 | Un pad coupé n'est qu'un peu grisé, sans mot ni icône | Cf #58 | Je coupe un pad : le mot « coupé » ou une icône barrée s'affiche dessus. | ?RhythmScreen.kt, ?StemBoardScreen.kt |
| V1-215 | Remettre le pan au centre demande un double toucher sur la poignée que rien n'annonce | Bf #25 | Je règle le pan : un bouton « Centre » visible le remet au milieu d'un toucher. | ?Knob.kt:114, ?MixerScreen.kt |
| V1-216 | Toucher « Streaming » fait glisser la feuille, les formats et « Partager » disparaissent. | Ic #100 | Je touche « Streaming » : la feuille reste en place, les formats et « Partager » restent visibles. | ShareSheet.kt:917, ?ShareSheet.kt:886 |
| V1-217 | Après le choix « 15 s autour du refrain », la rangée revient au début et aucune partie allumée n'est visible | Ab #44 | Je choisis « 15 s autour du refrain » : la partie choisie reste allumée et visible dans la rangée. | VideoSheet.kt:144, VideoSheet.kt:164 |
| V1-218 | Après le partage, « Enregistré dans Musique » s'affiche tout en haut de la page, hors de vue. | Gd #108 | Je partage : le message de fin s'affiche dans la partie visible de l'écran. | MixerScreen.kt:1034, ?ShareSheet.kt:1191 |
| V1-219 | Le partage écrit « ta voix » sur un couplet alors qu'aucune voix n'a été enregistrée | Ab #39 | J'ouvre le partage sans voix enregistrée : aucune partie ne porte « ta voix ». | VideoSheet.kt:79, VideoSheet.kt:164 |
| V1-220 | Faute de coréen : la particule 가 suit un nom qui finit par une consonne (« “드림”가 »). | Ef #45 | En coréen, le message sur « 드림 » s'écrit avec la particule 이. | KoreanParticles.kt:76 |
| V1-221 | Une partie ajoutée se glisse avant la fin du morceau, sans message | Ab #26 | J'ajoute une partie : un message dit son nom et l'endroit où elle est placée. | ?SessionScreen.kt:777, ?PartSheet.kt:150 |
| V1-222 | Dans le choix de la partie à partager, deux refrains portent le même nom, sans repère de temps | Ab #40 | Je choisis la partie à partager : chaque refrain affiche son moment, par exemple « 1:04 ». | VideoSheet.kt:164, VideoPlan.kt:145 |
| V1-223 | « Parties différentes » est haché dans une colonne trop étroite. | Eb #87 | « Parties différentes » s'affiche en mots entiers, sans coupure au milieu d'un mot. | TimelineScreen.kt:2023, SongVersionsSheet.kt:70 |
| V1-224 | En arabe, le pavé de chiffres du tempo est en miroir : 3 2 1. | Ja #12 | En arabe, j'ouvre le tempo : la première rangée du pavé se lit 1 2 3 de gauche à droite. | TempoSheet.kt:297 |
| V1-225 | « Mettre dans mon projet » fait disparaître les pistes vides sans un mot. | He #114 | Je touche « Mettre dans mon projet » : un message dit combien de pistes vides sont retirées. | SongImportSheet.kt:154, ?StemBoardRouter.kt |
| V1-226 | Le tableau des pistes montre les pistes coupées en pleine couleur, sans signe | Da #59 | Je coupe une piste : le tableau la montre grisée avec le mot « coupée ». | ?StemBoardScreen.kt |
| V1-227 | Passer en plein écran repart sur « Blocs » au lieu de garder « Effets ». | FbR #25 | Je suis sur « Effets » et je passe en plein écran : « Effets » reste ouvert. | ?TimelineScreen.kt:670, ?TimelineScreen.kt:757 |
| V1-228 | La lecture affiche « 0:56 / 0:04 » pendant qu'une partie tourne en boucle | Cf #85 | Une partie tourne en boucle : le temps affiché reste inférieur ou égal à la durée. | ?PlayStrip.kt:101, ?StemBoardScreen.kt |
| V1-229 | « Prêt : commence à la mesure » ne dit pas qu'il faut toucher un pad | Cc #17 | J'arme la prise : l'écran écrit « Touche un pad, ça part à la mesure ». | PlayedTakeSheet.kt:46 |
| V1-230 | La prise fait 7 mesures et la boucle montre un vide à la mesure 8 (vu au dessin, pas entendu). | Gf #51 | J'enregistre 7 mesures : la boucle fait 7 mesures, ou la mesure 8 est remplie. | ?PlayedTake.kt:169 |
| V1-231 | La prise refaite (Take 2) ne se distingue pas de Take 1 : même genre de nom, même durée. | Gb #25 | Je refais une prise : la liste montre laquelle est la nouvelle, avec son heure. | AudioTracksScreen.kt:534, AudioTracksScreen.kt:482 |
| V1-232 | La puce annonce « 6 autres » alors qu'il y a 6 bouts en tout, dont trois déjà visibles en partie. | Ed #13 | La puce « ↓ » annonce exactement le nombre de bouts encore cachés sous l'écran. | CutScreen.kt:578 |
| V1-233 | La puce « ↓ 6 autres » couvre « Tout choisir », une case et une poignée. | Ed #29 | La puce « ↓ autres » s'affiche à côté de « Tout choisir », des cases et des poignées, toutes touchables. | CutScreen.kt:578, CutScreen.kt:915 |
| V1-234 | Les réglages des effets s'ouvrent dans une fenêtre basse, deux rangées visibles. | Gf #43 | J'ouvre les réglages d'un effet : au moins quatre rangées sont visibles d'un coup. | ?LiveFx.kt, ?EffectsBox.kt:461 |
| V1-235 | « Renommer » ouvre le champ sans curseur ni clavier, il faut encore le toucher. | Gd #34 | Je touche « Renommer » : le curseur est dans le champ et le clavier s'ouvre seul. | NameField.kt:45, ?ProjectsScreen.kt:288 |
| V1-236 | La carte « Reprendre le cours » est sous le bord de l'accueil. | Ja #42 | J'ouvre l'accueil avec un cours commencé : la carte pour le reprendre est visible sans défiler. | LaunchChoice.kt:490, LaunchChoice.kt:340 |
| V1-237 | « Rétablir » fait disparaître la piste sans aucun message | Aa #40 | Je touche « Rétablir » : un message dit ce qui vient d'être refait. | AppRoot.kt:3132, RhythmViewModel.kt:11265 |
| V1-238 | L'étiquette de « Roulement » reste à 1/32 une fois le doigt levé. | Hf #53 | Je lève le doigt de « Roulement » : son étiquette revient à l'état de repos. | PadLiveScreen.kt:910, HeldFx.kt:155 |
| V1-239 | Le texte dit de toucher la grille, cachée sous trois rangées de réglages. | If #35 | Le texte dit de toucher la grille : la grille est visible sur le même écran. | PartHeader.kt:64, ?RhythmScreen.kt |
| V1-240 | Rien ne mène à l'export sans limiteur près du WAV. | Ic #48 | Je choisis WAV dans le partage : « Sans limiteur » se voit juste à côté. | MixerScreen.kt:923, ShareSheet.kt:800 |
| V1-241 | Aucun son n'est marqué dans la liste, puis « Nouveau son » s'annonce pour le son déjà en place. | If #32 | J'ouvre la liste des sons : le son en place est coché, et le retoucher n'annonce aucun nouveau son. | ?SoundShelfBrowser.kt:497, RhythmViewModel.kt:3385 |
| V1-242 | « Au hasard » change le son sans dire lequel est sorti | De #70 | Je touche « Au hasard » : le nom du son choisi s'affiche aussitôt. | SoundBrowser.kt:157 |
| V1-243 | Le pad joue Kick 2 et aucun son n'est coché dans la liste | Bf #18 | J'ouvre la fiche d'un pad : le son qu'il joue est coché dans la liste. | KitAndPadSheets.kt:286, KitAndPadSheets.kt:212 |
| V1-244 | Le même son du pad a trois noms selon l'endroit (« Son d'origine », « Kick (synthétisé) », « Kick ») | Bf #20 | Le son d'un pad porte le même nom dans la grille, dans sa fiche et dans la liste. | KitAndPadSheets.kt:285, RhythmScreen.kt:1541 |
| V1-245 | Sous « Sortie », « Appuie sur ▶ » reste écrit pendant la lecture | Ba #107 | Je lance la lecture : sous « Sortie », le niveau remplace « Appuie sur ▶ ». | SimpleMix.kt:143, SimpleMix.kt:512 |
| V1-246 | En mode Simple, un texte envoie vers « Structure », un nom qui n'existe pas là. | Hb #68 | En mode Simple, chaque texte envoie vers un onglet qui existe avec ce nom à l'écran. | Welcome.kt:158, MixerScreen.kt:829 |
| V1-247 | « Supprimer » est le dernier bouton d'une rangée qui glisse, hors de l'écran. | Hc #33 | Je choisis une note : « Supprimer » est visible sans faire glisser la rangée. | PianoRoll.kt:727 |
| V1-248 | « Sur un pad » prend le pad live 1 sans laisser choisir. | He #64 | Je touche « Sur un pad » : l'appli me laisse choisir le pad. | StemBoardScreen.kt:695, ?StemBoardRouter.kt |
| V1-249 | Toucher « 90 » ferme la feuille Tempo, alors que + et − la laissent ouverte. | Ga #19 | Je touche « 90 » : le tempo change et la feuille reste ouverte, comme avec + et −. | TempoSheet.kt:249 |
| V1-250 | À 130 %, le bouton du mode Simple se lit « Eenvo… » | Aa #7 | En néerlandais à 130 %, le bouton du mode Simple se lit en entier. | ModeChoice.kt:384, ModeChoice.kt:373 |
| V1-251 | L'écran dit de toucher la partie pour régler sa longueur, le toucher déplie ses morceaux | Ca #58 | Je touche une partie comme l'écran le dit : le réglage de sa longueur apparaît. | SessionScreen.kt:493, SessionScreen.kt:494 |
| V1-252 | « 3 bouts choisis · 0:00 au total » : la durée est fausse pour des bouts courts | Dd #30 | Je choisis 3 bouts courts : le total affiche leur vraie durée, par exemple « 0,8 s ». | CutScreen.kt:1036 |
| V1-253 | « Tous les pads » montre des cases minuscules et deux ou trois lignes sur seize. | Ga #22 | Je touche « Tous les pads » : les cases se touchent sans peine et davantage de lignes sont visibles. | RhythmScreen.kt:900 |
| V1-254 | La flèche, le cadenas et la roue des effets n'ont aucun mot. | Gf #27 | Dans les effets du Live, la flèche, le cadenas et la roue ont chacun leur mot. | LiveXy.kt:275, LiveXy.kt:280 |
| V1-255 | L'avertissement est coupé, on ne lit pas qu'il faut retoucher « Suivant ». | Jb #36 | Je touche « Suivant » trop tôt : l'avertissement se lit en entier, jusqu'à « Suivant ». | TutoController.kt:658, ?TutoPanel.kt |
| V1-256 | « Bravo, chapitre fini » alors que la dernière case de la ligne 303 est fausse. | Jb #90 | La dernière case de la 303 est fausse : le tuto la signale et attend avant « Bravo ». | TutoController.kt:1326, ?TutoChecks.kt |
| V1-257 | Les 4 notes posées, le panneau garde l'ancienne consigne au lieu de « Copier ». | Jd #22 | Je pose les 4 notes : la consigne passe à « Copier ». | ?TutoPanel.kt, ?TutoController.kt |
| V1-258 | La consigne parle d'une croix rouge et de la mesure 2, la croix est jaune et dans la mesure 1. | Jd #14 | La consigne nomme la couleur de la croix et la mesure exactement comme je les vois. | TutoPanel.kt:594, TutoController.kt:561 |
| V1-259 | « Encore : Fin » demande une partie qu'aucun bouton ne porte, il faut ajouter Intro. | Jd #86 | Le tuto demande une partie : un bouton porte exactement ce nom. | TutoController.kt:1355, ?SessionScreen.kt:777 |
| V1-260 | Le clap demandé « discret » est validé à 100 % sans un mot sur la force. | Jc #103 | Je pose le clap « discret » à 100 % : le tuto me dit de baisser sa force. | ?TutoController.kt:1365, ?TutoChecks.kt:852 |
| V1-261 | Dans l'encadré du Bravo, la dernière ligne est tranchée à mi-hauteur. | Jf #35 | Dans l'encadré du Bravo, la dernière ligne visible se lit en entier. | TutoPanel.kt:1432 |
| V1-262 | Avec l'avertissement, le titre de l'étape et la flèche pour replier sortent de l'écran. | Jc #161 | L'avertissement s'affiche : le titre de l'étape et la flèche pour replier restent visibles. | ?TutoPanel.kt:1094 |
| V1-263 | Le tuto dit « Réussi » sans signaler la partie en trop au début. | Jf #169 | J'ai une partie en trop au début : le tuto la nomme et propose de la retirer. | TutoController.kt:635, TutoController.kt:1355 |
| V1-264 | Le tuto dit « Presque fini » alors qu'il reste 45 étapes. | Fd #69 | Il reste 45 étapes : la fin du tuto écrit combien, au lieu de « Presque fini ». | TutoPanel.kt:1094, TutoPanel.kt:1915 |
| V1-265 | Le tuto dit « la ride », la grille dit « Crash ». | Jb #48 | Le tuto et la grille donnent le même nom à la même cymbale. | StarterWizard.kt:60, ?DefaultNames.kt:188 |
| V1-266 | La mesure 3 finie, le guide vers la mesure 4 est hors de la vue. | Je #91 | Je finis la mesure 3 : la grille défile et la mesure 4 à faire est visible. | ?TutoPanel.kt, ?PianoRoll.kt |
| V1-267 | La leçon ne dit pas qu'une piste sur deux est faite. | Je #47 | Je finis la première piste : la leçon écrit « 1 piste sur 2 ». | ?TutoController.kt, ?TutoPanel.kt |
| V1-268 | Le numéro de version diffère (v37.7 ici, 0.22.1 dans les réglages) et « 10 restants » contredit 1/11. | Ea #29 | Le numéro de version est le même partout, et le compte des restants correspond au « 1/11 ». | AppInfo.kt:11, ?RecetteScreen.kt |
| V1-269 | Mettre la voix sur un pad ferme la fenêtre sans confirmation écrite | Ad #60 | Je mets la voix sur un pad : un message dit sur quel pad elle est. | ?RhythmViewModel.kt:2441, ?PadPick.kt |

## 6. Défauts déjà connus, retrouvés

Jamais comptés comme neufs. « Réparation annoncée » : une branche le dit réparé, mais ce tri ne l'a pas prouvé. « Test rouge seulement » : la branche contient le test, pas la correction.

| Numéro | Défaut | Preuve | Branche qui le répare | État |
|---|---|---|---|---|
| T17-109 | En coréen, des noms de packs et de sons restent en français (« 808 modernes », « Percu 1 »). | Bc #53, Bf #30, Ca #31, Db #62, Ha #23, Ie #48 | eq/rep-t17-sons | réparation annoncée |
| T17-57 | Le message sur les pads live couvre la barre « Performance enregistrée » et bloque « Écouter » | Ac #52, Cc #63, Gf #40, Ha #36, Hf #55 | eq/rep-rouges-t17-annuler | test rouge seulement |
| T17-24 | « Garder ce que je viens de jouer » se déplie et fait descendre la grille : le toucher suivant tombe à côté | Ae #18, Ba #65, Cb #70, De #6, Gc #17 | eq/rep-t17-mix | réparation annoncée |
| T17-69 | Un pad du Live joue sur toutes les pages alors que l'appli affiche « Arrêté » | Da #42, Dd #15, Fb #19, Fe #46, FbR #12 | eq/rep-t17-live | réparation annoncée |
| T12-40 | Le Mix montre une piste « Acid 303 » jamais posée, absente de Sons et de la Timeline | Ab #97, Ae #98, De #31, Jc #92 | eq/rep-approot | réparation annoncée |
| T17-103 | Les bouts 1, 3 et 6 posés sur les pads deviennent Voix 1, 2, 3 : on croit que le mauvais est parti. | Ad #27, Da #35, Dd #31, Dd #8, Ed #22 | eq/rep-t17-remix | réparation annoncée |
| T12-75 | Les étiquettes de l'aide sont au-dessus du mauvais onglet (« Tes pistes » sur Mix, « Volumes » sur Live). | Bc #75, Cd #87, Fa #78, Fc #62 | eq/rep-aide | réparation annoncée |
| T12-36 | La croix du champ du nom vide le champ mais perd le curseur : ce qu'on tape ne s'écrit pas. | Bd #61, Db #78, Ef #73, Ge #101 | eq/rep-morceau | réparation annoncée |
| T17-33 | « Notes » est choisi mais la grille est plus bas, hors de l'écran, sans que rien ne le dise. | Be #59, Cf #101, Ff #27, Ge #7 | eq/rep-synthe | réparation annoncée |
| T17-116 | La visite dit que le mode simple a 4 onglets, il y en a 5 (Mix oublié) | Bd #74, Be #93, Db #113 | eq/rep-barres | réparation annoncée |
| T17-115 | La visite place « Partager » en haut à droite, il est dans la barre du bas | Bd #76, Bd #110, Cd #52, Db #112 | eq/rep-barres | réparation annoncée |
| T17-75 | « Ma bibliothèque » montre des sons de batterie, pas les sons que j'ai gardés. | Ce #16, Dc #58, Id #89 | eq/rep-approot | réparation annoncée |
| N37-a | En arabe, les étiquettes d'aide sont posées sur le mauvais onglet et deux manquent. | Ga #83, Gc #67, Ia #72 | — | aucune branche de réparation trouvée |
| T17-83 | Le volume annoncé (−9,0) n'est pas celui du fichier (−11,3 LUFS), et aucun conseil n'accompagne l'écart. | Ad #80, Ea #90 | eq/rep-t17-partage | réparation annoncée |
| T17-61 | Le pourcentage du Guide baisse pendant qu'on avance (6, 5, puis 4 %) | Ae #36, De #33 | eq/rep-t17-petits | réparation annoncée |
| T17-118 | Le panneau de choix du son dit « Synthé », sans dire clairement de quelle piste | Af #33, Gd #75 | eq/rep-rouges-t17-feuilles | test rouge seulement |
| T15-R16 | Le morceau ne joue que la piste écoutée avant dans le Remix, les autres sont coupées sans message | BbR #26, BbR #73, Bb #29, Bb #63 | eq/rep-coupe | réparation annoncée |
| T17-137 | Deux « Crash » et six « Fill » portent le même nom, seule la lettre change | Be #27, Ca #46 | eq/rep-barres | réparation annoncée |
| T17-95 | Deux sons sont allumés dans la liste au lieu de celui de la piste. | Cd #18, Je #109 | eq/rep-rouges-t17-feuilles | test rouge seulement |
| C18-rythme-129 | La voix gardée en favori est rangée comme une onde de synthé : la recharger ne rend pas la voix, et rien ne le dit. | Cd #39, Ef #78 | — | aucune branche de réparation trouvée |
| C18-rythme-61 | « Écrire une mélodie » annonce 4 mesures mais en remplit 8 et allonge la partie. | De #40, Fc #57 | — | aucune branche de réparation trouvée |
| T17-38 | Toucher un bloc de la ligne du temps éteint la piste dans la partie sans le dire. | Df #68, Id #67 | eq/rep-rouges-t17-annuler | test rouge seulement |
| C18-langues-16 | La pastille « Corbeille (1) gardés 30 jours » est trop étroite et son texte est coupé. | Eb #49, EbR #16 | — | aucune branche de réparation trouvée |
| N25 | « ↓ La suite » dans la carte du Guide fait défiler la page derrière au lieu de la carte. | Ee #37, Gc #103 | — | aucune branche de réparation trouvée |
| T17-110 | Le mot « Sélection » reste en français dans le nom d'un pack, dans l'appli en chinois. | Ee #17, If #13 | eq/rep-t17-sons | réparation annoncée |
| C18-rythme-171 | La page ne défile pas quand le doigt part du dessin de la prise. | Fa #14, Gb #31 | — | aucune branche de réparation trouvée |
| C18-live-127 | La troisième rangée des effets à tenir est écrasée à un filet illisible, sans signe de suite. | Fb #22, FbR #55 | — | aucune branche de réparation trouvée |
| C18-live-133 | Poser un nouveau son sur un pad réglé « coup » le remet en « boucle » sans le dire. | Fe #105, Hf #76 | — | aucune branche de réparation trouvée |
| C18-langues-01 | En paysage, les noms des onglets sont rognés et l'onglet Plus est à moitié caché par le Guide. | Ff #85, Ia #90 | — | aucune branche de réparation trouvée |
| T17-133 | Le message « Morceau écrit : 3 parties, 11 réglages » est coupé après « 3 ». | FbR #60, Ha #88 | eq/rep-t17-live | réparation annoncée |
| T17-54 | « Mon premier rythme » part à la corbeille sans un mot à la création d'un morceau. | Hb #9, If #28 | eq/rep-barres | réparation annoncée |
| T17-71 | Dans Mix, la poignée du curseur de volume est hors de portée du pouce et le bas du rail ne réagit pas | Aa #10 | eq/rep-t17-mix | réparation annoncée |
| T16-01 | « Partager » prépare le fichier puis se ferme sans montrer la liste des applis | Ae #105, Ae #107 | eq/rep-banc-sieges | réparation annoncée |
| T17-96 | Le kit Trap est posé mais le bouton affiche encore « Studio + 808 » | Ae #14 | eq/rep-rouges-t17-annuler | test rouge seulement |
| TRI17-N25 | « ↓ La suite » du Guide fait défiler la page derrière, pas le Guide (comportement voulu, à trancher) | Af #41 | — | aucune branche de réparation trouvée |
| C18-rythme-182 | Le piano à queue est affiché « Bientôt disponible » alors qu'il est à télécharger | Af #33 | — | aucune branche de réparation trouvée |
| T17-85 | Le nom proposé pour le nouveau morceau est déjà celui d'un morceau existant | Bb #75 | eq/rep-accueil | réparation annoncée |
| T17-89 | En japonais, « refaire la prise » et « rétablir » portent le même mot sur le même écran | Bd #28 | eq/rep-t17-mots | réparation annoncée |
| C18-langues-23 | « Ce qui joue dans J · Dro… » : le nom de la partie est coupé | Be #27 | — | aucune branche de réparation trouvée |
| TRI17-N27 | Le panneau des sons se ferme à chaque choix : il faut le rouvrir pour comparer (doute, choix de design) | Ca #39 | — | aucune branche de réparation trouvée |
| T17-46 | Choisir un pack remplace la prise posée sur un pad sans avertir, alors que d'autres pads sont vides | Cc #35 | eq/rep-t17-padlive | réparation annoncée |
| C18-live-119 | Quitter Pad Live laisse l'enregistrement tourner sans aucun signe : mesures vides ajoutées | Cc #71 | — | aucune branche de réparation trouvée |
| T17-55 | Deux boutons d'enregistrement sur le même écran, sans dire leur différence | Cc #61 | eq/rep-t17-padlive | réparation annoncée |
| T17-117 | La recherche vide dit de télécharger des packs « plus bas », il n'y en a aucun | Cd #77 | eq/rep-t17-sons | réparation annoncée |
| T17-134 | En espagnol, « Cordes pizzicato · 1 sonidos » : nom français et pluriel faux | Cd #56 | eq/rep-t17-sons | réparation annoncée |
| T12-02 | Le partage annulé se ferme sans rien dire, l'ancien « Enregistré dans… » reste affiché | Cf #90 | eq/rep-rvm | réparation annoncée |
| T17-50 | La carte de téléchargement a une flèche mais rien ne s'ouvre | Da #4 | eq/rep-approot | réparation annoncée |
| T17-104 | Le bouton flottant « Mes bouts » recouvre la fin de l'explication | Dd #38 | eq/rep-t17-remix | réparation annoncée |
| TUTOB-63 | La pastille de la partie « A » ne montre que deux points « .. ». | Eb #1 | eq/rep-barres | réparation annoncée |
| C18-remix-107 | « Enlever » laisse sans un mot le bout coché dont la fin a été refaite : deux bouts partent sur trois. | Ed #52 | — | aucune branche de réparation trouvée |
| C18-remix-67 | Après ↶, les phrases reviennent mais le bouton des coupes dit toujours « Mesures ». | Ed #70 | — | aucune branche de réparation trouvée |
| C18-tuto-05 | « Place chaque piste pour moi » arrête la musique et passe à l'étape suivante sans rien régler ni rien dire. | Ee #58 | — | aucune branche de réparation trouvée |
| C18-rythme-117 | « Écouter seule » joue la partie ouverte, où la prise n'est pas, au lieu de la prise. | Fa #57 | — | aucune branche de réparation trouvée |
| C18-rythme-125 | Fermer la prise pendant « Écouter seule » fait disparaître « Arrêter » alors que la boucle continue. | Fa #59 | — | aucune branche de réparation trouvée |
| T17-91 | Changer d'onglet pendant une prise ne dit pas qu'elle continue, ni si elle est gardée en l'arrêtant. | Fa #26 | — | aucune branche de réparation trouvée |
| T17-04 | Toucher un pas de l'Acid 303 fait sauter la vue et ouvre son réglage sous le bas de l'écran. | Fc #17 | eq/rep-synthe | réparation annoncée |
| T17-51 | « ■ Tout » du Live laisse la voix d'un pad tourner en boucle ; seul le ■ du haut la coupe. | Fe #47 | — | aucune branche de réparation trouvée |
| C18-langues-07 | Le bouton « Tout couper » des pads live se lit « Tout … ». | Fe #41 | — | aucune branche de réparation trouvée |
| T17-49 | Toucher l'onglet « Timeline » grisé ne fait rien et n'explique rien. | Ff #57 | eq/rep-approot | réparation annoncée |
| REV-L1213 | Le partage affiche « LUFS intégrés », « dBTP » et « LU » sans dire si c'est bien ou mal. | EbR #94 | eq/rep-partage | réparation annoncée |
| T17-136 | Le bandeau parle d'un « M » absent de l'écran : le bouton de coupure est un haut-parleur. | FbR #32 | eq/rep-t17-live | réparation annoncée |
| C18-langues-20 | Dans « Tous les pads », les noms sont coupés : Charley et Charley ouvert se confondent. | Ga #48 | — | aucune branche de réparation trouvée |
| T12-38-SUITE | « Annuler » ne dit pas ce qu'il vient de défaire. | Ga #26 | — | aucune branche de réparation trouvée |
| C18-fichiers-04 | Le morceau importé porte le même nom que le mien : deux lignes « Mon projet 1 ». | Ga #62 | — | aucune branche de réparation trouvée |
| banc-accordeur | L'accordeur dit que le micro n'a pas pu s'ouvrir juste après une prise réussie, sans bouton pour réessayer. | Gb #8 | — | aucune branche de réparation trouvée |
| T17-58 | Dans le synthé, un retour ne change rien à l'écran, il en faut un second. | Gb #68 | eq/rep-synthe | réparation annoncée |
| C18-parcours-12 | Le retour de « J'apprends » rend la chanson ouverte au lieu de l'accueil. | Gc #86 | — | aucune branche de réparation trouvée |
| T17-99 | La prise posée « dans une brique du Live » : l'appli parle du tempo, pas de la brique où elle est. | Gf #25 | eq/rep-t17-padlive | réparation annoncée |
| C18-live-37 | Le retour, fiche d'une case Acid 303 ouverte, fait aussi sortir du Live. | Ha #94 | — | aucune branche de réparation trouvée |
| N12e | Une touche grisée hors de la gamme ne dit rien quand on la touche. | Ha #62 | — | aucune branche de réparation trouvée |
| C18-rythme-183 | Dans la fiche du pad, sept sons du même nom sont cochés ensemble. | Hb #23 | — | aucune branche de réparation trouvée |
| T17-60 | « ↓ 2 autres » défile à peine puis disparaît, une carte reste invisible. | Hb #82 | eq/rep-t17-petits | réparation annoncée |
| T17-73 | « Régler le son de la piste ↓ » mène à une section qui n'a que « Changer le son ». | Hc #86 | eq/rep-synthe | réparation annoncée |
| T17-122 | La liste dit « Mélodie trance », la piste et le message « Lead trance ». | Hc #7 | eq/rep-t17-mots | réparation annoncée |
| N11j | Annuler le partage ne dit rien et me laisse en bas de la page Mixage. | Hd #13 | — | aucune branche de réparation trouvée |
| C18-rythme-109 | « Annuler » dit « Annulé : les accords » alors qu'il retire la chanson et sa partie. | He #118 | — | aucune branche de réparation trouvée |
| C18-live-55 | « Annuler » propose d'effacer la perf au lieu d'annuler le dernier son posé. | Hf #104 | — | aucune branche de réparation trouvée |
| T17-34 | Le défi ouvert ne montre que son titre, la consigne est dessous. | Hf #91 | eq/rep-t17-padlive | réparation annoncée |
| C18-langues-04 | Téléphone couché, le bouton « Enregistrer ce que je joue » se lit « R… ». | Hf #1 | — | aucune branche de réparation trouvée |
| DIALOG-97 | En renommant un projet, deux ✕ identiques sont côte à côte. | Ia #43 | eq/rep-mots | réparation annoncée |
| T17-97 | Sur la ligne du temps, le bloc du synthé paraît vide alors qu'il a 3 notes. | Ib #35 | eq/rep-morceau | réparation annoncée |
| C18-rythme-154 | Mon son gardé n'est pas marqué comme choisi dans les Favoris. | Id #23, Id #98 | — | aucune branche de réparation trouvée |
| T17-43 | ✕ supprime le son gardé d'un coup, le message avec « Annuler » est caché derrière la feuille. | Id #99 | — | aucune branche de réparation trouvée |
| N16-c | « Son gardé en favori » s'affiche derrière la feuille des sons. | Id #20 | — | aucune branche de réparation trouvée |
| N27 | La feuille des sons se ferme à chaque choix, impossible de comparer plusieurs sons. | Id #9 | — | aucune branche de réparation trouvée |
| T12-17 | La fiche Tonalité affiche « aucune » alors que « la » est coché. | Ja #75 | eq/rep-tuto-2 | réparation annoncée |
| T16-04 | Au Mix, baisser la Mélodie même à −9 ne valide pas la consigne tant qu'on ne retouche pas « Y aller ». | Jf #185 | — | aucune branche de réparation trouvée |

## 7. Fonctions

278 fonctions touchées, 358 notes qui comptent : 42 bonnes, 24 à améliorer, 0 cassée, 212 pas jugées. Une fonction est jugée à partir de deux notes ; 202 des 212 n'en ont qu'une, les 10 autres n'en ont aucune qui compte.

### À améliorer

Poids : A essentielle, B courante, C rare.

| Fonction | Poids | À améliorer | Sièges et preuves | Ce qu’ils disent |
|---|---|---|---|---|
| ACC-052 Annuler le dernier geste (défaire) | A | façon | Aa #33, Ga #27 | tout revient ; mais « Ongedaan: de mix » pour une piste supprimée |
| ACC-086 Changer le son d'une piste, ou ouvrir une piste audio, depuis « Mes pistes » | A | façon | Aa #30, Gd #21 | toucher le nom, choisir, message clair ; la feuille se ferme à chaque choix |
| LIV-001 Lancer et arrêter la musique de la page Live | A | façon, marche | Dc #18, #19, #22, Fb #41 | ■ arrête tout, ▶ relance ; mais ▶ allume aussi la basse que j'avais éteinte |
| LIV-053 Enregistrer au micro directement sur un pad live | A | accès, façon | Dc #49, #51, #53, Fe #41 | absent de Pad Live, trouvé seulement dans le Live complet (Pads, appui long) ; la voix part en boucle et s'appelle « Micro 15:36:23 » |
| LIV-073 Remplir les pads avec un pack tout prêt | A | façon | Cc #10, Fe #8 | le pack remplit tout de suite, mais il écrase aussi ma prise sans prévenir (#32, #35) |
| MOR-001 Passer de la ligne du temps à la liste des parties, et l'inverse | A | façon | Df #48, Ff #64 | aller (#64) et retour (#65) d'un geste ; avant la première partie ajoutée, « Timeline » est gris et muet (#57) |
| MOR-002 Ajouter une partie déjà créée à la suite du morceau (A, B, C…) | A | accès, façon | Ab #26, Be #21 | 84 puis 92 mesures ; bouton tout en bas, et rien ne dit où le refrain a été posé |
| MOR-003 Ajouter une nouvelle partie copiée de celle en cours | A | accès, façon | Ae #54, Be #34 | copie et partie vide (#48) créées ; la copie part de la partie qui joue, et rien n'annonce la nouvelle partie |
| MOR-040 Avancer ou reculer une partie dans le morceau | A | façon, marche | Bc #34, Be #51 | « Naikkan » et « Turunkan » sont dans ⋮ et le refrain est arrivé après le couplet, mais après 17 appuis, à l'aveugle, et il coupe les autres parties en deux au passage |
| MOR-070 Couper ou remettre une piste dans une partie en touchant son bloc | A | accès, façon, marche | Df #68, Ib #36 | trouvé par accident ; aucun message ; sur un bout de voix, ça coupe toute la chanson |
| REM-010 Écouter une chanson séparée | A | marche | Ad #38, Da #11, Fd #17 | « 试听 » se voit mais ne s'atteint jamais d'une main ; la chanson séparée joue seulement une fois dans le morceau (#55) |
| REM-012 Faire un morceau entier à partir d'une chanson séparée | A | façon, marche | Bb #26, Fd #21 | mon morceau dure toute la chanson, sans la voix ; mais « brique A » est obscur, et rien ne dit d'avance si la voix restera coupée. |
| REM-077 Mettre les bouts choisis sur des pads | A | accès, façon | Ad #71, Dd #31 | les bouts sont bien sur les pads 1, 2 et 3 (écran 78), mais cocher est pénible et les noms ne suivent pas les tuiles |
| REM-079 Mettre les bouts choisis dans le morceau | A | façon | Ad #72, Dd #32 | une touche une fois les bouts cochés, « Voir » mène au morceau ; les noms changent, et le bout de voix prend le nom d'un autre. |
| REM-098 Ouvrir la page pour partager le morceau | A | accès, marche | Ad #85, Ae #105, Hd #8 | la page s'ouvre et le fichier se fait, mais la liste des applis ne vient pas, trois fois sur trois ; j'ai envoyé par « File-ku » (#111) ; « Bagikan laguku » de Proyekku (#119) ouvre la même page, envoi non rejoué depuis là |
| SYN-018 Jouer des notes au clavier de l'écran | A | façon | Bd #8, De #87 | les notes sont jouées et comptées (1 à 4) ; le clavier descend sous le doigt à la première note et un message reste dessus |
| SYN-093 Enregistrer sa mélodie au clavier, puis Arrêter | A | accès, façon | Ba #81, Bd #39 | bouton clair mais hors du pouce (atteint à 130 % en Simple) ; 1re prise gâchée par le clavier qui descend, 2e prise : 6 notes jouées, « 6 个音符 » |
| TUT-007 Apprendre à poser son premier kick, case par case | A | façon, marche | Ja #34, Jc #29, Jf #35 | cases pointées et compteur très clairs ; pour la frappe douce, panneau par-dessus les cases et phrase maladroite |
| TUT-020 Apprendre à créer la piste de basse et à poser ses notes | A | accès, façon | Jd #194, Je #18 | piste Bas et notes posées sans peine (173-182), longueur au bout de la note (188), force dans la bande « Kracht » (194), mais rien ne dit que ces deux réglages existent ; basse seulement, 808 pas essayée |
| TUT-082 Choisir la durée du morceau : court, moyen ou complet | A | accès, façon, marche | Af #75, Ca #26 | « Complet » est déjà choisi et donne environ 3 min ; « Court » reste hors du pouce gauche (3 essais, 2 styles) ; pas de durée « moyen » vue |
| TUT-094 Faire son premier morceau pas à pas avec le Guide, ou le reprendre | A | accès, façon, marche | Ee #82, Gc #93 | dans 更多 › 帮助, « 我的第一首歌，跟着向导做 » ouvre l'assistant ; « 打开我这首歌的向导 » reprend à 38 % (écran 106) ; l'assistant s'intitule 帮我做一首 et ne parle ni du Guide ni du morceau en cours |
| TUT-097 Appliquer une proposition du Guide | A | façon | Ee #47, Gc #57 | message « 已完成 » et 29 → 32 % ; pour les volumes, le premier appui (#58) n'a rien montré, le second (#74) a bougé deux curseurs (−5 et −6) |
| TUT-111 Changer le son de la piste depuis sa fiche | A | façon | Cd #6, Id #9 | deux touchers ; la feuille se ferme à chaque choix et la piste ne dit pas quel son elle a |
| TUT-023 Apprendre à poser des accords ou une nappe | B | façon | Jd #171, Je #99 | un toucher pose tout l'accord, puis Copier ; mais il part sur le son « Hoover » dans une leçon de piano, j'ai mis « Piano à queue » moi-même (#105) ; nappe non essayée |

### Pas jugées

**Essentielles (22).**
- Une seule note, avec réserve (10) : ACC-088 (Aa #28) ; LIV-031 (Fb #59, Gf #30) ; LIV-088 (Ac #51) ; MOR-126 (Ic #19) ; REM-069 (Ed #68) ; REM-112 (Ab #43) ; RYT-058 (Fc #5) ; RYT-070 (Fc #27) ; TUT-015 (Jb #68) ; TUT-025 (Jd #23 et #200).
- Une seule note, bonne : il manque un second avis (12) : ACC-022 (Bb #14) ; ACC-057 (Ga #13) ; ACC-075 (Ce #85, #86, #87, #88, #43) ; LIV-011 (Gf #40) ; MOR-043 (Db #58) ; MOR-081 (Ea #14) ; MOR-088 (Bc #48) ; REM-064 (Ed #18) ; RYT-003 (Cf #63) ; RYT-079 (Ce #6, Ie #45) ; SYN-092 (Ba #7, Gb #2) ; TUT-003 (Ja #43).

**Courantes (153).**
- Aucune note qui compte (7) : LIV-032 (Fb #57) ; LIV-077 (Hf #6, #8, #11, #12, #53, #102) ; REM-006 (Bb #63) ; RYT-081 (Ie #24) ; SYN-106 (Fa #42) ; SYN-122 (Gb #8) ; TUT-096 (Ee #71).
- Une seule note, avec réserve (77) : ACC-016 (Hb #80) ; ACC-026 (Ga #75) ; ACC-036 (Ia #44) ; ACC-038 (Ia #13) ; ACC-042 (Eb #43) ; ACC-045 (Eb #18) ; ACC-053 (Aa #40) ; ACC-069 (Ff #82) ; ACC-080 (Gd #46) ; ACC-087 (Gd #13) ; ACC-089 (Gd #29) ; ACC-103 (Ba #8) ; LIV-021 (Ha #33, #46, #54) ; LIV-027 (Ha #77, #78, #82) ; LIV-037 (Fb #47) ; LIV-052 (Fe #14) ; LIV-069 (Cc #13) ; LIV-074 (Hf #18, #24, #46) ; LIV-075 (Hf #38, #39) ; LIV-089 (Ac #54) ; LIV-098 (Ac #18) ; MOR-007 (Db #34) ; MOR-010 (Be #13) ; MOR-030 (Db #44) ; MOR-045 (Bc #12) ; MOR-072 (Ib #50) ; MOR-073 (Ib #47) ; MOR-075 (Ib #98) ; REM-004 (Fd #11) ; REM-007 (Bb #10) ; REM-015 (Da #110) ; REM-016 (Dd #8) ; REM-022 (He #114) ; REM-026 (He #29) ; REM-060 (Da #32) ; REM-062 (Ed #31) ; REM-100 (Hd #13) ; REM-113 (Ab #41) ; RYT-007 (Cf #17) ; RYT-021 (Cf #8) ; RYT-031 (Bf #38) ; RYT-034 (Cf #56) ; RYT-036 (Bf #85) ; RYT-083 (Ie #64) ; RYT-084 (Ie #98) ; RYT-087 (Ce #16, #20) ; RYT-088 (Dd #23) ; RYT-089 (Dd #44) ; RYT-090 (Ce #46, #48, #49, #52) ; RYT-093 (Ef #20) ; SYN-004 (Fc #2) ; SYN-023 (Bd #17) ; SYN-043 (Cd #18) ; SYN-044 (Cd #21) ; SYN-059 (Cb #47) ; SYN-060 (Cb #57) ; SYN-070 (Hc #40 (Nuta 1/4), #42 (Siatka 1/8)) ; SYN-072 (Hc #28 (toutes), #48 (mesure), #67 (aucune), #78-79 (une à une), #80 (glissées ensemble)) ; SYN-075 (Hc #54 (dupliquer), #56 et #59 (copier, coller mesure 4), #84 (coller sur une autre piste)) ; SYN-077 (Ge #24, #28, #31) ; SYN-084 (Ge #53, #54, #58) ; SYN-086 (De #18) ; SYN-136 (De #70) ; SYN-137 (Id #20) ; TUT-009 (Jc #103) ; TUT-013 (Jc #57) ; TUT-050 (Jb #37) ; TUT-063 (Jd #29, #37, #41) ; TUT-077 (If #14) ; TUT-095 (Ee #43) ; TUT-098 (Ee #49) ; TUT-099 (Gc #38 et #41) ; TUT-101 (Ee #33) ; TUT-109 (Id #25) ; TUT-110 (Id #7) ; TUT-112 (Id #67) ; TUT-113 (Id #36).
- Une seule note, bonne : il manque un second avis (69) : ACC-012 (Hb #51) ; ACC-015 (Hb #6) ; ACC-019 (Hb #4) ; ACC-035 (Ia #10) ; ACC-043 (Ia #27) ; ACC-044 (Ia #28) ; ACC-049 (Ff #33) ; ACC-058 (Ga #53) ; ACC-077 (Ff #46) ; ACC-092 (Aa #32) ; LIV-023 (Ha #58, #86) ; LIV-029 (Fb #45) ; LIV-033 (Fb #53) ; LIV-049 (Gf #37) ; LIV-051 (Fe #4) ; LIV-055 (Fe #20) ; LIV-057 (Fe #87) ; LIV-065 (Dc #7, #8, #16) ; LIV-070 (Hf #13, #15) ; LIV-071 (Cc #5) ; LIV-072 (Hf #26) ; LIV-076 (Cc #16) ; LIV-090 (Ac #67) ; MOR-005 (Be #30) ; MOR-008 (Db #31) ; MOR-071 (Ib #38) ; MOR-074 (Ib #94) ; MOR-087 (Bc #50) ; REM-011 (Fd #18) ; REM-014 (Da #56) ; REM-021 (He #26) ; REM-027 (He #34) ; REM-029 (He #42) ; REM-057 (Ed #11) ; REM-059 (Ed #6) ; REM-061 (Ed #9) ; REM-103 (Hd #10) ; REM-104 (Hd #11) ; REM-105 (Hd #9) ; REM-106 (Ec #43) ; REM-107 (Ec #9) ; REM-110 (Ec #58) ; REM-111 (Ec #60) ; REM-115 (Ab #68) ; REM-116 (Ab #81) ; RYT-038 (Bf #37) ; RYT-074 (Fc #25) ; SYN-005 (Gb #39) ; SYN-022 (Bd #19) ; SYN-055 (Cb #29) ; SYN-067 (Hc #62 (tout voir), #68 (+), #70 (−)) ; SYN-069 (Hc #35-37 (4 à 1), #52-53 (1 à 8)) ; SYN-098 (Ba #84) ; SYN-101 (Fa #40) ; SYN-103 (Fa #110) ; SYN-105 (Fa #9) ; SYN-121 (Gb #22) ; TUT-004 (Ja #50) ; TUT-005 (Jf #19) ; TUT-022 (Je #53) ; TUT-044 (Jf #6) ; TUT-053 (Jb #2) ; TUT-065 (Ja #54) ; TUT-066 (Ja #49) ; TUT-070 (Ca #74) ; TUT-074 (If #28) ; TUT-079 (Ca #20) ; TUT-102 (Gc #26) ; TUT-103 (Gc #10).

**Rares (37).**
- Aucune note qui compte (3) : RYT-086 (Ie #44) ; SYN-045 (Cd #78) ; SYN-050 (Ef #87).
- Une seule note, avec réserve (24) : ACC-013 (Af #62) ; ACC-028 (Ga #7) ; ACC-090 (Aa #15) ; ACC-091 (Gd #28) ; ACC-124 (Ea #53) ; ACC-132 (Ea #106) ; LIV-024 (Ha #57, #60, #61, #64) ; LIV-048 (Gf #32) ; LIV-050 (Gf #45) ; LIV-064 (Dc #88, #89, #94) ; LIV-067 (Dc #11) ; MOR-077 (Df #31) ; MOR-079 (Df #44) ; MOR-133 (Ic #32) ; MOR-134 (Ic #34) ; MOR-135 (Ic #37) ; REM-124 (Ic #63) ; RYT-061 (Fc #14) ; RYT-091 (Ce #31, #37, #74) ; SYN-051 (Ef #33) ; SYN-079 (Ge #63, #64, #65) ; SYN-082 (Ge #50, #52) ; TUT-075 (If #9) ; TUT-108 (Gc #49 et #53).
- Une seule note, bonne : il manque un second avis (10) : ACC-046 (Eb #58) ; ACC-125 (Ea #57) ; LIV-047 (Gf #8) ; LIV-085 (Ac #8) ; LIV-097 (Ac #16) ; MOR-067 (Df #10) ; REM-114 (Ab #44) ; RYT-059 (Fc #7) ; SYN-087 (De #23) ; SYN-120 (Gb #38).

### À redonner à une vague suivante, jamais comptées comme bonnes

| Fonction | Siège | Pourquoi elle n'est pas jugée |
|---|---|---|
| REM-006 | Bb | « Annuler » hors du pouce gauche : à refaire à deux mains |
| SYN-092 | Ba | le bouton est vu, mais hors du pouce : choix jamais ouvert |
| SYN-045 | Cd | l'instrument ne s'est pas téléchargé sur le banc |
| SYN-050, SYN-106 | Ef, Fa | le sélecteur de fichiers du banc ne propose rien |
| SYN-122 | Gb | micro refusé sur le banc |
| LIV-031, LIV-032 | Fb | LIV-031 a été notée « oui » par Gf, il lui manque un avis ; LIV-032 n'a aucune note |
| LIV-077 | Hf | gestes groupés, écrans pas lus |
| RYT-079, RYT-081, RYT-086 | Ie | écoute que le banc n'entend pas (079) ; boutons vus mais hors du pouce (081, 086) |
| TUT-096 | Ee | faite, mais le banc disait « rien ne joue » pendant l'écoute |
| TUT-015, LIV-037 | Jb, Fb | faites en partie seulement |
| LIV-029, LIV-033 | Fb | bien notées au rejeu, pas jugées au premier passage coupé : il manque un second avis |

## 8. Créations et missions

| Niveau | Sièges | Créations finies / en partie | Missions réussies / en partie / non | Gestes | Gestes perdus | Touches dans le vide |
|---|---|---|---|---|---|---|
| Curieux | 2 | 1 / 1 | 1 / 1 / 0 | 216 | 12 | 29 |
| Débutant motivé | 13 | 11 / 2 | 7 / 6 / 0 | 1 503 | 69 | 206 |
| Moyen | 18 | 16 / 2 | 11 / 5 / 2 | 1 722 | 100 | 222 |
| Confirmé | 16 | 14 / 2 | 4 / 11 / 1 | 1 631 | 74 | 232 |
| Pro | 11 | 8 / 3 | 5 / 6 / 0 | 1 040 | 57 | 243 |
| **Total** | **60** | **50 / 10** | **28 / 29 / 3** | **6 112** | **312** | **932** |

| Famille | Sièges | Créations finies / en partie | Missions réussies / en partie / non | Gestes perdus |
|---|---|---|---|---|
| Premier morceau | 10 | 8 / 2 | 5 / 5 / 0 | 53 |
| Synthé | 9 | 9 / 0 | 1 / 6 / 2 | 35 |
| Pad Live | 8 | 8 / 0 | 2 / 6 / 0 | 40 |
| Remix et voix | 8 | 7 / 1 | 7 / 1 / 0 | 47 |
| Mon morceau | 6 | 6 / 0 | 4 / 2 / 0 | 32 |
| Exports | 4 | 3 / 1 | 2 / 1 / 1 | 18 |
| Tuto pro | 4 | 2 / 2 | 0 / 4 / 0 | 19 |
| Voix | 3 | 2 / 1 | 3 / 0 / 0 | 16 |
| Mode simple | 2 | 1 / 1 | 2 / 0 / 0 | 16 |
| Tuto facile | 2 | 1 / 1 | 1 / 1 / 0 | 15 |
| Boucle imposée | 2 | 1 / 1 | 0 / 2 / 0 | 9 |
| Projet vide | 2 | 2 / 0 | 1 / 1 / 0 | 12 |

## 9. Où les gestes se perdent

312 gestes perdus, notés par les testeurs. Ce qui revient :

- Rien ne se voit après une touche (76 fois). Par exemple ▶ ou « Écouter » sans effet visible : Ac #52, #54, #82.
- Bouton hors du pouce ou trop loin (une cinquantaine de fois).
- Bouton caché sous le bord, zone qui défile sans le montrer (31 fois) : Ab #29, Dd #89.
- Panneau fermé sans le vouloir (19 fois) ; Retour ou ✕ qui ramène ailleurs : Ad #44, Ca #96, Fd #21 et #32, Ee #58.
- Choisir la chanson dans le Remix : Ad #2, Bb #2 et #49.
- Savoir si l'enregistrement est armé ou parti, dans Pad Live : Ac #18 à #25, Cc #18 et #61.
- Trouver la partie qu'on vient d'ajouter, ou son nom : Bc #8 à #28, Ca #46 à #64.
- Trouver un style rangé dans une famille, sans recherche : Ab #14, Af #6, Ea #11.
- Trouver le micro d'un pad vide : Dc #28 et #29, Fe #21 et #29.
- Écran qui bouge sous le doigt : Ed #38, #71 et #87, Ef #46, Fc #9 et #27.
- Le mot « Effets » pour deux pages différentes : Fb #13 à #19.

## 10. Textes faux ou pas traduits, par langue

| Langue | Ce que les testeurs ont lu |
|---|---|
| Arabe | « باد Nappe 1 · Sélection Drill », « (pad 1) », virgules latines, « احفظ هذا الصوت », « دروب » ; « Quoi de neuf » entièrement en français (Ea #29) |
| Turc | « Şarkıyı .zip olarak kaydet » et « Şarkıyı paylaş (.zip) » pour la même action (Ec #68) |
| Chinois | « Sélection Drum & bass », « 底鼓（底鼓） », « 叮叮镲（叮叮镲） », 鼓 et 贝斯 confondus |
| Coréen | « 기성 분위기 », « “드림”가 », « 너는 », « 808 modernes », « Clap », « Percu 1 » |
| Portugais | « Rewind », « take » et « tomada » mélangés, « o M » |
| Allemand | « Bass Runder », « Loop von 8 Takte », « Abbrechen » et « Rückgängig » mélangés, « Synth » pour la basse |
| Italien | « Voix découpées », « M no », « 0 parametri », « pad live 16 » et « A16 », « Pads live », « charleston » et « hi-hat » |
| Anglais | « tchak », « Sélection », « Save the song as a .zip », C♯ à côté de E♭ |
| Espagnol et autres | « Lead trance », « Start? » |
| Japonais | « 全部また聞く » |
| Français | « ( (avant la séance) », « brique A », « Coupée », « 1 sons », « Pads enregistrés, pas M », « Effets · Remix », « Annulé : les accords » |
| Polonais | « (copie 2) », « Anuluj » et « Cofnij », « Otwórz w Rytmie » et « Perkusja », « Break », « Build-up », « Fade in » |
| Néerlandais | « Time », « Eenvoudig » et « Makkelijk » (Jd #206), « Geluid van: Synth » pour les accords (#165), « Deel Intro maken » (#51), « Delen » ambigu (#112) |
| Hindi | « Sélection Pop », « Piano à queue », « Lead », « Key: », « 50 s », « Bass music » |

## 11. Doutes tranchés

| Doute | Verdict | Preuve |
|---|---|---|
| D1, REM-006, siège Bb | Conduite, et règle du banc | Le banc refuse toute touche au-delà de 500 dp du pouce (`SeatOptions.kt:240`). « Annuler » était en haut de l'écran, tenu à gauche (#7 et #63). Détail pour l'appli : ce bouton est haut. La fonction reste « pas jugée ». |
| D2, Cb, bulle « couverte » | Banc | Le même point, refusé en #81, #83 et #89, a répondu en #92. |
| D2, Ce, écoute d'un son gardé | Banc | Le son a bien été joué : « Récents » passe de 3 à 4 (écran 101). Le banc n'écoute qu'au moment de la capture (`HumanTester.kt:1431`). |
| D2, Da, « pad Voix » | Juge | Le siège lit « “Vocals 1” is on live pad 1 » (écran 20), mais `SeatState.kt` ne cherche que dans deux listes de noms. Lu dans le code, pas rejoué. |
| D2, Db, champ sans curseur après ✕ | Appli, déjà connu (T12-36) | `NameField.kt:150` vide le champ sans y remettre le curseur. Vu aussi chez Hb, Fc, Fe, Bd, Ef et Ge. Réparation annoncée sur `rep-morceau`. Le cas de De n'a pas été retrouvé dans son journal. |
| D3, Eb, partage à la police 200 | Banc | Le glissé est refusé parce que le banc croit « Fermer le panneau » couvert par la feuille (#88 à #92). |
| D3, Ff, 2 pistes au lieu de 6 | Juge | `seat-metrics.py` (vers la ligne 664) écarte un morceau vide s'il a un style, et compte donc l'autre projet. |
| D4, Ha et Hf, gestes groupés | Conduite ; les notes tiennent | Les preuves de Hf sont toutes hors des écrans 77 à 99, sauf LIV-077, déjà « pas jugée ». Celles de Ha ont chacune leur écran. |
| D5, Je fini à 108 gestes | Conduite | Les notes d'avant tiennent, la mission reste « en partie ». |
| D5, Jd sans fenêtre de partage | Banc | L'appli demande bien le menu de partage. Ae et Gd ont la même panne. Le détail est en section 12. Au rejeu de Gd et de Jd, seuls en tête de leur machine Java, le menu s'ouvre et Jd voit « C'est prêt ». |

« Licences » : sur le code joué, aucun bouton n'ouvre cet écran (`LicensesScreen.kt:34`). Sur `paquet-47`, `rep-barres` et `rep-t17-retour`, les réglages l'appellent : déjà connu, réparation annoncée.

## 12. Incidents du banc et de la conduite

- Aucun siège interrompu par le banc : auto-tests verts dans les cinq discussions, aucun gel, aucun plantage de l'appli.
- **Panne neuve du banc, le partage muet.** Chez Ae (#105, #113, #130), Gd et Jd, « Partager » fabrique le fichier, puis ni menu ni « C'est prêt ».
  - Ce qui le montre : quand deux sièges se suivent dans la même machine Java, le second échoue si le premier a déjà partagé. C'est le cas de ces 3 sièges. Les 8 autres seconds sièges qui ont ouvert le menu suivaient un siège qui n'avait rien partagé. L'ordre des sièges est déduit des heures et des compteurs du journal.
  - Cause très probable, lue dans le code : `FileProvider` d'Android garde en mémoire les dossiers du premier siège, et refuse le fichier du second. Plusieurs tests du projet vident déjà cette mémoire (`Tour9ShareEveryEntryTest.kt`, `BenchShareTest.kt`), pas `HumanTester.kt`. Pas réparé non plus sur `rep-banc-sieges` ni `paquet-47`.
  - Sur un vrai téléphone, une seule appli tourne par processus : ce cas ne peut pas arriver.
  - Effet : deux missions sont notées « en partie » alors qu'il ne leur manquait que le partage : Gd (premier morceau) et Jd (tuto, chapitre 15 et Bravo). Les chiffres du rapport restent ceux du juge, sans correction.
  - Reste côté appli : si le menu d'Android ne peut pas s'ouvrir, rien ne le dit (`WavExporter.kt:108-134`). Noté ici, pas compté.
  - Réparation attendue : un test rouge avec deux sièges qui partagent l'un après l'autre, puis vider cette mémoire entre deux sièges.
- Sièges coupés par la conduite puis rejoués : Bb, Eb (à 91 gestes), Fb (à 26 gestes, appuis longs en série).
- Conduite : commandes groupées, sorties coupées par `head`, dossiers parents listés, Fc a vu un `ETAT.md`, quota d'images.
- Le banc dit « rien ne joue » pendant une écoute dans la bibliothèque ou en comparaison : Ee #71, Fe #13, Hf #37, Ie #45 et #93, Ce #41.
- Le banc ne montre pas une page ouverte dans le navigateur (`HumanTester.kt:1654`) : le rapport de test et le signalement de Ea (#42, #47, #106, #110) marchent d'après le code, le testeur ne pouvait pas le voir.
- Accordeur (Gb #8) et « Recaler sur le tempo » (He #55) échouent toujours sur le banc, faute du vrai moteur.
- Le juge oublie des pistes de synthé chez Fc et compte le mauvais projet chez Ff.
- Les sièges gardés dans git n'ont pas leurs fichiers `sound-N.txt` : un rejeu strict diverge dès le premier écran. Je les ai refaits dans mes copies à partir du journal. À garder à la prochaine vague.

## 13. Coût

Environ 310 $ pour la vague, **estimation** : `get_session` ne donne plus de prix, et les cinq discussions n'ont pas toutes compté de la même façon (43, 67 à 75, 88, 49 et 61 $). `prix.py` donne 322 $ pour un paquet. Les 300 sièges reviendraient à environ 1 626 $. Détail : `PRIX.md`.

## 14. Ce qui n'est pas vert

- Les 3 graves neufs, 119 gênes et 147 détails : rien n'est réparé, ce tri ne corrige pas.
- Le partage du banc : cause très probable, pas encore prouvée par un test à deux sièges.
- 212 fonctions pas jugées sur 278 touchées.
- Les défauts non rejoués (sections 4 et 5) ne tiennent que sur l'écran du siège.
- La musique coupée à l'ouverture des sons (Ie) se reproduit, mais sa cause n'est pas trouvée ; d'autres sièges font les mêmes gestes sans l'avoir.
- Défauts connus : aucune réparation n'a été vérifiée ici, elles restent « annoncées ». Sept n'ont pas de branche, et d'autres n'ont que le test rouge (section 6).
- Le coût est une estimation.

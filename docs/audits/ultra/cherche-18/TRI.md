# Tri des défauts CHERCHE-18 et de la vague 1 (passe 1)

Sources : neuf rapports de zone (`docs/audits/ultra/cherche-18/<zone>.md` sur leurs branches `eq/cherche-*`) et `RAPPORT-VAGUE-1.md` (24ba57d03). La zone RYTHME viendra en passe 2. Tri fait en lisant le code d’`eq/paquet-47` ad557a3e0 et les rapports `rep-*` ; aucun test n’a été joué pour ce tri.

## 1. Compte

Aucun bloquant.

| Gravité | Total lu | En lots | À part | Doublon | Déjà réparé | À rejouer |
|---|---|---|---|---|---|---|
| grave | 44 | 40 | 0 | 4 | 0 | 0 |
| gêne | 433 | 396 | 7 | 11 | 4 | 15 |
| détail | 321 | 282 | 6 | 6 | 10 | 17 |
| sans gravité (C18-fichiers-03, retiré par sa zone) | 1 | 0 | 0 | 1 | 0 | 0 |
| **Total** | **799** | **718** | **13** | **22** | **14** | **32** |

| Source | Total | En lots | À part | Doublon | Réparé | À rejouer |
|---|---|---|---|---|---|---|
| remix | 210 | 197 | 0 | 7 | 6 | 0 |
| live | 134 | 131 | 0 | 2 | 1 | 0 |
| langues | 31 | 30 | 0 | 0 | 1 | 0 |
| parcours | 15 | 12 | 0 | 3 | 0 | 0 |
| notes | 21 | 21 | 0 | 0 | 0 | 0 |
| tuto | 11 | 10 | 0 | 1 | 0 | 0 |
| fichiers | 39 | 30 | 5 | 4 | 0 | 0 |
| morceau | 36 | 35 | 0 | 0 | 1 | 0 |
| moteur | 36 | 35 | 0 | 1 | 0 | 0 |
| V1 | 266 | 217 | 8 | 4 | 5 | 32 |

Parmi les 718 défauts en lots, 28 sont des « restes » : une partie est déjà réparée. 218 n’ont pas de test rouge écrit (dont tous ceux de la vague 1). Les V1-001 à 004, déjà réparés sur `eq/rep-v1-graves`, ne sont pas dans ce compte.

## 2. Ce que le chef doit trancher

1. **V1-007 contre C18-live-62** (C18T-26, C18T-47) : que fait ▶ de Pad Live quand aucun pad n’est allumé ? V1-007 veut que les pads éteints restent éteints. C18-live-62 veut que ▶ lance mes boucles, même si un « Coup » résonne encore. Aujourd’hui ▶ lance la première rangée qui a une boucle : c’est voulu (V26-17, `padlive/PadLiveController.kt:127-142`) et exigé par `V26PadLivePlaySoundsTest#playWithNothingPlayingLaunchesTheFirstLoopRow`. Avis du trieur : garder C18-live-62 et corriger seulement l’aide pour V1-007 (`PadLiveScreen.kt:265`).
2. **V1-238 contre C18-live-104** (C18T-31, le même lot) : « Roulement », doigt levé. V1-238 veut que l’étiquette revienne au repos, C18-live-104 que la vitesse choisie reste pour la prochaine fois. `HeldFx.kt` garde exprès la dernière vitesse, et l’étiquette la montre. Avis du trieur : garder la vitesse (C18-live-104) et fermer V1-238, ou montrer l’étiquette au repos sans oublier la vitesse.
3. **Les 13 défauts à part** (§ 6), dont le lot 4 de FICHIERS (Mode retours).
4. **Découper ou non `RhythmViewModel.kt`** : 12 lots le veulent, l’un après l’autre ; c’est lui qui fait la longueur du chantier. Un lot technique qui le découpe d’abord les rendrait en partie parallèles, au prix d’un risque sur tout le reste. Avis du trieur : ouvrir les premiers lots sans attendre, et ne découper que si la file bloque.
5. **Conflits de fusion** entre `eq/paquet-47`, `eq/rep-t17-feuilles`, `eq/rep-t17-sons` et `eq/rep-tuto-5` : pas essayés ici. Mieux vaut une seule tête d’intégration qui les contienne avant d’ouvrir les lots.
6. **Choix déjà connus du plan**, non rouverts ici : N37-a, N12e, N11j, N16-c, N27, T16-04, T17-43, T17-91, N25.

## 3. Doublons écartés

| Écarté | Gardé | Sujet |
|---|---|---|
| C18-remix-50 | C18-live-19 | une brique qui n'a qu'un passage de la chanson est prise pour une brique libre |
| C18-remix-51 | C18-live-20 | la copie d'une brique perd son passage de la chanson |
| C18-remix-71 | C18-live-42 | la brique garde le nom du passage remplacé |
| C18-remix-99 | C18-notes-15 | une prise sur une piste gelée s'écrit sans qu'on l'entende |
| C18-remix-105 | C18-live-15 | ■ pendant l'enregistrement d'une case du Live fait perdre la prise |
| C18-live-91 | C18-remix-130 | Une longue prise au micro se pose et boucle toute seule pendant qu’on chante, le bandeau disant toujours « enregistre » |
| C18-remix-139 | C18-live-90 | une deuxième case du Live enregistrée à la suite de la première : « ■ Fin » ne coupe plus le micro |
| C18-parcours-02 | C18-fichiers-01 | · Mes projets › ⋯ › version d'avant la dernière séance |
| C18-remix-197 | C18-parcours-04 | « Copie d'avant la dernière séance » revient sans sa chanson, l'appli l'a jetée |
| C18-parcours-10 | C18-fichiers-02 | · Mes projets › version d'avant la séance, mode Simple ou Pro |
| C18-fichiers-04 | C18-parcours-08 | un morceau importé prend un nom déjà pris |
| C18-fichiers-27 | C18-parcours-08 | la même démo ouverte deux fois donne deux projets du même nom |
| C18-parcours-06 | C18-fichiers-25 | · Nouveau morceau › nom tapé › « Fais-moi un morceau » › ✕ |
| V1-083 | C18-fichiers-25 | L'assistant propose pour un morceau neuf le nom du morceau précédent. |
| C18-tuto-11 | C18-parcours-03 | C18-tuto-11 : téléphone plein : ni la bienvenue ni « J'apprends » ne disent pourquoi rien ne s'ouvre (gêne) |
| C18-fichiers-33 | C18-live-81 | « Pistes séparées » d'une perf : un pad manque sans un mot |
| C18-live-54 | C18-moteur-36 | Dans l’exemple d’un défi, un pad fait d’un fichier du téléphone reste muet |
| C18-moteur-30 | C18-live-01 | Une boucle qui suit le tempo ne le suit plus dans la prise |
| V1-252 | C18-remix-151 | « 3 bouts choisis · 0:00 au total » : la durée est fausse pour des bouts courts |
| V1-107 | C18-remix-173 | Supprimer une chanson est refusé parce qu'un morceau à la corbeille s'en sert, sans dire comment faire |
| V1-210 | V1-209 | La même partie est « Partie 2 » dans la liste et « Partie 3 » dans sa fiche. |
| C18-fichiers-03 | T17-86 | C18-fichiers-03 : retiré, doublon de T17-86 |

### Même défaut qu’une ligne déjà écrite dans `PLAN-REPARATIONS.md`
Encore présent dans `eq/paquet-47`, donc gardé ici sous son numéro neuf ; à rayer du plan en même temps :
langues-04 = LP-PETITS ; V1-244 = REV-L1209 ; V1-248 = REV-L1074 ; V1-269 = T17-44 ; V1-053 = T17-106 ; V1-155 = T17-93 ; V1-104 = T17-21 ; V1-118 = DIALOG-61 ; V1-257 = T12-15 ; V1-131 = TUTOA-61 ; V1-066 = T12-20 ; proches : V1-243 et T17-95, V1-067 et T17-61/62.

### Remix et rythme : à appliquer en passe 2
Annoncés par les rapports, pas encore relus dans le rapport RYTHME. Numéro remix = numéro rythme :
41=88 ; 42=89 ; 44=261 ; 45=32 ; 46=30 ; 47=24 ; 50=147 ; 51=108 ; 52=26 ; 53=114 ; 54=214 ; 55=31 ; 66=233 ; 69=27 ; 77=112 ; 84=161 ; 87=29 ; 91=267 ; 92=28 ; 95=148 ; 98=159 ; 99=160 ; 103=199 ; 105=34 ; 106=270 ; 111=41 ; 114=209 ; 116=142 ; 117=198 ; 118=146 et 96 ; 126=239 ; 127=212 ; 128=92 ; 129=45 ; 138=201 ; 142=95 ; 155=101 ; 158=43 ; et fichiers-36 = rythme-129.

## 4. Déjà réparés (14), à ne pas refaire

| Défaut | Gravité | Par | Preuve lue |
|---|---|---|---|
| C18-live-105 | détail | RESTES-B | PlayedTakeSheet.kt (pf) PlayedButton : 2 lignes et WholeWordsAutoSize(10.sp) + tight ; RepRestesBSmallTextTest (pf, l.163-190) exige le mot entier pour Recording(12), à 360 dp, 100 % et 130 %… |
| V1-186 | détail | TUTO-4 | ui/PlayStrip.kt:415-425 (tuto5) : « départ » et la mesure s'affichent avant de jouer. |
| V1-018 | gêne | T17-86 | projects/ProjectsScreen.kt:350 et 369-382 (p47) : l'origine de la copie (copyReason) a sa propre ligne, le nom garde la sienne. |
| V1-128 | détail | eq/paquet-47 | LiveScreen.kt:902 environ et DefaultNames.kt:24 (p47) : dans les 14 langues le message porte le nom traduit de la piste |
| C18-remix-74 | gêne | REP-T17-PRISES | PlayedMemory.kt:132 (p47) : la fenêtre se compte depuis le dernier événement joué, plus depuis le toucher du bouton |
| C18-remix-36 | gêne | REP-T17-REMIX | StemBoardRouter.kt:350-351 et 432-434 (p47) : le message dit « Coupé à la mesure : la boucle dure … » (longueur dite en temps, pas « 32 mesures ») |
| C18-langues-12 | détail | REP-T17-LIVE | LiveScreen.kt:840 (`takeNote`) (p47) : phrase raccourcie « Enregistré sans le bouton M (muet). Break : ■. » ; rep_t17_live.json polonais « … Przerwa: ■. », 2 lignes qui rétrécissent (`FitText`…) |
| V1-188 | détail | SEA-01 (ancien lot, avant les 28) | SessionScreen.kt:608-655 (p47) : le bouton touché garde sa place après l'ajout (SEA-01, T3), tenu par Tour9AddKeepsPlaceTest. |
| C18-morceau-16 | détail | REP-T17-MIX | MixerScreen.kt:322 (pf) : padNames = openPadNames() ; test RepT17MixConsoleTest#aSoundIPutOnAPadIsListedByItsName |
| V1-206 | détail | T16-05 (PIANO-TOUCHER) | Notes.kt:190 (p47) : noteAt couvre toute la longueur (tick >= start && tick < end), et PianoRoll.kt:1282 enlève la note ; test PianoRollRound2Test#aTapOnANoteWithThePencilRemovesIt |
| C18-remix-37 | détail | REP-T17-REMIX | StemBoardRouter.kt:414 (p47) : pieceName lit le nom donné dans l'atelier ; prouvé par RepT17RemixNamesTest#aPieceKeepsItsNameWhereverItIsPut (lu, non rejoué) |
| C18-remix-69 | gêne | REP-T17-PRISES | PlayedMemory.kt:140-142 (p47) : la fenêtre se mesure depuis la dernière note jouée (« from = last - bars*bar »), plus depuis l'heure du moment ; le tempo n'y change donc rien. |
| C18-remix-102 | détail | REP-T17-PRISES | RhythmViewModel.kt:10203-10205 (p47) : takenElsewhere() vide la mémoire pendant une prise (« played.clear() »), « Garder » ne peut plus la doubler. |
| C18-remix-75 | détail | REP-T17-PRISES | RhythmViewModel.kt:10271 (p47) : « played.clear(keys, pads) » n'oublie que ce qui vient d'être gardé. |

Lu dans le code, non rejoué : à confirmer par un testeur avant d’être dits « corrigés ».

## 5. À rejouer avant tout lot (32)

Le code ne permet pas de dire si le défaut existe encore. Un testeur neuf les joue ; ceux qui restent rouges font un lot.

| Défaut | Gravité | Sujet | Pourquoi le doute |
|---|---|---|---|
| V1-190 | détail | Quand le nom du pad prend deux lignes, « 4 mesures » est rogné | Pad Live n'écrit plus « 4 mesures » sur le pad (PadLiveScreen.kt:892-899, p47) ; la carte des pads live écrit « 4 mes. » en FitText (LivePadsCard.kt:218-227, Plurals.kt:7). Paraît réparé… |
| V1-049 | gêne | Ouvrir « Changer le son » coupe le morceau, qui ne repart pas au retour. | PadModes.kt:110 → AppRoot.kt:4597 et 718 (p47, idem pf et sons) : ni l'ouverture, ni la pré-écoute (SoundLibraryViewModel.kt:503-585), ni closed() n'arrêtent le transport dans ce que j'ai lu… |
| V1-041 | gêne | Après l'écoute d'une seule partie, elle reste en boucle jusqu'à ce qu'on arrête et relance | RhythmViewModel.kt:10607-10622 (p47) : « ▶ le morceau » (toggleWholeSong) éteint déjà la boucle et joue tout ; mais le ▶ général (togglePlay…) |
| V1-030 | gêne | « Annuler » apparaît à la place exacte de « Fermer » : le son choisi est défait par erreur. | ui/AppRoot.kt:6000 et padlive/PadLivePages.kt:365 (pf) : « ↶ Annuler » et le choix du pad existent bien ; la place exacte à l'écran dépend du rendu, non regardé. |
| V1-023 | gêne | « Je le fais » rouvre le panneau du tuto par-dessus la case à adoucir, qui n'est pas marquée. | tuto/TutoController.kt:786-790 (tuto5) : doIt() est écrit pour replier le panneau et allumer le contrôle ; la réouverture n'est pas retrouvée par lecture. |
| V1-169 | détail | Fermer le panneau du son d'un pad m'amène dans Rythme au lieu du Clavier où j'étais. | ui/AppRoot.kt:1125 et 1155 (pf) : seuls endroits qui posent AppTab.Rythme, aucun à la fermeture du panneau ; cause non retrouvée (voisin : T17-RETOUR). |
| V1-050 | gêne | « Continuer Ma première chanson » s'affiche sans rien de commencé et repart toujours à l'étape 1. | onboarding/LaunchChoice.kt:430-450 (pf) : « Continuer » s'affiche dès qu'un projet existe ; la reprise à l'étape 1 n'est pas prouvée par lecture. |
| V1-046 | gêne | En paysage, le champ du nom est écrasé en un trait orange : on tape à l'aveugle. | ui/NameField.kt:38-98 (pf) : rien de propre au téléphone couché ; l'écrasement du champ dépend du rendu, non regardé. |
| V1-235 | détail | « Renommer » ouvre le champ sans curseur ni clavier, il faut encore le toucher. | ui/NameField.kt:46 (pf) : requestFocus() sans keyboard.show() ; le clavier absent n'est pas prouvé par lecture (voisin du plan : T12-36). |
| V1-228 | détail | La lecture affiche « 0:56 / 0:04 » pendant qu'une partie tourne en boucle | session/SessionScreen.kt:823 et session/TimelineScreen.kt:783 (pf) : temps écoulé / durée affichés sans borne ; le cas « partie en boucle » n'est pas rejoué. |
| V1-195 | détail | Le message de suppression est coupé avant « corbeille (30 jours) ». | projects/ProjectsScreen.kt:238 (pf) : texte en weight(1f) sans maxLines ; aucune coupe visible dans le code, rendu non regardé. |
| V1-042 | gêne | « Enregistrer la note » ne répond pas quand on touche son milieu, seulement tout en haut. | retours/RetoursUi.kt:286-308 (pf) : bouton normal et imePadding ; la zone morte ne se voit pas par lecture. |
| V1-065 | gêne | Guide ouvert, la page Partager est coupée à mi-hauteur et le vide dessous ne défile pas. | export/ShareSheet.kt et guide/GuidePanel.kt (pf) : la coupe avec le Guide ouvert dépend du rendu, non regardé. |
| V1-170 | détail | Glisser pour remonter la liste ferme la feuille de partage. | export/ShareSheet.kt:779 (pf) : la page défile ; le conflit de geste avec la feuille n'est pas rejoué. |
| V1-091 | gêne | La page Partager annonce « ↓ La suite » mais ne descend pas quand on glisse. | export/ShareSheet.kt:779 (pf) : MoreBelowHint et verticalScroll existent ; le glissement bloqué n'est pas rejoué. |
| V1-216 | détail | Toucher « Streaming » fait glisser la feuille, les formats et « Partager » disparaissent. | export/ShareSheet.kt:886-917 (pf) : les rangées changent avec la cible ; le saut de la feuille n'est pas rejoué. |
| V1-211 | détail | En grands caractères, l'onglet « Mon morceau » touche le bord gauche de l'écran | ui/Spaces.kt:119 (pf) : la place de l'onglet en grands caractères dépend du rendu, non regardé. |
| V1-088 | gêne | En lettres 200 %, les noms des onglets du bas deviennent des points illisibles après le chapitre 7. | ui/Spaces.kt:183-199 (pf) : taille commune qui rétrécit, puis points de suspension au plancher ; EcransRestesTabBarTest exige déjà les noms entiers à 200 %, le cas signalé n'est pas rejoué. |
| V1-011 | gêne | En gros texte, ↶ ↷ et Partager ne se voient plus dans la barre du bas. | ui/ThumbBar.kt:76 (pf) : taille commune des mots déjà en place ; icônes en gros texte non regardées (voisin du plan : L-C6). |
| V1-104 | gêne | Le retour depuis un pack ferme tout le choix de son au lieu de rendre la liste des dossiers. | SoundShelfBrowser.kt:389 (pf, sons) BackHandler(enabled = at.isNotEmpty() && moved) { go(parent) } remonte au dossier… |
| V1-114 | gêne | « Y aller » laisse « + B · Intro » caché sous le panneau du tuto : j'ajoute la mauvaise partie. | SessionScreen.kt:655 (p47) : la rangée « song_add » est bien un repère amené au-dessus du panneau (Spotlight.kt reveal), mais c'est la rangée entière qui est visée… |
| V1-150 | détail | En coréen, le pad reste « Clap (pad 16) » en anglais, répété dans le titre. | Console.kt:565 et AppRoot.kt:790, 873 (p47) : titre « pad N (nom) » ; le coréen a « Clap » dans sa table ; non vérifié : si le nom du pad 16 (enregistré dans le projet) passe par la traduction… |
| V1-184 | détail | Le morceau commence par « Intro 2 », « Intro » vient après | PartIntents.kt:146-155 (p47) : seule source vue, varier la première occurrence la nomme « Intro 2 » ; non vérifié : si c'est bien le chemin du retour (SongSections ne peut pas la donner) |
| V1-194 | détail | Dans Structure, « 16 mes. » est tranché à droite. | SessionScreen.kt:1143-1157 (p47, pf) : largeur fixe de 64 dp, une ligne ; Tour9StructureLabelsTest exige déjà « N mes. » non coupé (320 dp à 130 %, 360 dp à 200 %) : cas restant non trouvé, à rejouer. |
| V1-182 | détail | Chanson dépliée, le haut-parleur est écrasé en deux traits illisibles | TimelineScreen.kt:1150-1155 (p47, pf) : les boutons M et haut-parleur (32 dp) partagent la hauteur de la ligne avec le titre et s'écrasent si elle est basse ; déduit du code, non mesuré. |
| V1-201 | détail | En allemand à 130 %, « Durchgänge » est coupé, le « e » seul à la ligne. | SongVersionsSheet.kt:75-80 et 137-152 (p47, pf) : dans la ligne du temps ce texte n'est que lu par l'accessibilité (l.1486) ; « Versions du morceau » passe en colonne quand c'est trop étroit… |
| V1-223 | détail | « Parties différentes » est haché dans une colonne trop étroite. | SongVersionsSheet.kt:137-152 (p47, pf) : les boutons passent dessous au-delà de trois lignes, mais rien n'interdit de couper un mot ; non mesuré ; même texte que V1-201. |
| V1-179 | détail | Le Guide reste sur « Change un son » jusqu'à la fin du premier morceau, seul le pourcentage monte | GuideStart.kt:33-52 et GuideAnalyzer.kt:265 (p47, identique dans pf) : un son de piste, de pad ou de 303 changé coche déjà la carte (GuideFusionTest, GuideJourneyTest le montrent) |
| V1-181 | détail | Le nom du son s'affiche avec des guillemets français dans des guillemets coréens. | WizardScreen.kt:163-166 (p47) : tr("Écouter « %s »") est bien traduit “%s” 듣기 et aucune valeur coréenne ne contient « » ; je n'ai pas trouvé d'où viennent les guillemets français |
| V1-110 | gêne | Dans « Découper la chanson », toucher le tempo ne fait rien, puis le panneau s'ouvre en quittant l'écran. | UnderTopBar.kt:75, 82-85 et AppRoot.kt:2900 (p47 ; pf:3003) : partout où la barre est affichée elle ouvre elle-même TempoSheet, et CutScreen n'a aucun tempo ; je n'ai pas trouvé la cause du retard… |
| V1-082 | gêne | Toucher le bas du bouton orange du modèle ferme la fenêtre (un « Plus tard » invisible prend le toucher). | RemixScreen.kt:755-776 (p47, pf) : bouton au texte long et « Plus tard » dans la même fenêtre, code inchangé ; le chevauchement ne se prouve pas à la lecture, à mesurer sur écran. |
| V1-225 | détail | « Mettre dans mon projet » fait disparaître les pistes vides sans un mot. | RhythmViewModel.useSong ~6828-6885 (p47, pf) : aucun retrait de pistes vides trouvé, ni message ; peut-être seulement cachées à l'affichage : à rejouer pour trouver la cause |

## 6. À part (13) : contraires à une décision, ou Mode retours

| Défaut | Gravité | Sujet | Raison |
|---|---|---|---|
| V1-191 | détail | « Enregistrer ma mélodie » crée une seconde piste sans demander, celle choisie reste vide. | docs/DECISIONS.md:745 « écrit sur sa propre piste « Ma mélodie » … jamais sur le riff de l'assistant ni dans la basse » ; docs/DECISIONS.md:1714 (G6-1 gardé comme voulu) |
| V1-140 | détail | L'appui long sur un pad plein écran, pour le régler, joue aussi le son | docs/DECISIONS.md:947 « un « coup » part au doigt posé (comme une vraie pad) ; une boucle […] part au doigt levé, pour qu'un appui long […] ne la lance jamais » (ligne non signée de Benjamin) |
| V1-057 | gêne | Le cadenas et l'effet « À l'envers » du Live s'éteignent sans un mot après un tour dans Structure. | docs/DECISIONS.md:282 « Déverrouiller ou quitter la page relâche tout. » ; aussi :291 « La page Live remet ses effets au repos en se fermant » (lignes non signées de Benjamin) |
| V1-249 | détail | Toucher « 90 » ferme la feuille Tempo, alors que + et − la laissent ouverte. | docs/DECISIONS.md:382 : « puces 70 / 90 / 120 / 140 / 174 (un toucher et la feuille se ferme : 2 gestes) » |
| V1-086 | gêne | « Extraire la voix d'une chanson » rouvre le projet déjà commencé au lieu d'un nouveau morceau | docs/DECISIONS.md:853 : « avec un projet ouvert, le Remix s'ouvre directement ; sans projet, « Simple ou Pro ? » puis un projet « Remix » créé » |
| V1-203 | détail | Le nom de l'écran en tête de la note reste en français (« Mixeur ») dans l'appli en arabe. | docs/DECISIONS.md:792 : « textes du tuto et du Mode retours en français seulement pendant la mise au point (demande de Benjamin) » (temporaire) |
| V1-066 | gêne | « ↓ La suite » de la carte du Guide ne fait rien. | choix N25 déjà connu (T12-20) |
| C18-fichiers-21 | détail | Mode retours : la vidéo 10 passe avant la 2 | lot 4 de FICHIERS (n° 6 à 10), Mode retours : le chef décide |
| C18-fichiers-22 | gêne | Mode retours : les notes de deux enregistrements renvoient à la même « Vidéo 1 » | lot 4 de FICHIERS (n° 6 à 10), Mode retours : le chef décide |
| C18-fichiers-23 | gêne | Mode retours : le fichier de notes qui n'a pas pu se faire n'est pas dit | lot 4 de FICHIERS (n° 6 à 10), Mode retours : le chef décide |
| C18-fichiers-24 | détail | Mode retours : « Note enregistrée » alors qu'elle n'est pas écrite | lot 4 de FICHIERS (n° 6 à 10), Mode retours : le chef décide |
| C18-fichiers-37 | gêne | Mode retours : une vidéo inachevée est proposée comme une vraie | lot 4 de FICHIERS (n° 6 à 10), Mode retours : le chef décide |
| V1-085 | gêne | La note en cours d'écriture disparaît sans avertissement quand le panneau de notes se ferme. | Mode retours : à décider avec les cinq de FICHIERS |

V1-041 est aussi contraire à `docs/DECISIONS.md:379` ; il reste au § 5 parce que le défaut lui-même est douteux.

## 7. Lots, dans l’ordre d’ouverture

57 lots de 6 à 15 défauts, fiches `docs/lots/C18T-NN.md`. Un lot s’ouvre dès que chaque lot de sa colonne « Après » a dit « fini <sha> ». Vérifié par script : deux lots sans ordre entre eux ne partagent aucun fichier permis ni aucun ancien test à changer.
Base commune : `eq/paquet-47` ad557a3e0, puis selon la colonne : F = `eq/rep-t17-feuilles` 514790a8e (contient approot, restes-b, t17-mix, t17-retour, t17-annuler et v1-graves), S = `eq/rep-t17-sons` 597e5bb45, T = `eq/rep-tuto-5` efed0f14e (contient tuto-4). On fusionne ces têtes dans `eq/paquet-47`, jamais l’inverse. `eq/paquet-48` 1eaa6cf20 n’est pas une base : bloqué au portail.

| Lot | Sujet | Graves | Gênes | Détails | Après | Base en plus |
|---|---|---|---|---|---|---|
| C18T-01 | Zones de texte des lots C18T, puis petits mots faux | 0 | 1 | 6 | aucun | S |
| C18T-02 | Prises au micro : rien ne se perd, rien ne se décale | 6 | 8 | 1 | aucun | F |
| C18T-03 | Tableau des pistes séparées : envoyer un bout sans casser le morceau | 3 | 8 | 3 | aucun | F |
| C18T-04 | Clavier du synthé et touches | 1 | 3 | 5 | aucun | rien |
| C18T-05 | Pads en direct : la prise gardée et ses fichiers | 1 | 6 | 7 | aucun | F |
| C18T-06 | Bibliothèque et mes sons | 1 | 4 | 5 | aucun | FS |
| C18T-07 | Accueil et morceaux : téléphone plein, retours, copies | 1 | 8 | 2 | aucun | FS |
| C18T-08 | Guide | 0 | 5 | 3 | aucun | T |
| C18T-09 | Découpe : couper, enlever, annuler juste | 1 | 8 | 4 | aucun | rien |
| C18T-10 | Générer, analyse, enregistrer quoi | 0 | 3 | 6 | aucun | F |
| C18T-11 | Parties de la chanson et feuille d'import | 1 | 3 | 4 | aucun | rien |
| C18T-12 | Moteur : lancement des boucles, mixeur, effets | 3 | 5 | 2 | 03 | rien |
| C18T-13 | Cases audio du Live | 5 | 7 | 1 | 02, 04 | F |
| C18T-14 | Atelier : les bouts gardés et leurs gestes | 1 | 8 | 6 | 03 | rien |
| C18T-15 | Défis et mode fête | 1 | 2 | 4 | aucun | F |
| C18T-16 | Mix : effets, courbes, master | 0 | 4 | 9 | aucun | F |
| C18T-17 | Live : effets et pavé XY | 0 | 7 | 4 | aucun | rien |
| C18T-18 | Piano roll | 0 | 7 | 6 | aucun | rien |
| C18T-19 | Moteur : pistes séparées, moteur général, synthé | 1 | 9 | 1 | 12 | rien |
| C18T-20 | Prises du Live | 7 | 5 | 3 | 05, 13 | F |
| C18T-21 | Export et pads dans les fichiers | 5 | 6 | 3 | 06, 07, 19, 20 | FS |
| C18T-22 | Modèle du Live : scènes, cases, prises rejouées | 0 | 14 | 1 | 20 | F |
| C18T-23 | Prises de notes : quantifier, garder, refaire | 1 | 10 | 4 | 21 | F |
| C18T-24 | Morceaux enregistrés : copies, corbeille, noms | 0 | 6 | 8 | 01, 21 | S |
| C18T-25 | Parties du morceau : ajouter, régler, finir | 0 | 12 | 3 | 22 | F |
| C18T-26 | Pads en direct : jouer juste | 0 | 11 | 3 | 21 | F |
| C18T-27 | Partager et exporter | 0 | 2 | 10 | 21 | F |
| C18T-28 | Calage et tempo de la chanson | 1 | 11 | 2 | 14, 23 | F |
| C18T-29 | Tuto : les étapes disent vrai | 0 | 10 | 1 | 08, 24 | T |
| C18T-30 | Séparation des pistes : attendre, reprendre, dire | 0 | 4 | 7 | 24 | rien |
| C18T-31 | Écran des pads en direct : mots et place | 0 | 6 | 8 | 26 | F |
| C18T-32 | Assistant et téléchargement des sons | 0 | 6 | 6 | 24 | S |
| C18T-33 | Page Remix : lire et comprendre | 0 | 11 | 4 | 09, 24, 28 | rien |
| C18T-34 | Page des morceaux et mise à jour | 0 | 11 | 3 | 29 | rien |
| C18T-35 | Clavier et prises de notes, suite | 0 | 11 | 4 | 10, 22, 28 | F |
| C18T-36 | Rythme : fiches des pads, mots entiers | 0 | 3 | 10 | 29 | F |
| C18T-37 | Moteur : voix des instruments et pistes audio | 0 | 5 | 4 | 28 | rien |
| C18T-38 | Écran du Live | 0 | 5 | 8 | 34 | rien |
| C18T-39 | Découpe : messages et gestes | 0 | 11 | 4 | 33 | rien |
| C18T-40 | MIDI, lecture de fichiers, rapport de bug | 0 | 6 | 7 | 33 | F |
| C18T-41 | Jouer en direct | 0 | 13 | 2 | 25, 35, 38 | F |
| C18T-42 | Tableau des pistes séparées : écran et tri | 0 | 3 | 11 | 39 | rien |
| C18T-43 | Messages qui couvrent, pages où l'on arrive | 0 | 10 | 5 | 08, 26, 27, 35, 40 | FT |
| C18T-44 | Barres communes, tempo, premier choix | 0 | 2 | 6 | 30, 38 | T |
| C18T-45 | Structure et ligne du temps | 0 | 4 | 8 | 41 | F |
| C18T-46 | Découpe : courbe et destinations | 0 | 6 | 9 | 42 | rien |
| C18T-47 | Effets et annulations | 0 | 12 | 3 | 15, 16, 17, 26, 41 | F |
| C18T-48 | Acid 303 et raccourcis du piano roll | 0 | 6 | 5 | 18, 29, 43 | rien |
| C18T-49 | Remix : revenir au bon endroit | 0 | 13 | 2 | 11, 30, 36, 43, 45, 46 | F |
| C18T-50 | Écran des pads en direct, suite | 0 | 6 | 4 | 31, 43, 47 | F |
| C18T-51 | Menus des cases du Live | 0 | 7 | 4 | 47 | F |
| C18T-52 | Chanson, suite | 0 | 12 | 3 | 47, 49 | F |
| C18T-53 | Tuto : textes et place du panneau | 0 | 0 | 15 | 48, 49 | T |
| C18T-54 | Pistes et messages | 0 | 10 | 5 | 44, 52, 53 | FST |
| C18T-55 | Pistes audio, instruments et restes de feuilles | 0 | 2 | 9 | 54 | FT |
| C18T-56 | Tuto et accueil : reprendre au bon endroit | 0 | 8 | 4 | 32, 50, 54 | FST |
| C18T-57 | Derniers restes du grand fichier | 0 | 10 | 5 | 55, 56 | F |

**Ouvrables tout de suite, dix au plus à la fois : 01, 02, 03, 04, 05, 06, 07, 08, 09, 10, 11, 15, 16, 17, 18** (15 lots). Le lot 01 pousse d’abord un commit qui déclare les zones de texte `c18t_01` à `c18t_57` dans `I18n.kt` ; les autres le prennent avant leur « fini ».

Ordre simulé à dix de front, si tous les lots duraient pareil : 1) 01 ; 2) 02 03 04 05 06 07 08 09 10 11 ; 3) 12 13 14 15 16 17 18 ; 4) 19 20 ; 5) 21 22 ; 6) 23 24 25 26 27 ; 7) 28 29 30 31 32 ; 8) 33 34 35 36 37 ; 9) 38 39 40 ; 10) 41 42 43 44 ; 11) 45 46 47 48 ; 12) 49 50 51 ; 13) 52 53 ; 14) 54 ; 15) 55 56 ; 16) 57. Soit 16 vagues ; en vrai chaque lot part dès que ses « Après » sont finis.

Chaînes par gros fichier :
- `RhythmViewModel.kt` : 02 → 13 → 20 → 21 → 23 → 28 → 35 → 41 → 47 → 52 → 54 → 57
- `AppRoot.kt` : 07 → 35 → 43 → 49 → 54 → 56 → 57
- `Challenge.kt` : 15 → 47 → 50
- `PerfShare.kt` : 05 → 21 → 50
- `SoundLibraryViewModel.kt` : 07 → 21 → 24 → 32 → 56
- Tuto (zone unique, un lot à la fois) : 08 → 29 → 53 → 56

## 8. Les graves

| Défaut | Lot | Phrase d’acceptation |
|---|---|---|
| C18-moteur-31 | 02 | Les mesures que je refais remplacent exactement ces mesures-là, quel que soit le fichier. |
| C18-moteur-32 | 02 | La mesure refaite est là en entier, à sa place, même si l'ancienne prise commençait au milieu. |
| C18-remix-110 | 02 | Quoi que je touche pendant que je chante, ma prise est là quand j'arrête. |
| C18-remix-133 | 02 | Je chante le Refrain, puis l'Intro : les deux voix restent dans le morceau, et l'Intro est gardée du début à la fin. |
| C18-remix-182 | 02 | Je refais une prise sur une autre partie, ou depuis une partie plus tôt : elle est gardée dès son premier temps. |
| C18-morceau-18 | 02 | Pendant que je m'enregistre, supprimer la piste me demande d'abord si je jette la prise (ou attend la fin). |
| C18-remix-201 | 03 | « Quand j'envoie un bout « Dans le Live », mon morceau continue de jouer ma chanson comme avant. » |
| C18-remix-204 | 03 | Quand j'envoie un passage de deux minutes dans mon morceau, je l'entends en entier, ou l'appli me dit qu'elle l'a coupé. |
| C18-live-110 | 03 | Je change la mesure du morceau : la chanson mise dans une case garde sa vitesse et sa hauteur. |
| C18-live-26 | 04 | Dès que je change de piste, toutes les touches jouent la nouvelle. |
| C18-live-75 | 05 | Téléphone plein : l’appli me le dit, reste ouverte et garde ma prise. |
| C18-fichiers-15 | 06 | une liste illisible n'efface jamais un son : ils restent sur le téléphone et l'appli le dit. |
| C18-parcours-01 | 07 | si le morceau « Live » ne peut pas être créé, Pad Live ne s'ouvre pas sur mon morceau, et une phrase me dit pourquoi. |
| C18-remix-02 | 09 | Quand je recoupe un passage, mes bouts des autres passages restent ; s'il y en a trop, l'écran le dit et ne jette rien. |
| C18-remix-97 | 11 | Quand je mets juste la voix sur mon beat, ▶ joue mon beat sous la voix, sans rien décocher. |
| C18-moteur-25 | 12 | « « Tout couper » et ■ font taire tous les pads, même retapés. » |
| C18-moteur-12 | 12 | « Un « Lancer » dure un temps, même si je le touche juste avant ▶. » |
| C18-moteur-13 | 12 | Quand je change le type de distorsion en jouant, le niveau ne saute jamais. |
| C18-remix-130 | 13 | Je chante une minute dans une case du Live, je touche ■ Fin : la case joue les dernières mesures que j'ai chantées ; tant que ■ Fin est affiché, le micro écoute. |
| C18-live-90 | 13 | Deux cases audio enregistrées à la suite ont chacune leur prise, et « ■ Fin » ferme le micro aussitôt. |
| C18-remix-142 | 13 | Ce que j'ai chanté dans une case est toujours gardé, même si un autre son se pose en même temps. |
| C18-live-15 | 13 | ■ arrête aussi l’enregistrement de la case et garde ce que j’ai joué ; quitter ensuite ne relance rien. |
| C18-live-124 | 13 | Ce que je change dans une case qui attend est ce qui part : vidée, elle se tait ; remplie, elle joue son nouveau contenu. |
| C18-remix-25 | 14 | Si mes bouts ne peuvent pas être gardés, l'appli me le dit tout de suite, avec la raison. |
| C18-moteur-36 | 15 | Le défi me joue l'exemple en entier, quels que soient mes sons. |
| C18-remix-207 | 19 | Quand mon morceau recommence ou que je saute à une autre partie, la chanson reprend à l'endroit du morceau, comme mes pistes audio. |
| C18-live-03 | 20 | Toute boucle entendue pendant la prise est dans la prise. |
| C18-live-04 | 20 | L’appli s’arrête en pleine prise : à la réouverture, les pads que j’ai joués y sont (au pire, l’appli me dit qu’ils manquent). |
| C18-live-125 | 20 | Ma prise garde les boucles déjà lancées là où je les entendais. |
| C18-live-02 | 20 | Ce que j’ai joué pendant la prise y est, même si j’ai vidé le pad ensuite. |
| C18-live-74 | 20 | Si ma prise ne peut pas être rangée, l’appli me le dit et je l’ai encore. |
| C18-live-95 | 20 | Ma prise mise dans une brique tourne en entier, sans rien couper ni ajouter, qu’elle dure 3, 5 ou 8 mesures. |
| C18-live-47 | 20 | Le groupe fait ce que son texte annonce. |
| C18-moteur-29 | 21 | Dans ma prise, chaque pad sonne à la même hauteur et dure aussi longtemps que quand je l'ai joué. |
| C18-live-01 | 21 | La boucle que j’ai entendue calée pendant la prise est calée aussi quand je réécoute. |
| C18-remix-145 | 21 | Je partage juste après avoir ouvert mon projet ou changé le tempo : le fichier contient ma chanson, au bon tempo, ou l'appli me dit d'attendre. |
| C18-remix-209 | 21 | J'exporte piste par piste un morceau avec un passage dans une case Remix : le passage est dans un seul fichier, et les fichiers remis ensemble font mon morceau. |
| C18-fichiers-01 | 21 | la version d'avant la séance s'ouvre et joue tous les sons qu'elle avait ; s'il en manque un, l'appli le dit. |
| C18-live-123 | 23 | Une note va dans la brique qui jouait quand j’ai appuyé. |
| C18-remix-141 | 28 | Je retire ou je change la chanson pendant le calage : l'écran répond tout de suite. |

## 9. Vu ailleurs, sans numéro : hors des lots

Les chercheurs ont noté des points hors de leur zone, lus et non joués. Ils ne sont pas dans le compte et n’ont pas de fiche ; à croiser avec RYTHME en passe 2, puis à faire jouer. Listes complètes : section « Vu ailleurs » de `remix.md`, `live.md`, `langues.md`, `parcours.md` et `morceau.md`. À regarder en premier, un travail peut se perdre ou un fichier être faux :
- Refaire un passage de voix après avoir déplacé la prise : le chant repris là serait perdu (`audiotracks/AudioTracksScreen.kt:718-719`, `audio/AudioEdits.kt:99`).
- Importer un fichier MIDI depuis la piste 2 : l’air de la piste 1 serait remplacé sans un mot (`ui/AppRoot.kt:3720`, `rhythm/RhythmViewModel.kt:12801-12820`).
- Partager un projet sans morceau dont une boucle suit le tempo : durée du fichier fausse (`PM/AudioTracks.kt:197` et `:286`).
- Micro vers un pad live : il continuerait sans rien à l’écran après la fermeture de la feuille (`session/LivePadsFullScreen.kt`, vers 236).
- Mesure comptée à quatre temps dans des morceaux à trois temps : `ui/AppRoot.kt:3376` et `:5100`, `session/LivePadsFullScreen.kt:717-720`, `PM/Notes.kt:230-262`.
- Banc : `LayoutScan.kt:380, 398, 431` plante sur un texte qui contient « % » ; `LanguagesScanTest.kt:68` ne couvre presque pas les gros textes sur téléphone.
- Tests rouges offerts par PARCOURS pour deux lignes du plan : `Catalogue#twoCopiesFromBeforeTheSessionHaveTwoNames` (T17-86), `Creations#undoingTheThrowAwayOfMyOpenSongOpensItAgain` (T17-93).

## 10. Ce qui n’est pas vérifié

- Aucun test rouge n’a été rejoué ici : « présent » veut dire lu dans le code d’`eq/paquet-47`. Le premier geste de chaque lot reste le test rouge.
- Les lectures ont été faites par des sous-agents. Les 40 graves ont été recoupés par le trieur ; pour C18-morceau-18 et C18-remix-182, surtout sur la preuve citée. Gênes et détails : pas recoupés un par un.
- Taille d’écran jamais mesurée : V1-255, V1-129, V1-261, V1-043, V1-266, V1-021, V1-258.
- Textes lus dans `eq/paquet-47` seulement : C18-langues-24, V1-137, V1-220, V1-067, V1-068. C18-moteur-32 : perte sûre, place exacte non prouvée.
- Les listes de fichiers viennent de la lecture : un lot à qui il en manque un répond « bloqué ».
- Fichiers de langue vides (`{}`) posés d’avance par le lot 01 : acceptation par les tests de langues non essayée.

## Passe 2 (rythme)

Source : `docs/audits/ultra/cherche-18/rythme.md` et ses 41 fiches, sur `eq/cherche-rythme` cbe0a812a (à lire par `git show`, ne jamais fusionner). Tri fait en lisant le code d’`eq/base-c18t` ddcdae611 ; aucun test joué. Fiches neuves : `docs/lots/C18T-58.md` à `-91.md`. Les fiches 01 à 57 ne changent pas.

### P2.1 Compte

Aucun bloquant.

| Gravité | Total lu | En lots | À part | Doublon | Déjà réparé | À rejouer |
|---|---|---|---|---|---|---|
| grave | 29 | 18 | 0 | 11 | 0 | 0 |
| gêne | 294 | 239 | 0 | 55 | 0 | 0 |
| détail | 144 | 129 | 0 | 14 | 1 | 0 |
| soupçon | 23 | 0 | 0 | 0 | 0 | 23 |
| **Total** | **490** | **386** | **0** | **80** | **1** | **23** |

Vérifié par script : chaque numéro du rapport a un sort et un seul (4, 8, 10, 249 et 271 n’existent pas dans la source). 34 lots, de 6 à 15 défauts, 40 lignes au plus. Avec la passe 1 : 1 289 lus, 1 104 en lots, 91 lots.

### P2.2 Ce que le chef doit trancher

1. **La file de `RhythmViewModel.kt` devient un vrai bouchon.** Elle passe de 12 à 26 lots, un par un ; les 14 neufs sont 78 à 91. Dans l’ordre des numéros, il faut environ 30 vagues à dix lots de front, dont les neuf dernières (83 à 91) à un seul lot. Deux remèdes, qui se cumulent :
   - **Graves d’abord** (avis du trieur : oui). Après 28, passer 67, 70, 72, 73, 78, 79, 80, 81, 82 avant 35, 41, 45, 47, 52, 54, 55 et 57. Le dernier grave de cette passe tombe alors en vague 11 au lieu de 21 ; le total monte à environ 33 vagues. Les nouveaux « Après » sont en P2.4. Aucun de 35, 41, 47, 52, 54 et 57 ne porte de grave.
   - **Découper `RhythmViewModel.kt`** par un lot technique, une fois les graves passés : seul moyen de raccourcir la fin de file. Le risque touche toute l’appli, le gain vaut pour 83 à 91.
2. **rythme-365** (C18T-60) : le code retire un grondement que `DECISIONS.md:457` garde. Avis : suivre la décision.
3. **rythme-327** (C18T-85) : `DECISIONS.md:489` et `REVIEW.md:852` se contredisent. Avis : le refus, dit à l’écran ; le test rouge du rapport est à écrire dans ce sens (298 de même).
4. **rythme-363** (C18T-64) : demande de remplacer `DECISIONS.md:123` par une ligne datée qui la cite.
5. **rythme-409** (C18T-71) : demande une ligne datée qui précise `DECISIONS.md:813`.
6. **rythme-202** (C18T-68) : où garder en mémoire la batterie de la partie ? L’équipe propose, le chef tranche.
7. **rythme-390** (C18T-60) : rien ne distingue aujourd’hui un envoi posé par l’assistant d’un envoi réglé à la main.
8. **rythme-394** (C18T-67) : `LiveCellsTest#padsPlayedGoIntoTheDrumCell` exige le contraire : le test change avec le défaut.
9. **rythme-302** (C18T-90) : un nom tapé par l’utilisateur ne se traduit jamais, même s’il ressemble à un nom de l’appli.

Anciens tests qui exigent le défaut, nommés dans les fiches :
- rythme-463 (C18T-64) : `CountWordsTest#aCountedWordGoesThroughThePluralRule`
- rythme-394 (C18T-67) : `LiveCellsTest#padsPlayedGoIntoTheDrumCell`
- rythme-195 (C18T-86) : `BenchEngineTest#aKnobMovedWhileTheSongPlaysWritesOnTheSongsBar`
- rythme-467 (C18T-91) : `StemBoardRouterTest#morePhrasesThanFreePadsTheLongestGo`
- rythme-467 (C18T-91) : `RepPlancheRouterTest#noPadFreeSaysTheTabOfTheModeSimpleToo`
- rythme-102 (C18T-91) : `CountWordsTest#aCountedWordGoesThroughThePluralRule`

### P2.3 Lots

**Ouvrables tout de suite : C18T-58, 59, 60, 61, 62** (aucun fichier partagé avec un lot en cours). Partir d’`eq/base-c18t` ; « Base en plus » : tête finie à y fusionner. 58 pose d’abord, seul, les zones de texte `c18t_58` à `c18t_91` ; les autres reprennent ce commit avant leur « fini ». Aucun défaut de cette passe ne touche `RecordBar.kt` (REP-BARRE-PRISE).

| Lot | Sujet | Graves | Gênes | Détails | Après | Base en plus | RhythmViewModel.kt |
|---|---|---|---|---|---|---|---|
| C18T-58 | Import et export MIDI | 0 | 7 | 4 | aucun | 01 (78d5a8414) |  |
| C18T-59 | Les accords du morceau | 1 | 6 | 3 | aucun | 18 (5cf21c4d8) |  |
| C18T-60 | Kits du studio, rôles des pistes, conseils du mixage | 0 | 7 | 3 | aucun | — |  |
| C18T-61 | Écrire, coller, annuler | 1 | 5 | 1 | aucun | 18 (5cf21c4d8) |  |
| C18T-62 | Sons : couches, onde, écoute seule, paquets | 0 | 4 | 2 | aucun | — |  |
| C18T-63 | La grille de batterie sous le doigt | 0 | 6 | 5 | 54 | — |  |
| C18T-64 | La fiche du pad | 0 | 4 | 7 | 63 | — |  |
| C18T-65 | Kits, voix du lecteur d’écran, boutons de la grille | 0 | 2 | 8 | 64 | — |  |
| C18T-66 | Les noms dans toutes les langues | 0 | 1 | 5 | 24 | — |  |
| C18T-67 | Live et mémoire de ce qu’on joue | 2 | 3 | 1 | 08, 35 | — |  |
| C18T-68 | Variation, Break et Fill | 0 | 6 | 2 | 54 | — |  |
| C18T-69 | Énergie, fins et fiche de la partie | 0 | 4 | 4 | 68 | — |  |
| C18T-70 | Retrouver ses notes, longueur des parties | 2 | 3 | 1 | 45, 58, 59, 61 | 18 (5cf21c4d8) |  |
| C18T-71 | Changer la mesure et la boucle | 0 | 7 | 5 | 51, 67, 69, 70 | — |  |
| C18T-72 | Sons préparés et « Piste par piste » | 1 | 3 | 4 | 21 | — |  |
| C18T-73 | Copier, supprimer, ajouter une piste | 2 | 5 | 4 | 55 | — |  |
| C18T-74 | Pistes gelées et boucles audio | 0 | 8 | 3 | 71, 72, 73 | — |  |
| C18T-75 | Le panneau de l’instrument et la 303 | 0 | 6 | 2 | 56, 74 | — |  |
| C18T-76 | Vrais instruments, favoris, sauvegarde | 0 | 6 | 7 | 57, 75 | — |  |
| C18T-77 | Raccords entre écrans | 0 | 4 | 5 | 65, 76 | — |  |
| C18T-78 | Retoucher le morceau pendant qu’il joue | 3 | 11 | 1 | 57, 71 | — | oui |
| C18T-79 | Accords essayés et ordre des parties en jouant | 1 | 13 | 1 | 78 | — | oui |
| C18T-80 | Prises de notes et de coups | 2 | 8 | 4 | 79 | — | oui |
| C18T-81 | Export pendant qu’on travaille, prises au micro | 2 | 6 | 7 | 80 | — | oui |
| C18T-82 | Le son de la piste est celui qu’on entend | 1 | 8 | 6 | 81 | — | oui |
| C18T-83 | Partir, s’arrêter, boucler | 0 | 12 | 3 | 77, 82 | — | oui |
| C18T-84 | Écouter seul et chanson séparée | 0 | 9 | 4 | 62, 83 | — | oui |
| C18T-85 | Geler, capturer, régler une voix | 0 | 12 | 3 | 84 | — | oui |
| C18T-86 | Courbes, effets et fin du morceau | 0 | 12 | 2 | 37, 85 | — | oui |
| C18T-87 | Choisir un kit ou un pack | 0 | 11 | 4 | 86 | — | oui |
| C18T-88 | Découper, poser un fichier, mesures à 3 et 5 temps | 0 | 12 | 3 | 87 | — | oui |
| C18T-89 | Sons gardés et versions | 0 | 8 | 5 | 88 | — | oui |
| C18T-90 | La bonne piste après « Annuler », noms et styles | 0 | 9 | 6 | 66, 89 | — | oui |
| C18T-91 | Remix, clips du Live et fichiers MIDI abîmés | 0 | 11 | 4 | 90 | — | oui |

« Après » calculé par script sur les listes de fichiers de C18T-01 à 91 : deux lots qui partagent un fichier sont toujours l’un derrière l’autre. Liste réduite : un précédent déjà imposé par un autre n’est pas répété.

### P2.4 Si le chef choisit « graves d’abord »

Écrire ces « Après » dans les messages d’ouverture (les fiches portent l’ordre des numéros) :

| Lot | Après |
|---|---|
| 67 | 08, 22 |
| 72 | 21 |
| 73 | 22 |
| 70 | 25, 58, 59, 61 |
| 78 | 28, 70 |
| 79 | 78 |
| 80 | 67, 79 |
| 81 | 80 |
| 82 | 81 |
| 35 | ses précédents, plus 82 |
| 41 | ses précédents, plus 70, 82 |
| 45 | ses précédents, plus 70, 78 |
| 47 | ses précédents, plus 73, 82 |
| 52, 57 | leurs précédents, plus 82 |
| 54 | ses précédents, plus 73, 82 |
| 55 | ses précédents, plus 73 |
| 74 | ses précédents, plus 55 |

73 et 80 partent alors aussi de la tête finie de C18T-01 (78d5a8414). Contrôlé par script : dans cet ordre non plus, un lot neuf n’est jamais ouvert en même temps qu’un lot qui partage un de ses fichiers. Tous les autres « Après » restent.

Vague du lot, ordre des numéros puis graves d’abord : 59 : 1, 1 ; 61 : 2, 1 ; 67 : 8, 5 ; 70 : 11, 6 ; 72 : 5, 5 ; 73 : 15, 5 ; 78 : 17, 7 ; 79 : 18, 8 ; 80 : 19, 9 ; 81 : 20, 10 ; 82 : 21, 11. Simulation à dix lots de front, chaque vague supposée de même durée.

### P2.5 Les 18 graves

| Défaut | Lot | Phrase d’acceptation |
|---|---|---|
| rythme-348 | C18T-59 | Je change les accords d'un morceau de trap et j'applique : la 808 joue les notes des nouveaux accords, comme le ferait une basse. |
| rythme-82 | C18T-61 | Ce que j'enregistre dans une partie s'entend quand le morceau joue cette partie. |
| rythme-394 | C18T-67 | Live : je m'arrête de jouer et finis la case plus tard, ce que j'ai joué y est ; si c'est plus long que la case, elle garde les dernières mesures jouées. |
| rythme-25 | C18T-67 | « Garder » après plus de huit mesures garde toujours les dernières notes jouées ; ce sont les plus anciennes qui partent. |
| rythme-411 | C18T-70 | J'applique « Pop », « Jazz », « Sad », puis « Pop » : mes pistes rejouent exactement leurs notes du début, à la même hauteur. |
| rythme-139 | C18T-70 | Ajouter une piste ne change la longueur d'aucune partie, ni tout de suite ni en écoutant. |
| rythme-94 | C18T-72 | Quand le kit est prêt, tous ses pads s'entendent, même si j'ai posé un autre son pendant sa préparation. |
| rythme-285 | C18T-73 | La copie d'une piste garde ses notes quoi qu'on fasse à l'original ; la « Basse 2 » de l'assistant suit toujours la sienne. |
| rythme-403 | C18T-73 | Quand je vide ou change la copie d'une basse, le Sub et la « Basse 2 » de l'original ne bougent pas ; ils suivent toujours l'original. |
| rythme-250 | C18T-78 | Quand je change l'ordre ou la répétition des parties en jouant, la voix et les courbes s'entendent tout de suite là où la frise les montre. |
| rythme-367 | C18T-78 | Quand je supprime une piste gelée pendant la lecture, je ne l'entends plus. |
| rythme-368 | C18T-78 | Quand j'allonge une partie pendant la lecture, la voix s'entend là où la frise la montre. |
| rythme-224 | C18T-79 | J'essaie des accords pendant que tout le morceau joue et je quitte sans « Appliquer » : je retrouve mes accords d'avant. |
| rythme-27 | C18T-80 | Ce que je viens de jouer se garde, même après un changement de tempo. |
| rythme-450 | C18T-80 | Ce que j'enregistre pendant le morceau s'écrit dans la mesure de la boucle que j'entends, même dans une partie qui reprend au milieu. |
| rythme-220 | C18T-81 | Je change de prise pendant que mes fichiers se font : le fichier de la voix a bien la voix du moment où j'ai lancé l'export. |
| rythme-465 | C18T-81 | Quand je change un instrument pendant l'export, chaque fichier garde le son que la piste avait au départ. |
| rythme-355 | C18T-82 | Le son entendu en écrivant mes notes est celui que je retrouve après ■, à la réouverture et dans l'export. |

### P2.6 Doublons écartés (80)

Jugés texte contre texte. Le lot nommé répare les deux.

| Écarté | Gravité | Gardé | Lot | Sujet |
|---|---|---|---|---|
| rythme-14 | gêne | C18-live-24 | C18T-22 | Live : la boucle propre d'un pad se perd ou reste quand on copie, efface ou enregistre une case de batterie |
| rythme-24 | gêne | C18-remix-47 | C18T-22 | « Garder ce que je viens de jouer » en 3/4 casse la boucle |
| rythme-28 | gêne | C18-remix-92 | C18T-23 | Une note tenue pendant qu'on change de piste disparaît de la prise |
| rythme-29 | grave | C18-remix-87 | C18T-35 | Reprendre ce qu'on a gardé efface aussi une ancienne note |
| rythme-30 | gêne | C18-remix-46 | C18T-23 | Une note tenue plus longtemps que la boucle devient minuscule |
| rythme-31 | gêne | C18-remix-55 | C18T-23 | « Refaire » après avoir déplacé une partie efface un coup d'une autre partie |
| rythme-32 | détail | C18-remix-45 | C18T-23 | « Comme je l'ai joué » ne rend pas toutes les notes |
| rythme-34 | grave | C18-live-15 | C18T-13 | ■ pendant l'enregistrement d'une case du Live jette ce qu'on a joué |
| rythme-36 | détail | C18-morceau-12 | C18T-47 | « Vider » une courbe lui fait perdre « le long du morceau » |
| rythme-37 | détail | C18-morceau-15 | C18T-47 | « Filtre (balayage) » s'annule en deux fois |
| rythme-40 | détail | C18-live-96 | C18T-13 | ● sur une case audio pendant qu'un son se prépare : rien n'est dit |
| rythme-41 | grave | C18-remix-111 | C18T-2 | « Refaire mes. » musique en marche enregistre sur la mauvaise partie |
| rythme-43 | gêne | C18-remix-158 | C18T-52 | Un fichier posé sur l'audio d'une piste figée rend l'instrument muet |
| rythme-45 | gêne | C18-remix-129 | C18T-2 | Une retouche longue d'un clip écrase ce qu'on a changé pendant ce temps |
| rythme-58 | gêne | C18-live-92 | C18T-13 | Le son pris au micro dans une case du Live n'est pas celui qui se lance |
| rythme-64 | gêne | C18-notes-16 | C18T-35 | Un réglage appris sur la molette ou la pédale ne bouge jamais |
| rythme-75 | détail | C18-live-10 | C18T-47 | « Tempo calé sur… · Annuler » reste affiché après ↶ |
| rythme-77 | grave | C18-live-05 | C18T-20 | Prise Live annulée pendant « Écriture des pads live… » : sa piste « Pads live » revient seule et « Rétablir » est perdu |
| rythme-78 | grave | C18-live-09 | C18T-20 | Une nouvelle prise Live joue encore les pads de la prise d'avant |
| rythme-80 | gêne | C18-live-06 | C18T-20 | « Annuler » de « Morceau écrit » défait une modification faite après |
| rythme-81 | grave | C18-live-123 | C18T-23 | Une note tenue au changement de partie est écrite dans la partie suivante |
| rythme-88 | gêne | C18-remix-41 | C18T-23 | Une prise de pads qui rejoue des coups existants dit « Rien n'a été joué » |
| rythme-89 | détail | C18-remix-42 | C18T-23 | La carte d'une prise compte deux fois une note rejouée au même endroit |
| rythme-90 | gêne | C18-notes-13 | C18T-40 | Clavier MIDI débranché pédale enfoncée : toutes les notes suivantes de la prise restent tenues |
| rythme-92 | gêne | C18-remix-128 | C18T-2 | « Refaire mes. » jette la plus vieille des huit prises sans le dire |
| rythme-95 | gêne | C18-remix-142 | C18T-13 | Case audio du Live enregistrée au micro : la prise est jetée sans un mot si un autre son se prépare |
| rythme-96 | gêne | C18-remix-118 | C18T-25 | Mesure changée (4/4 → 3/4) : une autre prise choisie dans « Prises » n'est plus calée |
| rythme-101 | détail | C18-remix-155 | C18T-21 | « Faire un kit avec la batterie » annonce « tes pas le jouent déjà » devant une grille vide |
| rythme-108 | gêne | C18-live-20 | C18T-22 | Dupliquer une partie oublie son passage de la chanson |
| rythme-112 | gêne | C18-remix-77 | C18T-52 | « Rejouer la basse en notes » tombe à côté des temps quand la chanson commence par un blanc |
| rythme-113 | gêne | C18-notes-14 | C18T-54 | « Vider » une piste gelée efface ses notes sans un mot, alors qu'on l'entend toujours |
| rythme-114 | gêne | C18-remix-53 | C18T-23 | « Refaire » une prise efface aussi les courbes dessinées depuis |
| rythme-116 | gêne | C18-morceau-13 | C18T-22 | ▶ depuis une partie de la chanson part avec un réglage faux quand une courbe dure toute la partie |
| rythme-118 | détail | C18-live-101 | C18T-22 | Une partie vidée qui avait des accords écrits ne compte jamais comme vide |
| rythme-127 | détail | C18-live-102 | C18T-22 | « + Partie neuve » peut prendre une partie qu’une piste joue ailleurs dans le morceau |
| rythme-130 | gêne | C18-fichiers-36 | C18T-21 | Mémoire pleine : « Son gardé dans tes favoris », et il n’y est plus au lancement suivant |
| rythme-138 | gêne | C18-live-99 | C18T-57 | « Ou le son d'un pad de batterie » pose le fichier entier sur le pad du Live |
| rythme-142 | gêne | C18-remix-116 | C18T-22 | Une version remise après un changement de mesure revient avec ses boucles dans l’ancienne mesure |
| rythme-144 | grave | C18-fichiers-01 | C18T-21 | « Copie d’avant la dernière séance » revient sans le son qu’on voulait retrouver |
| rythme-146 | gêne | C18-remix-118 | C18T-25 | Une autre prise choisie après un changement du morceau joue à l’ancienne place |
| rythme-147 | gêne | C18-live-19 | C18T-22 | « Dupliquer » ou « Nouvelle partie » se pose sur une partie qui porte un passage Remix |
| rythme-148 | gêne | C18-remix-95 | C18T-22 | Une version ramenée après un échange de parties met la voix sur la mauvaise |
| rythme-159 | gêne | C18-remix-98 | C18T-23 | Le Sub ne suit plus la basse quand on range ou refait la prise |
| rythme-160 | gêne | C18-notes-15 | C18T-35 | On enregistre sur une piste gelée sans un mot |
| rythme-161 | gêne | C18-remix-84 | C18T-23 | « Refaire » efface la prise d'une piste et enregistre sur une autre |
| rythme-163 | grave | C18-remix-138 | C18T-25 | Une mélodie ou une voix ajoutée après coup repart du début à chaque fill et à chaque crash |
| rythme-177 | gêne | C18-live-95 | C18T-20 | Une prise de 3 ou 5 mesures mise dans une brique du Live boucle sur 4 |
| rythme-183 | détail | V1-243 | C18T-36 | Fiche d'un pad : plusieurs sons cochés « sur le pad » en même temps |
| rythme-187 | grave | C18-morceau-01 | C18T-25 | Dans un morceau fait par l'assistant, « Fondu de sortie », « Fondu d'entrée » et « Ajouter une fin » baissent le son au mauvais endroit |
| rythme-188 | gêne | C18-remix-203 | C18T-28 | « Allonger le morceau » après une « Fin » ou un « Fondu de sortie » ajoute des mesures presque muettes |
| rythme-189 | gêne | C18-morceau-11 | C18T-47 | « Par partie » efface les courbes déjà dessinées partie par partie |
| rythme-194 | grave | C18-morceau-03 | C18T-25 | « Fondu de sortie » sur une partie d'une mesure éteint tout le morceau avant elle |
| rythme-198 | gêne | C18-remix-117 | C18T-22 | Une version du morceau ramenée fait bouger le nouvel effet avec la courbe de l'ancien |
| rythme-199 | gêne | C18-remix-103 | C18T-35 | « Enregistrer » un réglage de trop ne garde rien et ne dit rien |
| rythme-201 | gêne | C18-remix-138 | C18T-25 | « Fill à la fin » fait recommencer le passage de la chanson à sa première mesure |
| rythme-209 | gêne | C18-remix-114 | C18T-11 | Une chanson mise en briques dans un projet en 3/4 : la fin manque et les parties tombent à côté |
| rythme-212 | gêne | C18-remix-127 | C18T-52 | « Rejouer la basse en notes » écrit dans une autre partie si la partie affichée change pendant le calcul |
| rythme-214 | gêne | C18-remix-54 | C18T-28 | « Calage de la chanson au tempo… » tourne sans fin quand le tempo sort de la plage pendant le calcul |
| rythme-219 | gêne | C18-remix-196 | C18T-2 | « Refaire » un passage, appli fermée : la voix n'est plus que le passage refait |
| rythme-233 | gêne | C18-remix-66 | C18T-23 | « Refaire » laisse une note de l'ancienne prise si je l'ai retouchée |
| rythme-261 | gêne | C18-remix-44 | C18T-23 | « Sustain » du clavier tient la note à l'oreille, mais la prise ● l'écrit courte |
| rythme-265 | gêne | C18-live-73 | C18T-21 | Le tempo change, les boucles des pages B, C et D de Pad Live restent à l'ancien |
| rythme-267 | détail | C18-remix-91 | C18T-23 | ● Pads : un coup joué un poil avant la partie suivante s'écrit au début de la partie d'avant |
| rythme-270 | gêne | C18-remix-106 | C18T-35 | La pédale du clavier MIDI est oubliée par une case du Live et par « Garder » |
| rythme-273 | gêne | C18-morceau-05 | C18T-25 | « Fill à la fin » touché deux fois écrit deux fills à la suite |
| rythme-274 | gêne | C18-remix-157 | C18T-2 | « Fichier son » sur une piste qui a une prise fait disparaître cette prise de « Prises » |
| rythme-275 | détail | C18-morceau-06 | C18T-25 | « Variation » d'une partie au nom long donne deux scènes du même nom |
| rythme-276 | gêne | C18-remix-94 | C18T-52 | « → Live » d'une piste du morceau, page Remix : le son ne suit pas le tempo du projet |
| rythme-278 | gêne | C18-morceau-08 | C18T-25 | « Fondu de sortie » ou « Fondu d'entrée » touché deux fois : « les 16 courbes sont prises », alors qu'il y en a une |
| rythme-279 | gêne | C18-morceau-10 | C18T-54 | Pendant un enregistrement, la fiche d'une partie dit « Fait » et rien n'est fait |
| rythme-281 | gêne | C18-morceau-07 | C18T-25 | « Montée avant » après une partie sans batterie : la montée ramène la batterie coupée |
| rythme-306 | gêne | C18-remix-143 | C18T-28 | la chanson choisie pendant qu’une autre se charge ne se charge pas toute seule si la première échoue |
| rythme-307 | gêne | C18-remix-192 | C18T-28 | « Caler au tempo » raté une fois : l’éteindre et le rallumer ne réessaie pas et ne dit rien |
| rythme-308 | gêne | C18-remix-180 | C18T-28 | ▶ pendant qu’une chanson se charge, puis la chanson enlevée : le chargement reste affiché et rien ne part |
| rythme-318 | détail | C18-remix-180 | C18T-28 | ▶ pendant le chargement, puis ● et ■ : la musique repart toute seule |
| rythme-328 | gêne | C18-remix-158 | C18T-52 | Une boucle posée dans le Live sur une piste gelée puis vidée fait taire l’instrument, et « Dégeler » l’efface |
| rythme-330 | détail | C18-notes-06 | C18T-18 | « Dupliquer » du menu d’une note ne fait rien, sans un mot, quand la place manque |
| rythme-331 | grave | C18-live-21 | C18T-41 | Une partie déplacée pendant qu’elle joue : la prise Live écrit une autre partie que celle entendue |
| rythme-332 | gêne | C18-remix-117 | C18T-22 | « Ramener » une version pose la courbe d’une piste supprimée sur la nouvelle piste |
| rythme-335 | gêne | C18-remix-85 | C18T-52 | La carte de la dernière découpe reste après le départ du son, et taille le son suivant |

Correction de la passe 1 (§ 3) : fichiers-36 vaut rythme-130, pas 129.

### P2.7 Déjà réparé (1)

| Défaut | Gravité | Preuve lue |
|---|---|---|
| rythme-289 | détail | `RhythmViewModel.kt:7086, 7095-7096` nomme la page « Rythme » ou « Batterie » selon le mode ; `F53cCutPadSaidTest#theRemixPageSaysWhichPadGotTheCut` et `RepPlancheRouterTest#noPadFreeSaysTheTabOfTheModeSimpleToo` (lus, non joués) |

### P2.8 À part : aucun

Aucun défaut ne contredit une décision au point d’être écarté ; les cas à trancher sont en P2.2.

### P2.9 À rejouer avant tout lot (23 soupçons)

Lus dans le code par la zone, jamais joués, sans gravité. Un testeur neuf les joue ; ceux qui sont rouges font un lot. À voir ensemble : S06 et rythme-39 ; S20 et S21 avec 65 et 212 ; S23 et 297 ; S28 avec 352 et 353 ; S29 et 455.

- **S01** : « Fait : … · Annuler » peut rester après une modification qui ne touche pas la page visée (import MIDI, feuille dans sa propre fenêtre) ; reste du défaut 04, retiré.
- **S02** : Un kit de pack qui ne remplit pas tous les pads laisse les voix de studio du kit d'avant sur les pads vides (`putKit`, RVM:7892).
- **S04** : Live : deux cases enregistrées au micro coup sur coup, la seconde ne s'arrête plus (RVM:5768-5784, `cellMic = null`).
- **S06** : Un clip à 512 notes perd sa dernière note sur une prise (même cause que 39).
- **S08** : « Tous les pads » : une case au-delà de la boucle de la batterie reste touchable (`RhythmScreen.kt:1988`) ; le reste de ce soupçon est devenu le défaut 86.
- **S09** : Un message technique brut peut s'afficher quand un kit refuse de s'ouvrir (`loadKit` RVM:7737, `loadPackKit` RVM:8013).
- **S10** : Manque de mémoire non rattrapé dans `loadKit`, `loadPackKit` et `importPack` : l'appli se fermerait.
- **S11** : `importSample` ne regarde pas si un autre son se prépare déjà ; `loadKit` ne regarde pas si on enregistre.
- **S12** : « Découper » un pad dont le son n'est pas chargé n'ouvre rien et ne dit rien (`openSlicer`).
- **S13** : Changer de banque pendant qu'un kit se charge pourrait fermer la banque en usage (`releaseUnusedFonts`, RVM:7643).
- **S14** : Changer la sensibilité de la découpe efface les coupes posées à la main, sans retour.
- **S15** : « Vider · Mesure N » change de mesure sous le doigt quand la grille suit la musique (`RhythmScreen.kt`, vers 1270).
- **S16** : Figer une piste peut finir sans figer et sans rien dire (RVM, vers 11680, `?: q`).
- **S19** : Une prise Live sans aucune partie écrite peut laisser des notes très douces sans étape d'annulation (`finishPerformance`).
- **S20** : « Importer des notes » tombe sur une autre piste si on en change pendant le choix du fichier (même famille que 65).
- **S21** : « Notes depuis le son » écrit sa mélodie dans la partie et la piste montrées à l'arrivée, pas dans celles du départ (`RhythmViewModel.kt:8210`, même famille que 212) : la reconnaissance ne tourne pas sur machine, donc pas joué.
- **S22** : « Calé au tempo : 4 temps » reste affiché quand le calage d'un son trop court a échoué (seul le journal le dit : RVM:8303-8324, texte `RhythmScreen.kt:1722-1739`) : la bibliothèque de calage n'est pas sur machine, la durée limite n'est pas mesurée.
- **S23** : Mode simple : un volume qui suit une courbe dessinée en Pro revient tout seul à la courbe, et « ↺ Tout à zéro » n'y change rien ; rien ne le dit (`mixer/SimpleMix.kt` ne parle pas des courbes). À voir avec 297.
- **S24** : Un instrument téléchargé mis à jour pendant qu'une piste le joue garderait ses anciens sons jusqu'à la réouverture du projet (`loadMultiBanks`, RVM:3297-3361 : un pack déjà en mémoire n'est jamais relu). Pas atteignable aujourd'hui : tous les instruments du dépôt sont en version 1.
- **S25** : Clavier : pendant « Écoute des notes… » (un son long), un fichier MIDI importé depuis la page MIDI efface la progression ; l’écoute continue sans se montrer, puis ses notes remplacent celles de la piste (`rhythm/RhythmViewModel.kt:12801-12826` écrit `_transcription`, l’état de l’écoute). Pas de preuve : le décodage ne se retient pas sur la JVM.
- **S26** : Clavier, « Sample » : un second fichier importé pendant que le premier se prépare est ignoré sans un mot (`rhythm/RhythmViewModel.kt:3185-3198` ne regarde pas la réponse de `useAsTrackSound`). Pas de preuve : fenêtre d’une seconde ou deux, non mesurée.
- **S28** : Même double compte de la tonique que 352 dans `vocalNotes` (`PM/StarterWizard.kt:1371-1372`) : la « quinte » de la voix (dnb, jump up, phonk, en Fa) est la tonique à l’octave ; reste dans la gamme, à corriger avec 352 et 353.
- **S29** : Même compte que 455 à deux autres endroits : la ligne de lecture des Notes (`A/ui/AppRoot.kt:3661`, `A/synth/PianoRoll.kt:1557`) et la case éclairée d’un pad à boucle propre (`A/rhythm/RhythmScreen.kt:785`), fausses après une coupe en cours de boucle ; pendant un fill, la ligne des Notes est fausse aussi, et la case du pad s’éclaire alors que c’est la batterie du fill qu’on entend (retirer un décalage n’y suffit pas) ; dessinées, donc pas jouées en test. À réparer avec 455.

### P2.10 Vu ailleurs (hors compte)

- `MySounds.cleanUp` : peut effacer des sons si la liste est abîmée ; ce serait un grave, rare. À confier à un testeur en premier.
- Live, « Copier une autre case » (à voir avec live-124) ; import MIDI d’un fichier à deux canaux ; `CutModel` en 3/4 ; `VideoSheet` qui se ferme ; question « Supprimer le pack ? ».
- `PlayedTake` : une prise en 5/4 est coupée à 64 temps ; `AutomationCard` : « ¼ de mesure » ; `PianoRoll` : glisser une note.
- Mots du Mode Pro : `TimelineScreen.kt:551`, `AppRoot.kt:4687` ; `SoundBrowser.kt:137` (T17-117) ; `LibraryScreen.kt:174-181`.
- `Remix` tempoLine ; `WhatActs.shapeIn` ; `GuideAnalyzer.sound` (deux endroits) ; `MySounds.shortName` ; `DefaultNames.STEMS` (même oubli que 300) ; `AppRoot.kt:901` et `:6018` (même défaut que 293).

### P2.11 Ce qui n’est pas vérifié

- Aucun test joué : « présent » veut dire lu dans `eq/base-c18t`. Le premier geste de chaque lot reste le test rouge.
- Lectures faites par des sous-agents ; les 18 graves ont été recoupés dans le code par le trieur, pas les gênes ni les détails un par un.
- Des lots en cours (02, 03, 05 à 08, 15, 16) peuvent avoir déjà déplacé des lignes citées, ou réparé un voisin : « déjà fait », avec le test en preuve.
- Les listes de fichiers viennent de la lecture : un lot à qui il en manque un répond « bloqué ».
- Tests à écrire en plus de ceux du rapport : 386, 398, 213, 139, 260 ; à réécrire dans le sens du refus : 327, 298.
- `PLAN-REPARATIONS.md` § 12 n’a pas été rapproché ligne à ligne.

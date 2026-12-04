# Lot ECRANS-RESTES (correcteur, 2026-12-04)

Branche `eq/ecrans-restes` (partie du paquet `eq/rapport-v16`). Source des défauts : rapport robot BenStudio Test v16 et `docs/audits/ultra/sieges/tour-10/mots.md` (origin/eq/tour-10-mots).

| Défaut | Phrase d'acceptation | État | Preuve |
|---|---|---|---|
| E1 | À police 200 %, les onglets de la barre compacte montrent leur nom entier, rien de rogné ni coupé. | tenté | `EcransRestesTabBarTest` (rouge 7696f1f93 : barre étirée à 780 dp sur l'écran ; vert 4290af333). Cause : `CompactBarItem` faisait `fillMaxHeight()` dans une `NavigationBar` qui n'a qu'une hauteur minimale. Captures `app/screenshots/ecrans-restes/tab_bar_200*.png` (gauche-droite et arabe). |
| E2 | La barre d'outils de la chronologie a le même fondu de bord ; aucun outil à moitié coupé sans fondu. | tenté | `EcransRestesTimelineToolsTest` (rouge 1c1d3c466 : « Suivre » sous le fondu ; vert 4781fed7f). Le fondu (`fadingHorizontalScroll`) reste ; quand la ligne avec ses mots ne tient pas, « Suivre » et « Boucle » montrent leur icône seule (le mot reste leur nom lu à voix haute). Sur tablette, les mots restent. Captures `timeline_tools_{phone,200,tablet}.png`, `nav/guide_*.png`, `remix_*`. |
| E3 | Le morceau ne s'appelle plus « projet » aux endroits relevés ; mêmes clés dans les 14 langues. | déjà fait sur la base | Plus aucun `tr("…projet…")` (hors « Mes projets ») dans ModeChoice, RenameProjectBar, AppSpaces, NewProjectPage, ShareSheet, LaunchChoice, RemixFromHome, PlayedTakeSheet, RhythmViewModel (grep, 2026-12-04). |
| E4 | En hindi, les noms des pads des tutos sont traduits. | déjà fait sur la base ; garde ajoutée | `project-model/.../i18n/HindiTutoPadNamesTest.kt` (vert dès le départ : aucun rouge possible ; lit au moins 100 noms de pads cités, Mode simple sans lettre latine). |
| E5 | La carte du pad cloche phonk décrit le son. | déjà fait sur la base | `guides/phonk.json` (« sous la voix robot ») ; `HipHopRecipesTest.thePhonkPadAndTheGrimeLeadSayWhatTheyPlay`. |
| E6 | La carte d'ambiance grime n'est plus « Petite pièce » générique. | déjà fait sur la base | `guides/grime.json` ; `HipHopRecipesTest.theGrimeRoomCardTalksAboutTheGrime`. |
| E7 | En anglais, plus de « icy and square » / « square/tight ». | déjà fait sur la base | `i18n/en/*.json` (« icy and tight ») ; `TutoRestesGuideWordsTest`. |
| E8 | Les tests figés sur les anciens libellés sont ajustés, aucun sauté. | rien à ajuster | Tests voisins verts : SongArrangementTest, BigTextLabelsTest, Tour9SpaceBarNoTopBarTest, T9L11SwitchStaysWholeTest, les 11 classes `*Timeline*`. |

## Hors liste, vu en passant (non touché)
- « Renommer le projet » encore dans `TopBar.kt` (deux endroits), et « projet » dans AppRoot (interdit), ProjectsViewModel, BugReportSheet, ExportOptions, TutoPanel, ProjectOpening, GuideDialog : un prochain lot de mots.
- À 200 % sur téléphone, dans Structure › Ligne du temps, le sélecteur « Ligne du temps / Parties » prend toute la ligne : les outils ne se voient qu'en faisant défiler (chevron) et le bouton plein écran ⛶ sort de l'écran (capture `timeline_tools_200.png`). Demande `AppSpaces.StructureSwitch` + la ligne de `TimelineScreen` : un lot de mise en page.
- Barre compacte à 200 % : chaque nom prend sa propre taille (« Mix » grand, « Mon morceau » petit) ; entier, mais inégal entre voisins (DESIGN principe 11).

## Vérifications
- tuto-sweep.sh (tête c72760301) : 0 ligne validation, 0 ligne texte, 0 grave. Écran : 9 « amenee-ratee » (sév. banc, techno ch. 3, surtout pliable : mêmes que dans RHYTHM-TETE, défaut du banc, hors lot) et 6 « texte-coupe » de finition (« 1/4 », « 1/2 », « الكل », « ملء », « 1 → », « ? » : Rythme et piano roll, écrans non touchés par ce lot).
- selftest.sh : vert (382 verts, 0 rouge, 0 en quarantaine). Un passage précédent avait un rouge de minutage du banc (BenchSeparationWaitTest, 24 s au lieu de 20, hors lot), vert au passage suivant.
- Tests ciblés après la relecture (EcransRestes, Timeline, SongArrangement) : verts.
- Relecture neuve : rien de grave. Point 1 (un appui sur Boucle pouvait faire basculer la ligne en icônes) corrigé en c72760301 (mesure du plus long libellé de boucle). Points 2 et 3 (faibles) laissés : seuil de bascule estimé (marges fixes de 44 dp et 48 dp), et en icônes seules le nom n'est lu que par TalkBack.

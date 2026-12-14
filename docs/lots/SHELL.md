# Lot SHELL (eq/shell, base ccr-80af1a1b-mn0wec 817ab77e1)

| Défaut | État | Preuve / raison |
|---|---|---|
| D3 fermeture → plantage Compose (SlotTable) | tenté (non prouvable ici) | Journal CI : `ArrayIndexOutOfBoundsException` dans `SlotTable.groupSize` ← `CompositionImpl.dispose` ← `ReportFragment.onActivityPreDestroyed` : crash interne du runtime Compose à la destruction de l'activité, sur émulateur seulement. Aucune reproduction Robolectric ; aucune correction sans test rouge. Piste : composition déjà abîmée par une exception plus tôt, ou bogue du runtime (BOM 2026.09.00) ; à reprendre en lot androidTest. |
| G6-2 puce « Acid 303 » sans piste 303 | fait | 40426e99 / 52972a79, `nav/G62AcidChipTest` (le tuto acide garde sa puce : `Tour9TutoNoAcidChipTest` vert). |
| T13-toast « Fait » sur le ⋮ | fait | 898d7b3b / bb2282db, `session/T13DoneBarSparesMenuTest` : « Annuler » garde 56 dp de marge à droite, partout. |
| CS-G1 durée « environ 3 min » au départ | bloqué | Les durées (« Court ~50 s / Complet ~5 min ») vivent dans `library/WizardScreen.kt`, `library/SoundLibraryViewModel.kt` et `StarterWizard.kt`, hors liste. |
| CS-G2 Dubstep en une touche | fait (moitié Dubstep) | 04574088 / b158bcc1, `projects/OneTouchStyleTest.dubstepIsOneTouchAway` ; captures `tuto_new_project`, `projects_new*` regardées en entier. |
| CS-G2 « Partir de zéro » propose un style | bloqué | Demande une nouvelle action dans `ProjectsActions` (`projects/ProjectsScreen.kt`) et le view model, hors liste. |
| P-g12 nommer à l'enregistrement | bloqué | L'enregistrement est automatique ; la place naturelle (« ✓ Sauvegardé » touchable ou demande du nom) est `ui/TopBar.kt` / `UnderTopBar.kt`, hors liste. |
| P-g10 renommer une scène depuis la frise | bloqué | Dépend de `TimelineActions.renameScene` (eq/session-synth 10727cea), pas sur la base. Ligne prête pour AppRoot : `renameScene = vm::renameScene,`. |
| S-g10 ↶ immobile sur tablette | fait | 90c1abad / 066402ef, `nav/SG10TabletUndoStaysTest` ; après relecture : la barre ne part encore, sur les notes, que sur un grand écran de moins de 900 dp de haut (pliable, round 2 n° 27, `PianoRollFoldableTest` vert). |

Tests voisins verts : AcidFindable, AcidScreenshot, DoneBarTouchThrough, NavigationMap(Pro), OneTouchSongPlays, Spaces, Tour11LaunchColours, Tour6MixerNames, Tour9DoneBarGoes, Tour9TutoNoAcidChip, Zone3Round2.
Captures : écarts déjà présents sur la base (références plus vieilles que le code : barre du haut, fiche Basse, tablette) non touchés ; seules `projects_new*` et `tuto_new_project` réenregistrées.

# Lot RVM (RhythmViewModel et voisins) — branche eq/rvm

Base : origin/eq/l26-rythme. Méthode : « rouge: » puis « vert: » ; « tenté » tant qu'un testeur ne l'a pas constaté.

| Id | État | Preuve ou raison |
|---|---|---|
| REV-66 | fait (tenté) | RvmLiveChronoTest (chrono pendant le décompte) |
| REV-83 | pas reproduit | SongRecordTest.stayingOnASceneATakeGoesToTheSceneHeardAndSaysSo vert |
| REV-114 | fait (tenté) | RvmSceneMoveDuringTakeTest (déplacer une partie pendant une prise Live : refusé et dit) |
| REV-117 | pas reproduit (Annuler) / bloqué (pliage des puces) | RvmEffectDuringTakeUndoTest vert ; pliage de la page : fichiers live/ |
| REV-216 | fait (tenté) pour « passages qui suivent un déplacement » / bloqué pour « Écouter » | RvmRemixCellFollowsMoveTest (a3536dcb rouge, de5dddb2 vert) ; menu « Écouter » : live/ |
| REV-224 | fait (tenté) | RvmOverviewRetryTest (aperçu relu au prochain essai après un échec) |
| LOT-CAPTURES-5 | fait (moitié RVM) / bloqué (ShareSheet.kt) | RvmCourseStyleTest ; bascule ShareSheet.kt:975 hors fichiers |
| LOT-B-6 | fait (tenté) | PerfStemsStripVolumeTest |
| LOT-COMPO-SORTIE-2 | fait (tenté) | RvmM4aShownLoudnessTest, OneLoudnessExportTest |
| REV-156 | fait en partie | (4) décodeur sans boxing fait ; (6) copie laissée dans Musique après Annuler bloqué (WavExporter.copyToMusic doit rendre l'Uri) ; (8) END_MS pas vérifiable ; (12) note de design ; (13) bloqué (écran d'accueil) |
| REV-215 | fait (tenté) | PerfStemsStripVolumeTest (stems au volume de la tranche) |
| LOT-AUDIT-3-1 | fait (pad calé sur le tempo) / bloqué (« Tous les sons… ») | RvmPadLayerFittedTest ; app/library/LibraryScreen.kt hors fichiers |
| AC-7 | fait (tenté) | RvmAllPadsGridTest (930eef8c rouge, 7bcdd208 vert) |
| REV-217 | pas reproduit (Rythme) | les noms des pads de Rythme passent déjà par WholeWordsText ; Fête et carte des pads live : hors fichiers, déjà en FitText |
| REV-227 | pas reproduit | RvmAllPadsGridTest.everyCellHasAName : les 256 cases de « Tous les pads » ont un nom |

## Relecture neuve
Aucun grave. Mineurs notés : un trait dans « Tous les pads » change le pad choisi (voulu : la rangée tracée devient le pad ouvert) ;
`watchLiveCountIn` boucle tant que l'enregistrement reste vrai (annulé avec le ViewModel) ; après un échec des pics, chaque
geste sur le remix relance une lecture (pas de délai) ; course `peaks`/`close()` des stems déjà présente avant ce lot.

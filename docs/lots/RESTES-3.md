# Lot RESTES-3 (correcteur, eq/lot-restes-3, base b5369944c)

| Défaut | État | Preuve |
|---|---|---|
| SEA-52 | fait (3 morceaux de eq/l33-f04, sans les retours en arrière) | F04TimelineUnfoldedTest |
| DIALOG-61 | retiré (paquet 19 rouge : changer de partie modifie le projet, contraire à Tour9TutoDoItLeavesTheGesture et Tour8TutoGesturesDoIt ; « Je le fais » garde la navigation d’avant, le bouton « Aller dans la partie » reste au joueur ; reste à trancher) | Tour9TutoDoItLeavesTheGestureTest, Tour8TutoGesturesDoItTest |
| SONS-85 | fait (clé existante « Partager mon morceau » à TopBar.kt) | Restes3DutchShareLabelTest |
| DIALOG-108 | fait (pl/tuto.json « Werbel i clap ») | Restes3PolishSoundNamesTest |
| SONS-54 | déjà fait | Restes3AcidVoiceSongNamesTest |
| SONS-35 | fait (cas restant : réglage bougé depuis un favori, la liste reste) | Restes3SliderFavoriteTest (Synth6SliderStaysTest vert) |
| DIALOG-19 | fait (▶ des styles et des ambiances nommés, poignée du clavier nommée + action « Ranger le clavier ») | Restes3TalkBackNamesTest |
| DIALOG-09 | bloqué : ui-components/src/main/java/com/pocketstudio/ui/Help.kt:94 (le bouton ferme l'aide puis joue, il ne peut pas montrer qu'il joue ; le fournisseur LocalHelpListen est dans learn/LearnLayer.kt, pas dans ScreenHelp.kt) | — |

Contrôles : garde-transverse VERT (14 classes, 550 tests) ; tuto-sweep 0 bloqué, 0 grave (finitions : 8 deja-fait-faux, 5 nom-cite-absent, 19 texte-coupe) ; tests *Wizard*, Restes3* verts.
Relecture neuve : rien de grave. Mineurs laissés : TimelineScreen.kt seuils déplié 600 dp (zoom) / 480 dp (hauteur) différents ; « Pistes hautes » sans effet si la hauteur atteint déjà ROW_TALL_MAX ; ■ « Arrêter l'écoute » du Wizard sans nom propre ; l'action de la poignée n'est pas testée.

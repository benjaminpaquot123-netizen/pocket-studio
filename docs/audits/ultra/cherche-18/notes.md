# Cherche 18 : zone « notes » (synth, acid, midi, learn)

Code cherché, figé : `3d7ac8d15`. Branche `eq/cherche-notes`. Préfixes : A/ = `app/src/main/java/com/pocketstudio/app/`, RVM = `A/rhythm/RhythmViewModel.kt`, PR = `A/synth/PianoRoll.kt`, PM/ = `project-model/src/main/kotlin/com/pocketstudio/model/`. Les tests sont dans `app/src/test/java/com/pocketstudio/app/{synth,midi,acid}/`.
Dernier passage de `*Cherche18Notes*` : 32 tests, 21 rouges (un par défaut ci-dessous), 11 verts (les témoins). Relecture neuve par deux relecteurs (lecture du code, sans rejouer les tests) : 21 défauts gardés ; 4 cas jugés douteux sont descendus en « Soupçons » et leurs tests retirés de la branche (ils restent lisibles dans le commit `7980e282`).

## Défauts prouvés : Sons, Notes et ligne acide (lot C18-NOTES-1)

**C18-notes-01** · gêne · Sons, clavier
- Gestes : je joue une touche, puis j'allume « Accords », puis je rejoue la même touche.
- On voit : la touche joue encore une seule note (et l'inverse en éteignant).
- Cause : `A/synth/SynthScreen.kt:1069-1074` (et 238), `A/synth/ScaleKeys.kt:158` environ : le geste garde l'ancienne action, elle n'est pas dans ses clés.
- Acceptation : dès que j'allume « Accords », la touche suivante joue un accord ; éteint, elle rejoue une note.
- Rouge : `Cherche18NotesKeysTest#chordsTurnedOnAreHeardOnTheKeys`

**C18-notes-02** · gêne · Notes, « Dessiner »
- Gestes : une note jouée au clavier, un peu en retard sur la grille ; je la glisse seulement vers le haut.
- On voit : elle est aussi recalée dans le temps, son placement joué est perdu.
- Cause : `PR:1428` (`snap` appliqué même sans déplacement de côté) ; `RVM:8271`.
- Acceptation : une note glissée tout droit vers le haut garde son moment exact.
- Rouge : `Cherche18NotesRollTest#aNoteDraggedUpKeepsItsTime`

**C18-notes-03** · gêne · Notes, « Dessiner », gamme choisie mais non verrouillée
- Gestes : je glisse de côté une note hors de la gamme.
- On voit : sa hauteur change aussi.
- Cause : `PR:1431` ; `PM/Harmony.kt:44`.
- Acceptation : une note glissée tout droit de côté garde sa hauteur.
- Rouge : `Cherche18NotesRollTest#aNoteDraggedSidewaysKeepsItsPitch`

**C18-notes-04** · gêne · Notes, boucle de plusieurs mesures
- Gestes : je regarde la mesure 5, je touche Zoom « + ».
- On voit : la mesure 5 sort de l'écran.
- Cause : `PR:461-468, 497, 501` : les boutons ne reposent pas le repère que le pincement repose (`PR:1121`).
- Acceptation : après Zoom « + » ou « − », la mesure regardée est toujours à l'écran.
- Rouge : `Cherche18NotesRollTest#zoomKeepsTheBarInSight`

**C18-notes-05** · gêne · Notes, « Sélectionner »
- Gestes : deux notes voisines d'un demi-ton jouées ensemble ; j'en choisis une, « ▲ ½ ton », puis « ▼ ½ ton ».
- On voit : une des deux notes a disparu (« Annuler » la rend).
- Cause : `PM/NoteEdits.kt:27` environ, qui fond deux notes de même place dans `PM/Notes.kt`.
- Acceptation : monter puis redescendre une note d'un accord rend l'accord entier.
- Rouge : `Cherche18NotesRollTest#upThenDownASemitoneKeepsTheChord`

**C18-notes-06** · détail · Notes, menu d'une note (appui long)
- Gestes : « Dupliquer » sur une note en fin de boucle.
- On voit : rien ne se passe et rien n'est dit, alors que le « Dupliquer » de la barre dit « Plus de place ».
- Cause : `PR:1575` environ, comparer à `PR:707`.
- Acceptation : le « Dupliquer » du menu dit aussi qu'il n'y a plus de place.
- Rouge : `Cherche18NotesRollTest#theMenusDuplicateSaysThereIsNoRoom`

**C18-notes-07** · détail · Notes, « Sélectionner »
- Gestes : « Dupliquer » sans place, puis j'allonge la boucle.
- On voit : « Plus de place » reste affiché.
- Cause : `PR:688`.
- Acceptation : le message s'en va dès que la boucle est plus longue.
- Rouge : `Cherche18NotesRollTest#plusDePlaceGoesOnceTheLoopIsLonger`

**C18-notes-08** · détail · Notes, deux pistes qui ont une même note (piste dupliquée)
- Gestes : je choisis une note, puis je change de piste.
- On voit : la note jumelle est déjà choisie sur l'autre piste ; « Effacer » l'enlèverait.
- Cause : `PR:428, 439` ; `A/synth/SynthScreen.kt:338` (la grille ne sait pas que la piste a changé). Prouvé sur la grille seule, à qui l'on donne les notes d'une autre piste.
- Acceptation : en changeant de piste, rien n'est choisi.
- Rouge : `Cherche18NotesRollTest#theSelectionStaysWithItsTrack`

**C18-notes-09** · détail · Ligne acide, réglage d'un pas
- Gestes : un pas déjà à l'octave la plus basse ; je touche « Octave plus bas ».
- On voit : le bouton reste allumé et la note ne descend pas. Pareil en haut dans le code, non joué.
- Cause : `A/acid/AcidScreen.kt:405, 409`.
- Acceptation : au plus bas, « Octave plus bas » est gris ; au plus haut, « Octave plus haut » aussi.
- Rouge : `Cherche18NotesAcidTest#octaveDownIsGreyAtTheLowest`

**C18-notes-10** · détail · Ligne acide, réglage d'un pas
- Gestes : un pas muet qui a un accent ; j'enlève l'accent.
- On voit : le pas se remet à jouer. Même code pour « Slide », non joué.
- Cause : `A/acid/AcidScreen.kt:400, 401`.
- Acceptation : enlever l'accent ou le slide d'un pas muet le laisse muet.
- Rouge : `Cherche18NotesAcidTest#takingTheAccentOffASilentStepKeepsItSilent`

**C18-notes-11** · détail · Ligne acide, « Note de base »
- Gestes : je descends la note de base jusqu'au bout, puis encore.
- On voit : le bouton reste allumé et ne fait rien.
- Cause : `A/acid/AcidScreen.kt:415, 417` ; bornes dans `PM/Acid.kt:77`.
- Acceptation : au bout, le bouton est gris.
- Rouge : `Cherche18NotesAcidTest#theBaseNoteIsGreyAtItsLowest`

## Défauts prouvés : clavier MIDI et pistes gelées (lot C18-NOTES-2)

**C18-notes-12** · gêne · Clavier MIDI, « Apprendre mes pads »
- Gestes : je lance l'apprentissage, puis je quitte la page sans « Terminé ».
- On voit : le clavier MIDI est muet dans Sons, rien ne dit pourquoi ; d'après le code, les touches jouées sont en plus apprises comme pads.
- Cause : `A/ui/AppRoot.kt:1449-1454, 4428` ; `A/midi/MidiViewModel.kt:313, 450`.
- Acceptation : si je quitte la page pendant l'apprentissage, mon clavier joue.
- Rouge : `Cherche18NotesControllerTest#leavingThePageGivesTheKeysBack`

**C18-notes-13** · gêne · Clavier MIDI branché, pédale
- Gestes : je débranche le clavier avec la pédale enfoncée, puis je joue à l'écran.
- On voit : la pédale reste enfoncée dans le son, les notes tiennent.
- Cause : `A/midi/MidiViewModel.kt:260-291` : le débranchement lâche les notes, pas la pédale. Changer de piste guérit.
- Acceptation : clavier débranché, les notes s'arrêtent quand je lâche la touche.
- Rouge : `Cherche18NotesMidiTest#unpluggingWithThePedalDownLetsThePedalUp`

**C18-notes-14** · gêne · Menu d'une piste gelée
- Gestes : « Vider dans la partie A » sur une piste gelée.
- On voit : ses notes partent sans un mot, alors que le son gelé joue toujours. La page Notes, elle, refuse et l'explique. « Annuler » les rend.
- Cause : `RVM:8283-8286` n'a pas la garde de `RVM:8221-8227` ; `A/synth/TrackBar.kt:240-244`.
- Acceptation : sur une piste gelée, « Vider » garde les notes et dit de la dégeler d'abord.
- Rouge : `Cherche18NotesFrozenTest#theTracksMenuKeepsAFrozenTracksNotes`

**C18-notes-15** · gêne · ● du clavier, piste gelée
- Gestes : j'enregistre une phrase sur une piste gelée.
- On voit : les notes changent sous le son gelé ; le morceau ne les joue pas.
- Cause : `RVM:9606, 9646-9690, 9838-9841` : aucune garde de gel.
- Acceptation : ● sur une piste gelée ne change pas ses notes et dit pourquoi. (Le remède, refuser ou dégeler, est à choisir ; conseil : refuser.)
- Rouge : `Cherche18NotesTakeTest#aTakeLeavesAFrozenTracksNotes`

**C18-notes-16** · gêne · Clavier MIDI, association d'un bouton
- Gestes : j'associe la molette de modulation au volume, puis je la bouge.
- On voit : le volume ne bouge pas (un potard, lui, marche). Même chemin pour la pédale, non joué.
- Cause : `RVM:2975-2980, 2990` : la molette est traitée avant de lire l'association.
- Acceptation : une molette associée à un réglage le bouge.
- Rouge : `Cherche18NotesMidiTest#theModWheelLinkedToASettingMovesIt`

**C18-notes-17** · détail · Clavier MIDI, molette de hauteur
- Gestes : je débranche le clavier pendant que la molette est poussée.
- On voit : toutes les notes suivantes sont deux demi-tons trop haut.
- Cause : comme C18-notes-13.
- Acceptation : clavier débranché, les notes sont justes.
- Rouge : `Cherche18NotesMidiTest#unpluggingWithTheWheelPushedPutsTheKeysInTune`

**C18-notes-18** · détail · Clavier MIDI, « Apprendre mes pads »
- Gestes : une touche tenue pendant que je lance l'apprentissage ; je la lâche.
- On voit : sa note continue de sonner.
- Cause : `A/midi/MidiViewModel.kt:502`.
- Acceptation : la touche lâchée s'arrête, apprentissage en cours ou non.
- Rouge : `Cherche18NotesMidiTest#aKeyLetGoWhileLearningPadsEndsItsNote`

**C18-notes-19** · détail · Clavier MIDI, potards automatiques éteints
- Gestes : « Apprendre » un fader, puis je le bouge.
- On voit : l'appli attend toujours, sans rien dire.
- Cause : `A/midi/AutoKnobsVm.kt:153`, avant 161.
- Acceptation : l'appli entend mon fader, ou ne propose pas « Apprendre » tant que les potards sont éteints.
- Rouge : `Cherche18NotesControllerTest#aFaderIsLearntWithTheAutomaticKnobsOff`

**C18-notes-20** · détail · Clavier MIDI, fader déjà associé à un réglage
- Gestes : « Apprendre », puis je bouge ce fader.
- On voit : l'appli attend toujours, sans dire qu'il est pris.
- Cause : `A/ui/AppRoot.kt:1467-1470` ; `RVM:2990`. La priorité de l'association est voulue, l'attente muette non.
- Acceptation : l'appli entend le fader, ou dit qu'il est déjà pris.
- Rouge : `Cherche18NotesControllerTest#aFaderAlreadyLinkedToASettingIsHeardByTheCard`

**C18-notes-21** · détail · ● du clavier, piste gelée d'une mesure
- Gestes : je lance ●.
- On voit : le bandeau annonce quatre mesures, la boucle en a toujours une.
- Cause : `RVM:9454-9457` ; bandeau `A/ui/AppRoot.kt:4501-4517`.
- Acceptation : le bandeau n'apparaît que si la boucle a vraiment grandi.
- Rouge : `Cherche18NotesTakeTest#aFrozenTracksLoopIsNotSaidToHaveGrown`

## Soupçons (non comptés comme défauts)

Joués, mais la relecture neuve doute (tests dans `7980e282`) :
1. « Sélectionner » : un pincement lent viderait le choix. `PR:1239-1264`. Rouge en test, mais sur téléphone le zoom relance sans doute le geste.
2. « Forme d'onde » change aussi l'oscillateur 2. `A/synth/SynthScreen.kt:785-788, 806`. Semble voulu ; choix de design.
3. Une boucle plus courte qu'une mesure n'est répétée que sur une partie des 4 mesures de ●. `A/synth/TakeLoop.kt:17-24`. Calcul faux, mais « − » s'arrête à une mesure : aucun chemin prouvé dans l'appli.
4. Ligne acide : à l'octave la plus basse, « Octave plus bas » rallume un pas muet. `A/acid/AcidScreen.kt:405`. Disparaît avec C18-notes-09.

Lus seulement, jamais joués :
5. Le tempo envoyé au clavier n'est jamais oublié au débranchement. `A/midi/MidiViewModel.kt:149, 552-553`.
6. « Déconnecter » volontaire, puis reconnexion toute seule. `A/midi/MidiViewModel.kt:152, 198`.
7. Se connecter à un appareil parti entre-temps ne dit rien. `A/midi/MidiViewModel.kt`, `connect`.
8. Réglage des pads vers la batterie changé pendant qu'un pad est tenu : note qui tient. `A/midi/MidiViewModel.kt`, `noteOff`.
9. Même touche sur deux canaux : le compte des touches tenues les mélange. `A/midi/MidiViewModel.kt`, `keysOn`.
10. Touche MIDI tenue pendant un changement de piste. `RVM:9736-9750`.
11. Associer un bouton déjà pris efface l'ancienne association sans avis. `A/midi/MidiViewModel.kt`.
12. « Tout couper » envoyé par le clavier (120, 123) laisse pédale et molettes. `A/midi/MidiViewModel.kt`.
13. L'attente d'un bouton à associer reste en cours quand on quitte la page. `A/midi/MidiViewModel.kt`, `learn`.
14. « Oublier mes réglages pour cet appareil » et « Remettre comme au départ » : ni confirmation ni retour. `A/midi/ControllerUi.kt`.
15. Pourcentage de l'arpège tronqué d'un côté, arrondi de l'autre. `A/synth/PlayPanel.kt:103-105` et 64.
16. Ligne acide : « Copier → 1 » depuis la dernière mesure écrase la première. `A/acid/AcidScreen.kt:268`.
17. Ligne acide : on règle un pas d'une page qui n'est pas montrée. `A/acid/AcidScreen.kt`.
18. Notes : « Annuler » de « Vider » perdu en passant de Clavier à Notes. `A/synth/SynthScreen.kt`.
19. Notes : les actions pour lecteur d'écran s'arrêtent à 40 notes. `PR`, `rollAccessibleActions`.
20. Notes : un glissé interrompu peut laisser son dessin à l'écran. `PR:1147-1149`.

## Vu ailleurs

Rien de prouvé hors de la zone.

## Pas regardé

- Fin de `A/learn/Spotlight.kt`. Le reste de `learn` et le glossaire : lus, rien de prouvé.
- Vrai clavier MIDI, vrai téléphone, écoute : tout est joué en test, sans matériel ni moteur audio réel.
- Tablette et paysage : non joués.

## Réfuté

- « Tout voir » puis toucher écrirait à côté : test vert.
- La note de base acide changerait à la réouverture du projet : test vert.
- La pédale resterait enfoncée en changeant de piste : test vert.
- Pas acide choisi hors de la longueur après « 1 mesure », copie d'une page acide avec ses verrous, collisions de déplacer / dupliquer / coller / lier : lus, corrects.

Total : 0 grave, 10 gênes, 11 détails, 20 soupçons

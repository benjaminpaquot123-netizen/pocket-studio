# C18T-13 : relecture neuve
relu : f934fbfa9f7265ee97d4289a144b1d96c6df0ce7

Relecture par lecture seule : aucun test, aucune compilation lancés. Le rouge puis vert est lu dans l'historique (rouges 8488615f, b4132c47, 172c1be0, 8f6df1c5, a06b7b0a ; verts e92fe6e6, b4ae92ab) et dans le rapport du lot. « Échouerait sans la correction » se fonde sur la lecture des 11 classes de test et du code d'avant.
Première lecture sur b4ae92ab, puis lecture du seul commit suivant, f934fbfa (une constante, la note de décisions, le rapport).
RVM = `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt`.

## Les 13 défauts
- C18-remix-130 : tenu. Le micro de la case n'a plus de durée limite et garde les dernières secondes (RVM:13441-13498). S'il s'arrête seul, la case cesse de dire qu'elle enregistre et la prise est posée (RVM:5932-5940). `C18t13RemixCaseMicroTest` attend la fin forte de la minute : il échouerait avec l'ancien micro limité.
- C18-live-90 : tenu. Un micro par enregistrement, chacun ne touche qu'au sien (RVM:5900, 5927, 5932). `C18t13LiveSuiteTest` compte ce que le micro livre après « ■ Fin ».
- C18-remix-142 : tenu. `always = true` à la pose (RVM:5959, 2498-2499) ; avant, la prise était refusée sans un mot. Test : `C18t13RemixCasePoseeTest`.
- C18-live-15 : tenu. ■ finit la case avant que l'horloge change et ne relance rien (RVM:10910, 6011). Test : `C18t13LiveGrilleTest` (arrêt, prise gardée, sortie de page).
- C18-live-124 : tenu pour vider, copier, enregistrer et poser un son (RVM:6118, 6125, 6138). `C18t13LiveNoteTenueTest` a trois cas et des témoins.
- C18-live-92 : tenu. La piste lancée est celle où le son est rangé (RVM:5968-5978). Test : `C18t13LiveGrilleTest#aMicTakePlacedOnAnotherTrackIsHeard`.
- C18-live-93 : tenu dans le code. L'état « micro » est transmis à la notification (RVM:11140-11150), et `PlaybackService` ajoute le type micro. `C18t13LiveMicroTest` ne prouve que cet état, pas un vrai téléphone écran éteint.
- C18-live-79 : tenu. La prise Pad Live finit avant la coupure, le moteur attend la barre, 12 s au plus (RVM:11153-11170, 13251). Tests : `C18t13LivePadsTest`, dont l'attente bornée.
- C18-live-28 : tenu. Le texte ne s'affiche que pour la piste qui enregistre (`live/LiveNotes.kt:72, 96-99`). Test : `C18t13LivePisteTest`.
- C18-remix-185 : tenu. Les gestes de structure sont refusés et dits pendant la voix (`heldByVoiceTake`, RVM:3791 et ses appels) ; la voix suit sa partie si les longueurs changent (`TakePlan.movedIn`, RVM:2547, 2707). Test : `C18t13RemixMorceauBougeTest`, avec témoins.
- C18-remix-190 : tenu. Autre partie, boucle, ▶ d'une partie, « Écouter », pads et rangées sont retenus (RVM:3555, 3804, 4304, 4364, 4373, 4396, 4798, 4810, 4869). Test : `C18t13RemixPartieToucheeTest`, avec témoins.
- C18-remix-176 : tenu. Le tempo changé pendant le décompte devient celui de la prise (`pushTempo`, RVM:11415). Test : `C18t13RemixSonSurPisteTest`, avec témoin.
- C18-live-96 : tenu. Le refus est dit avant que la musique parte (RVM:5879-5883), avec un texte déjà traduit. Test : `C18t13LiveGrilleTest#recordingAnAudioCellWhileASoundIsPreparedIsSaid`.

## Le commit f934fbfa
- `TAKE_END_MS` à 12 s (RVM:13251) : bon. La mesure la plus longue (7 temps à 40 BPM, les bornes de l'appli) dure 10,5 s ; il reste 1,5 s de marge. L'attente reste bornée et s'arrête dès que la prise est finie. `C18t13LivePadsTest#appAwayTheEngineNeverWaitsForever` avance une horloge simulée par pas de 50 ms : à la lecture, 12 s y tiennent. Ce test ne vérifie pas la durée elle-même. La trouvaille sur les 10 s est réglée.
- Note de décisions, C18-remix-142 : « se pose en même temps qu'un autre son » correspond maintenant au code. Trouvaille réglée.
- Rapport : les trois chemins ajoutés nomment des tests qui existent, et les classes `C18t13*` comptent bien 42 tests. Les limites « Non prouvé, laissé » sont exactes, y compris « Rien n'a été entendu » quand seules des mesures muettes restent (RVM:5949-5954).
- Rouges dits hérités : pour I18nCatalogTest, les deux clés nommées en entier ne servaient déjà plus au code de l'appli sur la base def212bd, et le lot ne retire aucun texte. Pour Oracles1215Test, `rep-v1-graves-rapport.md:52` note les deux mêmes rouges avant ce lot. Tour8KeyboardBigFontTest et les nombres de tests verts reposent sur le seul rapport.

## Trouvailles
- Détail, RVM:5919-5930 : « Annuler » touché avant que le micro s'ouvre. Si l'ouverture échoue, « Le micro ne répond pas : réessaie. » s'affiche quand même, car `cancelled` n'est lu qu'après (RVM:5934). Reconnu dans le rapport.
- Détail, RVM:2498-2504 : deux poses peuvent tourner ensemble. La première finie remet l'état au repos : « Pose du son… » disparaît pendant que l'autre travaille encore, et un nouveau son est accepté. Rien n'est perdu. Reconnu dans le rapport.
- Détail, RVM:6093-6118 : `placeInCell` retient le projet, puis peut attendre l'étirement du son. Si une prise se pose pendant ce temps dans la même brique, sur une autre piste, `audioLandedIn` peut désigner cette autre piste. La case en attente ne reçoit alors pas son nouveau contenu au moteur à cet instant. Très rare, absent du rapport.
- Détail, RVM:2612 : la durée maximale d'une prise de voix est calculée au tempo de départ. Tempo ralenti pendant le décompte, une prise très longue peut s'arrêter un peu tôt ; elle est gardée et c'est dit. Absent du rapport.

## Craintes écartées après lecture
- Prise effacée par le ménage des sons : non. `PadSamples.prune` ne libère que la mémoire, jamais un fichier. De plus, l'enregistrement du son et son entrée dans le projet se suivent sans attente sur le même fil (RVM:5961-5965).
- Mémoire des longues prises : le plafond écrit est 300 s, mais une case audio tient 256 pas au plus (`LiveCells.maxBars`). À 40 BPM, cela fait environ 104 s gardées, soit 20 Mo, et 40 s à 120 BPM. Pas plus qu'avant le lot.
- « ■ Fin » coincé : tous les chemins de sortie du micro vident l'état de la case (RVM:5927-5933, 6011-6013, 6045).
- Moteur coupé à tort : au bout de l'attente, il ne s'arrête que si l'appli est toujours cachée et rien ne joue (RVM:11167).
- Gestes encore permis pendant la voix : couper une partie en deux, regarder une autre partie sans la suivre, « ■ Tout ». C'est voulu et écrit dans les décisions.

## Non vérifié
- Vrai téléphone : micro, casque débranché, appel entrant, écran éteint, système qui retire la notification pendant l'attente de 12 s.
- L'exécution des tests et la garde transverse. D'après le rapport, les 83 classes voisines n'ont pas été rejouées en entier depuis e92fe6e6.
- 13 des 14 traductions du texte neuf (seul l'anglais a été lu).
- Annuler, ou notes changées dans un éditeur, pendant qu'une case attend sa barre : le renvoi au départ existe (RVM:5579), non éprouvé ici.
- Gestes du Guide ou du tuto qui changent le morceau pendant une voix, hors « Écouter » et « Depuis le début ».
- Tempo changé pendant qu'une case audio enregistre : la coupe prend le tempo de la fin (RVM:5950) ; c'était déjà ainsi avant le lot.

Verdict : 0 bloquant, 0 grave

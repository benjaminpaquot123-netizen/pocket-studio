# CHERCHE-18 : zone « tuto » (tuto, guide, aide, accueil)

Code testé : `3d7ac8d15d30e19d5bdab0566cf1ba6e2700f160` (branche partie de `3412c571`, même appli). Relecture neuve faite (lecture seule, sans rejouer les tests) : 11 défauts tiennent, 0 réfuté ; ses précisions sont reportées ici.

## Défauts prouvés

### C18-tuto-01 : un cours Pro fini est dit « en cours » partout ailleurs (gêne)
- Écran : « J'apprends », « Mes projets », accueil, ligne « Reprendre le tuto ».
- Gestes : finir un cours Pro d'un des 24 styles qui ont l'étape « formats », en partageant le morceau sans faire l'étape de lecture d'avant.
- On voit : le panneau dit « Bravo, fini », les autres écrans proposent encore « Reprendre ».
- Cause : `TutoController.kt:178-189` (`settled`) compte l'étape de lecture comme réglée ; `TutoResume.kt:24-28` (`finished`) et `TutoPanel.kt:762` (`tutoCourseFinished`) ne le font pas ; `resumable` (`TutoController.kt:315-317`) a le même oubli.
- Acceptation : quand le tuto me dit « Bravo, fini », aucun écran ne me propose plus de le reprendre.
- Test rouge : `Cherche18TutoNiveauTest#coursFiniSelonLePanneauNestPlusEnCoursAilleurs`, `#coursFiniNeSeReprendPlus`.

### C18-tuto-02 : « Continuer en Pro » fait perdre la place (gêne)
- Écran : panneau du tuto, liste des chapitres (≡).
- Gestes : cours Facile avancé, tout fait jusqu'à une étape propre au Facile (« basse, 2e morceau »…), puis « Continuer en Pro (tous les outils) ».
- On voit : retour plusieurs chapitres en arrière, sans un mot (34 styles).
- Cause : `TutoController.kt:387` (`setLevel`) puis `save` (~1072) : étape absente de l'autre niveau = première étape non faite, au lieu du même chapitre.
- Acceptation : quand je change de niveau, je reste dans le chapitre où j'étais.
- Test rouge : `Cherche18TutoNiveauTest#passerEnProGardeLaPlace`.

### C18-tuto-03 : le premier morceau d'une ligne vaut la ligne entière en Pro (gêne)
- Écran : panneau du tuto.
- Gestes : en Facile, écrire le premier morceau de la basse (ou des accords), puis « Continuer en Pro (tous les outils) ».
- On voit : l'étape Pro, qui demande la ligne entière, est cochée « Déjà fait » (34 styles).
- Cause : `setLevel` et `save` (`TutoController.kt:387`, ~1072) gardent les étapes cochées par leur nom sans les revérifier ; à l'arrivée sur une étape, `TutoPlay.undone` (`TutoPlay.kt:112`) ne décoche que les étapes de partie ou de transition, jamais une ligne de notes.
- Acceptation : une étape n'est cochée que si ce qu'elle demande à mon niveau est vraiment dans mon morceau.
- Test rouge : `Cherche18TutoNiveauTest#unMorceauDeLigneNestPasLaLigneEnPro`.

### C18-tuto-04 : le ▶ d'une carte du Guide avalé par la mesure (gêne)
- Écran : le Guide, cartes du chapitre 6 qui ont une écoute (« Stéréo / Mono », « Tel quel / Téléphone », « Sans / Avec », référence).
- Gestes : ouvrir la carte, toucher ▶ pendant que le Guide mesure tout seul le morceau.
- On voit : le bouton se prépare, puis plus rien : ni son, ni message.
- Cause : la mesure écrit dans le projet (`GuideViewModel.kt:331`, lancée par `GuidePanel.kt:441`) ; `GuideListen.kt:250-254` compare l'identité du projet et abandonne l'écoute dès qu'elle a changé.
- Acceptation : quand je touche ▶ sur une carte du Guide, j'entends l'exemple, même si le Guide mesure en même temps.
- Test rouge : `Cherche18TutoGuideTest#uneEcouteDemandeePendantLaMesureSEntend`.

### C18-tuto-05 : « Placer chaque piste pour moi » abandonné sans un mot (gêne)
- Écran : le Guide, carte du mixage.
- Gestes : toucher « Placer chaque piste pour moi », puis replier le Guide ou lancer la musique avant la fin de la mesure.
- On voit : rien n'est placé, rien n'est dit.
- Cause : `cancelMeasure()` annule aussi le choix en attente (`GuideViewModel.kt:272-281`, 306-308 ; appelée par `AppRoot.kt:2518` et 2571-2573).
- Acceptation : quand je demande un réglage au Guide, il se fait, ou l'appli me dit pourquoi il ne s'est pas fait.
- Test rouge : `Cherche18TutoGuideTest#placerChaquePisteAbandonneLeDit`.

### C18-tuto-06 : même bouton, un réglage touché pendant la mesure (gêne)
- Écran : le Guide, carte du mixage.
- Gestes : toucher « Placer chaque piste pour moi », puis bouger un volume ou un bouton du son avant la fin.
- On voit : rien n'est placé, rien n'est dit.
- Cause : `if (!same) return false` sans message (`GuideViewModel.kt:330`), puis retour muet ligne 276.
- Acceptation : la même qu'en C18-tuto-05.
- Test rouge : `Cherche18TutoGuideTest#placerChaquePistePendantUnReglageLeDit`.

### C18-tuto-07 : même bouton touché deux fois : un message faux (détail)
- Écran : le Guide, carte du mixage.
- Gestes : toucher deux fois « Placer chaque piste pour moi » pendant la mesure.
- On voit : le réglage est fait, mais un message orange dit « Rien à changer ici : la piste n'a pas cet effet ou il est déjà réglé. »
- Cause : `GuideViewModel.apply` (l. 272-281) lance deux attentes ; le bouton reste actif pendant la mesure (`GuidePanel.kt:793`).
- Acceptation : quand je touche deux fois un choix du Guide, il se fait une fois et l'appli ne dit que ce qui s'est passé.
- Test rouge : `Cherche18TutoGuideTest#placerChaquePisteToucheDeuxFoisNeDitPasDeMesurer`.

### C18-tuto-08 : le panneau du tuto reste plié à l'étape suivante (gêne)
- Écran : le tuto, tous les écrans ; joué en Pro, neurofunk, chapitre « Le mix ».
- Gestes : panneau ouvert sur une étape à faire, toucher soi-même l'onglet Mix, faire l'étape, « Suivant ».
- On voit : l'étape suivante, à lire, arrive panneau plié : ses mots ne se voient pas. Avec « Je le fais », la même étape s'ouvre (témoin vert).
- Cause : `AppRoot.kt:2422-2427` plie le panneau par `tuto.toggleOpen()`, qui note `userFolded` comme si l'utilisateur l'avait plié (`TutoController.kt:396-400`) ; puis `open = !userFolded || atEnd` (l. 1094). Voisin de deux retours de Benjamin (`docs/RETOURS.md:116-117`). Même pli en mode Simple (`AppRoot.kt:1709`, 1711 ; lu, non joué).
- Acceptation : si c'est l'appli qui a plié le panneau pour me montrer l'écran, l'étape suivante se rouvre toute seule.
- Test rouge : `Cherche18TutoPliTest#apresUnOngletToucheLEtapeSuivanteSOuvre`.

### C18-tuto-09 : la copie d'un morceau en tuto perd son tuto (détail)
- Écran : « Mes projets ».
- Gestes : « Dupliquer » un morceau dont le tuto est en cours, ouvrir la copie.
- On voit : la copie garde le mode Simple ou Pro, mais plus aucun « Reprendre le tuto ». « La version d'avant la séance » perd les deux.
- Cause : `ProjectsViewModel.kt:244-251` copie `ProjectModes`, jamais `PrefsTutoStore`. `restoreOpening` (l. 369-375) ne copie ni le mode ni le tuto.
- Acceptation : la copie d'un morceau en tuto reprend au même chapitre que l'original ; « La version d'avant la séance » garde le mode et le tuto, sans cocher une étape qui n'est pas dans ce morceau-là.
- Test rouge : `Cherche18TutoCopieTest#laCopieDunMorceauEnTutoGardeSonTuto`, `#laVersionDAvantLaSeanceGardeSonModeEtSonTuto`.

### C18-tuto-10 : téléphone plein au premier lancement : la carte touchée ne répond plus (gêne)
- Écran : la bienvenue (premier lancement).
- Gestes : stockage plein, « Partir de zéro », « Pro » ; faire de la place ; retoucher « Partir de zéro ».
- On voit : la bienvenue reste là et la carte ne fait plus rien. Même garde pour la démo, le Remix, Pad Live, les défis et la voix (lu). « Plus tard » marche encore.
- Cause : `Welcome.kt:118-121` pose `leaving = true` avant la création, et rien ne le remet à faux quand elle échoue.
- Acceptation : si mon premier morceau n'a pas pu être créé, je peux retoucher n'importe quelle carte de la bienvenue et elle marche.
- Test rouge : `Cherche18TutoPleinTest#bienvenueSurUnTelephonePleinLesCartesRepondentEncore`.

### C18-tuto-11 : téléphone plein : ni la bienvenue ni « J'apprends » ne disent pourquoi rien ne s'ouvre (gêne)
- Écran : la bienvenue ; accueil › « J'apprends » › un style.
- Gestes : stockage plein, choisir « Partir de zéro », ou un style du tuto.
- On voit : pour le tuto, un fond vide 5 secondes puis l'ancien morceau ; aucun mot dans les deux cas.
- Cause : l'échec va dans `ProjectsUi.message` (`ProjectsViewModel.kt:455-458`), affiché seulement par « Mes projets » (`ProjectsScreen.kt:238`) ; les appels de `AppRoot.kt` (1065, 1256, 1257, 1261) ne donnent rien à faire en cas d'échec.
- Acceptation : si un morceau n'a pas pu être créé, l'appli me dit pourquoi, là où je suis.
- Test rouge : `Cherche18TutoPleinTest#bienvenueSurUnTelephonePleinLeDit`, `#leTutoSurUnTelephonePleinLeDit`.

## Soupçons (lus, non prouvés, non comptés)
- Un rendu qui lève une erreur (mémoire pleine) pendant une écoute du Guide (`GuideListen.kt`) ou du tuto (`TutoController.kt`, fonction `listen`) : aucun `try`, l'écoute pourrait rester « en préparation » ou fermer l'appli.
- `TutoController.kt:264` : une étape « ta boucle, puis l'exemple » ne se souvient que de la dernière étape écoutée ; aller voir une autre étape du même genre et revenir obligerait à réécouter les deux.
- `TrackSheet.kt:666-675` : une couche transposée d'un nombre de demi-tons qui n'est pas une octave ronde (réglée ailleurs) serait arrondie dès qu'on touche les boutons d'octave.
- `TutoPanel.kt` (`TutoChooser`) : au-delà de trois tutos en cours, « + 2 » s'affiche sans dire lesquels.

## Vu ailleurs
- `ProjectsViewModel.kt:455-458` : tout échec sur un projet n'est dit que dans « Mes projets » ; les autres écrans qui créent un morceau (zone accueil) sont à regarder.

## Pas regardé
- Le son des exemples et des tutos (aucune écoute), les 37 cours note à note, les langues autres que le français, le toucher réel sur téléphone.
- Un appel entrant pendant une écoute du tuto ou du Guide.

## Passages
- Lecture des quatre paquets, puis des derniers fichiers (ouverture animée, aide, projecteur) : rien de neuf au dernier passage.
- Robot au hasard, non gardé : 14 parties de 260 gestes, dont 8 dans un tuto en cours (Facile et Pro, 8 styles) et 3 menées au bout dans le Guide et l'aide ; aucun plantage. Les 3 autres se sont arrêtées à l'ouverture d'un tuto : l'écran se recrée, limite du test.

Total : 0 grave, 9 gênes, 2 détails, 4 soupçons

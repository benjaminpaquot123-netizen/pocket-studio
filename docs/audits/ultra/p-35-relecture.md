# Relecture neuve du lot P-35

relu : 46baceae80ae9478913146874b9908baa358bd25

Trois relectures en lecture seule, chacune par un sous-agent neuf, aucun test lancé. La dernière a lu le code de 1d7e03a8b1, identique à celui du sha ci-dessus : seuls le rapport et les décisions ont changé entre les deux, et elle ne les a pas relus.

1. Code de 6477b5af0c : 1 grave (l'analyse du tempo tenait le verrou que `pin` prend sur le fil principal) et 10 mineurs. Grave corrigé par 008b9bad13 (rouge) et b4a55dd2d0 (vert).
2. Code de 281780f873 : 0 grave, 6 mineurs. Quatre corrigés dans 1d7e03a8b1. Laissés : l'attente du tempo quand on rechoisit une ancienne chanson (voulue, voir le rapport), et `delete`/`prune` sans verrou dans `StemStore.kt` (sans effet visible).
3. Code de 1d7e03a8b1 : les constats ci-dessous.

## Constats laissés, tous mineurs

1. **Nouveau.** `RvmSongFollow.kt` l. 69 : partie montrée = partie entendue, première prise de mélodie sur une piste neuve : la partie ne boucle plus, la chanson continue pendant la prise, comme pour une mélodie déjà là. Non couvert par un test ; l'écriture des notes au changement de partie n'a pas été vérifiée dans ce cas.
2. **Déjà dans la base.** Même ligne : une autre partie montrée que celle entendue, une piste vide ajoutée hors prise fait encore boucler. Dit dans le rapport et les décisions.
3. **Preuve manquante.** `StemStore.kt` l. 106 : « une seule fois par vie de l'appli » n'est prouvé par aucun test (il faudrait un téléphone plein).
4. **Test.** `P35EmptyTrackTest#aTakeOnANewTrackStillBringsTheSoundToThePartShown` n'affirme pas que rien ne bouclait avant la prise. Réponse du correcteur : au commit rouge 5a0f406757, le test échouait parce que rien ne bouclait ; montrer l'autre partie n'arme donc rien.
5. **Déjà dans la base, rare.** `SeparationService.kt`, `onDestroy` : service détruit pendant qu'une chanson attend un téléchargement annulé, l'écran peut rester sur « Lecture de… ».
6. **Déjà dans la base, course étroite.** `SeparationService.kt` l. 219-223 et 266-270 : « Annuler » juste entre la fin d'une passe et le départ de la suivante peut laisser l'état affiché.
7. **Texte.** `notifyWait` dit « annulée » même quand c'est Android qui a arrêté la séparation.

## Vérifié sans défaut trouvé, par lecture

- Abandon d'une chanson en attente, arrêt par Android avec une chanson en attente, enchaînement des passes (un seul modèle à la fois).
- Prise de mélodie sur une piste neuve, autre partie montrée : le son y vient. Chanson arrêtée : rien ne s'arme.
- Affinage du tempo hors du verrou de `pin` ; aucun code du thread audio touché dans les fichiers lus.

Non ouverts par la dernière relecture : l'écriture des notes d'une prise, annuler et rétablir des pistes, VerifiedDownload, les tests P35 Tuner, LivePads, Slicer, SongWords, Waveform et RemixLength, une partie des traductions.

## Relais du paquet 56 (relecture neuve de la fusion)

Un sous-agent neuf, en lecture seule, a relu la fusion 841855d5b0 (`eq/paquet-56` dans ce lot) et la liste de fichiers du rapport (46baceae80). `RvmSlicer.kt`, seul fichier résolu à la main, garde les deux comportements : la distance fine selon la durée du son, et la coupe retirée pendant la recherche. Rien de perdu ailleurs. Trois mineurs laissés : `SAME_CUT` double la valeur de `Slicer.SAME` ; aucun test ne joue un son long avec une coupe retirée pendant la recherche ; les papiers du lot ne sont pas dans « fichiers: ». Compilation et tests : non joués par le relecteur.

Verdict : 0 bloquant, 0 grave

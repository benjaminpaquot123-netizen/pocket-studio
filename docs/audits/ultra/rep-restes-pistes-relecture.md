# Deuxième relecture : REP-RESTES-PISTES
relu : c3b929398e900619fcb333cb93af526fd00c4143

Avant le relais du paquet 54, le lot seul avait été relu sur 1536652e75d72c7391132ae88bc2f595a6ae098e.

Tout est fait en lisant le code : aucun test lancé, rien écouté, aucun écran regardé.

## Vérifié
- **Musique qui reste à tort** (`RvmAlone.kt`, `stopAloneBody`) : aucun cas trouvé sur le chemin principal.
  - Rien demandé depuis : l'arrêt se fait comme avant.
  - Partie du morceau en attente ou en cours : la musique continue, c'est voulu.
  - Une scène seule choisie, le morceau vidé, « ⟳ Partie » pendant que le morceau joue : l'arrêt se fait encore.
  - ■ remet tout à zéro : aucune demande ancienne ne passe dans une écoute suivante.
- **Prises** : au micro, lancer une partie est refusé. Au clavier, une prise n'est plus coupée si le morceau est demandé.
- **Mixage** : les solos de l'écoute sont retirés, puis `pushMixer` renvoie le mixage du projet.
- **Courbes et audio** : non renvoyés quand le morceau est demandé, mais la partie qui entre envoie les siens. D'ici la barre de mesure, la prise peut encore s'entendre.
- **Bloc retiré de `pushLayersChange`** (`RvmTrackPush.kt`) : bien inatteignable. Un son changé sort plus haut, par l'envoi complet.
- **Tests neufs** : le premier serait rouge sans la correction (d'après le code). Le témoin prouve l'arrêt quand rien n'est demandé.
- **Reste du lot, œil neuf** : pad vide, autre prise, bannière des solos, filtre du balayage, boucle pleine, brique dupliquée, casque, phrase arabe. Rien de bloquant ni de grave.

## Constats
1. **Détail, nouveau** pour une écoute commencée dans le silence : `AppRoot.kt:6303-6308`, `RvmAlone.kt` (`stopAloneBody`), `RvmPlayedPart.kt:22-50`.
   Partie du morceau en attente, puis bouton de boucle du mixage simple avant la barre de mesure. Avant : la musique s'arrêtait et la boucle partait. Maintenant : le morceau entre quand même, avec « ⟳ Partie » allumé. Une mesure au plus ; pas confirmé que les écrans permettent cet enchaînement.
2. **Détail, déjà là** : `RvmAlone.kt`, `startAlone`.
   Écoute depuis le silence, morceau demandé, puis un autre son écouté seul, puis éteint : la musique s'arrête, le morceau demandé ne revient pas.
3. **Détail, nouveau** : `RepRestesPistesAloneTest.kt`, `theSongAskedForMeanwhileGoesOn…`.
   Il ne couvre que la partie en attente, pas le morceau vraiment en cours, ni le mixage rendu. « inSong » était déjà vrai à cause de la prise.
4. **Détail** : fichier `alone` à la racine du dépôt, non suivi par git (un journal Gradle, sans doute une redirection ratée). Je ne l'ai ni créé ni touché. À ne pas commiter.
5. **Rappel** : le constat 1 de la première relecture (gêne, déjà là, première piste et V2-056) n'est pas touché par ces deux commits. Ses constats 2 et 3 sont réglés.

## Non vérifié
- Le comportement réel du moteur au changement de partie, et le son.
- L'écoute éteinte pendant un export (`releaseAlone` sort alors plus tôt).
- Les autres fichiers de tests du lot et les 13 autres langues.
- Le constat 1 de la première relecture n'a pas été rejugé.


## Première relecture (ses constats 2 et 3 sont réparés depuis)

Tête lue la première fois : 33ca37ff8cbb382e73419d33778d3ade2a2f111a

### Ce que j'ai vérifié (lecture du code, aucun test lancé)
- Tout le diff `416929e213..ff9669abb7` (app/src et project-model) et `1f885071d7`, avec les appelants suivis dans HEAD.
- Dans HEAD, les fichiers du lot sont les mêmes qu'à `ff9669abb7`, sauf la phrase arabe corrigée ; rien d'autre n'a bougé dans `rhythm/` ni dans le code du modèle.
- Fichiers touchés : tous permis par la fiche. Aucun son, aucun secret, aucun nom de modèle dans le diff.
- Couche écoutée seule (248) : son changé, le moteur rend tous les sons et la puce s'éteint aussi (`TrackSheet.kt:818`). Le volume, lui, garde l'écoute seule.
- Écoute seule d'une prise : partie lancée, autre prise choisie, morceau vidé : juste quand la musique jouait déjà.
- Courbe de balayage : annuler, rétablir, retirer : juste. Un filtre remis à la main n'est pas pris pour celui du balayage : l'effet changé emporte sa courbe, puis la modification suivante fait oublier le balayage.
- Brique dupliquée (AIL-13), pad sans coup (191), casque (193), bannière des solos (243), boucle pleine (S06) : le code fait ce que dit la phrase.
- Les deux phrases neuves dans les 14 langues : sens juste, aucun contresens vu.
- Le rapport dit « tenté », jamais « corrigé », et nomme ce qu'il laisse.

### Constats
1. `RvmRecordNotes.kt:24` et `SimpleMelody.kt:61` : V2-056 n'est pas réparé pour la première piste.
   Scénario : huit pistes prises, la première porte un nom de mélodie (« Mélodie », « Lead »), son choisi à la main, vide partout ; je touche ●. La prise s'y écrit (`RvmMelodyTrack.kt:45`), mais elle n'est pas recopiée dans les autres parties : les deux lignes ne regardent que les pistes ajoutées, pas la première. La phrase du rapport est donc trop large, et le test n'essaie qu'une piste ajoutée.
   Gravité : gêne, cas rare. Déjà là avant le lot, réparation incomplète, non dite dans le rapport.
2. `RvmAlone.kt:171` (`stopAloneBody`) : écoute seule d'une prise commencée musique arrêtée, puis une partie du morceau lancée, puis écoute seule éteinte : le morceau demandé s'arrête.
   Le test « le morceau continue » part toujours d'une musique déjà en route ; ce cas n'est ni testé ni dit.
   Gravité : gêne. Déjà là avant le lot. Vu dans le code ; je n'ai pas confirmé qu'un écran permet ce geste.
3. `RvmTrackPush.kt:144` (`pushLayersChange`) : le bloc `if (l.sound != was.sound)` ne sert plus jamais, la condition du haut sort avant lui.
   Gravité : détail, sans effet pour l'utilisateur. Nouveau.

### Ce que je n'ai pas vérifié
- Aucun test ni self-test lancé : les résultats « verts » du rapport sont repris, pas rejoués.
- Rien écouté, aucun écran regardé, rien sur téléphone.
- La fusion de l'intégration elle-même n'est pas relue.
- Duplication d'une brique depuis le Live (fichier interdit au lot) : pas suivie.
- Annuler un choix de prise pendant son écoute seule : la relance ne se fait que sur un choix, un court silence reste possible ; pas suivi jusqu'au bout.


Suite donnée : le fichier `alone` était un journal jetable, supprimé, jamais commité.

Depuis la tête relue : rapport et relecture seulement, aucun code.

## Fusion de relais du paquet 54, relue par un relecteur neuf

### Relecture d'empilement rep-restes-pistes, tête c3b929398e (fusion 1f9bd94f49 = 3b1432462b + 02d6b3f3f1)
Lu et vu :
- `git show --remerge-diff 1f9bd94f49` : vide, fusion automatique sans retouche à la main.
- Aucun fichier de code du lot changé aussi par le dessous ; aucun fichier commun avec t18-07 (`RvmLiveCells.kt`, `RvmStage.kt`, `LiveScreen.kt` d'un côté, `RvmAlone.kt`, `RvmScenes.kt` et les autres de l'autre).
- Fonctions dont la déclaration change, cherchées des deux côtés (script) : aucune appelée à l'ancienne.
- `RvmAlone.kt:56` `startAlone`, `:113` `aloneFollowsTake`, `:121` `songAsked`, utilisé en `:115`, `:142`, `:146`, `:167`, `:172` : même condition partout. `songEnded` de t18-07 n'en dépend pas.
- `RvmScenes.kt:109` et `:115` `copySceneWithVoicesTo` : la fonction existe (`Scenes.kt:477`), copie la voix sur une piste neuve, et refuse un numéro de partie hors limites ; `:124` `sayVoiceLeftOut` compte les voix des deux parties et prévient.
- `SceneDuplicateTest.kt:29-48` (une annulation, message quand tout est plein) : à la lecture, toujours vrai avec la copie des voix.
- `RvmTrackPush.kt:134` : le `||` compare bien son et rôle de chaque couche.
- i18n : +2 clés (`c18t_84.json`) dans les 14 langues, JSON valides, aucun doublon.
- Commit docs c3b929398e : 4 lignes du rapport, aucun code ; « fichiers: » nomme tout ce que le lot change. Ni lien symbolique ni audio ajouté.
Constats :
- mineur : posé sur la fusion 02d6b3f3f1, pas sur 737416a10b. La tête du haut n'a donc pas les compléments de rapport de p-04 ni de t18-07 : pousser seulement cette tête les perdrait. Fusionner chaque tête.
Pas vérifié : aucun test joué par moi, aucune compilation, aucune écoute.

Verdict : 0 bloquant, 0 grave

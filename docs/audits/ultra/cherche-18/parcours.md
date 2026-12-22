# CHERCHE-18, zone « parcours » : créer, remixer, enregistrer, quitter, reprendre, partager

Code cherché : `3d7ac8d15d30e19d5bdab0566cf1ba6e2700f160` (même appli que `3412c5719`). Rien n'est réparé, aucun fichier existant n'est modifié.
Preuves : 45 tests neufs, rejoués en entier à la fin : 31 rouges, 14 verts. Tout tourne sous Robolectric (vraie appli Compose, vrai disque, faux moteur audio) : ni vrai téléphone, ni vrai son.
Une relectrice neuve (sous-agent, lecture seule) a relu chaque défaut avec le code : aucun réfuté en entier, trois affaiblis (dits plus bas).

Préfixes : A/ = `app/src/main/java/com/pocketstudio/app/`, PM/ = `project-model/src/main/kotlin/com/pocketstudio/model/`.
Tests, noms courts : Catalogue = `Cherche18ParcoursCatalogueTest` (`:project-model`) ; MesProjets = `projects.Cherche18ParcoursMesProjetsTest` ; Departs, StockagePlein, Seances, Creations = `journey.Cherche18Parcours…Test` (`:app`).

## Défauts prouvés

### C18-parcours-01 (grave) · Accueil, Pad Live, téléphone plein
- Gestes : j'ai un morceau ouvert et pas encore de morceau « Live » ; le téléphone n'a plus de place ; accueil › carte « Pad Live ».
- On voit : « Pad Live a son propre morceau « Live » : « … » t'attend dans Mes projets », puis Pad Live s'ouvre sur mon morceau à moi. Ce que j'y change va dans mon morceau.
- Cause : A/ui/AppRoot.kt:1882 (`showPadLive = true` avant la création, l. 1890, qui n'a aucune sortie en cas d'échec) ; même forme à 1759-1761 depuis la bienvenue.
- Acceptation : si le morceau « Live » ne peut pas être créé, Pad Live ne s'ouvre pas sur mon morceau, et une phrase me dit pourquoi.
- Test rouge : StockagePlein#padLiveRefusedNeverOpensOnMySong

### C18-parcours-02 (grave) · Mes projets › ⋯ › version d'avant la dernière séance
- Gestes : je remplace un son enregistré, je quitte, je rouvre le morceau, puis je demande la copie d'avant la séance.
- On voit : « Copie faite », mais le son d'avant n'y est pas : le pad est muet.
- Cause : à la réouverture, A/rhythm/PadSamples.kt:65-74 range les sons inutilisés dans `samples-retired` (effacés après 7 jours, l. 77 et 197) ; la liste à garder (A/rhythm/RhythmViewModel.kt:8339-8348) ne regarde pas la version d'ouverture ; PM/ProjectCatalog.kt:80-93 ne copie que `samples/`.
- Acceptation : la copie d'avant la séance joue tous les sons que le morceau avait à ce moment-là.
- Test rouge : MesProjets#theCopyFromBeforeTheSessionHasItsSounds

### C18-parcours-03 (gêne) · Accueil et Nouveau morceau, téléphone plein
- Gestes : un morceau est déjà ouvert, plus de place ; je crée un morceau vide, j'ouvre une démo, un Remix depuis l'accueil ou Pad Live.
- On voit : rien. La page se ferme, l'ancien morceau est toujours là, aucune phrase.
- Cause : A/projects/ProjectsViewModel.kt:440-468 pose le message dans l'état, dessiné seulement par A/projects/ProjectsScreen.kt:237 ; `create` (200-242) ne prévient pas l'appelant. Appelants muets : A/ui/AppRoot.kt:1143, 1256, 1257, 1261, 1761, 1890, 2006, 2021. L'assistant, lui, le dit (vers 953).
- Acceptation : quand le téléphone est plein, chaque création refusée le dit là où je suis.
- Tests rouges : StockagePlein#anEmptySongRefusedIsSaid, #aDemoRefusedIsSaid, #aRemixFromHomeRefusedIsSaid, #padLiveRefusedIsSaid

### C18-parcours-04 (gêne) · Remix, liste des chansons séparées
- Gestes : je retire une chanson de mon morceau pendant une séance, puis je la jette de la liste du Remix ; je demande ensuite la version d'avant la séance.
- On voit : la chanson part sans refus, alors que la version d'avant la séance la joue encore.
- Cause : PM/ProjectCatalog.kt:206 (`stemSetUsers`) et A/remix/StemStore.kt:69-80 lisent le projet et sa sauvegarde, jamais la version d'ouverture. Contraire à docs/DECISIONS.md:176.
- Acceptation : une chanson utilisée par une version que l'appli me garde ne se jette pas sans me dire quel morceau s'en sert.
- Test rouge : Seances#theRemixOfTheVersionBeforeIsNotThrownAway

### C18-parcours-05 (gêne) · Partager › morceau en .zip
- Gestes : un son de mon morceau a disparu du téléphone ; je partage le morceau en .zip depuis la feuille de partage.
- On voit : « C'est prêt », sans un mot sur le son manquant.
- Cause : A/export/SaveProjectZip.kt:29-41 et A/projects/ProjectsViewModel.kt:338-350 (le manque va dans le message de Mes projets, invisible ici). Par lecture seulement : une chanson de Remix absente n'est pas comptée (PM/ProjectCatalog.kt:288-309).
- Acceptation : au partage en .zip, si un son manque, la phrase me dit combien, là où j'ai partagé.
- Test rouge : Seances#aZipMadeFromShareSaysTheSoundItLacks

### C18-parcours-06 (gêne) · Nouveau morceau › nom tapé › « Fais-moi un morceau » › ✕
- Gestes : je tape « Anniversaire de Léa », je touche « Fais-moi un morceau », je ferme l'assistant, puis j'ouvre Pad Live (dans les 15 minutes).
- On voit : le morceau de Pad Live s'appelle « Anniversaire de Léa ».
- Cause : A/projects/NewProjectPage.kt:190 garde le nom 15 min (A/projects/ProjectsViewModel.kt:500-525) ; la fermeture de l'assistant (A/ui/AppRoot.kt:941, A/library/SoundLibraryViewModel.kt:1047) ne l'oublie pas, alors que le commentaire du code le promet.
- Acceptation : un nom tapé pour un morceau que je n'ai pas fait ne va jamais à un autre morceau.
- Test rouge : Departs#aNameTypedForASongNotMadeNeverNamesPadLive

### C18-parcours-07 (gêne) · Mes projets, copie, import ou retour de corbeille du morceau « Live »
- Gestes : je copie « Live » (ou je l'importe en .zip, ou je le ressors de la corbeille alors qu'un autre existe), puis accueil › Pad Live.
- On voit : la carte Pad Live ouvre le dernier modifié des deux : ma copie, pas mon Pad Live.
- Cause : PM/ProjectCatalog.kt:113 (`duplicate`), 154 (`restore`), 327 (`importZip`) gardent `padLive.home` ; A/ui/AppRoot.kt:1883 prend le premier trouvé.
- Acceptation : la carte Pad Live ouvre toujours le même morceau « Live » ; une copie est un morceau comme les autres.
- Tests rouges : Catalogue#aCopyOfPadLivesProjectIsNotASecondPadLiveHome, #anImportedPadLiveProjectIsNotASecondPadLiveHome, #padLiveBackFromTheTrashIsNotASecondPadLiveHome

### C18-parcours-08 (détail) · Mes projets, deux morceaux du même nom
- Gestes : j'importe un .zip, je ressors un morceau de la corbeille, j'ouvre deux fois la même démo, ou je passe deux fois par « Remix » de la bienvenue (le Remix habituel de l'accueil, lui, donne bien « Remix 2 »).
- On voit : deux cartes au même nom ; le message « Projet importé : « X » » désigne deux morceaux.
- Cause : `freeName` (PM/ProjectCatalog.kt:420) n'est pas appelé par `importZip` (327), `restore` (154) ni par la branche ordinaire de `create` (A/projects/ProjectsViewModel.kt:200-242). Règle : docs/DECISIONS.md:348, « jamais deux noms pareils ».
- Acceptation : dans Mes projets, chaque morceau que l'appli ajoute a un nom à lui.
- Tests rouges : Catalogue#anImportedSongHasANameOfItsOwn, #aSongBackFromTheTrashHasANameOfItsOwn ; MesProjets#theImportedZipMessageNamesASongOfTheListAlone, #theSameDemoOpenedTwiceHasTwoNames, #twoRemixesHaveTwoNames

### C18-parcours-09 (détail) · Partager, « Nomme ton morceau »
- Gestes : je fais un deuxième morceau du même style (« Trap 2 ») et je le partage.
- On voit : l'appli prend « Trap 2 » pour un nom que j'ai choisi et ne m'en demande pas un vrai ; « Trap », elle le demande.
- Cause : A/export/ShareSong.kt:70-73 (seul « Mon projet N » est vu comme numéroté). Plus discutable pour « Remix ».
- Acceptation : au partage, un nom donné par l'appli, numéroté ou non, me propose d'en choisir un vrai.
- Tests rouges : MesProjets#theSecondSongOfAStyleIsAskedForARealNameToo, #aRemixIsAskedForARealName

### C18-parcours-10 (détail) · Mes projets › version d'avant la séance, mode Simple ou Pro
- Gestes : mon morceau est en Pro ; je demande la copie d'avant la séance et je l'ouvre.
- On voit : elle ne s'ouvre pas dans le mode du morceau ; la copie ordinaire, si.
- Cause : A/projects/ProjectsViewModel.kt:369 (`restoreOpening`) n'appelle pas `ProjectModes.copy`, contrairement à `duplicate` (l. 248).
- Acceptation : la copie d'avant la séance s'ouvre dans le même mode que le morceau.
- Test rouge : MesProjets#theCopyFromBeforeTheSessionOpensInTheSongsMode

### C18-parcours-11 (gêne) · Assistant « Fais-moi un morceau », appli tuée par le téléphone
- Gestes : je fais mes choix dans l'assistant, je passe à une autre appli, le téléphone ferme BenStudio, je reviens.
- On voit : l'assistant et mes choix ont disparu, sans un mot.
- Cause : A/library/SoundLibraryViewModel.kt:286 (état gardé en mémoire seulement).
- Acceptation : quand je reviens, l'assistant est ouvert à la même étape avec mes choix.
- Test rouge : Creations#theAssistantIsStillThereAfterAKill

### C18-parcours-12 (détail) · Accueil › « J'apprends » ou « Mes missions » › retour
- Gestes : accueil, je touche une des deux cartes, puis retour.
- On voit : l'éditeur, pas l'accueil d'où je viens.
- Cause : A/ui/AppRoot.kt:1928-1930 et 1949 (`launch.choose()` sans `comeBack`), retour de la fenêtre vers 2052 ; mode déjà connu, l'assistant s'ouvre et `closeWizard` (941) n'appelle jamais `launch.returned()`. Voisin de T17-15 (même oubli pour la voix).
- Acceptation : retour depuis « J'apprends » ou « Mes missions » me rend l'accueil.
- Tests rouges : Creations#backFromLearnGivesTheHomeScreenBack, #backFromMissionsGivesTheHomeScreenBack

### C18-parcours-13 (gêne) · Remix de l'accueil › « Dans un projet existant » › « Où la mettre »
- Gestes : la feuille « Où la mettre » est ouverte, le téléphone ferme l'appli, je reviens.
- On voit : plus de feuille, et la chanson n'est pas dans mon morceau ; rien ne le dit (elle reste dans la liste du Remix).
- Cause : A/ui/AppRoot.kt:1616 (simple `remember`) et A/remix/RemixFromHome.kt:100-108 (attente en mémoire, retirée dès la première lecture).
- Acceptation : quand je reviens, l'appli me demande encore où mettre la chanson.
- Test rouge : Creations#aSongForMyProjectIsStillAskedAfterAKill

### C18-parcours-14 (gêne, rare) · Ouverture, « BenStudio s'est fermé deux fois »
- Gestes : j'ouvre l'appli et je la balaie hors des applis récentes en moins de 3 secondes, deux fois ; je la rouvre.
- On voit : « BenStudio s'est fermé deux fois en ouvrant… » et aucun morceau ouvert, alors que rien n'a planté. (Le bouton Accueil seul ne suffit pas : l'appli reste en vie.)
- Cause : A/rhythm/ProjectOpening.kt:125-215 (`RESCUE_AFTER = 2`) et A/ui/AppRoot.kt:479-482 ; le filet est prévu pour les plantages seulement (docs/DECISIONS.md:696).
- Acceptation : quitter vite l'appli, même deux fois, ne ferme pas mon morceau et n'annonce pas un plantage.
- Test rouge : Creations#leavingTheAppQuicklyTwiceIsNotTakenForACrash

### C18-parcours-15 (gêne, fenêtre courte) · Accueil touché avant que la liste des morceaux soit lue
- Gestes : juste après l'ouverture de l'appli ou un changement de morceau, je touche « Pad Live » ; ou, après Pad Live, « Enregistrer ma voix ».
- On voit : un second « Live » est créé et s'ouvre ; ou le micro s'ouvre par-dessus « Live » au lieu de mon dernier morceau.
- Cause : A/projects/ProjectsViewModel.kt:28-29 (liste vide tant que `loading`) ; A/ui/AppRoot.kt:1883 et 1932-1938 lisent cette liste sans regarder `loading`. Durée de la fenêtre sur un téléphone : non mesurée.
- Acceptation : même touchées tout de suite, ces cartes ouvrent mon « Live » et mon dernier morceau.
- Tests rouges : Creations#padLiveTouchedBeforeTheListIsReadOpensMyLive, #myVoiceAfterPadLiveNeverGoesOverLive

## Déjà connus, non comptés (test rouge offert au lot qui les tient, REP-BARRES)
- T17-86, geste trouvé : demander deux fois la version d'avant la séance donne deux copies au même nom. Catalogue#twoCopiesFromBeforeTheSessionHaveTwoNames
- T17-93 : « Annuler » après avoir jeté le morceau ouvert ne le rouvre pas. Creations#undoingTheThrowAwayOfMyOpenSongOpensItAgain

## Soupçons
1. Rouvrir un morceau et regarder seulement une autre partie remplace la version d'avant la séance (`ProjectSession.kt:227`, `RhythmViewModel.kt:3691-3698`). Test rouge Seances#aSongOnlyLookedAtKeepsItsVersionBeforeTheLastSession, mais c'est conforme à docs/DECISIONS.md:697 : choix de produit, pas un bug sûr.
2. L'import d'un .zip de Remix refuse de remplacer une chanson écrite à moitié. Test rouge Catalogue#anImportedRemixReplacesAHalfWrittenSong, mais la séparation écrit à part et le ménage passe : cas réel non trouvé.
3. « Renommer » accepte un nom déjà pris (`ProjectsViewModel.kt`, `rename`) : voulu ou non, à trancher.
4. Un .zip qui échoue en route laisse un fichier partiel dans le cache des exports.
5. Une chanson en attente pour un projet est perdue sans un mot si elle ne se lit pas (AppRoot.kt:1650, 2017-2020).
6. Renommer le morceau ouvert ignore un enregistrement raté (AppRoot.kt:1179, 2965).
7. Le nom tapé est oublié sans le dire après plus de 15 min dans l'assistant, ou si l'appli y est tuée.
8. Le nom tapé avant « J'apprends » pourrait fuir comme en 06.
9. Appli tuée juste après « Je pars de zéro » : un « Mon projet 1 » vide reste dans la liste, jamais ouvert.

## Regardé et bon
Morceau de l'assistant, prise de mélodie, réglages, mode, chanson de Remix mise dans mon projet : gardés après un arrêt brutal. Copie, corbeille et retour à travers trois arrêts. Copie du morceau ouvert avec sa dernière retouche. Deux touches rapides : un seul morceau. Pad Live puis deux morceaux d'un style : trois noms. Morceau ouvert jeté : l'autre s'ouvre ; dernier jeté : écran vide propre. Tuto tué puis repris. Vider la corbeille demande avant. Création refusée sans aucun morceau ouvert : dite.

## Vu ailleurs
- A/ui/AppRoot.kt:2010, `START_REMIX_NEW` n'est jamais posé : code mort (zone accueil).

## Pas regardé
- Vrai téléphone, vrai son, appel entrant, très gros projet, export vidéo.
- La plus grande partie de `RhythmViewModel.kt`, `ShareSheet.kt` après la ligne 620, `AppRoot.kt` après la ligne 2330.

Lots écrits : `docs/lots/C18-PARCOURS-1.md` (02, 04, 05, 07, 08, 09, 10), puis `docs/lots/C18-PARCOURS-2.md` (01, 03, 06, 11, 12, 13, 14, 15).

Total : 2 graves, 9 gênes, 4 détails, 9 soupçons

# FILE-PRIORITE : la file des réparations, par gravité

Demande de Benjamin (2026-12-06) : « trier tous les bloquants dans des lots qui passent en premier, ensuite intermédiaire et puis c'est tout ». Fait depuis `TRI-BASE.md` (groupes ouverts) moins les défauts déjà traités dans un lot depuis le tri (rapports `docs/lots/*` : tentés ou pas reproduits) et ceux du lot en cours (L31-GUIDE-1).

Règles : une vague ne commence que quand la précédente est vide ; dans une vague, la gravité d'abord (les 6 bloquants forment le premier lot), puis le tuto et le Guide (Benjamin : le tuto est le cœur pour les novices), les bloquants avant les graves ; lots de 6 défauts au plus (une même zone) ; un fichier = un seul lot ouvert. Les fichiers exacts de chaque défaut sont dans `TRI-BASE.md` ; la fiche les reprend.

Compteur : 6 bloquants, 47 graves, 235 gênes, 149 détails (total 437).

Restes déjà connus à remettre dans la vague de leur gravité : TUTOB-31 (KitAndPadSheets/AppRoot), TUTOB-33 reste A (tutos/detroit.json), TUTOB-34 reste (RhythmScreen + pluriels ar/pl), TUTOA-61 (Toast AppRoot), grille ouverte sur le mauvais pad (AppRoot/RhythmViewModel), CMA-50 (« 808 808 »), tutoPlace d'AppRoot (TUTOB-57), pointillés de variation (TutoKind, TUTOB-66). Ils vont en vague 2.

## Vague 1 : bloquants et graves (9 lots)

### P01 · Accueil et projets + Morceau, parties, timeline + Pads live, défis, prises + Piano roll, synthé, enregistrement, MIDI + Rythme (6 bloquants)

Fichiers : A/rhythm/KitAndPadSheets.kt ; app/.../padlive/Challenge.kt ; app/.../padlive/PadLivePages.kt ; app/.../padlive/PadLiveScreen.kt ; app/.../synth/ChordPads.kt ; app/.../tuto/TutoPanel.kt ; app/.../ui/PartHeader.kt ; project-model/.../tuto/TutoChecks.kt ; project-model/src/main/resources/tutos/*.json

- [ ] LP-26 (bloquant) : Quand j'ouvre un défi, j'arrive sur la page des pads qu'il utilise, pleins, avec le rythme dessiné.
- [ ] DIALOG-36 (bloquant) : Quand je choisis la partie C dans le menu de l'en-tête, l'éditeur passe sur C.
- [ ] LP-24 (bloquant) : Quand je touche le bouton jaune après l'exemple, je peux jouer mon essai ; il ne se termine pas avant que j'aie tapé.
- [ ] LP-57 (bloquant) : Quand je tape le tempo sur le pavé en paysage, je vois toutes les touches et la validation.
- [ ] SONS-58 (bloquant) : Quand le tuto me demande l'accord en pointillé, je peux le toucher et il se pose ; « Montre-moi » le montre.
- [ ] TUTOA-30 (bloquant) : Quand l'étape demande de décaler un coup de +10 ms, la feuille du coup propose ce réglage.

### P02 · Tuto + Accueil et projets + Barre du haut, coquille, choix du mode (6 graves)

Fichiers : app/.../export/ShareSheet.kt ; app/.../projects/ProjectsScreen.kt ; app/.../projects/ProjectsViewModel.kt ; app/.../ui/AppSpaces.kt ; app/.../ui/ModeChoice.kt ; app/.../ui/PlayStrip.kt ; app/.../ui/TopBar.kt ; project-model/.../tuto/TutoChecks.kt ; project-model/src/main/resources/i18n/*/tuto_*.json

- [ ] SONS-49 (grave) : Quand le tuto demande un Am7 en mesure 3, les pointillés forment un Am7 et mon Am7 compte.
- [ ] DIALOG-47 (grave) : Quand j'ouvre Mes projets, tous mes projets y sont, y compris celui que l'accueil dit sauvegardé.
- [ ] LP-68 (grave) : Quand j'ouvre Plus, la liste commence en haut et changer de mode demande une confirmation.
- [ ] DIALOG-18 (grave) : Quand l'appli me demande « Simple ou Pro ? », je touche l'une ou l'autre carte du pouce, téléphone tenu d'une main.
- [ ] SEA-26 (grave) : Quand j'enlève la boucle ou que je touche Lecture pour écouter mon morceau, j'entends tout le morceau, pas l'intro en boucle.
- [ ] SEA-61 (grave) : Quand je partage depuis le haut, le fichier a la longueur et le format réglés dans Mix.

### P03 · Bibliothèque, assistant, sons + Export et partage (6 graves)

Fichiers : A/tuto/TutoController.kt ; A/tuto/TutoPanel.kt ; app/.../export/MyExports.kt ; app/.../export/ShareSheet.kt ; app/.../library/LibraryScreen.kt ; app/.../library/SoundShelfBrowser.kt ; app/.../library/WizardScreen.kt

- [ ] TUTOA-21 (grave) : Quand je télécharge le kit du tuto, je vois la progression jusqu'au bout puis le nouveau kit, ou un message si ça échoue.
- [ ] DIALOG-16 (grave) : Quand je touche un son de la bibliothèque, je l'entends tout de suite et la liste ne saute pas.
- [ ] DIALOG-17 (grave) : Quand je pose un son de la liste Fête sur un pad, le pad le joue (pas de « Ce son n'a pas pu être lu »).
- [ ] DIALOG-123 (grave) : Quand je cherche Techno dans l'assistant d'une main, la liste descend et je peux l'ouvrir.
- [ ] DIALOG-125 (grave) : Quand je crée un morceau après le téléchargement des sons du style, il utilise ces sons (pas de « n'ont pas pu être lus »).
- [ ] SEA-65 (grave) : Quand j'ouvre Mes exports après avoir exporté, mes fichiers sont là (ou « aucun fichier » s'il n'y en a pas).

### P04 · Export et partage + Live (clips) + Mixage, effets, automation (6 graves)

Fichiers : app/.../export/ExportCheck.kt ; app/.../export/ShareSheet.kt ; app/.../export/ShareSongUi.kt ; app/.../live/LiveCellMenu.kt ; app/.../live/LiveScreen.kt ; app/.../mixer/AutomationCard.kt ; app/.../mixer/MixerScreen.kt ; project-model/.../Live.kt ; project-model/src/main/resources/i18n/*/tuto_*.json

- [ ] DIALOG-65 (grave) : Quand je partage mon morceau, mon projet garde son nom et le chapitre du tuto ne se dit pas fini à tort.
- [ ] CMA-102 (grave) : Quand je lance un bout de voix depuis le Live, je l'entends.
- [ ] LP-16 (grave) : Quand je lance une case Remix, seule ma case passe à « joue » ; les cases vides restent « vide » et la colonne n'est pas coupée d'office.
- [ ] LP-22 (grave) : Quand je touche « Annuler » sur ma prise du Live, l'appli me demande confirmation avant d'effacer la piste Pads live.
- [ ] CMA-47 (grave) : Dans l'étape des courbes, le tuto parle de parties qui existent et valide quand j'ai dessiné la courbe.
- [ ] SEA-60 (grave) : Quand je viens d'exporter sans rien changer, je vois « Prêt à partager » et Annuler ne défait pas le choix de cible fait avant l'export.

### P05 · Mixage, effets, automation + Morceau, parties, timeline (6 graves)

Fichiers : app/.../mixer/SimpleMix.kt ; app/.../padlive/PlayedTake.kt ; app/.../session/SessionScreen.kt ; app/.../session/SongChords.kt ; app/.../session/TimelineScreen.kt ; app/.../ui/PartHeader.kt ; app/.../ui/PlayStrip.kt

- [ ] CMA-75 (grave) : Un petit glissé sur un curseur du Mix simple le règle d'un pas, sans zone morte ni saut.
- [ ] SEA-01 (grave) : Quand j'ajoute une partie avec un bouton « + », la liste ne saute pas : le bouton suivant reste sous mon doigt et j'ajoute toutes les parties dans l'ordre sans glisser.
- [ ] SEA-05 (grave) : Quand la lecture tourne sur un bloc, « Stop » l'arrête et « Lecture » repart, même après un déplacement de bloc.
- [ ] DIALOG-71 (grave) : Quand j'applique une suite d'accords au morceau, la carte des accords montre la nouvelle suite.
- [ ] LP-60 (grave) : Quand j'ai enregistré une prise de pads, son clip dans Structure montre la forme d'onde et sa case du Live n'est pas vide.
- [ ] DIALOG-34 (grave) : Quand j'ajoute une partie, le morceau garde toutes ses parties d'avant dans le même ordre.

### P06 · Morceau, parties, timeline + Pads live, défis, prises + Piano roll, synthé, enregistrement, MIDI (6 graves)

Fichiers : app/.../acid/AcidScreen.kt ; app/.../padlive/PadLiveController.kt ; app/.../padlive/PadLivePages.kt ; app/.../padlive/PadLiveRoute.kt ; app/.../padlive/PadLiveScreen.kt ; app/.../padlive/PlayedTake.kt ; app/.../rhythm/RhythmViewModel.kt (Acid) ; app/.../ui/AppRoot.kt ; app/.../ui/RenameProjectBar.kt

- [ ] SEA-83 (grave) : Quand je fais Retour avec le clavier ouvert sur le nom, seul le clavier se ferme : je reste dans le projet, la musique et le nom tapé restent.
- [ ] LP-46 (grave) : Quand je change de pack, un bouton Annuler visible me rend mes pads d'avant.
- [ ] LP-28 (grave) : Quand je touche la flèche retour de Pad Live, je reviens à l'accueil d'où je venais, et le retour du téléphone marche ensuite.
- [ ] LP-39 (grave) : Quand je touche Annuler dans Pad Live juste après une prise, l'appli me dit ce qui sera effacé et me demande confirmation.
- [ ] LP-36 (grave) : Quand j'arme l'enregistrement et tape un pad, la prise démarre (ou un mot me dit d'appuyer sur Jouer).
- [ ] SONS-21 (grave) : Quand la tonalité du morceau est F ou A, la 303 part de cette note et « Génère » donne des notes de cette tonalité.

### P07 · Piano roll, synthé, enregistrement, MIDI (6 graves)

Fichiers : app/.../midi/MidiScreen.kt ; app/.../projects/ ; app/.../record/RecordBar.kt ; app/.../synth/PianoRoll.kt ; app/.../synth/SynthScreen.kt ; project-model/.../tuto/TutoChecks.kt

- [ ] LP-62 (grave) : Quand je veux importer un fichier MIDI, je trouve un bouton « Importer un MIDI ».
- [ ] CMA-39 (grave) : Ma mélodie enregistrée joue le son que j'ai choisi pour la mélodie (Marimba), pas un piano.
- [ ] SONS-15 (grave) : Quand je tire le bord droit d'une note, elle s'allonge au lieu de se déplacer.
- [ ] SONS-33 (grave) : Quand je glisse en mode Draw, une note de la longueur du glissé se pose et sonne.
- [ ] SONS-44 (grave) : Quand je colle 5 notes, j'en ai 5 de plus et aucune note n'est effacée sans prévenir.
- [ ] SONS-64 (grave) : Quand je tire une note longue sur la cible pointillée, la note s'allonge au lieu de faire défiler, et une note courte ne suffit pas.

### P08 · Piano roll, synthé, enregistrement, MIDI + Pistes audio, fiche piste, aides + Remix, découpe, stems (6 graves)

Fichiers : A/guide/GuideNav.kt ; A/guide/TrackSheet.kt ; app/.../audiotracks/AudioTracksScreen.kt ; app/.../record/RecordBar.kt ; app/.../remix/CutScreen.kt ; app/.../remix/StemBoardModel.kt ; app/.../synth/PianoRoll.kt ; app/.../synth/ScaleKeys.kt ; app/.../synth/SynthScreen.kt ; app/.../synth/TakeLoop.kt ; app/.../synth/TrackAdd.kt ; project-model/src/main/resources/i18n/*/tuto_*.json

- [ ] SONS-38 (grave) : Quand je veux une tonalité (ex. la mineur, A dorien), je trouve où la régler, la gamme est surlignée et les accords la suivent ; le tuto me dit où c'est.
- [ ] SONS-48 (grave) : Quand j'enregistre ma mélodie et que je joue des touches, mes notes sont gardées ; le bouton ne bouge pas sous mon doigt et le clavier reste visible avec le bouton d'enregistrement.
- [ ] DIALOG-101 (grave) : Quand j'ajoute une piste mélodie « dans la tonalité du morceau », ma gamme ne change pas.
- [ ] TUTOA-47 (grave) : Quand le guide me fait changer le son de la mélodie, il ouvre la feuille de la piste Mélodie et mon choix va sur elle.
- [ ] DIALOG-131 (grave) : Quand j'enregistre ma mélodie, aucune demande de notifications ne coupe la prise et la piste garde le son choisi.
- [ ] CMA-04 (grave) : Quand je tire la fin du bout, seule la fin bouge et « Écouter le bout » annonce la nouvelle durée.

### P09 · Remix, découpe, stems + Rythme (5 graves)

Fichiers : A/rhythm/RhythmScreen.kt ; app/.../remix/CutScreen.kt ; app/.../remix/RemixScreen.kt ; app/.../remix/SongImportSheet.kt ; app/.../remix/StemBoardRouter.kt ; app/.../rhythm/RhythmScreen.kt ; project-model/.../History.kt

- [ ] CMA-13 (grave) : Quand j'annule sur Découper, seul mon dernier réglage du bout est annulé, pas l'import de la chanson.
- [ ] CMA-08 (grave) : Quand je reviens du Remix après avoir posé 2 bouts dans la chanson, je ne lis pas « Ta chanson est vide ».
- [ ] DIALOG-73 (grave) : Quand je touche « Annuler » dans l'import d'une chanson, rien n'est ajouté et je reste là où j'étais.
- [ ] TUTOA-53 (grave) : Quand je touche une case de la 2e rangée, la grille ne saute pas et j'allume bien cette case.
- [ ] DIALOG-58 (grave) : Quand je pose un Roll ×4 sur un coup de charley existant, il est accepté.

## Vague 2 : gênes (intermédiaire) (39 lots)

### P10 · Guide (6 gênes)

Fichiers : A/guide/GuideChecks.kt ; A/guide/GuidePanel.kt ; A/tuto/TutoController.kt ; app/.../guide/GuidePanel.kt ; app/.../mixer/MixerScreen.kt ; app/.../session/SessionScreen.kt ; app/.../ui/AppRoot.kt

- [ ] TUTOA-44 (gêne) : Quand le guide me demande d'arranger les parties, il me montre comment au lieu de me dire de passer.
- [ ] TUTOA-45 (gêne) : Quand le guide me donne une gamme, elle va avec les accords et les touches affichés.
- [ ] TUTOB-37 (gêne) : Quand je quitte le tuto, je ne vois pas un deuxième guide s'ouvrir.
- [ ] CMA-58 (gêne) : Quand je touche « Aller au Build-up », l'en-tête montre le Build-up.
- [ ] SEA-22 (gêne) : Quand le Guide est ouvert sur Mon morceau ou Structure, la liste des parties et ses boutons restent visibles et touchables.
- [ ] SEA-39 (gêne) : Quand le Guide ou la carte du tuto est ouvert sur Mix, les curseurs et le bouton « Annuler » de la fabrication restent visibles.

### P11 · Tuto + Accueil et projets (6 gênes)

Fichiers : A/tuto/TutoController.kt ; A/tuto/TutoPanel.kt ; M/tuto/TutoCourse.kt ; M/tuto/TutoKit.kt ; app/.../onboarding/LaunchChoice.kt ; app/.../onboarding/Welcome.kt ; app/.../remix/RemixFromHome.kt ; app/.../rhythm/RhythmScreen.kt ; app/.../tuto/TutoPanel.kt

- [ ] TUTOA-11 (gêne) : Quand un chapitre me dit « Bravo », je le vois coché dans la liste des chapitres, ou on me dit quelle écoute manque.
- [ ] TUTOB-32 (gêne) : Quand je choisis un style à 132 BPM, je vois mon projet à 132.
- [ ] TUTOB-31 (gêne) : Quand le tuto me propose un kit, je vois le même nom de kit sur le bouton Kit.
- [ ] SONS-83 (gêne) : Quand le tuto me dit combien de cases il reste, je lis ce texte sans qu'un bandeau le cache.
- [ ] SEA-18 (gêne) : Quand une séparation Remix tourne, je vois sa progression sur l'accueil et sur Mon morceau, et je la retrouve en un toucher.
- [ ] SEA-28 (gêne) : Quand j'ai déjà un projet, « Écouter une démo » reste visible sur l'accueil.

### P12 · Accueil et projets (6 gênes)

Fichiers : app/.../onboarding/LaunchChoice.kt ; app/.../onboarding/Welcome.kt ; app/.../projects/CurrentProject.kt ; app/.../projects/NewProjectPage.kt ; app/.../tuto/TutoResume.kt

- [ ] SEA-75 (gêne) : Quand j'ouvre l'accueil, la carte « Continuer » montre le nom de mon projet, sa phrase d'aide entière, et rien n'est caché sous la barre du bas.
- [ ] SEA-76 (gêne) : Quand j'ai un tuto en cours, l'accueil me propose « Reprendre le tuto : chapitre N ».
- [ ] SEA-77 (gêne) : Quand je touche « un style en une touche », le morceau se crée et joue sans quatre écrans de choix.
- [ ] SEA-78 (gêne) : Quand je cherche un jeu sur l'accueil, je vois une carte Défis avec son icône.
- [ ] SEA-80 (gêne) : Quand je touche Continuer, je reviens sur la piste et la vue où j'étais.
- [ ] DIALOG-109 (gêne) : Quand je choisis « enregistrer ma voix » à l'accueil, je peux enregistrer un couplet entier sans construire la structure avant.

### P13 · Accueil et projets (6 gênes)

Fichiers : app/.../onboarding/LaunchChoice.kt ; app/.../projects/NewProjectPage.kt ; app/.../projects/ProjectsScreen.kt ; app/.../ui/ModeChoice.kt ; app/.../ui/NameField.kt

- [ ] DIALOG-30 (gêne) : Quand je choisis Pro pour un nouveau morceau abandonné, la carte « Continuer » de mon ancien projet garde son mode.
- [ ] DIALOG-31 (gêne) : Quand j'écoute une démo puis quitte la liste, la démo s'arrête.
- [ ] DIALOG-32 (gêne) : Quand je crée un deuxième morceau, l'appli ne me redemande pas « Simple ou Pro ? ».
- [ ] DIALOG-33 (gêne) : Quand je touche une démo dans « Nouveau morceau », elle s'ouvre (pas seulement l'écoute).
- [ ] DIALOG-42 (gêne) : Quand je supprime un projet depuis mon projet, je reviens à un écran logique (Mes projets), pas à l'accueil.
- [ ] DIALOG-43 (gêne) : Quand j'ouvre « Renommer » depuis Mes projets, je peux taper le nom tout de suite.

### P14 · Accueil et projets + Barre du haut, coquille, choix du mode (6 gênes)

Fichiers : app/.../guide/GuidePanel.kt ; app/.../projects/ProjectsScreen.kt ; app/.../session/SessionScreen.kt ; app/.../ui/AppRoot.kt ; project-model/.../model/StarterWizard.kt

- [ ] DIALOG-46 (gêne) : Quand j'ouvre Mes projets depuis le studio puis touche ←, je reviens dans mon morceau et la musique ne s'arrête pas sans le dire.
- [ ] CMA-80 (gêne) : Quand je fais Retour depuis Réglages, je reviens sur l'écran d'où je venais.
- [ ] DIALOG-80 (gêne) : Quand j'ai choisi une ambiance joyeuse, la gamme annoncée et le clavier vont avec.
- [ ] SEA-03 (gêne) : Quand je crée une partie en copiant B, le message dit « copie de la partie B ».
- [ ] SEA-04 (gêne) : Quand un bandeau de confirmation apparaît, il ne cache pas les blocs ni le bas du contenu et disparaît seul ou au changement d'onglet.
- [ ] SEA-19 (gêne) : Quand je regarde mes pistes, leurs noms sont ceux de ma chanson, l'octave affichée correspond aux touches et le pourcentage du Guide ne bouge pas tout seul.

### P15 · Barre du haut, coquille, choix du mode (6 gênes)

Fichiers : app/.../guide/ ; app/.../ui/AppRoot.kt ; app/.../ui/AppSpaces.kt ; app/.../ui/TopBar.kt

- [ ] SEA-38 (gêne) : Quand je choisis un nouveau son pour la mélodie, je l'entends tout de suite.
- [ ] SEA-40 (gêne) : Quand je veux écouter la batterie seule en boucle, le bouton est à portée du pouce et répond.
- [ ] SEA-87 (gêne) : Quand je vois « G 30 », « D 45 », « FX » sur les pads, une aide me dit ce que ça veut dire.
- [ ] DIALOG-69 (gêne) : Quand j'ouvre les réglages d'une piste en Simple, j'y trouve « Renommer ».
- [ ] LP-61 (gêne) : Quand j'ouvre Plus ou Mes projets, je trouve « Mes exports » tout de suite.
- [ ] LP-77 (gêne) : Quand j'ouvre le guide de ma chanson depuis Plus, je vois le texte du guide.

### P16 · Barre du haut, coquille, choix du mode (6 gênes)

Fichiers : app/.../guide/ ; app/.../library/WizardScreen.kt ; app/.../ui/AppSpaces.kt ; app/.../ui/ModeChoice.kt ; app/.../ui/PartHeader.kt ; app/.../ui/PlayStrip.kt ; app/.../ui/ThumbBar.kt

- [ ] DIALOG-19 (gêne) : Quand j'utilise TalkBack au début, j'entends « Retour », « Fermer », « Écouter ce style » et le nom de la poignée du panneau.
- [ ] DIALOG-24 (gêne) : Quand je passe de Simple à Pro, chaque piste garde le même nom.
- [ ] DIALOG-25 (gêne) : Quand je passe d'un mode à l'autre, la progression du même projet affiche le même pourcentage.
- [ ] DIALOG-41 (gêne) : Quand je touche « Jouer à partir d'ici » pendant la lecture, la lecture saute à cette partie (ou l'écran dit qu'elle attend la fin de la partie).
- [ ] SEA-24 (gêne) : Quand le morceau arrive à la fin, la lecture s'arrête ou reprend au début, le compteur ne dépasse jamais la dernière mesure.
- [ ] SEA-31 (gêne) : Quand j'ouvre le choix de partie ou de position, chaque partie a un repère visuel (lettre, couleur) et la liste se comprend sans tout lire.

### P17 · Barre du haut, coquille, choix du mode (6 gênes)

Fichiers : app/.../session/PartSheet.kt ; app/.../synth/SynthScreen.kt ; app/.../ui/PlayStrip.kt ; app/.../ui/ThumbBar.kt ; app/.../ui/TopBar.kt

- [ ] SEA-32 (gêne) : Quand je touche « écouter juste avant le premier grand moment », la lecture part juste avant ce moment, pas de l'intro.
- [ ] DIALOG-98 (gêne) : Quand j'ouvre le menu « Plus » d'une main, j'atteins « Remix » du pouce.
- [ ] CMA-43 (gêne) : Quand j'annule, l'écran ne bouge pas et la grille reste où elle était.
- [ ] CMA-45 (gêne) : Quand j'annule en Mode simple, un petit message me dit ce qui a été annulé.
- [ ] DIALOG-100 (gêne) : Quand je touche « Aide » dans le menu ⋮ pendant le tuto, une aide s'ouvre.
- [ ] DIALOG-59 (gêne) : Quand j'ouvre le menu d'une partie (« A ▾ »), je peux la renommer de là, ou « Montre-moi » me mène à l'endroit.

### P18 · Barre du haut, coquille, choix du mode + Bibliothèque, assistant, sons (6 gênes)

Fichiers : app/.../library/LibraryScreen.kt ; app/.../library/SoundShelfBrowser.kt ; app/.../record/RecordChoice.kt ; app/.../tuto/ ; app/.../ui/PlayStrip.kt ; app/.../ui/TopBar.kt

- [ ] DIALOG-61 (gêne) : Quand une étape du tuto demande le Drop, l'écran est sur le Drop.
- [ ] SEA-25 (gêne) : Quand le morceau joue, le compteur du haut avance avec la lecture.
- [ ] SEA-42 (gêne) : Quand je veux ouvrir Mes projets depuis un morceau, un bouton à portée du pouce m'y emmène.
- [ ] SONS-73 (gêne) : Quand je touche REC, les choix (micro, clavier, pads) sont toujours dans le même ordre.
- [ ] DIALOG-15 (gêne) : Quand je glisse sur les onglets de familles de sons, la liste défile sans changer d'onglet.
- [ ] DIALOG-14 (gêne) : Quand j'ouvre un dossier de sons en grande police ou sur tablette, chaque nom de son se lit sans être coupé au milieu d'un mot.

### P19 · Bibliothèque, assistant, sons (6 gênes)

Fichiers : app/.../library/WizardScreen.kt ; project-model/.../model/StarterWizard.kt ; project-model/src/main/resources/i18n/ar/*.json

- [ ] DIALOG-113 (gêne) : Quand je vois les 16 cases de rythme dans l'assistant, je peux les toucher, ou un texte dit que c'est un aperçu.
- [ ] DIALOG-114 (gêne) : Quand je touche Retour à l'étape 5 de l'assistant, je reviens à l'étape 4.
- [ ] DIALOG-118 (gêne) : Quand je choisis la forme « Court », le morceau créé a exactement les parties annoncées, nommées dans ma langue.
- [ ] DIALOG-120 (gêne) : Quand les sons du style se téléchargent, je vois l'avancement ou une erreur, avec un bouton Annuler.
- [ ] DIALOG-126 (gêne) : Quand l'assistant crée le morceau, les pistes et parties portent les noms qu'il annonçait (« Nappe / Accords », une seule ligne « Refrain »).
- [ ] LP-07 (gêne) : Quand j'utilise l'assistant en arabe, tout est en arabe et un même son porte un seul nom.

### P20 · Bibliothèque, assistant, sons (6 gênes)

Fichiers : app/.../library/SoundShelfBrowser.kt ; app/.../library/WizardScreen.kt ; app/.../sounds/SoundBrowser.kt ; app/.../synth/TrackBar.kt ; project-model/.../StarterWizard.kt ; project-model/src/main/resources/i18n/*/

- [ ] LP-78 (gêne) : Quand l'assistant annonce un kit 909 et des effets, je les retrouve dans mon morceau.
- [ ] DIALOG-78 (gêne) : Quand je cherche « keman » dans les sons du synthé, je trouve les cordes.
- [ ] DIALOG-81 (gêne) : Quand je choisis un son en mode Simple, les noms sont en mots de tous les jours, sans jargon.
- [ ] DIALOG-82 (gêne) : Quand je garde un son sous un nouveau nom, la puce de la piste montre ce nom-là.
- [ ] DIALOG-83 (gêne) : Quand je touche un son gardé, mes réglages non sauvés ne sont pas écrasés sans me demander.
- [ ] DIALOG-84 (gêne) : Quand l'appli dit « touche ☆ sur un son », je vois une ☆ sur chaque tuile.

### P21 · Bibliothèque, assistant, sons + Export et partage (6 gênes)

Fichiers : app/.../export/ExportCheck.kt ; app/.../export/ExportOptions.kt ; app/.../library/LibraryScreen.kt ; app/.../sounds/SoundBrowser.kt ; project-model/.../SoundLibrary.kt ; project-model/.../model/PackCatalog.kt ; project-model/src/main/resources/i18n/*/model.json

- [ ] DIALOG-90 (gêne) : Quand le nom de son que je tape est déjà pris, l'appli propose de remplacer et garde mon nom tapé.
- [ ] CMA-99 (gêne) : Les pads gardent le même nom en Mode simple et en Pro.
- [ ] DIALOG-12 (gêne) : Quand je cherche un son avec le mot courant de ma langue (ex. « alkış » en turc), je trouve le son (ici le clap).
- [ ] DIALOG-13 (gêne) : Quand je tape un mot sans ses lettres spéciales (ex. « cirpma » pour « çırpma »), la recherche trouve quand même le son.
- [ ] CMA-91 (gêne) : La liste des pistes muettes cite toutes celles que j'ai coupées.
- [ ] CMA-65 (gêne) : Quand j'exporte tout le morceau, mon fondu « Aucun » est gardé.

### P22 · Export et partage (6 gênes)

Fichiers : app/.../export/ExportService.kt ; app/.../export/MyExports.kt ; app/.../export/ShareSheet.kt ; app/.../mixer/MixerScreen.kt

- [ ] SEA-54 (gêne) : Quand j'exporte une boucle d'une mesure, elle est prête en quelques secondes.
- [ ] DIALOG-26 (gêne) : Quand je renvoie un fichier depuis « Mes exports », la feuille de partage et l'envoi portent le nom du fichier, pas « · 1 » ou « · 2 ».
- [ ] SEA-57 (gêne) : Quand j'ouvre Mes exports, je vois quelle version est à jour et laquelle date d'avant un changement.
- [ ] SEA-58 (gêne) : Quand je regarde Mes exports, chaque fichier affiche sa vraie taille.
- [ ] DIALOG-66 (gêne) : Quand j'ouvre Partager pendant qu'un export tourne, l'appli me dit qu'il est en cours et ne lance pas un second export.
- [ ] SEA-14 (gêne) : Quand j'ouvre l'onglet Envoyer, il s'ouvre en haut avec son titre visible.

### P23 · Export et partage (6 gênes)

Fichiers : app/.../export/ExportOptions.kt ; app/.../export/ShareSheet.kt ; app/.../export/video/VideoSheet.kt ; app/.../ui/RenameProjectBar.kt

- [ ] SEA-16 (gêne) : Quand j'ouvre Envoyer (Simple ou Pro, grande police), « Autres fichiers », son « ? » et « Envoyer le projet » se lisent en entier, sans être recouverts par les pastilles M4A/WAV.
- [ ] SEA-63 (gêne) : Quand je renomme mon morceau depuis Envoyer, le champ et OK sont à portée du pouce et Retour ne perd pas le nom tapé sans prévenir.
- [ ] SEA-64 (gêne) : Quand je touche n'importe où sur le bouton Écouter de l'onglet Envoyer, le morceau joue.
- [ ] SEA-66 (gêne) : Quand je passe de Simple à Pro, le format choisi (M4A) reste le même.
- [ ] SEA-70 (gêne) : Quand je suis en Simple sur Envoyer, je peux faire défiler jusqu'à « Mes exports ».
- [ ] DIALOG-104 (gêne) : Quand je crée la vidéo, je vois un pourcentage et une phrase complète jusqu'à la fin.

### P24 · Live (clips) + Mixage, effets, automation (6 gênes)

Fichiers : app/.../export/ExportReport.kt ; app/.../export/ShareSheet.kt ; app/.../live/LiveScreen.kt ; app/.../mixer/AutomationCard.kt ; app/.../mixer/MixerScreen.kt ; app/.../padlive/PadLiveScreen.kt ; app/.../record/RecordBar.kt ; engine/src/main/cpp/core/ClipLauncher.cpp

- [ ] CMA-103 (gêne) : Quand je lance REC, la grille ne bouge pas et le pad sous mon doigt se lance.
- [ ] LP-53 (gêne) : Quand une boucle joue déjà et que je touche un autre pad boucle, il attend la mesure suivante avec un anneau pâle.
- [ ] SEA-67 (gêne) : Quand je choisis une cible de volume (Club, Streaming…), le texte et le niveau affichés correspondent à cette cible, en Simple comme en Pro.
- [ ] CMA-49 (gêne) : Quand je glisse vers le haut sur la courbe, la page défile sans changer la courbe.
- [ ] CMA-54 (gêne) : Pendant la lecture, « Montrer le réglage » montre le Cutoff qui suit la courbe.
- [ ] CMA-62 (gêne) : La courbe de la partie Break montre ses 8 mesures.

### P25 · Mixage, effets, automation (6 gênes)

Fichiers : app/.../mixer/AutomationCard.kt ; app/.../mixer/EffectsPanel.kt ; app/.../mixer/MasterLoudness.kt ; app/.../mixer/MixerScreen.kt ; app/.../tuto/TutoPanel.kt ; project-model/src/main/resources/i18n/*/tuto_*.json

- [ ] DIALOG-02 (gêne) : Quand je choisis une courbe à automatiser, la piste et le réglage portent les mêmes noms que dans le tuto (ex. « Acid 303 » › « Cutoff »).
- [ ] CMA-60 (gêne) : Avec un compresseur fort et la musique en lecture, la réduction de gain bouge.
- [ ] CMA-71 (gêne) : Le tuto me fait régler le volume cible là où il se trouve, et le chapitre se coche quand je l'ai réglé.
- [ ] CMA-52 (gêne) : Pendant le tuto, « Automatiser » et les puces de volume cible (Club) restent au-dessus du panneau et répondent.
- [ ] SEA-53 (gêne) : Quand j'ouvre l'onglet Mix en Pro, la page s'ouvre en haut sur les tranches de volume.
- [ ] SEA-56 (gêne) : Quand j'exporte en MIDI, la confirmation apparaît tout de suite là où je regarde.

### P26 · Mixage, effets, automation (6 gênes)

Fichiers : app/.../mixer/Console.kt ; app/.../mixer/EffectsBox.kt ; app/.../mixer/MixerScreen.kt ; app/.../mixer/QuickFx.kt ; app/.../mixer/SimpleMix.kt ; app/.../session/SessionScreen.kt

- [ ] SEA-86 (gêne) : Quand je cherche l'export MIDI dans Mix › Exporter, je le vois sans deviner « Avancé » ni faire défiler.
- [ ] DIALOG-05 (gêne) : Quand je garde le doigt sur une ambiance, morceau arrêté, j'entends l'ambiance pendant l'appui.
- [ ] DIALOG-06 (gêne) : Quand j'ouvre les effets depuis Pad Live, le titre nomme Pad Live (ou sa piste), pas « Remix ».
- [ ] CMA-38 (gêne) : Dans le Mix du Mode simple, je vois toutes mes pistes, Acid 303 comprise.
- [ ] SONS-17 (gêne) : Quand la police est grande (130 à 200 %), je lis les noms des pistes du Mix sans coupure au milieu d'un mot.
- [ ] SONS-54 (gêne) : Quand le morceau a une piste Acid 303 et une piste Voix, je les retrouve sous ces noms dans Mon morceau et dans le Mix.

### P27 · Mixage, effets, automation + Morceau, parties, timeline (6 gênes)

Fichiers : A/session/SessionScreen.kt ; M/tuto/TutoCourse.kt ; app/.../mixer/WhatPlays.kt ; app/.../session/PartSheet.kt ; app/.../ui/TopBar.kt

- [ ] DIALOG-111 (gêne) : Quand j'ouvre « Ce qui joue », une piste muette ou une courbe d'une autre partie est signalée comme ne jouant pas ici.
- [ ] SEA-47 (gêne) : Quand j'annule deux fois de suite, mon deuxième appui annule encore : « Rétablir » ne prend pas la place d'« Annuler ».
- [ ] TUTOB-54 (gêne) : Quand je fais une copie de Drop, la nouvelle partie est bien une copie de Drop.
- [ ] DIALOG-37 (gêne) : Quand je change la longueur d'une partie, le champ fait la même chose pour chaque partie et rien n'apparaît sans explication.
- [ ] DIALOG-38 (gêne) : Quand je duplique une partie, un message parle de cette copie (et dit si elle est liée), sans toast périmé qui cache le bouton.
- [ ] DIALOG-39 (gêne) : Quand je touche « Éditer toutes les parties », un éditeur s'ouvre sur les parties ensemble.

### P28 · Morceau, parties, timeline (6 gênes)

Fichiers : app/.../mixer/WhatPlays.kt ; app/.../session/PartSheet.kt ; app/.../session/SessionScreen.kt ; ui-components/.../Adaptive.kt

- [ ] DIALOG-40 (gêne) : Quand je renomme une partie en italien, le champ montre son nom actuel dans ma langue (« Ritornello »), pas « Refrain ».
- [ ] SEA-08 (gêne) : Quand je choisis une portée dans la feuille d'une partie, la feuille reste ouverte pour que je choisisse l'action ou la longueur.
- [ ] CMA-84 (gêne) : En paysage, l'écran du projet utilise toute la place et « Enregistrer » est visible.
- [ ] DIALOG-140 (gêne) : Quand je lis l'aide « Morceau » en Simple, elle décrit ce que je vois (et « Ce qui joue » montre qui joue où).
- [ ] DIALOG-62 (gêne) : Quand je renomme une partie qui revient plusieurs fois, l'appli me prévient que toutes ses occurrences changent (ou ne renomme que celle-ci).
- [ ] SEA-02 (gêne) : Quand j'ajoute ma première partie dans « Parties », je reste sur « Parties » pour enchaîner la suivante.

### P29 · Morceau, parties, timeline (6 gênes)

Fichiers : app/.../export/ShareSheet.kt ; app/.../session/SessionScreen.kt

- [ ] SEA-07 (gêne) : Quand je regarde la liste des parties (grande police ou tablette), chaque nom de partie tient sur une ligne lisible.
- [ ] SEA-10 (gêne) : Quand j'ouvre la structure, je vois intro, couplet et refrain d'un coup d'œil sans six écrans de défilement.
- [ ] SEA-11 (gêne) : Quand « une fois de plus » est grisé, une phrase me dit pourquoi.
- [ ] SEA-12 (gêne) : Quand je compte les parties, le même nombre s'affiche sur tous les écrans.
- [ ] SEA-13 (gêne) : Quand j'ajoute la partie Montée (Build-up), elle entre avec la longueur que dit la consigne, pas 1 mesure.
- [ ] SEA-15 (gêne) : Quand je touche le « + » à côté d'une partie, je comprends qu'il ajoute une répétition (ou il ajoute une partie).

### P30 · Morceau, parties, timeline (6 gênes)

Fichiers : app/.../export/ShareSheet.kt ; app/.../session/PartSheet.kt ; app/.../session/SessionScreen.kt

- [ ] SEA-17 (gêne) : Quand je touche la flèche d'une carte, elle s'ouvre et sa flèche montre l'état ouvert.
- [ ] SEA-20 (gêne) : Quand une partie est jouée une fois, la liste et sa fiche disent le même nombre de lectures.
- [ ] SEA-23 (gêne) : Quand le morceau joue, l'étiquette « en lecture » suit la partie qui joue vraiment.
- [ ] SEA-33 (gêne) : Quand je fais un appui long sur une partie à ajouter, les options s'ouvrent au lieu d'ajouter la partie.
- [ ] SEA-34 (gêne) : Quand je veux allonger la dernière partie (Fin), son bouton est visible et répond sans faire défiler.
- [ ] SEA-68 (gêne) : Quand j'ai des pistes et que la musique joue, l'appli ne me dit pas « Ton morceau est vide » sans expliquer qu'il faut ajouter des parties.

### P31 · Morceau, parties, timeline (6 gênes)

Fichiers : app/.../session/PartSheet.kt ; app/.../session/SessionScreen.kt ; app/.../session/TimelineScreen.kt ; app/.../ui/AppRoot.kt ; app/.../ui/PartHeader.kt ; app/.../ui/TempoSheet.kt

- [ ] SEA-85 (gêne) : Quand je regarde la liste des parties, elles sont dans l'ordre avec des lettres claires, sans doublons de nom ni « mélange » incompris.
- [ ] SEA-50 (gêne) : Quand je fais un appui long sur une partie de la Timeline, j'ai la même fiche que dans Parties, avec Renommer, et « Insérer après » grisé dit pourquoi.
- [ ] SEA-51 (gêne) : Quand je touche « Voir tout le morceau », tout le morceau tient à l'écran jusqu'à la dernière mesure et les noms de parties se lisent.
- [ ] SEA-52 (gêne) : Quand le téléphone est déplié, la Timeline prend la place gagnée : plus de morceau ou des pistes plus hautes, sans transport en double ni bande vide.
- [ ] DIALOG-35 (gêne) : Quand j'ajoute une nouvelle partie vide, elle a un nom lisible, elle est vraiment vide, la boucle ne s'allume pas et l'éditeur passe dessus.
- [ ] DIALOG-92 (gêne) : Quand je tape 112 sur le pavé du tempo, la feuille ne bouge pas entre deux chiffres.

### P32 · Morceau, parties, timeline + Pads live, défis, prises (6 gênes)

Fichiers : app/.../padlive/ ; app/.../padlive/Challenge.kt ; app/.../padlive/PadLivePages.kt ; app/.../tuto/TutoPanel.kt ; app/.../ui/TempoSheet.kt

- [ ] DIALOG-93 (gêne) : Quand je glisse sur la feuille Tempo, elle défile sans taper de chiffre.
- [ ] DIALOG-94 (gêne) : Quand le tuto est ouvert, je peux lire les textes de la feuille Tempo.
- [ ] DIALOG-137 (gêne) : Quand j'ouvre l'aide « Pages et packs », elle parle des boutons que je vois.
- [ ] LP-03 (gêne) : Quand le pack ajoute les pads qui manquaient au défi, le défi démarre sans que je doive le fermer et le rouvrir.
- [ ] LP-35 (gêne) : Quand je rate un défi, je vois quel pad ou quel moment était faux.
- [ ] LP-41 (gêne) : Quand c'est mon tour dans un défi, le pad à taper s'allume ou un repère avance au rythme.

### P33 · Pads live, défis, prises (6 gênes)

Fichiers : app/.../padlive/Challenge.kt ; app/.../padlive/HeldFx.kt ; app/.../padlive/PadLiveA11y.kt ; app/.../padlive/PadLivePages.kt ; app/.../padlive/PadLiveRoute.kt ; app/.../padlive/PadLiveScreen.kt ; app/.../ui/AppRoot.kt ; project-model/src/main/resources/i18n/*/padlive.json

- [ ] LP-59 (gêne) : Quand le défi est ouvert, je vois encore les effets et « Enregistrer ce que je joue », et le titre du défi est entier.
- [ ] LP-32 (gêne) : Quand je touche le filtre grave ↔ aigu, je vois à l'écran que l'effet agit, et son nom est entier.
- [ ] LP-04 (gêne) : Quand je choisis le pack Trap, tous ses pads sont remplis et nommés dans ma langue.
- [ ] LP-47 (gêne) : Quand je regarde à côté de A B C D, le bouton des packs porte un nom ou une icône.
- [ ] LP-33 (gêne) : Quand je reviens vers Pad Live, je retrouve Pad Live, pas le studio.
- [ ] LP-02 (gêne) : Quand je change un son de pad dans sa fiche, le pad porte le nouveau son et l'historique note le changement.

### P34 · Pads live, défis, prises (6 gênes)

Fichiers : app/.../library/SoundShelfBrowser.kt ; app/.../padlive/Challenge.kt ; app/.../padlive/PadLiveController.kt ; app/.../padlive/PadLiveRoute.kt ; app/.../padlive/PadLiveScreen.kt ; app/.../padlive/PlayedTakeSheet.kt

- [ ] LP-05 (gêne) : Quand le bandeau de ma prise apparaît ou disparaît, la grille de pads ne bouge pas et garde sa taille.
- [ ] LP-09 (gêne) : Quand je touche « Fin » de l'enregistrement du set, la lecture s'arrête aussi.
- [ ] LP-12 (gêne) : Quand j'ouvre Pad Live, aucun pad ne joue tout seul.
- [ ] LP-14 (gêne) : Quand je tiens le téléphone d'une main, j'atteins les pads et le tempo sans zone vide au milieu.
- [ ] LP-29 (gêne) : Quand je touche un pad vide « + », on me propose des sons à écouter, pas une longue liste de texte.
- [ ] LP-38 (gêne) : Quand je veux ralentir pour un défi, je vois le tempo dans le cadre du défi et je peux le baisser vite.

### P35 · Pads live, défis, prises (6 gênes)

Fichiers : app/.../padlive/PadLiveScreen.kt ; app/.../padlive/PadModes.kt ; app/.../padlive/PartyMode.kt

- [ ] LP-48 (gêne) : Quand je touche Jouer en haut de Pad Live, je comprends ce qui va jouer (pads seuls ou musique du projet).
- [ ] LP-52 (gêne) : Quand je joue en paysage, « Tout couper » est visible, entier et à portée de pouce sans ouvrir « Plus ».
- [ ] LP-58 (gêne) : Quand je regarde les pads (texte agrandi ou défi ouvert), je lis le nom de chaque pad en entier.
- [ ] LP-51 (gêne) : Quand je touche le haut d'un pad, il joue son son comme le reste du pad.
- [ ] LP-42 (gêne) : Quand je suis en mode grands pads, je peux tout couper et garder les effets.
- [ ] LP-43 (gêne) : Quand des boucles jouent en mode Fête, le bouton montre Stop et ne rajoute pas la musique du projet.

### P36 · Pads live, défis, prises + Piano roll, synthé, enregistrement, MIDI (6 gênes)

Fichiers : A/synth/PianoRoll.kt ; M/tuto/TutoChecks.kt ; app/.../acid/AcidScreen.kt ; app/.../midi/ControllerLegend.kt ; app/.../midi/KnobPages.kt ; app/.../midi/MidiScreen.kt ; app/.../midi/MidiViewModel.kt ; app/.../padlive/PadLiveScreen.kt ; app/.../padlive/PerfShare.kt ; project-model/.../NoteNames.kt ; project-model/src/main/resources/i18n/*/tuto_*.json

- [ ] LP-54 (gêne) : Quand j'écoute ma prise gardée, son bandeau reste visible ou l'écran dit où la retrouver.
- [ ] TUTOB-47 (gêne) : Quand le tuto me dit de toucher une note, je vois le cadre jaune sur cette note.
- [ ] CMA-27 (gêne) : Quand je touche une case de la 303, sa note change.
- [ ] SONS-01 (gêne) : Quand le tuto me demande un B♭ (ou Si♭), je vois exactement ce nom sur la touche du clavier de la 303.
- [ ] LP-63 (gêne) : Quand je change le réglage du bouton 1, le tableau de la page MIDI montre le nouveau réglage.
- [ ] LP-64 (gêne) : Quand mon appareil ne gère pas le MIDI, la page le dit clairement une seule fois et les réglages MIDI sont grisés.

### P37 · Piano roll, synthé, enregistrement, MIDI (6 gênes)

Fichiers : app/.../audiotracks/AudioTracksScreen.kt ; app/.../record/RecordBar.kt ; app/.../synth/ChordPads.kt ; app/.../synth/FloatingKeyboard.kt ; app/.../synth/PianoRoll.kt ; app/.../tuto/TutoPanel.kt ; project-model/src/main/resources/i18n/*/tuto_*.json

- [ ] SONS-56 (gêne) : Pendant une prise, je peux annuler ce que je viens de jouer.
- [ ] SONS-77 (gêne) : Quand j'annule une prise micro, aucune piste vide ne reste.
- [ ] SONS-29 (gêne) : Quand le tuto montre l'accord pointillé de la mesure 2, il est au même temps qu'en mesure 1 et mon toucher ne pose pas d'accord parasite.
- [ ] SONS-28 (gêne) : Quand je lis l'étiquette d'octave, elle correspond aux touches affichées.
- [ ] CMA-31 (gêne) : Quand je touche une note en pointillé au bord de la grille, c'est elle qui se pose, pas une fausse note à côté.
- [ ] SONS-14 (gêne) : Quand je fais glisser sur la grille du piano roll vers le haut de l'écran, je peux remonter jusqu'aux outils sans viser la marge.

### P38 · Piano roll, synthé, enregistrement, MIDI (6 gênes)

Fichiers : app/.../export/ShareSheet.kt ; app/.../synth/PianoRoll.kt ; app/.../synth/SynthScreen.kt

- [ ] SONS-37 (gêne) : Quand je vois In time, Legato, Humanize ou Coller, une aide ou une étiquette me dit ce qu'ils font.
- [ ] SONS-40 (gêne) : Quand j'ouvre la grille des notes (tablette, téléphone, basse), je vois assez de rangées pour voir ma mélodie, même en « Tout voir ».
- [ ] SONS-42 (gêne) : Quand je suis à la mesure 2, la barre d'édition parle de la mesure 2.
- [ ] SONS-43 (gêne) : Quand je colle, les notes vont là où la règle le montre, sans se poser par-dessus les notes existantes.
- [ ] SONS-53 (gêne) : Quand j'ouvre « Notes » après une prise, je vois ma mélodie enregistrée.
- [ ] CMA-29 (gêne) : Le bandeau « Nouveau son : … » part seul et ne cache ni le clavier ni « Mes fichiers ».

### P39 · Piano roll, synthé, enregistrement, MIDI (6 gênes)

Fichiers : app/.../synth/FloatingKeyboard.kt ; app/.../synth/SynthScreen.kt ; app/.../synth/TakeLoop.kt ; app/.../synth/TrackBar.kt

- [ ] CMA-37 (gêne) : Après un glissé vertical, l'en-tête « Mélodie · Mesure » et ses puces restent visibles.
- [ ] SONS-32 (gêne) : Quand je touche Retour dans le synthé (éditeur de son ou Notes), je reviens d'un cran à la vue de la piste, puis à l'écran d'avant, sans quitter le projet d'un coup.
- [ ] SONS-35 (gêne) : Quand je bouge un curseur du son, la liste reste à sa place et le curseur reste sous mon doigt.
- [ ] SONS-36 (gêne) : Quand j'ouvre les réglages du son (petit téléphone ou pliable), je vois les curseurs sur une bonne hauteur sans que le clavier se rouvre seul.
- [ ] SONS-51 (gêne) : Quand ma prise est finie, le bandeau « 4 mesures » disparaît et dit la même chose en Simple et en Pro.
- [ ] DIALOG-103 (gêne) : Quand j'ouvre les réglages d'une piste sur un pliable, je vois un seul transport et l'éditeur en entier.

### P40 · Piano roll, synthé, enregistrement, MIDI + Pistes audio, fiche piste, aides (6 gênes)

Fichiers : app/.../audiotracks/AudioTracksScreen.kt ; app/.../library/SoundShelfBrowser.kt ; app/.../synth/TrackBar.kt

- [ ] SONS-47 (gêne) : Quand je change le son d'une piste mélodique, le choix s'ouvre sur les sons de cette famille, pas sur les basses.
- [ ] CMA-85 (gêne) : Quand je choisis une prise, elle ne se lance pas toute seule et les boutons ne changent pas de place.
- [ ] CMA-86 (gêne) : Quand je touche la piste « Voix », c'est son écran qui s'ouvre.
- [ ] CMA-87 (gêne) : Mes deux pistes de voix ont des noms différents et « Changer le son » n'est pas proposé pour un enregistrement micro.
- [ ] CMA-89 (gêne) : Quand je touche le bouton d'enregistrement, l'enregistrement démarre (la page ne bouge pas sous mon doigt).
- [ ] CMA-92 (gêne) : Quand je choisis une prise pendant la lecture du morceau entier, la lecture continue sur tout le morceau.

### P41 · Pistes audio, fiche piste, aides + Remix, découpe, stems (6 gênes)

Fichiers : app/.../analysis/AnalysisViews.kt ; app/.../guide/GuideViewModel.kt ; app/.../help/ ; app/.../learn/GlossaryPage.kt ; app/.../remix/CutScreen.kt ; project-model/src/main/resources/i18n/pl/*.json

- [ ] CMA-63 (gêne) : Un solo voulu n'est pas marqué « À corriger » et ne fait pas reculer le Guide.
- [ ] CMA-97 (gêne) : L'aide sur les pads décrit le bouton tel qu'il est à l'écran.
- [ ] DIALOG-09 (gêne) : Quand je touche « ▶ Écouter un exemple » dans une aide, l'exemple joue tout de suite et le bouton montre qu'il joue.
- [ ] CMA-53 (gêne) : Pendant la lecture, l'analyseur montre la courbe Graves · Médiums · Aigus.
- [ ] CMA-03 (gêne) : Quand je découpe d'une main (pouce gauche), j'atteins les outils, les poignées, les morceaux, la minicarte et « + » sans faire défiler.
- [ ] CMA-05 (gêne) : Quand j'envoie un bout sur les pads, le message « … est sur le pad live 1 » part seul sans pousser ni couvrir les boutons.

### P42 · Remix, découpe, stems (6 gênes)

Fichiers : app/.../guide/GuidePanel.kt ; app/.../remix/CutScreen.kt

- [ ] CMA-06 (gêne) : Quand j'envoie un bout sur une piste, les puces Voix/Batterie restent et les 4 boutons d'envoi gardent leur nom.
- [ ] CMA-10 (gêne) : Quand j'ai choisi des morceaux, je vois comment en retirer un (bouton « Retirer » ou retoucher le morceau).
- [ ] CMA-11 (gêne) : En arrivant sur Découper, je vois la liste des phrases, le choix du mode et les destinations sans les chercher sous la forme d'onde ou le Guide.
- [ ] CMA-14 (gêne) : Quand je touche le bloc d'une phrase dans la forme d'onde, elle est choisie et « Sur les pads » s'active.
- [ ] CMA-23 (gêne) : Quand j'envoie une voix sur un pad, le bouton est visible au-dessus du Guide et je lis « Voix 2 est sur le pad 3 ».
- [ ] DIALOG-141 (gêne) : Quand je lis l'aide des outils de coupe, elle cite les boutons affichés.

### P43 · Remix, découpe, stems (6 gênes)

Fichiers : app/.../live/LiveScreen.kt ; app/.../remix/CutModel.kt ; app/.../remix/CutScreen.kt ; app/.../remix/CutWave.kt ; app/.../remix/PadPick.kt ; app/.../remix/RemixFromHome.kt ; app/.../session/SessionScreen.kt

- [ ] LP-01 (gêne) : Quand j'envoie un 2e bout au Live depuis Découper, il arrive dans la case B annoncée de sa colonne, avec son propre nom.
- [ ] SONS-08 (gêne) : Quand j'envoie sur les pads un bout déjà envoyé, l'appli me prévient ou réutilise son pad au lieu de créer une copie.
- [ ] SONS-09 (gêne) : Quand je reviens sur la Découpe, je retrouve mon mode et mes bouts choisis, sans ancien message.
- [ ] SONS-10 (gêne) : Quand j'utilise le lecteur d'écran sur la Découpe, chaque bout numéroté est un bouton nommé avec son état.
- [ ] CMA-09 (gêne) : Depuis Ma chanson, je vois un bouton qui me ramène au Remix en cours.
- [ ] DIALOG-52 (gêne) : Quand je choisis où mettre ma chanson, le choix recommandé est à portée du pouce.

### P44 · Remix, découpe, stems (6 gênes)

Fichiers : app/.../remix/RemixFromHome.kt ; app/.../remix/RemixScreen.kt ; app/.../remix/SeparationJob.kt

- [ ] DIALOG-53 (gêne) : Quand j'annule la séparation, elle s'arrête tout de suite et l'écran dit « annulé ».
- [ ] DIALOG-55 (gêne) : Quand je veux réutiliser une chanson déjà séparée, le bouton « Utiliser cette chanson » est à portée du pouce.
- [ ] CMA-16 (gêne) : Sur Remix, je ne vois qu'un seul bouton pour chaque action (un ✂, un « Choisir une chanson », un « Télécharger le modèle »).
- [ ] CMA-17 (gêne) : Sur Remix, la page utilise tout l'écran, sans fenêtre de 4 lignes à faire défiler.
- [ ] DIALOG-54 (gêne) : Quand je coupe Batterie/Basse/Reste/Voix avec TalkBack, j'entends si chaque partie est active ou coupée.
- [ ] DIALOG-57 (gêne) : Quand je télécharge le modèle de séparation, le choix de chanson s'ouvre une fois prêt, l'écran rappelle ma chanson et le guide parle du remix.

### P45 · Remix, découpe, stems (6 gênes)

Fichiers : app/.../remix/SeparationJob.kt ; app/.../remix/SeparationService.kt ; app/.../remix/SongImportSheet.kt ; app/.../remix/StemBoard.kt ; app/.../remix/StemBoardRouter.kt ; app/.../remix/StemBoardScreen.kt

- [ ] CMA-19 (gêne) : Quand je sépare une chanson de 40 s, j'attends quelques minutes avec une seule barre et le temps restant.
- [ ] DIALOG-134 (gêne) : Quand l'avertissement « la fin sera coupée » s'affiche, je le ferme du pouce.
- [ ] DIALOG-76 (gêne) : Quand l'import allonge mon projet, un message me le dit.
- [ ] DIALOG-77 (gêne) : Quand je choisis que la chanson suive mon tempo, le message confirme ce choix-là.
- [ ] SONS-06 (gêne) : Quand je choisis un étirement sur le tableau des pistes séparées, je vois toujours les 4 courbes à une hauteur lisible.
- [ ] SONS-57 (gêne) : Quand je découpe sur les pads 9 à 14, le message me dit où les trouver.

### P46 · Remix, découpe, stems + Rythme (6 gênes)

Fichiers : A/rhythm/RhythmScreen.kt ; A/tuto/TutoPanel.kt ; A/tuto/TutoReadability.kt ; app/.../remix/StemBoardScreen.kt

- [ ] SONS-60 (gêne) : Après la séparation, je vois et touche « Couper ce que je veux » au pouce, sans bouton flottant par-dessus.
- [ ] SONS-72 (gêne) : Quand la chanson choisie est plus longue que le projet, l'appli me dit que la fin sera coupée.
- [ ] TUTOA-13 (gêne) : Quand le tuto me parle d'une mesure, je vois le choix des mesures en entier, pas caché sous l'en-tête « Partie ».
- [ ] TUTOA-17 (gêne) : Quand je regarde les pads, je lis chaque nom en entier, les pastilles FX et R ne le couvrent pas.
- [ ] TUTOA-57 (gêne) : Quand je fais un appui long sur une case pointillée, le menu de force s'ouvre du premier coup.
- [ ] TUTOA-16 (gêne) : Quand la carte du kit ou une bannière s'affiche, je vois le bouton de téléchargement, « Plus tard » et la carte du dessous en entier.

### P47 · Rythme (6 gênes)

Fichiers : app/.../rhythm/RhythmScreen.kt ; app/.../ui/AppRoot.kt

- [ ] SONS-18 (gêne) : Quand je glisse le doigt sur la grille des pas, les cases se remplissent, et le lecteur d'écran dit le nom et l'état de chaque case.
- [ ] SONS-19 (gêne) : Quand je joue un pad pendant la lecture, la grille ne bouge pas sous mon doigt.
- [ ] SONS-22 (gêne) : Quand je choisis la caisse, la grille des pas reste en place et visible au-dessus du Guide.
- [ ] SONS-79 (gêne) : Quand le bandeau « C'est fait : garder ce son / annuler » a servi, il part seul et ne cache pas les cases.
- [ ] SONS-84 (gêne) : Téléphone couché, je vois les 3 rangées de pads et les pas sans faire défiler.
- [ ] SONS-87 (gêne) : Quand je touche Retour sur la feuille des pas, elle se ferme et je reste dans le Rythme.

### P48 · Textes traduits et réglages (7 gênes)

Fichiers : app/.../guide/ ; app/.../help/ ; app/.../recette/RecetteScreen.kt ; app/.../settings/LanguagePicker.kt ; app/.../settings/Notation.kt ; app/.../settings/SettingsScreen.kt ; app/src/main/assets/recette.json ; project-model/src/main/resources/i18n/hi/*.json ; project-model/src/main/resources/i18n/pl/nav.json

- [ ] LP-71 (gêne) : Quand l'appli est en hindi, la Recette et « Quoi de neuf » sont en hindi.
- [ ] DIALOG-10 (gêne) : Quand je change de langue, toute l'interface passe dans la nouvelle langue, barre du guide comprise.
- [ ] LP-72 (gêne) : Quand j'ouvre le choix de la langue, la langue de mon téléphone est en haut.
- [ ] LP-76 (gêne) : Quand je change de langue puis reviens, mon choix 도레미 est gardé.
- [ ] LP-75 (gêne) : Quand je remets les réglages à zéro, l'appli demande confirmation puis dit ce qui a été remis.
- [ ] SEA-29 (gêne) : Quand l'appli est en hindi en mode Simple, les mots sont de l'hindi courant, sans anglais translittéré ni jargon.
- [ ] CMA-96 (gêne) : En Mode simple, l'aide ne cite que des boutons du Mode simple.

## Vague 3 : détails (25 lots)

### P49 · Tuto (6 détails)

Fichiers : A/tuto/TutoController.kt ; A/tuto/TutoPanel.kt ; A/tuto/TutoReadability.kt

- [ ] TUTOA-55 (détail) : Quand je touche « Je le fais », l'écran suivant s'affiche tout de suite, lisible par TalkBack.
- [ ] TUTOA-56 (détail) : Quand je règle le Cutoff dans le tuto, l'onglet garde le nom du son de ma piste.
- [ ] TUTOB-43 (détail) : Quand l'étape m'envoie sur Rythme, l'appli m'y emmène.
- [ ] TUTOB-58 (détail) : Quand je touche pendant une démo, un message me dit que la démo garde la main.
- [ ] TUTOA-12 (détail) : Quand TalkBack lit un chapitre fini dans la liste, j'entends son titre puis « fini ».
- [ ] TUTOA-19 (détail) : Quand la police est à 130 ou 200 %, je lis les textes, les onglets et les noms du tuto en entier.

### P50 · Tuto (6 détails)

Fichiers : A/tuto/TutoPanel.kt

- [ ] TUTOA-38 (détail) : Quand je regarde la barre du tuto, toutes ses étiquettes ont la même taille.
- [ ] TUTOA-39 (détail) : Quand je touche « Lire la suite » sous « Pourquoi ? », je lis la suite du texte.
- [ ] TUTOA-59 (détail) : Quand la partie dure 4 mesures, le compteur du tuto compte sur 4.
- [ ] TUTOB-39 (détail) : Quand j'ouvre la feuille de tonalité, je vois le bouton de retour en entier.
- [ ] TUTOB-40 (détail) : Quand je touche une note dans la feuille de tonalité, elle est choisie au premier toucher.
- [ ] TUTOB-50 (détail) : Quand je vois les deux boutons d'écoute, leur texte a la même taille.

### P51 · Tuto (6 détails)

Fichiers : A/synth/PianoRoll.kt ; A/tuto/TutoPanel.kt ; I/tuto*.json

- [ ] TUTOB-64 (détail) : Quand une phrase est courte et entière, je ne vois pas « Lire la suite ».
- [ ] TUTOB-36 (détail) : Quand je lis le tuto en japonais, je vois « グルーヴ » et non « Groove ».
- [ ] TUTOB-41 (détail) : Quand j'ouvre la liste des chapitres, je vois le mot « chapitres ».
- [ ] TUTOB-45 (détail) : Quand je finis une étape, le message ne confond pas étape et partie du morceau.
- [ ] TUTOB-49 (détail) : Quand le mode Accords est allumé sur la mélodie, la consigne me dit quoi en faire.
- [ ] TUTOB-52 (détail) : Quand l'étape me donne un réglage, je vois les mêmes unités que sur le curseur.

### P52 · Tuto (6 détails)

Fichiers : A/rhythm/RhythmScreen.kt ; I/tuto*.json ; I/tuto_*.json

- [ ] TUTOB-60 (détail) : Quand le tuto donne une longueur de partie, je vois le même nombre que la carte.
- [ ] TUTOA-20 (détail) : Quand l'appli est en arabe, la consigne dit de quel côté est la première case.
- [ ] TUTOA-41 (détail) : Quand le tuto dit ce que la partie enlève, il cite toutes les pistes enlevées.
- [ ] TUTOA-49 (détail) : Quand je lis le tuto en turc ou en néerlandais, les phrases sont naturelles et sans faute.
- [ ] TUTOA-62 (détail) : Quand l'appli est en allemand, les notes s'écrivent B et H comme en Allemagne.
- [ ] TUTOA-63 (détail) : Quand le titre du bouton change après un ajout, la consigne du tuto suit ce titre.

### P53 · Tuto + Accueil et projets (6 détails)

Fichiers : I/tuto_*.json ; M/tuto/TutoCourse.kt ; app/.../onboarding/LaunchChoice.kt ; app/.../onboarding/Welcome.kt ; project-model/src/main/resources/i18n/*/

- [ ] TUTOA-66 (détail) : Quand le tuto résume mon parcours, il ne parle pas d'un bouton que je n'ai pas utilisé.
- [ ] TUTOB-48 (détail) : Quand l'étape me dit de passer à 2 mesures, je vois la grille d'une mesure avant.
- [ ] SEA-73 (détail) : Quand je regarde la carte Remix de l'accueil, sa description se lit en entier.
- [ ] SEA-74 (détail) : Quand je regarde l'accueil, toutes les cartes ont des icônes de même forme et taille, textes alignés.
- [ ] DIALOG-106 (détail) : Quand j'ouvre l'appli sur une tablette, le texte de bienvenue ne parle pas de poche ni de téléphone.
- [ ] SEA-84 (détail) : Quand l'aide de l'accueil me dit où trouver les premiers pas, le chemin indiqué existe sur l'accueil.

### P54 · Accueil et projets + Barre du haut, coquille, choix du mode (6 détails)

Fichiers : A/rhythm/RhythmScreen.kt ; A/synth/SynthScreen.kt ; A/tuto/TutoController.kt ; A/ui/TopBar.kt ; app/.../projects/ProjectsScreen.kt ; app/.../ui/AppRoot.kt ; app/.../ui/TopBar.kt

- [ ] DIALOG-49 (détail) : Quand je regarde la carte d'un projet Trap, sa description parle de ses vraies pistes (pas d'acid absent).
- [ ] DIALOG-50 (détail) : Quand je rouvre un projet depuis Mes projets, la barre du haut a la même disposition qu'avant.
- [ ] TUTOB-44 (détail) : Quand je regarde la rangée des pistes, je vois chaque bouton en entier.
- [ ] TUTOB-35 (détail) : Quand je modifie une partie, je vois son nom en haut de l'écran.
- [ ] TUTOB-63 (détail) : Quand je regarde la barre du haut, je lis le nom de la partie en entier.
- [ ] DIALOG-01 (détail) : Quand j'ouvre la feuille de son de l'Acid, le bouton « Fermer » est bien séparé du texte de description.

### P55 · Barre du haut, coquille, choix du mode (6 détails)

Fichiers : app/.../ui/AppRoot.kt ; app/.../ui/AppSpaces.kt ; app/.../ui/ModeChoice.kt ; app/.../ui/TopBar.kt

- [ ] DIALOG-79 (détail) : Quand un bandeau s'affiche dans le choix de sons, il disparaît vite sans se poser sur une autre ligne.
- [ ] SEA-30 (détail) : Quand je regarde l'onglet Mon morceau et le titre du projet, les deux se lisent en entier.
- [ ] SEA-48 (détail) : Quand l'appli est en arabe, la grille des pas va dans le même sens que celle de l'assistant.
- [ ] DIALOG-70 (détail) : Quand je regarde le bouton qui coupe une piste, son mot dit qu'il coupe le son.
- [ ] SONS-70 (détail) : Sous la piste Audio, je lis un sous-titre utile et traduit, pas « Synth ».
- [ ] DIALOG-20 (détail) : Quand je regarde la carte Simple, le bouton de téléchargement et la phrase sous lui se lisent en entier.

### P56 · Barre du haut, coquille, choix du mode (6 détails)

Fichiers : app/.../projects/ProjectsScreen.kt ; app/.../ui/ModeChoice.kt ; app/.../ui/ThumbBar.kt ; app/.../ui/TopBar.kt ; project-model/src/main/resources/i18n/ar/

- [ ] DIALOG-21 (détail) : Quand l'appli est en arabe, le nom de famille de style sur la carte est entièrement traduit.
- [ ] DIALOG-22 (détail) : Quand je regarde la carte Pro, le bouton « Boucle » se voit en entier.
- [ ] DIALOG-95 (détail) : Quand j'ouvre Remix depuis le menu, le titre garde sa casse et la tonalité est écrite dans ma langue.
- [ ] CMA-67 (détail) : Mes projets montre la longueur réelle du morceau (4 mesures), pas « Boucle d'1 mesure ».
- [ ] CMA-82 (détail) : Je lis en entier le nom du jeu de sons choisi.
- [ ] DIALOG-96 (détail) : Quand mon projet a un nom de moins de 20 lettres, il se lit en entier dans la barre du haut.

### P57 · Barre du haut, coquille, choix du mode + Bibliothèque, assistant, sons (6 détails)

Fichiers : A/tuto/TutoPanel.kt ; app/.../export/ShareSheet.kt ; app/.../library/LibraryScreen.kt ; app/.../library/WizardScreen.kt ; app/.../ui/TopBar.kt ; project-model/src/main/resources/i18n/*/

- [ ] DIALOG-99 (détail) : Quand j'ouvre le menu ⋮ du studio, chaque ligne a une icône.
- [ ] SEA-69 (détail) : Quand je compare les écrans, le nombre de mesures du morceau est le même partout.
- [ ] SEA-71 (détail) : Quand l'appli est en néerlandais sur petit téléphone, l'étiquette « Ongedaan maken » se lit.
- [ ] TUTOA-22 (détail) : Quand le kit se télécharge, je ne vois plus « Plus tard ».
- [ ] DIALOG-11 (détail) : Quand je supprime un pack, le texte annonce le bon nombre de touchers (confirmation comprise).
- [ ] DIALOG-112 (détail) : Quand je veux fermer l'assistant, les deux choix ont une icône ou une couleur.

### P58 · Bibliothèque, assistant, sons + Export et partage (6 détails)

Fichiers : A/export/ShareSheet.kt ; app/.../export/MyExports.kt ; app/.../library/WizardScreen.kt ; app/.../ui/ThumbBar.kt ; project-model/.../model/StarterWizard.kt ; project-model/src/main/resources/i18n/*/

- [ ] DIALOG-115 (détail) : Quand l'assistant me montre des sons, leurs noms sont dans ma langue (pas en anglais ni en français).
- [ ] DIALOG-117 (détail) : Quand l'assistant dit « couplet sans accords », la liste dessous ne contient pas la piste d'accords.
- [ ] DIALOG-127 (détail) : Quand je regarde les familles de styles, leurs noms se lisent bien (contraste suffisant).
- [ ] DIALOG-129 (détail) : Quand le morceau du style joue, le gros bouton du haut montre qu'il joue (■), pas ▶.
- [ ] TUTOA-68 (détail) : Quand j'ouvre le partage, je lis le nom du morceau en entier.
- [ ] DIALOG-136 (détail) : Quand je touche l'aide de « Mes exports », elle dit où sont les fichiers et comment renvoyer ou supprimer.

### P59 · Export et partage (6 détails)

Fichiers : app/.../export/MyExports.kt ; app/.../export/ShareSheet.kt ; app/.../export/ShareSongUi.kt

- [ ] DIALOG-29 (détail) : Quand je regarde mes fichiers exportés, chaque nom se lit avec son format, coupé seulement à la fin s'il est trop long.
- [ ] CMA-76 (détail) : Sur Partager, aucune image n'est collée au coin haut gauche.
- [ ] DIALOG-67 (détail) : Quand je choisis Club, l'explication se lit en entier, sans le bouton M4A dessus.
- [ ] DIALOG-68 (détail) : Quand je choisis la cible Auto, le volume annoncé correspond à ce que dit le tuto pour ce style.
- [ ] LP-08 (détail) : Quand je partage mon morceau, le niveau « −14 » est expliqué en mots simples.
- [ ] DIALOG-132 (détail) : Quand je ferme le partage sans envoyer, rien ne dit « envoyé ».

### P60 · Export et partage + Live (clips) (6 détails)

Fichiers : app/.../export/ShareSongUi.kt ; app/.../live/LiveScreen.kt

- [ ] DIALOG-138 (détail) : Quand j'exporte en Club, le bilan mesure comme l'écran l'a promis (passage le plus fort).
- [ ] CMA-100 (détail) : Dans le rail du Live, je lis « Acid 303 » en entier.
- [ ] CMA-101 (détail) : Le titre de la colonne de ma chanson se lit en entier.
- [ ] CMA-56 (détail) : Le rond en haut du Live dit ce qu'il compte, ou fait quelque chose quand je le touche.
- [ ] CMA-98 (détail) : En Pro, je lis en entier « Garder ce que je viens de jouer ».
- [ ] LP-15 (détail) : Quand j'ai coupé la colonne de la chanson dans le Live, aucun texte ne dit qu'elle joue avec la chanson.

### P61 · Mixage, effets, automation (6 détails)

Fichiers : app/.../export/ExportReport.kt ; app/.../mixer/AutomationCard.kt ; app/.../mixer/MasterLoudness.kt ; app/.../mixer/MixerScreen.kt ; app/.../mixer/SimpleMix.kt ; project-model/src/main/resources/i18n/*/

- [ ] CMA-48 (détail) : Sur une courbe, je lis l'échelle en entier (18,0 kHz, 40 Hz, Temps).
- [ ] DIALOG-139 (détail) : Quand je lis l'aide « Volume cible », les cibles citées existent dans l'appli.
- [ ] CMA-55 (détail) : Sous les faders et le volume général, je lis l'unité (dB, LUFS, dBTP).
- [ ] CMA-57 (détail) : 16 mesures à 120 BPM affichent 32 s.
- [ ] SEA-59 (détail) : Quand j'exporte seulement la partie en boucle, le texte de la cible ne parle pas de « tout le morceau ».
- [ ] CMA-74 (détail) : Dans le Mix simple, toutes les colonnes sont entières et alignées, « Sortie » comprise.

### P62 · Mixage, effets, automation + Morceau, parties, timeline (6 détails)

Fichiers : A/session/SessionScreen.kt ; app/.../mixer/SimpleMix.kt ; app/.../session/SessionScreen.kt ; app/.../ui/NameField.kt ; app/.../ui/ThumbBar.kt

- [ ] CMA-77 (détail) : À 130 %, je lis en entier le conseil en haut du Mix et « Normal » / « −2 » sous les curseurs.
- [ ] TUTOB-51 (détail) : Quand je touche « longueurs conseillées », le message dit ce qui vient d'être fait.
- [ ] TUTOB-61 (détail) : Quand je regarde la carte des parties, chaque partie a sa couleur.
- [ ] TUTOB-65 (détail) : Quand je regarde le schéma des parties, je lis chaque case et le titre Énergie en entier.
- [ ] SEA-36 (détail) : Quand l'appli est en arabe, le bouton « + nouvelle partie (copie de …) » et « Ajouter : » se lisent en entier.
- [ ] DIALOG-97 (détail) : Quand je renomme, le bouton Annuler est écrit en toutes lettres et ne ressemble pas à « Effacer ».

### P63 · Morceau, parties, timeline + Pads live, défis, prises (6 détails)

Fichiers : app/.../padlive/Challenge.kt ; app/.../padlive/PadLivePages.kt ; app/.../padlive/PadLiveScreen.kt ; app/.../padlive/PerfShare.kt ; app/.../tuto/ ; app/.../ui/TempoSheet.kt

- [ ] DIALOG-91 (détail) : Quand la démo du tempo finit, le tempo revient à 120 pour que je le fasse moi-même.
- [ ] LP-23 (détail) : Quand un défi est ouvert, je vois un seul tempo, le même en haut et dans le défi.
- [ ] LP-30 (détail) : Quand je ferme le défi, le panneau de droite redevient comme avant (effets dessinés).
- [ ] SEA-79 (détail) : Quand j'ouvre un défi, aucun son ne joue avant que je le demande.
- [ ] LP-25 (détail) : Quand je regarde le bouton des packs, je lis le nom du pack en entier.
- [ ] LP-55 (détail) : Quand ma prise est gardée, « Écouter » et « Partager » sont dessinés comme des boutons.

### P64 · Pads live, défis, prises + Piano roll, synthé, enregistrement, MIDI (6 détails)

Fichiers : app/.../padlive/PadLiveScreen.kt ; app/.../padlive/PadModes.kt ; app/.../padlive/PlayedTake.kt ; app/.../padlive/PlayedTakeSheet.kt ; app/.../record/RecordBar.kt ; app/.../synth/PianoRoll.kt ; project-model/.../NoteNames.kt

- [ ] LP-34 (détail) : Quand j'ai plusieurs prises sur des pads, chacune a un nom distinct et je peux la renommer dans les réglages du pad.
- [ ] LP-45 (détail) : Quand j'enregistre une prise d'1 mesure, l'appli annonce partout la même longueur.
- [ ] LP-06 (détail) : Quand ma prise est rangée sur un pad, je lis le message en entier, sans lettre rognée au bord.
- [ ] LP-40 (détail) : Quand j'ai annulé ma prise, le message « ta prise est sur B1 » disparaît.
- [ ] CMA-83 (détail) : Je lis en entier « Tout le morceau » dans le choix « Enregistrer sur ».
- [ ] CMA-34 (détail) : La grille et le clavier donnent le même nom à la même note.

### P65 · Piano roll, synthé, enregistrement, MIDI + Pistes audio, fiche piste, aides (6 détails)

Fichiers : A/guide/TrackSheet.kt ; app/.../synth/PianoRoll.kt ; app/.../synth/SynthScreen.kt ; app/.../synth/TrackBar.kt ; project-model/src/main/resources/i18n/zh/*.json

- [ ] SONS-31 (détail) : Quand je pose une note sur une note de même hauteur, elles ne se chevauchent pas (fusion, coupure ou avertissement).
- [ ] SONS-39 (détail) : Quand je veux 16 mesures, j'y arrive en quelques touchers (appui long ou choix direct).
- [ ] SONS-71 (détail) : À 200 %, les noms des touches du piano roll ne se chevauchent pas.
- [ ] SONS-45 (détail) : Quand j'utilise le lecteur d'écran sur les réglages du son, chaque réglage a un nom parlant (« Sub » se lit comme l'oscillateur sub).
- [ ] SONS-46 (détail) : Quand je change le son d'une piste, son titre montre le son choisi.
- [ ] TUTOA-48 (détail) : Quand je lis la fiche d'un effet, elle ne dit pas deux choses contraires.

### P66 · Pistes audio, fiche piste, aides + Remix, découpe, stems (6 détails)

Fichiers : app/.../audiotracks/AudioTracksScreen.kt ; app/.../help/ ; app/.../live/LiveScreen.kt ; app/.../remix/CutScreen.kt

- [ ] CMA-90 (détail) : Après avoir choisi la partie A, l'option dit « partie A ».
- [ ] CMA-93 (détail) : Dans chaque partie, je vois la forme d'onde de la prise et le texte ne chevauche pas la carte.
- [ ] LP-11 (détail) : Quand j'affiche les légendes dans le Live, la légende du bouton ▶ est visible à l'écran.
- [ ] CMA-01 (détail) : Quand je découpe une chanson, je lis en entier le bouton de mode et « Écouter le bout … ».
- [ ] CMA-02 (détail) : Sur Découper, je lis en entier « 0:00 / 0:40 · début », sans que « Effets » le recouvre.
- [ ] CMA-07 (détail) : Sur Découper, je lis les chiffres de la règle des temps sans repère blanc collé dessus.

### P67 · Remix, découpe, stems (6 détails)

Fichiers : app/.../guide/ ; app/.../remix/CutScreen.kt ; app/.../remix/RemixFromHome.kt ; app/.../remix/RemixScreen.kt ; app/.../remix/SongImportSheet.kt ; project-model/src/main/resources/i18n/en/*.json

- [ ] SONS-12 (détail) : Quand je suis sur la Découpe, la pastille « REC · Noter · ⋯ » ne gêne pas et je comprends à quoi elle sert.
- [ ] DIALOG-51 (détail) : Quand je choisis où mettre ma chanson en espagnol, les libellés sont naturels et le choix de tempo n'apparaît que si les tempos diffèrent.
- [ ] CMA-18 (détail) : Après un nouvel import, Découper s'ouvre sans le message de l'envoi d'avant.
- [ ] CMA-21 (détail) : En anglais, le bouton « use … » se lit clairement, sans être collé au nom de la partie.
- [ ] DIALOG-72 (détail) : Quand le panneau Guide affiche une phrase, elle se lit en entier, ni coupée par la barre du bas ni rognée au bord.
- [ ] DIALOG-75 (détail) : Quand j'importe une chanson, je vois un seul bouton « Couper la chanson ».

### P68 · Remix, découpe, stems + Rythme + Textes traduits et réglages (6 détails)

Fichiers : A/rhythm/RhythmScreen.kt ; app/.../remix/StemBoardScreen.kt ; app/.../rhythm/RhythmScreen.kt ; app/.../settings/Notation.kt ; project-model/src/main/resources/i18n/*/

- [ ] SONS-59 (détail) : Sur le panneau de la chanson séparée, chaque action n'a qu'un bouton.
- [ ] TUTOB-59 (détail) : Quand j'ai posé des coups en trop, je vois toujours le nom du pad.
- [ ] SONS-27 (détail) : Quand la rangée de tranches continue à droite, un signe me montre que je peux la faire glisser.
- [ ] LP-74 (détail) : Quand je choisis 도레미, les notes s'écrivent 도, 레, 미 et non Do3.
- [ ] DIALOG-110 (détail) : Quand je vois un même réglage à deux endroits, il porte le même nom.
- [ ] DIALOG-119 (détail) : Quand l'assistant présente la caisse claire, il donne la définition de la caisse claire.

### P69 · Textes traduits et réglages (6 détails)

Fichiers : project-model/src/main/resources/i18n/ar/ ; project-model/src/main/resources/i18n/ar/mots_simples.json ; project-model/src/main/resources/i18n/en/*.json ; project-model/src/main/resources/i18n/hi/

- [ ] DIALOG-116 (détail) : Quand l'assistant est en arabe, un bouton de son dit un nom puis une courte description, sans mot répété.
- [ ] DIALOG-124 (détail) : Quand l'appli est en arabe, les flèches suivent la lecture de droite à gauche et les virgules sont arabes.
- [ ] SONS-23 (détail) : En arabe, le bouton de boucle est écrit en arabe (« تكرار »), pas « Loop ».
- [ ] CMA-20 (détail) : En anglais, la phrase sur les pads du Remix se lit naturellement.
- [ ] DIALOG-122 (détail) : Quand l'assistant est en hindi, titres et mots (couplet, refrain, mesure, caisse claire) sont en hindi.
- [ ] DIALOG-130 (détail) : Quand l'assistant est en hindi, il explique snare, mesure et groove avec des mots de tous les jours.

### P70 · Textes traduits et réglages (6 détails)

Fichiers : project-model/src/main/resources/i18n/id/*.json ; project-model/src/main/resources/i18n/id/padlive.json ; project-model/src/main/resources/i18n/it/*.json

- [ ] CMA-94 (détail) : Le glossaire de l'aide se lit en indonésien naturel.
- [ ] SONS-41 (détail) : Quand le motif est posé, la phrase dit ce qui a été copié, rien ne finit par « : ».
- [ ] LP-49 (détail) : Quand l'appli est en indonésien, le message de prise dit « rekamanmu », sans anglais mélangé.
- [ ] LP-56 (détail) : Quand l'appli est en indonésien, les mesures s'appellent « birama » partout.
- [ ] SEA-35 (détail) : Quand l'appli est en italien, les notes s'écrivent à l'italienne (Re♭), pas « Ré♭ ».
- [ ] SONS-26 (détail) : En italien, je lis « sul pad 3 », jamais « su il pad ».

### P71 · Textes traduits et réglages (6 détails)

Fichiers : app/.../padlive/PadLiveScreen.kt ; project-model/src/main/resources/i18n/it/*.json ; project-model/src/main/resources/i18n/ja/*.json ; project-model/src/main/resources/i18n/ja/padlive.json ; project-model/src/main/resources/i18n/ko/*.json ; project-model/src/main/resources/i18n/nl/*.json

- [ ] SONS-65 (détail) : En italien, le titre du tuto se comprend et tutoie comme ailleurs.
- [ ] SEA-55 (détail) : Quand l'appli est en japonais, les termes de l'export et de TalkBack sont justes et cohérents.
- [ ] LP-10 (détail) : Quand l'appli est en japonais, la piste « Pads live » et les messages de prise sont traduits et naturels.
- [ ] LP-65 (détail) : Quand l'appli est en coréen, l'apprentissage des boutons porte le même nom partout.
- [ ] SEA-27 (détail) : Quand l'appli est en néerlandais, les phrases sont naturelles et « mineur » est dit comme l'écran qui l'explique.
- [ ] SONS-85 (détail) : En néerlandais, les étiquettes sont claires et entières (pas « Delen » pour deux choses).

### P72 · Textes traduits et réglages (6 détails)

Fichiers : app/.../record/RecordBar.kt ; app/.../rhythm/RhythmScreen.kt ; project-model/src/main/resources/i18n/pl/ ; project-model/src/main/resources/i18n/pl/*.json

- [ ] DIALOG-108 (détail) : Quand l'appli est en polonais, les noms de sons sont traduits partout de la même façon (pas de « Clap », « Build-up » laissés).
- [ ] CMA-95 (détail) : L'aide « Odpal » se lit en polonais correct et emploie le mot du bouton.
- [ ] LP-19 (détail) : Quand j'enregistre dans le Live en polonais, la consigne est en mots entiers, sans abréviation.
- [ ] LP-69 (détail) : Quand l'appli est en polonais, je lis « 5 zakładek ».
- [ ] SONS-25 (détail) : En polonais, la phrase du pad est juste et d'un seul tenant (« Dla pada 1 … co 16 kroków »).
- [ ] SONS-68 (détail) : Quand je lis l'aide des roulements, elle annonce les mêmes choix que l'outil (×2, ×3, ×4).

### P73 · Textes traduits et réglages (5 détails)

Fichiers : app/.../padlive/PadLiveA11y.kt ; app/.../session/LivePadsCard.kt ; project-model/src/main/resources/i18n/pt/padlive.json ; project-model/src/main/resources/i18n/tr/ ; project-model/src/main/resources/i18n/tr/*.json ; project-model/src/main/resources/i18n/zh/*.json

- [ ] LP-50 (détail) : Quand l'appli est en portugais, TalkBack dit « Fechar painel » et les effets ont un seul nom naturel.
- [ ] DIALOG-23 (détail) : Quand l'appli est en turc, la carte Pro dit « Canlı » comme sa description, pas « Live ».
- [ ] LP-17 (détail) : Quand les pads se préparent, le texte dit « en préparation » et non « pads prêts » au-dessus de pads vides.
- [ ] SEA-46 (détail) : Quand l'appli est en turc, les titres sont naturels (« Oraya git », « Burası »), sans « ayar » mal placé.
- [ ] SONS-34 (détail) : En chinois, le réglage d'unisson dit « 声部 », pas « 复音 ».

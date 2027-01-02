# FILE-COULOIRS : la file de correction par fichier réel

Fait le 2026-12-07 par le lot L32-TRI (lecteur-trieur), depuis `FILE-PRIORITE.md` (vagues 1 et 2, plus P69 à P73) et `TRI-BASE.md` (groupes ouverts) pour les fichiers. P01 (en cours) n'y est pas. Les restes connus (ligne « Restes » de `FILE-PRIORITE.md`, rapports `docs/lots/*`) y sont remis.

But : un même gros fichier n'est plus rouvert par plusieurs lots en même temps. Un couloir possède ses fichiers ; ses lots passent l'un après l'autre ; deux couloirs différents tournent en parallèle sans se toucher.

Compteur : 63 lots, 323 lignes (311 défauts de FILE-PRIORITE hors P01, plus 11 restes ; TUTOB-34 compte deux lignes, une en RYTHME, une en C0).

Balayage du 2026-12-10 (lot TRI-COULOIRS, preuves par tests ciblés verts) : 216 cochés (204 par ce balayage, 12 déjà cochés par F09 et F10), 107 restants. Lots entièrement faits (25) : F01, F02, F03, F05, F09, F10, F12, F14, F15, F19, F20, F23, F24, F30, F31, F33, F38, F40, F43, F50, F51, F52, F53, F57, F60. Lots ouverts (restants) : F04 (3), F06 (1), F07 (3), F08 (3), F11 (2), F13 (1), F16 (4), F17 (1), F18 (1), F21 (2), F22 (3), F25 (1), F26 (5), F27 (4), F28 (5), F29 (2), F32 (5), F34 (3), F35 (3), F36 (3), F37 (1), F39 (2), F41 (1), F42 (1), F44 (3), F45 (6), F46 (4), F47 (2), F48 (2), F49 (1), F54 (1), F55 (3), F56 (4), F58 (4), F59 (1), F61 (6), F62 (6), F63 (4).

Balayage du 2026-12-11 (lot TRI-COULOIRS-2, tests ciblés verts sur l'intégration 2c74b22e) : 249 cochés (20 de plus ; 229 déjà cochés à l’arrivée), 43 en attente (preuve verte seulement sur la tête d'un lot fini pas encore entré : paquet-13, MORCEAU-7, RYTHME-3, COQUILLE-5, TUTO-7, GUIDE-1, TEXTES, ACCUEIL-ASSISTANT-1), 31 vraiment restants (3 dans ACID-REMIX-1 ouvert, 19 bloqués hors couloir, 5 à faire ou à prouver sans test, 4 prouvés en partie seulement). Relecture neuve de 10 coches : 6 justes, 4 partielles (DIALOG-94, SEA-77, SEA-75, SONS-01), décochées. Les lignes « Reste : N » des lots datent du 2026-12-10 ; les cases font foi.

Attention : une case cochée = test ciblé vert du lot qui a corrigé (niveau logique ou composant), pas un constat de testeur. Relecture neuve de 5 cases tirées au hasard : 1 preuve complète (SEA-05), 4 partielles (CMA-84 : place en paysage non mesurée ; SONS-83 : texte présent, pas sa visibilité ; LP-46 : annulation simulée ; TUTOB-31 : carte du tuto non lue). Ces cases restent « tenté » jusqu'au constat.

## Règles

1. Ordre : on prend le premier lot de la liste dont le couloir est libre (aucun autre lot du même couloir ouvert). F01 et F02 (AppRoot) d'abord, juste après P01 ; puis F06 à F22, le premier lot de chaque couloir, qui porte ses graves (les graves de P02 à P09 y sont regroupés par fichier) ; puis les gênes ; les détails à la fin (seulement les traductions P69 à P73, et quatre détails de Pads live).
2. Un lot ne touche que les fichiers de son couloir (liste « Fichiers » du lot, plus les autres fichiers de son couloir s'il le faut). Hors couloir : il s'arrête et écrit « bloqué » au chef.
3. Un défaut va au couloir de son fichier principal. S'il touche aussi un fichier d'un autre couloir, cette partie est sortie de sa liste et notée dans « Parties hors couloir » (en bas) : elle se fait dans un lot de cet autre couloir, ou le chef la rajoute à un lot de ce couloir.
4. Textes : un lot qui ajoute un texte le met dans un nouveau fichier `project-model/src/main/resources/i18n/<langue>/<lot>.json` (toutes les langues) et ne touche aucun json existant hors de son couloir. Un lot de traduction (couloir TEXTES) qui trouve sa clé dans un fichier d'un autre couloir (tuto*, padlive*, model.json, plurals.json) est « bloqué » et le défaut passe à ce couloir.
5. P01 est encore ouvert sur `KitAndPadSheets.kt`, `PadLiveScreen.kt`, `PadLivePages.kt`, `Challenge.kt`, `ChordPads.kt`, `PartHeader.kt`, `TutoPanel.kt`, `TutoChecks.kt` et les tutos : les couloirs COQUILLE, PADLIVE, SYNTH, MORCEAU et TUTO n'ouvrent leur premier lot qu'après l'entrée de P01.
6. Lots de 6 défauts au plus ; un lot plus petit seulement en fin de couloir.

## Carte des couloirs

Préfixe `A/` = `app/src/main/java/com/pocketstudio/app/` (dans les lots, les chemins sont complets). `i18n/` = `project-model/src/main/resources/i18n/`.

| couloir | fichiers possédés |
|---|---|
| C0 | `i18n/*/plurals.json`, `scripts/ci/*`, les cliquets (`*Ratchet*`, listes figées des tests) |
| TUTO (un seul) | `A/tuto/*`, `project-model/.../model/tuto/*`, `project-model/src/main/resources/tutos/*.json`, `i18n/*/tuto*.json` |
| COQUILLE | `A/ui/AppRoot.kt`, `A/ui/RenameProjectBar.kt`, `A/rhythm/RhythmViewModel.kt`, `A/rhythm/KitAndPadSheets.kt`, `A/padlive/PadLiveRoute.kt`, `A/guide/GuideNav.kt`, `A/guide/TrackSheet.kt` |
| BARRE | `A/ui/TopBar.kt`, `PlayStrip.kt`, `ThumbBar.kt`, `AppSpaces.kt`, `ModeChoice.kt`, `TempoSheet.kt` (tous dans `A/ui/`) |
| ACCUEIL | `A/onboarding/*`, `A/projects/*`, `A/ui/NameField.kt` |
| EXPORT | `A/export/**` (dont `video/VideoSheet.kt`) |
| MORCEAU | `A/session/*`, `project-model/.../model/Scenes.kt`, `A/ui/PartHeader.kt`, `ui-components/src/main/java/com/pocketstudio/ui/Adaptive.kt` |
| PADLIVE | `A/padlive/*` sauf `PadLiveRoute.kt`, `i18n/*/padlive*.json`, `engine/src/main/cpp/core/ClipLauncher.cpp` |
| LIVE | `A/live/*`, `project-model/.../model/Live.kt` |
| MIXEUR | `A/mixer/*` |
| SYNTH | `A/synth/*`, `A/record/*` |
| PISTES | `A/audiotracks/*` |
| ACID-MIDI | `A/acid/*`, `A/midi/*`, `project-model/.../model/NoteNames.kt` |
| BIBLIO | `A/library/*` sauf `WizardScreen.kt`, `A/sounds/*`, `project-model/.../model/PackCatalog.kt`, `SoundLibrary.kt`, `i18n/*/model.json` |
| ASSISTANT | `A/library/WizardScreen.kt`, `project-model/.../model/StarterWizard.kt`, `project-model/.../model/i18n/Reading.kt` |
| DECOUPE | `A/remix/CutScreen.kt`, `CutModel.kt`, `CutWave.kt`, `PadPick.kt`, `project-model/.../model/History.kt` |
| REMIX | le reste de `A/remix/*` |
| RYTHME | `A/rhythm/RhythmScreen.kt` (et les autres `A/rhythm/*` sauf ceux de COQUILLE) |
| GUIDE | `A/guide/*` sauf `GuideNav.kt` et `TrackSheet.kt`, `A/help/*`, `A/learn/*`, `A/analysis/*`, `A/settings/*`, `A/recette/*`, `app/src/main/assets/recette.json`, `project-model/src/main/resources/guides/*` |
| TEXTES | tous les autres `i18n/<langue>/*.json` (une ligne « `i18n/<langue>/` » dans un lot = ces fichiers-là de la langue, jamais tuto*, padlive*, model.json ni plurals.json) |

Vérification (script de tri, 2026-12-07) : chaque fichier cité dans un lot appartient à un seul couloir ; aucun fichier n'est partagé entre deux couloirs (intersection vide pour les 20 couloirs pris deux à deux). Les lots d'un même couloir partagent des fichiers, c'est voulu : ils passent l'un après l'autre.

## Lots

### F01 · COQUILLE 1 · Coquille (AppRoot) : AppRoot.kt (1 bloquant, 3 graves, 2 gênes)
Couloir : COQUILLE
Fichiers :
- `app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt`
- `app/src/main/java/com/pocketstudio/app/guide/GuideNav.kt`
- `app/src/main/java/com/pocketstudio/app/ui/RenameProjectBar.kt`
- `app/src/main/java/com/pocketstudio/app/padlive/PadLiveRoute.kt`
- `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt`
- [x] TUTOB-22 (bloquant) : Quand je touche Montre-moi sur l'étape acide, je vois l'écran de la 303 s'ouvrir et la ligne s'écrire, puis l'étape se valide. _(reste de L01-TUTO)_ (preuve : F01AcidRouteTest)
- [x] SEA-72 (grave) : Quand le tuto me dit de générer la ligne Acid, le bouton nommé existe et l'étape ne se coche qu'une fois la ligne générée. _(reste de L01-TUTO)_ (preuve : F01AcidRouteTest)
- [x] SEA-83 (grave) : Quand je fais Retour avec le clavier ouvert sur le nom, seul le clavier se ferme : je reste dans le projet, la musique et le nom tapé restent. (preuve : F01TypingBackTest)
- [x] LP-28 (grave) : Quand je touche la flèche retour de Pad Live, je reviens à l'accueil d'où je venais, et le retour du téléphone marche ensuite. (preuve : F01PadLiveBackTest)
- [x] TUTOB-31 (gêne) : Quand le tuto me propose un kit, je vois le même nom de kit sur le bouton Kit. (preuve : F01TutoKitNameTest)
- [x] GRILLE-PAD (gêne) : Quand la consigne du tuto nomme un pad, la grille s'ouvre sur ce pad. _(sans identifiant, phrase reformulée depuis docs/lots/L29-TUTO-3.md)_ (preuve : F01TutoGridPadTest)

Reste : 0

### F02 · COQUILLE 2 · Coquille (AppRoot) : AppRoot.kt (2 graves, 4 gênes)
Couloir : COQUILLE
Fichiers :
- `app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt`
- `app/src/main/java/com/pocketstudio/app/guide/TrackSheet.kt`
- `app/src/main/java/com/pocketstudio/app/guide/GuideNav.kt`
- `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt`
- [x] TUTOA-21 (grave) : Quand je télécharge le kit du tuto, je vois la progression jusqu'au bout puis le nouveau kit, ou un message si ça échoue. (preuve : F02KitProgressToTheEndTest)
- [x] TUTOA-47 (grave) : Quand le guide me fait changer le son de la mélodie, il ouvre la feuille de la piste Mélodie et mon choix va sur elle. (preuve : F02MelodySoundTest)
- [x] TUTOA-61 (gêne) : Quand je lance un tuto alors qu'un autre est en cours, l'appli me prévient et me dit quel projet a un tuto. _(reste : le Toast au lancement)_ (preuve : F02TutoUnderWayToastTest)
- [x] TUTOB-57 (gêne) : Quand je touche Montre-moi, je vois le doigt aller sur le bon réglage ou bouton. _(reste : tutoPlace)_ (preuve : F02ShowMeFingerPlaceTest)
- [x] DIALOG-07 (gêne) : Quand j'ouvre la boîte d'effets d'une piste, elle est vide tant que je n'ai rien posé (aucune « Pompe » ajoutée d'office). _(reste)_ (preuve : F02EffectsBoxEmptyTest)
- [x] TUTOA-24 (gêne) : Quand le chapitre 2 annonce un kit, j'ai le kit entier annoncé, pas quatre pads seulement. _(reste : RhythmViewModel.loadTutoKit)_ (preuve : F02TutoKitWholeTest)

Reste : 0

### F03 · COQUILLE 3 · Coquille (AppRoot) : AppRoot.kt (6 gênes)
Couloir : COQUILLE
Fichiers :
- `app/src/main/java/com/pocketstudio/app/padlive/PadLiveRoute.kt`
- `app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt`
- [x] LP-33 (gêne) : Quand je reviens vers Pad Live, je retrouve Pad Live, pas le studio. (preuve : C08CoquilleTest)
- [x] CMA-58 (gêne) : Quand je touche « Aller au Build-up », l'en-tête montre le Build-up. (preuve : C07CoquilleBackTest)
- [x] CMA-80 (gêne) : Quand je fais Retour depuis Réglages, je reviens sur l'écran d'où je venais. (preuve : C07CoquilleBackTest)
- [x] DIALOG-46 (gêne) : Quand j'ouvre Mes projets depuis le studio puis touche ←, je reviens dans mon morceau et la musique ne s'arrête pas sans le dire. (preuve : C07CoquilleBackTest)
- [x] DIALOG-80 (gêne) : Quand j'ai choisi une ambiance joyeuse, la gamme annoncée et le clavier vont avec. (preuve : ScaleWordTest)
- [x] SEA-03 (gêne) : Quand je crée une partie en copiant B, le message dit « copie de la partie B ». (preuve : C08CoquilleTest)

Reste : 0

### F04 · COQUILLE 4 · Coquille (AppRoot) : AppRoot.kt (6 gênes)
Couloir : COQUILLE
Fichiers :
- `app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt`
- [x] SEA-04 (gêne) : Quand un bandeau de confirmation apparaît, il ne cache pas les blocs ni le bas du contenu et disparaît seul ou au changement d'onglet. (preuve : C09ShellTest, 2026-12-11)
- [x] SEA-19 (gêne) : Quand je regarde mes pistes, leurs noms sont ceux de ma chanson, l'octave affichée correspond aux touches et le pourcentage du Guide ne bouge pas tout seul. (preuve : Coquille4TrackNamesTest, SeaROctaveKeysTest, Coquille4GuidePercentTest, 2026-12-11)
- [x] SEA-38 (gêne) : Quand je choisis un nouveau son pour la mélodie, je l'entends tout de suite. (preuve : SeaRNewSoundHeardTest)
- [x] SEA-40 (gêne) : Quand je veux écouter la batterie seule en boucle, le bouton est à portée du pouce et répond. (preuve : C09ShellTest)
- [ ] SEA-52 (gêne) : Quand le téléphone est déplié, la Timeline prend la place gagnée : plus de morceau ou des pistes plus hautes, sans transport en double ni bande vide. (bloqué : TimelineScreen.kt:320 hors couloir ; correction prête sur eq/l33-f04 00ed4518, fichier tenu par MORCEAU-7)
- [x] SEA-87 (gêne) : Quand je vois « G 30 », « D 45 », « FX » sur les pads, une aide me dit ce que ça veut dire. (preuve : SeaRPadBadgesHelpTest)

Reste : 3

### F05 · COQUILLE 5 · Coquille (AppRoot) : AppRoot.kt (1 gêne)
Couloir : COQUILLE
Fichiers :
- `app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt`
- [x] SONS-87 (gêne) : Quand je touche Retour sur la feuille des pas, elle se ferme et je reste dans le Rythme. (preuve : DropdownBackFirstTest)

Reste : 0

### F06 · TUTO 1 · Tuto : TutoPanel.kt (2 graves, 4 gênes)
Couloir : TUTO
Fichiers :
- `project-model/src/main/resources/i18n/*/tuto*.json`
- `project-model/src/main/kotlin/com/pocketstudio/model/tuto/TutoChecks.kt`
- `app/src/main/java/com/pocketstudio/app/tuto/TutoController.kt`
- `app/src/main/java/com/pocketstudio/app/tuto/TutoPanel.kt`
- `project-model/src/main/kotlin/com/pocketstudio/model/tuto/TutoCourse.kt`
- `app/src/main/java/com/pocketstudio/app/tuto/TutoReadability.kt`
- [x] CMA-47 (grave) : Dans l'étape des courbes, le tuto parle de parties qui existent et valide quand j'ai dessiné la courbe. (preuve : F06CurveModeTest)
- [x] SONS-49 (grave) : Quand le tuto demande un Am7 en mesure 3, les pointillés forment un Am7 et mon Am7 compte. _(tenté par L01-TUTO ; reste TutoKind.kt)_ (preuve : F06Am7VoicingTest)
- [x] TUTOA-11 (gêne) : Quand un chapitre me dit « Bravo », je le vois coché dans la liste des chapitres, ou on me dit quelle écoute manque. _(tenté par L28-TUTO-2, à constater)_ (preuve : L28Tuto2ChapterListTest)
- [ ] TUTOB-32 (gêne) : Quand je choisis un style à 132 BPM, je vois mon projet à 132. _(voulu (FAR_TEMPO) : à confirmer puis fermer)_ (en attente : lot TUTO-7, Tuto7Tutob32TempoTest)
- [x] SONS-83 (gêne) : Quand le tuto me dit combien de cases il reste, je lis ce texte sans qu'un bandeau le cache. _(tenté par L28-TUTO-2, à constater)_ (preuve : L28Tuto2GridCountTest)
- [x] TUTOA-16 (gêne) : Quand la carte du kit ou une bannière s'affiche, je vois le bouton de téléchargement, « Plus tard » et la carte du dessous en entier. (preuve : F06KitWholeTest)

Reste : 1

### F07 · ACCUEIL 1 · Accueil et projets : LaunchChoice.kt (1 grave, 5 gênes)
Couloir : ACCUEIL
Fichiers :
- `app/src/main/java/com/pocketstudio/app/projects/ProjectsScreen.kt`
- `app/src/main/java/com/pocketstudio/app/projects/ProjectsViewModel.kt`
- `app/src/main/java/com/pocketstudio/app/onboarding/LaunchChoice.kt`
- `app/src/main/java/com/pocketstudio/app/onboarding/Welcome.kt`
- `app/src/main/java/com/pocketstudio/app/projects/NewProjectPage.kt`
- [x] DIALOG-47 (grave) : Quand j'ouvre Mes projets, tous mes projets y sont, y compris celui que l'accueil dit sauvegardé. (preuve : F07KeptStarterTest)
- [x] SEA-18 (gêne) : Quand une séparation Remix tourne, je vois sa progression sur l'accueil et sur Mon morceau, et je la retrouve en un toucher. (preuve : SeparationProgressLinkTest)
- [x] SEA-28 (gêne) : Quand j'ai déjà un projet, « Écouter une démo » reste visible sur l'accueil. (preuve : F07HomeTest)
- [ ] SEA-75 (gêne) : Quand j'ouvre l'accueil, la carte « Continuer » montre le nom de mon projet, sa phrase d'aide entière, et rien n'est caché sous la barre du bas. (partiel : Accueil1HomeLayoutTest, F07HomeTest ; manque « rien sous la vraie barre du bas »)
- [x] SEA-76 (gêne) : Quand j'ai un tuto en cours, l'accueil me propose « Reprendre le tuto : chapitre N ». (preuve : Accueil1HomeTest, Coquille4ResumeTutoTest, 2026-12-11)
- [ ] SEA-77 (gêne) : Quand je touche « un style en une touche », le morceau se crée et joue sans quatre écrans de choix. (partiel : Accueil1OneTouchTest ; manque « le morceau joue » et le parcours du premier lancement)

Reste : 3

### F08 · BARRE 1 · Barre du haut et lecture : AppSpaces.kt (3 graves, 3 gênes)
Couloir : BARRE
Fichiers :
- `app/src/main/java/com/pocketstudio/app/ui/AppSpaces.kt`
- `app/src/main/java/com/pocketstudio/app/ui/ModeChoice.kt`
- `app/src/main/java/com/pocketstudio/app/ui/PlayStrip.kt`
- `app/src/main/java/com/pocketstudio/app/ui/TopBar.kt`
- [x] LP-68 (grave) : Quand j'ouvre Plus, la liste commence en haut et changer de mode demande une confirmation. (preuve : F08PlusOpensAtTopTest, 2026-12-11)
- [x] DIALOG-18 (grave) : Quand l'appli me demande « Simple ou Pro ? », je touche l'une ou l'autre carte du pouce, téléphone tenu d'une main. (preuve : F08ModeStepThumbWideTest)
- [x] SEA-26 (grave) : Quand j'enlève la boucle ou que je touche Lecture pour écouter mon morceau, j'entends tout le morceau, pas l'intro en boucle. (preuve : SelfLoopEndsAtStopTest)
- [x] DIALOG-69 (gêne) : Quand j'ouvre les réglages d'une piste en Simple, j'y trouve « Renommer ». (preuve : Barre1SimpleTrackRenameTest, Coquille3RenameTest, 2026-12-11)
- [x] LP-61 (gêne) : Quand j'ouvre Plus ou Mes projets, je trouve « Mes exports » tout de suite. (preuve : F07MyExportsTest)
- [x] LP-77 (gêne) : Quand j'ouvre le guide de ma chanson depuis Plus, je vois le texte du guide. (preuve : Barre1GuideTextTest, 2026-12-11)

Reste : 3

### F09 · EXPORT 1 · Export et partage : ShareSheet.kt (3 graves, 3 gênes)
Couloir : EXPORT
Fichiers :
- `app/src/main/java/com/pocketstudio/app/export/ShareSheet.kt`
- `app/src/main/java/com/pocketstudio/app/export/MyExports.kt`
- `app/src/main/java/com/pocketstudio/app/export/ShareSongUi.kt`
- `app/src/main/java/com/pocketstudio/app/export/ExportCheck.kt`
- `app/src/main/java/com/pocketstudio/app/export/ExportOptions.kt`
- `app/src/main/java/com/pocketstudio/app/export/ExportService.kt`
- [x] SEA-61 (grave) : Quand je partage depuis le haut, le fichier a la longueur et le format réglés dans Mix.
- [x] SEA-65 (grave) : Quand j'ouvre Mes exports après avoir exporté, mes fichiers sont là (ou « aucun fichier » s'il n'y en a pas).
- [x] DIALOG-65 (grave) : Quand je partage mon morceau, mon projet garde son nom et le chapitre du tuto ne se dit pas fini à tort.
- [x] CMA-91 (gêne) : La liste des pistes muettes cite toutes celles que j'ai coupées.
- [x] CMA-65 (gêne) : Quand j'exporte tout le morceau, mon fondu « Aucun » est gardé.
- [x] SEA-54 (gêne) : Quand j'exporte une boucle d'une mesure, elle est prête en quelques secondes.

Reste : 0

### F10 · BIBLIO 1 · Bibliothèque de sons : LibraryScreen.kt (2 graves, 4 gênes)
Couloir : BIBLIO
Fichiers :
- `app/src/main/java/com/pocketstudio/app/library/LibraryScreen.kt`
- `app/src/main/java/com/pocketstudio/app/library/SoundShelfBrowser.kt`
- `app/src/main/java/com/pocketstudio/app/library/SoundLibraryViewModel.kt`
- `app/src/main/java/com/pocketstudio/app/sounds/SoundBrowser.kt`
- [x] DIALOG-16 (grave) : Quand je touche un son de la bibliothèque, je l'entends tout de suite et la liste ne saute pas.
- [x] DIALOG-17 (grave) : Quand je pose un son de la liste Fête sur un pad, le pad le joue (pas de « Ce son n'a pas pu être lu »).
- [x] DIALOG-15 (gêne) : Quand je glisse sur les onglets de familles de sons, la liste défile sans changer d'onglet.
- [x] DIALOG-14 (gêne) : Quand j'ouvre un dossier de sons en grande police ou sur tablette, chaque nom de son se lit sans être coupé au milieu d'un mot.
- [x] DIALOG-78 (gêne) : Quand je cherche « keman » dans les sons du synthé, je trouve les cordes.
- [x] DIALOG-81 (gêne) : Quand je choisis un son en mode Simple, les noms sont en mots de tous les jours, sans jargon.

Reste : 0

### F11 · ASSISTANT 1 · Assistant de départ : WizardScreen.kt (2 graves, 4 gênes)
Couloir : ASSISTANT
Fichiers :
- `app/src/main/java/com/pocketstudio/app/library/WizardScreen.kt`
- `project-model/src/main/kotlin/com/pocketstudio/model/StarterWizard.kt`
- [x] DIALOG-123 (grave) : Quand je cherche Techno dans l'assistant d'une main, la liste descend et je peux l'ouvrir. (preuve : F11WizardTest)
- [x] DIALOG-125 (grave) : Quand je crée un morceau après le téléchargement des sons du style, il utilise ces sons (pas de « n'ont pas pu être lus »). (preuve : Dialog125DownloadedStyleSoundsTest)
- [ ] DIALOG-113 (gêne) : Quand je vois les 16 cases de rythme dans l'assistant, je peux les toucher, ou un texte dit que c'est un aperçu. (bloqué : WizardScreen.kt:600 PatternPreview (aussi :441, :787), clé neuve en 14 langues ; fichier tenu par ACCUEIL-ASSISTANT-1)
- [x] DIALOG-114 (gêne) : Quand je touche Retour à l'étape 5 de l'assistant, je reviens à l'étape 4. (preuve : F11WizardTest)
- [x] DIALOG-118 (gêne) : Quand je choisis la forme « Court », le morceau créé a exactement les parties annoncées, nommées dans ma langue. (preuve : AcidAssist1WizardShortTest, 2026-12-11)
- [x] DIALOG-120 (gêne) : Quand les sons du style se téléchargent, je vois l'avancement ou une erreur, avec un bouton Annuler. (preuve : F11WizardTest)

Reste : 2

### F12 · LIVE 1 · Live : LiveScreen.kt (3 graves, 1 gêne)
Couloir : LIVE
Fichiers :
- `app/src/main/java/com/pocketstudio/app/live/LiveScreen.kt`
- `project-model/src/main/kotlin/com/pocketstudio/model/Live.kt`
- `app/src/main/java/com/pocketstudio/app/live/LiveCellMenu.kt`
- [x] CMA-102 (grave) : Quand je lance un bout de voix depuis le Live, je l'entends. (preuve : F12LiveTest)
- [x] LP-16 (grave) : Quand je lance une case Remix, seule ma case passe à « joue » ; les cases vides restent « vide » et la colonne n'est pas coupée d'office. (preuve : F12LiveTest)
- [x] LP-22 (grave) : Quand je touche « Annuler » sur ma prise du Live, l'appli me demande confirmation avant d'effacer la piste Pads live. (preuve : F12LiveTest)
- [x] CMA-103 (gêne) : Quand je lance REC, la grille ne bouge pas et le pad sous mon doigt se lance. (preuve : F12DLiveTest)

Reste : 0

### F13 · MIXEUR 1 · Mix : AutomationCard.kt (2 graves, 4 gênes)
Couloir : MIXEUR
Fichiers :
- `app/src/main/java/com/pocketstudio/app/mixer/MixerScreen.kt`
- `app/src/main/java/com/pocketstudio/app/mixer/SimpleMix.kt`
- `app/src/main/java/com/pocketstudio/app/mixer/AutomationCard.kt`
- [x] SEA-60 (grave) : Quand je viens d'exporter sans rien changer, je vois « Prêt à partager » et Annuler ne défait pas le choix de cible fait avant l'export. (preuve : ExportFreshTargetKeptTest)
- [x] CMA-75 (grave) : Un petit glissé sur un curseur du Mix simple le règle d'un pas, sans zone morte ni saut. (preuve : F13SimpleFaderStepTest)
- [x] CMA-49 (gêne) : Quand je glisse vers le haut sur la courbe, la page défile sans changer la courbe. (preuve : F13CurveScrollTest)
- [x] CMA-54 (gêne) : Pendant la lecture, « Montrer le réglage » montre le Cutoff qui suit la courbe. (preuve : C06PlayedCutoffTest)
- [ ] CMA-62 (gêne) : La courbe de la partie Break montre ses 8 mesures. (bloqué : project-model/.../Automation.kt:312 (STEPS = 64) et engine/src/main/cpp/core/Engine.h:348 (kSteps = 64))
- [x] DIALOG-02 (gêne) : Quand je choisis une courbe à automatiser, la piste et le réglage portent les mêmes noms que dans le tuto (ex. « Acid 303 » › « Cutoff »). (preuve : F13PickerNamesTest)

Reste : 1

### F14 · MORCEAU 1 · Morceau, parties, timeline : SessionScreen.kt (5 graves, 1 gêne)
Couloir : MORCEAU
Fichiers :
- `app/src/main/java/com/pocketstudio/app/session/SessionScreen.kt`
- `app/src/main/java/com/pocketstudio/app/session/SongChords.kt`
- `app/src/main/java/com/pocketstudio/app/session/TimelineScreen.kt`
- `app/src/main/java/com/pocketstudio/app/ui/PartHeader.kt`
- `app/src/main/java/com/pocketstudio/app/session/PartSheet.kt`
- [x] SEA-01 (grave) : Quand j'ajoute une partie avec un bouton « + », la liste ne saute pas : le bouton suivant reste sous mon doigt et j'ajoute toutes les parties dans l'ordre sans glisser. (preuve : F14AddPartsInARowTest)
- [x] SEA-05 (grave) : Quand la lecture tourne sur un bloc, « Stop » l'arrête et « Lecture » repart, même après un déplacement de bloc. (preuve : F14StopAfterSceneMoveTest)
- [x] DIALOG-71 (grave) : Quand j'applique une suite d'accords au morceau, la carte des accords montre la nouvelle suite. (preuve : C04ChordCardShowsNewSuiteTest)
- [x] LP-60 (grave) : Quand j'ai enregistré une prise de pads, son clip dans Structure montre la forme d'onde et sa case du Live n'est pas vide. (preuve : LotALp60Test)
- [x] DIALOG-34 (grave) : Quand j'ajoute une partie, le morceau garde toutes ses parties d'avant dans le même ordre. (preuve : F14NewPartKeepsTheSongTest)
- [x] DIALOG-37 (gêne) : Quand je change la longueur d'une partie, le champ fait la même chose pour chaque partie et rien n'apparaît sans explication. (preuve : F14TypedLengthTest)

Reste : 0

### F15 · PADLIVE 1 · Pads live : Challenge.kt (3 graves, 3 gênes)
Couloir : PADLIVE
Fichiers :
- `app/src/main/java/com/pocketstudio/app/padlive/PadLivePages.kt`
- `app/src/main/java/com/pocketstudio/app/padlive/PadLiveScreen.kt`
- `app/src/main/java/com/pocketstudio/app/padlive/PlayedTake.kt`
- `app/src/main/java/com/pocketstudio/app/padlive/PadLiveController.kt`
- `app/src/main/java/com/pocketstudio/app/padlive/Challenge.kt`
- [x] LP-46 (grave) : Quand je change de pack, un bouton Annuler visible me rend mes pads d'avant. (preuve : F15PackUndoTest)
- [x] LP-39 (grave) : Quand je touche Annuler dans Pad Live juste après une prise, l'appli me dit ce qui sera effacé et me demande confirmation. (preuve : F15TakeUndoConfirmTest)
- [x] LP-36 (grave) : Quand j'arme l'enregistrement et tape un pad, la prise démarre (ou un mot me dit d'appuyer sur Jouer). (preuve : F15TakeHintTest)
- [x] LP-03 (gêne) : Quand le pack ajoute les pads qui manquaient au défi, le défi démarre sans que je doive le fermer et le rouvrir. (preuve : F15ChallengePackTest)
- [x] LP-35 (gêne) : Quand je rate un défi, je vois quel pad ou quel moment était faux. (preuve : F15bMissedHitTest)
- [x] LP-41 (gêne) : Quand c'est mon tour dans un défi, le pad à taper s'allume ou un repère avance au rythme. (preuve : F15bYourTurnCueTest)

Reste : 0

### F16 · ACID-MIDI 1 · Acid et MIDI : AcidScreen.kt (2 graves, 4 gênes)
Couloir : ACID-MIDI
Fichiers :
- `app/src/main/java/com/pocketstudio/app/acid/AcidScreen.kt`
- `app/src/main/java/com/pocketstudio/app/midi/MidiScreen.kt`
- `project-model/src/main/kotlin/com/pocketstudio/model/NoteNames.kt`
- `app/src/main/java/com/pocketstudio/app/midi/ControllerLegend.kt`
- `app/src/main/java/com/pocketstudio/app/midi/KnobPages.kt`
- `app/src/main/java/com/pocketstudio/app/midi/MidiViewModel.kt`
- [x] SONS-21 (grave) : Quand la tonalité du morceau est F ou A, la 303 part de cette note et « Génère » donne des notes de cette tonalité. (preuve : LotASons21Test)
- [x] LP-62 (grave) : Quand je veux importer un fichier MIDI, je trouve un bouton « Importer un MIDI ». (preuve : F16MidiImportTest)
- [ ] CMA-27 (gêne) : Quand je touche une case de la 303, sa note change. (lot ouvert : ACID-REMIX-1)
- [ ] SONS-01 (gêne) : Quand le tuto me demande un B♭ (ou Si♭), je vois exactement ce nom sur la touche du clavier de la 303. (partiel : AcidAssist1NoteNameTest ; seuls deux textes de tuto_techno.json sont vérifiés, pas acid_techno, jungle, drill)
- [x] LP-63 (gêne) : Quand je change le réglage du bouton 1, le tableau de la page MIDI montre le nouveau réglage. (preuve : RestesPadliveKnobLegendTest, 2026-12-11)
- [x] LP-64 (gêne) : Quand mon appareil ne gère pas le MIDI, la page le dit clairement une seule fois et les réglages MIDI sont grisés. (preuve : AcidAssist1MidiTest, 2026-12-11)

Reste : 4

### F17 · SYNTH 1 · Piano roll, synthé, enregistrement : PianoRoll.kt (6 graves)
Couloir : SYNTH
Fichiers :
- `app/src/main/java/com/pocketstudio/app/record/RecordBar.kt`
- `app/src/main/java/com/pocketstudio/app/synth/SynthScreen.kt`
- `app/src/main/java/com/pocketstudio/app/synth/PianoRoll.kt`
- `app/src/main/java/com/pocketstudio/app/synth/ScaleKeys.kt`
- [x] CMA-39 (grave) : Ma mélodie enregistrée joue le son que j'ai choisi pour la mélodie (Marimba), pas un piano. (preuve : LotACma39Test)
- [x] SONS-15 (grave) : Quand je tire le bord droit d'une note, elle s'allonge au lieu de se déplacer. (preuve : F17RollGesturesTest)
- [x] SONS-33 (grave) : Quand je glisse en mode Draw, une note de la longueur du glissé se pose et sonne. (preuve : F17RollGesturesTest)
- [x] SONS-44 (grave) : Quand je colle 5 notes, j'en ai 5 de plus et aucune note n'est effacée sans prévenir. (preuve : F17RollGesturesTest)
- [x] SONS-64 (grave) : Quand je tire une note longue sur la cible pointillée, la note s'allonge au lieu de faire défiler, et une note courte ne suffit pas. (preuve : P01CLongNoteLengthTest)
- [ ] SONS-38 (grave) : Quand je veux une tonalité (ex. la mineur, A dorien), je trouve où la régler, la gamme est surlignée et les accords la suivent ; le tuto me dit où c'est. (en attente : écran vert sur l'intégration (F17ScaleKeyTest) ; tuto : lot TUTO-7, Tuto7Sons38KeyStepSaysWhereTest)

Reste : 1

### F18 · SYNTH 2 · Piano roll, synthé, enregistrement : RecordBar.kt (2 graves, 4 gênes)
Couloir : SYNTH
Fichiers :
- `app/src/main/java/com/pocketstudio/app/synth/TakeLoop.kt`
- `app/src/main/java/com/pocketstudio/app/record/RecordBar.kt`
- `app/src/main/java/com/pocketstudio/app/synth/SynthScreen.kt`
- `app/src/main/java/com/pocketstudio/app/synth/TrackAdd.kt`
- `app/src/main/java/com/pocketstudio/app/synth/ChordPads.kt`
- `app/src/main/java/com/pocketstudio/app/synth/PianoRoll.kt`
- `app/src/main/java/com/pocketstudio/app/synth/FloatingKeyboard.kt`
- [x] SONS-48 (grave) : Quand j'enregistre ma mélodie et que je joue des touches, mes notes sont gardées ; le bouton ne bouge pas sous mon doigt et le clavier reste visible avec le bouton d'enregistrement. (preuve : F18MelodyTakeTest)
- [x] DIALOG-101 (grave) : Quand j'ajoute une piste mélodie « dans la tonalité du morceau », ma gamme ne change pas. (preuve : C01KeyKeptTest)
- [x] SONS-56 (gêne) : Pendant une prise, je peux annuler ce que je viens de jouer. (preuve : C01UndoLastNoteTest)
- [x] SONS-77 (gêne) : Quand j'annule une prise micro, aucune piste vide ne reste. (preuve : C01MicCancelTest)
- [x] SONS-29 (gêne) : Quand le tuto montre l'accord pointillé de la mesure 2, il est au même temps qu'en mesure 1 et mon toucher ne pose pas d'accord parasite. (preuve : Sons29NoStrayChordTest)
- [ ] SONS-28 (gêne) : Quand je lis l'étiquette d'octave, elle correspond aux touches affichées. (en attente : lot paquet-13, Synth6OctaveTest)

Reste : 1

### F19 · PISTES 1 · Pistes audio : AudioTracksScreen.kt (1 grave, 5 gênes)
Couloir : PISTES
Fichiers :
- `app/src/main/java/com/pocketstudio/app/audiotracks/AudioTracksScreen.kt`
- [x] DIALOG-131 (grave) : Quand j'enregistre ma mélodie, aucune demande de notifications ne coupe la prise et la piste garde le son choisi. (preuve : C02MelodySoundTest)
- [x] CMA-85 (gêne) : Quand je choisis une prise, elle ne se lance pas toute seule et les boutons ne changent pas de place. (preuve : F19TakePickerTest)
- [x] CMA-86 (gêne) : Quand je touche la piste « Voix », c'est son écran qui s'ouvre. (preuve : C02ShownTrackTest)
- [x] CMA-87 (gêne) : Mes deux pistes de voix ont des noms différents et « Changer le son » n'est pas proposé pour un enregistrement micro. (preuve : C02VoiceTrackTest)
- [x] CMA-89 (gêne) : Quand je touche le bouton d'enregistrement, l'enregistrement démarre (la page ne bouge pas sous mon doigt). (preuve : Cma89RecordStaysPutTest)
- [x] CMA-92 (gêne) : Quand je choisis une prise pendant la lecture du morceau entier, la lecture continue sur tout le morceau. (preuve : Cma92TakeKeepsSongTest)

Reste : 0

### F20 · DECOUPE 1 · Découpe : CutScreen.kt (2 graves, 4 gênes)
Couloir : DECOUPE
Fichiers :
- `app/src/main/java/com/pocketstudio/app/remix/CutScreen.kt`
- `project-model/src/main/kotlin/com/pocketstudio/model/History.kt`
- [x] CMA-04 (grave) : Quand je tire la fin du bout, seule la fin bouge et « Écouter le bout » annonce la nouvelle durée. (preuve : CutF20bSpanEndTest)
- [x] CMA-13 (grave) : Quand j'annule sur Découper, seul mon dernier réglage du bout est annulé, pas l'import de la chanson. (preuve : CutUndoKeepsSongTest)
- [x] CMA-03 (gêne) : Quand je découpe d'une main (pouce gauche), j'atteins les outils, les poignées, les morceaux, la minicarte et « + » sans faire défiler. (preuve : CutF20bThumbTest)
- [x] CMA-05 (gêne) : Quand j'envoie un bout sur les pads, le message « … est sur le pad live 1 » part seul sans pousser ni couvrir les boutons. (preuve : CutStaleMessageTest)
- [x] CMA-06 (gêne) : Quand j'envoie un bout sur une piste, les puces Voix/Batterie restent et les 4 boutons d'envoi gardent leur nom. (preuve : CutF20bSendKeepsTest)
- [x] CMA-10 (gêne) : Quand j'ai choisi des morceaux, je vois comment en retirer un (bouton « Retirer » ou retoucher le morceau). (preuve : Cma10UnchooseTest)

Reste : 0

### F21 · REMIX 1 · Remix : RemixFromHome.kt (2 graves, 4 gênes)
Couloir : REMIX
Fichiers :
- `app/src/main/java/com/pocketstudio/app/remix/RemixScreen.kt`
- `app/src/main/java/com/pocketstudio/app/remix/StemBoardRouter.kt`
- `app/src/main/java/com/pocketstudio/app/remix/SongImportSheet.kt`
- `app/src/main/java/com/pocketstudio/app/remix/RemixFromHome.kt`
- `app/src/main/java/com/pocketstudio/app/remix/SeparationJob.kt`
- [x] CMA-08 (grave) : Quand je reviens du Remix après avoir posé 2 bouts dans la chanson, je ne lis pas « Ta chanson est vide ». (preuve : F21SongNotEmptyAfterRemixTest)
- [ ] DIALOG-73 (grave) : Quand je touche « Annuler » dans l'import d'une chanson, rien n'est ajouté et je reste là où j'étais. (lot ouvert : ACID-REMIX-1)
- [x] CMA-09 (gêne) : Depuis Ma chanson, je vois un bouton qui me ramène au Remix en cours. (preuve : F53cBackToRemixTest)
- [x] DIALOG-52 (gêne) : Quand je choisis où mettre ma chanson, le choix recommandé est à portée du pouce. (preuve : F21RecommendedAtThumbTest)
- [x] DIALOG-53 (gêne) : Quand j'annule la séparation, elle s'arrête tout de suite et l'écran dit « annulé ». (preuve : F21CancelSaysCancelledTest)
- [ ] DIALOG-55 (gêne) : Quand je veux réutiliser une chanson déjà séparée, le bouton « Utiliser cette chanson » est à portée du pouce. (lot ouvert : ACID-REMIX-1)

Reste : 2

### F22 · RYTHME 1 · Rythme : RhythmScreen.kt (2 graves, 4 gênes)
Couloir : RYTHME
Fichiers :
- `app/src/main/java/com/pocketstudio/app/rhythm/RhythmScreen.kt`
- [ ] DIALOG-58 (grave) : Quand je pose un Roll ×4 sur un coup de charley existant, il est accepté. (en attente : lot TUTO-7, Tuto7Dialog58RollOnLastHatTest)
- [x] TUTOA-53 (grave) : Quand je touche une case de la 2e rangée, la grille ne saute pas et j'allume bien cette case. (preuve : F22GridStillTest)
- [ ] SONS-18 (gêne) : Quand je glisse le doigt sur la grille des pas, les cases se remplissent, et le lecteur d'écran dit le nom et l'état de chaque case. (en attente : lot RYTHME-3, Rythme3Sons18Test)
- [x] SONS-19 (gêne) : Quand je joue un pad pendant la lecture, la grille ne bouge pas sous mon doigt. (preuve : F22GridStillTest)
- [x] SONS-22 (gêne) : Quand je choisis la caisse, la grille des pas reste en place et visible au-dessus du Guide. (preuve : F22GridStillTest)
- [ ] SONS-79 (gêne) : Quand le bandeau « C'est fait : garder ce son / annuler » a servi, il part seul et ne cache pas les cases. (en attente : lot RYTHME-3, Rythme3Sons79Test)

Reste : 3

### F23 · TUTO 2 · Tuto : TutoKind.kt (2 gênes)
Couloir : TUTO
Fichiers :
- `project-model/src/main/kotlin/com/pocketstudio/model/tuto/TutoKind.kt`
- `project-model/src/main/kotlin/com/pocketstudio/model/tuto/TutoCourse.kt`
- `project-model/src/main/kotlin/com/pocketstudio/model/tuto/TutoChecks.kt`
- `project-model/src/main/resources/tutos/detroit.json`
- [x] TUTOB-66 (gêne) : Quand l'étape me demande des coups, je vois combien et où, et elle ne se valide pas dès le premier. _(reste : pointillés de variation (TutoKind))_ (preuve : L30Tuto2HowManyHitsTest)
- [x] TUTOB-33 (gêne) : Quand je finis une partie, le message dit les instruments qui jouent vraiment. _(reste A (tutos/detroit.json))_ (preuve : L30TutoPartSaysWhatPlaysTest)

Reste : 0

### F24 · ACCUEIL 2 · Accueil et projets : LaunchChoice.kt (6 gênes)
Couloir : ACCUEIL
Fichiers :
- `app/src/main/java/com/pocketstudio/app/onboarding/LaunchChoice.kt`
- `app/src/main/java/com/pocketstudio/app/projects/CurrentProject.kt`
- `app/src/main/java/com/pocketstudio/app/onboarding/Welcome.kt`
- `app/src/main/java/com/pocketstudio/app/projects/NewProjectPage.kt`
- [x] SEA-78 (gêne) : Quand je cherche un jeu sur l'accueil, je vois une carte Défis avec son icône. (preuve : F24HomeTest)
- [x] SEA-80 (gêne) : Quand je touche Continuer, je reviens sur la piste et la vue où j'étais. (preuve : C04ContinueKeepsTabTest)
- [x] DIALOG-109 (gêne) : Quand je choisis « enregistrer ma voix » à l'accueil, je peux enregistrer un couplet entier sans construire la structure avant. (preuve : F24HomeTest)
- [x] DIALOG-30 (gêne) : Quand je choisis Pro pour un nouveau morceau abandonné, la carte « Continuer » de mon ancien projet garde son mode. (preuve : F24HomeTest)
- [x] DIALOG-31 (gêne) : Quand j'écoute une démo puis quitte la liste, la démo s'arrête. (preuve : F25NewSongTest)
- [x] DIALOG-32 (gêne) : Quand je crée un deuxième morceau, l'appli ne me redemande pas « Simple ou Pro ? ». (preuve : F25NewSongTest)

Reste : 0

### F25 · ACCUEIL 3 · Accueil et projets : ProjectsScreen.kt (3 gênes)
Couloir : ACCUEIL
Fichiers :
- `app/src/main/java/com/pocketstudio/app/projects/NewProjectPage.kt`
- `app/src/main/java/com/pocketstudio/app/projects/ProjectsScreen.kt`
- `app/src/main/java/com/pocketstudio/app/ui/NameField.kt`
- [x] DIALOG-33 (gêne) : Quand je touche une démo dans « Nouveau morceau », elle s'ouvre (pas seulement l'écoute). (preuve : F25NewSongTest)
- [x] DIALOG-42 (gêne) : Quand je supprime un projet depuis mon projet, je reviens à un écran logique (Mes projets), pas à l'accueil. (preuve : F25NewSongTest)
- [ ] DIALOG-43 (gêne) : Quand j'ouvre « Renommer » depuis Mes projets, je peux taper le nom tout de suite. (en attente : lot ACCUEIL-ASSISTANT-1, AccueilAssistant1RenameTest)

Reste : 1

### F26 · BARRE 2 · Barre du haut et lecture : ModeChoice.kt (6 gênes)
Couloir : BARRE
Fichiers :
- `app/src/main/java/com/pocketstudio/app/ui/ModeChoice.kt`
- `app/src/main/java/com/pocketstudio/app/ui/AppSpaces.kt`
- `app/src/main/java/com/pocketstudio/app/ui/PlayStrip.kt`
- `app/src/main/java/com/pocketstudio/app/ui/ThumbBar.kt`
- [ ] DIALOG-19 (gêne) : Quand j'utilise TalkBack au début, j'entends « Retour », « Fermer », « Écouter ce style » et le nom de la poignée du panneau. (bloqué : vert en partie (Barre5TalkBackNamesTest) ; reste WizardScreen.kt:355 « Écouter ce style » et FloatingKeyboard.kt:103 (poignée))
- [ ] DIALOG-24 (gêne) : Quand je passe de Simple à Pro, chaque piste garde le même nom. (à faire : DefaultNames.kt:128 et I18n.kt:240 : aucun test, voir lots suivants)
- [ ] DIALOG-25 (gêne) : Quand je passe d'un mode à l'autre, la progression du même projet affiche le même pourcentage. (à faire : GuideAnalyzer.kt:75 et GuideViewModel.kt:462 : aucun test, voir lots suivants)
- [x] DIALOG-41 (gêne) : Quand je touche « Jouer à partir d'ici » pendant la lecture, la lecture saute à cette partie (ou l'écran dit qu'elle attend la fin de la partie). (preuve : Barre5PlayPositionTest, 2026-12-11)
- [x] SEA-24 (gêne) : Quand le morceau arrive à la fin, la lecture s'arrête ou reprend au début, le compteur ne dépasse jamais la dernière mesure. (preuve : Barre5PlayPositionTest, 2026-12-11)
- [x] SEA-31 (gêne) : Quand j'ouvre le choix de partie ou de position, chaque partie a un repère visuel (lettre, couleur) et la liste se comprend sans tout lire. (preuve : F38BPartMarkTest)

Reste : 5

### F27 · BARRE 3 · Barre du haut et lecture : TempoSheet.kt (6 gênes)
Couloir : BARRE
Fichiers :
- `app/src/main/java/com/pocketstudio/app/ui/PlayStrip.kt`
- `app/src/main/java/com/pocketstudio/app/ui/TempoSheet.kt`
- `app/src/main/java/com/pocketstudio/app/ui/ThumbBar.kt`
- `app/src/main/java/com/pocketstudio/app/ui/TopBar.kt`
- [x] SEA-32 (gêne) : Quand je touche « écouter juste avant le premier grand moment », la lecture part juste avant ce moment, pas de l'intro. (preuve : SeaRListenBeforeDropTest)
- [x] DIALOG-92 (gêne) : Quand je tape 112 sur le pavé du tempo, la feuille ne bouge pas entre deux chiffres. (preuve : Barre5TempoSheetTest, 2026-12-11)
- [x] DIALOG-93 (gêne) : Quand je glisse sur la feuille Tempo, elle défile sans taper de chiffre. (preuve : TempoSheetSwipeScrollsTest)
- [ ] DIALOG-94 (gêne) : Quand le tuto est ouvert, je peux lire les textes de la feuille Tempo. (partiel : Barre5TempoSheetTest ; manque le vrai panneau du tuto (le test le remplace par une boîte))
- [x] DIALOG-98 (gêne) : Quand j'ouvre le menu « Plus » d'une main, j'atteins « Remix » du pouce. (preuve : Barre5RemixThumbTest, 2026-12-11)
- [x] CMA-43 (gêne) : Quand j'annule, l'écran ne bouge pas et la grille reste où elle était. (preuve : Barre5UndoKeepsPlaceTest, 2026-12-11)

Reste : 4

### F28 · BARRE 4 · Barre du haut et lecture : TopBar.kt (6 gênes)
Couloir : BARRE
Fichiers :
- `app/src/main/java/com/pocketstudio/app/ui/TopBar.kt`
- `app/src/main/java/com/pocketstudio/app/ui/PlayStrip.kt`
- [x] CMA-45 (gêne) : Quand j'annule en Mode simple, un petit message me dit ce qui a été annulé. (preuve : C04UndoSaysWhatTest)
- [x] DIALOG-100 (gêne) : Quand je touche « Aide » dans le menu ⋮ pendant le tuto, une aide s'ouvre. (preuve : Barre4HelpInTutoTest, 2026-12-11)
- [x] DIALOG-59 (gêne) : Quand j'ouvre le menu d'une partie (« A ▾ »), je peux la renommer de là, ou « Montre-moi » me mène à l'endroit. (preuve : Tour9RenameFromChipTest, 2026-12-11)
- [ ] DIALOG-61 (gêne) : Quand une étape du tuto demande le Drop, l'écran est sur le Drop. (bloqué : TutoController.kt:300 ; correction sur eq/l33-t01 fe17a28af, tuto tenu par TUTO-7)
- [x] SEA-25 (gêne) : Quand le morceau joue, le compteur du haut avance avec la lecture. (preuve : Barre4PlayStripFollowsTest, 2026-12-11)
- [ ] SEA-42 (gêne) : Quand je veux ouvrir Mes projets depuis un morceau, un bouton à portée du pouce m'y emmène. (bloqué : Simple vert (Barre4ProjectsAtThumbTest) ; Pro : AppRoot.kt:2990, fichier tenu par COQUILLE-5)

Reste : 5

### F29 · BARRE 5 · Barre du haut et lecture : TopBar.kt (2 gênes)
Couloir : BARRE
Fichiers :
- `app/src/main/java/com/pocketstudio/app/ui/TopBar.kt`
- [x] SEA-47 (gêne) : Quand j'annule deux fois de suite, mon deuxième appui annule encore : « Rétablir » ne prend pas la place d'« Annuler ». (preuve : Barre4UndoPlaceTest, 2026-12-11)
- [ ] SONS-73 (gêne) : Quand je touche REC, les choix (micro, clavier, pads) sont toujours dans le même ordre. (à faire : RecordChoice.kt:59-64, aucun test)

Reste : 2

### F30 · EXPORT 2 · Export et partage : ShareSheet.kt (6 gênes)
Couloir : EXPORT
Fichiers :
- `app/src/main/java/com/pocketstudio/app/export/MyExports.kt`
- `app/src/main/java/com/pocketstudio/app/export/ShareSheet.kt`
- `app/src/main/java/com/pocketstudio/app/export/ExportService.kt`
- [x] DIALOG-26 (gêne) : Quand je renvoie un fichier depuis « Mes exports », la feuille de partage et l'envoi portent le nom du fichier, pas « · 1 » ou « · 2 ». (preuve : F30ShareNameTest)
- [x] SEA-57 (gêne) : Quand j'ouvre Mes exports, je vois quelle version est à jour et laquelle date d'avant un changement. (preuve : F30VersionsTest)
- [x] SEA-58 (gêne) : Quand je regarde Mes exports, chaque fichier affiche sa vraie taille. (preuve : F30SizeTest)
- [x] DIALOG-66 (gêne) : Quand j'ouvre Partager pendant qu'un export tourne, l'appli me dit qu'il est en cours et ne lance pas un second export. (preuve : F30ShareRunningTest)
- [x] SEA-14 (gêne) : Quand j'ouvre l'onglet Envoyer, il s'ouvre en haut avec son titre visible. (preuve : F31bShareTabTest)
- [x] SEA-16 (gêne) : Quand j'ouvre Envoyer (Simple ou Pro, grande police), « Autres fichiers », son « ? » et « Envoyer le projet » se lisent en entier, sans être recouverts par les pastilles M4A/WAV. (preuve : F31bShareTabTest)

Reste : 0

### F31 · EXPORT 3 · Export et partage : ShareSheet.kt (6 gênes)
Couloir : EXPORT
Fichiers :
- `app/src/main/java/com/pocketstudio/app/export/ShareSheet.kt`
- `app/src/main/java/com/pocketstudio/app/export/ExportOptions.kt`
- `app/src/main/java/com/pocketstudio/app/export/ExportReport.kt`
- `app/src/main/java/com/pocketstudio/app/export/video/VideoSheet.kt`
- [x] SEA-63 (gêne) : Quand je renomme mon morceau depuis Envoyer, le champ et OK sont à portée du pouce et Retour ne perd pas le nom tapé sans prévenir. (preuve : F31RenameBackTest)
- [x] SEA-64 (gêne) : Quand je touche n'importe où sur le bouton Écouter de l'onglet Envoyer, le morceau joue. (preuve : F31ListenTest)
- [x] SEA-66 (gêne) : Quand je passe de Simple à Pro, le format choisi (M4A) reste le même. (preuve : F31ShareFormatTest)
- [x] SEA-67 (gêne) : Quand je choisis une cible de volume (Club, Streaming…), le texte et le niveau affichés correspondent à cette cible, en Simple comme en Pro. (preuve : F31TargetTest)
- [x] SEA-70 (gêne) : Quand je suis en Simple sur Envoyer, je peux faire défiler jusqu'à « Mes exports ». (preuve : F31bShareTabTest)
- [x] DIALOG-104 (gêne) : Quand je crée la vidéo, je vois un pourcentage et une phrase complète jusqu'à la fin. (preuve : F31bVideoProgressTest)

Reste : 0

### F32 · BIBLIO 2 · Bibliothèque de sons : SoundBrowser.kt (6 gênes)
Couloir : BIBLIO
Fichiers :
- `app/src/main/java/com/pocketstudio/app/sounds/SoundBrowser.kt`
- `app/src/main/java/com/pocketstudio/app/library/SoundShelfBrowser.kt`
- `project-model/src/main/kotlin/com/pocketstudio/model/PackCatalog.kt`
- `app/src/main/java/com/pocketstudio/app/library/LibraryScreen.kt`
- [x] DIALOG-82 (gêne) : Quand je garde un son sous un nouveau nom, la puce de la piste montre ce nom-là. (preuve : C05KeptNameChipTest)
- [ ] DIALOG-83 (gêne) : Quand je touche un son gardé, mes réglages non sauvés ne sont pas écrasés sans me demander. (bloqué : I18n.kt:92 (AREAS) et RhythmViewModel.kt:1543, fichier tenu par COQUILLE-5)
- [ ] DIALOG-84 (gêne) : Quand l'appli dit « touche ☆ sur un son », je vois une ☆ sur chaque tuile. (en attente : lot paquet-13, Biblio2StarHintTest)
- [ ] DIALOG-90 (gêne) : Quand le nom de son que je tape est déjà pris, l'appli propose de remplacer et garde mon nom tapé. (bloqué : I18n.kt:92 (AREAS) et RhythmViewModel.kt:1589, fichier tenu par COQUILLE-5)
- [ ] DIALOG-12 (gêne) : Quand je cherche un son avec le mot courant de ma langue (ex. « alkış » en turc), je trouve le son (ici le clap). (en attente : lot paquet-13, Biblio2SearchTest)
- [ ] DIALOG-13 (gêne) : Quand je tape un mot sans ses lettres spéciales (ex. « cirpma » pour « çırpma »), la recherche trouve quand même le son. (en attente : lot paquet-13, Biblio2SearchTest)

Reste : 5

### F33 · BIBLIO 3 · Bibliothèque de sons : SoundLibrary.kt (1 gêne)
Couloir : BIBLIO
Fichiers :
- `project-model/src/main/kotlin/com/pocketstudio/model/SoundLibrary.kt`
- `project-model/src/main/resources/i18n/*/model.json`
- [x] CMA-99 (gêne) : Les pads gardent le même nom en Mode simple et en Pro. (preuve : EverydayPadWordsTest)

Reste : 0

### F34 · ASSISTANT 2 · Assistant de départ : WizardScreen.kt (2 gênes, 1 détail)
Couloir : ASSISTANT
Fichiers :
- `app/src/main/java/com/pocketstudio/app/library/WizardScreen.kt`
- `project-model/src/main/kotlin/com/pocketstudio/model/StarterWizard.kt`
- `project-model/src/main/kotlin/com/pocketstudio/model/i18n/Reading.kt`
- [ ] DIALOG-126 (gêne) : Quand l'assistant crée le morceau, les pistes et parties portent les noms qu'il annonçait (« Nappe / Accords », une seule ligne « Refrain »). (en attente : lot ACCUEIL-ASSISTANT-1, F34WizardTest ; reste DrumArrangement.kt:170)
- [ ] LP-78 (gêne) : Quand l'assistant annonce un kit 909 et des effets, je les retrouve dans mon morceau. (en attente : lot ACCUEIL-ASSISTANT-1, F34WizardTest (effets) ; reste kick 909 StyleRecipes.kt:769)
- [ ] DIALOG-124 (détail) : Quand l'appli est en arabe, les flèches suivent la lecture de droite à gauche et les virgules sont arabes. (en attente : lot ACCUEIL-ASSISTANT-1, F34WizardTest)

Reste : 3

### F35 · MIXEUR 2 · Mix : MixerScreen.kt (6 gênes)
Couloir : MIXEUR
Fichiers :
- `app/src/main/java/com/pocketstudio/app/mixer/Console.kt`
- `app/src/main/java/com/pocketstudio/app/mixer/MixerScreen.kt`
- `app/src/main/java/com/pocketstudio/app/mixer/EffectsPanel.kt`
- `app/src/main/java/com/pocketstudio/app/mixer/MasterLoudness.kt`
- [x] CMA-50 (gêne) : Dans le Mix, quand je touche le nom d'une piste, ses effets et courbes s'ouvrent. _(reste : le nom « 808 808 » doublé)_ (preuve : F35MixTest)
- [x] CMA-60 (gêne) : Avec un compresseur fort et la musique en lecture, la réduction de gain bouge. (preuve : F35MixTest)
- [ ] CMA-71 (gêne) : Le tuto me fait régler le volume cible là où il se trouve, et le chapitre se coche quand je l'ai réglé. (en attente : lot TUTO-7, Tuto7Cma71LoudnessStepTest)
- [ ] CMA-52 (gêne) : Pendant le tuto, « Automatiser » et les puces de volume cible (Club) restent au-dessus du panneau et répondent. (en attente : lot TUTO-7, Tuto7Cma52MixAbovePanelTest)
- [x] SEA-53 (gêne) : Quand j'ouvre l'onglet Mix en Pro, la page s'ouvre en haut sur les tranches de volume. (preuve : F35MixTest)
- [ ] SEA-56 (gêne) : Quand j'exporte en MIDI, la confirmation apparaît tout de suite là où je regarde. (en attente : lot paquet-13, F35MidiExportConfirmTest)

Reste : 3

### F36 · MIXEUR 3 · Mix : SimpleMix.kt (6 gênes)
Couloir : MIXEUR
Fichiers :
- `app/src/main/java/com/pocketstudio/app/mixer/MixerScreen.kt`
- `app/src/main/java/com/pocketstudio/app/mixer/QuickFx.kt`
- `app/src/main/java/com/pocketstudio/app/mixer/EffectsBox.kt`
- `app/src/main/java/com/pocketstudio/app/mixer/SimpleMix.kt`
- `app/src/main/java/com/pocketstudio/app/mixer/Console.kt`
- [x] SEA-86 (gêne) : Quand je cherche l'export MIDI dans Mix › Exporter, je le vois sans deviner « Avancé » ni faire défiler. (preuve : F36ExportMidiTest)
- [x] DIALOG-05 (gêne) : Quand je garde le doigt sur une ambiance, morceau arrêté, j'entends l'ambiance pendant l'appui. (preuve : C05AuditionPlaysTest)
- [x] DIALOG-06 (gêne) : Quand j'ouvre les effets depuis Pad Live, le titre nomme Pad Live (ou sa piste), pas « Remix ». (preuve : Tour6PadLiveEffectsTitleTest, 2026-12-11)
- [x] CMA-38 (gêne) : Dans le Mix du Mode simple, je vois toutes mes pistes, Acid 303 comprise. (preuve : C05SimpleMixAcidTest)
- [ ] SONS-17 (gêne) : Quand la police est grande (130 à 200 %), je lis les noms des pistes du Mix sans coupure au milieu d'un mot. (en attente : lot paquet-13, F36StripNamesBigFontTest)
- [ ] SONS-54 (gêne) : Quand le morceau a une piste Acid 303 et une piste Voix, je les retrouve sous ces noms dans Mon morceau et dans le Mix. (en attente : Mix : lot paquet-13, F36AcidAndVoiceNamesTest ; Mon morceau : SessionScreen.kt:281, carte remplie par l'appelant, fichier tenu par MORCEAU-7)

Reste : 3

### F37 · MIXEUR 4 · Mix : WhatPlays.kt (1 gêne)
Couloir : MIXEUR
Fichiers :
- `app/src/main/java/com/pocketstudio/app/mixer/WhatPlays.kt`
- [ ] DIALOG-111 (gêne) : Quand j'ouvre « Ce qui joue », une piste muette ou une courbe d'une autre partie est signalée comme ne jouant pas ici. (en attente : lot paquet-13, F37WhatPlaysSilentTest)

Reste : 1

### F38 · MORCEAU 2 · Morceau, parties, timeline : PartSheet.kt (6 gênes)
Couloir : MORCEAU
Fichiers :
- `app/src/main/java/com/pocketstudio/app/session/PartSheet.kt`
- `app/src/main/java/com/pocketstudio/app/session/SessionScreen.kt`
- `ui-components/src/main/java/com/pocketstudio/ui/Adaptive.kt`
- [x] DIALOG-38 (gêne) : Quand je duplique une partie, un message parle de cette copie (et dit si elle est liée), sans toast périmé qui cache le bouton. (preuve : F38CopySaidTest)
- [x] DIALOG-39 (gêne) : Quand je touche « Éditer toutes les parties », un éditeur s'ouvre sur les parties ensemble. (preuve : F38BSessionEditAllTest)
- [x] DIALOG-40 (gêne) : Quand je renomme une partie en italien, le champ montre son nom actuel dans ma langue (« Ritornello »), pas « Refrain ». (preuve : PartNameFieldLanguageTest)
- [x] SEA-08 (gêne) : Quand je choisis une portée dans la feuille d'une partie, la feuille reste ouverte pour que je choisisse l'action ou la longueur. (preuve : F38PartSheetStaysTest)
- [x] CMA-84 (gêne) : En paysage, l'écran du projet utilise toute la place et « Enregistrer » est visible. (preuve : C06LandscapeRecordTest)
- [x] DIALOG-140 (gêne) : Quand je lis l'aide « Morceau » en Simple, elle décrit ce que je vois (et « Ce qui joue » montre qui joue où). (preuve : F38BSongHelpTest)

Reste : 0

### F39 · MORCEAU 3 · Morceau, parties, timeline : SessionScreen.kt (6 gênes)
Couloir : MORCEAU
Fichiers :
- `app/src/main/java/com/pocketstudio/app/session/SessionScreen.kt`
- [x] DIALOG-62 (gêne) : Quand je renomme une partie qui revient plusieurs fois, l'appli me prévient que toutes ses occurrences changent (ou ne renomme que celle-ci). (preuve : F39PartsTest)
- [x] SEA-02 (gêne) : Quand j'ajoute ma première partie dans « Parties », je reste sur « Parties » pour enchaîner la suivante. (preuve : C08CoquilleTest)
- [ ] SEA-07 (gêne) : Quand je regarde la liste des parties (grande police ou tablette), chaque nom de partie tient sur une ligne lisible. (en attente : lot MORCEAU-7, Morceau7PartNamesTest)
- [x] SEA-10 (gêne) : Quand j'ouvre la structure, je vois intro, couplet et refrain d'un coup d'œil sans six écrans de défilement. (preuve : F39PartsTest)
- [x] SEA-11 (gêne) : Quand « une fois de plus » est grisé, une phrase me dit pourquoi. (preuve : F39PartsTest)
- [ ] SEA-12 (gêne) : Quand je compte les parties, le même nombre s'affiche sur tous les écrans. (en attente : lots MORCEAU-7 Morceau7PartCountTest et GUIDE-1 Guide1PartCountTest ; reste SongVersionsSheet.kt:57 et :102, GuideViewModel.kt:541, SongChords.kt:255)

Reste : 2

### F40 · MORCEAU 4 · Morceau, parties, timeline : SessionScreen.kt (6 gênes)
Couloir : MORCEAU
Fichiers :
- `app/src/main/java/com/pocketstudio/app/session/SessionScreen.kt`
- `app/src/main/java/com/pocketstudio/app/session/PartSheet.kt`
- [x] SEA-15 (gêne) : Quand je touche le « + » à côté d'une partie, je comprends qu'il ajoute une répétition (ou il ajoute une partie). (preuve : F40SongTest)
- [x] SEA-17 (gêne) : Quand je touche la flèche d'une carte, elle s'ouvre et sa flèche montre l'état ouvert. (preuve : F40SongTest)
- [x] SEA-20 (gêne) : Quand une partie est jouée une fois, la liste et sa fiche disent le même nombre de lectures. (preuve : F40SongTest)
- [x] SEA-23 (gêne) : Quand le morceau joue, l'étiquette « en lecture » suit la partie qui joue vraiment. (preuve : F40SongTest)
- [x] SEA-33 (gêne) : Quand je fais un appui long sur une partie à ajouter, les options s'ouvrent au lieu d'ajouter la partie. (preuve : F41SongTest)
- [x] SEA-34 (gêne) : Quand je veux allonger la dernière partie (Fin), son bouton est visible et répond sans faire défiler. (preuve : F41LastPartAbovePanelTest)

Reste : 0

### F41 · MORCEAU 5 · Morceau, parties, timeline : SessionScreen.kt (6 gênes)
Couloir : MORCEAU
Fichiers :
- `app/src/main/java/com/pocketstudio/app/session/SessionScreen.kt`
- `app/src/main/java/com/pocketstudio/app/session/TimelineScreen.kt`
- `app/src/main/java/com/pocketstudio/app/session/PartSheet.kt`
- `app/src/main/java/com/pocketstudio/app/ui/PartHeader.kt`
- [x] SEA-68 (gêne) : Quand j'ai des pistes et que la musique joue, l'appli ne me dit pas « Ton morceau est vide » sans expliquer qu'il faut ajouter des parties. (preuve : F41SongTest)
- [x] SEA-85 (gêne) : Quand je regarde la liste des parties, elles sont dans l'ordre avec des lettres claires, sans doublons de nom ni « mélange » incompris. (preuve : F41BSongTest)
- [x] TUTOB-54 (gêne) : Quand je fais une copie de Drop, la nouvelle partie est bien une copie de Drop. (preuve : F41BCopyOfDropTest)
- [x] SEA-50 (gêne) : Quand je fais un appui long sur une partie de la Timeline, j'ai la même fiche que dans Parties, avec Renommer, et « Insérer après » grisé dit pourquoi. (preuve : F41BTimelineTest)
- [x] SEA-51 (gêne) : Quand je touche « Voir tout le morceau », tout le morceau tient à l'écran jusqu'à la dernière mesure et les noms de parties se lisent. (preuve : F41BTimelineTest)
- [ ] DIALOG-35 (gêne) : Quand j'ajoute une nouvelle partie vide, elle a un nom lisible, elle est vraiment vide, la boucle ne s'allume pas et l'éditeur passe dessus. (en attente : lot COQUILLE-5, Coquille5NewEmptyPartTest)

Reste : 1

### F42 · MORCEAU 6 · Morceau, parties, timeline : Scenes.kt (1 gêne)
Couloir : MORCEAU
Fichiers :
- `project-model/src/main/kotlin/com/pocketstudio/model/Scenes.kt`
- `app/src/main/java/com/pocketstudio/app/session/SessionScreen.kt`
- [ ] SEA-13 (gêne) : Quand j'ajoute la partie Montée (Build-up), elle entre avec la longueur que dit la consigne, pas 1 mesure. (en attente : lot MORCEAU-7, Morceau7BuildUpLengthTest)

Reste : 1

### F43 · PADLIVE 2 · Pads live : PadLiveScreen.kt (6 gênes)
Couloir : PADLIVE
Fichiers :
- `app/src/main/java/com/pocketstudio/app/padlive/Challenge.kt`
- `app/src/main/java/com/pocketstudio/app/padlive/PadLiveScreen.kt`
- `app/src/main/java/com/pocketstudio/app/padlive/HeldFx.kt`
- `app/src/main/java/com/pocketstudio/app/padlive/PadLivePages.kt`
- `project-model/src/main/resources/i18n/*/padlive.json`
- `app/src/main/java/com/pocketstudio/app/padlive/PadLiveA11y.kt`
- `app/src/main/java/com/pocketstudio/app/padlive/PlayedTakeSheet.kt`
- [x] LP-59 (gêne) : Quand le défi est ouvert, je vois encore les effets et « Enregistrer ce que je joue », et le titre du défi est entier. (preuve : F15bChallengeRoomTest)
- [x] LP-32 (gêne) : Quand je touche le filtre grave ↔ aigu, je vois à l'écran que l'effet agit, et son nom est entier. (preuve : F15bFilterShownTest)
- [x] LP-04 (gêne) : Quand je choisis le pack Trap, tous ses pads sont remplis et nommés dans ma langue. (preuve : F43TrapPackFillTest)
- [x] LP-47 (gêne) : Quand je regarde à côté de A B C D, le bouton des packs porte un nom ou une icône. (preuve : F43PackButtonNamedTest)
- [x] LP-02 (gêne) : Quand je change un son de pad dans sa fiche, le pad porte le nouveau son et l'historique note le changement. (preuve : F43PadSoundChangeTest)
- [x] LP-05 (gêne) : Quand le bandeau de ma prise apparaît ou disparaît, la grille de pads ne bouge pas et garde sa taille. (preuve : F43TakeLineStillTest)

Reste : 0

### F44 · PADLIVE 3 · Pads live : PadLiveScreen.kt (6 gênes)
Couloir : PADLIVE
Fichiers :
- `app/src/main/java/com/pocketstudio/app/padlive/PadLiveScreen.kt`
- `app/src/main/java/com/pocketstudio/app/padlive/PadLiveController.kt`
- `app/src/main/java/com/pocketstudio/app/padlive/Challenge.kt`
- [x] LP-09 (gêne) : Quand je touche « Fin » de l'enregistrement du set, la lecture s'arrête aussi. (preuve : F44FinStopsPlayTest)
- [x] LP-12 (gêne) : Quand j'ouvre Pad Live, aucun pad ne joue tout seul. (preuve : F44PadLiveOpenGuardTest)
- [x] LP-14 (gêne) : Quand je tiens le téléphone d'une main, j'atteins les pads et le tempo sans zone vide au milieu. (preuve : déjà fait, lot PADLIVE-2, 22 tests verts sur c547ae1f)
- [x] LP-29 (gêne) : Quand je touche un pad vide « + », on me propose des sons à écouter, pas une longue liste de texte. (preuve : déjà fait, lot PADLIVE-2, 22 tests verts sur c547ae1f)
- [x] LP-38 (gêne) : Quand je veux ralentir pour un défi, je vois le tempo dans le cadre du défi et je peux le baisser vite. (preuve : déjà fait, lot PADLIVE-2, 22 tests verts sur c547ae1f)
- [x] LP-48 (gêne) : Quand je touche Jouer en haut de Pad Live, je comprends ce qui va jouer (pads seuls ou musique du projet). (preuve : F44PlaySaysWhatTest)

Reste : 3

### F45 · PADLIVE 4 · Pads live : PadLiveScreen.kt (6 gênes)
Couloir : PADLIVE
Fichiers :
- `app/src/main/java/com/pocketstudio/app/padlive/PadLiveScreen.kt`
- `app/src/main/java/com/pocketstudio/app/padlive/PadModes.kt`
- `app/src/main/java/com/pocketstudio/app/padlive/PartyMode.kt`
- `app/src/main/java/com/pocketstudio/app/padlive/PerfShare.kt`
- [x] LP-52 (gêne) : Quand je joue en paysage, « Tout couper » est visible, entier et à portée de pouce sans ouvrir « Plus ». (preuve : déjà fait, lot PADLIVE-2, 22 tests verts sur c547ae1f)
- [x] LP-58 (gêne) : Quand je regarde les pads (texte agrandi ou défi ouvert), je lis le nom de chaque pad en entier. (preuve : déjà fait, lot PADLIVE-2, 22 tests verts sur c547ae1f)
- [x] LP-51 (gêne) : Quand je touche le haut d'un pad, il joue son son comme le reste du pad. (preuve : déjà fait, lot PADLIVE-2, 22 tests verts sur c547ae1f)
- [x] LP-42 (gêne) : Quand je suis en mode grands pads, je peux tout couper et garder les effets. (preuve : déjà fait, lot PADLIVE-2, 22 tests verts sur c547ae1f)
- [x] LP-43 (gêne) : Quand des boucles jouent en mode Fête, le bouton montre Stop et ne rajoute pas la musique du projet. (preuve : déjà fait, lot PADLIVE-2, 22 tests verts sur c547ae1f)
- [x] LP-54 (gêne) : Quand j'écoute ma prise gardée, son bandeau reste visible ou l'écran dit où la retrouver. (preuve : déjà fait, lot PADLIVE-2, 22 tests verts sur c547ae1f)

Reste : 6

### F46 · PADLIVE 5 · Pads live : PadLiveScreen.kt (1 gêne, 4 détails)
Couloir : PADLIVE
Fichiers :
- `engine/src/main/cpp/core/ClipLauncher.cpp`
- `app/src/main/java/com/pocketstudio/app/padlive/PadLiveScreen.kt`
- `project-model/src/main/resources/i18n/id/padlive.json`
- `project-model/src/main/resources/i18n/ja/padlive.json`
- `project-model/src/main/resources/i18n/pt-BR/padlive.json`
- `app/src/main/java/com/pocketstudio/app/padlive/PadLiveA11y.kt`
- [x] LP-53 (gêne) : Quand une boucle joue déjà et que je touche un autre pad boucle, il attend la mesure suivante avec un anneau pâle. (preuve : lp53_tests)
- [x] LP-49 (détail) : Quand l'appli est en indonésien, le message de prise dit « rekamanmu », sans anglais mélangé. (preuve : déjà fait, lot PADLIVE-2, 22 tests verts sur c547ae1f)
- [x] LP-56 (détail) : Quand l'appli est en indonésien, les mesures s'appellent « birama » partout. (preuve : déjà fait, lot PADLIVE-2, 22 tests verts sur c547ae1f)
- [x] LP-10 (détail) : Quand l'appli est en japonais, la piste « Pads live » et les messages de prise sont traduits et naturels. (preuve : déjà fait, lot PADLIVE-2, 22 tests verts sur c547ae1f)
- [x] LP-50 (détail) : Quand l'appli est en portugais, TalkBack dit « Fechar painel » et les effets ont un seul nom naturel. (preuve : déjà fait, lot PADLIVE-2, 22 tests verts sur c547ae1f)

Reste : 4

### F47 · SYNTH 3 · Piano roll, synthé, enregistrement : PianoRoll.kt (6 gênes)
Couloir : SYNTH
Fichiers :
- `app/src/main/java/com/pocketstudio/app/synth/PianoRoll.kt`
- `app/src/main/java/com/pocketstudio/app/synth/SynthScreen.kt`
- [x] CMA-31 (gêne) : Quand je touche une note en pointillé au bord de la grille, c'est elle qui se pose, pas une fausse note à côté. (preuve : F47DottedEdgeTest)
- [x] SONS-14 (gêne) : Quand je fais glisser sur la grille du piano roll vers le haut de l'écran, je peux remonter jusqu'aux outils sans viser la marge. (preuve : F47RollScrollTest)
- [ ] SONS-37 (gêne) : Quand je vois In time, Legato, Humanize ou Coller, une aide ou une étiquette me dit ce qu'ils font. (en attente : In time : lot paquet-13, Synth6RollHelpTest ; reste Legato en/synth.json:129 et Humanize en/synth.json:107)
- [ ] SONS-40 (gêne) : Quand j'ouvre la grille des notes (tablette, téléphone, basse), je vois assez de rangées pour voir ma mélodie, même en « Tout voir ». (en attente : lot paquet-13, Synth6RollTest)
- [x] SONS-42 (gêne) : Quand je suis à la mesure 2, la barre d'édition parle de la mesure 2. (preuve : F47PasteTest)
- [x] SONS-43 (gêne) : Quand je colle, les notes vont là où la règle le montre, sans se poser par-dessus les notes existantes. (preuve : F47PasteTest)

Reste : 2

### F48 · SYNTH 4 · Piano roll, synthé, enregistrement : SynthScreen.kt (6 gênes)
Couloir : SYNTH
Fichiers :
- `app/src/main/java/com/pocketstudio/app/synth/PianoRoll.kt`
- `app/src/main/java/com/pocketstudio/app/synth/SynthScreen.kt`
- [x] SONS-53 (gêne) : Quand j'ouvre « Notes » après une prise, je vois ma mélodie enregistrée. (preuve : F48NotesAfterTakeTest)
- [x] TUTOB-47 (gêne) : Quand le tuto me dit de toucher une note, je vois le cadre jaune sur cette note. (preuve : Tuto1ChordBottomLitTest)
- [x] CMA-29 (gêne) : Le bandeau « Nouveau son : … » part seul et ne cache ni le clavier ni « Mes fichiers ». (preuve : C09ShellTest)
- [x] CMA-37 (gêne) : Après un glissé vertical, l'en-tête « Mélodie · Mesure » et ses puces restent visibles. (preuve : F48HeaderAfterSwipeTest)
- [ ] SONS-32 (gêne) : Quand je touche Retour dans le synthé (éditeur de son ou Notes), je reviens d'un cran à la vue de la piste, puis à l'écran d'avant, sans quitter le projet d'un coup. (en attente : lots paquet-13 Synth6BackTest et COQUILLE-5 Coquille5BackFromNotesTest)
- [ ] SONS-35 (gêne) : Quand je bouge un curseur du son, la liste reste à sa place et le curseur reste sous mon doigt. (en attente : lot paquet-13, Synth6SliderStaysTest ; reste famille SynthScreen.kt:737)

Reste : 2

### F49 · SYNTH 5 · Piano roll, synthé, enregistrement : SynthScreen.kt (4 gênes)
Couloir : SYNTH
Fichiers :
- `app/src/main/java/com/pocketstudio/app/synth/SynthScreen.kt`
- `app/src/main/java/com/pocketstudio/app/synth/FloatingKeyboard.kt`
- `app/src/main/java/com/pocketstudio/app/synth/TakeLoop.kt`
- `app/src/main/java/com/pocketstudio/app/synth/TrackBar.kt`
- [x] SONS-36 (gêne) : Quand j'ouvre les réglages du son (petit téléphone ou pliable), je vois les curseurs sur une bonne hauteur sans que le clavier se rouvre seul. (preuve : F49SettingsRoomSmallPhoneTest, F49SettingsRoomFoldableTest)
- [x] SONS-51 (gêne) : Quand ma prise est finie, le bandeau « 4 mesures » disparaît et dit la même chose en Simple et en Pro. (preuve : TakeLoopLineTest)
- [ ] DIALOG-103 (gêne) : Quand j'ouvre les réglages d'une piste sur un pliable, je vois un seul transport et l'éditeur en entier. (en attente : lot COQUILLE-5, Coquille5FoldSettingsTest)
- [x] SONS-47 (gêne) : Quand je change le son d'une piste mélodique, le choix s'ouvre sur les sons de cette famille, pas sur les basses. (preuve : TrackSoundFamilyTest)

Reste : 1

### F50 · DECOUPE 2 · Découpe : CutScreen.kt (6 gênes)
Couloir : DECOUPE
Fichiers :
- `app/src/main/java/com/pocketstudio/app/remix/CutScreen.kt`
- `app/src/main/java/com/pocketstudio/app/remix/CutModel.kt`
- `app/src/main/java/com/pocketstudio/app/remix/PadPick.kt`
- [x] CMA-11 (gêne) : En arrivant sur Découper, je vois la liste des phrases, le choix du mode et les destinations sans les chercher sous la forme d'onde ou le Guide. (preuve : CutF50Test)
- [x] CMA-14 (gêne) : Quand je touche le bloc d'une phrase dans la forme d'onde, elle est choisie et « Sur les pads » s'active. (preuve : CutF50Test)
- [x] CMA-23 (gêne) : Quand j'envoie une voix sur un pad, le bouton est visible au-dessus du Guide et je lis « Voix 2 est sur le pad 3 ». (preuve : F53cCutPadSaidTest)
- [x] DIALOG-141 (gêne) : Quand je lis l'aide des outils de coupe, elle cite les boutons affichés. (preuve : F51CutTest)
- [x] LP-01 (gêne) : Quand j'envoie un 2e bout au Live depuis Découper, il arrive dans la case B annoncée de sa colonne, avec son propre nom. (preuve : LiveRemixCellTest)
- [x] SONS-08 (gêne) : Quand j'envoie sur les pads un bout déjà envoyé, l'appli me prévient ou réutilise son pad au lieu de créer une copie. (preuve : F51CutTest)

Reste : 0

### F51 · DECOUPE 3 · Découpe : CutScreen.kt (2 gênes)
Couloir : DECOUPE
Fichiers :
- `app/src/main/java/com/pocketstudio/app/remix/CutScreen.kt`
- `app/src/main/java/com/pocketstudio/app/remix/CutModel.kt`
- `app/src/main/java/com/pocketstudio/app/remix/CutWave.kt`
- [x] SONS-09 (gêne) : Quand je reviens sur la Découpe, je retrouve mon mode et mes bouts choisis, sans ancien message. (preuve : F51CutTest)
- [x] SONS-10 (gêne) : Quand j'utilise le lecteur d'écran sur la Découpe, chaque bout numéroté est un bouton nommé avec son état. (preuve : F51CutTest)

Reste : 0

### F52 · REMIX 2 · Remix : RemixScreen.kt (6 gênes)
Couloir : REMIX
Fichiers :
- `app/src/main/java/com/pocketstudio/app/remix/RemixScreen.kt`
- `app/src/main/java/com/pocketstudio/app/remix/SeparationService.kt`
- `app/src/main/java/com/pocketstudio/app/remix/SeparationJob.kt`
- `app/src/main/java/com/pocketstudio/app/remix/SongImportSheet.kt`
- [x] CMA-16 (gêne) : Sur Remix, je ne vois qu'un seul bouton pour chaque action (un ✂, un « Choisir une chanson », un « Télécharger le modèle »). (preuve : F52OneButtonEachTest)
- [x] CMA-17 (gêne) : Sur Remix, la page utilise tout l'écran, sans fenêtre de 4 lignes à faire défiler. (preuve : F52WholePageTest)
- [x] DIALOG-54 (gêne) : Quand je coupe Batterie/Basse/Reste/Voix avec TalkBack, j'entends si chaque partie est active ou coupée. (preuve : F52StemStateSaidTest)
- [x] DIALOG-57 (gêne) : Quand je télécharge le modèle de séparation, le choix de chanson s'ouvre une fois prêt, l'écran rappelle ma chanson et le guide parle du remix. (preuve : F52ModelThenSongTest)
- [x] CMA-19 (gêne) : Quand je sépare une chanson de 40 s, j'attends quelques minutes avec une seule barre et le temps restant. (preuve : RemixOneBarTest)
- [x] DIALOG-134 (gêne) : Quand l'avertissement « la fin sera coupée » s'affiche, je le ferme du pouce. (preuve : NoticeThumbTest)

Reste : 0

### F53 · REMIX 3 · Remix : StemBoardScreen.kt (6 gênes)
Couloir : REMIX
Fichiers :
- `app/src/main/java/com/pocketstudio/app/remix/SongImportSheet.kt`
- `app/src/main/java/com/pocketstudio/app/remix/StemBoardScreen.kt`
- `app/src/main/java/com/pocketstudio/app/remix/StemBoard.kt`
- `app/src/main/java/com/pocketstudio/app/remix/StemBoardRouter.kt`
- [x] DIALOG-76 (gêne) : Quand l'import allonge mon projet, un message me le dit. (preuve : F53ImportNotesTest)
- [x] DIALOG-77 (gêne) : Quand je choisis que la chanson suive mon tempo, le message confirme ce choix-là. (preuve : F53ImportNotesTest)
- [x] SONS-06 (gêne) : Quand je choisis un étirement sur le tableau des pistes séparées, je vois toujours les 4 courbes à une hauteur lisible. (preuve : F53bBoardLanesTest)
- [x] SONS-57 (gêne) : Quand je découpe sur les pads 9 à 14, le message me dit où les trouver. (preuve : StemBoardRouterTest)
- [x] SONS-60 (gêne) : Après la séparation, je vois et touche « Couper ce que je veux » au pouce, sans bouton flottant par-dessus. (preuve : F53bCutAtThumbTest)
- [x] SONS-72 (gêne) : Quand la chanson choisie est plus longue que le projet, l'appli me dit que la fin sera coupée. (preuve : F53ImportNotesTest)

Reste : 0

### F54 · RYTHME 2 · Rythme : RhythmScreen.kt (5 gênes)
Couloir : RYTHME
Fichiers :
- `app/src/main/java/com/pocketstudio/app/rhythm/RhythmScreen.kt`
- [x] SONS-84 (gêne) : Téléphone couché, je vois les 3 rangées de pads et les pas sans faire défiler. (preuve : Sons84LyingPadsAndStepsTest)
- [x] TUTOA-13 (gêne) : Quand le tuto me parle d'une mesure, je vois le choix des mesures en entier, pas caché sous l'en-tête « Partie ». (preuve : T4BarPagesInSightTest)
- [x] TUTOA-17 (gêne) : Quand je regarde les pads, je lis chaque nom en entier, les pastilles FX et R ne le couvrent pas. (preuve : T4PadNamesClearOfFxTest)
- [x] TUTOA-57 (gêne) : Quand je fais un appui long sur une case pointillée, le menu de force s'ouvre du premier coup. (preuve : T4GhostLongPressMenuTest)
- [ ] TUTOB-34 (gêne) : Quand je lis l'étape des coups à effacer, je vois une seule consigne qui dit ce qu'il y a à faire. _(reste : RhythmScreen)_ (en attente : lot RYTHME-3, Rythme3Tutob34Test ; reste mineur RhythmScreen.kt:1146)

Reste : 1

### F55 · GUIDE 1 · Guide, aide, réglages : GuidePanel.kt (6 gênes)
Couloir : GUIDE
Fichiers :
- `app/src/main/java/com/pocketstudio/app/analysis/AnalysisViews.kt`
- `app/src/main/java/com/pocketstudio/app/guide/GuidePanel.kt`
- `app/src/main/java/com/pocketstudio/app/guide/GuideChecks.kt`
- [x] CMA-53 (gêne) : Pendant la lecture, l'analyseur montre la courbe Graves · Médiums · Aigus. (preuve : F55AnalyserShownTest)
- [ ] SEA-22 (gêne) : Quand le Guide est ouvert sur Mon morceau ou Structure, la liste des parties et ses boutons restent visibles et touchables. (bloqué : AppRoot.kt:2946 (guidePanelHeightDp), fichier tenu par COQUILLE-5)
- [ ] SEA-39 (gêne) : Quand le Guide ou la carte du tuto est ouvert sur Mix, les curseurs et le bouton « Annuler » de la fabrication restent visibles. (bloqué : AppRoot.kt:5365 (guidePanelHeightDp), fichier tenu par COQUILLE-5)
- [x] TUTOA-44 (gêne) : Quand le guide me demande d'arranger les parties, il me montre comment au lieu de me dire de passer. (preuve : F57GuideArrangeHowTest)
- [ ] TUTOA-45 (gêne) : Quand le guide me donne une gamme, elle va avec les accords et les touches affichés. (à faire : SongGuide.kt:85 et SoundGlossary.kt:83, aucun test)
- [x] TUTOB-37 (gêne) : Quand je quitte le tuto, je ne vois pas un deuxième guide s'ouvrir. _(non reproduit par L30-TUTO-3 : rejouer d'abord)_ (preuve : L30Tuto3QuitKeepsOneGuideTest)

Reste : 3

### F56 · GUIDE 2 · Guide, aide, réglages : LanguagePicker.kt (6 gênes)
Couloir : GUIDE
Fichiers :
- `app/src/main/java/com/pocketstudio/app/guide/GuideViewModel.kt`
- `app/src/main/java/com/pocketstudio/app/help/ScreenHelp.kt`
- `app/src/main/java/com/pocketstudio/app/learn/GlossaryPage.kt`
- `app/src/main/java/com/pocketstudio/app/recette/RecetteScreen.kt`
- `app/src/main/assets/recette.json`
- `app/src/main/java/com/pocketstudio/app/settings/LanguagePicker.kt`
- `app/src/main/java/com/pocketstudio/app/guide/GuidePanel.kt`
- [x] CMA-63 (gêne) : Un solo voulu n'est pas marqué « À corriger » et ne fait pas reculer le Guide. (preuve : F56WantedSoloTest)
- [ ] DIALOG-137 (gêne) : Quand j'ouvre l'aide « Pages et packs », elle parle des boutons que je vois. (bloqué : ScreenHelp.kt:17 ; traductions it/ja/ko/nl/pl/tr/zh-CN interdites tant que TEXTES n'est pas entré)
- [ ] DIALOG-09 (gêne) : Quand je touche « ▶ Écouter un exemple » dans une aide, l'exemple joue tout de suite et le bouton montre qu'il joue. (en attente : en partie : lot GUIDE-1, Guide1ExampleTest)
- [ ] LP-71 (gêne) : Quand l'appli est en hindi, la Recette et « Quoi de neuf » sont en hindi. (bloqué : RecetteModel.kt:46 et :49 lisent recette.json et changelog.txt hors tr() : décision à prendre)
- [x] DIALOG-10 (gêne) : Quand je change de langue, toute l'interface passe dans la nouvelle langue, barre du guide comprise. (preuve : F56GuideLanguageTest)
- [x] LP-72 (gêne) : Quand j'ouvre le choix de la langue, la langue de mon téléphone est en haut. (preuve : LanguageListPhoneOnTopTest, 2026-12-11)

Reste : 4

### F57 · GUIDE 3 · Guide, aide, réglages : Notation.kt (2 gênes)
Couloir : GUIDE
Fichiers :
- `app/src/main/java/com/pocketstudio/app/settings/Notation.kt`
- `app/src/main/java/com/pocketstudio/app/settings/LanguagePicker.kt`
- `app/src/main/java/com/pocketstudio/app/settings/SettingsScreen.kt`
- [x] LP-76 (gêne) : Quand je change de langue puis reviens, mon choix 도레미 est gardé. (preuve : F57NotesKeptTest)
- [x] LP-75 (gêne) : Quand je remets les réglages à zéro, l'appli demande confirmation puis dit ce qui a été remis. (preuve : F57SettingsResetTest)

Reste : 0

### F58 · TEXTES 1 · Traductions : ar (4 gênes, 2 détails)
Couloir : TEXTES
Fichiers :
- `project-model/src/main/resources/i18n/ar/`
- `project-model/src/main/resources/i18n/hi/`
- `project-model/src/main/resources/i18n/pl/`
- `project-model/src/main/resources/i18n/pl/nav.json`
- `project-model/src/main/resources/i18n/ar/mots_simples.json`
- [x] LP-07 (gêne) : Quand j'utilise l'assistant en arabe, tout est en arabe et un même son porte un seul nom. (preuve : F58ArabicWizardTest)
- [x] SEA-29 (gêne) : Quand l'appli est en hindi en mode Simple, les mots sont de l'hindi courant, sans anglais translittéré ni jargon. (preuve : F58HindiSimpleTest)
- [ ] CMA-97 (gêne) : L'aide sur les pads décrit le bouton tel qu'il est à l'écran. (bloqué : LivePadsCard.kt:127 ; version prête sur eq/l33-aide eab7072ed)
- [ ] CMA-96 (gêne) : En Mode simple, l'aide ne cite que des boutons du Mode simple. (bloqué : help/Glossary.kt:17 ; version prête sur eq/l33-aide a4bda9317)
- [ ] DIALOG-116 (détail) : Quand l'assistant est en arabe, un bouton de son dit un nom puis une courte description, sans mot répété. (bloqué : WizardScreen.kt:1056 et SoundLooks.kt:146, clé « Analogique » partagée avec instruments/PlaitsPanel.kt:43)
- [ ] SONS-23 (détail) : En arabe, le bouton de boucle est écrit en arabe (« تكرار »), pas « Loop ». (texte présent : ar/mots_simples.json:7 « تكرار » ; aucun test, à prouver)

Reste : 4

### F59 · C0 1 · Couloir 0 : plurals.json (1 gêne)
Couloir : C0
Fichiers :
- `project-model/src/main/resources/i18n/ar/plurals.json`
- `project-model/src/main/resources/i18n/pl/plurals.json`
- [ ] TUTOB-34 (gêne) : Quand je lis l'étape des coups à effacer, je vois une seule consigne qui dit ce qu'il y a à faire. _(reste : pluriels ar et pl de TUTOB-34)_ (bloqué : ar/plurals.json et pl/plurals.json : aucun test des pluriels ; pl interdit tant que TEXTES n'est pas entré)

Reste : 1

### F60 · TEXTES 2 · Traductions : hi (6 détails)
Couloir : TEXTES
Fichiers :
- `project-model/src/main/resources/i18n/en/`
- `project-model/src/main/resources/i18n/hi/`
- `project-model/src/main/resources/i18n/id/`
- `project-model/src/main/resources/i18n/it/`
- [x] CMA-20 (détail) : En anglais, la phrase sur les pads du Remix se lit naturellement. (preuve : F60bTextsTest)
- [x] DIALOG-122 (détail) : Quand l'assistant est en hindi, titres et mots (couplet, refrain, mesure, caisse claire) sont en hindi. (preuve : F60HindiWizardWordsTest)
- [x] DIALOG-130 (détail) : Quand l'assistant est en hindi, il explique snare, mesure et groove avec des mots de tous les jours. (preuve : F60HindiWizardWordsTest)
- [x] CMA-94 (détail) : Le glossaire de l'aide se lit en indonésien naturel. (preuve : F60IndonesianGlossaryTest)
- [x] SONS-41 (détail) : Quand le motif est posé, la phrase dit ce qui a été copié, rien ne finit par « : ». (preuve : Tuto1TextsTest)
- [x] SEA-35 (détail) : Quand l'appli est en italien, les notes s'écrivent à l'italienne (Re♭), pas « Ré♭ ». (preuve : F60ItalianNoteNamesTest)

Reste : 0

### F61 · TEXTES 3 · Traductions : it (6 détails)
Couloir : TEXTES
Fichiers :
- `project-model/src/main/resources/i18n/it/`
- `project-model/src/main/resources/i18n/ja/`
- `project-model/src/main/resources/i18n/ko/`
- `project-model/src/main/resources/i18n/nl/`
- [ ] SONS-26 (détail) : En italien, je lis « sul pad 3 », jamais « su il pad ». (en attente : lot TEXTES, F61TextsTest)
- [ ] SONS-65 (détail) : En italien, le titre du tuto se comprend et tutoie comme ailleurs. (en attente : lot TEXTES, F61TextsTest)
- [ ] SEA-55 (détail) : Quand l'appli est en japonais, les termes de l'export et de TalkBack sont justes et cohérents. (en attente : lot TEXTES, F61TextsTest ; reste Fréquence ja : ExportOptions.kt:145 et StudioScreen.kt:116)
- [ ] LP-65 (détail) : Quand l'appli est en coréen, l'apprentissage des boutons porte le même nom partout. (en attente : lot TEXTES, F61TextsTest)
- [ ] SEA-27 (détail) : Quand l'appli est en néerlandais, les phrases sont naturelles et « mineur » est dit comme l'écran qui l'explique. (en attente : lot TEXTES, F61TextsTest)
- [ ] SONS-85 (détail) : En néerlandais, les étiquettes sont claires et entières (pas « Delen » pour deux choses). (bloqué : TopBar.kt:565, clé « Partager » partagée avec le tuto ; nl interdit tant que TEXTES n'est pas entré)

Reste : 6

### F62 · TEXTES 4 · Traductions : pl (6 détails)
Couloir : TEXTES
Fichiers :
- `project-model/src/main/resources/i18n/pl/`
- [ ] CMA-95 (détail) : L'aide « Odpal » se lit en polonais correct et emploie le mot du bouton. (en attente : lot TEXTES, F62PolishWordsTest)
- [ ] DIALOG-108 (détail) : Quand l'appli est en polonais, les noms de sons sont traduits partout de la même façon (pas de « Clap », « Build-up » laissés). (bloqué : pl/f57.json:5, pl/guide.json:36, pl/home.json:47 (« Build-up » laissé) ; pl interdit tant que TEXTES n'est pas entré)
- [ ] LP-19 (détail) : Quand j'enregistre dans le Live en polonais, la consigne est en mots entiers, sans abréviation. (en attente : lot TEXTES, F62PolishWordsTest)
- [ ] LP-69 (détail) : Quand l'appli est en polonais, je lis « 5 zakładek ». (en attente : lot TEXTES, F62PolishWordsTest)
- [ ] SONS-25 (détail) : En polonais, la phrase du pad est juste et d'un seul tenant (« Dla pada 1 … co 16 kroków »). (en attente : lot TEXTES, F62PolishWordsTest)
- [ ] SONS-68 (détail) : Quand je lis l'aide des roulements, elle annonce les mêmes choix que l'outil (×2, ×3, ×4). (bloqué : RhythmScreen.kt:1309, fichier tenu par RYTHME-3)

Reste : 6

### F63 · TEXTES 5 · Traductions : tr (4 détails)
Couloir : TEXTES
Fichiers :
- `project-model/src/main/resources/i18n/tr/`
- `project-model/src/main/resources/i18n/zh-CN/`
- [ ] DIALOG-23 (détail) : Quand l'appli est en turc, la carte Pro dit « Canlı » comme sa description, pas « Live ». (en attente : lot TEXTES, F63TextsTest)
- [ ] LP-17 (détail) : Quand les pads se préparent, le texte dit « en préparation » et non « pads prêts » au-dessus de pads vides. (en attente : lot TEXTES, F63TextsTest)
- [ ] SEA-46 (détail) : Quand l'appli est en turc, les titres sont naturels (« Oraya git », « Burası »), sans « ayar » mal placé. (en attente : lot TEXTES, F63TextsTest)
- [ ] SONS-34 (détail) : En chinois, le réglage d'unisson dit « 声部 », pas « 复音 ». (en attente : lot TEXTES, F63TextsTest (chineseUnisonCountsVoices))

Reste : 4


## Tableau fichier → lots

| fichier | couloir | lots |
|---|---|---|
| `app/src/main/java/com/pocketstudio/app/onboarding/LaunchChoice.kt` | ACCUEIL | F07, F24 |
| `app/src/main/java/com/pocketstudio/app/onboarding/Welcome.kt` | ACCUEIL | F07, F24 |
| `app/src/main/java/com/pocketstudio/app/projects/CurrentProject.kt` | ACCUEIL | F24 |
| `app/src/main/java/com/pocketstudio/app/projects/NewProjectPage.kt` | ACCUEIL | F07, F24, F25 |
| `app/src/main/java/com/pocketstudio/app/projects/ProjectsScreen.kt` | ACCUEIL | F07, F25 |
| `app/src/main/java/com/pocketstudio/app/projects/ProjectsViewModel.kt` | ACCUEIL | F07 |
| `app/src/main/java/com/pocketstudio/app/ui/NameField.kt` | ACCUEIL | F25 |
| `app/src/main/java/com/pocketstudio/app/acid/AcidScreen.kt` | ACID-MIDI | F16 |
| `app/src/main/java/com/pocketstudio/app/midi/ControllerLegend.kt` | ACID-MIDI | F16 |
| `app/src/main/java/com/pocketstudio/app/midi/KnobPages.kt` | ACID-MIDI | F16 |
| `app/src/main/java/com/pocketstudio/app/midi/MidiScreen.kt` | ACID-MIDI | F16 |
| `app/src/main/java/com/pocketstudio/app/midi/MidiViewModel.kt` | ACID-MIDI | F16 |
| `project-model/src/main/kotlin/com/pocketstudio/model/NoteNames.kt` | ACID-MIDI | F16 |
| `app/src/main/java/com/pocketstudio/app/library/WizardScreen.kt` | ASSISTANT | F11, F34 |
| `project-model/src/main/kotlin/com/pocketstudio/model/StarterWizard.kt` | ASSISTANT | F11, F34 |
| `project-model/src/main/kotlin/com/pocketstudio/model/i18n/Reading.kt` | ASSISTANT | F34 |
| `app/src/main/java/com/pocketstudio/app/ui/AppSpaces.kt` | BARRE | F08, F26 |
| `app/src/main/java/com/pocketstudio/app/ui/ModeChoice.kt` | BARRE | F08, F26 |
| `app/src/main/java/com/pocketstudio/app/ui/PlayStrip.kt` | BARRE | F08, F26, F27, F28 |
| `app/src/main/java/com/pocketstudio/app/ui/TempoSheet.kt` | BARRE | F27 |
| `app/src/main/java/com/pocketstudio/app/ui/ThumbBar.kt` | BARRE | F26, F27 |
| `app/src/main/java/com/pocketstudio/app/ui/TopBar.kt` | BARRE | F08, F27, F28, F29 |
| `app/src/main/java/com/pocketstudio/app/library/LibraryScreen.kt` | BIBLIO | F10, F32 |
| `app/src/main/java/com/pocketstudio/app/library/SoundLibraryViewModel.kt` | BIBLIO | F10 |
| `app/src/main/java/com/pocketstudio/app/library/SoundShelfBrowser.kt` | BIBLIO | F10, F32 |
| `app/src/main/java/com/pocketstudio/app/sounds/SoundBrowser.kt` | BIBLIO | F10, F32 |
| `project-model/src/main/kotlin/com/pocketstudio/model/PackCatalog.kt` | BIBLIO | F32 |
| `project-model/src/main/kotlin/com/pocketstudio/model/SoundLibrary.kt` | BIBLIO | F33 |
| `project-model/src/main/resources/i18n/*/model.json` | BIBLIO | F33 |
| `project-model/src/main/resources/i18n/ar/plurals.json` | C0 | F59 |
| `project-model/src/main/resources/i18n/pl/plurals.json` | C0 | F59 |
| `app/src/main/java/com/pocketstudio/app/guide/GuideNav.kt` | COQUILLE | F01, F02 |
| `app/src/main/java/com/pocketstudio/app/guide/TrackSheet.kt` | COQUILLE | F02 |
| `app/src/main/java/com/pocketstudio/app/padlive/PadLiveRoute.kt` | COQUILLE | F01, F03 |
| `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt` | COQUILLE | F01, F02 |
| `app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt` | COQUILLE | F01, F02, F03, F04, F05 |
| `app/src/main/java/com/pocketstudio/app/ui/RenameProjectBar.kt` | COQUILLE | F01 |
| `app/src/main/java/com/pocketstudio/app/remix/CutModel.kt` | DECOUPE | F50, F51 |
| `app/src/main/java/com/pocketstudio/app/remix/CutScreen.kt` | DECOUPE | F20, F50, F51 |
| `app/src/main/java/com/pocketstudio/app/remix/CutWave.kt` | DECOUPE | F51 |
| `app/src/main/java/com/pocketstudio/app/remix/PadPick.kt` | DECOUPE | F50 |
| `project-model/src/main/kotlin/com/pocketstudio/model/History.kt` | DECOUPE | F20 |
| `app/src/main/java/com/pocketstudio/app/export/ExportCheck.kt` | EXPORT | F09 |
| `app/src/main/java/com/pocketstudio/app/export/ExportOptions.kt` | EXPORT | F09, F31 |
| `app/src/main/java/com/pocketstudio/app/export/ExportReport.kt` | EXPORT | F31 |
| `app/src/main/java/com/pocketstudio/app/export/ExportService.kt` | EXPORT | F09, F30 |
| `app/src/main/java/com/pocketstudio/app/export/MyExports.kt` | EXPORT | F09, F30 |
| `app/src/main/java/com/pocketstudio/app/export/ShareSheet.kt` | EXPORT | F09, F30, F31 |
| `app/src/main/java/com/pocketstudio/app/export/ShareSongUi.kt` | EXPORT | F09 |
| `app/src/main/java/com/pocketstudio/app/export/video/VideoSheet.kt` | EXPORT | F31 |
| `app/src/main/assets/recette.json` | GUIDE | F56 |
| `app/src/main/java/com/pocketstudio/app/analysis/AnalysisViews.kt` | GUIDE | F55 |
| `app/src/main/java/com/pocketstudio/app/guide/GuideChecks.kt` | GUIDE | F55 |
| `app/src/main/java/com/pocketstudio/app/guide/GuidePanel.kt` | GUIDE | F55, F56 |
| `app/src/main/java/com/pocketstudio/app/guide/GuideViewModel.kt` | GUIDE | F56 |
| `app/src/main/java/com/pocketstudio/app/help/ScreenHelp.kt` | GUIDE | F56 |
| `app/src/main/java/com/pocketstudio/app/learn/GlossaryPage.kt` | GUIDE | F56 |
| `app/src/main/java/com/pocketstudio/app/recette/RecetteScreen.kt` | GUIDE | F56 |
| `app/src/main/java/com/pocketstudio/app/settings/LanguagePicker.kt` | GUIDE | F56, F57 |
| `app/src/main/java/com/pocketstudio/app/settings/Notation.kt` | GUIDE | F57 |
| `app/src/main/java/com/pocketstudio/app/settings/SettingsScreen.kt` | GUIDE | F57 |
| `app/src/main/java/com/pocketstudio/app/live/LiveCellMenu.kt` | LIVE | F12 |
| `app/src/main/java/com/pocketstudio/app/live/LiveScreen.kt` | LIVE | F12 |
| `project-model/src/main/kotlin/com/pocketstudio/model/Live.kt` | LIVE | F12 |
| `app/src/main/java/com/pocketstudio/app/mixer/AutomationCard.kt` | MIXEUR | F13 |
| `app/src/main/java/com/pocketstudio/app/mixer/Console.kt` | MIXEUR | F35, F36 |
| `app/src/main/java/com/pocketstudio/app/mixer/EffectsBox.kt` | MIXEUR | F36 |
| `app/src/main/java/com/pocketstudio/app/mixer/EffectsPanel.kt` | MIXEUR | F35 |
| `app/src/main/java/com/pocketstudio/app/mixer/MasterLoudness.kt` | MIXEUR | F35 |
| `app/src/main/java/com/pocketstudio/app/mixer/MixerScreen.kt` | MIXEUR | F13, F35, F36 |
| `app/src/main/java/com/pocketstudio/app/mixer/QuickFx.kt` | MIXEUR | F36 |
| `app/src/main/java/com/pocketstudio/app/mixer/SimpleMix.kt` | MIXEUR | F13, F36 |
| `app/src/main/java/com/pocketstudio/app/mixer/WhatPlays.kt` | MIXEUR | F37 |
| `app/src/main/java/com/pocketstudio/app/session/PartSheet.kt` | MORCEAU | F14, F38, F40, F41 |
| `app/src/main/java/com/pocketstudio/app/session/SessionScreen.kt` | MORCEAU | F14, F38, F39, F40, F41, F42 |
| `app/src/main/java/com/pocketstudio/app/session/SongChords.kt` | MORCEAU | F14 |
| `app/src/main/java/com/pocketstudio/app/session/TimelineScreen.kt` | MORCEAU | F14, F41 |
| `app/src/main/java/com/pocketstudio/app/ui/PartHeader.kt` | MORCEAU | F14, F41 |
| `project-model/src/main/kotlin/com/pocketstudio/model/Scenes.kt` | MORCEAU | F42 |
| `ui-components/src/main/java/com/pocketstudio/ui/Adaptive.kt` | MORCEAU | F38 |
| `app/src/main/java/com/pocketstudio/app/padlive/Challenge.kt` | PADLIVE | F15, F43, F44 |
| `app/src/main/java/com/pocketstudio/app/padlive/HeldFx.kt` | PADLIVE | F43 |
| `app/src/main/java/com/pocketstudio/app/padlive/PadLiveA11y.kt` | PADLIVE | F43, F46 |
| `app/src/main/java/com/pocketstudio/app/padlive/PadLiveController.kt` | PADLIVE | F15, F44 |
| `app/src/main/java/com/pocketstudio/app/padlive/PadLivePages.kt` | PADLIVE | F15, F43 |
| `app/src/main/java/com/pocketstudio/app/padlive/PadLiveScreen.kt` | PADLIVE | F15, F43, F44, F45, F46 |
| `app/src/main/java/com/pocketstudio/app/padlive/PadModes.kt` | PADLIVE | F45 |
| `app/src/main/java/com/pocketstudio/app/padlive/PartyMode.kt` | PADLIVE | F45 |
| `app/src/main/java/com/pocketstudio/app/padlive/PerfShare.kt` | PADLIVE | F45 |
| `app/src/main/java/com/pocketstudio/app/padlive/PlayedTake.kt` | PADLIVE | F15 |
| `app/src/main/java/com/pocketstudio/app/padlive/PlayedTakeSheet.kt` | PADLIVE | F43 |
| `engine/src/main/cpp/core/ClipLauncher.cpp` | PADLIVE | F46 |
| `project-model/src/main/resources/i18n/*/padlive.json` | PADLIVE | F43 |
| `project-model/src/main/resources/i18n/id/padlive.json` | PADLIVE | F46 |
| `project-model/src/main/resources/i18n/ja/padlive.json` | PADLIVE | F46 |
| `project-model/src/main/resources/i18n/pt-BR/padlive.json` | PADLIVE | F46 |
| `app/src/main/java/com/pocketstudio/app/audiotracks/AudioTracksScreen.kt` | PISTES | F19 |
| `app/src/main/java/com/pocketstudio/app/remix/RemixFromHome.kt` | REMIX | F21 |
| `app/src/main/java/com/pocketstudio/app/remix/RemixScreen.kt` | REMIX | F21, F52 |
| `app/src/main/java/com/pocketstudio/app/remix/SeparationJob.kt` | REMIX | F21, F52 |
| `app/src/main/java/com/pocketstudio/app/remix/SeparationService.kt` | REMIX | F52 |
| `app/src/main/java/com/pocketstudio/app/remix/SongImportSheet.kt` | REMIX | F21, F52, F53 |
| `app/src/main/java/com/pocketstudio/app/remix/StemBoard.kt` | REMIX | F53 |
| `app/src/main/java/com/pocketstudio/app/remix/StemBoardRouter.kt` | REMIX | F21, F53 |
| `app/src/main/java/com/pocketstudio/app/remix/StemBoardScreen.kt` | REMIX | F53 |
| `app/src/main/java/com/pocketstudio/app/rhythm/RhythmScreen.kt` | RYTHME | F22, F54 |
| `app/src/main/java/com/pocketstudio/app/record/RecordBar.kt` | SYNTH | F17, F18 |
| `app/src/main/java/com/pocketstudio/app/synth/ChordPads.kt` | SYNTH | F18 |
| `app/src/main/java/com/pocketstudio/app/synth/FloatingKeyboard.kt` | SYNTH | F18, F49 |
| `app/src/main/java/com/pocketstudio/app/synth/PianoRoll.kt` | SYNTH | F17, F18, F47, F48 |
| `app/src/main/java/com/pocketstudio/app/synth/ScaleKeys.kt` | SYNTH | F17 |
| `app/src/main/java/com/pocketstudio/app/synth/SynthScreen.kt` | SYNTH | F17, F18, F47, F48, F49 |
| `app/src/main/java/com/pocketstudio/app/synth/TakeLoop.kt` | SYNTH | F18, F49 |
| `app/src/main/java/com/pocketstudio/app/synth/TrackAdd.kt` | SYNTH | F18 |
| `app/src/main/java/com/pocketstudio/app/synth/TrackBar.kt` | SYNTH | F49 |
| `project-model/src/main/resources/i18n/ar/` | TEXTES | F58 |
| `project-model/src/main/resources/i18n/ar/mots_simples.json` | TEXTES | F58 |
| `project-model/src/main/resources/i18n/en/` | TEXTES | F60 |
| `project-model/src/main/resources/i18n/hi/` | TEXTES | F58, F60 |
| `project-model/src/main/resources/i18n/id/` | TEXTES | F60 |
| `project-model/src/main/resources/i18n/it/` | TEXTES | F60, F61 |
| `project-model/src/main/resources/i18n/ja/` | TEXTES | F61 |
| `project-model/src/main/resources/i18n/ko/` | TEXTES | F61 |
| `project-model/src/main/resources/i18n/nl/` | TEXTES | F61 |
| `project-model/src/main/resources/i18n/pl/` | TEXTES | F58, F62 |
| `project-model/src/main/resources/i18n/pl/nav.json` | TEXTES | F58 |
| `project-model/src/main/resources/i18n/tr/` | TEXTES | F63 |
| `project-model/src/main/resources/i18n/zh-CN/` | TEXTES | F63 |
| `app/src/main/java/com/pocketstudio/app/tuto/TutoController.kt` | TUTO | F06 |
| `app/src/main/java/com/pocketstudio/app/tuto/TutoPanel.kt` | TUTO | F06 |
| `app/src/main/java/com/pocketstudio/app/tuto/TutoReadability.kt` | TUTO | F06 |
| `project-model/src/main/kotlin/com/pocketstudio/model/tuto/TutoChecks.kt` | TUTO | F06, F23 |
| `project-model/src/main/kotlin/com/pocketstudio/model/tuto/TutoCourse.kt` | TUTO | F06, F23 |
| `project-model/src/main/kotlin/com/pocketstudio/model/tuto/TutoKind.kt` | TUTO | F23 |
| `project-model/src/main/resources/i18n/*/tuto*.json` | TUTO | F06 |
| `project-model/src/main/resources/tutos/detroit.json` | TUTO | F23 |

## Parties hors couloir

Ces parties d'un défaut touchent un fichier d'un autre couloir : elles ne sont pas dans la liste « Fichiers » du lot. Le lot fait sa part ; si la partie hors couloir reste à faire, il l'écrit dans son « fini » et le chef l'ajoute au prochain lot du couloir indiqué.

| défaut | lot | fichier hors couloir | couloir qui le fera |
|---|---|---|---|
| SEA-72 | F01 | `project-model/src/main/resources/guides/common.json` | GUIDE |
| TUTOB-31 | F01 | `project-model/src/main/kotlin/com/pocketstudio/model/tuto/TutoKit.kt` | TUTO |
| TUTOB-31 | F01 | `app/src/main/java/com/pocketstudio/app/tuto/TutoPanel.kt` | TUTO |
| TUTOA-21 | F02 | `app/src/main/java/com/pocketstudio/app/tuto/TutoPanel.kt` | TUTO |
| TUTOA-21 | F02 | `app/src/main/java/com/pocketstudio/app/library/SoundLibraryViewModel.kt` | BIBLIO |
| DIALOG-07 | F02 | `app/src/main/java/com/pocketstudio/app/mixer/EffectsBox.kt` | MIXEUR |
| CMA-58 | F03 | `app/src/main/java/com/pocketstudio/app/guide/GuidePanel.kt` | GUIDE |
| DIALOG-46 | F03 | `app/src/main/java/com/pocketstudio/app/projects/ProjectsScreen.kt` | ACCUEIL |
| DIALOG-80 | F03 | `project-model/src/main/kotlin/com/pocketstudio/model/StarterWizard.kt` | ASSISTANT |
| SEA-03 | F03 | `app/src/main/java/com/pocketstudio/app/session/SessionScreen.kt` | MORCEAU |
| SEA-04 | F04 | `app/src/main/java/com/pocketstudio/app/session/SessionScreen.kt` | MORCEAU |
| SEA-19 | F04 | `app/src/main/java/com/pocketstudio/app/guide/GuidePanel.kt` | GUIDE |
| SEA-52 | F04 | `app/src/main/java/com/pocketstudio/app/session/TimelineScreen.kt` | MORCEAU |
| SONS-87 | F05 | `app/src/main/java/com/pocketstudio/app/rhythm/RhythmScreen.kt` | RYTHME |
| CMA-47 | F06 | `app/src/main/java/com/pocketstudio/app/mixer/AutomationCard.kt` | MIXEUR |
| SONS-83 | F06 | `app/src/main/java/com/pocketstudio/app/rhythm/RhythmScreen.kt` | RYTHME |
| SEA-18 | F07 | `app/src/main/java/com/pocketstudio/app/remix/RemixFromHome.kt` | REMIX |
| SEA-76 | F07 | `app/src/main/java/com/pocketstudio/app/tuto/TutoResume.kt` | TUTO |
| LP-77 | F08 | `app/src/main/java/com/pocketstudio/app/settings/SettingsScreen.kt` | GUIDE |
| SEA-61 | F09 | `app/src/main/java/com/pocketstudio/app/ui/TopBar.kt` | BARRE |
| SEA-54 | F09 | `app/src/main/java/com/pocketstudio/app/mixer/MixerScreen.kt` | MIXEUR |
| DIALOG-81 | F10 | `project-model/src/main/resources/i18n/*/` | TEXTES |
| CMA-103 | F12 | `app/src/main/java/com/pocketstudio/app/record/RecordBar.kt` | SYNTH |
| SEA-60 | F13 | `app/src/main/java/com/pocketstudio/app/export/ExportCheck.kt` | EXPORT |
| SEA-05 | F14 | `app/src/main/java/com/pocketstudio/app/ui/PlayStrip.kt` | BARRE |
| LP-60 | F14 | `app/src/main/java/com/pocketstudio/app/padlive/PlayedTake.kt` | PADLIVE |
| SONS-21 | F16 | `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt` | COQUILLE |
| SONS-01 | F16 | `project-model/src/main/resources/i18n/*/tuto*.json` | TUTO |
| SONS-64 | F17 | `project-model/src/main/kotlin/com/pocketstudio/model/tuto/TutoChecks.kt` | TUTO |
| SONS-38 | F17 | `project-model/src/main/resources/i18n/*/tuto*.json` | TUTO |
| SONS-77 | F18 | `app/src/main/java/com/pocketstudio/app/audiotracks/AudioTracksScreen.kt` | PISTES |
| SONS-29 | F18 | `project-model/src/main/resources/i18n/*/tuto*.json` | TUTO |
| CMA-04 | F20 | `app/src/main/java/com/pocketstudio/app/remix/StemBoardModel.kt` | REMIX |
| CMA-09 | F21 | `app/src/main/java/com/pocketstudio/app/session/SessionScreen.kt` | MORCEAU |
| DIALOG-32 | F24 | `app/src/main/java/com/pocketstudio/app/ui/ModeChoice.kt` | BARRE |
| DIALOG-19 | F26 | `app/src/main/java/com/pocketstudio/app/library/WizardScreen.kt` | ASSISTANT |
| DIALOG-25 | F26 | `app/src/main/java/com/pocketstudio/app/guide/GuideViewModel.kt` | GUIDE |
| SEA-31 | F26 | `app/src/main/java/com/pocketstudio/app/ui/PartHeader.kt` | MORCEAU |
| DIALOG-94 | F27 | `app/src/main/java/com/pocketstudio/app/tuto/TutoPanel.kt` | TUTO |
| CMA-43 | F27 | `app/src/main/java/com/pocketstudio/app/synth/SynthScreen.kt` | SYNTH |
| DIALOG-59 | F28 | `app/src/main/java/com/pocketstudio/app/session/PartSheet.kt` | MORCEAU |
| DIALOG-61 | F28 | `app/src/main/java/com/pocketstudio/app/tuto/TutoController.kt` | TUTO |
| SONS-73 | F29 | `app/src/main/java/com/pocketstudio/app/record/RecordChoice.kt` | SYNTH |
| SEA-63 | F31 | `app/src/main/java/com/pocketstudio/app/ui/RenameProjectBar.kt` | COQUILLE |
| SEA-67 | F31 | `app/src/main/java/com/pocketstudio/app/mixer/MasterLoudness.kt` | MIXEUR |
| DIALOG-82 | F32 | `app/src/main/java/com/pocketstudio/app/synth/TrackBar.kt` | SYNTH |
| DIALOG-124 | F34 | `app/src/main/java/com/pocketstudio/app/library/SongGuide.kt` | BIBLIO |
| DIALOG-124 | F34 | `project-model/src/main/resources/i18n/ar/` | TEXTES |
| CMA-71 | F35 | `project-model/src/main/resources/i18n/*/tuto*.json` | TUTO |
| CMA-52 | F35 | `app/src/main/java/com/pocketstudio/app/tuto/TutoPanel.kt` | TUTO |
| SONS-54 | F36 | `app/src/main/java/com/pocketstudio/app/session/SessionScreen.kt` | MORCEAU |
| DIALOG-140 | F38 | `app/src/main/java/com/pocketstudio/app/mixer/WhatPlays.kt` | MIXEUR |
| SEA-12 | F39 | `app/src/main/java/com/pocketstudio/app/export/ShareSheet.kt` | EXPORT |
| SEA-68 | F41 | `app/src/main/java/com/pocketstudio/app/export/ShareSheet.kt` | EXPORT |
| TUTOB-54 | F41 | `project-model/src/main/kotlin/com/pocketstudio/model/tuto/TutoCourse.kt` | TUTO |
| SEA-13 | F42 | `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt` | COQUILLE |
| LP-12 | F44 | `app/src/main/java/com/pocketstudio/app/padlive/PadLiveRoute.kt` | COQUILLE |
| LP-29 | F44 | `app/src/main/java/com/pocketstudio/app/library/SoundShelfBrowser.kt` | BIBLIO |
| CMA-31 | F47 | `app/src/main/java/com/pocketstudio/app/tuto/TutoPanel.kt` | TUTO |
| TUTOB-47 | F48 | `project-model/src/main/kotlin/com/pocketstudio/model/tuto/TutoChecks.kt` | TUTO |
| CMA-29 | F48 | `app/src/main/java/com/pocketstudio/app/export/ShareSheet.kt` | EXPORT |
| SONS-47 | F49 | `app/src/main/java/com/pocketstudio/app/library/SoundShelfBrowser.kt` | BIBLIO |
| CMA-23 | F50 | `app/src/main/java/com/pocketstudio/app/guide/GuidePanel.kt` | GUIDE |
| LP-01 | F50 | `app/src/main/java/com/pocketstudio/app/live/LiveScreen.kt` | LIVE |
| TUTOA-13 | F54 | `app/src/main/java/com/pocketstudio/app/tuto/TutoPanel.kt` | TUTO |
| TUTOB-34 | F54 | `project-model/src/main/resources/i18n/ar/plurals.json` | C0 |
| TUTOB-34 | F54 | `project-model/src/main/resources/i18n/pl/plurals.json` | C0 |
| SEA-22 | F55 | `app/src/main/java/com/pocketstudio/app/session/SessionScreen.kt` | MORCEAU |
| SEA-39 | F55 | `app/src/main/java/com/pocketstudio/app/mixer/MixerScreen.kt` | MIXEUR |
| TUTOB-37 | F55 | `app/src/main/java/com/pocketstudio/app/tuto/TutoController.kt` | TUTO |
| LP-07 | F58 | `app/src/main/java/com/pocketstudio/app/library/WizardScreen.kt` | ASSISTANT |
| CMA-97 | F58 | `app/src/main/java/com/pocketstudio/app/help/ScreenHelp.kt` | GUIDE |
| CMA-96 | F58 | `app/src/main/java/com/pocketstudio/app/help/ScreenHelp.kt` | GUIDE |
| LP-19 | F62 | `app/src/main/java/com/pocketstudio/app/record/RecordBar.kt` | SYNTH |
| SONS-68 | F62 | `app/src/main/java/com/pocketstudio/app/rhythm/RhythmScreen.kt` | RYTHME |
| LP-17 | F63 | `app/src/main/java/com/pocketstudio/app/session/LivePadsCard.kt` | MORCEAU |

## Bloqués hors couloir (2026-12-11)

Défauts bloqués rapportés par les lots (EN-COURS.md et docs/lots/*.md), avec l'endroit exact et la raison.

| Défaut | Fichier:ligne | Raison |
|---|---|---|
| SEA-52 | `A/timeline/TimelineScreen.kt:320` | correction prête sur eq/l33-f04 00ed4518 ; fichier tenu par MORCEAU-7 |
| DIALOG-61 | `A/tuto/TutoController.kt:300` | correction sur eq/l33-t01 fe17a28af ; le tuto est tenu par TUTO-7 |
| SEA-42 (Pro) | `A/ui/AppRoot.kt:2990` | fichier tenu par COQUILLE-5 |
| SEA-22 | `A/ui/AppRoot.kt:2946` (guidePanelHeightDp) | fichier tenu par COQUILLE-5 |
| SEA-39 | `A/ui/AppRoot.kt:5365` (guidePanelHeightDp) | fichier tenu par COQUILLE-5 |
| DIALOG-19 (reste) | `A/library/WizardScreen.kt:355` (« Écouter ce style ») ; `A/synth/FloatingKeyboard.kt:103` (poignée) | WizardScreen tenu par ACCUEIL-ASSISTANT-1 |
| DIALOG-113 | `A/library/WizardScreen.kt:600` (PatternPreview, aussi :441 et :787) | clé neuve en 14 langues ; fichier tenu par ACCUEIL-ASSISTANT-1 |
| DIALOG-116 | `A/library/WizardScreen.kt:1056` ; `A/sounds/SoundLooks.kt:146` | clé « Analogique » partagée avec `A/instruments/PlaitsPanel.kt:43` |
| DIALOG-126 (reste) | `M/model/DrumArrangement.kt:170` | hors couloir d'ACCUEIL-ASSISTANT-1 |
| LP-78 (kick 909) | `M/model/StyleRecipes.kt:769` | hors couloir d'ACCUEIL-ASSISTANT-1 |
| DIALOG-83 | `M/model/i18n/I18n.kt:92` (AREAS) ; `A/rhythm/RhythmViewModel.kt:1543` | RhythmViewModel tenu par COQUILLE-5 |
| DIALOG-90 | `M/model/i18n/I18n.kt:92` (AREAS) ; `A/rhythm/RhythmViewModel.kt:1589` | RhythmViewModel tenu par COQUILLE-5 |
| CMA-62 | `M/model/Automation.kt:312` (STEPS = 64) ; `engine/src/main/cpp/core/Engine.h:348` (kSteps = 64) | touche le moteur : hors couloir du lot qui l'avait |
| SONS-54 (Mon morceau) | `A/session/SessionScreen.kt:281` | la carte est remplie par l'appelant ; fichier tenu par MORCEAU-7 |
| SONS-37 (reste) | `M/i18n/en/synth.json:129` (Legato) ; `M/i18n/en/synth.json:107` (Humanize) | hors couloir de paquet-13 |
| SONS-35 (famille) | `A/synth/SynthScreen.kt:737` | fichier tenu par paquet-13 |
| SEA-12 (reste) | `A/record/SongVersionsSheet.kt:57` et `:102` ; `A/guide/GuideViewModel.kt:541` ; `A/session/SongChords.kt:255` | GuideViewModel tenu par GUIDE-1 |
| SONS-85 | `A/ui/TopBar.kt:565` | clé « Partager » partagée avec le tuto ; nl interdit tant que TEXTES n'est pas entré |
| SEA-55 (Fréquence ja) | `A/export/ExportOptions.kt:145` ; `A/studio/StudioScreen.kt:116` | ja interdit tant que TEXTES n'est pas entré |
| DIALOG-108 | `M/i18n/pl/f57.json:5`, `M/i18n/pl/guide.json:36`, `M/i18n/pl/home.json:47` | pl interdit tant que TEXTES n'est pas entré |
| TUTOB-34 (pluriels) | `M/i18n/ar/plurals.json`, `M/i18n/pl/plurals.json` (clé du compte « à effacer ») | pl interdit tant que TEXTES n'est pas entré |
| SONS-68 | `A/rhythm/RhythmScreen.kt:1309` | fichier tenu par RYTHME-3 |
| TUTOB-34 (reste mineur) | `A/rhythm/RhythmScreen.kt:1146` | fichier tenu par RYTHME-3 |
| TUTO-7 (3 mineurs) | `M/model/tuto/TutoKind.kt:886` (DrumFill) | rapportés par TUTO-7 ; tuto tenu par TUTO-7 |
| COQUILLE-5 (restes) | `A/library/SoundShelfBrowser.kt:368` ; `PianoRollFoldableTest:62` | fichiers tenus par paquet-13 |
| TUTOA-45 | `A/library/SongGuide.kt:85` ; `M/model/learn/SoundGlossary.kt:83` | hors couloir de GUIDE-1 |
| DIALOG-137 | `A/help/ScreenHelp.kt:17` | traductions it/ja/ko/nl/pl/tr/zh-CN interdites tant que TEXTES n'est pas entré |
| CMA-96 | `A/help/Glossary.kt:17` | version prête sur eq/l33-aide a4bda9317 |
| CMA-97 | `A/session/LivePadsCard.kt:127` | version prête sur eq/l33-aide eab7072ed |
| LP-71 | `A/recette/RecetteModel.kt:46` et `:49` | recette.json et changelog.txt lus hors tr() : décision à prendre |

`A/` = `app/src/main/java/com/pocketstudio/app/`, `M/` = `project-model/src/main/` (kotlin/com/pocketstudio pour `M/model`, resources pour `M/i18n`).

## Lots suivants (2026-12-11, du plus grave au plus léger)

Aucun fichier en commun avec paquet-13, MORCEAU-7, RYTHME-3, COQUILLE-5, TUTO-7, GUIDE-1, TEXTES, ACCUEIL-ASSISTANT-1, ACID-REMIX-1 ni les dossiers i18n it/ja/ko/nl/pl/tr/zh-CN. Première étape de chaque lot : le test rouge de chaque défaut.

### S1 · MODELE-NOMS (5 gênes)
Défauts : DIALOG-24, DIALOG-25 (partie analyse), CMA-62, DIALOG-126 (reste), LP-78 (kick 909).
Fichiers :
- `project-model/src/main/kotlin/com/pocketstudio/model/DefaultNames.kt` (:128)
- `project-model/src/main/kotlin/com/pocketstudio/model/i18n/I18n.kt` (:240 seulement)
- `project-model/src/main/kotlin/com/pocketstudio/model/guide/GuideAnalyzer.kt` (:75)
- `project-model/src/main/kotlin/com/pocketstudio/model/Automation.kt` (:312)
- `engine/src/main/cpp/core/Engine.h` (:348)
- `project-model/src/main/kotlin/com/pocketstudio/model/DrumArrangement.kt` (:170)
- `project-model/src/main/kotlin/com/pocketstudio/model/StyleRecipes.kt` (:769)
Note : DIALOG-25 garde une part dans GuideViewModel.kt:462 (GUIDE-1) ; si le test rouge l'exige, « bloqué ».

### S2 · AIDE-ECRANS (5 gênes)
Défauts : TUTOA-45, DIALOG-137 (français seulement), CMA-96, CMA-97, LP-71.
Fichiers :
- `app/src/main/java/com/pocketstudio/app/library/SongGuide.kt`
- `project-model/src/main/kotlin/com/pocketstudio/model/learn/SoundGlossary.kt`
- `app/src/main/java/com/pocketstudio/app/help/ScreenHelp.kt`
- `app/src/main/java/com/pocketstudio/app/help/Glossary.kt`
- `app/src/main/java/com/pocketstudio/app/session/LivePadsCard.kt`
- `app/src/main/java/com/pocketstudio/app/recette/RecetteModel.kt`
Reprendre d'abord eq/l33-aide (a4bda9317, eab7072ed).

### S3 · ENREG-ARABE (4 gênes, 3 détails)
Défauts : SONS-73, SEA-12 (reste hors GuideViewModel), DIALOG-19 (poignée), SONS-37 (Legato, Humanize), SONS-23 (test à écrire), DIALOG-116, TUTOB-34 (pluriels ar).
Fichiers :
- `app/src/main/java/com/pocketstudio/app/record/RecordChoice.kt`
- `app/src/main/java/com/pocketstudio/app/record/SongVersionsSheet.kt`
- `app/src/main/java/com/pocketstudio/app/session/SongChords.kt`
- `app/src/main/java/com/pocketstudio/app/synth/FloatingKeyboard.kt`
- `project-model/src/main/resources/i18n/en/synth.json`
- `project-model/src/main/resources/i18n/ar/mots_simples.json`
- `project-model/src/main/resources/i18n/ar/plurals.json`
- `app/src/main/java/com/pocketstudio/app/sounds/SoundLooks.kt`
Note : DIALOG-116 garde une part dans WizardScreen.kt:1056 (ACCUEIL-ASSISTANT-1) ; la clé partagée se sépare dans SoundLooks.kt seulement.

### S4 · PREUVES (4 gênes, tests seulement)
Défauts : SEA-75 (barre du bas), SEA-77 (le morceau joue, premier lancement), DIALOG-94 (vrai panneau du tuto), SONS-01 (tous les tutos qui nomment une touche de la 303).
Fichiers : nouveaux tests seulement, sous `app/src/test/java/com/pocketstudio/app/home/`, `app/src/test/java/com/pocketstudio/app/ui/` et `project-model/src/test/kotlin/com/pocketstudio/model/tuto/` ; un test rouge = « bloqué » au chef avec fichier:ligne, sans corriger.

Après l'entrée des lots en attente : un lot TEXTES-2 (SONS-85, SEA-55 Fréquence ja, DIALOG-108, TUTOB-34 pluriels pl, DIALOG-137 traductions) et un lot COQUILLE-6 (SEA-22, SEA-39, SEA-42 Pro, DIALOG-83, DIALOG-90).

## Défauts sans fichier trouvé

Aucun : chaque défaut ouvert a au moins un fichier réel. Fichiers retrouvés à la main (TRI-BASE donnait un chemin vague ou faux) :

- `M/model/PackCatalog.kt` et `M/model/StarterWizard.kt` (TRI-BASE) n'existent pas : les fichiers sont `project-model/src/main/kotlin/com/pocketstudio/model/PackCatalog.kt` et `StarterWizard.kt`.
- Les dossiers de langue `pt` et `zh` s'appellent `pt-BR` et `zh-CN`.
- DIALOG-137 : le texte « Pages et packs » est dans `A/help/ScreenHelp.kt`.
- CMA-96 et CMA-97 : `i18n/pl/` plus l'aide d'écran `A/help/ScreenHelp.kt` (partie hors couloir).
- LP-77 : `A/ui/AppSpaces.kt` ; la liste help_steps est dans `A/settings/SettingsScreen.kt` (hors couloir).
- DIALOG-25 : `A/ui/ModeChoice.kt` et `A/guide/GuideViewModel.kt`. DIALOG-61 : `A/ui/TopBar.kt` et `A/tuto/TutoController.kt`. DIALOG-10 : `A/settings/LanguagePicker.kt` et `A/guide/GuidePanel.kt`.
- LP-62 : seulement `A/midi/MidiScreen.kt` (aucun texte MIDI dans `A/projects/`).
- GRILLE-PAD (sans identifiant dans les rapports, `docs/lots/L29-TUTO-3.md`) : phrase d'acceptation reformulée par le tri, à faire valider par le chef.

Défauts à vérifier avant de corriger : TUTOB-37 (non reproduit par L30-TUTO-3 : rejouer d'abord), TUTOB-32 (voulu, FAR_TEMPO : confirmer puis fermer), TUTOA-11 et SONS-83 (tentés par L28-TUTO-2 : à constater, pas à refaire).

## Relecture neuve (2026-12-07)

Un sous-agent neuf a vérifié 10 défauts tirés au hasard dans le code (SEA-67, LP-39, SEA-13, TUTOA-21, DIALOG-18, SONS-84, DIALOG-16, SONS-17, DIALOG-124, SONS-83) : 6 justes, 4 faux, corrigés ici :
- SEA-67 : la ligne du Mix vient de `A/mixer/MasterLoudness.kt` (pas MixerScreen.kt).
- SEA-13 : la longueur de la nouvelle partie se décide dans `project-model/.../model/Scenes.kt` (insertSongPart, via RhythmViewModel hors couloir).
- TUTOA-21 : la progression et le chargement du kit sont calculés dans `A/ui/AppRoot.kt` : passé de TUTO à COQUILLE.
- DIALOG-124 : flèches et virgules fabriquées par `project-model/.../model/i18n/Reading.kt` et `A/library/WizardScreen.kt` : passé de TEXTES à ASSISTANT.
- DIALOG-16 : ajout de `A/library/SoundLibraryViewModel.kt` (écoute immédiate).
Taux d'erreur mesuré : 4 sur 10. Chaque lot relit donc d'abord ses phrases contre le code et écrit « bloqué » au chef si le fichier n'est pas le bon, au lieu de sortir de son couloir.

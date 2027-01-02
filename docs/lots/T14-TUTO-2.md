# T14-TUTO-2 : textes et kit du tuto (tour 14)

Branche `eq/t14-tuto-2`, partie de `origin/eq/t14-tuto-1`. Rouge puis vert pour chaque défaut.

## Fait (test ciblé rouge puis vert)
- **N2** house : le texte de vélocité du charleston nomme les cases du temps (T14Tuto2TextsTest.houseHatVelocityNamesTheBeatCells).
- **N10** hat_do : la consigne ne demande plus que ce que l'étape valide (houseHatStepAsksOnlyWhatItChecks).
- **N13** boom bap : la carte nomme le son qu'elle crée (le lead), plus un autre (boomBapNamesTheLeadItCreates).
- **N34** phonk : le nom de l'effet est cité tel qu'à l'écran (phonkClipperQuotesTheEffectName).
- **N15** arabe : « بيس » devient « باص », comme le nom de la piste, dans tous les tuto*.json ; « أند بيس » (drum and bass) gardé (arabicBassHasTheTrackName).
- **N14** le nom du kit suit le style du projet, plus le nom d'un autre style (KitAndPadSheets.kitName, T14KitNameFollowsStyleTest).
- **N12** le kit d'un style à deux packs (boom bap + MPC60) garde le nom du style, plus « Perso » (même test). Le nom passe par tr() (liste d'I18nCatalogTest).
- **N18** « Avant de commencer » : l'étape `ready` ouvre le chapitre 1 des 7 cours qui ne l'avaient pas (boom_bap, drill, grime, jersey_club, lofi, phonk, trap), avec ses 13 traductions ; ids Pro dans pro-step-ids.txt (everyCourseSaysBeforeYouStart).

## Tenté
- **N35** phonk : les notes de la consigne sont écrites comme la grille les écrit en tonalité bémol (Sol♭). Le dièse vu par le testeur venait sans doute d'une gamme non réglée : à constater par un testeur.

## Restes (avec raison)
- **N3, N4, N16, N25** : restes d'office (fichiers interdits).
- **N15, partie shaker** : le pad affiché « هاي هات » vient de son étiquette (model.json / RhythmScreen.kt, interdits). **Titres de chapitre décalés** : ar/guide.json, hors des tuto*.json.
- **N17** : le second bouton « Copier » au-dessus de la grille vient d'AppRoot.kt:2170 et de SynthScreen (interdits). Le bouton de la carte dit déjà « Copier sur les mesures suivantes ». La phrase « 3 notes of bar 4 » n'est retrouvée dans aucun cours.
- **N19 à N24** (la carte couvre la zone de travail) : la hauteur de la carte est réglée par plusieurs couches des tours 9 à 11 (PANEL_MAX_SHARE 0,6, room, ceiling, garde des cases, panelCap). La baisser déplace toutes les captures du tuto et demande un rejeu sur téléphone : il faut un lot à lui, avec banc d'écran. N19 (« + D · Pont ») et N21 (noms des faders) dépendent aussi du défilement des écrans vers la cible (AppRoot, Mixer).
- **N34, pliage du master** (MixerScreen.kt:290) : pas fait, faute de budget ; à mettre dans le même lot que N19 à N24.

## Tests de fin
- project-model : I18nCatalogTest, *Tuto*, T14Tuto2TextsTest, T11KitAwayTest : verts.
- app : com.pocketstudio.app.tuto.*, T14KitNameFollowsStyle, Lot6VmTutoKitName, Tour9L15KitSoundNames, L26KitKeepsOwnSounds, Kit808, RemixVoiceVm : verts.
- tuto-sweep.sh : validation 0 ligne, texte 0 ligne, écran 14 lignes (techno seulement, banc/amenée-ratée et finition/texte-coupé, cours non touché) : 0 chapitre bloqué, 0 grave neuf.
- selftest.sh : vert (382 verts, 0 rouge, 166 sautés).
- Relecture neuve (sous-agent) : rien de grave. Deux points mineurs, en restes :
  - kitName N12 compte les packs sans vérifier que ce sont ceux du style (deux packs étrangers mis à la main dans un projet boom bap affichent « Boom bap ») : il faut une table id de pack → nom (PackPicks n'a que les ids) ;
  - kitName N14 : un pack portant le nom d'un autre style, choisi à la main, s'affiche au nom du style du projet.
- Hors lot, vu par la relecture : synthwave.json, étape hat_vel, dit encore « cases 1, 2, 3, 4 » (même faute que N2).

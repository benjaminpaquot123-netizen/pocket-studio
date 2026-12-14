# Tri des retours non faits de Benjamin (2026-12-14)

Lecteur-trieur, base `ccr-80af1a1b-mn0wec` @ 3d636267. Source : lignes `- [ ]` de `docs/RETOURS.md`.
Fichiers pris par les lots ouverts (aucune fiche ci-dessous ne les touche, sauf mention « attend ») :
reglage2 (ci.yml, THIRD_PARTY.md, app/build.gradle.kts, build.gradle.kts, libs.versions.toml, scripts/ci/garde-marbre.py + test),
robot-r1/r2/r4a (app/src/benTest/**), bancrejeux (scripts/bench/rejeu-defauts.sh, portail-paquet.txt, docs/audits/ultra/rejeux/**),
ec17-s17 (remix/RemixScreen.kt), cymbale (rhythm/RhythmViewModel.kt, ui/AppRoot.kt, MySounds.kt, PackKits.kt,
tutos/acid_techno.json, hard_techno.json, trance.json). Docs communs (DECISIONS, PROGRESS, RETOURS, EN-COURS…) : au chef.
`A` = `app/src/main/java/com/pocketstudio/app`, `T` = `app/src/test/java/com/pocketstudio/app`.

Compteur : 4 lots, 16 défauts (A 4, B 5, C 3, D 4). Ordre conseillé : A et D tout de suite ; C après le balayage
tuto-sweep ; B après l'entrée de ec17-s17 et de cymbale.

---

## Fiche A : écrans (acid, mix, choix du mode), 4 défauts
Rôle : correcteur. Branche : `eq/ecrans-1214` depuis la tête d'intégration du moment.
Défauts (RETOURS 2026-12-14 l.324, l.328 ; 2026-11-14 l.204) :
- A1 Acid défile. « Après « Écris-moi une ligne » (Pro : « Génère-moi un pattern »), l'écran descend tout seul
  jusqu'à la grille de la 303 : je vois mes notes sans faire défiler. » `A/acid/AcidScreen.kt` l.150-169 (bouton
  `acid_generate`, `StepGrid` dessous ; modèle BringIntoViewRequester l.424-435).
  Rouge : `T/AcidGenerateBringsGridTest#theGridComesIntoViewAfterWriteMeALine`.
- A2 Batterie dépliable, mode Simple. « Sur le Mix, une piste qui contient plusieurs sons (Batterie) montre en
  clair qu'elle s'ouvre (« Voir ses sons » ou un chevron net dans un bouton), pas seulement un petit triangle. »
  `A/mixer/SimpleMix.kt` l.233, l.385-396 (`mix_drums_expand`). Rouge : `T/MixDrumsExpandVisibleTest#theDrumsStripSaysItOpens`.
- A3 Même chose en Pro (raccord, CLAUDE.md « partout ») : `A/mixer/MixerScreen.kt`.
  Rouge : `T/MixDrumsExpandVisibleTest#theProMixerSaysTheDrumsOpen`.
- A4 Choix du mode. « Après « J'apprends », « Simple ou Pro ? » occupe l'écran : titre en haut, deux cartes
  au milieu, pas de grand vide sombre au-dessus. » `A/ui/ModeChoice.kt` l.76-151 (BoxWithConstraints, heightIn
  min = screen) ; `A/projects/NewProjectPage.kt` seulement si l'appel en dépend.
  Rouge : `T/ModeChoiceFillsScreenTest#theCardsStartInTheTopHalf` (Roborazzi + position de `mode_step`).
Fichiers permis : les 5 ci-dessus, leurs tests neufs, i18n `project-model/src/main/resources/i18n/*/` si texte neuf (14 langues).
Interdits : liste du haut, `A/tuto/**`, tutos/*.json, `A/remix/**`.
Fin : tests ciblés, `scripts/bench/garde-transverse.sh`, pré-vol textes (texte neuf), captures Roborazzi des
3 écrans touchés (écran entier, sans pastille REC), relecture neuve.

## Fiche B : remix et démarrage, 5 défauts (attend ec17-s17 et cymbale)
Rôle : correcteur. Branche : `eq/remix-1214`. Ouvrir seulement quand RemixScreen.kt et AppRoot.kt sont libres.
Défauts (RETOURS 2026-12-14 l.329, l.330 ; 2026-11-21 l.205) :
- B1 « L'avertissement dit « mémoire vive (RAM) », jamais « mémoire » seule : je ne confonds plus avec le
  stockage. » `A/remix/RemixMemory.kt` l.41-45, `A/remix/SeparationService.kt` l.229, l.269 ; i18n 14 langues.
  Rouge : `T/RemixMemoryWordingTest#theWarningSaysRam`.
- B2 « Le message ne montre jamais deux chiffres égaux (3,2 Go libres, il en faut 3,2) : arrondi honnête
  (vers le haut pour le besoin, vers le bas pour le libre). » Mêmes lignes. Rouge : `T/RemixMemoryWordingTest#neverTheSameTwoNumbers`.
- B3 « Pendant la séparation, sous la barre, une animation montre la chanson qui se sépare en batterie, basse,
  voix, reste ; même soin que l'animation d'entrée ; rien ne bouge si les animations sont coupées. » Nouveau
  `A/remix/SeparationAnim.kt` (Canvas, sans allocation par image), branché dans `A/remix/RemixScreen.kt`.
  Rouge : `T/SeparationAnimTest#theFourStemsAppearWhileSeparating`.
- B4 « Après une séparation en « nouveau projet », même après plusieurs Simple ↔ Pro, je retrouve en Simple un
  bouton clair vers mes pistes séparées pour les mettre dans le morceau. » `A/remix/RemixFromHome.kt`,
  `A/remix/StemBoardRouter.kt`, `A/ui/AppRoot.kt` (seul appelant de StemBoard). Lire d'abord : où le lien est perdu.
  Rouge : `T/StemsSurviveModeSwitchTest#simpleProSimpleStillShowsTheStems`.
- B5 « Après le logo, l'accueil arrive directement : le studio n'apparaît jamais, même 0,5 s. » `A/MainActivity.kt`
  l.48, l.107, `A/onboarding/BrandIntro.kt`, `A/ui/AppRoot.kt`. Rouge : `T/NoStudioFlashAtLaunchTest#welcomeFollowsTheLogo`
  (même symptôme que le retour du 2026-10-29 : retrouver le test ancien et dire pourquoi il n'a pas tenu).
Interdits : liste du haut sauf RemixScreen.kt et AppRoot.kt une fois libres ; `A/tuto/**`, `A/mixer/**`, `A/acid/**`.
Fin : tests ciblés, garde transverse, pré-vol textes, captures Remix (séparation, avertissement) et accueil, relecture neuve.

## Fiche C : tuto techno, 3 défauts (zone tuto : un lot à la fois)
Exception assumée au minimum de 4 : le tuto est une seule zone, rien d'autre n'y est en attente.
N'entre qu'après `scripts/bench/tuto-sweep.sh` (0 chapitre bloqué, 0 grave neuf). Branche : `eq/tuto-parties-1214`.
- C1 « Chapitre « Comprendre les parties » : après l'Intro, l'étape suivante est l'Intro 2, puis le Drop. »
  `tutos/techno.json` l.357-408 (map_intro, map_intro2, map_drop) ; `A/tuto/TutoController.kt` settled() l.176,
  heardPart() l.1017-1027, avance l.412-428 ; `project-model/.../tuto/TutoPlay.kt` l.115, l.143.
  Rouge : `T/TechnoMapIntro2NotSkippedTest#afterTheIntroTheIntro2IsShown`.
- C2 « « Déjà fait ! » ne s'affiche que pour une étape vraiment faite : jamais sur le Drop quand je viens
  d'écouter l'Intro. » `A/tuto/TutoController.kt` l.1083, l.1178 ; `A/tuto/TutoPanel.kt` l.1198, l.1454, l.1671.
  Rouge : `T/TechnoMapIntro2NotSkippedTest#alreadyDoneOnlyForADoneStep`.
- C3 (RETOURS l.327, 2026-12-14 soir) « La dernière écoute, la Montée (première case de la deuxième ligne de la
  carte), s'affiche aussi : Intro, Intro 2, Drop, Break, Montée, chacune à son tour. » Mêmes fichiers ; une étape
  sur deux sautée laisse penser à une écoute qui coche aussi l'étape suivante. Rouge :
  `T/TechnoMapIntro2NotSkippedTest#everyListenStepIsShownInOrder` (les cinq étapes map_* vues une à une).
Si la cause est dans les données : acid_techno.json a la même suite (pris par cymbale) → noter au chef, ne pas y toucher.
Interdits : liste du haut, autres tutos/*.json. Fin : tests ciblés, garde transverse, tuto-sweep sur techno, relecture neuve.

## Fiche D : son des styles, 4 défauts (lot écoute)
Rôle : correcteur avec banc. Branche : `eq/son-styles-1214`. Diagnostic mesuré avant toute correction.
- D1 « Pop : le kick sonne comme un kick (rond, net), pas « bizarre ». » (l.316)
- D2 « Pop : la mélodie n'est plus ringarde (rythme et notes moins scolaires). » (l.316)
- D3 « Acid techno : on entend la ligne acid (303) dans la moitié « après ». » (l.317)
- D4 « DnB : plus de salade de percussions » ; reste du tri v29 : break à db = -20 (l.318).
Fichier : `project-model/src/main/kotlin/com/pocketstudio/model/StyleRecipes.kt` (+ ses tests). Rouge par mesure :
`StyleRecipesListenTest#popKickIsPunchy`, `#acidTechnoAcidAudible`, `#dnbBreakNotBuried` (niveaux par piste via le rendu).
Interdits : liste du haut (PackKits.kt, MySounds.kt), tutos/*.json. Fin : `./scripts/host-tests.sh`, `scripts/live-bench.sh`,
un MP3 avant-après par style (40 s, 1 s, 40 s) publié en Artifact privé, url dans le « fini ».

Règles finales de chaque fiche (gabarit v3) : « Demander au chef » (hors liste = « bloqué : … ») ; « Travailler en
silence » (un seul message : « fini <sha> » ou « bloqué : … ») ; « Regrouper ses lectures » (un appel groupé, par tranches).

---

## Hors tri (pas de lot ici, raison)
- l.30 idée MIDI, l.42-43 audit son pro : idées, pas de défaut ; au chef de les planifier.
- l.206-231, l.308, l.310 : écoutes kicks et styles anciennes, reprises par la fiche D ou déjà dans KICK-2/3.
- l.303-306, l.319-320 : rapports robot (lots robot-r1/r2/r4a ouverts).
- l.321-322 titre « BenStudio Test v26 » : D26, lot R1.
- l.323 cymbale/charleston : lot cymbale ouvert.

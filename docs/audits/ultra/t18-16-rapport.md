# Rapport du lot T18-16 (correcteur, 2026-12-29)

État : « tenté », jamais « corrigé » (un testeur neuf doit le constater). Branche `eq/t18-16`, partie de `dd0573e04`, sans fusion.
Rouges `e0e278676a`, `17cba10c5f`, `b0eedb1919`, `ff369fe264` ; verts `1d512cfc38`, `80664c65db`, `6c81c13e07`, `0fd50ad2ca`, puis le nom de la piste dans le mot de confirmation (V2-138). Après la relecture, deux autres rouges puis verts (V2-138) : `01f1d41780` puis `14b53c386c` (fiche d'un pad, prise audio, partie jouée deux fois), `cf718582ea` puis `55f16323ec` (deux parties du même nom). Tests seuls : `40f44d1675`, `6cdff171cd`.
Choix : `docs/decisions/t18-16.md`.

| Défaut | Gravité | État | Preuve |
|---|---|---|---|
| V2-138 | gêne | tenté | T1816ReuseMotifTest#theMotifIsInThePartChosen ; #aPartWhereTheTrackIsSilentPlaysIt ; T1816ReuseMotifCasesTest (5 tests, 4 rouges avant) |
| V2-119 | gêne | tenté | T1816RetirerTest#retirerStaysInTheTracksEffects |
| V1-050 | gêne | déjà fait (C18T-56) | T1816ReprendreEtapeTest, vert d'emblée ; les deux moitiés : #itGoesOnAt… (son, mélodie, arrangement), #withNoFirstSongBegunNothingSaysReprendre, #withNoSongAtAllThereIsNoContinuer |
| V2-096 | gêne | tenté | T1816LayersBackTest#backInTheSoundsShowsTheLayers |
| V2-114 | gêne | tenté | T1816ClavierGammeTest#theKeyboardIsInTheSongsKey ; #aSongWithoutAKeyLeavesTheKeyboardAsItIs (garde) |
| V1-066 | gêne | déjà fait | T1816LaSuiteTest, vert d'emblée (Simple, et Pro en grand texte) |

Phrases d'acceptation :
- V2-138 : « Je touche « Réutiliser ce motif dans une autre partie », je choisis une partie : le motif y est. »
- V2-119 : « Je touche « Retirer » : je reste dans la liste des effets de la même piste. »
- V1-050 : « Sans rien de commencé, « Continuer » n'apparaît pas ; sinon il reprend à l'étape où j'étais. »
- V2-096 : « Dans la liste des sons d'une couche, je fais retour : le panneau des couches est là. »
- V2-114 : « J'ouvre le clavier depuis la carte du Guide : il est déjà réglé sur la gamme du morceau. »
- V1-066 : « Je touche « ↓ La suite » dans la carte du Guide : la carte descend et montre la suite. »

V1-066, à savoir : tant que la page peut descendre, « ↓ La suite » descend la page (règle testée T12-19, gardée comme demandé) ; la carte ne descend qu'au bout de la page. La phrase n'est donc tenue mot pour mot qu'à ce moment-là.

tests: T1816ReuseMotifTest, T1816ReuseMotifCasesTest, T1816RetirerTest, T1816ReprendreEtapeTest, T1816LayersBackTest, T1816ClavierGammeTest, T1816LaSuiteTest

fichiers: app/src/main/java/com/pocketstudio/app/guide/TrackSheet.kt, app/src/main/java/com/pocketstudio/app/guide/GuidePanel.kt, app/src/main/java/com/pocketstudio/app/ui/AppRootTrackSheet.kt, app/src/main/java/com/pocketstudio/app/ui/AppRootGuide.kt, app/src/main/java/com/pocketstudio/app/ui/AppRootGuideGo.kt

Ajouté au paquet 54 : fichiers écrits par ce lot et oubliés de la ligne au-dessus (code inchangé).

fichiers: app/src/test/java/com/pocketstudio/app/nav/T1816ClavierGammeTest.kt, app/src/test/java/com/pocketstudio/app/nav/T1816LaSuiteTest.kt, app/src/test/java/com/pocketstudio/app/nav/T1816LayersBackTest.kt, app/src/test/java/com/pocketstudio/app/nav/T1816ReprendreEtapeTest.kt, app/src/test/java/com/pocketstudio/app/nav/T1816RetirerTest.kt, app/src/test/java/com/pocketstudio/app/nav/T1816ReuseMotifCasesTest.kt, app/src/test/java/com/pocketstudio/app/nav/T1816ReuseMotifTest.kt

chemin: Fiche de piste, « Réutiliser ce motif dans une autre partie » | test: T1816ReuseMotifTest#theMotifIsInThePartChosen
chemin: Guide, « Voilà ce que j'ai mis », « Retirer » | test: T1816RetirerTest#retirerStaysInTheTracksEffects
chemin: Couches d'une piste, sons d'une couche, retour | test: T1816LayersBackTest#backInTheSoundsShowsTheLayers
chemin: Guide, « Ouvrir le clavier » | test: T1816ClavierGammeTest#theKeyboardIsInTheSongsKey

corrige: V2-138 | gravité: moyen
corrige: V2-119 | gravité: moyen
corrige: V1-050 | gravité: moyen
corrige: V2-096 | gravité: moyen
corrige: V2-114 | gravité: moyen
corrige: V1-066 | gravité: moyen

## Vérifications
- T1816 (18 tests) verts sur `55f16323ec`, avec les anciens tests des fichiers touchés : TrackSheetTest, GuideStagesPanelTest, GuideAuditTest, LaunchFlowTest, GuideStartTest, L31GuideSpotTest, C18t43GuideTest, C18t56ReprendreTest, Tour6GuideCoversTest, RepGuideScreenTest, Tour6GuideCoquilleLookTest, Tour7GuideTargetInPanelTest, C18t08GuidePanelTest, L31GuideMelodyInReachTest, RepGuideMacrosSheetTest, RepRestesASendsTest, Tour10CouleursLookTest, ArchitectureRulesTest. Aucun ancien test changé.
- Captures regardées en entier (400 x 890), non commitées : liste des parties, parties du morceau après le choix, liste des effets après « Retirer », clavier en « Gamme ». La première montrait « « inst:0 » rejoue dans… » : corrigé et testé.
- Garde transverse sur `55f16323ec` : VERT, 48 classes, 757 tests.
- Self-test sur `55f16323ec` : vert, 401 verts, 0 rouge, 0 en quarantaine, 168 sautés.
- Aucun texte neuf, donc aucun catalogue écrit.
- Pas entendu sur un téléphone : pendant la lecture, le motif réutilisé s'entend au prochain passage de la partie ; les tests tournent sans moteur audio.

## Limites dites
- V2-138 : le mot « rejoue dans » est la phrase qui existait déjà ; il est dit aussi quand la piste y jouait un autre motif. Pour un pad, c'est toute la batterie qui vient. Une prise audio posée sur le morceau n'a pas le lien. Si la partie montrée ne contient pas le motif, il vient de la première partie du morceau qui l'a, et rien ne dit laquelle (il faudrait un texte neuf).
- V2-096 : prouvé avec le retour envoyé à la feuille ; à essayer sur un vrai téléphone.
- V2-114 : si les accords ou la vue Notes étaient restés ouverts, ils peuvent cacher le clavier réglé (non rejoué).

## Vu en passant, hors de mes fichiers
- `rhythm/RvmLiveMute.kt:68` (`liveColumnName`) ne connaît pas la première piste d'instrument : tout message qui s'en sert dit « inst:0 » au lieu de « Basse » ; `rhythm/RvmScenes.kt:138` (`togglePartTrackBody`, une case « Quand » touchée) l'appelle de la même façon. Lu, pas rejoué. Ligne voulue : `p.instrumentTracks` à la place de `p.tracks`.

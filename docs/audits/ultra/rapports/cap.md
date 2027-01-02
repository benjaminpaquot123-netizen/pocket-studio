# Lot CAP : rapport (branche eq/lot-cap, 2026-12-02)

## Fait
| Défaut | État | Preuve |
|---|---|---|
| BANC-1 BrandTest | vert | b9c05fcc (rouge) → 95537ea2 (vert) : la capture vient du vrai écran d'accueil |
| BANC-2 (+MISC-15) Tour9MixCapturesTest | vert | mêmes commits ; mix_simple n'est plus voilé, il montre l'écran réel |
| BANC-3 ScreenshotTest l. 1223 | vert | mêmes commits ; l'état capturé est celui que dit le test |
| CAP-INSTAB | vert | 4c41e87c. Cause : la lueur (ripple) laissée par les touchers d'avant donnait une trace grise qui changeait d'un passage à l'autre. Retirée : les boutons se pressent par l'action sémantique OnClick, sans doigt. Rouge mesuré avant : 3 passages, images différentes. Vert : 20 passages record de Tour6GuideCoquilleLookTest + NavScreenshotTest + RemixChantier10Test, 20 × BUILD SUCCESSFUL, md5 des 98 images nav/ et tour6/ identiques au passage 1 à chaque fois |
| CAP-NAV / CAP-AIDE / CAP-PLACE | vert | eaf833a7 : 136 références réenregistrées (nav 24, tour6 21, le reste ScreenshotTest, i18n, scale130, brand, tour9). Chaque image regardée en entier (ancienne, nouvelle, différence) |
| SCEN-VRAIS | vert, sans changement | correctif déjà dans la base ; 10 passages de suite verts (XML : 0 échec) |
| mo27 | test vert | LinkRowEverywhereTest vert sans changement |

Vérification finale : verify Roborazzi + tests des 10 classes (Nav, Tour6, Remix10, Screenshot, I18n, UiScale, Brand, Tour9, LinkRowEverywhere, ScenariosVraisEcrans) : 502 tests, 0 échec (les sauts sont ceux d'I18n et d'UiScale, déjà là avant). `shards.py policy` OK.

## Pas fait (hors liste)
- **F060r** (tom synthwave sur « Rim ») : la voix vient de `StyleRecipes.kt` (synthwave, Role.Perc, voice 8 = Rim), hors des fichiers permis. À rouvrir avec ce fichier.
- **mo27**, sur les écrans : le test passe, mais les écrans dont le bouton-lien orange diffère ne sont pas dans la liste. À découper par fichier d'écran.
- **BANC-4** : sans objet. L'enum Lang n'a pas de russe, donc I18nScreenshotTest n'a pas de capture russe.
- **UiScale** : seules ses images (scale130/*) sont réenregistrées. Le code n'est pas touché, il n'est pas dans la liste.

## Ce qu'on voit dans les nouvelles images (choix de l'appli, pas du lot)
- Petite flèche « › » au bord des rangées qui défilent ; « projet » devient « morceau » ; titre du morceau en entier dans la barre du haut ; accents verts passés à l'orange ; accueil sombre.
- À noter pour le design : « Acid 303 » passe sur deux lignes dans la barre du Live (live_tempo_banner, live_cell_copy, live_first_loop, live_grid_b) ; top_bar à la largeur la plus étroite : le nom du morceau disparaît, il ne reste qu'une coche sur le dossier ; en-tête du Guide sur deux lignes à 130 % (déjà avant) ; en turc à 130 %, le bouton annuler sort de la barre du haut.

## Relecture neuve (sous-agent à l'aveugle) : rien de bloquant
- BANC-1/2 : corrigés dans le banc de test, pas dans l'appli (le fond blanc venait du banc). Le contrôle du pixel de coin reste faible : il ne lit ni MainActivity ni windowBackground. Ne pas dire « corrigé côté appli ».
- BANC-3 : le nouveau contrôle (aucun « INSTRUMENT_ » à l'écran) lit les noms écrits par le test. Le chemin réel, de l'index des packs aux noms, n'est pas couvert.
- CAP-INSTAB : `press()` (action OnClick) ne sert qu'aux captures des pages. Ces captures ne prouvent plus que l'onglet est atteignable au doigt sous une surcouche ; d'autres tests le touchent au doigt.
- Pas de code de débogage oublié, pas d'import inutile ; aucun fichier de l'appli touché.

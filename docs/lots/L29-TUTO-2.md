# L29-TUTO-2 : rapport (tuto 3/6 suite)

Branche `eq/l29-tuto-2`, base 51d387b90.

## Corrigés (tentés, à constater par un testeur neuf)
- TUTOA-54 : feuille de tonalité ouverte sans choix d'avance, pas de saut (b7da97c9 / 636e9197).
- TUTOA-60 : le « Bravo » du chapitre arrive sur sa dernière étape, vue cochée (5e4dff51 / 04e80c2a).
- CI-L05 : TutoLot4Test suit les boutons gardés de TUTOA-32 ; consigne swing allemande raccourcie, Pro sous son cliquet (2c69b8ba, 345d70fc).
- TUTOA-65 : l'étape des rolls nomme les cases où un roll ou un triolet manque (774e6ce2 / 13e8524c).
- TUTOA-61 : tuto en cours signalé au choix du style (style, niveau, morceau) et pastille « tuto en cours » dans Mes projets (a405052a / 268d489e).
- TUTOA-50 : en mode simple, mots du métier et chiffres comme −14 expliqués (03ed6ed5 / 69b9c5ab).
- TUTOA-51 : une étape qui compte deux mesures demande bien les deux et les montre (003cc92a / 880eec69).
- Raccord eca18826 : « morceau » au lieu de « projet » dans le tuto (règle T14), clés tr() littérales, partage techno garde « toute seule ».

## Pas reproduits
- TUTOA-51, partie « coups doux » : déjà juste, test vert gardé (L29Tuto2TwoBarsTest).

## Laissés
- TUTOA-61 : le Toast au lancement demanderait AppRoot (interdit) ; l'avertissement est dans le choix du style et dans Mes projets.

## Hors liste touché
- `I18nCatalogTest` (CHECKED_SOURCES, 2 lignes) : test qui lit le code changé (tr() dynamique de TutoPanel et TutoResume, vérifiés par L29Tuto2PlainWordsTest et ModelTextsTest). TutoValidationTest adapté (ancien comportement fautif de TUTOA-51).

## Vérifications
- Classes ciblées vertes (L29Tuto2*, TutoTest, TutoLot4Test, Tour9TutoL5aPanelWordsTest, L28Tuto2StepWordsTest, AppTextsTest).
- `:project-model:test` vert.
- Captures Roborazzi réenregistrées (TutoScreenshotTest, ScreenshotTest.projects*) : aucune image changée ; feuille de tonalité et choix du style regardés en entier.
- `scripts/bench/selftest.sh --cas` : verts.

## Relecture neuve (sous-agent)
Rien de grave. Corrigé : un triolet manquant n'est plus aussi listé comme roll (TutoChecks.rollsLeft) ; la feuille de tonalité repart si la tonalité demandée change (TutoPanel, clé `wanted`) ; KDoc de readyText remis à sa place. Laissés (mineurs, déjà vrais avant) : loopBefore toutes parties confondues, « Montre-moi » allonge la scène courante, lecture des préférences dans Mes projets au premier affichage.

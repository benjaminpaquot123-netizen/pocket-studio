relu : 0d3935fe6da109e8b928d54dd7de459090f6d2b9

# Relecture neuve : lot C18T-49

Faite par un relecteur neuf, en lecture seule, en six passages : le lot à 943d317bac, sa suite à e42213573e, puis à db86a54e84, 2add575251, f660089fbc, et enfin les textes à 0d3935fe6d. « Réglé » veut dire : tenu à la lecture du code et des tests, pas constaté par un testeur.

## Trouvé et réglé
1. Grave (passage 1, C18-parcours-14) : l'appli quittée pendant « Ouverture du projet… » comptait encore comme un plantage. Rouge e4c404ffa6, vert fa54bd8791. **corrigé**, tenu à la lecture.
2. Grave (passages 2 et 3, V1-029, V1-120) : « Voir » menait au bon pad live, mais hors de vue. Rouge 6b5be5df61, vert 2add575251. **corrigé**, tenu à la lecture.
3. Gênes du passage 1 (V1-090, V1-052, C18-remix-202, C18-remix-15) : réglées en fa54bd8791, deux d'entre elles sans test à elles (voir le rapport).
4. Gêne (passage 4) : après « Voir », « Régler les pads » ouvrait le pad 1. Rouge ef406cbccd, vert f660089fbc.
5. Détails de textes (passages 4 et 5) : rapport et décision mis à jour, relus au passage 6.

## Reste
- V1-120, hors liste : pas de « Voir » dans la planche après un pad de batterie (`StemBoardScreen.kt`). Lignes voulues dans le rapport, ni compilées ni testées.
- C18-remix-89 : suppression encore refusée tant que la copie d'avant la dernière séance tient la chanson (protection voulue).
- `C18t49AllerVoirTest#theCutLeftForgetsTheDrumPad` : un rouge isolé, inexpliqué, non reproduit.
- Détail : si l'appli se ferme pendant une pose, l'annulation n'est pas dite (`StemBoardRouter.kt:1130`).
- Détails : texte d'attente de `SeparationService` ; « Dans le Live » interrompu ou touché deux fois ; un essai d'ouverture non compté.
- Non vérifié : téléphone réel, Live couché ou sur tablette, « Régler » depuis le plein écran après « Voir », traductions par un natif.

## Self-test et garde transverse (joués par l'équipe, non recoupés par le relecteur)
- `scripts/bench/selftest.sh` sur daa2eee511 : 401 verts, 0 rouge, 168 sautés. Depuis, seul le rapport a changé.
- `scripts/bench/garde-transverse.sh` sur f660089fbc : 48 classes, 757 tests, verts ; sa partie « langues » est rouge (code 1) à cause du seul `I18nCatalogTest#noTranslationIsLeftUnused` (3 clés de `tuto_house.json`, héritées). Depuis, seuls des textes ont changé.
- 120 classes liées aux pads du Live sur f660089fbc : 1301 tests dont 411 sautés, 0 rouge.

Verdict : 0 bloquant, 0 grave

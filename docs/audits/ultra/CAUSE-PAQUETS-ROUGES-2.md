# Paquets 12 et cœur 3 rouges malgré la garde transverse : cause (2026-12-08, analyse seule)

## Cause
La garde n'a rien laissé passer : elle n'était pas là, ou elle était déjà rouge, et elle ne regarde pas où ça casse.
1. **Absente** : `garde-transverse.sh` (7f936e930) ne vit que sur la chaîne cœur ; elle n'est ni dans l'intégration
   (5055b9ade) ni dans le paquet 12 (419700a4). P12-R l'écrit : « n'existe pas sur cette branche : non joué ».
2. **Rouge dès la base** : C09 note 6 classes sur 9 de la garde « déjà rouges sur la base » et continue. Une garde
   rouge au départ ne dit plus rien ; « rien sur une base rouge » n'a pas été appliqué à la garde.
3. **Aveugle** : elle ne lance que `:app:testDebugUnitTest` sur 9 classes. Les tests de langue vivent dans
   `:project-model:test` (rouges aux CI 1041, 1076, 1078, 1082 : quatre fois le même trou) ; les anciens tests du
   geste modifié (session, nav, bentest, human/Bench*) ne sont dans aucune liste.
Ni base différente ni rouge né de la fusion : chaque rouge vient d'un commit de lot, visible avec un test ciblé.

## Preuves (un rouge = un commit)
| Rouge | Commit fautif | Pourquoi le lot ne l'a pas vu | Ce qui l'attrape | Coût |
|---|---|---|---|---|
| P12 KoreanRegisterTest ×2 | 15170db51 (LP-48, F44) : phrase ko en 합쇼체, espace après ▶ | `:project-model:test` jamais lancé, garde absente | mesure 1 | 1 min 15 mesurée |
| P12 BenchAmenees padLive, BenchTour1 kept | c236cf6ca (LP-09, F44) : « Fin » arrête, la fenêtre « Compris » couvre l'écran | F44 n'a joué que ses tests ; phrase d'acceptation sans le test ancien | mesure 3 | 64 s + 2 s en CI |
| P12 moteur freqshift:212 | aucun (aucun fichier moteur touché) : seuil de vitesse, 60,2 % pour < 60 %, déjà rouge CI 1046 | pas une faute de lot | décision du chef : autre mesure ou autre seuil | 0 |
| C3 T13DoneBarSparesMenuTest | 1b09b406a (C09) : retire `padding(end = 56.dp)` et son commentaire « T13-toast » | voisins cherchés par l'étiquette `done_bar` (5 classes) ; T13 ne la porte pas | mesure 3 | 4 s |
| C3 HomeAndPadsTest | 1b09b406a : « Fait · Annuler » posé sur la barre du haut avale le toucher de `top_projects` | idem | mesure 3 | 10 s |
| C3 ScenariosVraisEcransTablette ×2 | 1b09b406a : même bandeau sur le bouton « Annuler » de la barre | idem ; bentest hors garde | mesure 3 | 13 s |
| C3 I18nCatalogTest ×2 (hors fiche) | ce37769c2 (SONS-51 : traduction en/nav laissée seule) et f24715f89 (LP-29 : `KIND_LABELS.getValue` dans AppRoot) | C10 : « CAUSE-PAQUETS-ROUGES.md absent du dépôt », `:project-model:test` non lancé | mesure 1 | même 1 min 15 |
| C3 192 captures périmées | 1b09b406a surtout (bandeau déplacé) | avertissement, pas un rouge (154 au paquet 11, vert) | à rejouer par le lot qui bouge un écran | selon lot |

## Mesures, par gain/coût
1. **Langues dans la garde** (5 rouges sur 11, 4 paquets ; 1 min 15). Dans `scripts/bench/garde-transverse.sh`,
   avant la ligne `log=` :
   `scripts/bench/gradle-file.sh :project-model:test --tests '*KoreanRegisterTest*' --tests '*I18nCatalogTest*' >/dev/null 2>&1 || { echo "ROUGE langues (:project-model:test : KoreanRegisterTest, I18nCatalogTest)"; langues=1; }`
   et la dernière ligne du fichier devient `[ "${langues:-0}" = 0 ] || exit 1` après le bloc Python (garder son code).
   Commande Gradle jouée une fois ici (732567a0) : verte, 1 min 15. Fichier non modifié : il n'existe pas sur cette branche.
2. **La garde entre dans l'intégration tout de suite, et se joue sur la base avant le premier commit** (coût : une
   entrée par le portail, puis 0). Garde absente ou rouge sur la base = « bloqué », pas « déjà rouge, je continue ».
3. **Voisins par le code, pas par l'étiquette** (6 rouges ; ~3 min). Un lot qui déplace ou supprime un élément lance
   les tests nommés dans les commentaires qu'il retire et ceux qui touchent ce qu'il recouvre. Tout de suite, ajouter à
   `CLASSES` : `T13DoneBarSparesMenuTest HomeAndPadsTest ScenariosVraisEcransTabletteTest BenchAmeneesTest BenchTour1Test`
   (durées lues dans la CI, classes entières non mesurées ici).

## Ce qui n'est pas prouvé
Rouges cœur 3 attribués par lecture du diff et des messages d'échec, sans rejeu local avant/après 1b09b406a.

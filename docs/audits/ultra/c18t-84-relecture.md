# Relecture neuve du lot C18T-84 (2026-12-25)

relu : 00f59cecfd0347bfecf1ef5c5203cb95275291e9

Sous-agent neuf, à l'aveugle, lecture seule, sur `de809938c7` : tout le code et les tests du lot, sans la fusion de T18-04. Le commit relu n'y ajoute que le rapport et les décisions, écrits par l'auteur et non relus par lui. Il n'a lancé aucun test. C'est la troisième relecture : les deux premières (`1d928cf9e9` et `068da350c8`, « 0 bloquant, 1 grave » chacune) ont été corrigées, chaque point réparé avec son rouge puis son vert.

## Constats
Aucun bloquant, aucun grave. Laissés tels quels (rien de changé dans le code après la relecture) :
1. **Gêne, nouveau : morceau lancé d'une partie pendant l'écoute seule d'une prise posée dessus** (`RvmAlone.kt:116` et `:141`) : la boucle de la prise continue de tirer le morceau à sa place, et ■ de l'écoute seule peut taire les voix du morceau jusqu'à la partie suivante. L'auteur a regardé les appels : dans `AppRoot.kt:5720`, ce lancement est réservé à la musique arrêtée. Les deux autres appels (`RvmListenChoice.kt:93`, `RvmPlayedPart.kt:48`) n'ont pas été suivis jusqu'à l'écran.
2. **Gêne, reste de 124 : choisir une autre prise de la piste pendant son écoute seule** (`RvmAlone.kt:114`) : silence possible, au plus la durée de la nouvelle prise. Avant le lot : silence tout le temps.
3. **Détail, nouveau : prise du Live armée pendant une écoute seule qui s'arrête avant son départ** (`RvmAlone.kt:175`) : sa marque serait effacée. Ouvrir le Live arrête déjà l'écoute seule (`AppRoot.kt:3188`).
4. **Détail, nouveau : morceau vidé alors qu'une prise y reste posée** (`RvmAlone.kt:141`) : la musique qui reprend garde la position du morceau jusqu'au prochain ▶.

## Contrôlé
- 125, 126, 155, 162, 236 et 246 suivis dans le code, sans rien trouver.
- Export, ■ général, prise au micro, prise du Live en cours, fermeture et changement de projet : rien trouvé, aucune fuite vue.

## Limites des tests
- Le moteur y est un faux : ils prouvent les ordres envoyés, pas le son. La boucle de 124 a été contrôlée à part dans le vrai moteur, par un programme non commité.
- Aucun test ne couvre les constats 1, 2 et 3.
- `C18t84EngineTest` (246) n'a pas été lu par ce relecteur.

## Vérifications du lot sur le code relu
- Self-test : vert, 401 verts, 0 rouge, 168 sautés.
- Garde transverse sur `de809938c7` : 48 classes, 757 tests, verte ; partie « langues » rouge sur `I18nCatalogTest#noTranslationIsLeftUnused` seulement, rouge hérité (trois clés de `en/tuto_house.json`).
- Pré-vol avant relecture : PRÊT.

Verdict : 0 bloquant, 0 grave

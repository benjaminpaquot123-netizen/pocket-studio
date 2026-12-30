# Lot BENTEST-CMA47 : relecture neuve

relu : bad62bd2c46489a75f697bb3901903af0da8195b

Relecteur : un sous-agent qui n'a pas écrit le lot, en lecture seule, en trois passes (le lot à 09638a327d40ec1e317e7b59186f84193a78a958, la correction jusqu'à b8917da8, puis les lignes de rapport ajoutées jusqu'à bad62bd2). Il n'a lancé aucun test : les résultats de tests sont ceux de l'équipe, dans `bentest-cma47-rapport.md`.

## Trouvé et réglé

- (grave) **corrigé** (constat sur le test, pas sur le défaut de Benjamin, qui reste « tenté ») : le test du départ avancé (`cma47_fromHomeAcrossTheGraph`) ne vérifiait plus qu'il partait bien du morceau avancé : il aurait pu rester vert sur un morceau neuf. Il exige maintenant que le tuto reprenne dans le même morceau avant « Chapitres ».
- (gêne) Le rapport n'avait pas ses parties « ce qui n'est pas vert » et « ce qui n'a pas été joué », ni l'état des fins de la fiche. Elles y sont.
- (gêne) Le coût était sous-décrit : le robot aussi crée un morceau vide à chaque passage et remet le cours au chapitre 1. C'est écrit dans le rapport et les décisions.
- (détail) « tout en bas » n'était pas exact (il y a encore « Quitter le tuto » dessous) : la consigne dit « sous la liste ».

## Laissé (détails, dits dans le rapport)

- `SimuBenjaminTest.suiteAnnoncee` prend la première zone défilante pour celle des mots.
- Deux préfixes de captures (`c-CMA-47-…`, `e-CMA-47-…`) pour un même parcours.

## Vérifié sans défaut

- Chaque bouton de la consigne existe, à ce libellé et dans cet ordre ; « Recommencer le tuto (nouveau morceau vide) » ne demande aucune confirmation ; « Le geste du filtre » est bien `tuto_chapter_8`.
- Cours fini, cours quitté, autre cours en route : la consigne reste faisable (lu dans le code, pas joué).
- Le robot suit le même ordre que la consigne ; tous ses repères existent.
- Le signe « ↓ La suite » : bon usage du cadre de l'appli, les autres écrans ne changent pas, il ne couvre pas ✅ ❌.
- Aucun test retiré, sauté ni affaibli ; rien hors des fichiers permis ; aucun secret, nom de modèle, de chanson, de pack ni de vendeur.

## Pas pu vérifier

- Les verts annoncés (aucun test lancé par le relecteur), le pré-vol, et tout ce qui demande un vrai téléphone (carte du kit de sons après « Recommencer », très grande police, « Mes projets »).

Sur la tête relue : 0 bloquant, 0 grave, 0 gêne, 2 détails.

Verdict : 0 bloquant, 0 grave

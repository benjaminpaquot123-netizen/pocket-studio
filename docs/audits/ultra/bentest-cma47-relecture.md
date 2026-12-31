# Lot BENTEST-CMA47 : relecture neuve

relu : 3a5e2263b82b580007a6e32fbd03aca740baaa24

Relecteur : un sous-agent qui n'a pas écrit le lot. Il a lu le code et n'a lancé aucun test : les verts cités dans le rapport sont ceux de l'équipe.

## Vérifié

- Le diff depuis 7d06064b, commit par commit : aucun test retiré ni sauté ; « rouge » (cc6f6203) puis « vert » (09638a32) portent le même sujet.
- `cma47_fromHomeAcrossTheGraph` est plus exigeant qu'avant : il fallait une courbe validée ou un texte qui situe le Drop ; il faut maintenant la validation.
- La consigne : ses boutons existent dans l'appli ; « Recommencer le tuto (nouveau morceau vide) » est bien sous la liste des chapitres, sans confirmation dans le code, et ouvre un projet neuf avec le même style et le même niveau.
- Le robot passe par les mêmes boutons, dans le même ordre, et laisse la courbe au doigt.
- Le signe : cadre `ScrollHintBox` de l'appli, seulement quand des réponses fixes sont affichées ; sa pastille a sa propre bande, elle ne couvre pas ✅ ❌ « Passer ».
- Rapport : les quatre classes de « tests: » existent ; les six tests de « chemin: » existent ; « fichiers: » donne exactement les cinq fichiers de code du lot ; les numéros de lignes cités sont justes.
- La fusion 3a5e2263 n'apporte que le rapport de bentest-simu : les lignes « tests: » et « fichiers: », plus une ligne vide. Les classes et fichiers nommés existent.
- Aucun nom de modèle, secret, chanson, pack ni vendeur vu dans le diff ; aucun lien symbolique suivi par git.

## Défauts

- Bloquant : aucun. Grave : aucun.
- (gêne) Le rapport annonce « deux retouches » des tests rouges, toutes deux dans `SimuBenjaminTest`. Il en manque dans `SimuConsignesTest` : après « Recommencer », le rouge exigeait un morceau vide (`song.isEmpty()`), le vert exige un autre morceau au « Chapitre 1/12 ». Le vide n'est donc plus vérifié directement ; la suite du parcours (« Créer la partie », « × 4 », courbe validée sur tout le graphe) le couvre en partie. La recherche de fenêtre `devant()` réessaie aussi jusqu'à cinq fois, sans que le rapport le dise.
- (détail) Le robot attend 3 s après « Recommencer », puis cherche `tuto_panel`, qui existait déjà avant : sur un téléphone lent, rien ne prouve qu'il est dans le nouveau morceau.
- (détail) Les tests `p7_*` ne voient que les questions des paquets. La question posée par le robot pendant son travail reçoit aussi le signe, sans test `p7_*` pour elle.
- (détail) `suiteAnnoncee` prend la première zone défilante de l'écran (déjà dit dans le rapport).

## Relecture précédente

- (grave) **corrigé** : le test du départ avancé ne vérifiait pas qu'il partait du morceau avancé. Constaté dans `SimuConsignesTest.consigne()` : avec `repris = true`, il compare le morceau avant et après « Acid techno ». C'est un défaut du test ; celui de Benjamin reste « tenté ».
- Elle ne citait aucun bloquant.

## Pas pu vérifier

- Les résultats de tests, la garde transverse, le self-test, le pré-vol et les captures.
- Tout ce qui demande un vrai téléphone : le robot de CMA-47, la carte du kit de sons après « Recommencer », l'ancien morceau dans « Mes projets ».

Verdict : 0 bloquant, 0 grave

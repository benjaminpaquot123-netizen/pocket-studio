# Relecture neuve : lot REP-BARRES
relu : 36e2f5b7e6f29fee59fb4b3cac1b51e3c6f38ca7

Relecteurs : deux sous-agents neufs, en lecture seule, n'ont pas écrit le code. Le premier a relu le lot entier à `b3b77dfc0`. Le second a relu, à `36e2f5b7e`, ce qui a changé depuis, puis les deux barres du lot entier et la liste des fichiers permis. Aucun n'a lancé de test ni regardé de capture ; les traductions n'ont pas eu de relecteur natif.

| N° | Gravité | Constat | État |
|---|---|---|---|
| 1 | gêne | L-C6 en mode complet : « Morceaux » (`AppRoot.kt:3112`) garde sa propre taille à côté des autres mots ; le test ne le voit pas. | non pris, fichier interdit |
| 2 | détail | T17-93 : une réouverture demandée puis quittée s'ouvrait à la visite suivante. | tenté, `5b1a3bfc5` ; reste une fenêtre courte si l'on revient avant la fin de la restauration |
| 3 | détail | T17-93 : « OK » pendant la restauration annulait la réouverture. | tenté, `5b1a3bfc5` |
| 4 | détail | T17-93 : écran recréé (langue, thème) pile entre la restauration et la relecture de la liste : le morceau revient sans se rouvrir. | ouvert |
| 5 | détail | T17-93 : un morceau ouvert vide et jamais touché s'efface sans message (ancien). | ouvert |
| 6 | détail | T17-54 : l'annonce pourrait se perdre si un autre morceau s'ouvre pendant le rangement (supposition). | ouvert |
| 7 | détail | L-M10 : « projet » dans les noms des .zip partagés. | tenté, `5b1a3bfc5`, sans test neuf |
| 8 | détail | `RepBarresWordsTest` ne lit que les clés françaises écrites dans `tr("…")`. | ouvert |
| 9 | détail | Hauteur de la barre du pouce : pas de test propre au lot. | gardée par `LanguagesScanTest[simple_keys_de_2.0]`, rouge puis vert |
| 10 | détail | Les mots de la barre du pouce peuvent descendre à 3,5 sp (5,5 avant) : le prix d'une seule taille. | ouvert |

Verdict : 0 bloquant, 0 grave

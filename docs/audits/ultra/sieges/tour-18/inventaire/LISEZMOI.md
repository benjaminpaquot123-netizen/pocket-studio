# Inventaire du tour 18 : format des fichiers de zone

Un fichier par zone, `<ZONE>.tsv`, une ligne par fonction, 11 colonnes séparées par une tabulation, sans ligne d'en-tête (les lignes `#` sont des commentaires) :

1. `id` : `<ZONE>-<nnn>` (trois chiffres, à la suite).
2. `fonction` : ce que l'utilisateur obtient, verbe à l'infinitif, en français simple, 110 signes au plus.
3. `ecran` : l'écran ou la feuille où elle se touche, avec les mots de l'écran.
4. `mode` : `S` (Simple seulement), `P` (Pro seulement), `SP` (les deux).
5. `chemin` : le plus court, avec les libellés exacts de l'appli, séparés par ` › ` ; un geste spécial est nommé (appui long, glisser, deux touches).
6. `touches` : nombre de gestes de ce chemin, geste final compris, compté depuis le morceau ouvert (Structure en Pro, « Mon morceau » en Simple) ; pour l'accueil, le premier lancement et ce qui ne s'atteint que de là : depuis « Que veux-tu faire ? ».
7. `testable` : `oui`, `partie` ou `non`, sur le banc.
8. `pourquoi` : vide si `oui` ; sinon une ligne (ce que le banc ne sait pas faire et ce qu'il voit quand même).
9. `importance` : `A` (tout le monde s'en sert pour faire, écouter, garder ou envoyer un morceau), `B` (courant), `C` (rare, réglage fin, dépannage).
10. `test` : la classe de test automatique qui la couvre le mieux (`NomTest`), ou `aucun`.
11. `source` : `fichier.kt:ligne` du bouton ou du geste.

Grain : une fonction = une chose qu'une personne décide de faire. Des variantes d'un même bouton (les huit effets d'une rangée, les notes d'un clavier, les choix d'un menu qui font la même chose) font une seule ligne, qui les nomme. Un bouton qui ferme, défile ou revient n'est pas une fonction, sauf s'il porte un sens (« Annuler », « Corbeille »).

Ce que le banc ne sait pas : le son (moteur simulé : on voit que ça joue, pas comment ça sonne), la rotation, sortir de l'appli et y revenir, un appel, un casque, une horloge avancée, une autorisation du système, le vrai micro (une voix fixe est entendue), un vrai clavier MIDI, un autre fichier que la chanson, le projet .zip et le .mid fournis ; un rythme sur plusieurs pads à la fois ou deux doigts ; les durées (séparation, téléchargement, vidéo).

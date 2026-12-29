# REP-RESTES-MIX : relecture neuve

relu : 7a16a73eef

Deux relecteurs neufs, en lecture seule, sans test lancé : le premier sur c2cc6867ec, le second sur 7a16a73eef, le dernier code (rien que des textes depuis).

## Premier temps (c2cc6867ec) : 0 bloquant, 1 grave
1. Grave, **corrigé** (rouge b56622a2fa, vert 7a16a73eef) : hors du Mix (effets sous un son, fenêtre « Effets »), une courbe dessinée à la main sur un effet de l'assistant partait sans question. 
2. moyen, soupçonné, d'avant ce lot, reste ouvert : les effets posés par l'appli hors de l'assistant (changement de kit, son gardé) font poser la question. Dit dans le rapport.
3. mineur : l'empreinte des courbes oubliait `songOnly`. Réparé (7a16a73eef).
4. mineur, choix gardé : la phrase de S23 est sous les volumes ; sur un petit écran il faut défiler.
5. mineur, soupçonné, reste ouvert : la dernière ambiance vue est retenue à part au Live et au Mix ; très retouchée avant l'ouverture du Live, elle peut ne plus y être reconnue, et le double toucher rend le départ neutre.
6. rapport sans le résultat de la garde ni du self-test : ajoutés.

## Second temps (7a16a73eef)
1. mineur, nouveau avec ce lot, reste ouvert : « Copier cette chaîne sur… » et la reprise d'un son gardé copient la marque du filtre ; retirer ensuite la courbe de la piste d'arrivée peut enlever le filtre copié. « Annuler » le rend. Fichiers hors de la liste ; la ligne voulue est dans le rapport.
2. mineur : texte inexact sur `hashCode` dans la décision. Corrigé.
3. mineur, soupçonné, reste ouvert (`QuickFx.kt`, `SongCurves.of`) : si le morceau change entre l'affichage et l'appui, la question sur la courbe peut ne pas venir ; fenêtre minuscule, « Annuler » rattrape.

Vérifié et bon à la lecture : `SongCurves` (ouvertures du panneau, changement de projet, fermeture), anciens projets, empreintes, retouches qui ôtent la marque, fichiers dans la fiche.

Verdict : 0 bloquant, 0 grave

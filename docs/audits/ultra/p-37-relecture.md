# P-37 : relecture neuve

relu : e09ab30e1c76d797378648108da34790fafb2382

Deux relecteurs neufs, en lecture seule, sans test lancé : le premier sur bb47e4e700, le second sur la tête finale (aucun code changé depuis).

## Premier temps (bb47e4e700)

1. mineur : une rangée entière en attente perdait encore la courbe du master et des bus. Réparé (rouge d3d54ec1f9, vert 229696594c).
2. détail : l'avertissement du master plein revenait sans nouvelle demande. Réparé (mêmes commits).
3. détail : `theSentenceIsTranslated` passait aussi sans la correction. Resserré : comparé au catalogue.
4. détail : deux inexactitudes de texte (décision, rapport). Corrigées.
5. détail, choix gardé : la même phrase pour un import raté et pour la référence du projet illisible.

## Second temps (e09ab30e1c)

1. détail, reste ouvert (`MasterPro.kt:327`) : « Retirer » puis « Annuler » avant la fin de la lecture lit le même fichier deux fois ; le son est le bon.
2. détail, d'avant ce lot, reste ouvert (`clearReference`) : « Retirer » dans un ancien panneau viderait la référence d'un autre projet ; presque inatteignable à l'écran.
3. détail : le vert de f7ddbe59a2 est dans 8d097d26fb, dont le titre parle de « Remettre » ; bb47e4e700 le nomme.
4. La fenêtre d'environ 30 ms des courbes, d'avant ce lot, est signalée dans le rapport.

Vérifié et bon : `asked` / `noRoom`, `reading` sans état bloqué, cases, rangées, master et bus comme `pushSlot`, `pushPartCurves` et le moteur ; textes ; fichiers tous dans la fiche.

Verdict : 0 bloquant, 0 grave

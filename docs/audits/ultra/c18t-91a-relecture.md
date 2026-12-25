# C18T-91A : relecture neuve
relu : 110a759848

Code lu : `f952d23f1b..d54eca1e37`. Jusqu'à `110a759848` s'ajoutent seulement la fusion du paquet 51 (banc, CI et textes, non relue ici) et le rapport : les fichiers du lot n'ont pas changé. Les relectures d'avant avaient trouvé un grave (un flam pris pour un swing marqué) et des gênes, réparés avec un test rouge d'abord ; celle-ci est la dernière.

Relecture neuve, en lecture seule, de `f952d23f1b..d54eca1e37` (branche eq/c18t-91a). Sauf mention contraire, les lignes citées sont celles de `project-model/src/main/kotlin/com/pocketstudio/model/MidiFile.kt`.

- Pas comptés à partir de 0 ; 24 ticks par pas ; à 120 BPM, 1 tick ≈ 5 ms ; décalage maximum d'un coup : 50 ms.
- « Simulé » : portage Python fait par le relecteur (placement des coups de batterie, nombre de mesures, compte des coups coupés), comparé à l'ancien code `f952d23f1b`.
- « Lecture » : déduit du code.

## Dernier changement (l.464 et l.536)

- **A, triolet en retard en fin de mesure : fermé.** « 3 sur 2 cases » au pas 14 et « 6 sur le temps » au pas 12 gardent une mesure jusqu'à +10 ticks (50 ms à 120 BPM), aux dix swings essayés de 0 à 0,75. Au-delà (tempo rapide), une mesure s'ajoute, comme dans l'ancien code.
- **A, coup simple au pas 15, swing 0,42, +7 ticks : fermé.** Une mesure, comme dans l'ancien code.
- **B, roulement gardé mais annoncé « laissé dehors » : fermé.** Compte à 0 pour ×1 à ×8 au pas 15, de −9 à +9 ticks, aux dix swings.
- **Effets de bord cherchés** : 6 000 rythmes au hasard (1, 2 ou 16 mesures, roulements sur un pas, décalages de ±9 ticks). Aucun coup compté à tort. Aucune mesure en trop que l'ancien code n'ajoutait pas déjà.
- **Fichiers d'autres logiciels** (lecture) : les deux lignes ne changent rien pour eux. La nouvelle condition de la l.464 y équivaut à l'ancienne, et celle de la l.536 ne sert qu'aux fichiers marqués.
- **Fichiers trop longs** (lecture) : les coups au-delà de la boucle maximale restent comptés comme laissés dehors.

## Constats restants

**1. GÊNE, nouveau (simulé) : une frappe très avancée est prise pour un coup du roulement précédent. l.505, l.517-526**
- Swing 0, pas 3 en ×4 puis pas 4 à −6 ticks (30 ms) : le pas 4 est perdu ; l'ancien code le gardait. Avec ×8, −3 ticks suffisent ; avec ×6, −4.
- Sans roulement, à swing 0,25 : pas 3 à +2 et pas 4 à −6, pas 4 perdu.
- La perte n'est pas comptée dans `LeftOut`.
- Charlestons sur les 16 pas, décalés au hasard, pas perdus en moyenne :

| Swing | Décalage max | Ancien code | Ce lot |
|---|---|---|---|
| 0 | ±4 ticks | 0 | 0 |
| 0 | ±6 | 0 | 0,12 |
| 0,25 | ±4 | 0 | 0,09 |
| 0,42 | ±2 | 1,57 | 0 |
| 0,5 | ±2 | 4,77 | 0 |
| 0,58 | ±2 | 8 | 0,30 |
| 0,75 | ±2 | 8 | 1,52 |

Le lot ne perd un peu plus que l'ancien code qu'à swing faible avec de grands décalages. Ailleurs, il gagne nettement.

**2. GÊNE, nouveau (simulé) : à fort swing, un coup avancé sur un pas pair recule d'un pas. l.504**
- Swing 0,75, pas 4 à −4 ticks → pas 3 ; l'ancien code donnait 4. Seuils : −6 à 0,58, −7 à 0,5, −8 à 0,42.
- Dans le fichier, ce coup est réellement plus proche du pas swingué d'avant : le cas est ambigu.

**3. GÊNE, déjà là (simulé) : à fort swing, un coup en retard sur un pas impair avance d'un pas. l.504, l.536**
- Dès +3 ticks à 0,75, +5 à 0,58, +6 à 0,5. L'ancien code le plaçait déjà mal.
- Sur le dernier pas, la boucle gagne une mesure (dès +3 à 0,75, +5 à 0,58, +7 à 0,5 pour un coup simple), comme dans l'ancien code ou moins souvent.

**4. GÊNE, nouveau (lecture, calcul simulé) : mélodie retouchée dans un autre logiciel qui garde la marque de l'appli. l.485**
- Les notes droites ajoutées dans un pas impair avant le retard du swing s'écrasent au début du pas. À 0,75, les ticks 72 et 84 donnent tous deux 72.
- À hauteur égale, elles n'en font plus qu'une, sans être comptées. L'ancien code les gardait. Cas étroit.

**5. DÉTAIL, déjà là sauf à très fort swing (simulé) : dernière mesure qui ne contient que son premier coup, joué très en avance. l.536, l.468**
- Un coup au pas 0 et un au pas 16 à −6 ticks (30 ms) ou plus : la boucle fait 1 mesure et le coup va au pas 15. L'ancien code faisait pareil.
- À swing 0,75, cela commence dès −4 ticks : nouveau pour −4 et −5.
- Dès que cette mesure contient un autre coup, elle est gardée (lecture).

**6. DÉTAIL, nouveau (simulé) : formes étalées que l'écran Rythme ne propose pas, à ma connaissance. l.536**
- 8 coups sur 3 pas depuis le pas 13, +4 ticks : 2 mesures au lieu d'1. De même 4, 6 ou 8 coups sur 2 pas depuis le pas 14, à certains swings.
- Je n'ai vu dans l'écran que « 3 sur 2 cases » et « 6 sur le temps », qui ne sont pas touchés.

**7. DÉTAIL, nouveau (simulé) : arrondi de 2 ticks au plus** (1 au plus jusqu'à 0,6) sur une note de mélodie placée à l'intérieur d'un pas impair. l.485

**8. DÉTAIL, choix documenté (lecture) : une dernière note tenue peut dépasser la boucle d'un quart** (un temps au minimum) et chevaucher son début. Au-delà, la boucle s'allonge. l.434

**9. DÉTAIL, déjà là (lecture) : batterie dont le premier coup est au pas 15, swing 0,75, +1 tick** : il arrive au pas 0. l.420

## Vérifié, point par point

« Passe précédente » = conclusion d'une relecture antérieure, code non modifié depuis.

- **AIL-31**, notes de batterie sans pad : écartées avant le calcul de la boucle ; elles ne l'allongent pas et n'effacent pas le rythme. Tenu (lecture, passe précédente).
- **AIL-07**, rythme swingué exporté puis réimporté : ×1 à ×8 reviennent sur leur pas sans décalage, swings 0 à 0,75 (simulé). La mélodie est remise sur la même grille (lecture). Avec grands décalages : constats 1 à 3.
- **AIL-08**, ligne acid finissant par un glissé : garde sa longueur, le dépassement de 6 ticks est toléré (lecture, passe précédente).
- **AIL-09**, partie qui ne joue que la mesure 1 : boucle commune, elle n'est pas répétée à chaque mesure (lecture, passe précédente).
- **AIL-30**, roulement réimporté : aucun coup en trop, même en retard, à swing 0 (simulé). Avec swing, il suit en entier son premier coup.
- **AIL-32**, première note un rien avant la mesure : pas de mesure vide, 5 ticks de marge (lecture, passe précédente).
- **238**, modèle seulement : le compte est juste pour les notes coupées, les canaux laissés et les notes sans pad (lecture) ; plus de faux compte sur un roulement en retard (simulé). Les coups fondus ensemble des constats 1 et 4 n'y figurent pas.
- **291** : « Batterie » en Pro, « Rythme » en Simple, dans `InstrumentPanel.kt` et `SampledPanel.kt`. Les 2 textes sont présents dans les 14 langues, `%s` gardé (contrôlé à ce commit).

Autres régressions cherchées par lecture, sans en trouver : fichiers d'autres logiciels, fichiers exportés avant ce lot (sans marque, donc ancien arrondi), export de morceau, 3/4, pads voisins.

## Non vérifié

- Aucun test joué, aucune compilation, pas de Gradle : ni le rouge ni le vert des commits n'a été constaté par cette relecture.
- La simulation ne couvre ni l'import complet, ni les mélodies, ni la mesure à 3 temps.
- Aucun vrai fichier .mid, aucun autre logiciel de musique, aucune écoute, aucun écran regardé.
- Qualité des traductions non jugée par un natif.
- Le message de l'appli pour 238 (autre lot).
- Le rendu du moteur pour une note plus longue que sa boucle.
- La fréquence des constats 1 à 4 dans de vrais rythmes de l'appli.

Aucun fichier du dépôt modifié par la relecture.

## Rapport

Le même relecteur a comparé le brouillon du rapport au code : aucun bloquant, aucun grave, six phrases trop larges ou inexactes (portée d'AIL-07 et d'AIL-30, seuil du swing des anciens fichiers, coups fondus, tests rouges d'abord, ce que prouve le test d'« Annuler »). L'équipe les a corrigées avant le commit du rapport ; le relecteur n'a pas relu le texte corrigé. Les lignes proposées pour `RhythmViewModel.kt` s'accordent avec `MidiFile.kt` (lecture, pas compilation).

Verdict : 0 bloquant, 0 grave

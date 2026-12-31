# REP-RESTES-MIX : relecture neuve

relu : a3c3aae48c7ac169fa8ba37f0ca0b5eba1f528d9

La relecture demandée après les fusions des étages (`06b7a99571`, puis `a3c3aae48c`) est refaite : c'est la section du 2026-12-31 ci-dessous. La relecture précédente portait sur e30ad45aba8031d8468223eaceaa86bebf27ec56 ; ses constats sont gardés à la suite.

## 2026-12-31 : tête a3c3aae48c, après les fusions
Relecteur neuf, en lecture seule, aucun test lancé.

### Constats
1. Mineur, prouvé (`rep-restes-mix-rapport.md:56-62`) : le rapport s'arrête à `06b7a99571`. Il ne dit rien de la fusion suivante, `a3c3aae48c` (étages 1B et 1C, base du paquet 53b), et ne donne aucun résultat de test sur la tête actuelle. Il dit lui-même, ligne 61, que le self-test, `CaptureMatrix*` et le pré-vol n'ont pas été rejoués depuis la première fusion.
2. Détail, prouvé (`rep-restes-mix-rapport.md:58`) : « Seul fichier modifié des deux côtés : `AppRootTracks.kt` » est inexact. `Tour7MixEntryAboveGuideTest.kt` l'est aussi (`c2cc6867ec` et `b77d711e49`), à l'identique ; sans effet.
3. Mineur, à la lecture, déjà connu, plus étroit que dit plus bas (`GuideActions.kt:551` et `:599`, `SoundLibrary.kt:23`) : copier une chaîne ou reprendre un son gardé copie la marque du filtre. Une courbe ajoutée ensuite sur ce filtre ôte la marque (`RvmAutomation.kt`, `withCurveByHand`). Reste le cas où la piste d'arrivée avait déjà une courbe sur un filtre au même emplacement : retirer cette courbe peut enlever le filtre copié. « Annuler » le rend. Non rejoué.

Aucun constat bloquant ni grave.

### Vérifié à la lecture
- Fusions : `06b7a99571` et `a3c3aae48c` n'ont ni conflit ni retouche à la main (`git show --remerge-diff` vide). Dans `AppRootTracks.kt`, S23 (`volumeFollowsACurve`, ligne 128) et l'apport des étages sont dans des fonctions distinctes. Les conflits de `8d9d411e1f` et `6c63ab14e2` ne portent que sur `p_02.json` et `p_37.json`, contenu gardé. Aucun comportement perdu trouvé.
- S23, C18-rythme-420, S-60-1, V2-382, V2-165 : le code tient chaque phrase, et les assertions des tests du lot dépendent du code corrigé. `RepRestesMixCurveElsewhereTest` garde le grave corrigé plus bas. Limite de S23 : la courbe de la Sortie n'est pas annoncée (dite au rapport).
- `Tour7MixEntryAboveGuideTest` : test réaligné, qui cite la phrase V1-122 (`docs/decisions/t18-05.md:4`) remplaçant l'ancienne.
- Filtre du balayage : il ne part que s'il est exactement celui posé (`RvmAutomation.kt:144`, égalité avec `Insert.SWEPT`) ; une retouche par le Guide le protège donc aussi.
- Textes : `p_02.json` (6 clés), `p_37.json` (2) et `c18t_02.json` (4) ont le même nombre de clés dans les 14 langues ; les anciennes clés retirées par l'étage ne sont plus appelées par l'appli.
- Les 14 `p_37.json` sont identiques à ceux de l'intégration `e2662ff56` : aucun écart à justifier.
- Thread audio : aucun fichier C++ changé par le lot ni par ces deux fusions.
- Sauvegarde, anciens projets, annuler : les deux champs neufs ont une valeur par défaut et ne s'écrivent que s'ils servent ; `RepRestesMixJsonTest` couvre l'ouverture d'un ancien projet pour chacun ; la pose du filtre et de sa courbe, comme leur retrait, tient en une étape d'annuler.
- Ligne « fichiers: » : couvre tous les fichiers de code, de textes et de tests des commits propres. N'y sont pas les 4 documents du lot.
- Intégration `e2662ff56` (paquet 54, pas encore dans cette branche) : `git merge-tree` sans conflit. Dans l'arbre fusionné, la marque de l'assistant est toujours posée en dernier (`StarterWizard.kt:967`) et `levelWords` est intact.

### Pas vérifié
- Aucun test, self-test, garde ni pré-vol lancé ; le rouge avant correction est repris du rapport, pas rejoué.
- Le rendu à l'écran, dont la longueur de « +3, plus fort » en gros texte et dans la fiche d'une piste (`TrackSheet.kt:793`).
- La qualité des traductions ; la sortie des conflits des `p_*.json` n'a été lue que pour les premières langues (les 14 ont été comptées).
- Le comportement après fusion avec le paquet 54 : lecture ciblée seulement, ni compilé ni joué.
- Les points « soupçonné » ci-dessous n'ont pas été rejoués.

## Relecture précédente (jusqu'à e30ad45aba)
Deux relecteurs neufs, en lecture seule, sans test lancé : le premier sur c2cc6867ec, le second sur 7a16a73eef (le dernier code), puis sur les textes changés depuis, jusqu'à e30ad45aba.

### Premier temps (c2cc6867ec) : 0 bloquant, 1 grave
1. Grave, **corrigé** (rouge b56622a2fa, vert 7a16a73eef) : hors du Mix (effets sous un son, fenêtre « Effets »), une courbe dessinée à la main sur un effet de l'assistant partait sans question.
2. moyen, soupçonné, d'avant ce lot, reste ouvert : les effets posés par l'appli hors de l'assistant (changement de kit, son gardé) font poser la question. Dit dans le rapport.
3. mineur : l'empreinte des courbes oubliait `songOnly`. Réparé (7a16a73eef).
4. mineur, choix gardé : la phrase de S23 est sous les volumes ; sur un petit écran il faut défiler.
5. mineur, soupçonné, reste ouvert : la dernière ambiance vue est retenue à part au Live et au Mix ; très retouchée avant l'ouverture du Live, elle peut ne plus y être reconnue, et le double toucher rend le départ neutre.
6. rapport sans le résultat de la garde ni du self-test : ajoutés.

### Second temps (7a16a73eef)
1. mineur, nouveau avec ce lot, reste ouvert : « Copier cette chaîne sur… » et la reprise d'un son gardé copient la marque du filtre ; retirer ensuite la courbe de la piste d'arrivée peut enlever le filtre copié. « Annuler » le rend. Fichiers hors de la liste ; la ligne voulue est dans le rapport. (Précisé au constat 3 du 2026-12-31.)
2. mineur : texte inexact sur `hashCode` dans la décision. Corrigé.
3. mineur, soupçonné, reste ouvert (`QuickFx.kt`, `SongCurves.of`) : si le morceau change entre l'affichage et l'appui, la question sur la courbe peut ne pas venir ; fenêtre minuscule, « Annuler » rattrape.

### Textes changés depuis (6db1261365 à e30ad45aba)
Aucun écart à corriger ; aucun code changé. Précision : le self-test vert a repris après une coupure (délai de la commande), sur le même commit ; les scripts du banc et trois passes viennent du premier lancement.

Vérifié et bon à la lecture : `SongCurves` (ouvertures du panneau, changement de projet, fermeture), anciens projets, empreintes, retouches qui ôtent la marque, fichiers dans la fiche.

Verdict : 0 bloquant, 0 grave

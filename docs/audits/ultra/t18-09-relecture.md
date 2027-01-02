# T18-09 : relecture

relu : dd1ab948a84719edc5ddc0095066dd55d1bf2d73

Avant le relais du paquet 54, le lot seul avait été relu sur 4a1794f911.

Relu par des agents neufs qui n'ont pas écrit le code : `2140d313b7..eadad8cfe8`, `eadad8cfe8..7bece9f238`, `7bece9f238..4a1794f911`. Après `4a1794f911`, seuls la décision et le rapport ont changé.
Lecture seule : aucun test, compilation ni capture lancé par la relecture.

## Constats

Première passe (3 moyens, 3 mineurs) : quatre corrigés (rouge `ad3aeaf6f3`, vert `7bece9f238`), un noté dans `docs/decisions/t18-09.md`, un laissé (`ui/AppRoot.kt`, hors liste : rapport, « Points laissés », 1).

Deuxième passe (4 moyens), tous corrigés (rouge `7fd48356e7`, vert `4a1794f911`) :
1. **Moyen, V2-032** : une partie ouverte après une partie neuve n'allumait pas « ⟳ Partie » quand on touchait une case.
2. **Moyen, V2-078** : un accord de la partie qu'on entend pouvait la faire rejouer.
3. **Moyen, V2-032** : une partie vide insérée avant celle qui joue, suivi coupé, décalait la place du morceau. Déjà là avant le lot.
4. **Moyen, V2-153** : avec des courbes ouvertes ou « Pistes hautes », le zoom couvrait la troisième piste.

Troisième passe (3 mineurs), laissés et écrits dans le rapport, « À savoir » :
1. **Mineur, V2-153** : piste « chanson » repliée et courbes ouvertes, page juste assez haute, le zoom peut rester au-dessus de la troisième piste.
2. **Mineur, V2-078** : accord d'une autre partie, puis de celle qu'on entend avant la barre : elle se rejoue une fois.
3. **Mineur, V2-153** : pendant une phrase au-dessus de la grille, même effet, le temps de la phrase.

## Vérifié sans constat

- Places du morceau et file d'attente après insertion ; un seul décalage par chemin.
- « Suivre » coupé à la main respecté ; pas de boucle dans une partie neuve (DIALOG-35).
- Hauteurs des rangées : jamais sous le minimum, une ou deux pistes, paysage ; toucher et dessin de la grille non décalés.
- Le zoom n'oscille pas entre ses deux places. Annuler en un pas.

## Fusion de relais du paquet 54, relue par un relecteur neuf

### t18-09 : relecture de la fusion posée sur eq/t18-13
Tête lue : `dd1ab948a84719edc5ddc0095066dd55d1bf2d73` (parents `051ed524e8` et `994ba92724` (eq/t18-13, 16 lots))

Lu et vu :
- Fusion sans conflit ni retouche à la main (remerge-diff vide). Seul fichier de code changé des deux côtés : RhythmViewModel.kt ; les six lignes du lot (`openedToEdit`, `chordPartCalled`) y sont, le reste est la version du train.
- Parents conformes. Textes : JSON lisibles, aucune clé en double dans un fichier, mêmes clés d'une langue à l'autre dans les fichiers changés, chaque fichier inscrit une fois dans I18n.kt.
- Format de projet `FORMAT_VERSION = 1` des deux côtés ; aucun lien symbolique, aucun fichier audio, aucun marqueur de conflit ; recherche de secrets par motifs (jetons, clés privées, mots de passe) dans les lignes ajoutées : rien.
- Déclarations retirées ou changées d'un côté et noms employés de l'autre (par script, puis relus) : aucun appel cassé vu ; les paramètres ajoutés ont une valeur par défaut.
- Dernière relecture du lot : `4a1794f911` ; après elle, seulement le rapport, la relecture et les notes de décisions, aucun code.
- Le lot change KNOWN_SKIPS de scripts/ci/shards.py : son self-test est à rejouer.

Constats :
- bloquant : aucun ; grave : aucun ; mineur : aucun.

Pas vérifié : aucune compilation, aucun test, aucun Gradle ; la recherche d'appels cassés est textuelle, seul le compilateur la prouve ; le rendu des écrans et les captures ; `shards.py selftest` pas lancé.

Verdict : 0 bloquant, 0 grave

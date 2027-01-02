# REP-BANC-ETIQUETTE : relecture neuve

relu : 6b18dc06438c28166140f649f5dadbb48c218133

Relecture neuve de l'écart, paquet 47 (2026-12-22, un autre relecteur) : seule une fusion de l'intégration (textes) est venue depuis 4fce2d96 ; deux phrases inexactes du rapport, lignes 10 et 35, déjà là. 0 bloquant, 0 grave. La relecture d'avant suit, inchangée.


relu : 4fce2d966

| N° | Gravité | Constat | État |
|---|---|---|---|
| 1 | mineur | Le rapport (`rep-banc-etiquette-rapport.md:10`) dit qu'une étiquette mal posée est « refusée (code 2), jamais ignorée ». C'est vrai pour les trois formes testées (sans classe dessous, classe abstraite, pas en début de ligne), pas pour toutes. `garde-transverse.sh:22` ignore sans rien dire, code 0 : `@[com.pocketstudio.app.GardeTransverse]`, un import renommé, un fichier `.java`, et une étiquette placée après une chaîne `"""` dont une ligne commence par `/*`. Une étiquette sur une classe au nom entre accents graves passe à la classe suivante. Aucun de ces cas n'existe dans les 48 classes. | ouvert |
| 2 | mineur | Le rapport, ligne 35, dit que les trois classes du paquet 44 (`PadLiveTouchCountTest`, `HelpCoverageTest`, `PadLive1PartyTakeTest`) « restent écrites ». Dans la tête relue, elles ne sont ni écrites ni étiquetées : leurs lignes n'existent que sur `eq/paquet-44`. Rien n'est perdu : la fusion d'essai avec `eq/paquet-44` (04c184fdc) passe sans conflit et garde les trois lignes. | phrase à préciser |
| 3 | mineur | `test_garde_transverse.sh:80` cherche les doublons par nom exact. Une ligne large ajoutée à la main (`*Tour6Tuto*`) fait jouer des classes étiquetées une deuxième fois et le test reste vert. Aucune ligne de ce genre aujourd'hui. | ouvert |
| 4 | mineur | La ligne d'ancrage n'est gardée que par `test_garde_transverse.sh`, que rien ne lance tout seul (ni CI, ni contrôles rapides). Si elle partait avec toutes les autres lignes, `entree-paquet.sh:143-150` lancerait Gradle sans filtre, donc toute l'appli. Le rapport le signale et donne la ligne à ajouter. | au chef |
| 5 | mineur | Hérité, non aggravé : `garde-transverse.sh:93-119` dit VERT pour une classe dont tous les tests sont sautés, ou dont le résultat contient 0 test. L'ancien script faisait de même. | hérité |

## Vérifié sans rien trouver
- **Classe perdue** : aucune. Comptage refait sans le test du lot : 14 + 42 filtres avant, 48 étiquettes + 8 lignes après, chacun résolu vers les classes déclarées dans `app/src`. 56 classes des deux côtés, les mêmes ; aucun filtre sans classe.
- **Classe jouée deux fois** : aucune ; aucun filtre `*.Nom` ne désigne deux classes. Une ligne en double exact, une étiquette retirée ou écrite entre crochets sur une des 56 font rougir le test du lot.
- **Verdict** (faux Gradle, sur une copie) : résultat absent, résultat illisible ou Gradle en échec donnent le code 1.
- **`garde-classes.txt`** : avec l'ancre seule, l'ancre seule est demandée ; une ligne ajoutée à la main est jouée ; `:project-model:test` reste demandé.
- **Fusions d'essai** avec l'intégration du moment (77616dcc0), `eq/paquet-44` et `eq/paquet-46` : sans conflit, étiquettes gardées.
- **Fichiers** : tous dans la liste permise. Côté tests, 48 lignes ajoutées, toutes l'étiquette, plus `GardeTransverse.kt` ; aucun corps de test modifié. `entree-paquet.sh` inchangé.
- **Commits du lot** : ni secret, ni donnée privée, ni nom de modèle.
- **614833ec5 → 4fce2d966** : une seule ligne ajoutée, « chemin: », à la fin du rapport ; ni code, ni test, ni script. Le test qu'elle nomme existe ; elle dit elle-même que le lot ne touche aucun écran. Le reste a été relu sur 614833ec5, identique hors de cette ligne.
- **Chiffres du rapport** : rouge 6 sur 15 rejoué avec l'ancien script, 0 sur 15 aujourd'hui ; durées et nombres de tests conformes aux deux sorties ; 125 tests et 19 rouges conformes au journal.

## Non vérifié
- Gradle n'a pas été relancé : la garde verte (754 tests) est lue dans la sortie fournie.
- Les fichiers dits « tenus » : cette copie n'a pas les branches des autres lots, `lots-ouverts.sh` y répond « 0 lot ouvert ».
- La liste des 19 rouges : le journal gardé n'en donne que le nombre ; seul celui de `HumanLucasBugsTest` y est lisible.

Verdict : 0 bloquant, 0 grave

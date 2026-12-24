# REP-BANC-MARGE : les contrôles du banc en deux parties (rapport)

Branche : `eq/rep-banc-marge`, partie de 245d32ff8. Rien n'est « corrigé » : tout est « tenté », à constater par un testeur neuf.

## Le défaut

CI 1240 : le job « Bench tests and pre-flight » coupé à 15 min, sans test rouge. Le même travail prenait 12 min 12 s en CI 1239 : une machine un tiers plus lente suffisait.

## Ce qui a changé

1. `controles-rapides.sh --part i/2` ne joue qu'une partie. Sans argument, il joue toute la liste, comme avant (`entree-paquet.sh` et le morceau `prevol-controles` n'ont pas changé).
2. Le job `outils` de `ci.yml` devient une matrice de deux machines. Son identifiant et sa limite (15 min) ne bougent pas. `publish` l'attend toujours : la matrice n'est « success » que si les deux parties sont vertes. Le job s'affiche maintenant « Bench tests and pre-flight (part 1/2) » et « (part 2/2) ».
3. `test_pre_vol.sh` retire de son dépôt jouet les branches des cas finis. Elles restaient ouvertes jusqu'à la fin, et `lots-ouverts.sh` les comparait deux à deux à chaque appel : un appel de `pre-vol.sh` prenait 14,5 s avec 73 lots ouverts, 0,6 s avec 3 (dont `lots-ouverts.sh` seul : 14,1 s et 0,1 s).
4. `scripts/ci/test_controles_parts.py`, neuf, joué par la partie 2.

## Durées

Sur GitHub, avant : CI 1239 (job 159014720280). Après : CI 1241 (run 51478922721, étendue « tests », commit 57a0ed0be).

| | Avant | Après |
|---|---|---|
| Le job entier | 12 min 12 s | partie 1 : 3 min 48 s ; partie 2 : 5 min 29 s |
| dont `test_pre_vol.sh` | 351 s | 82 s |
| dont `test_entree_paquet.py` | 177 s | 222 s |

- Une seule CI mesurée, donc une seule machine par partie. Par calcul : un tiers plus lente, la partie 2 prendrait environ 7 min 20.
- Dans le conteneur de l'équipe, `test_pre_vol.sh` passe de 10 min 48 s à 2 min 11 s.

## Les contrôles, avant et après

Partie 1 : `pre-vol.sh --ci --rapide` (les tests du portail et du banc, dont `test_pre_vol.sh`, et la lecture des workflows).

Partie 2, dans l'ordre d'avant : `shards.py selftest`, `shards.py policy`, `test_shards_policy.py`, `test_shards.py`, **`test_controles_parts.py` (neuf)**, `audio-thread-lint.py`, `test_audio_thread_lint.py`, `test_etendue.py`, `test_sante_file.py`, `test_entree_paquet.py`, `test_selftest_couvre.sh`, `test_garde_transverse.sh`, `test_controles_rapides.sh`, `test_gradle_file.sh`, `test_juge_rapide.py`, `garde-workflow.py`, `garde-integration.sh --fetch`, `test_garde_marbre.py`, `garde-marbre.py`.

Preuves que rien ne manque :
- le script d'avant et celui d'après, sans commentaires ni retraits : les lignes de contrôle sont les mêmes, plus `test_controles_parts.py` ;
- journaux de CI 1239 et 1241 : les 56 lignes « vert » sont identiques ; 175 tests Python comptés avant, 181 après (les six du test neuf ; un septième est venu après la relecture) ;
- `test_pre_vol.sh` : les 141 cas constatés sont identiques, dans le même ordre.

- `test_no_check_of_the_list_before_the_split_is_gone` garde la liste des 19 contrôles d'avant : un redécoupage qui en perd un est rouge.

Un contrôle ajouté hors des deux parties est joué deux fois, un contrôle mis dans une partie que la CI ne lance pas n'est joué par personne : les deux rendent `test_controles_parts.py` rouge (essayés dans le test lui-même).

## Défauts

- Phrase 1 : mesurée ci-dessus ; `test_a_red_part_is_a_red_job_and_no_limit_went_up` refuse une limite au-dessus de 15.
- Phrase 2 : `test_no_check_of_the_list_before_the_split_is_gone`, `test_the_parts_play_each_check_once`, `test_a_check_left_out_of_the_split_is_seen`, `test_the_workflow_starts_every_part`.
- Phrase 3 : les mêmes (la liste entière est la référence) et `test_controles_rapides.sh`.
- Phrase 4 : `test_a_red_check_is_a_red_part_and_a_red_whole` (chaque contrôle rougi tour à tour), `garde-workflow.py` FR-4. Pas vu en vrai : aucune CI rouge n'a été provoquée.
- Phrase 5 : aucun lancement en parallèle dans une même machine ; les listes ci-dessus.

Rouge 18caaa97, vert 57a0ed0b ; suite de la relecture (constats 1 et 2) : 23f706ca4, le test seul.

## Limites et suites

- `test_pre_vol.sh` ne passe plus, par accident, avec 80 lots ouverts à la fois. Aucun cas ne vérifiait ce nombre.
- Hors de mes fichiers : `lots-ouverts.sh` compare tous les lots ouverts deux à deux. Avec beaucoup de vraies branches `eq/<tour>-*` ouvertes, chaque pré-vol réel en paie le prix (14 s à 73 lots). À voir par le lot qui tient ce fichier.
- La ligne de `test_controles_parts.py` effacée du script ne rougit rien : un test ne se garde pas lui-même. Remède, hors de mes fichiers : l'ajouter à la boucle de `scripts/bench/test_selftest_couvre.sh:30`.
- `test_entree_paquet.py` est maintenant le plus long (222 s sur les 329 s de la partie 2) : c'est lui à alléger si la partie 2 grossit.

## Texte de règle proposé

Dans `CLAUDE.md`, « Étendue de la CI », à la place de « Un nouveau contrôle rapide = une ligne de `scripts/ci/controles-rapides.sh`, jamais une étape du workflow. » :

« Un nouveau contrôle rapide = une ligne de `scripts/ci/controles-rapides.sh`, dans une de ses parties (la plus courte), jamais une étape du workflow ; une partie qui dépasse 8 minutes se découpe (`PARTS` du script et matrice `part` de `ci.yml`). »

## Tests et chemins

tests: aucun : lot du banc seul (scripts, leurs tests et le workflow), aucun code de l'appli ni test Gradle changé ; banc : `scripts/ci/test_controles_parts.py`, `scripts/bench/test_pre_vol.sh`, `scripts/bench/test_controles_rapides.sh`, `scripts/bench/selftest.sh`

fichiers: .github/workflows/ci.yml, scripts/ci/controles-rapides.sh, scripts/ci/test_controles_parts.py, scripts/bench/test_pre_vol.sh

chemin: banc, siège joué depuis ses commandes, fin écrite dans fin.txt | test: BenchTour1Test#nothingChangesIgnoresLooksAndLongWork

## Contrôles finaux

Joués sur 57a0ed0be :
- `shards.py policy` et `selftest` : verts.
- `controles-rapides.sh` sans argument : vert, 9 min 54 s dans le conteneur, 20 contrôles.
- CI 1241 (étendue « tests ») : verte en entier.
- `scripts/bench/selftest.sh` : premier passage sans verdict (401 verts, 0 rouge, 168 sautés, mais tampon refusé : ce rapport a été commité pendant qu'il tournait). Relancé sur 975c54897 (même code que 23f706ca4) : vert, 401 verts, 0 rouge, 168 sautés.
- `controles-rapides.sh` sans argument, sur 975c54897 : vert, 8m13.665s. Aucune CI n'a rejoué 23f706ca4 (le test seul a changé).

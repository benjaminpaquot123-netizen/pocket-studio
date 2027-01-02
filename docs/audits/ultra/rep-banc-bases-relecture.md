# REP-BANC-BASES : relecture finale

relecteur : agent neuf, lecture seule, n'a pas écrit le code

relu : 79a3b0d80991334e08782a738a5b5fe2c0c0881d

Sixième relecture, chaque fois par un agent neuf ; ce que les cinq premières ont trouvé est dans le rapport. Les essais ont été joués sur d7adad635 ; l'écart avec le commit relu, lu aussi, est un seul mot d'un commentaire de `fusion-equipes.sh`.

## Vérifié

- `test_portes_bases.py` : 35 tests verts.
- 460 dépôts jouets au hasard menés au bout, anciens et nouveaux scripts (une troisième série s'est arrêtée sur une erreur du script du relecteur). Fusions propres sans rien d'écrit : 204, aucune fausse alerte (33 avec l'ancienne porte). Aucun écart entre la porte et le pré-vol. Aucun vrai changement dit par l'ancienne porte et tu par la nouvelle.
- `register_ok` : 2 500 registres au hasard, aucun oui à tort hors l'exception écrite dans les décisions.
- Pannes simulées de git, awk, sort, comm, sed et grep : aucune ouverture nouvelle, quatre anciennes fermées.
- Fichiers : les commits du lot ne touchent que des chemins permis. L'empreinte des règles de la porte est inchangée.

## Remarques (mineures, laissées telles quelles)

1. Nouveau : quand le lot et l'intégration ont ajouté la même ligne du registre à deux endroits, et que le rejeu ne sert pas, la porte et le pré-vol disent le registre changé à tort. Sens fermé ; aucune ligne en double dans les 48 versions du registre.
2. Déjà là avant ce lot : `json-merge-ok.py` (hors de la liste du lot) ne voit pas une clé json écrite deux fois à la main, si la dernière valeur est la bonne et que le rejeu ne sert pas.
3. Déjà là avant ce lot : le pré-vol ne dit rien si `git diff` ou `git ls-tree` échoue à chaque appel ; la porte, elle, reste fermée.

## Pas vérifié par le relecteur

- BASES-2 et BASES-3 : code et tests du lot lus, sans dépôt jouet à lui.
- `test_fusion_bases.py`, `test_pre_vol.sh`, le self-test, les contrôles rapides, les durées et les rejeux sur de vraies branches.

Verdict : 0 bloquant, 0 grave

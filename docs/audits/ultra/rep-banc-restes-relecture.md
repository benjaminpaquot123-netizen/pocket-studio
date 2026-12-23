# Relecture neuve du lot REP-BANC-RESTES

relu : e383b74355a1fadd98faa9c2da4363ea8b32e067

Troisième passage, le 2026-12-23, après la fusion de l'intégration : section à la fin. Le deuxième portait sur
`6a07ee1e0c88c27ae19933843c6ff6c7c3a82a51`. Le premier portait sur `c554089d2de5b5d924ade7979e08bd3fe89a772a` et a conclu à un bloquant et aucun
grave (huit mineurs). Depuis, seul `docs/audits/ultra/rep-banc-restes-rapport.md` a changé (vérifié par `git diff`) :
les constats sur le code valent donc toujours.

## Ce qui a été lu et rejoué

Premier passage. Lu : `CLAUDE.md`, la fiche, le rapport, les commits propres au lot et l'état final des fichiers touchés.
Tous les fichiers des commits du lot (hors fusions) sont dans la liste de la fiche ; aucun secret, aucun audio, aucun nom
de modèle vu. Rejoué, vert :
- `test_fusion_bases.py` 12, `test_ci_rouge_relances.py` 19, `test_stable.py` 5, `test_verifie_fiches.py` 6,
  `scripts/ci/test_shards.py` 7 ; `test_garde_transverse.sh` et `test_selftest_couvre.sh` : 0 rouge ;
- `rapport-zone.py` sur des rapports d'essai, dans un clone jetable, et `ci-rouge.sh` sur une CI d'essai.

Deuxième passage. Lu : les deux commits de texte et le rapport entier. Rejoué sur le rapport de la branche :
- `rapport-zone.py` : accepté (sortie 0), six filtres, les six bons ;
- le contrôle des filtres de `porte-paquet.sh` (64-97), extrait tel quel : aucun filtre inconnu ;
- `rapport-zone.py --corrections` : sortie 0.

Cru sans le rejouer :
- tout résultat Gradle (rouges, verts, dix passages de suite, fréquences 9/60 et 23/60), et `garde-transverse.sh`
  (48 classes, 754 tests), ajouté au rapport depuis ;
- `selftest.sh` (392 verts), `controles-rapides.sh` en entier, `test_pre_vol.sh`, `test_portail4.py`, `test_porte_paquet.py` ;
- la lecture des deux vraies CI par `ci-rouge.sh` ;
- que les tests neufs sont rouges sans la correction : l'ordre des commits a été vu, le rouge n'a pas été rejoué.

## Suite donnée au premier passage

| Constat | État |
|---|---|
| Bloquant 1 : une puce du rapport lue comme huit filtres Gradle (levé, rejoué au deuxième passage) | corrigé |
| Mineur 1 : un test de script qui ne peut pas échouer est accepté | restant, déclaré de travers (ci-dessous, 1) |
| Mineur 2 : un test shell en `set -e` sans `exit` est refusé | restant, non déclaré (ci-dessous, 2) |
| Mineur 3 : `grep -q` dans `test_garde_transverse.sh`, joué à chaque fois | déclaré |
| Mineur 4 : lignes fausses de `garde-integration.sh` | levé |
| Mineur 5 : des `head -1` au bout d'un tuyau | déclaré, liste incomplète (ci-dessous, 3) |
| Mineur 6 : une permission sans réponse reste posée, le test ne joue pas tout le chemin | déclaré |
| Mineur 7 : `#cancelDuringAShare…` corrigé sans commit rouge | déclaré |
| Mineur 8 : `ci-rouge.sh` sort en 2 après avoir dit un rouge | déclaré |

## Bloquant

Aucun.

## Grave

Aucun.

## Mineur

1. `docs/audits/ultra/rep-banc-restes-rapport.md:38-39` (phrase neuve) : « le contrôle prouve qu'un test existe et peut
   finir en échec » est faux pour la deuxième moitié. `scripts/bench/rapport-zone.py:153-164` accepte un `.sh` qui ne fait
   que `echo ok; exit 0`, un `.py` qui ne fait que `sys.exit(0)`, un unittest réduit à `self.skipTest`, un module marqué
   `pytest.mark.skip` (cas joués). Conséquence : le relecteur pourrait croire ce point vérifié par l'outil.
2. `scripts/bench/rapport-zone.py:163` : un vrai test shell en `set -e` sans aucun `exit` est refusé, alors qu'il peut
   échouer. Aucun `test_*.sh` suivi n'est dans ce cas aujourd'hui ; le rapport ne le dit pas.
3. `docs/audits/ultra/rep-banc-restes-rapport.md:59` (ligne neuve) : la liste reprend celle du premier passage, qui était
   incomplète. Manquent au moins `pre-vol.sh:165` et `fusion-equipes.sh:26, 316, 331` (les trois derniers se terminent par
   `|| true`). Ces lignes datent d'avant le lot.

Déclarés dans le rapport, toujours vrais, rien à refaire pour l'entrée : les mineurs 3, 6, 7 et 8 du premier passage.

## Fusion de l'intégration (2026-12-23)

Ce qui a bougé depuis `6a07ee1e0` : la relecture (`59a40a25a`) et la fusion `e383b7435`, rien d'autre.
- Fusion mécanique : son arbre est celui de `git merge-tree --write-tree` sur ses deux parents (`36d78deed`), sans
  conflit ni retouche à la main.
- Aucun fichier de la ligne « fichiers: » du rapport n'a changé avec elle ; aucun fichier de l'intégration n'a disparu.

Lignes « chemin: », jouées sur le rapport de la branche avec les deux versions de `rapport-zone.py` :
- `eq/paquet-49` (identique à celle de l'intégration fusionnée) : sortie 1, six refus, exactement les six lignes
  « test: scripts/… » (« is not « chemin: <écran> | test: Classe#méthode » ») ; les six lignes `Classe#méthode` passent ;
- celle du lot : sortie 0, les six filtres, aucun refus.
Le refus vient donc de l'ancien outil, pas du rapport. Tant que l'intégration garde l'ancien, un contrôle lancé depuis
elle refusera ce rapport.

Rejoué sur `e383b7435`, vert : `test_fusion_bases.py` 12, `test_ci_rouge_relances.py` 19, `test_stable.py` 5,
`test_verifie_fiches.py` 6, `scripts/ci/test_shards.py` 7, `test_selftest_couvre.sh` 15, `test_garde_transverse.sh` 15.
`test_pre_vol.sh` : pas allé au bout, coupé deux fois par la limite de 9 minutes (machine chargée). Au premier essai,
117 verts, 0 rouge ; seul le tout dernier contrôle (« shards.py » vert sur l'arbre fusionné) et le bilan n'ont pas été joués.

Non rejoué après la fusion : tout test Gradle (dont les six filtres de « tests: »), `selftest.sh`,
`controles-rapides.sh` en entier et `garde-transverse.sh`. Aucun constat nouveau ; les trois mineurs ci-dessus restent.

Verdict : 0 bloquant, 0 grave

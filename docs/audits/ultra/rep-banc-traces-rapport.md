# REP-BANC-TRACES : rapport

tests: *HumanRemixJourneyTest
fichiers: scripts/bench/verifie-chantier.py scripts/bench/fusion-equipes.sh scripts/bench/fusion-touche-lot.sh scripts/bench/lots-ouverts.sh scripts/bench/test_juge_rapide.py scripts/bench/test_fusion_bases.py scripts/bench/test_fusion_touche_lot.sh scripts/bench/test_lots_ouverts.sh scripts/ci/controles-rapides.sh docs/audits/ultra/rep-banc-traces-rapport.md docs/audits/ultra/rep-banc-traces-relecture.md
chemin: scripts/bench/verifie-chantier.py | test: scripts/bench/test_juge_rapide.py
chemin: scripts/bench/fusion-equipes.sh | test: scripts/bench/test_fusion_bases.py
chemin: scripts/bench/fusion-touche-lot.sh | test: scripts/bench/test_fusion_touche_lot.sh
chemin: scripts/bench/lots-ouverts.sh | test: scripts/bench/test_lots_ouverts.sh
chemin: scripts/bench/ci-rouge.sh | test: scripts/bench/test_ci_rouge_relances.py

Branche `eq/rep-banc-traces`, partie de `eq/rep-banc-restes-2` (deccc6987) ; l'intégration `ccr-80af1a1b-mn0wec` y est
fusionnée (a512cd4d0). Aucun code de l'appli touché. Tout est « tenté ». La ligne « tests: » reprend la classe du
prédécesseur : ce lot n'a pas de test d'appli à lui.

## État des points

| Repère | État | Rouge | Vert |
|---|---|---|---|
| JUGE-RAPIDE, expressions compilées et réponses de git gardées | tenté | 16da6ce0d | 548f1f4c3 |
| JUGE-RAPIDE, pas de question d'ascendance sans rejeu écrit | tenté | dd6dc2dbb | 94f21bd2a |
| FUSION-RESTES, correction relue défaite ou abandonnée | tenté | 1309fe976 | 0f4b583a3 |
| FUSION-RESTES, mode du fichier changé après la relecture | tenté | 8aa4d0d29 | 0ba8874c4 |
| FUSION-RESTES, fichier remis après la fusion | tenté | 982dba3b9 | a50f8d57c |
| FUSION-RESTES, fichier touché des deux côtés remis après la fusion (trouvé par la relecture) | tenté | 7a8f41a00 | eb99c744c |
| FUSION-RESTES, fichier renommé, nom accentué | tenté | a87eab197 | 4ef9f43f6 |
| FUSION-RESTES, tuyaux « \| head » du portail | tenté | 9befca91b | ebfe97eec |
| FUSION-RESTES, fichier pris de l'intégration du jour | tenté | c37493b91 | 49199af17 |
| FUSION-RESTES, « une des deux bases » dans fusion-equipes.sh | déjà fait | | preuve ci-dessous |
| FUSION-RESTES, tous les ancêtres communs dans fusion-touche-lot.sh | tenté | a181a035c | 0da44cfe1 |
| LOTS-TUYAU | tenté | 8f7cca9b0 | eb2ea8974 |
| ROUGE-MODELE | déjà fait | | preuve ci-dessous |

## 1. JUGE-RAPIDE

Durée du juge seul sur la machine (4 cœurs), même tête (a512cd4d0), même entrée : **311 s avant, 82 s après**.

Sortie comparée par `cmp`, ancien juge contre neuf :

| Tête | Entrée | Avant | Après | Sortie |
|---|---|---|---|---|
| a512cd4d0 | sans `--resume` | 311 s | 82 s | identique, 951 lignes, code 1 |
| eb2ea8974 | `--resume` d'une trace du portail | 349 s | 84 s | identique, 969 lignes, code 1 |

La seconde ligne n'est pas mesurée dans les mêmes conditions : l'ancien juge y tournait seul, le neuf à côté d'un autre
passage. Ce résumé est celui d'un autre code, donc refusé par les deux juges : aucun passage n'a été comparé avec un
résumé accepté. Un premier essai de cette comparaison donnait une ligne différente parce que l'ancien juge était lancé
depuis un autre dossier et ne trouvait pas `tampon.sh` ; relancé à sa place, il donne la même sortie.

Ce qui change : les trois expressions qui coûtaient (`_declaration`, `_whole`, `_whole_pair`) restent compilées en mémoire ;
l'existence d'un commit et l'ascendance ne se demandent qu'une fois à git ; la preuve écrite sur le disque se lit avant de
demander l'ascendance. D'autres expressions, peu coûteuses, se construisent encore à chaque appel. Aucune règle assouplie.
`test_juge_rapide.py` échoue si l'une de ces trois expressions est recompilée à chaque appel ou si un verdict change ; il ne
surveille pas les autres.

Inscription du test neuf : `scripts/ci/controles-rapides.sh`, après `test_gradle_file.sh`. Ce fichier n'était pas nommé
dans la fiche ; c'est l'endroit où ces tests s'inscrivent. Le chemin `scripts/bench/controles-rapides.sh` de la fiche
n'existe pas : c'est celui-là qui a été joué.

## 2. FUSION-RESTES

- « Une des deux bases » : `common_base()` réunissait déjà tous les ancêtres communs. Preuve :
  `test_fusion_bases.py::test_a_lot_built_on_a_lot_that_entered_passes`.
- Le portail relit maintenant, après la relecture : tout ce que l'intégration a apporté et que la branche n'a pas tel quel
  (fichier touché par l'équipe ou non), les deux noms d'un fichier renommé, le mode du fichier. Passent la fusion à trois
  ordinaire et la version de l'intégration d'un fichier que l'équipe n'avait pas changé.
- Exceptions d'avant ce lot, laissées telles quelles : `corrections.tsv` se compare en lignes, les captures ne sont pas
  relues en mode boost, et dans un `.json` `json-merge-ok.py` accepte l'une ou l'autre valeur d'une clé changée des deux
  côtés. Limite connue : une clé JSON relue peut donc encore revenir à la valeur de l'intégration.
- Deux gardes contre l'excès de zèle : `what_the_merge_gives_passes` (vert avant et après) et
  `today_s_version_of_the_integration_passes`. Cette dernière répare un faux refus que ma propre correction avait créé.
- Le portail est donc plus sévère : une branche qui a défait une correction relue, ou changé un mode après la relecture,
  est refusée là où elle passait.
- `pre-vol.sh` garde une empreinte des refus du portail. Un de mes commentaires y comptait comme un refus et rougissait
  `test_portail4.py` ; il est reformulé (8182ce2f7). Aucun refus n'a changé de texte, l'empreinte est la même qu'avant.

## 3. LOTS-TUYAU

Avec 20 000 fichiers communs, la fonction `common` rendait le bon nom mais sortait en 141. Le verdict du script entier
était déjà juste de bout en bout : seul le code de sortie de la fonction était faux.

## 4. ROUGE-MODELE

Déjà fait par REP-BANC-RESTES (9df964021). Preuves dans `test_ci_rouge_relances.py` :
`test_a_red_of_project_model_at_the_first_attempt` (artefact fabriqué, tentative 1) et
`test_project_model_s_first_results_missing_are_said`.

## Non pris

- `scripts/bench/pre-vol.sh` (hors liste), fonction `after_review`, vers la ligne 80 : elle retire encore les fichiers que
  l'équipe avait touchés. Le pré-vol ne dira donc pas un fichier partagé remis à son texte relu ; le portail, lui, le
  refuse. À aligner : `names "$mb" "$2"` sans la soustraction. Lu, non joué.
- `scripts/bench/json-merge-ok.py` (hors liste) : la limite ci-dessus.

## Vérifications

Tests d'outils verts sur eb99c744c : test_fusion_bases (en entier), test_portail3, test_portail4, test_constate,
test_socle. Verts sur 8182ce2f7, sans changement depuis dans les scripts qu'ils visent : test_juge_rapide,
test_fusion_touche_lot, test_lots_ouverts, test_ci_rouge_relances. Verts sur eb2ea8974, avant les deux dernières retouches du portail : test_pre_vol,
test_selftest_couvre, test_porte_paquet, test_porte_large, test_rejeu_defauts.

Sur ac4feb190 (même code que la tête, seul ce rapport change ensuite) :

- `scripts/ci/controles-rapides.sh` : tout est vert, 1 233 s ;
- `scripts/bench/selftest.sh` : 392 verts, 0 rouge, 0 en quarantaine, 168 sautés, 1 877 s. Le juge y compte 947 écarts.

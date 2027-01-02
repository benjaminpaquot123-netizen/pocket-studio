# Tour 9, lot FILE-RAPIDE : relecture neuve

Relu : d8093af61

Trois relecteurs neufs (sous-agents, à l'aveugle, aucun n'a écrit le code), un par passe. Le code a été lu jusqu'à
721d51919 ; d8093af61 n'ajoute que trois textes (le rapport, les décisions du lot, une ligne de `docs/PROGRESS.md`).

- Première passe, sur 37a6ff466..9c18a915e (tout le lot) : 5 moyens, 4 mineurs.
- Seconde passe, par un autre relecteur, sur 3fcfdda23..5af2c854e (les réparations de la première) : chaque
  réparation tient ; 4 mineurs de plus.
- Troisième passe, courte, sur e81434011..721d51919 (fusion de l'intégration 7ee2220cb résolue à la main dans
  `scripts/bench/garde-integration.sh`, règle FR-6, drapeau de relance retiré) : rien de perdu des deux côtés de la
  fusion, `bash -n` et `test_garde_integration.sh` verts, `garde-workflow.py` sort en 0, `shards.py policy` OK ;
  4 mineurs.

Moyens, tous corrigés par un test rouge puis vert :
- moyen, corrigé (f018049e3, 4f7b13440) : une entrée de paquet dont le message nommait un autre commit que celui
  fusionné passait la garde de l'intégration ;
- moyen, corrigé (mêmes commits) : un `.md` hors de la racine et de `docs/` comptait comme « texte » ;
- moyen, corrigé (7fb274257, f4d2dea0a) : une CI « tests » rouge sur la tête d'un paquet était lue comme sa CI ;
- moyen, corrigé (ada186ddb, 5af2c854e) : un script de test lancé par un long job n'était pas lu pour l'étendue ;
  une CI verte de « pull request » prouvait un commit qui ne contenait pas sa base ;
- moyen, corrigé (mêmes commits) : le calcul de l'étendue n'avait pas de limite de temps, et une étendue vide
  n'était pas lue « complet ».

Mineurs corrigés (4099569c8, e81434011) : un nom de branche fini par une date cachait le sha écrit après lui ; un
script de test nommé par un script d'un long job n'était pas lu.

Mineurs notés, non corrigés (dits dans le rapport) : la ligne de fusion garde `[skip ci]` (voulu) ; un `.md` de
`docs/` lu par un test passe la garde à la main mais reçoit une CI complète ; `ci-attente.sh` interrompu peut laisser
une CI en file ; « nommé par les contrôles rapides » n'est pas « joué » ; une CI « tests » rouge sur les seuls tests
du banc coûte un passage de plus ; FR-6 ne lit que `ci.yml` et que l'écriture `-Ptest.retry` ; aucun test à part pour
FR-6 (son rouge est la garde elle-même sur le workflow de 29b2c11f7) ; `app/build.gradle.kts` et `THIRD_PARTY.md`
(fichiers du lot `reglage2-v2`) parlent encore de la relance en CI.

Preuve en vrai : CI 1163 verte sur 721d51919 (21 jobs, recomptage, 13 598 tests, 0 rouge).

Verdict : 0 bloquant, 0 grave

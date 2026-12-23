# REP-BANC-FUSION : rapport

tests: aucun : lot du banc, aucun code ni test de l'appli touché (tests du lot : les six fichiers de la ligne « fichiers: » qui commencent par `test_`)
fichiers: scripts/bench/fusion-equipes.sh scripts/bench/test_fusion_bases.py scripts/ci/shards.py scripts/ci/test_shards.py scripts/bench/ci-rouge.sh scripts/bench/test_ci_rouge_relances.py scripts/bench/test_pre_vol.sh scripts/bench/test_ultra_bench.py docs/audits/ultra/prep-reparations/verifie-fiches.py scripts/bench/test_verifie_fiches.py docs/audits/ultra/rep-banc-fusion-rapport.md docs/audits/ultra/rep-banc-fusion-relecture.md
chemin: banc, hors appli (self-test rejoué, ne prouve pas ce lot) | test: BenchSelfTest#aPadLiveLineSaysThePadsLightAsDrawn
Preuve du lot : `scripts/bench/fusion-equipes.sh`, testé par `scripts/bench/test_fusion_bases.py`.
Preuve du lot : `scripts/ci/shards.py durations`, testé par `scripts/ci/test_shards.py`.
Preuve du lot : `scripts/bench/ci-rouge.sh`, testé par `scripts/bench/test_ci_rouge_relances.py`.
Preuve du lot : `scripts/bench/test_pre_vol.sh`, testé par `scripts/bench/test_pre_vol.sh`.
Preuve du lot : `docs/audits/ultra/prep-reparations/verifie-fiches.py`, testé par `scripts/bench/test_verifie_fiches.py`.

Branche `eq/rep-banc-fusion`, partie de `eq/rep-banc-rejeux`, avec `eq/rep-banc-relance` et l'intégration fusionnées. Rien dans l'appli. Aucun « déjà fait ».

| Défaut | État | Ce qui change |
|---|---|---|
| FUSION-BASES | tenté | Le portail compare un lot empilé à toutes ses bases communes, réunies en une seule. Un fichier d'autrui ou un code changé après la relecture reste refusé, avec une ou deux bases. |
| DUREES-DOUBLE | tenté | Une classe rejouée, dans le même job ou par une relance GitHub, compte une fois. |
| ROUGE-RELANCE | tenté | `ROUGE` = vrai rouge ; `INSTABLE` = rouge puis vert à la relance. Rouge puis sauté ou absent reste `ROUGE`. Une tentative qu'on ne peut pas lire est dite et n'efface rien. |
| PREVOL-G4 | tenté | Voir « Cause de G4 ». |
| DESCRIPTION | tenté | Phrase remise juste ; pas de test (un commentaire). |
| FICHES-PARTAGE | tenté | Un partage passe si le plan nomme tous ses lots pour ce fichier, chacun dans sa vague ; sinon il échoue et nomme les lots non écrits. |

## Cause de G4
C'est une course dans le test, pas une faute de l'outil jugé. Le test cherchait une phrase par `printf … | grep -q` sous `pipefail` : `grep` s'en va dès qu'il a trouvé, `printf` est tué en écrivant la suite, et « trouvé » se lit « absent ». Mesuré : 0 fausse absence sur 3000 essais au calme, 4 sur 24000 avec huit boucles sur quatre processeurs. Les 21 endroits lisent maintenant sans tuyau, et un cas neuf le garde. Le journal du rouge d'origine n'a pas été retrouvé : la cause est reproduite, son lien avec ce passage-là est déduit.

## Lignes à ajouter (fichiers interdits à ce lot)
Dans `scripts/bench/selftest.sh`, après la ligne de `test_porte_paquet.py` :

```
[ ! -f scripts/bench/test_fusion_bases.py ] || script_test "scripts du banc, bases de fusion" python3 -I scripts/bench/test_fusion_bases.py
[ ! -f scripts/bench/test_ci_rouge_relances.py ] || script_test "scripts du banc, ci-rouge et relances" python3 -I scripts/bench/test_ci_rouge_relances.py
[ ! -f scripts/bench/test_verifie_fiches.py ] || script_test "scripts du banc, fiches partagées" python3 -I scripts/bench/test_verifie_fiches.py
```

Dans `scripts/ci/controles-rapides.sh`, après `test_shards_policy.py` (rien ne joue `test_shards.py` tout seul aujourd'hui) :

```
python3 -I scripts/ci/test_shards.py
```

## Trouvé en route, pas corrigé
- `scripts/bench/pre-vol.sh:407` (interdit ici) garde le tuyau fautif de G4 : la ligne « mesure avant: » d'un lot moteur peut être lue comme absente, donc un refus à tort, rare.
- `scripts/bench/fusion-equipes.sh:214` aussi, en mode boost seulement : là, un état réservé pourrait passer. Hors des six défauts : non touché.
- `verifie-fiches.py` sort encore en erreur sur le vrai dossier : 32 fautes au commit relu (859 avant la correction, sur moins de fiches). Plus aucune sur les six fichiers que tout le monde touche. Restent des fiches du banc (vague 0) sans ligne « fichiers: » ni appel du pré-vol ou avec un fichier introuvable, `REP-RESTES-C` absente du plan (9), et deux dossiers partagés en vague 0 que le plan n'admet pas : `app/src/test/java/com/pocketstudio/app/` (REP-BANC-ETIQUETTE, REP-ROUGES-APPROOT) et `docs/audits/ultra/` (REP-BANC-INSTABLES, REP-ROUGES-APPROOT). À corriger dans les fiches ou le plan.
- Déjà là avant ce lot, trouvé par la relecture : un lot relu qui fusionne l'intégration puis efface un fichier qu'elle vient d'apporter passe l'étape de contrôle du portail (boucle `git diff --name-only "$read_sha"` de `fusion-equipes.sh`), avec une ou deux bases.
- La baisse des fautes de `verifie-fiches.py` vient surtout de ceci : l'outil prenait pour « permis » les fichiers nommés après « Interdits : » dans le même paragraphe.

## Après la première relecture (8d7c430c)
- Grave : avec trois tentatives, un test rouge, puis vert à sa relance dans le job, puis sauté ou absent, sortait `INSTABLE`. Il reste `ROUGE` ; un cas de test le garde.

## Ce qui n'est pas vert ou pas mesuré
- Le vrai cas `eq/rep-tuto-parties` n'a pas été rejoué (fusion introuvable par son nom) ; les deux bases communes sont jouées sur un dépôt jouet.
- Aucune vraie CI n'a encore d'artefacts numérotés : `INSTABLE` n'est vu que sur de faux rapports. Lu sur deux vraies CI d'avant : 51001193890 (18 rouges) et 49875254557 (verte à la tentative 2 : ses 7 rouges restent écrits `ROUGE`, avec une ligne qui prévient que la relance a pu les verdir).
- Seconde relecture, déjà là avant ce lot : les `git diff --name-only` du portail lisent un effacement plus un ajout de même contenu comme un renommage (`--no-renames` montre l'effacé) ; et `ci-rouge.sh` ne liste pas les rouges de `project-model` à la tentative 1, absents de l'artefact.
- Self-test sur 858000dd : 391 verts, 0 rouge, 0 en quarantaine, 168 sautés. Le code n'a pas changé depuis.
- Réglé au paquet 47 (2026-12-22) : une seule ligne « chemin: », vers un test du banc dans l'appli, qui dit ne pas prouver ce lot ; les cinq preuves sont juste dessous. Avant :
- Pré-vol : RECALÉ, sur la seule forme des cinq lignes « chemin: ». `scripts/bench/rapport-zone.py:147` n'accepte qu'un `Classe#méthode` de `app/src/test` ; la fiche admet un fichier de test, et les preuves de ce lot sont des tests Python ou shell. Aucun test Android ne couvre ces outils : en citer un aurait été faux. À décider par le chef : faire accepter à `rapport-zone.py` (hors des fichiers permis ici) un fichier de test présent dans la branche. Relecture et verdict : acceptés à b3746e98 ; le rapport a changé ensuite, donc relu à nouveau au paquet 47.

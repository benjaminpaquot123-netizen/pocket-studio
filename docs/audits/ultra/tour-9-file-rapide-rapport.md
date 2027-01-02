# Tour 9, lot FILE-RAPIDE : rapport

Branche `eq/tour-9-file-rapide` (copie de `claude/friendly-hopper-0xb7i6`), posée sur `eq/tour-9-reglage2-v2` : elle
entre **après** lui (ou avec lui, dans le même paquet). Elle contient l'intégration 7ee2220cb. Demande de Benjamin (2026-12-15) : « Je fais cet audit toutes
les semaines et ça redevient lent. Règle ça définitivement », puis « Quand c'est fini transmets au chef et il faut que
ça soit appliqué direct ». Ce lot livre les réglages 3 et 5 de `docs/REGLES-CHEF.md`, plus un compteur qui sonne seul.

## Ce qui ralentissait (mesuré le 2026-12-15, avant le lot)

- Chaque poussée payait une CI complète : 16 machines, 33 à 34 minutes, même pour un texte (sauf `[skip ci]` écrit à la main).
- Rien ne démarrait avant la fin de « Quick checks » : 5 min 38 d'attente au début de chaque CI.
- 6 des 10 derniers paquets rouges au premier passage, dont 3 sur un contrôle que le pré-vol local ne jouait pas.
- Deux fausses alertes recalaient des séries : une CI légère prise pour la CI du paquet ; une fusion de textes faite
  à la main refusée par la garde de l'intégration.
- L'entrée d'un paquet tenait en six gestes du chef (vérifier la base, pré-vol, lancer, attendre, relancer, lire).

## Ce que le lot change

1. **La CI choisit seule son étendue** (`scripts/ci/etendue.py`, dit dans le résumé de chaque passage) :
   « léger » (textes seuls : contrôles rapides, 2 à 6 min, 2 machines), « aperçu » (code déjà vert : contrôles et APK
   d'aperçu), « tests » (à la demande : `-f 'inputs[etendue]=tests'`), « complet » (tout le reste et le moindre doute).
   `[ci complet]` dans le message du commit de tête force tout. Rouge 3838b3e83, vert c6dbd4511.
2. **Plus d'attente derrière « Quick checks »** : il ne calcule plus que l'étendue (35 s) ; les tests du banc tournent
   à côté des longs jobs (job « Bench tests and pre-flight », une seule liste : `scripts/ci/controles-rapides.sh`).
3. **Neuf lots de tests** au lieu de six ; « Sound benches » coupé en deux. Pointe : 20 jobs côte à côte.
4. **Trois fausses alertes fermées** : une CI légère ou « tests » n'est plus prise pour la CI d'un paquet
   (rouge 25e243b4b, vert c97c3d1f8) ; une fusion à la main qui ne change que des `.md` passe la garde de
   l'intégration (rouge bca26adb1, vert 20e5766b5) ; l'entrée d'un paquet par le chef passe la garde sans ligne de
   pardon (rouge 3b1f6ac21, vert 9913bf588) quand son message nomme le paquet et sa CI verte et que le code après la
   fusion est exactement celui de la tête du paquet. Cette troisième a été prise sur le fait : la CI 1156 de ce lot
   était rouge sur 37a6ff466, l'entrée du paquet t9-3d2, et toute CI de paquet l'aurait été après elle.
   Depuis la relecture : le message d'une entrée doit nommer le commit qu'elle fusionne, et un « texte » est un `.md`
   de la racine ou de `docs/`, jamais un `.md` livré dans l'appli (rouge f018049e3, vert 4f7b13440).
5. **Une seule commande pour l'entrée d'un paquet** : `scripts/bench/entree-paquet.sh <branche du paquet>`
   (rouge 01e344c7d, vert c16c74696). Elle refuse une base connue rouge, joue le pré-vol (les contrôles rapides de la
   CI d'abord, puis la garde transverse, `:project-model:test`, les classes de `garde-classes.txt`), lance la CI si
   aucune ne tourne déjà, attend, relance **une** fois les jobs rouges, rend « VERT » ou « ROUGE », puis lance
   « Nightly real use » sur l'intégration (une fois par jour au plus) et dit le résultat de la dernière nuit.
   Au vert, elle écrit la fusion à taper (rouge 9f510be68, vert 9c18a915e) : celle que la garde accepte.
   Une CI « tests » rouge sur la tête du paquet n'est plus prise pour sa CI (rouge 7fb274257, vert f4d2dea0a).
6. **Un compteur qui sonne seul** : `scripts/ci/sante-file.py` (rouge 130fd85c6, vert a8460ab9a). Une ligne à chaque
   verdict de paquet et un job « Queue health » chaque nuit, rouge quand la CI verte médiane dépasse 30 min, quand
   moins d'un paquet sur deux est vert du premier coup, ou quand plus de 3 CI complètes rejouent un code déjà vert
   en 7 jours. Sa lecture d'aujourd'hui, sur l'ancienne CI : « FILE LENTE : la CI complète verte prend 34 min ;
   6 des 10 derniers paquets rouges au premier passage ».

7. **La relance d'un test dans le job (Réglage 2, lot d'en dessous) est éteinte** (rouge 29b2c11f7, vert 721d51919).
   Elle n'avait jamais tourné dans une vraie CI complète ; la CI 1159 de ce lot l'a fait pour la première fois :
   0 test rouge sur 13 598, et pourtant le recomptage « chaque classe a tourné une fois » a refusé 152 classes.
   Cause mesurée : relance allumée, Gradle 9.8.1 et le plugin test-retry 1.6.6 écrivent un test sauté par une
   condition (`assume`) sans sa raison ; le recomptage ne le distingue plus d'un `@Ignore` neuf (4 983 d'un coup).
   Le lot retire `-Ptest.retry` de `ci.yml` et `scripts/ci/garde-workflow.py` (FR-6) refuse son retour. Rien n'est
   perdu pour la file : un job rouge est relancé une fois par `entree-paquet.sh`. Le plugin reste posé, sans effet.

## Relecture à l'aveugle (œil neuf, trois passes) : 0 bloquant, 0 grave

Première passe sur 37a6ff466..9c18a915e : 5 moyens, 4 mineurs. Seconde passe, par un autre œil neuf, sur les
réparations (3fcfdda23..5af2c854e) : chaque réparation tient, 4 mineurs de plus.

Réparés avant la livraison, chacun par un test rouge puis vert :
- une entrée de paquet dont le message nommait un autre commit que celui fusionné passait la garde (f018049e3, 4f7b13440) ;
- un `.md` hors de la racine et de `docs/` (un texte livré dans l'appli) comptait comme « texte » (mêmes commits) ;
- une CI « tests » rouge sur la tête d'un paquet était lue comme la CI du paquet (7fb274257, f4d2dea0a) ;
- l'étendue (rouge ada186ddb, vert 5af2c854e) : un script de test qu'un long job lance est lu comme tout autre script,
  sauf si les contrôles rapides le nomment aussi (les trois d'aujourd'hui y sont bien joués, vu dans le journal de la
  CI 1157) ; une CI verte de « pull request » ne prouve un commit que s'il contenait sa base ; le calcul a
  150 secondes, puis « complet » ; une étendue restée vide se lit « complet » (FR-1 de `scripts/ci/garde-workflow.py`) ;
- seconde passe (rouge 4099569c8, vert e81434011) : un nom de branche fini par une date (`eq/paquet-20261215`) cachait
  le sha écrit après lui, et la garde refusait alors la ligne même que donne `entree-paquet.sh` ; un script de test
  nommé par un script d'un long job (et plus seulement par le job) est lu lui aussi.

- troisième passe, courte, sur e81434011..721d51919 (fusion de l'intégration 7ee2220cb résolue à la main dans
  `scripts/bench/garde-integration.sh`, FR-6, drapeau retiré) : rien de perdu des deux côtés de la fusion, 4 mineurs.

Laissés, dits ici : la ligne de fusion garde `[skip ci]` (voulu : `docs/REGLES-CHEF.md`, « Paquet » ; le paquet vient
d'être vérifié en entier, et la CI suivante retrouve sa preuve sur la tête du paquet) ; un `.md` de `docs/` qu'un test
lit passe la garde de l'intégration à la main, mais `etendue.py` lui donne une CI complète ; `ci-attente.sh` peut
laisser une CI en file sans lecteur si on l'interrompt (rien n'est faussé, une place occupée) ; pour l'étendue,
« nommé par les contrôles rapides » n'est pas « joué » : un script nommé derrière une condition compte comme joué
partout (sans effet aujourd'hui : les trois scripts concernés sont joués en mode rapide) ; une CI « tests » dont
seuls les tests du banc sont rouges est écartée et le paquet paie une CI complète, rouge elle aussi (un passage de
plus, jamais un faux vert) ; FR-6 ne lit que `ci.yml` et que l'écriture `-Ptest.retry` (aucune autre écriture ni autre
workflow ne l'allume aujourd'hui) ; `app/build.gradle.kts` et `THIRD_PARTY.md` (fichiers du lot `reglage2-v2`, pas
de celui-ci) disent encore que la CI relance un test rouge : à corriger par ce lot-là.

## Preuve en vrai

- Contrôles locaux, tête 721d51919 : `scripts/ci/controles-rapides.sh` « tout est vert » (les 13 lignes, dont les
  tests du banc, la garde de l'intégration sur la vraie intégration 7ee2220cb et la garde du marbre) ; `test_etendue.py`
  53 verts, `test_entree_paquet.py` 25, `test_sante_file.py` 13, `test_portail3.py` 92, `test_socle.py` 31,
  `test_garde_integration.sh` 0 rouge sur 21 ; `shards.py policy` : 13 jobs, 9 lots, limite 50 min. La liste des
  fichiers « légers » du dépôt est la même avant et après les réparations de la relecture (758 fichiers).
  `scripts/bench/garde-transverse.sh` ne se joue pas sur cette machine (pas de SDK Android) : ses 14 classes et les
  deux tests de langues sont joués par la CI complète (lots de tests 1 à 9), et aucun fichier de l'appli ne change.
- CI 1156 (complète, à la main, tête f9e531913) : « Quick checks » vert en 35 s, tous les longs jobs partis dans la
  seconde qui suit (avant : ils attendaient les tests du banc). Rouge sur une seule étape, la garde de l'intégration
  (la troisième fausse alerte, point 4), réparée depuis ; passage remplacé par le suivant.
- CI 1157 (complète, à la main, tête 9c18a915e) : la garde de l'intégration verte en vrai (« Bench tests and
  pre-flight » vert en 6 min 16) ; « Quick checks » vert en 28 s ; passage remplacé par le suivant, lancé sur le code
  réparé après la relecture.
- CI 1158 (tête 5af2c854e) : remplacée, elle aussi, par la suivante (seconde passe de la relecture).
- CI 1159 (complète, à la main, tête e81434011) : les 21 jobs verts en 24 min 40 (avant : 33 à 34 min) ; « Quick
  checks » 24 s, tests du banc 5 min 36 à côté des longs jobs, le plus long lot de tests 22 min 33, le plus long job
  23 min 48 (« Engine tests (sanitizers) »). Rouge sur le seul recomptage final : la relance du lot d'en dessous
  (point 7). Reproduit hors de l'appli, dans un mini-projet Gradle 9.8.1 + JUnit 4 : sans plugin, plugin posé sans
  relance, ou `mergeReruns` seul : `<skipped message="…AssumptionViolatedException…">`, raison gardée ; relance
  allumée (avec ou sans `mergeReruns`) : `<skipped/>` nu. La relance elle-même marchait (un test instable repasse,
  `<flakyFailure>`, sortie 0) : c'est la raison des tests sautés qui se perd, rien d'autre.
- CI 1163 (complète, à la main, tête 721d51919, relance éteinte, intégration 7ee2220cb comprise) : **verte**, les 21 jobs,
  le recomptage et « Publish APK » : « Tests : 13598 au total (4983 passés), 1564 classes, 0 rouge(s), 9/9 lots », 0 test
  relancé. « Quick checks » 28 s ; plus long lot de tests 22 min 21 ; plus long job de son 20 min 06. Durée au
  mur : 47 min, parce que trois CI complètes se partageaient les 20 places de GitHub (1161 sur l'intégration, 1162
  sur `eq/paquet-20`) : les jobs de celle-ci sont partis entre 18 h 20 et 18 h 37 UTC au lieu de partir ensemble.
  Seule dans la file, la même CI tient en 24 min 40 (CI 1159). C'est le plafond des 20 places, dit plus bas.

## Mode d'emploi pour le chef, à appliquer tout de suite

1. Faire entrer `eq/tour-9-reglage2-v2` puis `eq/tour-9-file-rapide` (ou les deux dans le même paquet), avant les autres
   paquets en attente : tout ce qui entre ensuite profite de la CI courte.
2. Dès l'entrée : ne plus écrire `[skip ci]` sur les commits de textes (il reste permis, il ne sert plus) ; passer le
   plafond de 4 à 6 discussions (`docs/REGLES-CHEF.md`, « Plafond à la reprise ») ; écrire les règles ci-dessous.
3. Chaque discussion de paquet lance, en arrière-plan, `scripts/bench/entree-paquet.sh eq/paquet-…` sur la tête poussée
   du paquet, et ne fait rien d'autre : la fin de la commande est le réveil, sa dernière ligne est le verdict.
   Au vert, sa dernière ligne donne la fusion à taper, mot pour mot : `git merge --no-ff -m "Merge package <branche>
   <sha> (CI <n> green) into integration [skip ci]" <sha>`. Plus de ligne de pardon à écrire pour une entrée de paquet.
4. Avant une fusion vers `main`, une APK ou une BenStudio Test : CI complète à la main sur la tête de l'intégration
   (`gh api -X POST repos/<dépôt>/actions/workflows/ci.yml/dispatches -f ref=<intégration>`), ou `[ci complet]`.

## Règles proposées (le chef les écrit, datées ; une équipe ne touche ni à `CLAUDE.md` ni à `docs/REGLES-CHEF.md`)

- Réglage 2 : il reste « à livrer » pour sa relance dans le job (éteinte ici, point 7) ; sa garde du marbre entre
  avec `reglage2-v2`. Le texte de « Paquet » ne change donc pas : « une seule relance des jobs rouges », faite
  désormais par `entree-paquet.sh`. Pour la rallumer un jour, son lot doit d'abord prouver, sur un test sauté par
  `assume`, que le XML garde la raison (recette : la ligne « CI 1159 » ci-dessus), puis retirer FR-6 par un test.
- Réglage 3 : « en vigueur (lot file-rapide, <sha du lot>) ». Texte : « Entrée d'un paquet (2026-12-15) : une seule
  commande, `scripts/bench/entree-paquet.sh <branche du paquet>`, lancée en arrière-plan par la discussion du paquet
  sur sa tête poussée. Elle refuse une base rouge, joue le pré-vol, lance la CI, attend, relance une fois les jobs
  rouges et rend le verdict ; personne n'attend ni ne relance à la main. « verte à la relance » = une ligne dans
  `docs/audits/ultra/INSTABLES.md`. « nuit ROUGE » s'écrit dans « Ce qui n'est pas vert ». »
- Réglage 5 : « en vigueur (lot file-rapide, <sha du lot>) ». Texte : « Étendue de la CI (2026-12-15) : la CI choisit
  seule ce qu'elle joue (`scripts/ci/etendue.py`) : textes seuls = contrôles rapides ; code déjà vert = contrôles et
  aperçu ; tout le reste et le moindre doute = complet. `[skip ci]` n'est plus nécessaire sur un commit de textes.
  `[ci complet]` dans le message de tête force tout. Un nouveau contrôle rapide = une ligne de
  `scripts/ci/controles-rapides.sh`, jamais une étape du workflow. »
- Santé de la file : « (2026-12-15) `scripts/ci/sante-file.py` mesure la file à chaque paquet et chaque nuit. Une ligne
  « FILE LENTE » s'écrit dans « Ce qui n'est pas vert » du point suivant et ouvre un lot banc avant tout autre lot :
  la file ne ralentit plus en silence. Un seuil ne se relève pas sans une ligne datée de `docs/DECISIONS.md`. »
- Garde de l'intégration : « (2026-12-15) une fusion à la main qui ne change que des `.md` passe la garde ; l'entrée
  d'un paquet passe aussi, sans ligne de pardon, quand son message est celui que donne `entree-paquet.sh`
  (« Merge package <branche> <sha> (CI <n> green) into integration ») et que le paquet contenait la tête de
  l'intégration (seuls des textes peuvent différer) ; toute autre fusion passe par le portail. »
- À trancher par le chef et Benjamin, parce que cela change une règle écrite : `entree-paquet.sh --ensemble` lance la
  CI **pendant** le pré-vol (un pré-vol rouge annule la CI lancée). Gain : la durée du pré-vol, à chaque paquet.
  L'ancien texte à citer dans `docs/DECISIONS.md` : « pré-vol rouge ou base connue rouge = pas de CI ». Le dépôt est
  public : une CI annulée ne coûte que des places, pas d'argent. Avis du lot : oui, la base rouge restant un refus.
- À l'essai, si le chef le met dans une fiche : une équipe qui touche le code lance, avant « fini », la CI « tests »
  de sa branche (`-f ref=eq/<lot> -f 'inputs[etendue]=tests'`) sans l'attendre ; le portail lit son résultat.

## Recommandations hors du lot (au chef)

- `scripts/ci/test-durations.tsv` date : le rafraîchir depuis un artefact (le proxy de cette machine le refuse) rend
  les neuf lots égaux. `TutoJourneyTest` pèse 10 minutes à lui seul : c'est le plancher du plus long lot ; le couper
  en deux classes ferait passer la CI verte sous 20 minutes.
- Train de paquets : monter le paquet N+1 sur la tête du paquet N pendant que la CI de N tourne (déjà commencé :
  « portails empilés »), et un essai à blanc groupé des lots en attente pour trouver les conflits avant le portail.
- Seule chose pour Benjamin, facultative : un compte GitHub Pro (environ 4 dollars par mois) double les places
  (40 jobs côte à côte au lieu de 20), donc deux paquets vérifiés en même temps sans s'attendre.

Ce qui n'est pas vert : `eq/tour-9-reglage2-v2` doit entrer avant ou avec ce lot (la branche est posée dessus) ; seul,
sans ce lot, il rougirait toute CI complète (point 7) : ne pas le faire entrer seul. La relance d'un test dans le job
(Réglage 2) est éteinte et retourne à son lot ; la relance des jobs rouges à l'entrée d'un paquet la remplace. Le job
« Queue health » de la nuit sera rouge, à juste titre, tant que l'historique garde l'ancienne CI de 34 minutes et les
6 paquets sur 10 rouges au premier passage : il verdit seul après environ quatre CI vertes plus rapides et quelques
paquets verts du premier coup. Un commit du chef qui touche un fichier qui n'est pas un `.md` (un `.tsv` de suivi par
exemple) déclenche encore une CI complète : c'est voulu, la liste des fichiers « légers » s'allonge pièce par pièce,
avec un test. `scripts/ci/test-durations.tsv` n'est pas rafraîchi et `TutoJourneyTest` n'est pas coupé (plancher du
plus long lot). `--ensemble` est livré éteint, en attente d'une décision. Les règles proposées ne sont pas écrites :
c'est au chef. La limite de 20 places de GitHub reste le plafond quand plusieurs paquets passent en même temps.

tests: aucun : lot de la CI et du banc (workflows, scripts), aucun fichier de l'appli ; joué par scripts/ci/test_etendue.py, scripts/ci/test_sante_file.py, scripts/bench/test_entree_paquet.py, scripts/bench/test_portail3.py, scripts/bench/test_garde_integration.sh, scripts/bench/test_socle.py, scripts/ci/test_shards_policy.py et une CI complète en vrai sur la branche
fichiers: .github/workflows/ci.yml .github/workflows/nightly.yml scripts/bench/ci-attente.sh scripts/bench/entree-paquet.sh scripts/bench/garde-integration.sh scripts/bench/paquet-verifie.sh scripts/bench/test_entree_paquet.py scripts/bench/test_garde_integration.sh scripts/bench/test_portail3.py scripts/bench/test_selftest_couvre.sh scripts/bench/test_socle.py scripts/ci/controles-rapides.sh scripts/ci/etendue.py scripts/ci/garde-workflow.py scripts/ci/sante-file.py scripts/ci/shards.py scripts/ci/test_etendue.py scripts/ci/test_sante_file.py scripts/ci/test_shards_policy.py
fichiers: THIRD_PARTY.md app/build.gradle.kts build.gradle.kts gradle/libs.versions.toml scripts/ci/garde-marbre.py scripts/ci/test_garde_marbre.py

La seconde ligne « fichiers: » est celle du lot `reglage2-v2`, sur lequel cette branche est posée : ces fichiers ne
sont pas changés ici, ils sortent du diff dès que ce lot-là est entré.

## Chemins

- chemin: toute poussée et tout paquet (CI et banc, aucun écran de l'appli) | test: RecetteRepriseTest#oneControlPerEnteredCorrectionAndTheTwelveWaiting

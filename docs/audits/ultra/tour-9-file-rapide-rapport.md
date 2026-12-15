# Tour 9, lot FILE-RAPIDE : rapport

Branche `eq/tour-9-file-rapide` (copie de `claude/friendly-hopper-0xb7i6`), posée sur `eq/tour-9-reglage2-v2` : elle
entre **après** lui (ou avec lui, dans le même paquet). Demande de Benjamin (2026-12-15) : « Je fais cet audit toutes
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
5. **Une seule commande pour l'entrée d'un paquet** : `scripts/bench/entree-paquet.sh <branche du paquet>`
   (rouge 01e344c7d, vert c16c74696). Elle refuse une base connue rouge, joue le pré-vol (les contrôles rapides de la
   CI d'abord, puis la garde transverse, `:project-model:test`, les classes de `garde-classes.txt`), lance la CI si
   aucune ne tourne déjà, attend, relance **une** fois les jobs rouges, rend « VERT » ou « ROUGE », puis lance
   « Nightly real use » sur l'intégration (une fois par jour au plus) et dit le résultat de la dernière nuit.
   Au vert, elle écrit la fusion à taper (rouge 9f510be68, vert 9c18a915e) : celle que la garde accepte.
6. **Un compteur qui sonne seul** : `scripts/ci/sante-file.py` (rouge 130fd85c6, vert a8460ab9a). Une ligne à chaque
   verdict de paquet et un job « Queue health » chaque nuit, rouge quand la CI verte médiane dépasse 30 min, quand
   moins d'un paquet sur deux est vert du premier coup, ou quand plus de 3 CI complètes rejouent un code déjà vert
   en 7 jours. Sa lecture d'aujourd'hui, sur l'ancienne CI : « FILE LENTE : la CI complète verte prend 34 min ;
   6 des 10 derniers paquets rouges au premier passage ».

## Preuve en vrai

- Contrôles locaux, tête 9c18a915e : `scripts/ci/controles-rapides.sh` « tout est vert » (les 13 lignes, dont les
  tests du banc, la garde de l'intégration sur la vraie intégration 37a6ff466 et la garde du marbre) ; `test_etendue.py`
  44 verts, `test_entree_paquet.py` 23, `test_sante_file.py` 13, `test_portail3.py` 92, `test_socle.py` 31,
  `test_garde_integration.sh` 0 rouge sur 15 ; `shards.py policy` : 13 jobs, 9 lots, limite 50 min.
- CI 1156 (complète, à la main, tête f9e531913) : « Quick checks » vert en 35 s, tous les longs jobs partis dans la
  seconde qui suit (avant : ils attendaient les tests du banc). Rouge sur une seule étape, la garde de l'intégration
  (la troisième fausse alerte, point 4), réparée depuis ; passage remplacé par le suivant.
- CI 1157 (complète, à la main, tête 9c18a915e) : CI_1157_A_ECRIRE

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

Ce qui n'est pas vert : `eq/tour-9-reglage2-v2` doit entrer avant ou avec ce lot (la branche est posée dessus). Le job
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

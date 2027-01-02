# REP-BANC-RELANCE : relecture neuve

Première relecture : `eq/rep-banc-relance`, tête 6a0988426 (sections ci-dessous, gardées telles quelles, avec l'état de chaque trouvaille). Seconde relecture, après corrections : tête 23bb2de80. Troisième relecture : tête 7c85bc7dc (dernière section, qui donne l'état final). Question posée : comment un vrai rouge pourrait-il passer pour instable, ou un test sauté passer sans être vu ?

## Lu et joué
- Lus : la fiche, tout le diff, `scripts/ci/shards.py` (contrôle et durées), `scripts/bench/ci-rouge.sh`, la relance de `scripts/bench/entree-paquet.sh`, le rapport du lot, une partie du code compilé du relanceur (test-retry 1.6.6).
- Joués, tous verts : `test_garde_workflow.py` (14 tests), `test_tests_relances.py` (15 tests), `garde-workflow.py`, `shards.py policy`, `shards.py selftest`.
- Joués en plus : 4 faux dossiers à deux tentatives, passés dans `reprise` puis `shards.py check` ; 12 copies abîmées du workflow ou du fichier Gradle, données à la garde, avec deux témoins qu'elle refuse bien.
- Pas joué : Gradle (machine partagée) et une vraie CI. Ce qui en dépend repose sur les preuves de l'auteur.

## Trouvailles

### 1. GRAVE : rouge à la tentative 1, sauté ou absent à la tentative 2, la CI passe au vert sans un mot
**État à 23bb2de80 : les deux cas décrits ici sont fermés (rejoués : `reprise` sort 1 et nomme le test) ; une variante restait ouverte, la trouvaille 7, fermée depuis.**
`scripts/ci/tests-relances.py:92-126` (`cmd_reprise`). **Confirmé** sur faux dossiers.
- Scénario : un test tombe deux fois à la tentative 1, son lot est rouge. On relance les jobs rouges. À la tentative 2, il se saute par `assume`, dans une classe déjà dans `KNOWN_SKIPS`. Résultat : `liste` sort 0, `reprise` sort 0 avec une liste vide, `check` sort 0. Le rouge a disparu sans trace.
- Même silence si le test manque dans le XML de la tentative 2 alors que sa classe a bien rendu un résultat : `check` compte les classes, pas les tests.
- Dans un même job, « rouge puis sauté » est refusé ; entre deux tentatives, non. Le test `test_a_test_red_then_absent_from_the_rerun_is_not_called_flaky` vérifie seulement que la liste est vide : il fige ce silence.
- Fréquence : rare aujourd'hui. J'ai cherché les `assume` du dépôt : presque tous dépendent d'un réglage fixe en CI. Mais 64 classes de `KNOWN_SKIPS` sur 158 ont plusieurs tests, et un `assume` qui dépend de la machine existe (`ExportPairsTest`, présence de ffmpeg).
- Réparation : dans `reprise`, tout test rouge à une tentative plus ancienne et ni vert ni rouge dans la dernière est nommé en erreur, et la commande sort 1.

### 2. MOYEN : la garde FR-6 / FR-7 se laisse tromper
**État à 23bb2de80 : fermée. Onze des 12 copies sont refusées ; la douzième, `-P test.retry` en deux mots, est maintenant vue et contrôlée comme l'autre écriture, donc acceptée à raison. Restes mineurs : trouvaille 8.**
`scripts/ci/garde-workflow.py:93-131`. **Confirmé** : la garde accepte chacune de ces copies. Le fichier d'aujourd'hui est juste ; c'est une modification future qui passerait.
- `maxRetries.set(3) // maxRetries.set(1)`, ou un second `maxRetries.set(3)` sous le premier : seuls les commentaires en début de ligne sont retirés.
- `if (false) failOnSkippedAfterRetry.set(true)` : code mort accepté.
- La liste suivie de `; true` ou de `| cat` : seul `||` est cherché.
- `continue-on-error: true` sur le job `tests` ou sur son étape Gradle. C'est le plus dangereux : selon la règle de GitHub (non rejouée), le résultat lu par « Every shard green » deviendrait « success ».
- « Every shard green » mise en commentaire de shell, suivie de `|| true`, ou avec `continue-on-error`.
- `shards.py check … || true`.
- `-P test.retry` en deux mots : la garde ne voit plus la relance et ne contrôle plus rien.
- Réparation : refuser `continue-on-error` dans `tests` et `build`, comparer les commandes entières plutôt qu'un morceau de texte, exiger une seule occurrence de chaque réglage Gradle.

### 3. MINEUR : les durées des classes relancées comptent double
**État à 23bb2de80 : ouverte, hors de ce lot (fichier interdit), écrite dans le rapport de l'auteur.**
`scripts/ci/shards.py:359-371` (`run_totals`, fichier interdit à ce lot). **Confirmé** : une classe de 10 s jouée à deux tentatives ressort à 20 s, car les deux artefacts existent maintenant côte à côte. Le partage en lots serait faussé, jamais le verdict. À confier à un autre lot.

### 4. MINEUR : `ci-rouge.sh` montre les rouges d'une tentative passée
**État à 23bb2de80 : ouverte, hors de ce lot, écrite dans le rapport de l'auteur.**
`scripts/bench/ci-rouge.sh:28`. Par lecture seulement. Sur une CI devenue verte à la tentative 2, le nom nu `unit-test-reports` garde les rouges de la tentative 1. Trompeur à la lecture, sans effet sur la CI.

### 5. MINEUR : un instable rattrapé dans le job ne se voit pas à l'entrée du paquet
**État à 23bb2de80 : ouverte, à régler par la règle d'usage.**
`scripts/bench/entree-paquet.sh` (fichier interdit à ce lot). Par lecture. Il n'annonce un instable que s'il a relancé la CI. Quand la relance du job suffit, la liste n'est que dans le résumé, un avertissement et l'artefact `tests-relances` : la règle d'usage doit dire qui la lit.

### 6. MINEUR : le rapport du lot est incomplet
**État à 23bb2de80 : fermée, la section est remplie.**
`docs/audits/ultra/rep-banc-relance-rapport.md` : « Contrôles de fin » est vide à la tête relue.

## Les six phrases
1. Raison gardée : tenue, d'après les XML de l'auteur sur l'appli, que j'ai regardés.
2. Instable vert, une seule relance : tenue pour un test ordinaire (XML de l'auteur). Une mise en place de classe qui tombe puis passe : non vérifié par moi.
3. Rouge deux fois = rouge : tenue dans un job (journal de l'auteur : BUILD FAILED) et dans `check` (joué). La trouvaille 1 est le trou entre deux tentatives.
4. Liste publiée, rien de poussé : tenue à la lecture ; la liste se tait dans le cas de la trouvaille 1.
5. Contrôle des classes et `policy` : `policy` et `selftest` verts ; le contrôle réel attend la CI du paquet.
6. Noms par tentative : tenue à la lecture et sur faux dossiers. « La reprise lit ceux de sa tentative » veut dire ici la dernière tentative de chaque lot, ce qui est le bon choix : GitHub ne rejoue que les rouges.

## Ce qui est sain
- Lot mort avant son envoi à la tentative 2 : l'ancien artefact est lu, mais « Every shard green » reste rouge.
- Lot sans artefact à aucune tentative, listes de classes différentes entre lots, classe attendue sans résultat : `check` rougit (lu dans le code).
- Test encore rouge à la tentative 2 : `check` rougit (joué). Rouge puis vert : nommé dans la liste (joué).
- Tentative annulée : le job `build` ne tourne pas, aucun vert.
- Plus de 10 rouges : aucune relance.
- Machine Java tombée : BUILD FAILED dans le journal de l'auteur.
- `packs.yml` a ses propres noms d'artefacts ; hors `ci-rouge.sh`, couvert par le nom nu, aucun script ne télécharge un ancien nom.
- Fichiers : seuls les six permis et le rapport ont changé.

## Non vérifié
- Le cache de compilation de Gradle : un lot vert avec un instable pourrait être repris tel quel du cache.
- La dernière version du relanceur : `THIRD_PARTY.md` a bien sa ligne (1.6.6), je n'ai pas cherché s'il en existe une plus récente.

## Seconde relecture : tête 23bb2de80
Joués : mes 4 faux dossiers et mes 12 copies abîmées, 6 dossiers et 12 copies de plus, les deux fichiers de tests (18 et 17 verts), `garde-workflow.py`, `shards.py policy` et `selftest` (verts). Toujours sans Gradle ni vraie CI.

### 7. GRAVE : « rouge puis sauté » dans le job, puis sauté ou absent à la tentative 2 : la CI passe encore au vert
**État à 7c85bc7dc : fermée (rejouée, voir la troisième relecture).**
`scripts/ci/tests-relances.py:55-56` (`is_red`), utilisé par `cmd_reprise`. **Confirmé** sur faux dossiers.
- Scénario : à la tentative 1, un test tombe, puis se saute à sa relance dans le job. Son XML porte `flakyFailure` et `skipped`, sans `failure` : c'est la forme que `liste` refuse, donc le lot est rouge. On relance les jobs rouges. À la tentative 2, le test se saute tout de suite, ou manque. `liste` sort 0, `reprise` sort 0 avec une liste vide, `check` sort 0.
- Cause : `reprise` ne tient pour rouges, dans une vieille tentative, que `failure` et `error`. Ce rouge-là n'est donc jamais cherché.
- C'est le cas le plus probable des deux : un `assume` qui change d'avis pendant la tentative 1 a des chances de sauter encore à la tentative 2. La rareté dite en 1 vaut toujours.
- Même cause, sans gravité : si le test est vert à la tentative 2, il n'est pas nommé dans la liste.
- Réparation : dans `reprise`, tenir aussi pour rouge un cas ancien qui a `flakyFailure` ou `flakyError` avec `skipped`, et lire alors son message là. Test : cette forme à la tentative 1, puis sauté, absent et vert.

### 8. MINEUR : quelques copies abîmées passent encore la garde
**État à 7c85bc7dc : fermée ; deux copies restent acceptées exprès, et c'est acceptable (voir la troisième relecture).**
`scripts/ci/garde-workflow.py:93-144`. **Confirmé** par la garde seule ; le code d'aujourd'hui est juste.
- `if: false` ou `if: failure()` sur l'étape « Every class ran once » : la garde ne lit pas le `if` de cette étape. Le contrôle des classes et des sauts disparaîtrait ; un lot rouge resterait rouge par « Every shard green ». C'est la seule qui mérite une ligne : exiger `if: always()`.
- `|| true` ou `; true` après la commande Gradle : à la lecture, `check` et `liste` rattrapent les rouges.
- `maxRetries = 3` ajouté sous `maxRetries.set(1)` : l'autre écriture du même réglage n'est pas cherchée.
- `if (false) {` sur une ligne, le réglage seul sur la suivante ; un `shell:` qui avale le code de sortie.

### Ce que j'ai cherché dans les corrections et trouvé sain
- `replays()` : une classe rouge à sa mise en place ou à son nettoyage, puis jouée au vert, est nommée dans la liste (joué) ; si tout se saute ensuite, rouge (test de l'auteur, vert). Si un test passe et qu'un autre se saute, elle compte comme verte (joué) : acceptable, un test de la classe a bien tourné.
- Lignes « Gradle Test Run » : à la lecture, une classe sans résultat est refusée par `check`. Dans le XML du projet jouet, une machine Java tombée laisse un simple `skipped`, donc elle n'entre pas dans la liste des instables ; le lot, lui, était rouge.
- Étape « Last attempt of each shard » séparée : les dossiers sont déplacés même quand elle rougit, donc `check` nomme le reste (joué). Si elle casse avant, `check` ne trouve pas ses lots et rougit.
- `if: always()` sur le contrôle : l'échec de l'étape d'avant garde le job rouge ; il ne le cache pas.
- Faux rouges : un test paramétré dont le nom changerait d'une tentative à l'autre rougirait à tort (joué). Je n'ai pas cherché s'il en existe un ; sur un même commit, c'est peu probable.
- À savoir pour l'usage : après « rouge puis sauté », relancer encore les jobs rouges ne sert à rien, car le lot sauté est vert et n'est plus rejoué. Il faut corriger, ou rejouer tous les jobs.

### Décompte à 23bb2de80
Grave : 7. Mineurs : 3, 4, 5, 8. Aucun moyen.

## Troisième relecture : tête 7c85bc7dc
Joués : tous mes dossiers et toutes mes copies des deux premières relectures, 8 dossiers de plus (dont trois tentatives de suite), les deux fichiers de tests (18 et 18 verts), `garde-workflow.py`, `shards.py policy` et `selftest` (verts). Toujours sans Gradle ni vraie CI.

- **Trouvaille 7 : fermée.** « Rouge puis sauté » dans le job, puis sauté : `reprise` sort 1 et nomme le test. Puis absent : pareil. Puis vert : sort 0, et le test est nommé dans la liste avec son premier message. Sur trois tentatives : rouge si la dernière se saute, vert et nommé si la dernière passe.
- **Trouvaille 8 : fermée.** Sont refusés : `if: false` et `if: failure()` sur le contrôle, `if: false` sur la reprise, `|| true` et `; true` après Gradle, `maxRetries = 3` ajouté dessous.
- **Laissées exprès : acceptable.** `if (false) {` sur sa propre ligne et un `shell:` qui avale le code de sortie demandent une modification volontaire et visible à la relecture. La garde lit du texte ; la rendre complète demanderait de comprendre le Kotlin et le shell. Un test rouge deux fois resterait vu par l'autre barrière (« Every shard green » ou `check`).
- Deux autres copies restent acceptées sans danger, à la lecture : le contrôle sans aucun `if` (il ne se saute que si l'étape d'avant a déjà rougi), et `if: false` sur l'étape Gradle (aucun résultat, donc `check` rougit).
- **Faux rouges** : aucun trouvé avec ces corrections. Un saut ordinaire aux deux tentatives ne rougit pas (joué). Le vrai workflow passe la garde.
- Lot « rouge puis sauté » dont la tentative 2 meurt avant son envoi : `reprise` et `check` sont verts (joué), seul « Every shard green » garde le rouge. C'est le rôle de cette étape, et la garde la protège.

### 9. MINEUR, OUVERTE : un instable rattrapé à la tentative 1, puis sauté à la tentative 2, sort de la liste
`scripts/ci/tests-relances.py:127-133`. **Confirmé** sur faux dossier : le test est tombé puis a passé dans le job de la tentative 1 ; le lot est rejoué pour un autre rouge, et ce test s'y saute. Rien ne rougit, à raison, mais la liste finale ne le nomme plus. Il reste dans l'artefact et l'avertissement de la tentative 1. Aucun vrai rouge n'est caché.

### Ce qui reste à constater par une vraie CI
- La relance à deux tentatives et le téléchargement des artefacts par numéro.
- La forme exacte du XML d'un « rouge puis sauté » : je l'ai déduite du code de Gradle et du test de l'auteur, sans voir de vrai fichier.

### Décompte final
- Fermées : 1, 2, 6, 7, 8.
- Ouvertes, toutes mineures : 3 et 4 (hors de ce lot), 5 (règle d'usage), 9.

relu : 7c85bc7dc

Verdict : 0 bloquant, 0 grave

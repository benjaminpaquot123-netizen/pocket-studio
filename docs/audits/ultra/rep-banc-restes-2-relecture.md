# REP-BANC-RESTES-2 : relecture

relu : d02d59bf6c6690fb0dac1ed1f93c5f2b5632a9b0

Relecture neuve, dans un clone à part, sur de petits dépôts jouets. Rien modifié dans l'atelier de l'équipe.

## Ce qui a été joué

| Contrôle (tête relue) | Résultat |
|---|---|
| `test_selftest_couvre.sh` | vert, 30 |
| `test_controles_rapides.sh` | vert, 7 |
| `test_gradle_file.sh` | vert, 4 |
| `test_garde_transverse.sh`, `test_garde_integration.sh`, `test_pret.sh` | verts, 15, 21, 13 |
| `test_lots_ouverts.sh`, `test_fusion_touche_lot.sh` | verts, 57, 6 |
| `test_verifie_fiches.py` | vert, 10 |
| `test_pre_vol.sh` | jamais fini d'un seul trait (coupé par ma limite de 530 s, machine partagée) : aucun rouge avant la coupure (124 verts) ; la fin rejouée à part en sautant les 105 premiers cas : « tout est vert » |
| `test_porte_large.py` | coupé à 530 s après 72 réussites sur 73, aucun échec ; les classes 5, 6 et 7 rejouées à part : vertes, 5 |

Rouges rejoués sur les commits « rouge » : TUYAU (a6229e85) 14 rouges ; FAUX-FIGE (acd2af84) 2 ; FETCH-TETE (08f560c0) 4.

## Phrase par phrase

- TUYAU-SUITE : tient.
- APRES-DOCS : la première moitié tient (essayée aussi avec un vrai changement et avec une modification faite après la
  fusion de l'intégration : refusés tous les deux). La seconde, « un vrai changement de code après la relecture reste
  refusé », ne tient pas dans deux cas : constats 1 et 2.
- FAUX-FIGE : tient. Un démon Gradle ou Kotlin qui calcule à côté n'est pas compté, donc il ne cache pas un test figé.
- TESTS-MODELE : tient sur neuf formes de filtre (joker, nom seul, nom complet, méthode) ; un trou étroit, constat 5.
- FETCH-TETE : tient (lecture et test du lot).
- PORTE-COUPEE : tient pour un signal, Ctrl-C, un terminal fermé et une porte tuée ; un cas demande encore la main, constat 3.
- FICHES-TROU : tient. Audio copié : refusé ; audio seulement déplacé : admis, comme avant.
- VOIX-REMIX : par lecture seulement, l'exigence n'a pas baissé (la progression doit toujours être vue).

## Constats

### 1. Moyen : un correctif relu puis défait après la relecture passe pour « rien n'a changé depuis »
`scripts/bench/pre-vol.sh`, `came_by_merge`, ligne `git diff --quiet "$3" "$4"` (fichier égal à la base = « apporté par la fusion »).
- Scénario : le lot corrige `code.txt`, la relecture lit ce commit, puis l'équipe remet l'ancien texte et le commite.
  L'intégration a changé ce fichier entre-temps ; l'équipe ne l'a pas fusionnée.
- Essai : nouveau pré-vol, sortie 0, « relecture commitée, rien n'a changé depuis ». Pré-vol d'avant le lot (5b0c6479),
  même branche : sortie 1, « changé après la relecture : code.txt ».
- Limites : si l'intégration n'a pas touché le fichier, l'ancien pré-vol l'admettait déjà (essayé). Le portail
  l'admet aussi : son contrôle de relecture laisse passer cette branche. Le lot élargit donc un trou existant, mais
  plus rien ne l'arrête à ce stade ; restent les tests après la fusion.
- Le rapport écrit « un changement de l'équipe après la relecture reste refusé, même sur un fichier que l'intégration a
  aussi changé » : faux dans ce cas.
- Piste : n'accepter « égal à la base » que si l'équipe n'avait pas touché ce fichier avant la relecture.

### 2. Moyen : un changement de droits après la relecture n'est plus vu
`scripts/bench/pre-vol.sh`, `came_by_merge` : seul le contenu est comparé (`cmp`), jamais le mode du fichier.
- Scénario : le lot modifie `outil.sh`, il est relu, puis l'équipe commite un `chmod +x` (ou l'inverse, qui casse un
  script appelé par son chemin).
- Essai : nouveau pré-vol, sortie 0 ; ancien, sortie 1 (« changé après la relecture : outil.sh »), que l'intégration ait
  bougé ou non. Le contrôle de relecture du portail l'admet déjà.
- Piste : comparer aussi le mode (`git ls-tree`) à celui de la version relue et à celui de la base.

### 3. Mineur : machine arrêtée pendant un git du portail, l'atelier demande encore la main
`scripts/bench/entree-paquet.sh`, `back_to` et `repair_workshop`.
- Scénario : l'arrêt laisse `.git/index.lock`. Chaque lancement répond « REFUSÉ : … à régler à la main », sans nommer
  ce fichier.
- Essai : verrou posé à la main après une porte tuée : deux lancements refusés ; verrou retiré : reprise seule, verte.
  Rien n'est perdu. Fenêtre courte (arrêt de la machine, pas de la porte seule), mais la phrase dit « sans remise en état
  à la main ». Au moins donner la raison de git dans le message.

### 4. Mineur : une modification faite dans l'atelier pendant les traces est effacée sans copie ni mot
`scripts/bench/entree-paquet.sh`, `undo_traces` puis `back_to` (seul `repair_workshop` copie d'abord).
- Essai : une ligne ajoutée à `docs/DECISIONS.md` pendant les traces, puis arrêt par SIGTERM : la ligne a disparu, aucune copie.
- Ne vise que les fichiers que le portail écrit lui-même, pendant les traces ; l'atelier est vérifié propre juste avant.
  Sur des traces rouges, l'essai perd la ligne avant comme après le lot. Le commentaire « nothing is lost then » ne vaut
  que pour l'échec de `back_to`.

### 5. Mineur : le filtre `*.Classe.*` d'un autre module n'est pas refusé
`scripts/bench/rapport-zone.py`, `other_modules`.
- Essai : `*.AcidAssist1NoteNameTest.*` (module `project-model`) : rien n'est dit ; les autres formes du même nom sont refusées.

### 6. Mineur : paquet supprimé d'origin juste après l'envoi de traces coupées
`scripts/bench/entree-paquet.sh`, `pushed`.
- Essai : porte tuée juste après son envoi, branche du paquet effacée d'origin : le morceau suivant est refusé (« origin ne
  donne pas eq/paquet-jouet ») et la marque reste. Un autre paquet lancé dans ce même atelier passe par la même
  réparation, donc serait refusé aussi (déduit du code, non joué).

### 7. Mineur : le rapport cite une ligne qui n'existe pas
`fusion-equipes.sh` 214 n'est pas un `| head`, ni avant le lot ni après (c'est un commentaire). Les lignes 26, 95, 120,
316, 331 et `lots-ouverts.sh` 100 sont justes. Les 37 fautes de `verifie-fiches.py` et la liste `pardons` intacte sont exactes.

## Ce qui n'est pas vérifié

- `HumanRemixJourneyTest` et tout ce qui demande Gradle : non joués.
- `test_entree_paquet.py`, `selftest.sh`, `host-tests.sh` et `controles-rapides.sh` en entier : non joués.
- Les rouges d'APRES-DOCS, TESTS-MODELE, PORTE-COUPEE, FICHES-TROU et VOIX-REMIX : non rejoués à leurs commits.
- `check-jni.sh` : lu seulement. Les cas dits « sans test » (7.2, 7.5, `PS_SILENT_MAX_MIN` transmis) : non essayés.
- FAUX-FIGE sur un vrai test Java : un test bloqué dont l'attente consomme plus d'un vingtième de cœur ne s'arrêterait
  qu'à 120 min de silence, comme le rapport le dit pour une boucle.

## Seconde lecture : le delta 33422e26..85ca1c6d

La partie au-dessus décrit la première tête (33422e26). Ce qui suit fait foi pour 85ca1c6d.
Joué sur 85ca1c6d, en dépôts jouets : les sept cas de la première lecture, six nouveaux cas, les deux façons (intégration
immobile, intégration avancée), et neuf filtres de tests. `test_pre_vol.sh` et `test_porte_large.py` n'ont pas été rejoués ici.

Fermés : 1 pour un fichier que seul le lot a changé (correctif défait ou fichier retiré : refusé ; voir 8 pour le reste),
2 (mode changé après la relecture : refusé), 5 (`*.Classe.*` : vu dans l'autre module), 7 (ligne 214 retirée).
Restants, écrits « laissés » dans le rapport : 3, 4, 6 (mineurs).

8. MOYEN, `scripts/bench/pre-vol.sh`, `came_by_merge`, condition `|| [ "$now" != "$was" ]` : quand le lot ET l'intégration ont
   changé le même fichier, un correctif relu puis jeté passe encore (« rien n'a changé depuis »). Deux chemins joués : conflit
   résolu en prenant tout le côté intégration ; fusion propre, puis ligne du correctif remise à l'ancien texte.
   L'ancien script l'admettait tant que l'intégration ne bougeait plus, mais le refusait dès qu'elle avançait ; le nouveau
   l'admet dans les deux cas. Le portail ne le voit pas non plus (il va jusqu'à ses tests).
   Correction essayée dans le clone : ne garder que `[ "$read" = "$was" ]` ; la preuve par fusion, plus bas, décide du reste.
   Les deux cas sont alors refusés, et tous les cas légitimes joués passent encore.

Aucun refus à tort trouvé : fichier texte fusionné, json, corrections.tsv résolu en réunion de lignes, png et fichier supprimé
apportés par l'intégration, mode changé par l'intégration, ancêtres croisés, intégration avancée après la fusion. Un conflit
de texte résolu à la main en gardant les deux côtés est refusé : comme avant et comme au portail, c'est voulu.
Sous PS_JUGE_BOOST=1, un png défait passe : même tolérance que le portail, voulue.

## Troisième lecture : le delta 85ca1c6d..f62c7cea

Cette partie fait foi pour f62c7cea. Delta lu en entier ; `toy3.sh` et `toy4.sh` rejoués sur cette tête ;
`test_pre_vol.sh` et `test_porte_large.py` n'ont pas été rejoués ici.

Fermé : 8, et avec lui le reste de 1. Un correctif relu puis perdu dans un fichier que les deux côtés ont changé est refusé,
que l'intégration ait avancé ou non. Deux cas de `test_pre_vol.sh` le gardent (conflit pris côté intégration, retrait après
fusion propre). Les cas légitimes joués passent encore : fusion propre, json, corrections.tsv, png, suppression, mode, ancêtres croisés.
Restants, écrits « laissés » dans le rapport : 3, 4, 6 (mineurs). Aucun constat neuf.

## Quatrième lecture : la fusion de `eq/paquet-49` (f62c7cea..d02d59bf)

Depuis f62c7cea : la relecture elle-même, la fusion e746b6053e et trois lignes de rapport. Aucun code neuf du lot.
- Conflit `test_garde_transverse.sh` : la version gardée est celle du paquet, à la même réparation près (lecture des deux
  fonctions du pré-vol) et avec trois tuyaux lus jusqu'au bout. Aucun contrôle ni aucune classe perdus.
- Côté scripts, la fusion n'apporte au lot que `garde-classes.txt` et `shards.py` (identiques au paquet) et les huit pardons du
  paquet 47 dans `garde-integration.sh` (tous là ; seuls les tuyaux du lot diffèrent du paquet).
- Lignes « chemin: » : les huit tests existent. « fichiers: » couvre tous les fichiers propres au lot. Les autres fichiers qui
  diffèrent du paquet viennent de `eq/rep-banc-restes`, absent du paquet : il doit entrer avant, comme `PAQUET-49.md` le prévoit.
- Joués verts sur cette tête : `test_garde_transverse.sh` (15), `test_garde_integration.sh` (21), `test_selftest_couvre.sh` (30),
  `test_controles_rapides.sh` (7), `test_gradle_file.sh` (4), `test_lots_ouverts.sh` (57), `test_pret.sh`,
  `test_fusion_touche_lot.sh`, `test_verifie_fiches.py`, `test_porte_paquet.py` (21), `test_fusion_bases.py` (12),
  `test_ci_rouge_relances.py` (19), `test_stable.py` (5), `shards.py policy`.
- `test_entree_paquet.py` : 25 cas sur 26 verts ; le dernier, qui rejoue tout `test_porte_large.py`, coupé par ma limite de
  560 s sans verdict. Non joués : `test_pre_vol.sh`, le self-test entier, Gradle, le pré-vol réel sur le paquet.

Aucun constat neuf. Restent les mineurs 3, 4 et 6.

Verdict : 0 bloquant, 0 grave

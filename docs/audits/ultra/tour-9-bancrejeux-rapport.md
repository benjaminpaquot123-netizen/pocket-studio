# Tour 9, lot BANC-REJEUX : rapport

Branche `eq/banc-rejeux` (aussi `eq/tour-9-banc-rejeux`), depuis `d7cd66670`. Détail : `docs/audits/ultra/banc/BANC-REJEUX.md`.

- Rouge : 8 rejeux sur 13 non tenus sur la base (`44b387994`).
- Vert : `rejeu-defauts.sh` entier, 13 dossiers, 11 oracles tenus ; restent ec17 et s17, **défauts de l'appli** prouvés (non touchée).
- Périmés mis à jour sans affaiblir l'oracle : t4-26, ga14, ha19, 75-kit, d13-id, d13-nl.
- Défaut du banc corrigé : sons par défaut copiés une fois par JVM de test (`PackStore`), donc présents ou non selon la place du siège ; `rejeu-defauts.sh` joue avec `-Pdefault.sounds=0` (rouge prouvé : t9-75-kit seul, « divergé au pas 3 » ; vert : seul et dans les 13). Provisoire : à remplacer par `PackStore.resetDefaults` à chaque siège dans `HumanTester.kt` (proposé au chef).
- `selftest.sh` vert (330 verts, 0 rouge, 0 quarantaine, 112 sautés) ; `garde-transverse.sh` vert ; relecture neuve 0 bloquant, 0 grave.

Ce qui n'est pas vert : t6-ec17-un-bout-courbe (rangée du pouce absente après la séparation, pas de « Découper ce que je veux ») et t9-s17-glisse-pointille (« Falta tocar 1 nota pontilhada » absent) : défauts de l'appli à trier.

tests: aucun : lot du banc (rejeux et rejeu-defauts.sh), joués par rejeu-defauts.sh, selftest.sh et garde-transverse.sh
fichiers: docs/audits/ultra/tour-9-bancrejeux-rapport.md docs/audits/ultra/tour-9-bancrejeux-relecture.md docs/audits/ultra/rejeux/t4-26-prise-clavier/ docs/audits/ultra/rejeux/t6-ec17-un-bout-courbe/ docs/audits/ultra/rejeux/t6-ga14-phrases-batterie/ docs/audits/ultra/rejeux/t6-ha19-cases-panneau/ docs/audits/ultra/rejeux/t9-75-kit/ docs/audits/ultra/rejeux/t9-d13-volume-cible-id/ docs/audits/ultra/rejeux/t9-d13-volume-cible-nl/ scripts/bench/rejeu-defauts.sh docs/audits/ultra/banc/BANC-REJEUX.md

## Verdicts des rejeux (rejeu-defauts.sh entier, sur 8d6c4954a)

t4-26-prise-clavier : oracle tenu
t6-ga14-phrases-batterie : oracle tenu
t6-ha19-cases-panneau : oracle tenu
t9-75-kit : oracle tenu
t9-d13-volume-cible-id : oracle tenu
t9-d13-volume-cible-nl : oracle tenu

## Chemins

- chemin: tuto, carte « télécharger le kit » pendant une attente | test: BenchTutoKitDownloadTest#aKitDownloadedDuringAWaitStaysOnThePads
- chemin: sons par défaut absents des tests sauf demande | test: DefaultSoundsTest#offInTestsUnlessAsked

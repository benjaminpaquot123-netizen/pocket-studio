# Relecture neuve : lot REP-MORCEAU

relu : cb775a01

Relecteur : sous-agent neuf, n'a pas écrit le code ; lecture seule, aucun test lancé par lui. Deux passages : b272842a (tout le lot), puis cb775a01 (rapport seul, code identique).

- Fichiers : aucun hors de la fiche. Ni secret ni nom personnel vus. Dates par langue, champs de nom et 14 langues : rien de faux vu.
- Résultats relus dans les journaux : self-test (389 verts, sur b272842a), garde transverse, tests ciblés et `:project-model:test` verts, joués sur le dossier de travail juste avant 538d3575.
- L-M1 : le déplié couché de 1006 × 528 dp ne perd rien (calcul revérifié).

Gênes et détails (notés, pas corrigés) :
- Gêne, L-M1 : un écran large de 532 à 599 dp de haut perd ses grandes pistes ; pas de capture. La décision écrit « 480 à 599 », moins précis.
- Gêne, REV-L1155 : `PartSheet.kt` (« ×2 », « OK »), hors de la fiche, garde la couleur du thème ; à mesurer. Les deux listes de choix d'une partie sont corrigées sans test.
- T12-30 : « trop grand » se perd à la rotation ; OK pose les trois premiers chiffres.
- T17-97 : très dézoomé, un rythme serré devient presque une bande ; les notes plus fines que le pas sont calées sur leur pas ; aucune mesure de fluidité. `SongTimeline.kt` `notesPreview` lit toujours des tics comme des pas.
- SEA-69 : le test compare les calculs, pas les quatre écrans affichés ensemble.
- `ReadableHelp` éclaircit tout le contenu enveloppé au lieu de passer une couleur à `HelpDot`.
- `RepMorceauContrastTest` : mesure un peu optimiste ; un `.replace` inutile dans `RepMorceauVersionDateTest`.

Pas vérifié : rendu réel, vrai clavier Android, fluidité, naturel des traductions pour un natif.

Verdict : 0 bloquant, 0 grave

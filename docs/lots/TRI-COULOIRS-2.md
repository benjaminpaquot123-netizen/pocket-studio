# TRI-COULOIRS-2 (2026-12-11)

Rôle : lecteur-trieur. Base : intégration 2c74b22e. Fichier rendu exact : `docs/audits/ultra/FILE-COULOIRS.md`.

## Ce qui a été fait
- 32 classes de test lancées une à une (`--tests`) sur l'intégration : toutes vertes (0 échec).
- 20 cases cochées avec « (preuve : Test, 2026-12-11) ».
- 43 cases « (en attente : lot X, Test) » : la preuve n'existe que sur la tête d'un lot fini pas encore entré (paquet-13, MORCEAU-7, RYTHME-3, COQUILLE-5, TUTO-7, GUIDE-1, TEXTES, ACCUEIL-ASSISTANT-1).
- 31 vraiment restantes : 3 dans ACID-REMIX-1 (ouvert), 19 bloquées hors couloir, 5 à faire ou à prouver, 4 prouvées en partie.
- Section « Bloqués hors couloir » : 30 lignes, chacune avec fichier:ligne et raison.
- Section « Lots suivants » : S1 MODELE-NOMS, S2 AIDE-ECRANS, S3 ENREG-ARABE, S4 PREUVES, puis TEXTES-2 et COQUILLE-6 après les entrées. Recoupement vérifié (`git diff HEAD...<tête>`) : aucun fichier de S1 à S3 touché par les lots non entrés.

## Relecture neuve
Un sous-agent a contrôlé 10 coches du jour : 6 justes, 4 partielles (DIALOG-94, SEA-77, SEA-75, SONS-01), décochées et mises en S4. Taux 4 sur 10 : les 10 autres coches du jour n'ont pas été relues une deuxième fois.

## Limites
- SONS-23 : le texte arabe est présent (ar/mots_simples.json:7) mais aucun test ne le prouve.
- Les lignes « Reste : N » des lots datent du 2026-12-10 ; les cases font foi.

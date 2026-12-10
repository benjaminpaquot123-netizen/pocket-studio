# Tri « Moteur seul » v28 : verdict

**1. Les chiffres sont là : oui.** Zip du 2026-12-10 09:53 (v28 b06470bd9, Xiaomi 2611FPNFAG, Android 17) : `moteur-seul.tsv` lignes 2-4 (techno, acid_techno, pop, mode « court », 40 s chacun) et `rapport.md` lignes 1-17 (tableau Moteur seul). MS-01 du tri v27 : réglé.

**2. Le moteur a-t-il pris ? Non, pas encore.** Stable, mais trop chargé pour le critère d'arrêt, et le kick v1 n'y est pas.

| Morceau | Coupures | Charge moy. | Médiane | 99e centile | Pire bloc | Tampon | Crête | NaN | Latence | Commandes (réf.) |
|---|---|---|---|---|---|---|---|---|---|---|
| techno | 0 | 46,7 % | 25-50 % | 50-70 % | 81,6 % | 384 → 384 | -2,8 dB | 0 | 84 ms | 10791 (10791) |
| acid_techno | 0 | 36,3 % | 25-50 % | 50-70 % | 63,1 % | 384 → 384 | -2,8 dB | 0 | 85 ms | 7415 (7415) |
| pop | 0 | 54,6 % | 50-70 % | 70-100 % | 92,4 % | 384 → 384 | -1,2 dB | 0 | 86 ms | **13803 (18038)** |

- Vert : 0 coupure, 0 trou au micro, tampon final = départ, ni NaN ni saturation (crête ≤ -1,2 dBFS).
- Rouge : 99e centile > 50 % sur les 3 morceaux (critère ≤ 50 %) ; pop à 92 % au pire bloc, à 8 points de la coupure.
- Non évalué : passe longue (~24 min) jamais jouée (mode « court » seulement) ; mode audio réel (AAudio exclusif / MMAP) absent du rapport ; niveau du kick « non mesuré ».
- **KICK-1 (StudioKick v1) n'est pas dans la v28** : `git merge-base --is-ancestor 6272c59db b06470bd9` faux (eq/kick-1 hors paquet 3 = lot MS-2 seul). Le kick pur n'a donc pas pu être entendu ni mesuré.
- Référence (`engine/bench/data/moteur-seul/reference.tsv`) : commandes identiques pour techno et acid_techno ; pop coupée à 76 % (13803 sur 18038) au bout des 40 s : sa fin n'a pas tourné, ses chiffres sous-estiment peut-être la charge. Niveau (level_db) non comparable : le téléphone donne la crête.
- Tri v27 : aucun chiffre (rapport vide) ; v28 = premiers chiffres du téléphone, rien à comparer.

## 3. Défauts neufs (rien réparé)

| N° | Gravité | Défaut | Phrase d'acceptation (vue de Benjamin) | Fichier probable |
|---|---|---|---|---|
| MS28-01 | grave | Charge 99e centile 50-100 % (critère ≤ 50 %), pire bloc pop 92 %. | « Moteur seul long » sur ce téléphone : 99e centile ≤ 50 % sur les 3 morceaux, feu OK. | moteur (engine/src/main/cpp/core/, Engine.cpp) : chantier son |
| MS28-02 | grave | KICK-1 absent de la v28 : le kick pur n'a pas été joué. | La BenStudio Test suivante contient eq/kick-1 ; son changelog le dit ; Moteur seul le joue. | paquet (chef), aucun fichier |
| MS28-03 | moyen | Pop s'arrête à 13803 commandes sur 18038 : le morceau n'est pas joué en entier en 40 s. | La ligne pop compte 18038 commandes comme la référence, ou le rapport dit « morceau coupé à X % ». | MoteurSeul.kt (jouer, SECONDES) / MoteurSeulMorceaux.kt |
| MS28-04 | moyen | Le mode audio réel (AAudio exclusif / partagé, MMAP) n'est pas écrit dans le rapport. | Chaque ligne Moteur seul dit le mode audio obtenu (exclusif ou partagé, MMAP oui/non). | MoteurSeul.kt (Resultat, ENTETE) |
| MS28-05 | moyen | Niveau du kick toujours « non mesuré ». | La colonne Kick donne crête et RMS sur les coups (dB). | Engine.cpp (mesure) + MoteurSeul.kt |
| MS28-06 | moyen | Seule la passe courte (2 min) a été jouée ; le critère demande ~24 min. | Le rapport contient une passe « long » (12 × 40 s par morceau) avec le total de coupures. | demande à Benjamin (bouton « long ») ; MoteurSeulEcran.kt si le bouton est peu visible |
| MS28-07 | gêne | « À REVOIR (charge 99 % < 70 %) » se lit comme une bonne nouvelle. | Le feu dit « À REVOIR (charge 99 % entre 50 et 70 %, il faut ≤ 50 %) ». | MoteurSeul.kt (verdict) |
| MS28-08 | gêne | journal.json et mesures.json disent encore « partiel : 0 joué sur 5 », et le journal ne note pas le passage Moteur seul. | Après un Moteur seul seul, le journal note début et fin du passage, sans « 0 joué sur 5 ». | Robot.kt (writeReport), Rapport.kt |

## Lot conseillé
Avant toute nouvelle écoute : v29 = intégration + KICK-1 (MS28-02) + un lot bentest MS28-03/04/07/08 ; MS28-05 avec les sondes moteur ; MS28-01 = chantier son (après une passe longue MS28-06).

## Limites
- Un seul téléphone, une passe courte : 40 s par morceau, pas de répétition.
- Centiles en tranches (< 50 / < 70 / < 100 %) : pas de valeur exacte.
- Code lu au commit b06470bd9 (MoteurSeul.kt) ; aucun journal du téléphone au-delà du démarrage.

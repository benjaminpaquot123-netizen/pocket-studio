# Tri « Moteur seul » v29 : verdict

**1. Source.** Zip du 2026-12-10 21:08 : `journal.json` (« 0.22.29 (29) », commit 659118b87, Xiaomi 2611FPNFAG, Android 17), `moteur-seul.tsv` lignes 5-7, `rapport.md`. Passe « court » seulement (3 morceaux, 21:05:39 → 21:07:50).

**2. Le moteur a-t-il pris ? À moitié.** Le banc a pris (MS28-03, 04, 05, 07, 08 réglés) ; la charge, non : acid techno passe au vert, techno pareil, pop pire au pire bloc.

| Morceau | Coupures | Charge moy. v28 → v29 | 99e centile | Pire bloc v28 → v29 | Crête | NaN | Trous micro | Latence | Kick (crête / RMS) | Feu |
|---|---|---|---|---|---|---|---|---|---|---|
| techno | 0 | 46,7 → 43,4 % | 50-70 % (pareil) | 81,6 → 83,5 % | -2,7 dB | 0 | 0 | 84 ms | -9,6 / -20,6 dB | À REVOIR |
| acid_techno | 0 | 36,3 → 32,3 % | 50-70 → **< 50 %** | 63,1 → 56,9 % | -1,2 dB | 0 | 0 | 85 ms | -9,3 / -20,2 dB | **OK** |
| pop | 0 | 54,6 → 51,7 % | 70-100 % (pareil) | 92,4 → **106,4 %** | -1,2 dB | 0 | 0 | 84 ms | -9,6 / -21,6 dB | À REVOIR |

- Tampon 384 → 384 partout ; mode audio : **AAudio partagé, MMAP non** sur les 3 morceaux.
- Pop joué en entier : 18038 commandes sur 18038, en 44,5 s (MS28-03 réglé).
- **Kick v1 présent** : `git merge-base --is-ancestor 6272c59db 659118b87` vrai (eq/kick-1 entré au paquet 4) ; KICK-3 (e4c39efc) aussi. MS28-02 réglé.
- Journal : début et fin du passage notés, plus de « 0 joué sur 5 » (MS28-08 réglé). Feu en clair « entre 50 et 70 %, il faut ≤ 50 % » (MS28-07 réglé).

**3. « Techno et Pop vraiment dégueulasses à entendre » : le rapport ne l'explique pas.** Aucune coupure, aucun trou, ni NaN ni saturation (crête ≤ -1,2 dBFS), kick 7 dB sous la crête du mix. Seul lien visible : ce sont les deux morceaux au feu « À REVOIR » (charge haute, pop au-delà de 100 % sur un bloc), acid techno (OK) n'est pas visé ; mais 0 coupure compté, donc pas de preuve. Autres pistes non mesurées : mode partagé (le mixeur d'Android rééchantillonne peut-être), son du kick v1/KICK-3 dans le mix, mix lui-même. Il faut l'écoute au banc en direct (MS29-01).

## Défauts (rien réparé)

| N° | Gravité | Défaut | Phrase d'acceptation (vue de Benjamin) | Fichier probable |
|---|---|---|---|---|
| MS29-01 | grave | Techno et Pop « dégueulasses à entendre » sur le téléphone, sans cause dans les chiffres. | Au banc en direct (`scripts/live-bench.sh`, v29 659118b87), Techno et Pop : un MP3 avant-après chacun, la cause nommée (craquement, mix, kick, mode partagé) ; puis Benjamin les réécoute sur son téléphone et dit « propre ». | écoute à faire (discussion neuve), aucun fichier |
| MS29-02 | grave | Charge toujours trop haute : techno 99e centile 50-70 %, pop 70-100 %, pop un bloc à 106 % (plus long que son temps). | « Moteur seul » sur ce téléphone : 99e centile ≤ 50 % et pire bloc < 80 % sur les 3 morceaux, feu OK partout. | moteur (engine/src/main/cpp/core/, Engine.cpp) : chantier son (suite MS28-01) |
| MS29-03 | grave | Le flux audio tourne en AAudio **partagé, sans MMAP**, alors que la règle demande AAudio exclusif basse latence. | Chaque ligne Moteur seul dit « AAudio exclusif, MMAP oui » sur ce téléphone, ou le rapport dit pourquoi le téléphone refuse. | engine (ouverture du flux Oboe) |
| MS29-04 | moyen | Le rapport écrit « version v26 659118b » alors que l'appli est la v29 (0.22.29) : la première ligne du changelog dit encore « BenStudio Test v26 ». | Le rapport et le journal Moteur seul disent « v29 » pour la v29. | changelog.txt (BenStudio Test) ; BenTestActivity.kt (versionMoteurSeul) |
| MS29-05 | moyen | Toujours pas de passe longue (~24 min) : seule la courte (2 min) a été jouée (suite MS28-06). | Le rapport contient une passe « long » avec le total de coupures par morceau. | demande à Benjamin (bouton « long ») |
| MS29-06 | gêne | `moteur-seul.tsv` : l'entête a 19 colonnes, les lignes v29 en ont 21 (commandes répétée, mode audio sans nom de colonne). | L'entête nomme chaque colonne des lignes, sans doublon. | MoteurSeul.kt (ENTETE, ligne) |

## Lot conseillé
MS29-01 d'abord (écoute au banc en direct, discussion neuve, MP3 en page privée) : elle dira si MS29-02/03 suffisent ou si c'est le mix ou le kick. MS29-04 et 06 : un petit lot bentest. MS29-05 : demande groupée à Benjamin.

## Limites
- Un seul téléphone, une passe courte, 40 s par morceau, pas de répétition ; centiles en tranches.
- Aucune écoute faite par ce tri ; le jugement « dégueulasse » vient de Benjamin seul.

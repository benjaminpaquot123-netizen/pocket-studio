# Tri « Moteur seul » v27 : verdict

**Non concluant.** Le rapport reçu est un « essai éclair » vide (0 étape jouée sur 5, carnet vide) : il ne contient aucun chiffre du passage « Moteur seul ». On ne peut dire ni que le moteur seul tient, ni qu'il craque ; V26-10 (coupures : moteur ou écran ?) reste ouvert.

Cause : le bouton « Moteur seul » range ses lignes dans un fichier interne du téléphone que « Envoyer le rapport » n'emporte jamais (détail : BASE.md). Même si Benjamin a bien joué les 3 morceaux, leurs chiffres ne pouvaient pas sortir.

Critère d'arrêt son (DECISIONS 2026-12-09) : non évaluable. Et même avec le fichier interne, deux des trois mesures manquent (voir MS-02).

## Défauts

| N° | Gravité | Défaut | Phrase d'acceptation (vue de Benjamin) |
|---|---|---|---|
| MS-01 | bloquant (pour le tri) | « Envoyer le rapport » n'emporte pas les résultats « Moteur seul » ; le zip se titre « essai éclair, 0 joué sur 5 ». | Après « Moteur seul » puis « Envoyer le rapport », le zip contient `moteur-seul.tsv` (une ligne par morceau joué, toutes versions) et rapport.md commence par un tableau « Moteur seul » (morceau, coupures, charge, tampon, feu), sans ligne « essai éclair 0 sur 5 ». |
| MS-02 | grave | Les mesures du critère d'arrêt manquent : pas de 99e centile de charge, pas de médiane, pas de tampon de départ ni final, pas de niveau du kick ; seulement pire bloc et moyenne. | Chaque ligne « Moteur seul » donne : charge médiane, 99e centile, pire bloc, coupures, tampon au départ et à la fin, niveau du kick ; le feu est vert seulement si 0 coupure, 99e centile ≤ 50 % et tampon final = tampon de départ. |
| MS-03 | moyen | 3 × 40 s ≈ 2 min : bien en dessous des ~24 min du critère d'arrêt (compteur de coupures sur ~24 min). | Une option « Moteur seul long » joue les 3 morceaux en boucle ~24 min et affiche le total de coupures à la fin. |
| MS-04 | gêne | L'écran dit « ajoutée au rapport de ce téléphone » sans dire comment l'envoyer. | Le texte de fin dit « Appuie sur Envoyer le rapport pour me l'envoyer », et ce bouton emporte bien ces lignes (MS-01). |

## Lot conseillé

Un lot « Moteur seul 2 » (zone bentest seule) : MS-01, MS-02, MS-04 (MS-03 si la place le permet), fichiers `MoteurSeul.kt`, `MoteurSeulEcran.kt`, `Robot.kt` (`writeReport`), `Rapport.kt`, leurs tests ; les mesures de tampon et de 99e centile viennent du lot sondes (déjà entré : CallbackLoad.h / mesures d'Engine.cpp), à lire, pas à réécrire. Puis une nouvelle BenStudio Test (go de Benjamin) et un nouvel envoi.

En attendant : rien à demander à Benjamin de plus avec la v27, ses chiffres « Moteur seul » sont restés coincés dans le téléphone.

## Limites

- Aucune donnée du téléphone : verdict tiré du seul zip et du code au commit 8b8f3960d (la v27 est bd0b74782 ; zone `MoteurSeul*`/`Robot.writeReport` identique d'après l'historique du paquet).
- On ignore si Benjamin a bien lancé « Moteur seul » avant l'envoi : le journal ne garde que le démarrage de l'appli (08:18:05), envoi à 08:21.
- Le journal ne note pas les passages « Moteur seul » (début, fin, erreur) : à ajouter avec MS-01.

# Lot SON-MÉLODIES-M2 : d'autres sons pour la mélodie, 8 styles

Branche `eq/son-melodies-m2`. Choix dans `docs/sons/melodies/M2.json` (vérifié avec M1 et M3 : 0 problème).
La page d'écoute est privée ; son adresse est dans le message de fin au chef, jamais dans git.

## Ce qu'on entend
Pour chaque style : « avant », A et B, sur le même passage, ramenés à -16 LUFS.
Les notes ne changent pas : seul le son de la mélodie change. Tout est rendu par `rendre.sh --packs`.

## Choix par style (A puis B)
| Style | A (piste) | B (piste) |
|---|---|---|
| trap | corde pincée (1, Plaits) | lead lointain (5) |
| drill | FM grave (1, Plaits) | orgue cathédrale (5) |
| grime | pluck du pack drill (2) | supersaw pièce (5) |
| boom_bap | pluck du pack boom bap (2) | piano électrique bande (5) |
| lofi | analogique ronde (1, Plaits) | piano vinyle (5) |
| phonk | voix robot sale (1, Plaits) | carré écrasé (5) |
| reggaeton | keys du pack edm (2) | arpège ping-pong (5) |
| afrobeats | stab du pack pop (2) | piano brillant (5) |

À écouter d'abord : trap, drill, grime (les plus grands écarts de timbre).

## Méthode
Quatre candidats par style, rendus et mesurés (`mesurer.py`) : niveau, côtés/centre, écart de timbre avec « avant », alertes.
On a gardé les deux qui changent le plus le timbre sans alerte ni trou de niveau, de deux pistes différentes, A jamais en piste 5.
Aucune alerte du banc sur aucun rendu.

## Perdants et pourquoi
- boom_bap : stab du pack rnb (même échantillon que d'autres stabs, voir plus bas) ; piano FM + vinyle (écart de timbre 0,05 dB, on n'entend rien).
- trap : plucks des packs edm et rnb (le même échantillon joué deux fois, voir plus bas).
- drill : cloche FM (moins de changement que FM grave) ; cordes + rêve (1,3 dB, moins net que l'orgue).
- lofi : Rhodes FM (trop proche du piano d'origine) ; nappe chaude + bande (1,5 dB, flou sur une mélodie tenue).
- phonk : stabs des packs synthwave et drill (0,28 dB, inaudibles).
- grime : stab du pack edm (aucun échantillon neuf) ; pluck du pack dnb (même échantillon que le pluck drill).
- reggaeton : stab du pack boom bap (doublon de stab) ; pluck + large (0,34 dB).
- afrobeats : pluck future + large (moins net que le piano) ; stab du pack lofi (pas d'échantillon neuf).

## Pistes non utilisées
- Piste 3 (instruments `lib:`) : épuisée, les 7 instruments sont déjà pris par d'autres lots.
- Piste 4 (synthé libre) : écartée pour tenir le coût, comme M1 et M3.

## Ce qui ne convainc pas
- phonk : la mélodie (cloche) est discrète dans le mélange ; même A et B ne changent le timbre que de 1,4 et 0,6 dB.
- boom_bap B (piano électrique bande) : 0,26 dB, presque pareil qu'avant.
- reggaeton B (arpège ping-pong) : 0,61 dB, faible.
- afrobeats A : le « stab » joue en fait le stab déjà présent dans les accords.

## Défaut du banc trouvé (à transmettre)
En piste 2, le banc ne joue pas l'échantillon du pack nommé :
tout « pluck » demandé joue le même fichier, quel que soit le pack (boom bap, edm, rnb, drill, dnb),
et tout « stab » joue un même autre fichier, ou le stab déjà présent dans les accords.
Les packs, eux, ont bien des fichiers différents (empreintes vérifiées).
Conséquence : les choix de piste 2 (boom_bap A, grime A, reggaeton A, afrobeats A) sont à revérifier une fois ce défaut réparé.

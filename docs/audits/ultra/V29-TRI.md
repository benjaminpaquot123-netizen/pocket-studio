# Tri du rapport BenStudio Test v29 (2026-12-11) — trié, pas encore réparti

Version 0.22.29 (29), commit 659118b87, téléphone de Benjamin, Android 17. Passage partiel : 29 tests joués sur 31.
Bilan : 18 réussis (11 verts, 7 oranges), 9 ratés, 0 plantage, 2 non concluants, 2 pas faits.
Consigne de Benjamin : tout trier, ne rien répartir avant son feu vert.

## A. Moteur audio : charge et décrochages (grave)
- A1 Décrochage sur Jump up froid (pire bloc 136 %), DnB chaud (126 %) et Jump up chaud (148 %).
- A2 Blocs lourds sans décrochage : DnB froid 107 %, Trance 103 %, House 119 % (trou de 19,2 blocs, environ 77 ms), Dubstep 129 %.
- A3 Moteur seul : techno et pop « à revoir » (charge à 99 %, pire bloc pop 106 %). Acid OK.
- A4 Flux toujours en AAudio partagé, jamais en MMAP ni en exclusif (cause commune probable de A1 à A3 et de B1).

## B. Latence (grave)
- B1 Aller-retour de 83,9 ms pour 70 ms au maximum ; sortie partagée, tampon 192×2.

## C. Fluidité et mémoire (moyen)
- C1 Images lentes : structure 76 %, sons 42 %, mix 95 %, live 57 %.
- C2 Mémoire de 584 Mo.
- C3 Images témoin à revoir (une seule fois) : structure 46 %, sons 36 %, mix 95 %, live 28 %, projets 45 %, témoin 1 %.

## D. Export vidéo (moyen, à confirmer)
- D1 La vidéo avec son ne démarre pas dans les 15 s après « Créer ».
- D2 Export vidéo 9:16 : bouton video_create introuvable après 30 s.

## E. Robot du test, pas l'appli (banc)
- E1 Fuite mémoire : le robot était resté sur l'écran bentest, onglet Structure introuvable.
- E2 Endurance 10 min et écran éteint non joués : Android a fermé l'appli (SwipeUpClean).
- E3 Oranges « Perte du son », « Changer de kit » et « Tampon large » : blocs lourds, voir A.

## F. À faire par Benjamin
- F1 Gros caractères (titre du Pad Live, « + Piste ») : relancer avec la police du téléphone au maximum.
- F2 Recette : 1 point fait sur 122.

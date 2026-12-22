# REP-PADLIVE (2026-12-22)

- **T12-82** : défi et « Plus » ouverts sur un petit téléphone, les pads gardent leur hauteur touchable ; le panneau du dessous défile, l'écart entre les rangées passe de 10 à 5 dp quand la place manque. Retour arrière : `minPads` et `minTop` dans `PadLiveScreen.kt`.
- **L-R3** : le défi attend la fin de la préparation des pads puis se repose la question lui-même (`waitForPads`), au lieu de compter sur un changement du Live. Retour arrière : retirer `waitForPads`.
- **LP-23** : le défi reste entre 80 et 120 (choix ancien, gardé) ; il dit pourquoi, à côté de ✕, dans la hauteur du titre. Une ligne à elle seule poussait « À moi ! » hors de portée du doigt. Tempo arrondi partout de la même façon. Retour arrière : la note `padlive_challenge_why`.
- **LP-25** : sous 140 dp de bouton, le nom du pack passe entier sous son icône ; l'étoile du défi perd son mot « Défi » quand il ne reste pas 44 dp au pack (à 130 % : en, nl, de, pl, tr, id, ja ; à 100 % : tr, déjà ainsi avant). Retour arrière : `PACK_WORDS_MIN` et `PACK_NAME_MIN`.
- **LP-06** : le vrai défaut était un message écrit par-dessus les pads quand « Perf gardée » est affichée ; un seul avis à la fois, le message d'abord. Retour arrière : la condition devant `PerfLine`.
- **LP-34** : le nom se change dans la feuille du pad, 24 caractères au plus, une seule annulation. Retour arrière : le champ `padlive_name_field`.
- **LP-45** : pendant la prise, les mesures commencées (une mesure juste pleine compte pour une) ; après, la durée arrondie, comme avant ; les réglages du pad parlent aussi en mesures. Retour arrière : `barsBegun`.

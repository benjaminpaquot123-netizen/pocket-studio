# Décisions du lot REP-RESTES-FIL (2026-12-29)

- **Version reprise avec seize courbes prises (429)** : les courbes de la version ont la place ; ce sont les dernières dessinées, parmi celles que la version n'a pas, qui partent, une par courbe qui manque. Raison : le fondu est la fin du morceau repris, et « Annuler » rend les courbes parties. Retour arrière : annuler `447e29290c`.
- **Mélodie sur la première piste (V2-056)** : elle passe dans les autres parties comme celle d'une piste ajoutée, aux mêmes conditions. Retour arrière : annuler `149ac8554b`.
- **Tempo remis (451)** : le tempo revenu à celui d'avant la feuille retire l'étape, sans rien laisser à rétablir. Un coup écrit entre deux tempos garde son étape. Retour arrière : annuler `2884586d94` et `2362afc08b`.
- **Bannière du tempo (314)** : après « Annuler » ou « Rétablir », elle part si le tempo qu'elle nomme n'est plus celui du morceau. Retour arrière : les mêmes.
- **Boucle partie toute seule (316)** : elle reste pour la session et n'est plus écrite dans le projet. Retour arrière : annuler `fde1889aa1`.
- **Passage unique (319)** : il suit ce qui est choisi pendant qu'il joue. « Recommencer » le change en boucle, « Arrêter » remis l'arrête à la fin du passage entendu, une partie rallongée ou raccourcie déplace cette fin (celle de la partie entendue, même si « Annuler » en montre une autre), que la longueur vienne de la batterie, des notes ou d'« Annuler ». Pendant une prise, aucune fin n'est armée (C18-rythme-401). Retour arrière : annuler `8a414c1072`, `de4b9ca7b7` puis `fde1889aa1`.
- **Partie reprise (405)** : le départ redevient celui d'avant le premier toucher ; si le morceau a changé entre-temps, c'est la mesure 1. Raison : une place gardée ne désignerait plus la même partie. Retour arrière : annuler `b665d9b1d3`.
- **« Annuler » d'une version trop tard (V2-066)** : la feuille le dit avec une phrase déjà traduite et retire son bouton « Annuler », devenu inutile. Retour arrière : annuler `d4276e3766`.
- **Deux anciens tests recalés** : `L22PadLiveTempoTest` cite la phrase de C18-rythme-314 et `C18t20LiveRetourTest` celle de C18-rythme-79. Retour arrière : annuler `98064b69c8`.
- **`Cma89RecordStaysPutTest` laissé rouge** : la cause est dans `ui/PartHeader.kt`, hors de la liste ; le test n'est pas touché.

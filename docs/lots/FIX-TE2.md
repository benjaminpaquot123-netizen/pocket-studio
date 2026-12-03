# FIX-TE2 (CI 47213584859 du paquet te)

- Rouge sur 2efb6b0ca : `GestureBudgetTest#listeningToTheWholeSongIsOneTouch` et `#playingFromAPartIsTwoTouchesFromAnyTab`.
  La position du haut lisait « B, 2/3 » / « C, 3/3 » au lieu de « mes. 2/3 » / « mes. 3/3 ».
- Verdict : l'appli a tort, pas le test. Le ▶ morceau / ▶ partie de te n'y est pour rien ; c'est le contrôle de hauteur de
  FIX-TE (f8722a27, `BarsFitting`). Mesuré : 8 px de haut laissés sous le nom, une ligne en demande 35 ; aucune taille ne
  tient, même les chiffres seuls, et le repli tombait sur les chiffres seuls (`choices.last()`).
- Correction (PlayStrip.kt seul) : quand aucune taille ne tient en hauteur, la hauteur n'achète rien (les chiffres ne
  sont pas moins hauts que les mots) ; on garde le choix le plus long qui tient en largeur, comme avant FIX-TE.
  L'arabe à 200 % (cas de FIX-TE) trouve toujours une taille plus petite qui tient : inchangé.
- Test inchangé (aucune assertion affaiblie).

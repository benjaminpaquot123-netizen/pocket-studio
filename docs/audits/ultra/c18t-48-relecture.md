relu : dfea53d4fdb0c03dd34439dc11accd3b7d4221a2

# Relecture neuve du lot C18T-48

Relecteur neuf (sous-agent), sur le lot entier (`9fe2751e..dfea53d4`, 23 fichiers, tous permis par la fiche). Lecture seule : aucun test rejoué, aucune capture ni téléphone ; tailles, téléphone couché, grande police et lecture d'écran jugés sur le code. Tout est déduit du code, sauf mention « prouvé ».

Constats, laissés tels quels et transmis au chef :

1. Moyen, prouvé : le lot ajoute une clé orpheline (ancienne aide de la grille dans les 14 `ultra2z5.json`, hors fiche). `I18nCatalogTest#noTranslationIsLeftUnused` reste rouge, comme avant avec 7 clés héritées. À retirer par le chef avant la CI du paquet.
2. Mineur, `PianoRoll.kt` (menu d'une note) : avec plusieurs notes choisies, « Copier » et « Supprimer » disent « ces 3 notes », mais « Force » ne règle que la note tenue, sans le dire.
3. Mineur, `AcidScreen.kt:296-300` : en Mode simple, la lecture d'écran annonce « Plus fort » même sur un pas déjà accentué, que le geste adoucit.
4. Mineur, `AcidScreen.kt:156-161, 297-300` : hors tuto, l'appui long fait défiler vers la carte du pas, comme le toucher simple.
5. Mineur, `PianoRoll.kt:467-475` : tuto quitté puis relancé à la même étape pendant « Clavier », « Sélectionner » peut rester.
6. Mineur, `PianoRoll.kt:1110` : le menu d'une note est lié au nom de la piste ; deux pistes de même nom le garderaient (très rare).
7. Mineur, `SynthScreen.kt:779-787` : le verrou éteint n'est dit que sous la disposition « Gamme » ; la phrase sous la grille est inexacte dans cette même disposition.

Vérifié sans défaut trouvé : curseur « Force », écritures d'état, piste gelée, assistant de l'Acid, bornes de `Acid.kt`, 14 langues, tests cités par le rapport.

Les 11 défauts, à la lecture : tous réparés (V1-089, V1-005, V1-016, V1-025, V1-092, V1-026, V1-134, C18-notes-08, 09, 10, 11). V1-089 : l'outil est gardé, mais en « Dessiner » toucher une note l'enlève toujours (choix T16-05). V1-134 : signes jusqu'à 5 sp en grandes lettres.

Verdict : 0 bloquant, 0 grave

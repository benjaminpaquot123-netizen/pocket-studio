# C18T-DOUTES : les 55 doutes du tri, joués un par un

Code testé : `ddcdae6119ab8c917058e1a718a624fdfd34ed0f` (`eq/base-c18t`). Rapport en cours, miettes au fil de l'eau.

## Miettes (rejeux des sièges, avant les tests)

- V1-046 : couché, `scene_name_field` mesure 768 x 18 px (12 dp de haut) ; le mot tapé ne se voit pas.
- V1-169 : depuis Clavier, fermer `pad_sheet` mène à Rythme.
- V1-235 : « Renommer » : texte choisi mais champ sans curseur, rien ne s'écrit.
- V1-181 : guillemets doublés dans la phrase du clavier entier.
- V1-030 : `sound_chooser_close` [407,78,516,138] puis `done_undo` [398,84,516,144] : même place.
- V1-194 : `part_bars_*` : « 16 mes » sans sa fin à 130 % sur 392 dp (tuto acid techno, chapitre 7).
- V1-216 : « Streaming » touché, couché : formats et « Partager » sortent de l'écran.

## Miettes (soupçons sonores : `C18tDoutesSonsTest`, `C18tDoutesModelTest`, témoins tous verts)

- Rouges : S01, S02 (kit sans grosse caisse), S04, S06, S09, S10, S11, S14, S16, S19 (seulement si la 128e partie est posée pendant la prise), S20 (toujours la première piste, même sans changer de piste), S25, S26, S28.
- Vert : S12 (le bouton n'est pas dessiné tant que le son n'est pas prêt).

## Miettes (soupçons d'écran : `C18tDoutesEcransTest`, témoins tous verts)

- Rouges : S08 (la case 12 d'une boucle de 8 pas demande le pas 12), S15 (« Mesure 1 » lue, mesure 2 vidée), S22 (son trop court : seul le journal le sait), S23 (aucun mot sur la courbe), S29 (boucle du pad : case 2 allumée, case 0 entendue ; ligne des Notes sur la mesure 1, mesure 4 entendue).

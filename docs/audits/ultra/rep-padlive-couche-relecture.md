# REP-PADLIVE-COUCHE : relecture neuve

relu : 8f9fb4bb52ca99d864575dc3208e34a3c75dbf5a

Première lecture sur ce2348735 ; seconde sur la tête ci-dessus, où seuls le test et le rapport ont changé (code de l'appli identique). Lecture du code, des tests et des preuves, avec un script de comptage écrit pour cette relecture. Aucun test relancé par moi.

## Bloquant
Aucun.

## Grave
Aucun.

## Gêne : réglé
1. **Hauteur perdue par les mots du coin** : le rapport dit maintenant 16 dp au plus, avec les bons comptes (1035 sur 2759, 973 sur 2055, 931 sur 2003). Revérifié : tous les mots rapetissés restent entiers, et aucun mot entier ne descend sous 10,7 dp.
2. **Ligne des deux prises à 100 et 115 % couché** : phrase corrigée. Langues et nombres d'écrans (32, 48, 32) conformes aux mesures.
4. **Mots du coin qui disparaissent** (`RepPadliveCoucheTest.kt`, `noNameTouchesTheWordOfItsPad`) : un mot absent d'un pad de 40 dp ou plus fait échouer le test, à toute taille de texte.
7. **Croisements restants à 100 et 115 %** : le rapport les signale.

## Gêne : réglé en partie
3. **Mot du coin abîmé par la correction** (même test). Debout, un mot coupé fait maintenant échouer le test pour l'arabe, l'anglais, le hindi, le coréen, le néerlandais et le chinois à 130 %, et pour le hindi, le coréen et le chinois à 150 %. La liste est juste : ce sont exactement les langues sans aucun mot coupé dans la base sur les quatre écrans debout du test. Restent sans garde contre un « … » neuf : 200 %, tout le couché, l'arabe à 150 % (35 mots entiers sur 64) et les autres langues, qui ont toutes des mots entiers. Le plancher de 10,5 dp est large : sur les écrans du test, aucun mot ne fait aujourd'hui moins de 14 dp ; un mot de 20 dp pourrait tomber à 11 sans échec.
6. **PADC-04 vaut pour les tailles jouées** : deux debout (360 × 727 et 411 × 853), cinq couchées. Une coupure neuve à 411 × 706 seulement passerait. Le rapport le dit maintenant, et dit aussi que les sous-titres des effets et le bouton d'enregistrement ne sont pas gardés.
8. **Coût** (`PadLiveScreen.kt`, `hyphenStyle`) : une dizaine de mesures de texte possibles par nom à trait d'union à chaque changement de taille du pad, à partir de 130 %. Le rapport dit que ce n'est pas mesuré ; cela reste non mesuré.

## Gêne : reste
5. **Debout, la ligne des deux prises peut disparaître sans échec** (`nothingNewIsCut`, `if (line == null) p.width > p.height`). C'est voulu pour les pads bas, mais aucun écran n'est nommé, et le rapport ne le dit pas.

## Preuves du renforcement
- Vert : `RepPadliveCoucheTest`, 6 tests, 0 échec, 0 sauté.
- Sabotages : les deux journaux montrent 1 test joué, 1 échec. Le second nomme `noNameTouchesTheWordOfItsPad` ; le premier ne nomme pas le test, et aucun ne garde le message. La nature des sabotages vient donc du rapport ; un mot effacé ou rétréci ne pouvant pas croiser le nom, l'échec vient bien, en toute logique, des contrôles neufs.

## Code relu, rien trouvé de cassé
- Ordre et mesure : le nom est mesuré d'abord, puis le mot dans la hauteur restante, bornée à 0. Pas de hauteur négative ; les minimums sont remis à 0, donc pas de minimum plus grand que le maximum.
- Mot non dessiné : le `Layout` n'a alors qu'un enfant et ne lit que le dernier. Pas d'exception. Un pad vide sort avant.
- TalkBack : la description du pad dit toujours le mode et le groupe (`PadLiveA11y.kt`), mot dessiné ou non.
- Toucher : le coin est lu par le pad lui-même (`padCorner`), non modifié ; le nouveau `Layout` ne prend aucun toucher.
- Droite à gauche : `placeRelative` met le mot et le nom du bon côté, comme les alignements d'avant.
- Sous 130 %, le mot reçoit les mêmes contraintes qu'avant.

## Recompté avec mon script
- 12000 écrans, les mêmes dans la base et dans le lot (5100, 3450, 3450).
- Noms perdus : 0, 0, 0. Noms regagnés à 130 / 150 / 200 % : 21/35/8, 11/10/0, 11/10/4, tous « Acid-303-Loop ». Conforme au rapport.
- Mots du coin nouvellement coupés : 0. Mots disparus : 3888, 2616, 2628, à 200 % surtout et à 150 % (48 par densité), aucun à 130 %. Tous étaient déjà coupés, dans un cadre de 10,7 dp de large au plus : la place d'un « … ». Conforme.
- Croisements à 130 % et plus : 4602, 3208, 3272 dans la base, 0 dans le lot. Mon calcul à partir des cadres trouve aussi 0.
- Ligne des deux prises, couché : présente et entière sur tous les écrans (base : 28, 24 et 48 coupées).
- 100 et 115 % debout : textes repérés identiques, place comprise. Les autres textes sont identiques sur tous les écrans.
- « Acid-303-Loop » encore coupé : les hauteurs du rapport sont justes. Couché à 130 %, entier sur 0, 1 et 1 écran sur 16.
- Table des noms déjà coupés : 548 et 309 entrées, exactement les noms coupés aujourd'hui, tous déjà coupés dans la base. Elle ne cache aucune régression. Elle ne se resserre pas seule : un nom réparé plus tard y resterait permis.
- Tests : 1003, 0 échec, 274 sautés, dans les deux classes citées. Garde transverse : 48 classes, 754 tests, vert. Rouge : le journal dit bien 6 tests, 5 échecs, mais ne nomme que deux tests en échec ; « chacun pour son défaut » n'y est donc lisible que pour ces deux-là.
- Captures A et B regardées : aucun mot sur un nom, « Acid-303- / Loop » entier en 411 × 853 à 130 %, ligne des deux prises entière en allemand à 130 % et en français à 200 %. Les défauts anciens visibles sont ceux que le rapport cite. Allemand 752 × 336 à 200 %, vu ensuite : aucun croisement ; les mots du coin n'y montrent que « … », comme dans la base ; « Dr » et l'absence du bouton d'enregistrement sont bien dits au rapport.

## Non vérifié
- Aucun test rejoué par moi ; la suite complète (1003 tests) et la garde transverse datent d'avant le renforcement du test, seule sa classe a été rejouée depuis. Rien vu sur un vrai téléphone (l'agrandissement du texte y est moins régulier sur les Android récents).
- L'écran réellement en miroir (droite à gauche) : les captures arabes et les tests gardent le sens gauche à droite ; ce point n'est jugé que sur le code.
- Les mots avec un numéro de groupe (« · 1 ») et le mode « tenir » en gros texte : absents des mesures et des tests neufs.

Verdict : 0 bloquant, 0 grave

# C18T-64 : relecture neuve

relu : 2c4a76f2545105dde9ff123ba5f572435c578d9b

Relecteur neuf, en lecture seule, sans test joué. Il a lu le lot jusqu'à `6678b748`, dernier commit de code, et le brouillon du rapport ; ses corrections au rapport ont été reprises avant le commit `2c4a76f2`, qui n'ajoute que ce rapport.

## Constats
1. Mineur, réglé dans `6678b748` : en arabe, le nombre de pas n'était pas au bon cas après « tous les ».
2. Mineur, réglé dans `6678b748` pour l'écran : le test de la 808 ne prouvait que l'affichage du curseur ; il va maintenant jusqu'à la note demandée. L'écriture dans le projet et le son du moteur restent vérifiés par lecture.
3. Mineur, déjà là avant le lot, hors liste : « Son d'origine » dans la feuille du pad laisse le message d'erreur (`KitAndPadSheets.kt:264` et `:300`).
4. Mineur, déjà là avant le lot : l'aide de « Hauteur » dit le curseur « juste en dessous », il est au-dessus (`RhythmScreen.kt:1411` et `:1420`).
5. Mineur : `docs/DECISIONS.md:884` est en partie périmé pour les notes de la 808.
6. Rapport : quatre phrases de la partie « Tests » précisées (tests sautés, moment de la garde transverse, rouge hérité disparu).

## Vérifié
- Les 11 phrases d'acceptation, lues dans le code : 10 tenues par le lot, C18-rythme-56 par C18T-36. Reste de 232 : l'appli fermée pendant que la bibliothèque est ouverte (`AppRoot.kt`).
- DECISIONS.md:123 citée mot pour mot ; 3 clés neuves dans les 14 langues, mêmes `%s` et `%d` ; aucune clé orpheline du lot ; fichiers tous permis ; ni nom de modèle, ni secret, ni audio.

## Pas vérifié
- Les 15 rouges d'origine, le rendu des textes dans les autres langues, l'écoute de la 808, « Sur les pads » touché pendant une prise.

Verdict : 0 bloquant, 0 grave

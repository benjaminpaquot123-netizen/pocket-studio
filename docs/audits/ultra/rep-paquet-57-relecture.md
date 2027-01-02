# REP-PAQUET-57 : relecture neuve
relu : 4d740805be0d89e20c31f76781552ff8c5f097b7

Base : `804451979531b6f71fbe21fdf537d43ebb83a0fd`. Deuxième passage : suite `2d7e21e172..4d740805be` relue (deux papiers, aucun code), les trois rouges rejoués, puis les quatre classes du lot sur la branche.

## Rejeux
rouge constaté : d169d25a1bec6edec649736b31e0d3d503944221 : rejoué sur f075046a1a122868992d9f2f0ea356716522cc74 : CountWordsTest, 2 tests, 2 rouges ; everyCountHasItsFormsInEveryLanguage dit « Counts without all their forms » (pl few et many, ar two, few et many manquantes dans plurals.json) ; l'autre rouge, aCountedWordGoesThroughThePluralRule, est celui du vert suivant
rouge constaté : 6615af319bfa9ccc43318c712d1128d372a24b73 : rejoué sur d169d25a1bec6edec649736b31e0d3d503944221 : CountWordsTest, 2 tests, 1 rouge ; aCountedWordGoesThroughThePluralRule dit « LivePadsCard.kt:130: tr("Pas moins de %1$d pads : le pad %2$s a un son.") » ; everyCountHasItsFormsInEveryLanguage est passé au vert
rouge constaté : 76c7537478300fad639461dc591f1d903355d3e1 : rejoué sur 6615af319bfa9ccc43318c712d1128d372a24b73 : P20HelpLabelsTest, 13 tests, 1 rouge ; structure dit « label top_projects covers 15 % of top_record »

Vert sur la branche : CountWordsTest (2 tests), P20HelpLabelsTest (13), PieceSheetTest (3) et Coquille2SeatTest (12) donnent 30 tests, 0 rouge, 1 sauté. Le sauté est `Coquille2SeatTest#drive`, le siège, qui ne tourne qu'avec `-Phuman.dir`. Les cinq tests du lot ont bien tourné et sont verts. Rejoué sur la tête `a65cabdffec88662c384c963afc9c38ec7a8deae`, qui n'ajoute à `4d740805be` que le fichier de relecture ; le code de l'appli et les textes y sont ceux de `76c7537478`.

Non rejoués : les rouges des points 1 et 2 sur la base, et les bilans larges du rapport (630 tests, 2775 tests, garde transverse, self-test).

## Ce que j'ai vérifié
- **Point 1** : `PieceUse.label()` rend « Pad %s du Live » avec `padName(4)` = « A5 ». Le test demande « Pad A5 du Live », plus précis que « Pad 5 ». La deuxième phrase vérifiée est intacte.
- **Point 2** : `barWords` écrit « mesure mesure.temps/total » pendant la lecture. L'expression du test lit toujours le total, et la comparaison `counted == bars` est inchangée. Le temps est maintenant exigé : le test n'est pas affaibli.
- **Point 3** : les dix formes existent et leurs clés sont identiques à celles de `ProjectOpening.kt:260` et `:473`.
  - Polonais : génitif pluriel après « brakuje » pour few et many, juste.
  - Arabe : duel, pluriel de 3 à 10, singulier à l'accusatif de 11 à 99, accords des verbes et des pronoms, justes.
- **Point 4** : arguments de `trCount` dans le bon ordre (nombre `%1$d`, nom du pad `%2$s`).
  - Le singulier n'utilise que `%2$s`, ce que `trCount` accepte.
  - La phrase existe en français (la clé) et dans les 13 traductions, de sens juste. Les formes pl few « pady », many « padów » et ar two, few, many sont justes.
  - Les fichiers JSON `p_20` et `plurals` sont valides, sans clé en double.
- **Point 5** : 9 × 39 px sur 48 × 48 = 15 %, conforme au rouge rejoué. La règle neuve ajoute 60 dp au prix d'une place.
  - Elle n'interdit aucune place : aucune étiquette ne disparaît à cause d'elle.
  - Elle ne se cumule pas avec la règle des barres larges : `fits` protège déjà le milieu du bouton, et un bout de barre couvert reste sous 10 %.
  - Elle vaut pour tous les écrans et toutes les langues.
  - La limite du test (13,5 %) est inchangée.
- **Interdits** : aucun fichier interdit touché, aucun test sauté par le lot, aucune limite élargie. Aucun secret, e-mail ni audio dans les fichiers ajoutés, aucun nom de modèle dans les commits.

## Réglé depuis le premier passage
- Chemin du point 4 : il nomme maintenant la carte « Pads live », taille grisée.
- Nombre affiché : « 6, 8 ou 12 », juste.
- Cause du point 5 : juste. Le rapport dit aussi qu'un écran trop plein peut encore dépasser.
- Rapport et décision : « coûte 60 dp de plus » remplace « passe après les autres ».
- La décision cite `docs/decisions/p-20.md` et le texte qu'elle change.
- Preuves : le rapport dit que les points 1 et 2 n'ont pas de pièce jointe.

## Trouvailles
| Gravité | Fichier:ligne | Constat |
|---|---|---|
| mineur | `app/src/main/java/com/pocketstudio/app/learn/Spotlight.kt:512` | Reste : le commentaire « another place first » en dit trop. C'est un surcoût de 60 dp, pas une priorité absolue. Sans effet sur l'appli. |
| mineur | message du commit `76c7537478` | Reste : « covers no more than a corner » promet plus que le code, qui ne garantit pas la limite sur un écran plein. Le rapport et la décision disent maintenant la vérité ; réécrire l'historique n'en vaut pas la peine. |
| mineur | `docs/audits/ultra/rep-paquet-57-rapport.md`, « Chemins », 2e ligne | Déjà là au premier passage, que j'avais manqué : « Structure, prise dans une brique, compteur » n'est pas le bon écran. Le test lit le compteur sur la page Live (`live_screen`), atteinte par Pad Live, « Plus », « Briques », et son commentaire dit que ce projet n'a pas de studio. |
| mineur | `docs/audits/ultra/rep-paquet-57-rapport.md`, « Contrôles » | Reste : les bilans larges (630 tests, 2775 tests, garde, self-test) et les captures sont affirmés sans pièce jointe. |

Aucune erreur neuve dans les papiers corrigés. Aucun défaut de comportement trouvé dans le code, les textes ou les tests.

Verdict : 0 bloquant, 0 grave

# REP-PAQUET-57 : relecture neuve
relu : e96703634295b624ea1ffc53f5b753f4d6965bd3

## Deuxième passe
Suite `037f5a0216..68b59aa9cf` relue en entier : un texte hindi, une expression de test, le rapport, deux preuves.
Puis `68b59aa9cf..e967036342` relue, sans rejeu : cette relecture commitée telle quelle, la ligne « chemin: » du point 7 et F58HindiSimpleTest dans « tests: » retirés du rapport, car `scripts/bench/rapport-zone.py` n'y accepte que des tests de `app/src/test` ; le point 7 reste dans le tableau et « corrige: ». Aucun code, texte d'appli ni test touché.

### Rejeux
rouge constaté : 61b5741a8ae2018fe5beb58b6e227bc46e3b4681 : rejoué sur 037f5a02168247ac5ed0c0c9b357e12457e7a0e2 : F58HindiSimpleTest, 1 test, 1 rouge ; hindiSimpleModeSaysTheseWordsInEverydayHindi dit « 1 texts: p_25: « वॉल्यूम » in « वॉल्यूम » (le volume) »
rouge constaté : 1dd63d1bef7aa7e63f2c04352604150d791701a9 : rejoué sur 61b5741a8ae2018fe5beb58b6e227bc46e3b4681 : RepT17RetourRougesTest, 27 tests, 1 rouge ; t17_20_backFromTheLibraryGivesChangeTheSoundBack dit « T17-20 : « Changer le son » n'est plus celui du même pad (null) »

Vert sur la branche (`68b59aa9cf`) : RepT17RetourRougesTest 27 tests, 0 rouge ; F58HindiSimpleTest 1 test, 0 rouge.

### Ce que j'ai vérifié
- **Point 6, cause** : `f7f2068615` fait dire à `libraryTarget` « le pad A1 » au lieu de « le pad live 1 ». Au rouge, l'assertion d'avant (« Changer le son » est revenu) passe ; seul le nom n'est plus reconnu (`null`). C'est bien le nom, pas un défaut de l'appli.
- **Point 6, test** : une seule expression change. Elle exige maintenant la page et le numéro, donc plus que l'ancienne. La comparaison au retour n'a pas bougé ; elle refuse A10 pour A1. Dans la feuille, les deux textes de l'appli qui nomment un pad nomment celui qu'elle sert.
- **Point 7, mot** : « आवाज़ का स्तर » (niveau du son) est du hindi courant, juste après « पूर्ववत: » (« Annulé : »). La clé « le volume » n'est demandée qu'à `RhythmViewModel.kt:3531`. Le mot reste distinct de « le son » (« ध्वनि ») et n'est pas « आवाज़ » seul, écarté par `a8c00fa9b8`. Le test F58 n'a pas été touché.
- **Rapport** : parents, comptes des rouges et preuves jointes concordent avec mes rejeux. Le chemin du compteur, signalé en première passe, est corrigé. Aucun fichier de `scripts/` n'a changé dans cette passe.
- **Fichiers** : tous dans la liste permise. Aucun secret ni e-mail dans les lignes ajoutées, aucun nom de modèle dans les fichiers ni les messages de commit.

### Non rejoué
Lus seulement dans les journaux locaux de l'auteur, qui disent la même chose que le rapport : les trois essais avec l'appli modifiée (pads A2, A10, B1 : rouge chaque fois, « pad A1 » attendu), `:project-model:test` en entier (2775 tests, 0 rouge), la garde transverse (48 classes, 757 tests, verte). Self-test : ni rejoué, ni relu.

### Trouvailles
| Gravité | Fichier:ligne | Constat |
|---|---|---|
| mineur | `project-model/src/main/resources/i18n/hi/p_25.json:6` | Ailleurs en hindi, le volume se dit « आवाज़ » tout court (`mixer.json:186`, « Volume ») ; seul le message d'annulation dit « आवाज़ का स्तर ». Compréhensible, et voulu pour ne pas se lire « le son » : rien à refaire. |
| mineur | `docs/audits/ultra/rep-paquet-57-rapport.md`, « Deuxième passe » | Les essais A2, A10 et B1, le bilan de 2775 tests et la garde sont affirmés sans pièce jointe. |

## Première passe (relecteur précédent, texte gardé)
Première passe, lu : 4d740805be0d89e20c31f76781552ff8c5f097b7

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

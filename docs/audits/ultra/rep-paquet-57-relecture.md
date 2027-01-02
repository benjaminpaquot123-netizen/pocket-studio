# REP-PAQUET-57 : relecture neuve
relu : 2d7e21e172c70aa8b3e42102430ff4d2fb66d0db

Base : `804451979531b6f71fbe21fdf537d43ebb83a0fd`. Lecture seule : aucun test relancé. Les verts annoncés par le rapport ne sont donc pas revérifiés ici.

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
- **Point 5** : 9 × 39 px sur 48 × 48 = 15 %, conforme à la preuve. La règle neuve ajoute 60 dp au prix d'une place.
  - Elle n'interdit aucune place : aucune étiquette ne disparaît à cause d'elle.
  - Elle ne se cumule pas avec la règle des barres larges : `fits` protège déjà le milieu du bouton, et un bout de barre couvert reste sous 10 %.
  - Elle vaut pour tous les écrans et toutes les langues.
  - La limite du test (13,5 %) est inchangée.
- **Interdits** : aucun fichier interdit touché, aucun test sauté, aucune limite élargie. Aucun secret, e-mail ni audio dans les fichiers ajoutés, aucun nom de modèle dans les commits.
- **Preuves** : les trois rouges (points 3, 4, 5) correspondent aux tests et aux messages annoncés, avec le bon commit parent.

## Trouvailles
| Gravité | Fichier:ligne | Constat |
|---|---|---|
| mineur | `docs/audits/ultra/rep-paquet-57-rapport.md`, « Chemins », 3e ligne | Mauvais chemin pour le point 4. « Pas moins de … pads » vient de `whyGreyed`, appelée seulement par la carte « Pads live » (`LivePadsCard.kt:196`, sous « Pads : 4 6 8 12 16 »). Les pads plein écran, « Pads − 8 + », n'utilisent que `whyNotFewer` (`LivePadsFullScreen.kt:356`), une autre phrase. Un testeur qui suit ce chemin ne verra jamais le texte corrigé. |
| mineur | `docs/audits/ultra/rep-paquet-57-rapport.md`, tableau, point 4 | « le nombre vaut 6, 8, 12 ou 16 à l'écran » : 16 est impossible. La phrase ne sort que si la taille juste en dessous suffit encore (`whyNotFewer` nul), donc le nombre est 6, 8 ou 12. Sans effet sur les textes. |
| mineur | `docs/audits/ultra/rep-paquet-57-rapport.md`, « Point 5, cause » | « jamais la part couverte » est inexact. `price` comptait déjà la surface commune (`over`), mais rapportée à l'étiquette, pas au bouton voisin. C'est cette part du voisin qui manquait. |
| mineur | `Spotlight.kt:512`, `docs/decisions/rep-paquet-57.md:2`, rapport point 5 | « another place first » et « passe après les autres places » en disent trop. C'est un surcoût de 60 dp : une place libre qui coûte plus cher que cela perd encore, et `near` passe toujours avant les places plus lointaines au premier placement. Le message du commit `76c7537478` (« covers no more than a corner ») promet aussi plus que le code, qui ne garantit pas la limite sur un écran plein. |
| mineur | `docs/decisions/rep-paquet-57.md:2` | La décision ne cite pas celle qu'elle change : `docs/decisions/p-20.md:17`, « les étiquettes du « ? » ne changent pas de place […] Un autre placement a été essayé, sans gain, et retiré ». Les deux textes se contredisent sans renvoi. |
| mineur | `docs/audits/ultra/rep-paquet-57-rapport.md`, « Rouge puis vert » et « Contrôles » | « Preuves […] rejouées avant chaque correction » ne vaut que pour les points 3, 4 et 5. Aucune preuve rouge n'est jointe pour les points 1 et 2, ni aucune sortie verte pour les cinq. Les bilans (630 tests, 2775 tests, garde, self-test) et les captures sont affirmés sans pièce. |

Aucun défaut de comportement trouvé dans le code, les textes ou les tests.

Verdict : 0 bloquant, 0 grave

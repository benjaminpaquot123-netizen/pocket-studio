# Relecture C18T-09
relu : 359a0d6223274685fd5e474470edb98f8eb4859e

Lecture seule : aucun test ni compilation lancés. Les constats viennent de la lecture du code et des tests. Les numéros de ligne sont ceux de la tête relue.

## Les 13 phrases

1. C18-remix-02 : tenue. `Cuts.roomFor` compte avant de poser ; au-delà de 64, rien ne change et l'écran le dit.
2. C18-remix-01 : tenue. La coupe s'arrête toujours à 64, mais l'écran dit où et pourquoi, au premier passage comme à la demande.
3. C18-remix-109 : tenue. La boucle prend 1, 2, 4, 8, 16 ou 32 temps qui tiennent entre les voisins ; sinon rien ne bouge et l'écran le dit.
4. C18-remix-150 : tenue, sauf chanson très courte (dit dans le rapport).
5. C18-remix-06 : tenue. Le bord va sur l'aimant, sinon sur le temps, sinon sous la tête, toujours dans le bout ; sinon refus dit.
6. C18-remix-07 : tenue dans les cas courants (autre piste, « Un bout » contre bouts). Un chemin rare reste invisible (défaut 2).
7. C18-remix-03 : tenue. À 64 bouts, le refus est dit.
8. C18-remix-04 : tenue. La coupe reste dans le bout sous la tête, ou l'écran dit pourquoi non.
9. C18-remix-107 : tenue. « Enlever » lit exactement les coches montrées. Mais une coche peut apparaître seule pendant un glissement (défaut 1).
10. C18-remix-08 : tenue. Début, Fin et ligne glissée passent tous par `Cuts.trueLoops`.
11. C18-remix-05 : tenue. Dans un vide, l'écran le dit.
12. C18-remix-64 : tenue. Après ↶, les coches revenues sont celles qu'« Enlever » prend.
13. V1-158 : non tenue, non prise, et le rapport le dit. `CutF50Test#aTouchOnAPhraseChoosesItAndLightsThePads` exige bien le contraire et n'est pas dans la liste du lot. Au chef de trancher.

## Avis sur le rapport

- États : justes (12 « tenté », 1 « non pris »). Tous les tests nommés existent.
- Fichiers : tous dans la liste permise. Les deux dossiers `i18n/` s'expliquent par le commit des zones. `RemixLeftThumbSeatTest` est bien inchangé au total.
- Bases : `origin/eq/paquet-47`, telle que connue de cette machine, est toujours à ad557a3e.
- Restes : ceux que j'ai pu recouper dans le code sont vrais. Il manque les défauts 1 et 2 ci-dessous.
- Deux inexactitudes : une preuve de C18-remix-08 ne prouve rien (défaut 3), et « chacun des messages » n'en liste que cinq sur six (défaut 4).
- Non constaté : les résultats annoncés (56 classes, 424 classes, garde transverse, captures regardées) et les rouges avant correction. L'historique montre seulement des commits « rouge » puis « vert » dans le bon ordre.
- Traductions : les 14 langues ont les six textes, avec les bons emplacements de nombres. Je n'y ai pas vu de contresens.

## Défauts

1. **gêne** : `CutModel.kt:636` et `:322`, `moveTo` et `keepChoice` : glisser une ligne peut cocher le bout voisin pour de bon, et « Enlever » le prend désormais.
   Scénario : bout A de 0 à 8 temps, coché ; bout B de 8 à 9 temps, non coché. Je glisse la ligne commune jusqu'au temps 5 : B devient fait surtout de l'ancien A, il se coche. Je ramène la ligne au temps 8 sans lever le doigt : B reste coché. « Enlever » retire A et B. Avant ce lot, B ne partait pas. La coche se voit et ↶ rend les bouts. La coche qui déborde existait déjà ; c'est son effet sur « Enlever » qui est neuf. Piste : calculer les coches du glissement depuis celles du départ. Absent du rapport.
2. **détail** : `CutModel.kt:661`, `undo` : un chemin rare où ↶ défait sans que rien ne bouge à l'écran.
   Scénario : dans « Un bout », je déplace « Début » de la batterie ; je passe en « Mesures », je vais sur la voix, je reviens à « Un bout », puis je retourne sur la batterie : elle montre le passage de la voix, qui suit. ↶ remet l'ancien bout de la batterie, caché dessous ; l'écran garde le passage de la voix. Déduit du code, pas joué. Absent du rapport.
3. **détail** : `C18t09CutModelTest.kt:160`, `aLoopShortenedByANewAutoCutNoLongerSaysLoop` : ce test ne prouve pas la correction. `Cuts.replaceIn` retirait déjà la marque « boucle » d'un bout raccourci avant le lot (`copy(end = from, loop = false)` à la base) : il devait donc être vert d'emblée. Son commentaire (« unless whole beats are left ») est faux aussi : la marque part toujours. C18-remix-08 garde une vraie preuve : `aLoopWhoseEndIsMovedOffTheBeatNoLongerSaysLoop`.
4. **détail** : `docs/audits/ultra/c18t-09-rapport.md:62` : « chacun des messages » est suivi de cinq messages ; il en existe six. Celui de la boucle sans place n'a ni capture annoncée ni test.
5. **détail** : `C18t09CutToolsTest.kt:101,182,194,203,212,222` : plusieurs tests acceptent n'importe quel message (`|| said()`), donc un mauvais texte passerait. Déjà dit dans le rapport.

Les restes déjà écrits dans le rapport (menu qui change tout seul après un refus tardif, menu décalé après ↶, « Coupé jusqu'à … » à tort sur 64 bouts faits à la main) sont au plus des gênes ou des détails ; aucun ne perd de bout sans ↶.

Verdict : 0 bloquant, 0 grave

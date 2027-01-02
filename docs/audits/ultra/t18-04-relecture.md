# T18-04 : relecture neuve

relu : 38e2c4f19028fd0c1e63303228530b9c3cb1a7e4

Quatre relectures par des sous-agents neufs, en lecture seule. Aucun code changé après la troisième ; la quatrième a relu l'état final, rapport et décisions en main.

## Constats de la quatrième relecture (non dits au rapport, laissés)

- `RvmRecordNotes.kt:22` (`spreadMelody`) avec `RvmMelodyTrack.kt:46`, gêne, neuf : la prise écrite à huit pistes dans la « Mélodie » vide ne joue que dans la partie enregistrée. `spreadMelody` ne connaît que la piste nommée « Ma mélodie » ; ce fichier est interdit au lot.
- `RvmMelodyTrack.kt:46`, gêne, neuf : après cette première prise gardée, la piste n'est plus vide, et le ● suivant est refusé à huit pistes. « Refaire » marche. C'est la règle « jamais une prise sur des notes déjà là ».
- `RvmMelodyTrack.kt:46`, détail, neuf : le test de piste vide ne regarde pas les notes cachées par une boucle raccourcie. Aucune perte vue.

## Constats des relectures précédentes

- Première (`0e2774a85d..a4ee67ce44`) : 0 bloquant, 0 grave, trois gênes ; deux réparées (« Annuler » d'une version en bas d'une longue liste, « Enregistrer » d'une piste ajoutée), la troisième (S06, quatre refus au plus) demande `RvmRecordNotes.kt`, interdit : lignes voulues au rapport.
- Deuxième (`49aec48d94`) : 1 grave, « Arrêter et garder » sortait de l'écran quand la prise crée sa piste. Réparé dans c9e5b76b2b, test rouge puis vert, avec deux gênes.
- Troisième (`c9e5b76b2b`) : 0 bloquant, 0 grave ; une gêne étroite (V2-066) et des détails, portés au rapport.

## Non vérifié par la relecture

Rien n'a été lancé par les relecteurs ; captures, qualité des traductions, rendu réel en arabe et en grands caractères non jugés par la quatrième.

## Relecture neuve pour le paquet 53 (2026-12-29)
Relecture d'un sous-agent neuf, par lecture seule (aucun test joué). Tête relue `38e2c4f190` ; depuis `d9cca44856`, seul le rapport a changé.
- Rapport vrai et complet : les 333 fichiers des commits propres sont couverts ; les 11 classes et les méthodes nommées existent, 47 `@Test` T1804.
- Textes : 18 zones déclarées une fois, 14 langues, JSON valide ; `t18_04.json` a les mêmes 9 clés partout, aucun français oublié.
- Petit : `RvmPerformance.kt:342`, `undo()` ne fait rien pendant une prise au micro, mais après une version supprimée le message dit quand même « Prise annulée… » (lu dans le code, cas non vérifié à l'écran).
- Petit : la « Base » du rapport ne nomme pas C18T-89 (`8b1f09e879`), fusionné avant le premier commit du lot. Le lot entre après 91B et 89.
- Déjà écrit : `I18nCatalogTest#noTranslationIsLeftUnused`, rouge hérité ; C18-rythme-S06 corrigé en partie.

Verdict : 0 bloquant, 0 grave

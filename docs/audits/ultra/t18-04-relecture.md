# T18-04 : relecture neuve

relu : d9cca448567fce56b293bfd9de9256f9922532fc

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

Verdict : 0 bloquant, 0 grave

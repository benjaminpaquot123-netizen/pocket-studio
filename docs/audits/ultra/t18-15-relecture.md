# T18-15 : relecture neuve

relu : 30c2e93cacb77115f06e5e5197f5002b9b3b9de4

Code relu jusqu'à b1d634a3db ; depuis, seuls le rapport, les décisions et cette relecture ont changé. Textes relus jusqu'à b5d2840e3b ; 4ded90f2d2 y ajoute une seule ligne au rapport, mot pour mot celle du relecteur, et le compte des passages.
Méthode : un sous-agent qui n'a pas écrit le lot, par lecture seule du code et des tests, sans rien lancer. Trois passages : le lot (6552290d0b à 88af8f7793), les retouches (jusqu'à 503fbd672d), la dernière retouche (jusqu'à b1d634a3db).

## Premier passage : sept constats
| N° | Constat | Gravité | Suite |
|---|---|---|---|
| 1 | Un bouton MIDI appris, puis réappuyé, ne faisait rien si l'appli s'en servait déjà | gêne | levé, avec test |
| 2 | L'apprentissage des 8 potards n'entendait pas ces boutons | gêne | levé, avec test |
| 3 | La réponse d'une piste passait sous une autre (question ouverte ou annulée, 16 pads pris) | gêne | levé, avec tests |
| 4 | Mots de l'atelier différents en japonais et en chinois | détail | levé |
| 5 | La liste des pads joués était refaite à chaque dessin de l'écran | détail | levé |
| 6 et 7 | Limites écrites au rapport | détail | laissés |

## Deuxième passage : retouches
- A, gêne : pendant le chargement de la chanson, l'ancienne réponse restait sous la nouvelle piste. Levé en partie : cette variante est levée (b1d634a3db) ; le double envoi rapide reste, gêne : il demande un fichier d'un autre lot.
- B, détail : un envoi refusé fait partir la carte du son précédent. Laissé, écrit au rapport.
- C, détail : l'ancien réglage d'un bouton réappris part sans être annoncé ; après « Annuler », ou dans un autre morceau qui utilise ce bouton, l'ancien réglage gagne. Laissé, écrit au rapport.
- D, détail, rare : pédale apprise en la relâchant pendant une prise. Laissé, écrit au rapport.

## Troisième passage : dernière retouche
Variante levée, aucune régression trouvée. Le test imite la lecture en cours ; il ne vérifie ni l'arrivée du second son après elle, ni « Chargement des pistes… », ni une lecture qui échoue.

## Quatrième passage : les textes
Sept retouches de texte demandées (base de la branche, limites dites en entier), toutes faites ; aucune phrase fausse trouvée ensuite.

Pas vérifié : aucun test lancé par le relecteur, ni écran réel, ni clavier MIDI, ni « Nouveau morceau » de bout en bout.

## Relais du paquet 56 (relecture neuve de la fusion)

Un sous-agent neuf, en lecture seule, a relu les deux fusions 74a1f8a648 (T18-12 et `eq/paquet-56` dans ce lot) et c47b1e1e93 (T18-18) : rien de perdu. Dans `AppRootMidi.kt`, seul conflit résolu à la main, les deux blocs sont gardés entiers. La fusion 0724507299 n'apporte ensuite qu'une ligne du rapport de T18-18, relue par le même. Compilation et tests : non joués par le relecteur.

Depuis le code relu et testé (0724507299, 150 tests, 0 rouge), les deux dernières fusions n'apportent que les papiers de T18-12 et de T18-18, relus chacun dans leur lot : aucun fichier hors de `docs/` ne change.

Verdict : 0 bloquant, 0 grave

# T18-15 : relecture neuve

relu : b1d634a3db

Méthode : un sous-agent qui n'a pas écrit le lot, par lecture seule du code et des tests, sans rien lancer. Trois passages : le lot (6552290d0b à 88af8f7793), les retouches (jusqu'à 503fbd672d), la dernière retouche (jusqu'à b1d634a3db).

## Premier passage : sept constats
| N° | Constat | Gravité | Suite |
|---|---|---|---|
| 1 | Un bouton MIDI appris, puis réappuyé, ne faisait rien si l'appli s'en servait déjà | gêne | levé, avec test |
| 2 | L'apprentissage des 8 potards n'entendait pas ces boutons | gêne | levé, avec test |
| 3 | La réponse d'une piste passait sous une autre (question ouverte ou annulée, 16 pads pris) | gêne | levé, avec tests |
| 4 | Mots de l'atelier différents en japonais et en chinois | détail | levé |
| 5 | La liste des pads joués était refaite à chaque dessin de l'écran | détail | levé |
| 6 et 7 | Limites déjà écrites au rapport | détail | laissés |

## Deuxième passage : retouches
- A, gêne : pendant le chargement de la chanson, l'ancienne réponse restait sous la nouvelle piste. Levé (b1d634a3db). Le double envoi rapide reste : il demande un fichier d'un autre lot.
- B, détail : un envoi refusé fait partir la carte du son précédent. Laissé, écrit au rapport.
- C, détail : l'ancien réglage d'un bouton réappris part sans être annoncé. Laissé, écrit au rapport.
- D, détail, rare : pédale apprise en la relâchant pendant une prise. Laissé, écrit au rapport.

## Troisième passage : dernière retouche
Variante levée, aucune régression trouvée. Le test imite la lecture en cours ; il ne vérifie pas l'arrivée du second son après elle.

Pas vérifié : aucun test lancé par le relecteur, ni écran réel, ni clavier MIDI, ni « Nouveau morceau » de bout en bout.

Verdict : 0 bloquant, 0 grave

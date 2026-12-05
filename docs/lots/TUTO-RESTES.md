# Lot TUTO-RESTES (correcteur, branche eq/tuto-restes)

| Défaut | État | Preuve |
|---|---|---|
| S-g18 : notes à poser visibles en arrivant dans le piano roll | tenté | ca02387d rouge, 814a6a3c vert, `TutoRestesRollRefocusTest` |
| S-g21 : pastille de volume à la cible du style | bloqué | le style vient de RhythmViewModel / AppRoot (interdits) ; porté aussi par UI-RESTES |
| Techno : 16 graves du tuto-sweep (ch. 3 clap) | tenté, 16 → 4 | cause 1 (12 cas) : « Déplier » survivait au choix du même chapitre dans « Chapitres » ; 82c6c779 rouge, 2b7f12a7 vert, `TutoRestesSqueezeAgainTest`. Cause 2 (4 cas, phone360 200 % Pro, ar/de/fr/ja, déjà comptés) : le panneau est à sa ligne compacte, mais la tête de l'écran Batterie (onglets, « Partie », ligne du tuto) occupe la place au-dessus des cases : RhythmScreen, interdit |
| Phonk : carte pad = tuto | tenté | 76394c92 rouge, ccd582c0 vert, `TutoRestesGuideWordsTest` |
| Grime : « Petite pièce » propre au grime | tenté | idem |
| EN : une seule formulation (« icy and tight ») | tenté | idem |
| Rejeu t9-d02-cases-grille stable 3 fois | fait (verdict stable : échec 3/3) | cause hors liste : cases de la ligne Tom coupées par le défilement de l'écran Batterie (RhythmScreen, interdit) |

Sweep après le lot : 0 chapitre bloqué, validation 0, texte 0, graves 4 (tous déjà dans les 16), 0 grave neuf.

Relecture neuve (sous-agent) : rien de grave. Restes : `refocusAfterFold` peut rester armé si le panneau ne bouge pas (un saut de plus du piano roll) ; `en/model.json` garde « icy and square » pour le lead chiptune (fichier hors liste) ; l'ancien texte phonk « sous la cloche » reste dans `model.json` (hors liste).

# Lot A « cœur » (base 631d1934)

| Défaut | Cause | Rouge | Vert | État |
|---|---|---|---|---|
| CMA-85 : une prise choisie ne se lance pas seule, les boutons ne bougent pas | Déjà corrigé avant ce lot : `Zone4Round3Test.aTakeTouchedIsChosenNotPlayed` (remplace l'ancien `Zone4Round3Test.aTakeTouchedIsHeardAlone`) et `F19TakePickerTest.choosingATakeMovesNoChip`, verts sur la base | — | — | déjà fait |
| SONS-77 : une prise micro annulée ne laisse aucune piste vide | La piste faite par ● restait quand la prise ne démarrait jamais (moteur absent, micro refusé) ou ne donnait rien (trop courte, silence, perdue) : seul « Annuler » la retirait | 9e858dd4 | 9027ecc6 | tenté |
| LP-60 (grave) : la case du Live d'une prise de pads n'est pas vide | `cellHasContent` (Live.kt) ignorait tout clip de morceau (`song = true`) ; la forme d'onde dans Structure est déjà gardée par `PadsLiveTakeShownTest` (lot C03). Désormais la case des parties que la prise recouvre la montre | 738d87bd | dfa258b6 | tenté |
| DIALOG-80 : ambiance joyeuse, gamme annoncée et clavier assortis | Le texte du guide « Ici, La mineur. » est écrit en dur dans `project-model/.../model/learn/SoundGlossary.kt:85` (hors fiche) ; le clavier suit déjà la tonalité joyeuse (Majeur ou Dorien selon le style) | — | — | bloqué : besoin de `model/learn/SoundGlossary.kt` |
| SONS-21 (grave) : la 303 part de la note de la tonalité (F, A) | `WizardAcid.generateFor` gardait la racine de la ligne et ne calait que les notes ; « Génère » met maintenant la racine sur la note de la tonalité la plus proche (pas verrouillés gardant leur hauteur). Remplace l'ancienne assertion de `MusicTheoryTest.theAcidTabGeneratesInTheSongsKey` (« la racine ne bouge pas, le pas verrouillé est identique ») | e328fcce | 4e2a4b3d | tenté |
| CMA-39 (grave) : ma mélodie joue le son choisi (Marimba) | Déjà corrigé par C02 (DIALOG-131) : `LotACma39Test` (FR et HI) vert d'emblée | — | 8b5436fe (preuve) | déjà fait |

Relecture neuve : corrigé la piste laissée quand le micro ne s'ouvre pas, la course d'un second ● sur la même piste, le décalage (`offsetMs`) dans la case du Live, et la hauteur des pas verrouillés hors de l'octave -1..2. Reste, hors fiche (`LiveCells.kt`) : vider une case de pads recouverte par une prise efface toute la prise (annulable), copier la case copie toute la prise, et enregistrer sur une case recouverte est refusé.

# Tour 10 — lot T10-PLACE partie 2 (tablette, Retour du synthé, turc)

Branche `eq/tour-10-place2`, base b0da8361 (eq/paquet-ecrans). Rouge a9bab39a, vert 83d9d861. Tests `*Tour10Place2Test*`.

## Fait (tenté jusqu'au constat d'un testeur)
- MISC-24 « En turc, "Tuner" est traduit. » Cause : `tr/audio.json` et `tr/tools.json` gardaient « Tuner » pour la clé « Accordeur ». Maintenant « Akort cihazı ». Preuve : `theTunerIsSaidInTurkish`. Reste : `tr/song.json` (autre phrase, « Tuner mikrofonu dinler… ») garde le mot, hors de la clé du défaut.
- F131 « Dans le synthé, Retour ferme d'abord la vue Notes ouverte avant de quitter l'écran. » Cause : aucun BackHandler pour `showNotes` dans `SynthScreen`. Preuve : `backClosesTheNotesViewFirst` (1er Retour : Clavier sélectionné, écran gardé ; 2e : sortie).
- T8 « Sur tablette, les tranches du mixeur occupent la largeur. » Cause : tranches à largeur fixe serrées à gauche (`Console.kt`). Maintenant elles grandissent jusqu'à 160 dp et se répartissent quand elles tiennent, défilent sinon (téléphone inchangé). Preuve : `theStripsSpanTheConsoleOnATablet` (1280 dp paysage, > 80 % de la largeur).
- T10, partie accordeur « En paysage sur tablette, l'accordeur occupe l'écran. » Cause : la carte restait collée en haut d'une page vide. Maintenant centrée dans la hauteur en paysage (toujours défilable), inchangée en portrait. Preuve : `theTunerIsCentredLyingDownOnATablet`.
- Captures regardées (tablette 1280×800 et téléphone 400 dp, police 160 %) : mixeur réparti sur toute la largeur, accordeur centré ; téléphone identique à avant.

## Non reproduit
- mo30, Plaits « Le curseur Déclin a une seule poignée » : pas dans l'appli. Le cadre de la capture (`ScreenshotTest.kt:2268`, 1500 dp) est plus court que le panneau, d'où les poignées tassées. Preuve : `eachPlaitsSliderHasItsOwnLine` (vert sans changement : une ligne par curseur, dans l'ordre).
- T10, partie Instruments réels : la carte n'est montrée que dans des listes qui défilent (`AppRoot.kt:4818`, `InstrumentPanel.kt:113`) ; la capture l'isole dans un montage de test (`ScreenshotTest.kt:985`).

## Bloqué (hors de ma liste de fichiers)
- Défaut 1, mo30 « La feuille "Coup 9" descend jusqu'en bas » : le menu est dans `rhythm/RhythmScreen.kt:1153-1175`.
- Défaut 4, T13 « "Effets →" se lit en entier » : le bouton est dans `synth/TrackBar.kt:280-289`.
- Défaut 5, A4-L6 « "Changer le son" tient sur une ligne » : le bouton du mode simple est dans `AppSpaces.kt:574-591`.

## Captures de référence à réenregistrer
- `tuner` (paysage seulement s'il y en a), les captures tablette du mixeur.

## Selftest et relecture
- `scripts/bench/selftest.sh` vert sur 18968133 (code final) : 379 verts, 0 rouge, 0 en quarantaine, 163 sautés connus.
- Relecture neuve à l'aveugle, deux graves corrigés (18968133) :
  - Mixeur : un arrondi au pixel pouvait faire apparaître puis disparaître l'onglet « plus de pistes » en boucle. Maintenant largeur en dp entiers moins 1, et élargissement seulement à partir de 600 dp (téléphone inchangé, test `aPhoneKeepsItsStrips`).
  - Synthé : sous une couche plein écran (frise, guide, étiquettes d'aide), le Retour était pris par le synthé caché. Ajout de `SynthScreen(backOn = …)` (test `aCoveredSynthLeavesBackAlone`). **Bloqué : `AppRoot.kt` doit passer `backOn = !showTimeline && !guideOpen && guideSpot == null && !helpLabels`** (fichier interdit) ; tant que ce n'est pas fait, ce cas reste possible.
- Mineur laissé : l'accordeur se centre en paysage aussi sur téléphone (sans effet quand le contenu dépasse la page, il défile).

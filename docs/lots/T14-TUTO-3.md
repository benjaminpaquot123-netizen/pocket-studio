# T14-TUTO-3 : textes, Bravo entier, effets du master, bouton Son (tour 14)

Branche `eq/t14-tuto-3`, partie de `origin/eq/t14-tuto-2` avec l'intégration du moment. Rouge puis vert pour chaque défaut.

## Fait (test ciblé rouge puis vert)
- **130 % « Bravo »** : la carte de fin de chapitre montre « Bravo » entier (T14Tuto3BravoWholeTest).
- **« projet »** : le tuto ne dit plus « projet » (« Recommencer le tuto (nouveau morceau vide) »), dans les 14 langues (T14Tuto3TextsTest.tutorialNeverSaysProject). Le retour nomme le mode Simple : « Revenir en Simple » (wayBackNamesTheSimpleMode).
- **N34** « Y aller » sur une étape d'effet du master déplie les « Effets » de la carte master (TutoHints.masterEffects, MixerScreen ; T14Tuto3MasterEffectsTest).
- **Synthwave hat_vel** : le texte nomme les cases du temps (1, 5, 9, 13), dans les 14 langues (synthwaveHatVelocityNamesTheBeatCells).
- **N29** : le bouton « ♪ Son » de la piste allumée est montré entier, la rangée défile jusqu'à lui (TrackBar.revealEnd ; T14Tuto3SoundWholeTest).
- **N31** ar : plus de « (Tempo) », Dorian, Phrygian, Streaming, Distortion, « أو Live », « ♯m » ; de : Distortion → Verzerrung ; es : « a B♭ para » → « a Si♭ para » (noEnglishWordInArabicGermanSpanish).

## Restes (avec raison)
- **N26** « 1 → » de la grille en arabe : dessiné dans RhythmScreen.kt:834 (interdit, lot RESTES-A).
- **N15** titres de chapitre arabes : déjà distincts dans ar/guide.json ; le décalage vu vient des étiquettes des pads afrobeats (RhythmScreen, noms de kit, interdits).
- **N27** « + المسار » : entier une fois la rangée défilée (TrackAddWholeTest, tour 9 F134). La flèche est une icône AutoMirrored (elle pointe à gauche en arabe) ; le banc (IconShapes.kt) la nomme « → » quel que soit son sens : artefact du banc.
- **N31, mots gardés** : es « kick » (le pad s'appelle Kick), accords B♭9 (symboles), de « Auto (Stil) », « Rolls », « ×2 », ar badges FX/L/R (RhythmScreen), noms de styles en lettres latines (Boom bap), es Envío/Corte/pad de percusión/Copiar : mots justes ou hors fichiers permis.

## Tests de fin
- project-model : I18nCatalogTest, *Tuto*, T14Tuto3TextsTest : verts.
- app : T14Tuto3* (Bravo, effets du master, bouton Son), TrackAddWholeTest, Lot6UiTrackBarMoreTest, com.pocketstudio.app.tuto.* : verts.
- tuto-sweep.sh : validation 0 ligne, texte 0 ligne, écran 25 lignes, toutes techno ch. 3 (banc/amenée-ratée 9, finition/texte-coupé 16 : textes de la grille rythme sous la carte, RhythmScreen interdit) : 0 chapitre bloqué, 0 grave neuf.
- selftest.sh : vert (382 verts, 0 rouge, 166 sautés).
- Relecture neuve (sous-agent) : rien de grave ; écriture inutile de la cible de défilement corrigée (dernier commit). Restes mineurs : le lien TutoPanel → masterEffects n'a pas de test à lui (le pliage du Mix en a un) ; deux TutoPanel à la fois effaceraient l'indice au premier démontage (cas non rencontré).

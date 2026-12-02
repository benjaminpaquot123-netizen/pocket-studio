# Tour 12 : sièges (code testé 0377e9403)

Code testé 0377e9403 (ccr-80af1a1b-mn0wec). Les têtes de banc notées dans les dossiers (52fb59fa, b1f4e027) n'ajoutent que `docs/` à 0377e9403 : l'appli jouée est bien 0377e9403.
Selftest vert avant chaque lot : A 338 verts (relancé une fois, voir « Méthode »), B 320 verts, 0 rouge, 104 sautés. 5 sièges, un par niveau. Dossiers : `docs/audits/ultra/sieges/tour-12-sieges/lot{A,B}/`. Rejouer un siège : `scripts/human-replay.sh <dossier du siège>` puis lire `journal.txt` au geste noté (#n).

## Oracle par niveau

| Niveau | Siège | Réglages | Tuto | Oracle |
|---|---|---|---|---|
| 0 curieux | Aa | fr, téléphone, Simple | pop Facile | atteint : 15/15, Bravo, 153 gestes |
| 1 débutant motivé | Ab | fr, tablette 8", Simple | reggaeton Facile | atteint : 15/15, Bravo, 177 gestes |
| 2 moyen | Ac | **en**, téléphone, Pro | dubstep Pro | **partiel** : 16/17, pas de Bravo (étape hi-hat du chap. 4 jamais validée), 249 gestes |
| 3 confirmé | Ad | fr, police 130, Pro | trance Pro | atteint : 14/14, Bravo, 207 gestes |
| 4 pro | Ba | fr, téléphone, Pro | drill Pro + export | atteint : 16/16, Bravo (écran 209), export WAV puis pistes séparées ; P059, P061, P099, P100 tenues |

Aucun fichier écrit hors des sièges (incidents-lot vides).

## Défauts neufs

### Bloquants (0)

### Graves (4)
1. **Ac chap. 4, hi-hat « soft little hit » (en, dubstep Pro).** « Quand je pose les coups doux comme le dit la consigne, l'étape est validée, et le texte dit quelle force donner. » Aujourd'hui le texte ne dit pas la force ; « Show me » montre 60 % / 35 % ; l'étape n'est jamais validée et le Bravo final est perdu ; « 2 steps left » n'en liste que 2 sur 3. Rejouer : lotA/c, chap. 4, gestes autour de « soft ». Fichier probable : `M/tuto/` (étape et validation dubstep), `I/*.json` (texte en), `M/StyleRecipes.kt`.
2. **Ab #152, reggaeton chap. 12 : « 3 cases juste avant le dernier temps ».** « Les 3 cases juste avant le 4e temps valident l'étape. » Aujourd'hui seuls les pas 11-12-13 valident (le 4e temps compris) ; contourné en 18 gestes. Rejouer : lotA/b #134 à #152. Fichier probable : `M/tuto/` (cible de l'étape) ou texte `I/fr.json`.
3. **Ba #151, drill : roulement ×4 « sur le dernier coup » du Charley (Pré-refrain, dernière mesure).** « Le roulement posé sur le dernier coup joué valide l'étape. » Aujourd'hui seule la dernière case (vide) valide ; on ne le découvre que par Montre-moi. Rejouer : lotB/a #145 à #151. Fichier probable : `M/tuto/` (étape roulement), `A/rhythm/RhythmScreen.kt`.
4. **Ad #193, Mix (police 130, Pro) : faire défiler la page.** « Faire défiler le Mix ne bouge aucun fader. » Aujourd'hui le défilement fait tomber le fader Basse à −∞ dB (rattrapé par ↶). Rejouer : lotA/d #190 à #193. Fichier probable : `A/mixer/MixerScreen.kt`, `SimpleMix.kt`.

### Gênes (23)
1. Ad #190 : « Je dessine la courbe d'automation sans que la page défile. » Zone de dessin sous la carte, le trait fait défiler. `A/mixer/AutomationCard.kt`, `AutomateSheet.kt`.
2. Noms de pads : « Le tuto nomme le pad comme l'écran. » Ac « percussion » pour Rim ; Ba « Kick studio » pour Kick FX, et Rim FX ; Ab « timbales » pour Bord de caisse ; Ad rangée Ride sans nom. `I/*.json`, `M/SoundLibrary.kt`.
3. Longueurs annoncées : « La longueur dite par le tuto est celle de la partie. » Ad Montée 4 mesures (8 en vrai) ; Ba Intro « 4 mes. » (8). `M/StyleRecipes.kt`, `I/fr.json`.
4. Message d'étape passée qui reste ou cache la consigne (Aa #112, Ba #24, Ad #25) : « La nouvelle consigne remplace le message précédent. » `A/tuto/`.
5. Deux consignes à la fois (Ab #31, Aa #157 au Mix, Ad #100 deux boutons Copier) : « Une seule chose à faire est montrée. » `A/tuto/`.
6. Ab #146 : « Au chap. 12 les cases à poser sont en pointillé. » Aucune. `A/rhythm/RhythmScreen.kt`, `M/tuto/`.
7. Ab #53 : « Remplir » et « tout » séparés sur deux lignes. « Le bouton se lit d'un bloc. » `A/rhythm/RhythmScreen.kt`.
8. Ab #16 : la feuille Tonalité cache la carte du tuto. « Je vois la consigne pendant que je choisis la tonalité. » `A/session/SessionScreen.kt`, `A/tuto/`.
9. Ab #130 : le plan finit par « Intro » au lieu de « Fin ». « Le plan du morceau finit par la Fin. » `A/session/PartSheet.kt`, `M/StyleRecipes.kt`.
10. Ab #61 : ↶ change de place sur la tablette (onglet Clavier). « Le bouton Annuler reste au même endroit. » `A/synth/PianoRoll.kt`.
11. Ac : badge FX du Mix inerte. « Toucher FX ouvre les effets de la piste. » `A/mixer/MixerScreen.kt`, `EffectsPanel.kt`.
12. Ac : légende qui chevauche le texte de la carte. `A/tuto/`.
13. Ac : Break décrit différemment aux chap. 10 et 11. « Le tuto décrit le Break pareil partout. » `I/en.json`.
14. Ac : « Passed » caché quand la carte est repliée. « Je vois qu'une étape est passée même carte repliée. » `A/tuto/`.
15. Ac mots anglais faux : tonic/Key, In time/Quantize, part C/Build-up, reverb send, unité de Cutoff. « Le tuto anglais emploie les mots de l'écran. » `I/en.json`.
16. Ad #20 : consigne de la grille d'accords au chap. 2 alors qu'elle n'arrive qu'au chap. 4. `M/tuto/`, `I/fr.json`.
17. Ad #116 : « Lead trance » devient « Synthé ». « Le nom de l'instrument reste celui du tuto. » `M/SoundLibrary.kt`, `M/SoundPacks.kt`.
18. Aa #87 : 3 notes en pointillé hors de l'écran (« Touche ici » sauve). « Les notes à poser sont visibles en arrivant. » `A/synth/PianoRoll.kt`.
19. Ba #229 : pistes séparées, 4 fichiers d'instruments pour 6 pistes, noms « synthe », « piste2-accords », « piste3-m-lodie ». « Une piste = un fichier au nom lisible et accentué. » `A/rhythm/StemExports.kt`, `A/export/ExportService.kt`.
20. Ba #223 : les bits passent seuls de 24 à 32 flottants pour les pistes séparées, la ligne Bits disparaît. « Le format choisi reste affiché et gardé. » `A/export/ExportOptions.kt`.
21. Ba #197 : texte « −8,5 LUFS » à côté du bouton « −9 LUFS ». « Le texte et le bouton disent la même valeur. » `A/mixer/MasterLoudness.kt`.
22. Ba #134 : Pré-refrain « sans kick ni 808 » qui retire aussi les Accords. « Le tuto retire ce qu'il dit, rien d'autre. » `M/StyleRecipes.kt`, `M/tuto/`.
23. Ac : « Bar 1/2 » et légendes en anglais coupées en mode Pro téléphone (neuf en en ; le fr est connu). `A/tuto/`.

## Revus, toujours là (connus T11 ou lots en cours, non recomptés)
- Écrans qui bougent sous le doigt (Ad #93 env. 120 px, Ba #64 env. 50 px).
- Montre-moi qui allume 4 cases (Ab #149).
- Kit sans message ou à télécharger (Aa #8, Ab #8, P055).
- Copier non dit (Aa #92, Ba).
- Chapitres sans Bravo (Aa #52).
- Textes coupés : « Écouter mon morc… », Ab « Mesure », Aa #162.
- Export qui renomme (« Mon projet 1 », « My project 1 »).
- Acid 303 (Ad #177, T11-APP G6-2).
- P026 double toucher sur Dirt (Ac).
- « Y aller » qui ne mène pas au bon endroit (Ba #169, envoi réverbe de la caisse claire, proche de B2, lot T11-TUTO).
- Robot : techno chap. 3, grille cachée.

## Robot et écoute
- `scripts/bench/tuto-sweep.sh` : **0 chapitre bloqué** (validation 0 ligne, texte 0 ligne). Écran : 16 graves, tous connus (techno chap. 3 : grille cachée 15, consigne dépliée qui cache la grille 1 ; ar 4, hi 4, fr 3, ja 3, de 2). Textes coupés 9 (T11 : 10). Amenée ratée du banc 9. Détail : `docs/audits/ultra/sieges/tour-12-sieges/robot/`.
- `scripts/live-bench.sh` drill (le morceau du tuto fini par le siège pro) : 0 alerte, niveau −20,8 à −9,9 dBFS, courbe min 0,62, basse au téléphone −8,8 / −6,1 dB. Détail : `robot/live-drill.md`.

## Méthode (écarts)
- Selftest A rouge une première fois : un commit pendant qu'il tournait avait changé le HEAD. Relancé sans commiter, vert. Règle : aucun commit pendant un selftest.
- Sièges Ab et Ac : leurs sous-agents ont aussi utilisé Read et Bash en dehors de `human-act`. Leurs constats restent vus à l'écran, mais à recouper au rejeu. Ba n'a utilisé que `human-act`.
- live-bench : les sous-modules du moteur n'étaient pas initialisés sur la machine (`git submodule update --init` fait avant l'écoute).

## Verdict
BenStudio Test : NON GO tant que les 4 graves ne sont pas corrigés. Le grave 1 coûte le Bravo final au siège moyen anglais. Aucun bloquant, et 4 sièges sur 5 vont jusqu'au Bravo.

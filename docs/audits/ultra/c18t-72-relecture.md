relu : 77f2fa6ceb9efe9fd8d8f18a50db16fade2ebf95

# Relecture neuve du lot C18T-72

## Ce qui a été relu

- Le code et les tests du lot, `f1a4dcbd2..8fc8e34ac` : `PadSamples.kt`, `StemExports.kt`, `C18t72DemoFittedTest`, `C18t72KitSoundTest`, `C18t72StemFilesTest`. Le code n'a pas changé entre `8fc8e34ac` et la tête relue : seuls le rapport et les décisions s'y ajoutent.
- Les appelants, par recherche et par tranches : `RhythmViewModel.kt`, `Automation.kt`, `Scenes.kt`, `SongTimeline.kt`, `AudioTracks.kt`, `WavExporter.kt`, `Engine.cpp`, `Engine.h`.
- Trois passages, en lecture seule : le lot, la correction de deux graves, puis les papiers.

Pas vérifié :
- aucun test ni compilation lancé par la relecture : les nombres de tests, les rouges et les verts du rapport ne sont pas rejoués ;
- aucun rendu ni aucune écoute, rien sur un téléphone ;
- le traitement du son des effets live (leur silence à la valeur 0) n'a pas été lu.

## Par défaut

« Tenu » veut dire : tenu à la lecture du code. Un testeur neuf doit encore le constater.

- C18-rythme-94 (grave) : tenu. `PadSamples.kt:97-101` et `:128-131`. Un son neuf qui attend d'être posé n'est plus fermé par le ménage. Les kits du tuto, des packs et du Live passent par ce chemin.
- C18-rythme-210 (gêne) : tenu. `StemExports.kt:69`. Une prise a un fichier selon la même règle que le moteur (`audioPlays`). Aucune piste audible perdue trouvée.
- C18-rythme-228 (gêne) : tenu. `StemExports.kt:144-145`. La piste d'instrument gelée n'est plus dans la liste des pistes sans fichier.
- C18-rythme-462 (gêne) : tenu. `PadSamples.kt:164-188`. Une démo décrite à son propre moteur ne touche plus aux copies calées du projet ouvert.
- C18-rythme-48 (détail) : tenu. `StemExports.kt:58-59`. La piste gelée ne réserve plus son nom ; « -2 » reste seulement si une autre piste porte ce nom.
- C18-rythme-93 (détail) : tenu pour les sons de pads. `PadSamples.kt:259-266`. Seule une fin connue est retirée.
- C18-rythme-211 (détail) : tenu après correction. `StemExports.kt:195-222`. Non tenu au premier passage (voir les deux graves). Reste un fichier muet possible, sans morceau (détail 2).
- C18-rythme-222 (détail) : tenu. `StemExports.kt:80-81`. Le nom arrive entier jusqu'au vrai fichier (`RhythmViewModel.kt:13093` et `:13616`, `WavExporter.nameWith`).

## Constats

Bloquant : aucun.

Graves, trouvés au premier passage dans la correction de C18-rythme-211 et corrigés depuis (rouge `d0a8026dc`, vert `8fc8e34ac`) :
- Projet sans morceau : un riser dessiné sur une courbe « Morceau » s'entendait, mais n'avait plus de fichier. Corrigé, `StemExports.kt:213` ; test `C18t72StemFilesTest#aSongCurveRiserIsHeardWithoutASong`.
- Partie qui continue la boucle de batterie de la précédente (une partie coupée en deux dans la frise) : le riser de la deuxième mesure n'avait plus de fichier. Corrigé, `StemExports.kt:200` et `:208-210`, même calcul que le moteur (`Engine.cpp:1290` et `:1041`) ; test `C18t72StemFilesTest#aPartThatCarriesOnHearsTheRiserOfItsOwnBars`.

Après correction, plus aucun effet live entendu sans fichier trouvé. Une boucle de batterie de plus de 128 pas et une partie qui prend la batterie d'une autre scène sont justes à la lecture, sans test.

Gêne : aucune.

Détails qui restent :
1. Un emoji « touche » (1️⃣) laisse un signe dans le nom du fichier ; les liants invisibles de certains noms indiens deviennent un tiret (`StemExports.kt:81`).
2. Sans morceau, un riser dessiné après la fin de ce qu'on exporte donne encore un fichier « effets-live » muet (`StemExports.kt:213`). C'est le côté sûr, choisi exprès.
3. Une prise au volume zéro, ou qui commence après la fin de la boucle, donne encore un fichier muet. Déjà ainsi avant le lot.
4. Une piste gelée dont la piste audio est coupée dans toutes les parties du morceau est encore dite « (vide) », sous le nom de cette piste audio (`StemExports.kt:69` et `:158`). Elle est vraiment muette dans ce cas.
5. Un son préparé et jamais posé reste en mémoire au moins 10 minutes, jusqu'au ménage suivant (environ 23 Mo au plus chacun). Pas de fuite sans fin trouvée.
6. Hors des fichiers du lot : `RhythmViewModel.kt:1935` et `RemixViewModel.kt:85` coupent encore un nom au dernier point.

Deux fichiers du même nom dans un même export : impossible, chaque fichier porte son numéro (`RhythmViewModel.kt:13093`).

## Les papiers

`docs/audits/ultra/c18t-72-rapport.md` et `docs/decisions/c18t-72.md`, comparés au code :
- Aucune affirmation fausse trouvée. Tous les tests cités existent. Le compte de 23 puis 30 tests est celui des fichiers.
- `C18t72DemoFittedTest#aDemosFittedPadNeverGetsTheProjectsSound`, cité en preuve de C18-rythme-462, est entré avec le commit vert `394b9fa92` : son rouge n'est montré par aucun commit. L'autre test cité pour ce défaut était, lui, dans le commit rouge `20e12b740`.
- La décision sur C18-rythme-48 et 228 dit qu'une piste gelée « n'est jamais dite vide » : c'est un peu trop fort (détail 4), et ce reste n'est pas dans le rapport.
- La décision sur C18-rythme-94 dit que l'attente dure « 10 minutes au plus ». C'est vrai de la protection ; la mémoire, elle, n'est rendue qu'au ménage suivant, comme le rapport le précise.
- Les autres restes de cette relecture sont dans le rapport.
- Les rouges dits hérités, l'auto-test et la garde transverse n'ont pas été rejoués.

Verdict : 0 bloquant, 0 grave

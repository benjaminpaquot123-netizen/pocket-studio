# Relecture neuve du lot C18T-62

relu : 3937d8a79a1faa0cb6b14a805832946ebfb3eafa

Relu : `git diff 934d1c36..73240790`, la fiche, les décisions, les appelants. Lecture seule : aucun test ni compilation lancé ; « rouge sans la correction » est déduit de la lecture.

**338 (couche d'un pad rogné) : tenu.** `Sampler.cpp:252-261` joue en entier tout son qui n'est ni celui du pad ni la couche 0 (le même son, envoyé par `PadSamples.pushPads`). Hauteur, sens, boucle, enveloppe et volume restent ceux du pad. Fil audio : une petite copie de structure, sans allocation, verrou ni journal. Le test hôte (endroit, envers, rognage après l'ajout) échouerait sans la correction. `C18t62TrimmedPadLayersTest` ne prouve que ce qui part au moteur, et il le dit.

**117 (« Écouter seule ») : tenu depuis l'arrêt ou le morceau.** `AloneListen.kt:56-81` cherche d'abord une partie où la piste a des notes et que le morceau joue, puis toute partie avec des notes, puis l'ancienne règle. Pads et pistes audio inchangés. Reste le passage direct d'un son seul à un autre (mineur 1).

**171 (doigt parti de l'onde) : tenu.** `Waveform.kt:43-72, 91-108` : un geste vertical à un doigt va à la page ; le glissé de côté et le pincement restent à l'onde ; un balayage ne déclenche pas de toucher. Le composant est partagé (pistes audio, Remix, pads, découpe) et le sens du geste y est le même partout. Tests avec témoin.

**344 (« Déclin » et « Couleur » muets) : tenu sur le panneau.** `PlaitsPanel.kt:28-35, 60-84` : réglages grisés, une phrase dit pourquoi, plus d'« Automatiser » dessus. Liste {2,3,4,7,19,20,21,22,23} vérifiée dans `voice.cc`, `chiptune_engine.cc:70` et `PlaitsSynth.cpp:79-83, 143-144` : ces modèles ont leur propre enveloppe, et les deux réglages n'agissent ici que par le filtre qu'elle contourne. La parole (15) est exclue à raison.

**437 (fichier qui n'est pas un .zip) : tenu.** `ZipPack.kt:141-142` lève `ZipException` si le fichier ne s'ouvre pas et que la lecture en flux ne trouve aucune entrée ; `importZip`, seul appelant, affiche « Ce fichier n'est pas un .zip lisible. ». Une archive à la fin abîmée passe toujours par le flux.

**446 (« Bulle » perd du volume) : tenu.** `ProjectJson.kt:29-37` laisse un son tout prêt à son niveau, quel que soit l'accordage ; un ancien 0,7 qui n'est pas un son tout prêt est toujours ramené à 0,48. Tests des deux côtés.

## Mineurs
1. `RhythmViewModel.kt:10810-10817` : un son déjà écouté seul, on en choisit un autre : retour avant `sceneIn`, la boucle reste sur l'ancienne partie et le nouveau son peut être muet. Antérieur au lot, hors de ses fichiers ; suivi par C18-rythme-126 (C18T-84).
2. `KnobPages.kt:110-113` : les pages de boutons (MIDI compris) proposent encore « Déclin » et « Couleur » sur ces neuf modèles, sans rien dire. Hors des fichiers permis, déclaré dans les décisions.
3. `ProjectJson.kt:34` : « Bulle » dont on a bougé un autre bouton que l'accordage, 303 encore vide, redescend de 0,7 à 0,48 à la réouverture.
4. `Waveform.kt:43-72` : un second doigt posé pendant que la page défile donne le geste à l'onde.

Traductions : les 14 `c18t_62.json` relus, sens juste, noms des réglages conformes au catalogue. Les 29 fichiers sont dans la liste permise ; ni audio ni secret vu ; aucun nom de modèle précis dans les commits ; « rouge: » précède « vert: ».

## Non vérifié
- Aucun test joué, ni rouge ni vert ; rien écouté, aucun geste essayé sur un téléphone, aucune capture regardée.
- Un vrai .zip vide sur Android : le test ne tourne que sur la JVM de bureau ; si `ZipFile` d'Android le refuse, il serait dit « pas un .zip lisible ».

## Relecture neuve de la fusion de C18T-01 et C18T-10 (2026-12-24)

Relu : tête 0c34af666e (lot 62), contre l'ancienne tête relue 73240790d1, eq/c18t-01 (2050821089) et eq/c18t-10 (8069dbc63a). Lecture seule.

Constats
- Fusion de 01 (de2467baeb, parents e3def371d7 et 2050821089), rejouée : 28 fichiers seulement diffèrent du résultat automatique, `c18t_01.json` et `c18t_62.json` dans les 14 langues. Conflit « rempli contre vide `{}` » : seuls les marqueurs et le `{}` ont été retirés, le côté rempli est gardé, aucune ligne perdue.
- Fusion de 10 (0c34af666e), rejouée : arbre identique au résultat automatique.
- Le code du lot est celui de l'ancienne tête relue, fichier par fichier. Hors fichiers du lot, la tête est celle de 10, sauf la relecture de 01, qui est la version de 01 : 01 et 10 sont entiers.
- Catalogues, 14 langues : JSON tous valides, aucune clé perdue contre 01, 10 et l'ancienne tête, aucun fichier disparu, aucune zone remplie vidée. Aucune clé des zones `c18t_*` n'est en double avec une autre zone. Des doublons existent entre d'anciennes zones (139 à 165 par langue) ; je n'ai pas compté s'ils étaient aussi nombreux avant.
- `I18n.kt` : `c18t_01` à `c18t_91` toutes déclarées, changement « Crash » en « Cymbale » de 01 gardé, fichier identique à 01 et 10.
- Aucun fichier de code touché des deux côtés. Les fonctions et noms changés par 01 et 10 (guide, tuto, génération, noms par défaut) ne servent pas dans les changements du lot, tests compris ; les appels à `Waveform`, `PlaitsPanel`, `ZipPack` et `AloneTarget` restent cohérents.
- Aucun marqueur de conflit, lien symbolique, audio, archive ni clé ajoutés ; recherche de motifs de secrets : rien.
- Aucun défaut dû aux fusions trouvé. Les remarques mineures de l'ancienne relecture restent (KnobPages.kt:110-113, RhythmViewModel.kt:10810-10817, « Bulle » modifiée, second doigt sur l'onde) ; la fusion ne les change pas.

Pas vérifié : aucune compilation, aucun test (Gradle ou moteur) joué, CI non regardée ; rien sur téléphone. Compatibilité jugée à la lecture : GenerateScreen, RecordBar, PadLiveScreen, GuidePanel et les écrans d'analyse vus surtout par leurs signatures. Traductions pas relues. Une valeur de traduction diffère entre 01 et 10 : c'est celle de 10 qui est gardée, je ne l'ai pas examinée.

`relu` passe de 73240790d1 à 3937d8a79a (relecteur neuf sur 0c34af666e ; seul le rapport a changé ensuite, complété par PRÉPA-50).

Verdict : 0 bloquant, 0 grave

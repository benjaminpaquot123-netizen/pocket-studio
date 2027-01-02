# C18T-91B : relecture neuve

relu : 188ca15d3f48c535a2b1b143b4d272caa13c2053

Deux relectures par des sous-agents neufs, en lecture seule : la première sans le rapport (sur b2f71ed4d5), la seconde sur l'état final, rapport en main. Aucun code changé après la seconde.

## Constats de la seconde relecture

- `RvmPlaceOnTrack.kt:52-54`, gêne, existant : remplacer le fichier d'un clip de boucle ou de scène (pas « Tout le morceau ») remet volume, fondus et scène à zéro. R23 ne vaut que pour un clip du morceau.
- `RvmWriteNoteOff.kt:42` et `RvmNotes.kt:49`, gêne, nouveau, dit au rapport : boucle pleine pendant une prise, la note laissée de côté n'est écrite que dans le journal, même la prise finie. La ligne voulue dans `RvmNoteTakes.kt` est au rapport.
- `Remix.kt:94`, gêne, existant, dit au rapport : en 3/4, le départ d'un bout se compte encore en mesures de 4 temps.
- `padlive/PadLivePages.kt:365-370` (`sameStep`), détail, nouveau : des pads posés sur une piste vide ne sont pas reconnus, une offre « Annuler » encore affichée dans Pad Live se retire. Rien n'est perdu. Lu, pas rejoué ; fichier hors du lot.
- `RvmPerformancePads.kt:107-111`, détail, nouveau : la piste vide garde ses réglages ; muette ou à zéro, les pads ne s'y entendent pas.
- `RvmPerformancePads.kt:110`, détail, nouveau : prise remplacée posée sur une piste vide qui garde déjà 7 prises, la plus ancienne sort de la liste. Très rare.
- `RvmImportAudio.kt:27`, détail, nouveau : un clip déplacé ou réglé pendant l'écriture du son revient à sa place ou à son volume d'avant.
- `i18n/tr/c18t_91.json`, détail, nouveau : le mot « piste » manque dans « Canaux sans piste libre ».

## Constats de la première relecture

- Trois tests trop larges et deux textes (arabe, hindi) : repris dans 0f7369f2d6, tests rejoués verts.
- Le test de `restageCell` pose l'attente à la main, pas par le vrai choix d'une partie : laissé.

## Phrases

39, S06, 44, 47, S25, 238, 79, 105, 283, 260, 393, 178, 144 et `restageCell` : tiennent à la lecture. R23 : tient pour un clip du morceau seulement. 239 et 467 : en partie, comme au rapport.

## Self-test

`scripts/bench/selftest.sh` sur 188ca15d3f48c535a2b1b143b4d272caa13c2053 : vert, 401 verts, 0 rouge, 0 en quarantaine, 168 sautés (sautés connus du banc).

## Pas vérifié

- Les relecteurs n'ont joué aucun test ; ils n'ont pas lu le corps de `C18t91bExportStaysTest` ni de `C18t91bRefusalInSightTest`.
- Vrai téléphone, vrai micro. Aucun test en 5/4 ; pour 105, le test ne couvre qu'une boucle de piste audio, pas les pads live.
- Coller des notes dans une boucle pleine passe par `replaceNoteClipBody`, que ce lot ne change pas : le refus « boucle pleine » n'y est pas.

Verdict : 0 bloquant, 0 grave

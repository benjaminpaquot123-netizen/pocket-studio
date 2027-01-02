# Relecture neuve : lot P-36

relu : 4b5fdc1b55abf538607958f62a9b8a851a937039

Relu : `git diff dd0573e048..f8a0c82f54 -- engine/` et le code autour, puis le rapport, les décisions et les douze dossiers de `rouges-constates/`. `engine/`, `app/`, `scripts/` et `project-model/` n'ont pas changé entre `f8a0c82f54` et le sha relu.
Première relecture à `964fb7c1ee` ; `4b5fdc1b55` ne change ensuite que le rapport et les décisions (trois lignes, relues).
Un seul essai fait par moi, hors du dépôt : constat 1, et le coût d'une piste rendue. Tout le reste est lu.

Chemins sans dossier : `engine/src/main/cpp/core/`.

## Constats

1. **Mineur, prouvé par un essai : un grand saut de courbe finit après sa case.**
   - Code : `Engine.cpp:1615-1616` (départ 5 ms avant), `Effects.cpp:1275` (480 échantillons pour toute la course).
   - Scénario : courbe du niveau de la distorsion, de 0 à 1 à la case 2. La case commence à 0,83 du niveau final, atteint 5 à 6 ms après (blocs de 64 et de 256). Le commentaire « the step has its value » est faux au-delà de la moitié de la course.
2. **Mineur, lu : la courbe « Unisson » d'une piste éteinte continue d'envoyer ses valeurs.**
   - Code : `InstrumentTrack.h:365`, `Engine.cpp:1697` : l'état de la piste n'est pas regardé.
   - Scénario : piste supprimée, puis Annuler : une vieille valeur tient jusqu'au point suivant de la courbe. L'ancienne file faisait déjà pareil.
3. **Mineur, lu : un « Lancer » gardé par ■ ne suit pas un tempo changé pendant le décompte.**
   - Code : `Mixer.cpp:1315`, `throwsToFrames`.
   - Scénario : « Lancer » en cours, ■, ▶ avec décompte, tempo changé avant la fin du décompte : il dure le temps de l'ancien tempo. Le test ne change le tempo qu'au redémarrage.
4. **Mineur, lu : une couche vidée de ses effets en plein jeu garde l'ancien effet jusqu'à 400 ms.**
   - Code : `Mixer.cpp:907-913` et `processInserts`, l. 362. `bddf04d649` ne règle que les pistes.
5. **Mineur, lu : les glissés de 480 et 240 échantillons sont fixes.** Justes à 48 kHz, 8 % plus longs à 44,1 kHz.
6. **Mineur, lu : `engine/host-tests/p36_tests.inc:164` annonce « Stopped for good, it ends » sans aucun `CHECK`.** Cette fin n'est pas prouvée.
7. **Mineur, lu : « et à l'export » (S-19-4) n'est pas prouvé.** `engine/host-tests/p36_tests.inc:527` compare des tailles de bloc en temps réel. Aucun des 22 tests ne passe par l'export, une scène ou une boucle.
8. **Mineur, lu : `bf4282117a` et `db4f28fdec` ne compilent pas seuls en Release** sans tolérer un avertissement : un `git bisect` s'y arrête. Le rapport le dit.
9. **Mineur, corrigé en `4b5fdc1b55` : deux mesures du rapport n'étaient pas celles des sorties gardées.**
   - S-28a-1 : « 149,7 ms » est devenu 74,7 ms, aussi avec un passage à 60 BPM ou un swing réglé en route : conforme à `31704499ce…/rouge.txt`.
   - S-37-1, réglage au doigt, « mesure après » : les huit valeurs sont maintenant celles de `5f0d466b8c…/vert.txt`, dans le bon ordre.
   - `docs/decisions/p-36.md` : « jusqu'à 150 ms » est devenu « jusqu'à 100 ms ». Juste pour le swing et la copie calée (100,8 ms au pire). Reste incomplet : avec un tempo changé dans le décompte, `rouge.txt` montre 96064 échantillons au lieu de 192000, soit 2 s trop tôt. Le rapport, lui, donne ce chiffre.

Les constats 1 à 7 sont repris fidèlement dans le rapport (« Petits points vus par la relecture neuve, laissés »), le 8 sous « Rouge puis vert ». Le 9 a été trouvé en comparant le rapport aux sorties.

## Vérifié sans constat

- **Thread audio :** aucun verrou, journal ni allocation vu dans le callback. Piste rendue avec six voix Plaits (essai, blocs de 96, sur PC) : 0 allocation, 43 µs, pour 68 µs dans un bloc normal.
- **`StemPlayer::retime` (`StemPlayer.cpp:470`) :** l'appli envoie toujours le tempo avant le départ de la chanson (`RvmTempo.kt:37`, `RvmSync.kt:43`, `RvmUseSong.kt:87`).
- **Unisson :** sans effet sur mono et stéréo (`Synth.h:132-133`).
- **Cohérents à la lecture :** grille et swing, notes liées, legato de l'instrument à samples, réverbe et son pré-délai, freins du Live, échange d'effets.
- **Périmètre :** 21 fichiers de code, tous sous `engine/` ; 24 commits, douze paires rouge puis vert ; aucun ancien test changé. Aucun secret, nom de pack ou de vendeur trouvé.
- **Autres chiffres du rapport :** ceux que j'ai comparés aux douze dossiers concordent.
- **Journaux de l'auteur, lus et non rejoués :** suite du moteur « ALL PASSED (0 failures) » ; 22 tests P-36 sous détecteurs de mémoire, sortie 0 ; garde transverse verte (48 classes, 757 tests) ; self-test 401 verts, 0 rouge, 168 sautés ; écoute en direct 37 styles sur 37 sans alerte.

## Pas vérifié

- Ni les 22 tests, ni la suite complète, ni les détecteurs de mémoire n'ont été rejoués par moi.
- Les courses entre threads : lecture seule, aucun détecteur de courses lancé.
- L'export, un changement de scène, une boucle ; les constats 2 à 5 n'ont pas été reproduits.
- Le constat 1 n'a pas été mesuré sur le code d'avant le lot.
- Le balayage des « Restes de S-37-1 » : je n'en ai pas vu la sortie brute.
- `renderLegacy` : lu en partie.
- Rien écouté ; charge du processeur sur un téléphone non mesurée.

## Rouges constatés

Ces rejeux ont été faits par l'auteur du lot, le 2026-12-30, dans un worktree jetable. J'ai lu leurs sorties (`rouge.txt` et `vert.txt`) ; je ne les ai pas relancés.

rouge constaté : f8a0c82f54563081fa3b6d9870b566403110f8b6 : rejoué sur 43914cd4e4 : forme du trémolo, tics à −49,3 dB (courbe) et −59,2 dB (doigt), 2 échecs ; au vert −96,6 et −84,9.
rouge constaté : bddf04d649a87c7ca801b5c3b24b042f12f63d4b : rejoué sur d8d2d5df2a : 0,0310 au lieu de 0,2801, 40 ms après le retrait du filtre, 1 échec ; au vert 0,2793.
rouge constaté : db4f28fdeca64a85cb38d37cbecb5f608d47d667 : rejoué sur bf4282117a : quatre tests rouges, 12 échecs : réverbe et écho à 0,0000 dès 40 ms, couche seule à 0,0362 puis 0, piste muette entendue à 0,02662, reste de note jusqu'à 0,15582 (Plaits) et 0,27090 (General MIDI) ; au vert 0,1247, 0,3171, 0,3161, et 0 pour les restes et la piste muette.
rouge constaté : 5f0d466b8c112a82b7ded85c94ad68eb299070b9 : rejoué sur c207e864b0 : trois tests rouges, 19 échecs : cassure jusqu'à 0,8251 au départ d'une courbe (7 réglages sur 8), jusqu'à 0,7564 sous le doigt (5 sur 8), tics jusqu'à −33,6 dB ; au vert 0,0125, 0,0061 et −63,4 dB au pire.
rouge constaté : ff4c7c946df5eb254903981a9b823b92cd61a840 : rejoué sur 3935d7137c : −1,4, +2,6, +3,2 et +2,0 dB d'écart selon la taille du bloc, 4 échecs ; au vert −120 dB partout.
rouge constaté : dc166a8e104030f21b56cbf1eeeb938eaaecaaf4 : rejoué sur b0fc1a780f : case qui attend à −37,5 ms (120 vers 60) et +18,8 ms (120 vers 240), 4 échecs ; au vert 0,0 ms au départ, 1,1 ms au pire à la fin. Le second test du dossier était déjà vert.
rouge constaté : 6aa265b6a22053006d5c03bc723cc4dc76a44550 : rejoué sur 0b8c37acd4 : sauts de 0,3022, 0,1175 et 0,9943, 3 échecs ; au vert 0,0102, 0,0095 et 0,0094. Le test de S-12-1 était déjà vert, d'où son « déjà fait ».
rouge constaté : 31704499ce0ac5126c5830b09224834297842225 : rejoué sur 6b6a918c2a : trois tests rouges, 9 échecs : entrée après 96064 échantillons au lieu de 192000, copie calée à +100,8, −48,2 et −99,0 ms, swing à −74,7 ms ; au vert 192064 et 1,4 ms au pire.
rouge constaté : 4a12a6f0d1d3e5fd0fa30f6857e4eff8c43dc0dd : rejoué sur 1bae13981e : chevauchements jusqu'à 104,8 ms, trous jusqu'à 125,0 ms, 15 échecs ; au vert aucun endroit sur 1350, dans les 15 cas.
rouge constaté : fad24b0d6bbda89af59af0accd51a6defbe19f11 : rejoué sur 628b1c095d : crête à 1,269 et 1,208 fois le son, 1 échec ; au vert 1,000.
rouge constaté : d4b8683f5dcf33b4216b04c9f6e5fb2475deec4c : rejoué sur 766a904f98 : trois tests rouges, 19 échecs : 0,883 temps au lieu de 0,733, arrêt puis décompte à 4864, 5184 ou 9664 échantillons au lieu de 22400, nouveau tempo à 46368 au lieu de 43200 ; au vert à 0,002 temps ou 32 échantillons près.
rouge constaté : 82d6016a693fd9a717a5efb54dd04177331cc160 : rejoué sur 451c67ec61 : note tenue passée de 220 à 435 Hz quand la note d'origine change, 2 échecs ; au vert 215 Hz, la note suivante à 440 Hz.

Verdict : 0 bloquant, 0 grave

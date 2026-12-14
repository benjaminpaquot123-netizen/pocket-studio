# Vidéo tuto techno : charleston ouvert et cymbale confondus (lot VIDEO-HH-CYMBALE)

Source : vidéo de Benjamin (21,8 s, filmée 2026-12-14, `docs/RETOURS.md` l.323), analysée hors git
(4 images/s, piste audio 48 kHz mono, spectrogramme). Code lu sur `ccr-80af1a1b-mn0wec` (8ab43d0b).

## Constat image par image (résumé)
- 0 – 2,75 s : tuto acid techno, chapitre 2/11 « La 909 », étape 4/6 (Facile), pad « Charley ouvert ».
  Benjamin touche les 4 cases en pointillé : le contretemps de chaque temps (3e case du temps).
- 3 – 5 s : « Déjà fait ! ».
- 5,25 s : étape 5/6 « Cymbale · Encore 4 cases en pointillé ». Les 4 cases en pointillé sont
  **exactement les mêmes positions** que celles du charley ouvert (les 4 contretemps).
- 7,75 – 9,75 s : il les remplit ; 10 s « Bravo, c'est réussi ! ».
- 10,75 – 12,5 s : une case en trop (croix rouge « Efface 1/2 coups ici »), effacée ; 12,75 s réussi.
- 15,5 s : étape 6/6 « Écoute toute ta batterie… » ; 21 s lecture arrêtée.

## Constat audio
- Une seule frappe aiguë par temps, toujours à +0,21 s après le kick (contretemps, 138 BPM) :
  partiels métalliques 2,3 / 3,1 / 3,9 / 4,7 / 5,8 / 6,6 / 7,8 kHz.
- Avant la cymbale (3 – 9,5 s) puis après (10 – 15 s et 16 – 20,6 s) : niveau crête 1,5 – 9 kHz
  identique (49,9 / 49,9 / 50,0 dB), aigus 9 – 16 kHz inchangés (~43 dB), aucune attaque nouvelle.
  Seuls écarts : décroissance un peu plus courte (−20 dB en 0,37 s → 0,30 s), centre de gravité
  6,3 → 6,0 kHz, une raie vers 1,5 kHz en plus.
- Verdict : la cymbale tombe pile sur les frappes du charley ouvert et s'y fond ; on n'entend ni
  crash ni ride distincte. Ce que Benjamin décrit (« les cymbales se mettent au charlet ouvert »)
  est exactement ce qu'on entend.

## Cause probable (deux causes qui s'additionnent)
1. **Même place** : l'étape `ride_do` du tuto demande la cymbale sur les cases cibles de la ride,
   qui sont les contretemps, déjà pris par le charley ouvert de l'étape `open_hat_do`.
   - `project-model/src/main/resources/tutos/acid_techno.json:78` (charley ouvert, « entre les kicks »)
   - `project-model/src/main/resources/tutos/acid_techno.json:96-101` (`ride_do`, `target: ride`)
   - même texte cymbale dans `hard_techno.json:141` et `trance.json:106` (à vérifier pareil).
2. **Même son** : le pack du style n'a aucun son « ride » ; `TutoKit.sounds` saute la ligne
   (`project-model/src/main/kotlin/com/pocketstudio/model/tuto/TutoKit.kt:53`, `?: continue`), le pad 12
   garde la cymbale synthétique du moteur. Or elle est faite du même modèle que le charley ouvert :
   `engine/src/main/cpp/core/DrumKit.h:209-210` (`HiHat<>` / `HiHat<RingModNoise>`),
   `engine/src/main/cpp/core/DrumKit.cpp:157-167` (3000 Hz déc. 0,75 contre 2400 Hz déc. 0,9) → timbres
   presque identiques. L'assistant, lui, façonne cette voix en ride courte et plus aiguë
   (`StarterWizard.kt:533-546`, `shapesKit`/`kitShaped`) ; le chemin du tuto ne le fait pas.
3. Aggravants (pad Cymbale traité comme un charley ouvert ailleurs) :
   - `project-model/src/main/kotlin/com/pocketstudio/model/PackKits.kt:15` (pad 12 : `ride`, sinon `open_hat`
     → un kit de pack met un échantillon de charley ouvert sur le pad Cymbale) ;
   - `project-model/src/main/kotlin/com/pocketstudio/model/MySounds.kt:84` et
     `app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt:4761` (`6, 12 -> "open_hat"` : la bibliothèque
     du pad Cymbale s'ouvre sur les charleys ouverts).

## Pistes de correction (au chef de trancher)
- Tuto : placer la cymbale ailleurs que les contretemps (ex. un coup tous les 4 temps, ou sur les
  temps forts du Drop) ; ou, s'il faut un « ride » sur contretemps, retirer le charley ouvert de ces cases.
- Son : appliquer `StarterWizard.kitShaped(Role.Ride, …)` au pad 12 dans le chemin `TutoKit`/`loadTutoKit`
  quand le pack n'a pas de ride, ou donner à `cymbal_` un timbre nettement distinct (plus grave/long, crash).
- Bibliothèque et kits de pack : `ride` d'abord, `open_hat` seulement en dernier recours, avec un nom
  qui le dit.

## Phrase d'acceptation proposée (vue de Benjamin)
« Dans le tuto techno, à l'étape Cymbale, les cases à toucher ne sont pas celles du charleston
ouvert, et quand j'écoute toute ma batterie j'entends une vraie cymbale, nettement différente du
charleston ouvert. »

Ce qui n'est pas vert : rien n'est corrigé (analyse seule) ; `hard_techno` et `trance` non filmés,
seulement lus.

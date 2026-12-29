relu : 187177697db3101a403600b069e0a2c2f13fa9bf

# Relecture neuve du lot C18T-85

Relecteur neuf (sous-agent), en lecture seule : ni test ni Gradle lancé, rien écouté. Code, tests, rapport et décisions lus sur `1f2de9a94` (diff depuis `60fdc7149`), puis le complément `1f2de9a94..187177697` (tests resserrés, rapport et décisions complétés ; aucun code de l'appli).

## Ce qui tient
- Relus sans faute trouvée : `pushTracks`, retour de `pushedProject` en `finally`, `settle()`, capture (440), gel, `followThawed`, `normalizeTakeBody`, « À l'envers » de la bibliothèque.
- Phrase neuve dans les 14 `c18t_85.json`, avec le mot du bouton « Dégeler » de chaque langue.
- Aucun nom de modèle, secret, audio ni reste de débogage ; fichiers touchés tous dans la liste du rapport.

## Mineurs, laissés et écrits au rapport
1. `audio/AudioEdits.kt`, `looksNormalized` / `guessedLevel` (neuf, probable, non joué) : après une réouverture, une première prise limitée par sa crête peut passer pour normalisée ; un passage plus doux est alors remonté, au plus à +3 dB.
2. `rhythm/RvmAudioEdit.kt:39`, `putEdited` ne reporte pas `takeLevels` : le niveau noté se perd aussi après « À l'envers » et le recalage, pas seulement après une coupe (neuf avec 378).
3. `rhythm/RvmAudioEdit.kt:85`, `normalizeAudioBody` n'a plus d'appelant (neuf).
4. `rhythm/RvmPlaceOnTrack.kt:20`, `putClip` : importer sur une piste gelée garde `frozenFrom` (existait avant).
5. `rhythm/RvmSampleJob.kt`, `sampleJob` : un son de pad importé efface un échec non lu (existait avant).
6. « Normaliser » puis monter le volume dépasse de nouveau +3 dB : limite de 374, pas une faute contre sa phrase.
7. La décision 378 ne parle de deviner qu'après une réouverture ; l'appli devine aussi après une coupe, un envers ou un recalage (le rapport le dit).

## Tests
Trop faibles à la première lecture, resserrés ensuite et relus : borne haute du passage refait (`C18t85CoupeTest`), raison exacte du second gel (`C18t85DeuxTravauxTest`), en-têtes périmés. `C18t85RenduFideleTest` vérifie la sortie du morceau, pas l'égalité avec l'export : écrit au rapport.

## Non vérifié
Le coût et l'effet à l'oreille de `pushAudio`, renvoyé à chaque petit mouvement d'horloge MIDI pendant qu'une voix « once » joue.

Verdict : 0 bloquant, 0 grave

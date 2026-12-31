# REP-PAGE-AUDIO : la page Audio en très grandes lettres

Rôle : CORRECTEUR. Branche `eq/rep-page-audio`. Base : `eq/rep-restes-mix` `a3c3aae48c7ac169fa8ba37f0ca0b5eba1f528d9`.

## Points de la fiche
1. Grave. « Avec l'interface à 130 % et les lettres à 150 ou 200 %, je peux atteindre la carte de ma piste et « Enregistrer », et appuyer dessus. »
2. Moyen. « Même avec ce message, j'atteins « Enregistrer », dans toutes les langues. » (message « moteur audio non démarré » ; au moins français, allemand, néerlandais)
3. Moyen. « Quand je choisis une autre partie pendant la lecture, « Enregistrer » reste sous mon doigt, et je lis quand même que la partie arrive à la prochaine mesure. »

À ne pas défaire : à 100 et 130 %, « Enregistrer » ne bouge pas quand la musique part.

## Fichiers
- `ui/AppRootTabVoice.kt`, `ui/AppRootTracks.kt`, `ui/PartHeader.kt`, `audiotracks/AudioTracksScreen.kt` (fiche).
- `ui/AppRootTabAudio.kt`, `SimpleAudioHead` seulement (accordé par le chef en cours de lot).
- Tests neufs : `RepPageAudioReachTest.kt`, `RepPageAudioWaitingTest.kt`, `RepPageAudioRemixHeadTest.kt`.
- `scripts/bench/garde-classes.txt` : + ces trois classes.

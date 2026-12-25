# Lot CRAQ : « Lo-fi hip hop 2 et boom bap 2, ça craque à fond » (2026-12-02)

Retour de Benjamin (BenStudio Test v13). Phrase d'acceptation : « Quand je joue Lo-fi hip hop 2 ou
Boom bap 2 sur le téléphone, je n'entends aucun craquement. »

## Ce que sont ces morceaux
« Lo-fi hip hop 2 » et « Boom bap 2 » : des morceaux créés depuis les styles `lofi` (« Lo-fi hip-hop »)
et `boom_bap` de l'assistant (le « 2 » vient de `ProjectCatalog.freeName`, un deuxième morceau du même nom).

## Cause
Ce sont les deux seuls styles qui posent l'effet « Vieux vinyle » (`Vinyl`, insert VINYL sur les
accords, réglages par défaut : craquements 0,4). Ses craquements étaient des sauts francs (pleine
bande, montée en un échantillon) jusqu'à -20 dBFS, environ 9 par seconde, quel que soit le niveau des
accords. Le bus et le gain live les remontaient : dans le mix joué en direct (ps_live), ils
atteignaient -16 dBFS, à 2 dB du niveau moyen de la musique.

## Mesures
- Effet seul sur silence, 10 s, craquements 0,4 (test `vinyl_crackle_stays_under_the_music`) :
  avant crête 0,098 (-20 dBFS), saut 0,100, 93 craquements ; après crête 0,015 (-36 dBFS), saut 0,008, 30.
- Craquements à 1,0 : avant crête 0,244, saut 0,275 ; après crête 0,038, saut 0,021.
- Dans le mix joué en direct (ps_live, 40 s, différence avant − après) : craquements d'avant jusqu'à
  -16,4 dBFS (lofi) et -15,3 dBFS (boom bap) ; après, environ 16 dB plus bas.
- Coût du callback (ps_live --cpu-out, blocs de 96) : inchangé (lofi 0,19 → 0,21 ms en moyenne,
  boom bap 0,14 → 0,17 ms, pour 2 ms de budget) : la charge n'est pas en cause.
- Écoute en direct (`scripts/live-bench.sh`, lofi, boom bap, house témoin) : 3/3 sans alerte, avant et après.

## Correction
`Vinyl::process` (engine/src/main/cpp/core/Effects.cpp) : trois fois moins de craquements, cinq fois
plus bas, de taille variable, arrondis par un passe-bas à 2,5 kHz (un « pop » de disque, plus une
arête). Toujours audibles : l'effet reste un vieux vinyle. Aucune allocation ni verrou ajoutés.

## Reste
« Corrigé » seulement quand Benjamin l'aura constaté sur son téléphone (tenté jusque-là).

# Relecture neuve du lot C18T-41 (« jouer en direct »), 2026-12-25
relu : 3cdc232c6e19823c475df7d5b0218a82a8da9244

Par un sous-agent neuf, en lecture seule, aucun test lancé : le code sur `b45cba3d4f`, puis le rapport et les décisions sur la tête relue (aucun code changé entre les deux). `rhythm/` = `app/src/main/java/com/pocketstudio/app/rhythm/`.

## Première relecture (autre sous-agent, sur `e7a561d727`) : 3 graves, tous créés par le lot
- Grave, **corrigé** (`00c53ad0c9`) : la voix jouait deux fois dans « Variation », « Break » et « Fin », et une voix muette redevenait audible.
- Grave, **corrigé** (`00c53ad0c9`) : des pistes audio se créaient sans demande (énergie, « Couplet », parties d'un morceau).
- Grave, **corrigé** (`dc47c0312c`) : pendant une prise, « ■ Tout » laissait sonner un pad en boucle, la « Montée » ou un effet tenu.
- Gêne, réparée (`509882deec`) : retirer une partie dont la brique joue ailleurs changeait la brique montrée.

## Relecture neuve : ce qui reste
1. **Gêne**, du lot. « ■ Tout » avec une prise seulement armée (`rhythm/RvmLiveLaunch.kt:177`) : la musique se coupe et la prise part à sa ligne, sur du silence ; avant, l'arrêt de la lecture annulait cette prise (`rhythm/RvmPerformance.kt:375`). Écrit comme voulu dans les décisions, sans test.
2. **Gêne**, d'avant le lot. Partie retirée pendant qu'une brique joue seule, hors du morceau (`rhythm/RvmSongParts.kt:150`) : l'écran reste sur la brique retirée.
3. **Gêne**, du lot. Copie de partie avec voix quand les 8 pistes audio sont prises (`rhythm/RvmSongParts.kt:89`, `Scenes.kt:474`) : la copie arrive sans la voix et rien ne le dit. « Dupliquer » n'est pas fait (AIL-13 en partie).
4. **Détail**, du lot. Pendant une prise de notes ou de pads (`_recording`), « Partie retirée : … » se dit quand même : seule la prise Live est regardée. Le rapport ne le dit pas ; atteindre ce bouton pendant cette prise est supposé, pas vérifié.
5. **Détail**, du lot. Tests moins forts que leur phrase : V1-108 (« Suivre » éteint en lecture, silence du message pendant une prise) ; C18-live-100, C18-live-21 et C18-live-72 (état et commandes de l'appli, pas le moteur).

Clos : la référence fausse à `docs/DECISIONS.md`, ligne 1441, et le self-test manquant au rapport.

## Vérifié bon, par lecture
V1-112 prise en cours et hors prise ; V1-108 à l'arrêt, annulation comprise ; solos selon la règle du moteur ; « Tout remettre » ; pas de lancement mal numéroté dans une prise ; voix copiée une seule fois, en un pas d'annulation ; défilement à plusieurs doigts ; un « rouge: » avant chaque « vert: » ; `%s` gardé dans les 14 traductions ; conflits de la fusion `26cea8a4f3` ; rien dans le moteur ni le thread audio ; self-test sur le bon arbre (401 verts, 0 rouge) ; aucun ancien test changé.

## Pas vérifié
Le passage des tests ciblés et leurs nombres, les captures, le son réel, le geste sur un téléphone ; C18-live-21 : un lancement tombé juste pendant un déplacement (supposé, rare).

Verdict : 0 bloquant, 0 grave

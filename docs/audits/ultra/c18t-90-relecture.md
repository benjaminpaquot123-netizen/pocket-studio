relu : 1a677fcc2996650258187e84e4902947c2c81322

# Relecture neuve du lot C18T-90

Relecteur neuf (sous-agent), en lecture seule : ni test ni Gradle lancé, rien écouté. Code et tests lus sur `eaca96a26`, puis le complément `eaca96a26..00ba86e91`, le rapport et les décisions avant leur commit. Le rapport a ensuite été complété selon ses remarques et avec les résultats de la garde et du self-test ; ces dernières retouches de texte n'ont pas été relues. Aucun code changé depuis.

## Ce qui tient
- 72, 434, 252, 251, 97, 294 et 305 ; 137 en partie (« + Piste » vide et « Dupliquer »).
- Le complément : aucune régression vue ; noms et couleurs des pistes 1 à 7 inchangés.
- Shas, tests cités et comptes du rapport ; lignes voulues de 293.

## Trouvé
- Gêne, d'avant ce lot, fichiers interdits : 137 par les autres choix de « + Piste » (rapport, « En partie »).
- Gêne, dans la proposition seulement : les lignes voulues de 137 auraient fait planter `SimpleMelody.kt:25`, `RvmMelodyTrack.kt:43` et `TutoChecks.kt` (`partTrack`) ; complété au rapport, avec les imports.
- Détails réglés : commentaire de `sanitized` déplacé, nom et couleur de la piste remise en première place, courbe et exemple avec sa propre chanson testés.
- Détails laissés, écrits au rapport : courbes au-delà du maximum, versions gardées du morceau, piste liée refusée à la première place, nom traduit déjà enregistré, couleur de la première place sans test.

## Non vérifié
- Aucun test joué ni ligne compilée par le relecteur ; duplication d'une piste gelée ; son réel.

Verdict : 0 bloquant, 0 grave

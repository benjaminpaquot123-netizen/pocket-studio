# C18T-74 : relecture neuve
relu : d8729cad87ae68f31e2b3f41f542a29ee8e66bce

Relu en lecture seule, sans lancer de test : les commits du lot depuis 694c056bd7 (`passage`, `realignTake`, `offTempo`, les deux tests, décision, rapport), avec `punch`, `AudioClip`, `withPassage`, `startedEarlier`, les deux appels de `passage` et la lecture des pistes audio dans le moteur. Les longueurs de `passage` (ancien et neuf) ont été recopiées en Python : cas choisis, puis environ 370 000 tirages.

## Fusions
Les quatre fusions (55, 66, 80, 68), refaites avec `git merge-tree`, donnent exactement les arbres commités. Depuis cee928a537, `AudioEdits.kt`, `RhythmViewModel.kt`, `AudioTracksScreen.kt`, `Takes.kt`, `AudioTracks.kt` et les deux tests n'ont pas bougé. Rien de perdu. `punch` n'a pas changé, comme le dit le rapport.

## Phrases d'acceptation
- 32 pas à 100, 110 et 120 BPM : tenue (ancien 64, neuf 32 pour la boucle du moteur à 120).
- « Une fois par partie » à chaque passe : tenue dans les cas courants, pas dans les constats 1 et 2.
- Pas de mesure fantôme : tenue pour une voix « une fois par partie » ; pas pour les autres (constat 3).
- Passage qui dépasse la fin : comme avant pour une boucle ou une voix de la chanson. Pour « une fois par partie », il s'arrête maintenant sur la barre ; c'est voulu et écrit dans la décision.
- « Recaler » se montre et rallume « Refaire » : tenue. Une seule condition pour l'affichage, le bouton et l'action ; décalage et arrondi vers le bas justes.

## Constats
1. gêne, déjà là, PAS au rapport, `AudioEdits.kt` `passage` (`lastStep`, `end`) : une boucle qui suit le tempo et dont le tempo diffère de moins de 0,05 BPM de celui du morceau garde l'ancien défaut. `passage` compte ses pas au tempo du morceau, `AudioClip.steps` au tempo de la boucle. Calculé, deux mesures, mesure 2 refaite : 113,02 dans un morceau à 113, 112,97 à 113, 119,96 et 120,03 à 120 : 32 avant, 64 après, donc muette une passe sur deux si elle est « une fois par partie », sinon une mesure fantôme. « Recaler » n'y est pas offert (`needsFit` est faux). Cas étroit : ces boucles tournent d'office sans « une fois par partie », mais les boutons du tempo arrondissent au BPM entier. Piste : compter avec le tempo de la boucle quand `stretchedTo` est vrai.
2. gêne, déjà là, au rapport, `Takes.kt:178` `startedEarlier` : voix qui commence dans le passage sur un pas impair, 32 → 64. Confirmé (pas 9 et 11 à 120 BPM ; pas 8 et 10 justes). Même effet que le grave d'origine, mais cas étroit : une pièce posée du Remix peut tomber sur un pas impair, une prise au micro commence d'ordinaire sur une mesure. Un grand « Décaler » vers plus tard (100 ms) le produit aussi sur un pas pair. Annuler ou la prise d'avant rend la voix. Les 2,9 % du rapport dépendent des tirages : j'obtiens 2 % sur les pas pairs, 12 % tous pas confondus.
3. gêne, déjà là, mal dite au rapport, `passage` (`punch.until > endStep`) : une voix de la chanson, ou une boucle sans « une fois par partie », arrêtée avant sa barre puis refaite jusqu'à elle, compte 33 pas ; une 3e mesure est proposée. Calculé à 100, 110 et 120 BPM (24 pas, refaire 16 à 32). « Aucune mesure fantôme […] vrai aussi pour une voix arrêtée avant la barre » n'est donc vrai que pour « une fois par partie ». Le rapport ne cite que la voix en avance de 40 ms. Rien ne se tait. Le témoin `control_aPassagePastTheEndStillMakesTheTakeLonger` fige cette longueur sans dire la mesure en trop.
4. gêne, vient du lot, au rapport mais sous-estimée : bout rechanté perdu quand une coupe a laissé la voix en avance. « 245 ms au plus » est faux aux tempos lents : la perte vaut l'avance laissée, soit une demi-croche, bornée à 300 ms. Calculé : 125 ms à 120 BPM, 250 ms à 60, 300 ms à 40 (le minimum permis). Perte réelle d'une fin de mot, mais la voix entière reste dans « Prises ».
5. détail, nouveau, pas au rapport, `passage` (`until = sung - fade / 2`) : quand la prise est coupée sur la barre, les 10 dernières ms reviennent en fondu à l'ancienne voix, à plein niveau au dernier échantillon. Pas de clic par la pente ; le fondu de sortie d'office (10 ms) la couvre. Audible au pire si ce fondu est réglé à zéro.
6. détail, tests : `C18t74RealignTest` accepte 50 ms d'écart après « Refaire » ; il prouve que le passage entre dans la boucle, pas qu'elle garde ses pas. Aucun test n'enchaîne « Recaler » puis « Refaire » sur une boucle « une fois par partie » à 110 BPM ; le calcul dit que c'est juste.
7. gêne plutôt que détail, déjà là, au rapport : une boucle déjà allongée par l'ancien défaut reste muette une passe sur deux, et la refaire ne la répare pas. La prise d'avant, si elle est encore gardée, la remplace.

## Vérifié sans défaut
Débordement, prise vide (rend null, le passage va dans « Prises »), stéréo et mono, 44,1 kHz, voix en retard, passage au milieu, prise laissée en route, reprise à l'ouverture : rien à redire. Les 12 tests de `C18t74PassageTest` portent sur le vrai `passage`, dont 3 témoins, comme annoncé. Les autres limites du retour (coupure en recalant pendant la lecture, son étiré deux fois) sont justes et bien pesées.

## Non vérifié
- Les « rouge puis vert », les 2902 tests, la garde transverse et le self-test : lus au rapport, pas rejoués.
- Le son : rien d'écouté ; l'étirement natif est imité dans le test. Écran et captures non regardés.
- La fusion à blanc avec C18T-85, non refaite.

## Relecture neuve pour le paquet 52 (2026-12-25)
La relecture précédente porte sur `a3fbc3f6f4d88aeb568e5286c01e198d010e980f`. Un autre relecteur neuf a lu ce qui a changé depuis, par git seul, sans test.
- Dix fusions : neuf propres, une résolue à la main (`33bf3a571a`, T18-01), conflit dans `RhythmViewModel.kt`, résolution juste ligne par ligne.
- `realignTake` est passé intact dans `RvmAudioEdit.kt:70`, sans double. Les deux tests propres au lot sont identiques octet pour octet ; `passage` et `offTempo` sont conservés.
- Contre le lot 43 (`3c9347c782`), hors `docs/` : exactement cinq fichiers, tous dans « fichiers: ».
- Détail : « tests: » ne nomme pas les quatre classes du lot dans `project-model` (`C18t74AudioTest`, `C18t74FreezeTest`, `C18t74OctaveTest`, `C18t74PartsTest`) ; le module entier est joué au pré-vol du paquet.
- Pas vérifié : la compilation, et le code des lots fusionnés.
- Tests joués par la discussion du paquet 52 sur `ee0225137a` (même code) : 45 joués, 0 rouge.

Verdict : 0 bloquant, 0 grave

relu : cdb11d5bc1c0a0f64e05b5be6c0513493dac7d46

**Qui relit** : un sous-agent relecteur, qui n'a pas écrit le code, en lecture seule. Quatre passages ; deux réparations suivent ses constats.

**Lu** : au premier passage, le diff entier du lot (b43e30d3 à 222058cd), `ChordTrack.kt`, les zones touchées de `Scenes.kt` et `SongTimeline.kt`, les tests, la fiche, la décision et les appelants ; ensuite, chaque changement jusqu'à cdb11d5b, dont le rapport.

**Passages**
- Premier (222058cd) : 0 bloquant, 0 grave ; quatre constats mineurs, rendus dans le rapport.
- Deuxième (f1efc00a) : un moyen, « Ma mélodie » en 3/4 allonge les autres parties d'une mesure. Réparé : rouge b520c203, vert ead6db30.
- Troisième (88e47611) : un moyen, la partie montrée s'allonge aussi quand « Ma mélodie » est la première piste ajoutée. Réparé : rouge c0084f89, vert c2a7c436. Le relecteur reconnaît s'être trompé au deuxième passage en disant que l'ajout d'une piste n'allonge pas la partie montrée.
- Quatrième (cdb11d5b) : réparation bonne, test juste, phrases exactes.

**Constats restants**
- Moyen, hors de la liste du lot : en 3/4 et 2/4, `Tracks.kt:134` (première piste ajoutée) et `Tracks.kt:223` (piste dupliquée) écrivent 16 pas, ce qui allonge une partie d'une mesure. Noté « non pris » dans le rapport.
- Mineurs : la reprise gardée par une deuxième moitié déplacée, dupliquée ou restée seule ; la comparaison de deux scènes avec leur mémoire d'accords ; le compte de la deuxième moitié dans le plan et le tuto. Écrits dans le rapport.
- Mineur : la décision dit que la piste dupliquée prend 16 pas en 3/4, sans préciser que c'est seulement dans les parties où elle n'a pas de notes (le rapport le précise).

**Limites** : aucun test joué par le relecteur ; les totaux des passages de tests ne se vérifient pas en lecture ; rien écouté ni vu à l'écran.

Verdict : 0 bloquant, 0 grave

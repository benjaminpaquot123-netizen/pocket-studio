# Relecture neuve : lot C18T-68

relu : 76ebe271dce184d5fa3ca2b75b055f758117403a

## Relecture à la porte du paquet 50

Tête lue : 76ebe271dc, contre 47eb06370f. Lecture seule : aucun test joué.

- Fusion : refaite avec `git merge-tree`. 14 conflits, tous des catalogues ; hors conflits, la tête est exactement la fusion propre des deux parents. P n'avait touché ni `PartIntents.kt` ni `PartSheet.kt` depuis la base du lot.
- Textes : 257 catalogues comparés clé par clé (base, lot, P) : aucune phrase perdue ni changée, aucun doublon. 3184 JSON valides. `I18n.kt` identique à P, 91 zones une fois chacune. Aucun marqueur de conflit.
- Code : tout ce qui est appelé existe dans P ; rien de P n'est défait. Projet rendu inchangé quand les scènes ou les parties sont toutes prises. Aucun texte neuf, moteur non touché.
- Depuis « relu » (dbe4c7d5) : seul le fichier de relecture a été ajouté. « fichiers: » correspond au diff.
- Gêne, déjà écrite au rapport : une prise qui déborde un peu sur la fin suffit à retirer la basse, la fin peut alors être silencieuse. Le lot 69 le règle : faire entrer 69 avec 68.
- Gêne, déjà écrite : la variation jouée seule en boucle n'a pas la voix ; elle l'a dans le morceau.
- Dépôt public : ni secret, ni audio, ni nom à cacher (noms de fichiers inventés dans les tests), ni lien symbolique.

## Relecture d'avant l'absorption
relu alors sur dbe4c7d5

Relecteur neuf, en lecture seule, sans lancer de test. Code lu à `4cec9d23` ; depuis, seul le rapport du lot a été ajouté, relu à `dbe4c7d5`. Une première relecture, avant `385eb8c2`, avait trouvé 2 graves : le retour d'« Énergie » pouvait rendre la batterie d'une autre partie, **corrigé** par `385eb8c2`, preuve `C18t68PartsModelTest#energyGivesThePartsOwnDrumsBackBeforeAnothersSameDrums` ; une prise refaite sur la scène d'une variation reste muette, **ramené à une gêne** (constat 2) et non corrigé, parce qu'une prise va par défaut sur le morceau et s'entend.

## Les 8 défauts et le reste de C18T-25 : phrases tenues
1. C18-rythme-196 : la variation, le break et la fin gardent la voix et le passage de la chanson (limite : constat 2).
2. C18-rythme-202 : la batterie choisie revient de 4 à 3, scène renommée comprise (cas limite : constat 8).
3. C18-rythme-204 : une partie sans batterie fait entendre le fill seul.
4. C18-rythme-205 : le break et la fin lisent ce que chaque piste joue vraiment, sans kick ni basse.
5. C18-rythme-207 : il reste toujours un son (cas limite : constat 1).
6. C18-rythme-410 : la brique rendue indépendante a ses propres coups (suites : constats 4 et 7).
7. C18-rythme-206 : la première piste ne reste que si c'est une basse.
8. C18-rythme-324 : les boucles propres des pads gardent leurs coups pendant le fill.
9. Reste de C18T-25 : le fill d'une autre partie ne grise plus le bouton (cas limite : constat 10).

## Constats
1. gêne, `PartIntents.kt` (`recordingHeard`) : tout recouvrement compte, même d'un temps, et une piste muette aussi. Kick et basse, une prise qui déborde un peu : « Ajouter une fin » retire la basse, presque 4 mesures de silence, alors qu'elle restait avant ce lot.
2. gêne, limite écrite : après « Variation », la nouvelle scène bouclée seule n'a plus la voix ; une prise faite exprès sur la scène, ou une case Remix posée ensuite, reste muette dans cette partie.
3. gêne, `RhythmViewModel.kt:2217-2223` (interdit au lot) : « Depuis ma prise » cherche la partie sans lire ses pistes gardées ; l'ancienne scène peut jouer seule.
4. gêne : après la variation d'une brique de fill, un break ou une fin répète le roulement, et « Fill à la fin » redevient actif sur la partie d'avant.
5. détail : partie d'une seule mesure sans batterie, fill puis break, la batterie de la scène revient.
6. détail, `Scenes.kt` (interdit au lot) : fill d'une partie muette, un coup ajouté ensuite dans la dernière mesure de la scène est recopié dans le fill.
7. détail : variation d'une brique « Fill + », l'énergie affichée passe à 3 alors que le son garde la couche.
8. détail : couche « + » retouchée à la main et deux scènes du même nom, une autre batterie peut revenir.
9. déjà là, gêne : variation d'une partie à l'énergie 4, ou mixée par une prise Live, la batterie vient toujours de l'autre scène.
10. déjà là, détail : une voisine d'une mesure, de même scène, avec son propre fill, grise encore le bouton.
11. déjà là, détail : batterie de 8 pas, la seconde moitié du fill perd les autres pads.

Vérifié sans défaut : aucune perte de données ni plantage trouvés à la lecture, projet inchangé quand les 24 scènes ou les 128 parties sont prises.

Rapport du lot : fidèle au code et aux constats. Trois oublis, écrits ici : une fin posée après une brique de fill rendue indépendante répète aussi le roulement (constat 4) ; le constat 9 vaut aussi pour une partie mixée par une prise Live, et encore après le retour à l'énergie 3 ; les tests manquants ci-dessous.

Non vérifié par le relecteur, qui n'a rien lancé : les résultats de tests du rapport, sa phrase sur les fills de l'assistant (`DrumArrangement.kt`), le caractère « hérité » des rouges restants, le départ de la batterie dans le moteur quand deux parties de même scène se suivent. Sans test : 24 scènes et 128 parties pleines, enregistrement puis relecture du projet, prise qui déborde sur la fin.

Verdict d'alors : 0 bloquant, 0 grave

Verdict : 0 bloquant, 0 grave

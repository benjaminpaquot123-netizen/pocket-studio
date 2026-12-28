# Relecture neuve : lot C18T-22

relu : c9d12513c012a9d89b4cbd0db79789f9ec6cb286

## Relecture à la porte du paquet 50

Tête lue : 0b4328dc47, contre a63c85360b. Lecture seule : aucun test joué, rien compilé.

- Fusions : les cinq (paquet, 60, 62, 68, 69) refaites avec `git merge-tree`. Un seul conflit, `PadLiveScreen.kt` : `SOUNDS_LAND_MS` et `padWithRoom` y sont déclarés une seule fois chacun. Hors conflit, chaque résultat est exactement la fusion propre des deux parents.
- Travail des autres lots : les sept fichiers de code du lot et ses tests n'ont pas bougé depuis sa tête relue (683b919140). Rien n'y est défait.
- Textes : JSON valides, aucune clé en double, aucune clé française absente d'une langue ; 91 zones une fois chacune ; aucun marqueur de conflit. Le lot n'ajoute aucun texte.
- Code propre au lot : les fonctions appelées existent encore ; les champs neufs des versions sont facultatifs, donc les anciens projets se relisent. Moteur audio non touché.
- Gêne, neuve (lue, non rejouée) : `Performance.kt`, `writeTake`. Un effet relâché, puis retouché et relâché dans le tout dernier temps d'une prise : « allumé » s'écrit juste après la fin, et le dernier « éteint » est jeté. L'effet peut rester allumé si le morceau continue après la prise. Avant le lot, ce cas finissait éteint. Rare.
- Gênes déjà écrites au rapport : vider la case d'un son joué partout, avec trois briques ou plus, le retire de toutes ; `withoutSounds` ne nettoie pas les versions.
- Depuis « relu » (27c2330772), hors fusions : seule la relecture a été ajoutée. « fichiers: » correspond au diff du lot.
- Dépôt public : ni secret, ni audio, ni lien symbolique vu ; noms de sons inventés dans les tests.

## Relecture d'avant l'absorption
relu alors sur 27c2330772e9af868fc33cf2b2197c4923f19576

Faite par un relecteur neuf, en lecture seule, en deux passages : le lot à f2f9cd8e7, puis la correction `f2f9cd8e7..6dc139c4a` et le rapport (83f736728). Le commit nommé en tête ajoute seulement les retouches de texte demandées au second passage (deux commentaires de test, une phrase des décisions, une ligne du rapport) ; le relecteur ne les a pas relues. « Réglé » veut dire : tenu à la lecture du code et des tests, pas constaté par un testeur.

## Trouvé au premier passage, réglé en 6dc139c4a
1. Grave, **corrigé** (constat fermé par le relecteur au second passage) : le son d'un passage que seule une version nomme était effacé par le ménage et absent du .zip. `versionSampleFiles` le nomme maintenant.
2. Moyen : le chemin « même morceau séparé », l'aller-retour du fichier et la version sans les champs neufs n'étaient pas testés. Ils le sont.
3. Mineur : une ancienne version de la même musique était gardée deux fois. La neuve remplace l'ancienne.

## Trouvé au second passage, retouché dans le commit nommé en tête
- Mineur : trois des cinq tests ajoutés étaient verts d'emblée, le rapport ne le disait pas.
- Mineur : deux commentaires de test promettaient plus que le test.
- Mineur : la décision sur les versions d'un autre morceau séparé était inexacte pour une voix que la version connaît.

## Reste
- Mineur, hors liste : `LivePads.kt`, `withoutSounds` ne retire pas des versions un passage dont le son manque dans un .zip importé (rapport, « Non pris »).
- Non recoupé par le relecteur : la preuve rouge de chaque ligne pour 19a0a135d, et l'héritage des 14 clés sans emploi (cohérent : aucun `tr(` ajouté ni retiré).

## Self-test et garde transverse (joués par l'équipe)
- `scripts/bench/selftest.sh` sur 83f736728 : 401 verts, 0 rouge, 168 sautés. Il a fini après le second passage : le relecteur n'en a pas lu le résultat. Depuis, seuls des textes et deux commentaires de test ont changé ; `C18t22VersionModelTest` rejoué, vert.
- `scripts/bench/garde-transverse.sh` sur 6dc139c4a : 48 classes, 757 tests, verts ; sa partie « langues » est rouge (code 1) à cause du seul `I18nCatalogTest.noTranslationIsLeftUnused` : 14 clés, toutes héritées, aucune née de ce lot.

Verdict d'alors : 0 bloquant, 0 grave

## Relecture neuve pour le paquet 52 (2026-12-25)
La relecture précédente porte sur `0b4328dc472a8a55297f0751e6aa0508d4c98c33`. Un autre relecteur neuf a lu ce qui a changé depuis, par git seul, sans test.
- Une fusion depuis, `c9d12513c0`, qui prend T18-01 (`641d4c2c3b`). Un conflit, dans `PadLiveScreen.kt` : deux déclarations dans un autre ordre ; aucune ligne perdue, code identique à celui de T18-01.
- Aucun constat : ni moyen, ni mineur. Rien d'exécuté par ce relecteur.
- Tests joués par la discussion du paquet 52, sur le même code (`3c9347c782`) : `C18t22*`, `C18t43*` et `PadLive*`, 559 joués, 0 rouge, 278 sautés (sièges, hors d'un tour).

Verdict : 0 bloquant, 0 grave

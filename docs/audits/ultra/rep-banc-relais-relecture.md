# REP-BANC-RELAIS : relecture neuve

relu : dfb59bf3680f490f568efa7632497e781698bc87

Lu : `scripts/bench/lots-ouverts.sh` et `scripts/bench/test_lots_ouverts.sh` en entier à 62371e7d47, puis tout ce qui a changé jusqu'à la tête relue (b7e7f596a) ; la fiche ; `docs/audits/ultra/rep-banc-relais-rapport.md` en entier.

Joué sur la tête relue : le test ciblé (0 rouge) ; les histoires des constats 1, 2 et 5 à la main dans des dépôts jouets ; 853 histoires au hasard (2 à 4 lots, 7 étapes), toutes les paires, comparées à une vraie fusion git de chaque paire : 325 acceptées, aucune avec un conflit, aucune erreur bash (seuls les conflits ratés sont cherchés, pas les refus à tort). Joué à 62371e7d47 seulement : les constats 4 et 6, 625 autres histoires au hasard (même résultat), le vrai dépôt (13 lots `rep`, sortie 0, 1,2 s). Pas rejoués : `selftest.sh`, les contrôles rapides ; leurs résultats dans le rapport ne sont pas vérifiés ici.

## Constats de la relecture précédente
1. **Grave : corrigé.** Deux lots côte à côte réunis par un troisième, puis l'un avance ailleurs (code ou simple rapport) : toujours refusés, pour toutes les paires et avec `--branche` sur chacun ; pareil s'ils partent d'un même lot. Le test le couvre.
2. **Moyen : corrigé pour le conseil, refus gardé exprès.** `trois` est toujours refusé contre `un`, mais le message dit maintenant de fusionner `deux` dans `trois`. Conseil suivi (`un` dans `deux`, puis `deux` dans `trois`) : tout passe.
3. **Moyen : corrigé.** Le rapport nomme le bon code, dit 7edaa5643 « insuffisant », donne les limites de son oracle et explique le refus gardé du constat 2. Ses commits cités existent ; ses trois limites sur `--branche` et sur un prédécesseur déjà entré sont vraies (rejouées).
4. **Moyen, ancien : non corrigé**, hors du défaut de la fiche. `scripts/bench/lots-ouverts.sh:96` (`own`) : `a` renomme `src/f`, `b` le change : sortie 0 ; avec `a` seul, `--libres src/f` dit libre.

Dit par l'auteur, vérifié : la chaîne dont le lot du milieu a fusionné le premier et les deux lots côte à côte réunis par un troisième ont bien le même graphe (mêmes commits, mêmes parents dans le même ordre, comparés par programme). Refuser les deux est le choix sûr. Le conseil est bon pour la chaîne ; côte à côte, son « si … est parti de … » est faux et le « sinon » (attendre) s'applique : correct.

## Constats neufs
5. **Moyen : corrigé** (b7e7f596a), `scripts/bench/lots-ouverts.sh:194` : le conseil de `settled` effaçait le bon. Histoire : `un` change `f` ; `deux` part de `un` et change `f` ; `trois` part de `deux` ; `un` corrige `f` ; `trois` fusionne `un` lui-même ; `deux` avance ailleurs. Attendu pour `deux` et `un` : « fusionne la tête de un dans deux ». Observé à 62371e7d47 : refus juste, mais « si deux est parti de trois, fusionne la tête de trois dans deux ; sinon … attend l'entrée du premier » : `deux` attend pour rien. Fusionner `un` dans `deux` suffit (rejoué : la paire passe). Rejoué sur la tête relue : le message contient les deux conseils, dont le bon ; conseil suivi, la paire passe. Le test le couvre.
6. **Mineur, ancien**, `scripts/bench/lots-ouverts.sh:96` (`--no-merges`) : un fichier changé seulement dans un commit de fusion n'est pas vu. `a` change `f` à la main en fusionnant la base, `b` change `f` : sortie 0, alors que git donne un conflit. L'ancien script fait pareil. Non corrigé, noté dans le rapport.
7. **Mineur, neuf**, `scripts/bench/lots-ouverts.sh:194` : le message mis bout à bout est long (jusqu'à quatre « si »). Dans la chaîne du constat 2, il dit d'abord le bon (« deux dans trois »), puis aussi « si trois est parti de un, fusionne la tête de un dans trois » : `trois` ne part de `un` qu'à travers `deux`, un lecteur pressé peut s'y tromper. Le refus, lui, reste juste.

## Phrases d'acceptation
1. Tenue sur les histoires jouées.
2. Tenue sur les histoires jouées, sauf renommage (constat 4) et changement fait dans une fusion (constat 6), deux trous anciens.
3. Tenue (cas du test ciblé), sauf renommage (constat 4).
4. Tenue sur les histoires jouées, y compris celle du constat 5 ; message long dans une chaîne de trois (constat 7).

Reste ouvert : un moyen ancien, hors fiche (4), et deux mineurs (6, 7).

Verdict : 0 bloquant, 0 grave

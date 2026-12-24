# Relecture neuve : lot C18T-44

relu : 16822ffac4c05ddee526565d3d79c004cac0545b

## Relecture à la porte du paquet 50

- Tête lue : 16822ffac4, contre 61c819afe5. Lecture seule, aucun test joué.
- **Le lot 74 n'est pas dans cette branche**, contrairement à la consigne : 30 commits manquent, dont tous ceux de son code. Sa réunion avec le 44 n'est donc pas jugée ; un essai de fusion à blanc ne donne aucun conflit de texte, rien de plus.
- Fusion d'absorption refaite à blanc : aucun conflit, résultat identique. Depuis l'ancienne relecture : son compte rendu et cette fusion, rien d'autre.
- Lots portés : 68, 69, 70, 80, 31, 60, 62, 75 entiers ; du 66, tout le code, sans sa dernière fusion. `ci.yml` et `PadLiveScreen.kt` sont identiques à la tête du paquet ; `padWithRoom` et `SOUNDS_LAND_MS` y sont une seule fois.
- Textes : catalogues valides, 91 zones une fois chacune, aucune phrase perdue ni vide ; les textes ajoutés trouvés dans le code sont dans toutes les langues.
- Code propre au lot relu : numéro de version, « Quoi de neuf » traduit, reprise du tuto en tête, pastille du mode, rail, pavé du tempo. Aucun bloquant ni grave trouvé.
- **Rouge prévu si le 44 passe sans le 26 ou le 43** : `RepT17PadliveStillPadsTest#thePadsOnlyGrowWhilePlusFolds` est encore là ; le lot 31 l'annonce rouge et c'est le 26 (porté par le 43) qui l'enlève. À mettre dans le même train.
- Gêne : l'annonce « Nouvelle version 0.… » (AppRoot.kt:4782) garde l'ancien numéro, alors que les réglages disent v37.7. Le rapport le dit.
- Gêne : près de la pastille, un nom de morceau long peut rétrécir ou disparaître. Le rapport le dit.
- Détail : la liste des nouvelles traduites est à refaire à chaque version, sinon le texte reste en français.
- « fichiers: » correspond aux fichiers du lot. Aucun secret, audio, nom interdit ni lien symbolique trouvé.

## Relecture d'avant l'absorption
relu alors sur 1fa9b289de760d765f37df314ee851b1a91a862b

## Relecture à la porte du paquet 50

- Lu : `1fa9b289de`, ses six fusions récentes (31, 69, 68, paquet `a63c85360b`, 60, 62), les douze fusions plus anciennes du lot, et le code propre au lot. Lecture seule, aucun test joué.
- Six fusions récentes refaites : aucun conflit, résultat identique à la fusion propre. `padWithRoom` et `SOUNDS_LAND_MS` : une seule fois chacun. Aucun marqueur de conflit.
- Dans les dix fichiers de code et de test existants du lot, rien n'a bougé depuis l'ancienne relecture ; le paquet n'y a rien changé, donc rien n'est défait.
- Textes : catalogues valides, 91 zones une fois chacune, les cinq phrases du lot remplies dans les 14 langues. Une phrase du paquet n'est plus là (« Basse arrêtée : relance-la depuis la colonne Acide. »), retirée par un lot porté : plus aucun code ne l'emploie.
- Code relu (rail, barre du bas, pastille du mode, pavé du tempo, carte du cours, nouveautés, version) : rien de bloquant ni de grave. Rien ne touche le thread audio ni les données.
- Gêne : les réglages disent maintenant « v37.7 », mais l'annonce de mise à jour dit encore « Nouvelle version 0.… » (`AppRoot.kt:4782`). La mise à jour n'est pas en cause, seul l'affichage diffère. Le rapport le dit (V1-268 partiel).
- À régler avant la CI : la branche porte le 31 et garde `RepT17PadliveStillPadsTest#thePadsOnlyGrowWhilePlusFolds`, que le rapport du 31 dit rouge. Il faut le 26 dans le même paquet, ou retirer ce test avec une ligne datée.
- Détail : le rapport ne cite pas les six fusions récentes. Sa ligne « fichiers: » correspond aux commits propres du lot. Les têtes des 34, 51, 55 et 70 ont avancé depuis, en documents seulement.
- Détail : en arabe, la première nouveauté dit « le Remix n'est plus muet », pas « ne joue plus les muets ».
- Secrets, sons, liens symboliques : aucun vu.

## Relecture d'avant l'absorption
relu alors sur 6e88408a6502de57903a41b34da9e28c6b5cc36f

## Méthode
Troisième passage du même relecteur, qui n'a pas écrit le code. Lus : les commits rouges et verts du lot, le code touché et ses appelants, les 14 catalogues, les tests `C18t44*`, la décision, le rapport, dix captures prises avant `4129de49e`, et les journaux des tests, de la garde transverse et du self-test.
Je n'ai joué aucun test, rien compilé et rien essayé sur un téléphone. Ce qui est dit « par calcul » vient d'un petit calcul de largeurs avec les polices de l'appli, comparé aux 540 mesures de la barre du haut laissées par l'équipe, pas d'un écran.
Depuis le code `4129de49e`, seul le rapport s'est ajouté (`git diff`).

## Phrases d'acceptation
« Tenue » veut dire : à la lecture du code, et par un test vert. Un testeur neuf doit encore le constater.
- V1-087, « Quoi de neuf » en arabe : tenue. Traductions relues sans locuteur natif.
- C18-langues-01, noms du rail, téléphone couché : tenue.
- V1-198, pastille du mode sur tablette : tenue.
- V1-250, « Eenvoudig » à 130 % : tenue.
- V1-224, pavé du tempo en arabe : tenue.
- V1-236, carte du cours commencé : tenue à la taille normale ; ni 200 % ni très petit téléphone joués.
- V1-088, onglets du bas à 200 % : tenue. Ma première relecture disait « déjà fait » : c'était faux, les noms étaient rouges en mode complet. Seul `C18t44BarTutoTest` était vert d'emblée.
- V1-211, écart avec le bord : tenue.
- V1-268, même numéro partout et compte des restants : non tenue en entier, le rapport la dit partielle (constat 1).
- V1-126, mot « Décompte » : non prise, fichier hors liste.

## Fichiers et secrets
Les fichiers touchés sont ceux de la liste du rapport. Ni secret, ni audio, ni nom de vendeur vus dans le lot. `app/screenshots/c18t-44/` n'est pas suivi par git et ne doit pas entrer.

## Vérifications du rapport
- 488 tests, 0 rouge : exact, passe jouée après le commit vert.
- Garde transverse : exact, 48 classes et 757 tests verts. La partie langues est rouge sur le seul `noTranslationIsLeftUnused` : neuf clés, aucune de ce lot.
- Self-test : exact, 401 verts, 0 rouge, 0 en quarantaine, 168 sautés. L'arbre joué ne diffère du code `4129de49e`, hors documents, que par les captures non suivies et un fichier son d'un ancien siège, absent.
- Fusions, lignes citées et tests nommés : exacts.
- Rouges d'avant : vus dans les journaux pour les deux tests de la relecture précédente. Ceux du premier commit rouge sont repris du rapport, je n'en ai pas vu la sortie.
- Trois phrases étaient fausses ou incomplètes dans la première version du rapport (`3933d9942`). Elles sont corrigées dans `6e88408a6`, relu ligne à ligne, rien d'autre n'y change :
  - `:project-model:test` sur `5ffd23972` : l'unique rouge portait alors sur 14 clés, pas neuf. Par soustraction, cinq venaient de ce lot ; `9418fd656` les a réglées.
  - Nom très long dans la rangée du haut : il ne finit pas par « … », il rapetisse puis disparaît (constat 5). L'erreur venait de mes deux premières relectures.
  - Nom disparu à 200 % sur 393 dp : 12 langues avec une partie affichée, 13 sans partie.

## Constats de la première relecture
1. V1-268 : **ouvert**, grave selon la grille, effet réel moyen. Ancien, hors des fichiers permis, déclaré partiel par le rapport : non compté au verdict. `AppRoot.kt:4782`, `app/build.gradle.kts:103`, `ci.yml` (vers la ligne 899) et `BenTestActivity.kt:173` gardent leur propre numéro ; le compte des restants n'est pas pris.
2. Noms du rail coupés avec une police agrandie : **fermé**, `Spaces.kt` (vers 361) et `C18t44RailLangTest`. « Herramientas » et « Ferramentas », que j'avais cités, ne sont pas des noms du rail.
3. « Minha música » à la limite de sa case : **fermé**, 76 dp pour 74.
4. Pastille jugée sur une autre largeur que la barre dessinée : **fermé**, `TopBar.kt` (386 à 409) et `C18t44BarNameTest`. Les mesures d'avant et d'après montrent le nom revenu à 393 dp dans toutes les langues.
5. Nom long dans la rangée du haut : **ouvert**, mineur, de ce lot, par calcul. `TopBar.kt` (vers 401) élargit la pastille sans regarder si le nom tient encore, et peut lui prendre jusqu'à une vingtaine de dp. La rangée n'écrit jamais « … » : le nom rapetisse, passe sur deux ou trois lignes, puis disparaît et laisse le dossier seul. Exemple : « Geburtstagsüberraschung », en néerlandais, mode Simple, écran de 393 dp. Il faut un seul mot de plus de vingt lettres environ ; les noms ordinaires essayés restent. Aucun test ne le couvre. Dit dans le rapport.
6. Pastille du Live à sa largeur d'avant, `LiveScreen.kt:780` : **ouvert**, mineur, ancien, hors liste.
7. Remix en partie sous le bord bas à 360x780, cours commencé : **ouvert**, mineur, de ce lot, dit dans le rapport.
8. Tests un peu larges (10 sp admis sur tablette, pavé vérifié de 1 à 9 seulement) : **ouvert**, mineur, de ce lot, aucun défaut visible derrière.
9. `changelog.hi.txt` resté à une version ancienne : **ouvert**, mineur, ancien, hors liste.
10. Règle « changelog, liste et 14 catalogues ensemble » : **fermé** pour le lot, proposée au chef dans le rapport.

## Constats
- A. **Mineur, prouvé par calcul**, de ce lot, ouvert. `TopBar.kt` (400 et 409) : la pastille est jugée avec 2 dp de plus que ce qui est dessiné. Entre 504 et 519 dp de rangée utile, « A · Couplet » peut devenir « A » et ↶ ↷ apparaître. Aucun bouton ne se perd. Dit dans le rapport.
- B. **Mineur, prouvé par lecture**, trou de test, ouvert. `C18t44RailLangTest` joue sept noms sans « Structure » ni « Live », dans des cases de 51 dp ; les cases de 40 à 44 dp ne sont jouées qu'en français. Dit dans le rapport.
- C. **Mineur, prouvé par calcul**, aspect, mécanisme ancien, ouvert. Police à 200 % : « Mix » est écrit plus gros que « Mon morceau » dans le même rail. Dit dans le rapport.

Verdict d'alors : 0 bloquant, 0 grave

Verdict d'alors : 0 bloquant, 0 grave

Verdict : 0 bloquant, 0 grave

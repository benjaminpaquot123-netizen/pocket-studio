# Relecture REP-FILTRE
relu : f2c7af0676ce5877e9c3502ffd511d145065b561

La relecture précédente portait sur 2840b92aade44f4742e8ba355d2379abf5681592 ; ses constats sont gardés tels quels ci-dessous. La fusion avec le paquet 55 a sa section, à la fin.

Le code avait été relu sur e4bb664916bd8d595c42777a139f59ee625ba017 ; il est identique (`git diff` vide sur `app`, `project-model`, `engine` et `scripts`). Depuis, deux commits de textes seulement, relus ligne à ligne : cdf610a029 (rapport et décisions) et 2840b92aad (rapport, deux phrases).

Méthode : lecture seule du code propre au lot (6a07889175..HEAD, premier parent, sans les fusions), de ses tests, du rapport, des décisions, de la fiche et des deux rapports de sièges ; comparaison par script des textes des 14 langues ; fusions rejouées par git (`--remerge-diff`) ; sondage de quelques écrans texte et images des sièges. **Aucun test ni Gradle lancé** : quand un test est cité en preuve, il a été lu, pas joué.

## Constats
1. **Moyen** (avoué, « Restes ») · `app/src/main/java/com/pocketstudio/app/tuto/TutoController.kt:951`. Panneau replié, après « Créer la partie « Drop » », on lit « Partie « Drop » créée (copie du Groove). » à la place de la consigne : il faut toucher « Lire » pour savoir quoi dessiner. RF-7 l'a réparé pour « Poser ce qui manque » (l. 953, `reported`), pas pour ce bouton. Le test écrit pour ça a été ajouté puis retiré (220b441e0f, fb24c0ce6b).
2. **Moyen** (avoué ; lu, pas joué) · `TutoController.kt:965`. Le bouton neuf « Mettre « Drop » dans le morceau » passe par `fulfilNeed`, qui rouvre la carte en haut de « COURBES », comme « Aller dans la partie ». Si le graphe était à l'écran, il en sort et il faut redescendre. Le défaut de fond est ancien (5 glissés mesurés sur l'autre bouton, rejoués sur la base selon le rapport) ; le lot lui ajoute une entrée. Rien n'est perdu et l'étape reste faisable. Si un siège compte plus de 3 gestes sur ce bouton-ci, la règle du banc en fera un grave neuf.
3. **Moyen** (avoué depuis cdf610a029, « Restes », pas réparé ; lu, pas joué) · `project-model/src/main/kotlin/com/pocketstudio/model/tuto/TutoChecks.kt:1823`. `curveAway` compte des points (`points.count`) et les compare à un nombre de mesures (`n * 3 / 4`). Avec « 1 point par temps », il y a 4 points par mesure : une courbe qui ne couvre qu'environ un cinquième du Drop passe pour « à sa place ». Si sa forme n'est pas bonne, l'étape ne se valide pas et le tuto ne dit plus sur quelles mesures dessiner. Il faut avoir changé le réglage des points, ou une courbe venue d'un geste enregistré. Remède : compter les mesures distinctes. Aucun test du lot ne joue une courbe à un point par temps.
4. **Moyen** (avoué) · panneau déplié, la phrase qui dit où dessiner est sous « Lire la suite » (siège couché, 218 puis 219). Replié, elle est lue tout de suite (217).
5. **Mineur, corrigé** dans 2840b92aad · `docs/audits/ultra/rep-filtre-rapport.md:33`. Le rapport donnait 60 dp pour la hauteur de la rangée, puis (cdf610a029) pour la largeur de « Précédent » et « Suivant » à 100 %. Il dit maintenant ce que fait le code : à 100 %, c'est « Chapitres » qui passe de 52 à 60 dp de large, hauteur 48 dp (`TutoPanel.kt:619`, `622`, `636`, `2257`, `2261`) ; les flèches n'ont 60 dp à côté du gros bouton qu'à partir de 150 % (l. 2187-2195). `docs/decisions/rep-filtre.md:13`, corrigé dans cdf610a029, est exact ; 48 dp y est la hauteur demandée.
6. **Mineur** (avoué depuis cdf610a029, au chef de trancher) · `app/src/benTest/java/com/pocketstudio/bentest/RecetteReprise.kt:18`. La consigne CMA-47 dit maintenant « Va dans l'onglet « Structure », « Parties » : trois fois le « + » de sa ligne » : plus de verbe, et « sa ligne » ne dit plus de quoi. Benjamin lit cette phrase. Proposé : « touche trois fois le « + » de la ligne du Drop, pour lire « × 4 » ».
7. **Mineur** (test ; avoué depuis cdf610a029) · `app/src/test/java/com/pocketstudio/bentest/SimuConsignesTest.kt:635`. Le toucher du dernier « + », jugé fragile et remplacé dans `SimuCma47EtatsTest`, est resté ici, sans la vérification « un seul « + » ».
8. **Mineur** (avoué depuis cdf610a029 ; lu seulement) · `app/src/main/java/com/pocketstudio/app/mixer/MixerScreen.kt:603-620`. La hauteur est réservée pour les textes à 0 et 1 courbe, pas pour « %d réglages bougent tout seuls. ». Si ce texte prend une ligne de plus que les deux autres (langue longue, grande police), le graphe peut encore bouger au passage de 1 à 2 courbes.
9. **Mineur** (avoué, dit en entier depuis 2840b92aad ; lu seulement) · `project-model/src/main/kotlin/com/pocketstudio/model/tuto/TutoKind.kt:646-647`. Une courbe « Par partie » même vide sur ce réglage, ou un morceau déjà à 128 parties, et le bouton « Mettre « Drop » dans le morceau » n'est pas proposé. Impasse non prouvée : la partie se range à la main (à 128 parties, il faut d'abord en retirer une).
10. **Mineur** (au chef de trancher) · les 25 commits propres au lot portent un lien de session dans un dépôt public. Déjà dans les « Restes ».

Cherché sans rien trouver : plantage, projet perdu ou modifié sans geste, étape réussie à tort, étape infranchissable. Les boutons du tuto passent par `edit { }`, donc par l'annulation ordinaire ; mettre le Drop dans le morceau l'ajoute à la fin et les courbes déjà là gardent leurs parties.

Langues : les 14 `c18t_04.json` sont lisibles, mêmes 3 clés, paramètres gardés, rien de vide ni resté en français.

Secrets, audio, noms : recherche par motifs dans les messages et les lignes ajoutées par les commits du lot : aucun secret, aucun nom de modèle hors l'adresse du lien de session (constat 10) ; aucun fichier audio ajouté.

## Phrases d'acceptation
1. S2-1, « Morceau » en vue : **tenue** (`SimuCma47EtatsTest#songButtonShownAfterTheSetting`, `Wide`, `Small` ; siège couché, 215 : « Boucle », « Par partie », « Morceau » entiers).
2. S2-2, la courbe suit le doigt : **tenue** (`#theGraphStaysUnderTheFinger`, `Wide`, `Small` ; siège couché, 217, 225, 226). Réserve : constat 8.
3. S2-3, « Chapitres » en entier en très grande police : **tenue par ses tests seuls** (`RepFiltreRowWordsTest`, `SimuCma47EtatsTest#veryLargeText…`). Aucun siège à cette taille ; couché et 180 % non testés (avoué).
4. RF-4, où dessiner : **en partie** (`RepFiltreTutoTest#aCurveBesideTheDropSaysItsBars`, `#aCurveOverTheWholeSongSaysTheDropsBars`, `#aLoopCurve…` ; siège couché, 217). Manquent le panneau déplié sans toucher « Lire la suite » (218) et la courbe à un point par temps (constat 3).
5. RF-5, « Créer la partie « Drop » » : **en partie**, tests seuls. Le Drop est bien dans le morceau (`RepFiltreModelTest#thePartCreatedIsInTheEmptySongAndTheCurveTicks`, `SimuCma47EtatsTest#kitCardAndCreateDrop`) ; « tout de suite » ne l'est pas panneau replié (constat 1). Bouton jamais proposé aux sièges à cette étape.
6. RF-6, morceau vide : **tenue par ses tests seuls** (`SimuCma47EtatsTest`, parcours CMA-47 jusqu'à « Bravo » ; `RepFiltreModelTest`). Pas joué en siège.
7. RF-7, quel volume régler : **tenue par ses tests seuls** (`RepFiltreTutoTest#afterWhatIsMissingIsLaidIReadWhichVolume`, `InLargeLetters`, `LyingDown`). « Poser ce qui manque » jamais proposé aux sièges.

## Tests anciens remplacés
Phrase qui les remplace : le point 5, « … le Drop est dans le morceau, je peux dessiner tout de suite ».

- `SimuCma47EtatsTest#jusquAuGraphe`. Ancien : `touche("· Drop")`, puis `repeat(3) { …plus[…lastIndex].performTouchInput { click() }; poser() }`. Nouveau : `assertEquals(…, 1, plus.size)` puis `repeat(3) { touche("Une fois de plus") }`. Raison : le bouton « + … · Drop » n'est plus à toucher, et le toucher direct tombait hors de l'écran. **Pas affaibli, plus strict** ; « × 4 » toujours vérifié.
- `SimuConsignesTest`, CMA-47. Ancien : recherche du bouton « + … · Drop », assertion de sa présence, `touche("· Drop")`. Nouveau : rien à la place. L'assertion perdue portait sur le geste supprimé ; « × 4 » et la fin du parcours restent. **Légèrement affaibli** faute de « un seul « + » » (constat 7).
- `RecetteReprise.kt`, CMA-47. Ancien : « touche le bouton « + … · Drop », puis trois fois le « + » de sa ligne, pour lire « × 4 » ». Nouveau : « trois fois le « + » de sa ligne, pour lire « × 4 » ». Rien d'autre changé ; phrase bancale (constat 6).
- Tests neufs du lot dont l'attente a changé dans un commit « vert » (au moins 8 mesures devenu « × 1 » ; volume nommé « Accords ») : dit par le rapport.

## Fusions
- d5188d65dc, b585d0b6b2 et 2ad29c40d9 : mélanges automatiques, `--remerge-diff` vide. `AppSpaces.kt` et `StarterWizard.kt` ne sont touchés par aucun commit du lot : simple mélange des deux côtés, rien perdu ni ajouté.
- 6a07889175 : un seul conflit, `remix/CutScreen.kt`. Le fichier est aujourd'hui identique à celui de ab2dff43c9, et ses cinq appels d'`AutoRow` gardent `if (!CutHand.undo()) takeBack()`.
- Les commits du lot ne touchent que les fichiers listés dans son rapport (et les pièces de sièges).

## Affirmations du rapport contrôlées
- Exactes : 16 chapitres sur 16 couché et 14 sur 14 debout ; « Bravo » en 249 (écran lu) et en 183 (selon le rapport du siège) ; code testé 19a7dab1c5, identique pour `app`, `project-model` et `engine` à c3f49e6c39 et à la tête ; 215, 217 à 219, 225, 226 ; ce qui est dit « pas vu en siège » l'est bien.
- Fausse : plus aucune trouvée ; la phrase sur la rangée de boutons l'était, elle est corrigée (constat 5).
- Incomplète : plus aucune trouvée ; la phrase des « Restes » sur « Mettre « Drop » dans le morceau » l'était, elle est complétée (constat 9).
- Ajouts de cdf610a029 et de 2840b92aad : exacts.
- Affirmation du rapport sur les défauts anciens 1 et 2 du siège, qu'il classe graves (« + Intro » sous le panneau, 177 à 193 ; « Résonance », 138 à 144) : plausible, **pas prouvé**. Les commits du lot ne touchent ni `SessionScreen.kt` ni les pages de sons, et le panneau est bien replié en 138 et 177. Mais ils n'ont pas été rejoués sur la base, le lot change `TutoPanel.kt`, qui dessine le panneau en cause, et les fusions ont changé `SessionScreen.kt` depuis 6a07889175. Le rapport dit maintenant tout cela et écrit « présumés anciens » : c'est juste.
- Affirmation du rapport sur le défaut ancien 3 du siège, qu'il classe grave (« Aller dans la partie ») : rejoué sur la base selon le rapport ; l'essai était jetable, donc non contrôlable ici. Le code lu va dans ce sens.

## Pas vérifié
- Aucun test joué : ni les verts, ni les 4 rouges dits hérités, ni le rouge instable (`p5_aDoubleTouchElsewhereDoesOneThing`).
- Les 249 et 183 écrans des sièges : sondage seulement. Le siège couché annonce 253 gestes dans `rapport.md` et 244 dans `mesures.json` ; écart non expliqué.
- Constats 2, 3, 8 et 9 : lus dans le code, jamais vus à l'écran.
- La justesse fine des traductions, et le contenu des branches fusionnées.

## Relecture neuve de la fusion avec le paquet 55 (2026-12-31)

Commit lu : f2c7af0676, parents d59f1528b7 (le lot) et dac443de8f (T18-14 et paquet 55). Lecture seule, **aucun test joué**.

### Contrôlé
- Entre 2840b92aad et d59f1528b7 : un seul commit, un seul fichier, cette relecture (+62 lignes). Aucun code.
- La fusion est automatique : `--cc` et `--remerge-diff` vides, aucune retouche à la main.
- Aucun fichier ne diffère des deux parents à la fois : chacun vaut exactement celui du lot ou celui du paquet. Aucun fichier supprimé. Contre dac443de8f, hors pièces de sièges : 30 fichiers, tous dans la ligne « fichiers: » du rapport.
- Ce que le paquet change ailleurs : repères de test (`record_*`, `take_*`, `remix_back`, `part_header_note`) gardés ; textes retirés cités nulle part dans `app`, `project-model` et `scripts` ; signatures changées cohérentes avec leurs appels, à la lecture. Le tuto n'utilise pas le glossaire, donc son mot neuf « Tonalité du morceau » n'y ajoute rien.
- Modèle : le seul code Kotlin de `project-model` changé par le paquet est `SoundGlossary.kt` ; `TutoChecks.kt` et `TutoKind.kt` n'en dépendent pas.
- Textes des 14 langues : fichiers lisibles, aucune clé du lot en double dans un autre fichier.
- Tests : aucun retiré, aucun saut ajouté. Quatre tests anciens ont une attente changée par le paquet, pas par la fusion : `C18t10LegendeTest`, `L31GuideMelodyInReachTest`, `C18t26PadsTest`, `L19PerfShareCancelTest`. Les tests `bentest` du lot sont intacts.
- `CountWordsTest`, `test_portes_bases.py` et tout `scripts/` : identiques au paquet.
- Aucun lien symbolique, aucun fichier audio, aucun secret trouvé (extensions et motifs).

### Avis sur les trois défauts anciens du siège
Le lot et la fusion ne les ont ni créés ni aggravés, d'après le code. Les deux premiers restent **pas prouvés** par un rejeu sur la base. Aucun n'est réparé.
- Défaut 1 (« + Intro » sous le panneau) : les commits du lot ne touchent pas `SessionScreen.kt`, et ce que le lot change dans `TutoPanel.kt` ne vise pas la place du panneau replié sur cette page. `SessionScreen.kt` a changé depuis 6a07889175 par les fusions précédentes (noms des bouts sous une partie, fiche de partie), pas par celle-ci. Leur effet sur ces 8 gestes n'est pas mesuré.
- Défaut 2 (« Résonance ») : l'étape est du type `changed:synth:`. L'appli sait déjà écrire ce qui reste à régler (`TutoController.kt`, `noteFor`), mais la ligne repliée ne le montrait que pour les étapes `send:`. Le lot ajoute les étapes `automation`, rien pour celle-ci : même texte, coupé à deux lignes, avant et après.
- Défaut 3 (« Aller dans la partie ») : `fulfilNeed` rouvrait déjà la carte ; le lot n'y change que le compte rendu de « Poser ce qui manque ». L'entrée ajoutée par le bouton neuf reste le constat 2.

### Constats
Aucun constat neuf, ni bloquant, ni grave, ni moyen, ni mineur. Les constats 1 à 4 et 6 à 10 ci-dessus valent toujours, leur code n'a pas bougé.

### Pas contrôlé
- Compilation et tests : rien n'a tourné sur cette fusion pendant cette relecture.
- Le contenu du paquet pour lui-même : lu seulement là où il peut toucher le lot.
- Les écrans : aucun siège ni capture sur la tête fusionnée.

Verdict : 0 bloquant, 0 grave

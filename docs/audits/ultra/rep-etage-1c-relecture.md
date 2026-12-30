# REP-ETAGE-1C : relecture neuve

relu : e2e1db4d4af80ea28cbc8c9d51516bf1f33f2c27

Relecteur neuf, en lecture seule, sur la base 0602a7ba0c. Il a relu le code à `99f781e0ad`, rejoué les tests et sondé la page dans une copie jetable, puis relu les textes corrigés à `e2e1db4d4a`. Ses trois dernières corrections de texte (constat 2) sont entrées après ; aucun code n'a changé.

rouge constaté : 4e6f16a56fd59ea33fa04cdca63078c9cc8f3d39 : rejoué sur d274daf9f994ef16d8768acd097d5475857fdb8a : C18t92SongTabNameTest, 8 tests, 2 échecs, « The component with (Text + InputText + EditableText contains 'Mon morceau' …) && (hasAnyAncestorThat(TestTag = 'audio_target')) is not displayed! »

Vert rejoué à `99f781e0ad` : C18t92SongTabNameTest 8/8, Cma89RecordStaysPutTest 1/1, RepEtage1cAudioBigTextTest 5/5, aucun sauté.

## Constats

1. **Moyen, nouveau, laissé et écrit au rapport** : `AppRootTracks.kt:70-72`. Lettres au-dessus de 130 %, une partie joue, on en choisit une autre : « … arrive à la prochaine mesure… » apparaît et « Enregistrer » descend de 56 dp à 150 %, de 70 dp à 200 %. Avant le lot, il ne bougeait pas. Attente simulée, pas jouée avec le vrai moteur.
2. **Moyen, dans le rapport, écrit depuis** : le « 0 dp à 200 % » dépend du message « Le moteur audio n'a pas démarré », toujours là au banc. Sans lui, en français : 178 → 318 dp ; en allemand 52 → 192 dp ; en néerlandais 0 → 108 dp.
3. **Hérité, hors du compte de ce verdict, mais grave et ouvert** : Taille de l'interface à 130 % avec des lettres à 150 ou 200 % : liste à 0 dp même sans le message du moteur, carte et « Enregistrer » hors d'atteinte, avant comme après. Le lot ne le crée pas et ne l'aggrave pas ; il lui faut son propre lot.
4. **Moyen, hérité** : `AppRootTracks.kt:69` ne regarde que les lettres, pas la Taille de l'interface. À 130 % × 130 %, liste de 64 dp, 0 avec le message.
5. **Moyen, hérité** : à 200 % en allemand, avec le message, la liste reste à 0 dp. La phrase 1 n'est prouvée qu'en français.
6. **Détail, nouveau, écrit depuis** : au-dessus de 130 %, les trois notes de lecture disparaissent, y compris à l'arrêt avec ⟳ Boucler allumé.
7. **Détail, tests** : le test à 200 % fait défiler avant de vérifier ; il prouve « atteignable », pas « visible d'emblée ».

## Cherché, rien trouvé

Ancien test changé, sauté ou affaibli ; donnée privée ; fichier hors de la fiche ; changement à 100 et 130 % (interface à 100 %) ; « Enregistrer » qui bouge au départ de ▶ à 100, 130, 150 ou 200 %. Le revert `b0349984da` a la même appli que le rouge, et `a320773858` la même que le vert.

## Pas vérifié

Mode complet, tablette et écran couché (code lu seulement), vrai téléphone, vrai moteur, captures, garde transverse, self-test, et le compte « 21 classes, 87 tests » du rapport.

Verdict : 0 bloquant, 0 grave

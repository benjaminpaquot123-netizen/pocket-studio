# P-44 : relecture neuve

relu : c0eb018f69e366b613785ef720c47ab54b242ccf
Faite par des lecteurs neufs, en lecture seule : un premier sur le lot entier (`0d5abb492a..a10080fe17`), un second sur les corrections (`a10080fe17..df18446315`), puis sur le rapport et les dernières preuves (`df18446315..c0eb018f69`). Dernier code : `2101100be1`.

## Trouvailles
1. N-06-1, second changement non gardé avant que l'avis soit fermé : la phrase s'écrivait deux fois. Corrigé, `2101100be1`.
2. S-n3-4, échec lu, réussite, puis nouvel échec juste avant la fermeture : jamais dit. Corrigé, `b569338625`.
3. S-82-5, piste gelée dont « Seule » a changé depuis : à regeler pour rien. Corrigé, `363ccdc79d`.
4. Décision N-02-4 mal dite (rien n'est effacé) : corrigée, `df18446315`.
5. S-n4-3, son nommé par une seule version gardée : « Choisis-le à nouveau » sans pad vide. Laissé, dit dans le rapport.
6. S-n3-4, deux échecs de suite sans réussite entre eux, le second juste avant la fermeture : pas redit. Laissé, la phrase était encore à l'écran.
7. S-n3-4, disque lent, réussite et échec dans la même image : phrase parfois redite une fois. Laissé, rien n'est perdu.

## Rouges constatés
rouge constaté : 73bf23467dae35a8d51e05a85428e2427a16015f : rejoué sur fb50e6bef82aea5496c8c9aae114222292e12824 : 15 tests, 9 rouges, java.lang.AssertionError: expected:<[forte.wav, take1.wav]> but was:<[forte.wav, neuve.wav, take1.wav]>
rouge constaté : b5b1f8bb6792b601b4ca6eafbdcc1ed98b8f53d9 : rejoué sur 73bf23467dae35a8d51e05a85428e2427a16015f : 15 tests, 8 rouges, org.junit.ComparisonFailure: expected:<...é gardée : elle est [dans « Prises » de] sa piste audio.> but was:<...é gardée : elle est [sur] sa piste aud
rouge constaté : 10b4bfc3f35fa780379a9515f5cd53ca8bfe294c : rejoué sur b5b1f8bb6792b601b4ca6eafbdcc1ed98b8f53d9 : 15 tests, 7 rouges, java.lang.AssertionError: sounds no one uses expected:<[]> but was:<[recousu.wav]>
rouge constaté : 8cc94bff79e412d4a83bc12c902452aa8d692285 : rejoué sur 10b4bfc3f35fa780379a9515f5cd53ca8bfe294c : 15 tests, 6 rouges, org.junit.ComparisonFailure: expected:<[« Voix » était abîmé : il est revenu, repris de sa dernière sauvegarde. Un son manque : il n'est plus sur le t
rouge constaté : 2a32181f61202c910d512b1721361da9f22e21ec : rejoué sur 8cc94bff79e412d4a83bc12c902452aa8d692285 : 15 tests, 3 rouges, org.junit.ComparisonFailure: expected:<...dernière sauvegarde.[ Un son manque : il n'est plus sur le téléphone. Choisis-le à nouveau.]> but was:<...de
rouge constaté : 6125c5f53173dc8916bdd62463fb3253e0fe93be : rejoué sur 2a32181f61202c910d512b1721361da9f22e21ec : 15 tests, 2 rouges, java.lang.AssertionError: where the pads are: Ta dernière prise a été gardée : elle est sur sa piste audio. Ta prise Live a été gardée : elle est dans
rouge constaté : f38aa9f7f0c48caa93967507e4939ee3f708adf9 : rejoué sur 6125c5f53173dc8916bdd62463fb3253e0fe93be : 15 tests, 1 rouge, java.lang.AssertionError: said unreadable: Ta prise Live a été gardée : elle est dans le morceau (1 partie). Il manque un pad dans ta prise : son fich
rouge constaté : 94a793f347eed7f9e4e18837a286a8c46b24b2da : rejoué sur f38aa9f7f0c48caa93967507e4939ee3f708adf9 : 2 tests, 1 rouge, java.lang.AssertionError: expected:<[0, 2, 4, 6, 8, 10, 12, 14, 16, 18, 20, 22]> but was:<[0, 2, 4, 6, 8, 10, 12, 14]>
rouge constaté : a47542397bdcb7d9ab78d43bbc01de39013fd5e2 : rejoué sur f350a40ba418eb345554bdacfe70836dffdfe073 : 3 tests, 1 rouge, java.lang.AssertionError: a hidden instrument is still loaded expected:<[]> but was:<[grand-piano]>
rouge constaté : 98943b9aa6da11912fdf1e62f926c64d6b3315de : rejoué sur a47542397bdcb7d9ab78d43bbc01de39013fd5e2 : 1 test, 1 rouge, java.lang.AssertionError: « Kit : Ma batterie de… »
rouge constaté : acd785288eaa2e6413bc979af527c29d406fd56f : rejoué sur 98943b9aa6da11912fdf1e62f926c64d6b3315de : 2 tests, 1 rouge, java.lang.AssertionError: expected:<-1> but was:<1>
rouge constaté : b55f0db478daefa2fc21e81db13b1d5eae4d4b2c : rejoué sur acd785288eaa2e6413bc979af527c29d406fd56f : 3 tests, 2 rouges, java.lang.AssertionError: never read, and never said again
rouge constaté : bf0a9ea5c5cdcc173fab558c23bcb746b4e9bdc1 : rejoué sur b55f0db478daefa2fc21e81db13b1d5eae4d4b2c : 2 tests, 2 rouges, java.lang.AssertionError: nothing is said
rouge constaté : 363ccdc79d42d754a1e537513351148c69510921 : rejoué sur 35b20cb885dfc90e6767c8b3a6c4806705d75afe : 4 tests, 1 rouge, java.lang.AssertionError: to freeze again for nothing
rouge constaté : b56933862510aad00d3e36db3f0fccb993a8acdb : rejoué sur 363ccdc79d42d754a1e537513351148c69510921 : 4 tests, 1 rouge, java.lang.AssertionError: never said expected:<NOT_WRITTEN> but was:<null>
rouge constaté : 2101100be1f40bdbd8ee8dc508e362f3235fe9aa : rejoué sur b56933862510aad00d3e36db3f0fccb993a8acdb : 3 tests, 1 rouge, java.lang.AssertionError: « Autre message

Verdict : 0 bloquant, 0 grave

## Relais du paquet 57 (relecture neuve de la fusion)

Fusion lue : `7c057bbb47c393b605d436d56adb927bad498ea7`. Relecteur neuf, en lecture seule, sans rejouer de test. Son texte, tel quel (les sha courts d'avant la réfection des messages sont dans `docs/lots/PAQUET-57.md`, à contenu identique) :

> **P-44**
> - Parents c9d7cb6134 (= origin/eq/p-44) et 65a8ce4bbe ; fusion 7c057bbb47.
> - Vérifié : aucun fichier touché des deux côtés ; identique à la fusion automatique. `garde-classes.txt` et i18n : rien de perdu ni en double.
> - Vérifié face au `CountWordsTest` de l'intégration : les textes « Il manque %d pads… » et « %d sons manquent… » ont leur singulier. Le premier passe par `trCount` (ProjectOpening.kt:258 et 260) ; le second a la même forme (ligne 473), mais je n'ai pas vu la ligne de l'appel.
> - Constats : aucun.
> - Non vérifié : voir la fin.
> - Verdict : 0 bloquant, 0 grave

Ce qu'il dit de commun à tous les relais de son lot de lecture :

> **Non vérifié, pour les cinq**
> - Ni compilation ni test : les accords entre code et tests viennent de la lecture seule.
> - Les diffs C++ du moteur ne sont lus qu'en partie : fin de NoteTrack, Sequencer, SampleInstrument, PlaitsSynth, SoundFontPlayer et StemPlayer non lus en entier. Aucun lot ne touche au moteur ni au JNI.
> - i18n : langues comparées entre elles et à l'intégration, pas chaque `tr(...)` du code aux tables.
> - Fichiers de docs : je n'ai regardé que le côté retenu, pas le contenu.

Verdict : 0 bloquant, 0 grave

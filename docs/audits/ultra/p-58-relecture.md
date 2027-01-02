# P-58 : relecture neuve

relu : 3115a06e6037863efb18dca94dfc61b7542efc3a
Faite par des lecteurs neufs, en lecture seule : le lot entier, puis ses corrections, puis l'ensemble du code (`05fb2ec3b9`), puis `05fb2ec3b9..d13b1aeae5`, puis le rapport (`4f2193925e`), puis `4f2193925e..4e11034834`. Après eux, le rapport seul a changé, vérifié par l'auteur et par aucun lecteur neuf : `2c80844402` (deux phrases demandées par le dernier lecteur) et `3115a06e60` (les 14 fichiers de tests ajoutés à la ligne « fichiers: », vus manquants au pré-vol). Dernier code : `c9e305a098` ; après lui, un seul commentaire. Les lecteurs n'ont rejoué aucun test et rien vu à l'écran.

## Trouvailles
1. Premier passage : 5 mineurs, 4 corrigés. Laissé : un nom « kit · pad » de plus de 40 lettres est encore coupé sur un pad du Live, un clip, une couche (fichiers hors de la fiche), dit dans le rapport.
2. S-accueil-2 : Pad Live puis un morceau ouvert depuis « Mes projets » garde l'ancienne hauteur. Laissé, AppRoot interdit, dit dans le rapport.
3. N-approot-2 : liste des sons gardés périmée, puis même étoile dans une autre liste (`ui.sounds`). Corrigés, le second par `c9e305a098`.
4. Un test passe `fx = Channel()`, valeur que `keptFx()` ne rend jamais. Laissé : il ne prouve rien de faux, il essaie un cas qui n'arrive pas.
5. S-n9-2 : test « un seul … » affaibli. Corrigé par `C18t65KitTest#aKitNameSavedEndedAtEighteenSignsIsNotCutAgain`.
6. S-n9-2, due au lot : la tuile d'un kit de l'utilisateur de plus de 23 lettres, posé avant le lot, n'est plus cochée dans « Kit ▾ ». Laissée, `KitAndPadSheets.kt` hors de la fiche ; ligne voulue dans le rapport, revue pour ne décocher aucune autre tuile.
7. Rapport, S-76-5 (grave, texte seul) : la méthode nommée n'était pas la rouge. Corrigé dans le rapport ; les sujets des commits gardent l'ancien nom.
8. Rapport : ligne de `SoundLibraryViewModel.kt`, portée des rejeux, neuf `vert.xml` joués avec le test suivant déjà ajouté. Corrigés.
9. Commentaire périmé de `DefaultNames.kt`. Corrigé.

## Rouges constatés
rouge constaté : f73bb79a1ac64217aea535780498500fec67b9fc : rejoué sur 711d9459f839dfbdc692dc1a04c83cd5c4af66fb : 2 tests, 1 rouge, java.lang.AssertionError: expected:<[]> but was:<[GuideChange(track=master, kind=part, field=muted:0:0, before=[], after
rouge constaté : 2c1ff9348166c870381a9dc1d6a197bda7828359 : rejoué sur 2b70ac4c877472d23fcd92069fe47213072ba796 : 3 tests, 1 rouge, java.lang.AssertionError: the copy, part 1
rouge constaté : fe64aa01234497366dd14209ee5c45e0a508d7b7 : rejoué sur 2231a7491166d5787b5b7823207f1501a607097b : 4 tests, 1 rouge, java.lang.AssertionError: 3/4, 2 bar(s), first track gone: false expected:<24> but was:<16>
rouge constaté : f2948662188fd0c5d14683844205623965372618 : rejoué sur c0e9de0ebc424ea55be1d992fd561a242f37b421 : 3 tests, 2 rouges, org.junit.ComparisonFailure: en expected:<Rest[] 1> but was:<Rest[e] 1>
rouge constaté : 519eccbcd78cd720cf97fc8cb64536cda6849d41 : rejoué sur 6a34a5a075d0a50ebc0fccfde6516b410e5ba283 : 4 tests, 1 rouge, org.junit.ComparisonFailure: fr expected:<[Snar]e> but was:<[Caiss]e>
rouge constaté : 53c3290f269061814845779598875fe44d7bdfdb : rejoué sur b93f0d588cd8fd3d75c4002da890cae4bf7db9bd : 6 tests, 1 rouge, org.junit.ComparisonFailure: en expected:<[Low tom] · House selection> but was:<[Tom grave⁠] · House selection>
rouge constaté : d3183386e177d490cd37451539ba892fb2a93203 : rejoué sur 6dc817c2f592fc1e8ffa097a721dac7108fd3651 : 7 tests, 1 rouge, org.junit.ComparisonFailure: ar → fr expected:<[Mélodie]> but was:<[Lead]>
rouge constaté : cfa3d1bf4a77171aa98dba0d7bc4ac55981eaa8c : rejoué sur f8e4de4ece4287aa1b1d10814b7cb8800501b587 : 9 tests, 1 rouge, org.junit.ComparisonFailure: fr expected:<[Loop]> but was:<[Boucle]>
rouge constaté : 6020142c3436089ef2a474c52089778e40f982d4 : rejoué sur aca34fb5c9beaf01c2f3f4befe64cc52cc857726 : 10 tests, 1 rouge, org.junit.ComparisonFailure: en expected:<Kick ([bass drum]) +> but was:<Kick ([grosse caisse]) +>
rouge constaté : f126466dc7550e684b3c6b8f89bfaedc727d5670 : rejoué sur 5913cbc15843dd1c5cef48de69714a76e44c683f : 12 tests, 1 rouge, org.junit.ComparisonFailure: expected:<... kit au nom vraiment[ très très long !!] · Kick> but was:<... kit au nom vraim
rouge constaté : de2e4a7ac2c06174e272595331d00d901f10596a : rejoué sur c5e36d32e7b3ff9f9b306b4dde4de3cc35c98dc9 : 1 test, 1 rouge, java.lang.AssertionError: left for the screen's thread expected:<[]> but was:<[EXACT, fromTranslation, numbered, timed, 
rouge constaté : 8585ad5efe17debc9b074cc63b27f12f4967dde6 : rejoué sur d9deccc40621e1e1899a3ce65327ad7d5f4608e6 : 2 tests, 2 rouges, java.util.concurrent.ExecutionException: java.io.IOException: écriture impossible
rouge constaté : 7a92c6749709b5fec5dc669a96285150f7304981 : rejoué sur f15ab60e8dfb9309afe90eeabe98905e77f83e53 : 3 tests, 2 rouges, java.lang.AssertionError: expected:<300.0> but was:<0.0>
rouge constaté : b79c1c389a1a52406764d50b8e56b04dfb16ee64 : rejoué sur 8234be183e0352ead1f965532fe4666e3453aa3c : 2 tests, 1 rouge, java.lang.AssertionError: Failed to assert count of nodes.
rouge constaté : 686dd314a7502a4a532bdd2ab5e564d1a5b99f5b : rejoué sur d9c0dd16430a947751b291626ade6a05d01eeff7 : 5 tests, 1 rouge, java.lang.AssertionError: Failed to assert the following: (Text + EditableText = [Le garder sans effets])
rouge constaté : 2e2d446738d81bc09693ff1a817f834f1406204e : rejoué sur 1d58a9c7a5df7dc11974f4c2fefb6e5d16d0aa40 : 4 tests, 1 rouge, org.junit.ComparisonFailure: expected:<[Mix]> but was:<[Retour au morceau]>
rouge constaté : d0d7128f7eb08bf57cd7b02d5b3a142c0fd5b21d : rejoué sur 165cfe8c59cf41249094f9e7138adfc0848c26aa : 3 tests, 3 rouges, java.lang.AssertionError: expected:<[]> but was:<[ja: split: « ステップ：キック » [fold_Pas, rhythm, p58_fold]]>
rouge constaté : 7a061da8bbf149b0ce49db58d10a01f0421d39c3 : rejoué sur e59c48af4af794f401b72dbbde1a11688712f5dd : 6 tests, 1 rouge, java.lang.AssertionError: expected:<[]> but was:<[AutomationLane(target=AutoTarget(kind=3, ch=6, slot=0, param=0), value
rouge constaté : 16d8a63f6223451e04ed297e6ae68a940d7be2d6 : rejoué sur f5c51a33eeeed3c3d8bde339b6fd86c14ed00a68 : 4 tests, 1 rouge, java.lang.AssertionError: expected:<0.0> but was:<300.0>
rouge constaté : b9e0c05965c7ec5929328c62eb08aec5f4ac4731 : rejoué sur a181283c11914d5cb56b93ff438260f9854c6ec8 : 6 tests, 1 rouge, java.lang.AssertionError: Failed: assertExists. Reason: Expected exactly '1' node but could not find any node that satis
rouge constaté : e095cd0d578aa81bcf9486a772903df4355d2038 : rejoué sur 9d146827118902269c5bbb4e2e296f4119515369 : 7 tests, 1 rouge, java.lang.AssertionError: Failed: assertExists. Reason: Expected exactly '1' node but could not find any node that satis
rouge constaté : c9e305a09876e47a353f48bc2d9bc257e395b627 : rejoué sur 8a67e6b0aaff93dee93175818276a63c46ec7580 : 8 tests, 1 rouge, java.lang.AssertionError: Failed to assert the following: (Text + InputText + EditableText contains 'Basse sub' (ignoreC

Verdict : 0 bloquant, 0 grave

## Relais du paquet 57 (relecture neuve de la fusion)

Fusion lue : `ac164bb83a159fe38fd358b2d2e999a76a4a20e1`. Relecteur neuf, en lecture seule, sans rejouer de test. Son texte, tel quel (les sha courts d'avant la réfection des messages sont dans `docs/lots/PAQUET-57.md`, à contenu identique) :

> **P-58**
> - Parents 731fa005c2 (= origin/eq/p-58) et 7c057bbb47 ; fusion ac164bb83a.
> - Vérifié : aucun fichier touché des deux côtés ; identique à la fusion automatique. `garde-classes.txt` : rien de perdu.
> - Vérifié, i18n : la clé « Retour au morceau » est retirée par le lot (2e2d446738). L'intégration l'utilisait dans AppSpaces.kt:279 ; plus aucun usage dans la fusion.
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

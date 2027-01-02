# REP-GEL : relecture neuve
relu : 6ea7b075207ea3a32f27023f95bedd9b9c8de7ef

Deux relectures, chacune par un lecteur neuf qui n'avait pas écrit le lot, sans rien lancer.
- Première, sur `902d6d13aa` : tout le lot.
- Deuxième, sur `43a18a9ff494049360452bde2379fe58c2102c8c` : le code de l'appli et du modèle depuis la base, les corrections faites après la première, les textes, le rapport, les preuves, les interdits. Depuis, seul le rapport a changé (trouvaille 6 et la raison du rejeu absent de REP-GEL-1 ; ces deux commits n'ont pas été relus par lui).
- Pas lu : les autres tests `RepGel` en entier, `RvmAcid.kt` et `ChordTrack.kt` au-delà du diff, le moteur (le lot n'y touche pas).

## Trouvailles
1. Première, **grave, due au lot** (S-accueil-2) : au retour de Pad Live, l'accueil sautait en haut dès que le morceau d'avant se rouvrait dessous. Corrigée par `bdd068b918`, rouge `17b9c7c322` ; relue par la deuxième, rien à redire.
2. Première, mineure : la phrase des accords en allemand et en néerlandais. Corrigée dans `e00d4f6a13`.
3. Première, mineure : l'arabe de l'onglet. Corrigée au mieux (« باد الأغنية », le pluriel ne tient pas dans la place), dit dans le rapport.
4. Première, mineure : un commentaire périmé de `WorkshopScreen.kt`. Corrigée.
5. Première, mineure : `RepGelTwinKeysTest` ne regardait que les deux premiers pas. Corrigée : toute la liste est comparée.
6. Deuxième, mineure, certaine : la liste des endroits qui disent encore « pad live N » (S-55-3) était incomplète (`PadLiveRoute.kt` l. 286, `RvmPlaceOnLive.kt` l. 28 et 36, `RvmPlaceOnLivePad.kt` l. 41). Ajoutés au rapport ; fichiers hors de la fiche, donc **laissés** : la phrase de S-55-3 y reste fausse.
7. Deuxième, note : le vert `14bb6d7823` (S-live-1) ne change que les traductions `p_55.json`, comme la fiche le demande (point 3).

Trouvé par le self-test et non par les relectures : `BenchPlayThenTabsTest` lisait l'ancien compteur. La lecture du test accepte le temps (`c5892b5848`) ; la deuxième relecture a vérifié que son exigence est entière.

Pas vérifié par les relectures : les résultats des tests et les captures (ils viennent du rapport), le son lui-même, les traductions par un natif, l'ordre des relâchements de deux touches jumelles quand leur piste n'est pas la piste choisie (supposé, à surveiller).

## Rouges constatés
rouge constaté : b3c11193023541bce5d70179730d326e0ebf6d6f : rejoué sur 789e1f7dd2541c1c48288e60512a76d05542030f : 4 tests, 2 rouges, java.lang.AssertionError: nothing is heard expected:<2> but was:<0>
rouge constaté : 14bb6d7823a767ebb559d4c427b24d509a67d5b8 : rejoué sur bedb572c44b4402f9711004f1037cafce35da6b8 : 1 test, 1 rouge, java.lang.AssertionError: expected:<[]> but was:<[nl: « Pads van het nummer » (2 lines, 49 x 27 dp at 13.0 sp, in live_tab_Pads < live_dock < live_screen), es: « Pads de la canción » (2 lines, 47 x 27 dp at 13.0 sp, in live_tab_Pads < live_dock < live_screen),
rouge constaté : 88acfc6f9d6ef8300173a813c6fb19742c659a40 : rejoué sur c0083bca51fceb59c0a95ff10edfc980292366e4 : 3 tests, 1 rouge, java.lang.AssertionError: expected:<[Un kit au nom vraiment long]> but was:<[]>
rouge constaté : 294391375a800e54790671e0eae237285c2128d3 : rejoué sur c43bfa26831dd49a592c6a24d1d8b9702d5f7929 : 4 tests, 4 rouges, org.junit.ComparisonFailure: expected:<...rise est sur le pad [A]4.> but was:<...rise est sur le pad []4.>
rouge constaté : 6ae0b2e65c63f9ac8a5dd6b85ba46c1f037d46df : rejoué sur 51c7e9006cfc451387618e9a74b689ed10975195 : 3 tests, 2 rouges, java.lang.AssertionError: the base under the last notes expected:<36> but was:<37>
rouge constaté : a2c931aef48e8718373113f5d61004f82ed5a933 : rejoué sur 9c40bbd7b98adfbd88a2524427d0370f826e9a12 : 4 tests, 3 rouges, java.lang.AssertionError: the other part expected:<{0=-5, 8=-5}> but was:<{0=5, 8=5}>
rouge constaté : 75471c3a1d1727f5df71d2f0f17e50eb95849510 : rejoué sur c38513143cb765fea21fcbebf6db3c5e4755e158 : 7 tests, 6 rouges, java.lang.AssertionError: of 3 expected:<[]> but was:<[jump_up, neurofunk, riddim]>
rouge constaté : 95e4dae5c7e432868ca0b6a6a087b94e8e25ef10 : rejoué sur 1b7df69c9d51753a82871e569ef64e28dead2034 : 4 tests, 3 rouges, java.lang.AssertionError: expected:<Ces accords ne changent pas les notes de : Synthé, Basse, Ligne acide (Acid 303).> but was:<null>
rouge constaté : d6e49fd2035a48befdd9776e15e002e82912be8e : rejoué sur 136de6084ccf28241b09e4ae91a5ffaa7b8b3521 : 2 tests, 1 rouge, org.junit.ComparisonFailure: expected:<Un geste est perdu.[ Les pads live de ta prise sont sur la piste audio « Pads live ».]> but was:<Un geste est perdu.[]>
rouge constaté : 10256881d42fae48ae26a9f66916e3475cbd105c : rejoué sur d4eac507a62b233f2243f6dfb366ce5c039261a5 : 2 tests, 1 rouge, java.lang.AssertionError: expected:<1> but was:<0> (rejoué après le vert : la première preuve déposée était celle d'un autre test)
rouge constaté : 01c212f7c702ee3848a2feeb1fde9b93b8cb43fb : rejoué sur 5b9a617ebe6a6083da6d116ff3e0c1dd6c732589 : 5 tests, 4 rouges, org.junit.ComparisonFailure: expected:<...rie du dimanche · Ki[ck]> but was:<...rie du dimanche · Ki[]>
rouge constaté : 1e8fbe820d14e48447e4c7152cc8a637ab68ec91 : rejoué sur 434c4b2a1d3962d637045bb51f963c8367e7332d : 2 tests, 1 rouge, java.lang.AssertionError: expected:<La brique B est vide : touche une de ses cases pour la remplir.> but was:<null>
rouge constaté : 08be540367cf25e226a1fcdd24b709d7dcb614be : rejoué sur 62effdadce12080535b03b030dfb9557e2eaae67 : 2 tests, 2 rouges, org.junit.ComparisonFailure: expected:<[Son gardé dans tes favoris sans effet]s : « Ma basse ».> but was:<[Ce son est déjà dans tes favori]s : « Ma basse ».>
rouge constaté : dad9e8d237cb6c04f3d1118f1cdf4e981aafdeb2 : rejoué sur 97ea20f22f36166eade5c172655babe32a670644 : 2 tests, 1 rouge, org.junit.ComparisonFailure: EN expected:<[Caisse claire (snare)] +> but was:<[Snare drum] +>
rouge constaté : 0c346a311175605c90fd6fe473a67ef509506430 : rejoué sur d8ca21f66821db727645350a79f6a0a4508f2ced : 4 tests, 1 rouge, java.lang.AssertionError: expected:<0> but was:<1>
rouge constaté : 42864a8d4e0a84d33c7cd567987800b3c8b01cb9 : rejoué sur 8f3791f81176bc9dc12f3d10b3328a9c690bbb12 : 5 tests, 4 rouges, java.lang.AssertionError: expected:<[0, 2]> but was:<[2]>
rouge constaté : 28ef308ebc523ef245acb9d6f5d40f45666010f8 : rejoué sur d0be96e0fd4519604d26e619033f755514de0356 : 5 tests, 3 rouges, org.junit.ComparisonFailure: expected:<mesure 3[.3]/8> but was:<mesure 3[]/8>
rouge constaté : 91bc7a9a4e8ee4cb37bde0d9b656b745d4ebb360 : rejoué sur a76db5be1bcdba18ab75d691d677517be888ee62 : 3 tests, 2 rouges, java.lang.AssertionError: expected:<0.0> but was:<300.0>
rouge constaté : bdd068b91835893bfac2462c9dacfad239ad399a : rejoué sur 17b9c7c3223612ea1c430fba1bc4143ab7708aef : 4 tests, 1 rouge, java.lang.AssertionError: expected:<300.0> but was:<0.0>

Verdict : 0 bloquant, 0 grave

## Relais du paquet 57 (relecture neuve de la fusion)

Fusion lue : `1cee32a3c8a784903dc7b2d1cd40c97eaa35fffe`. Relecteur neuf, en lecture seule, sans rejouer de test. Son texte, tel quel (les sha courts d'avant la réfection des messages sont dans `docs/lots/PAQUET-57.md`, à contenu identique) :

> **REP-GEL**
> - Parents 7532a51fc0 (= origin/eq/rep-gel) et ac164bb83a ; fusion 1cee32a3c8.
> - Vérifié : aucun fichier touché des deux côtés, identique à la fusion automatique, aucun marqueur de conflit. `garde-classes.txt` et i18n intacts. Aucune contradiction à la lecture avec les tests de l'intégration (`C18t85GelTest`, `C18t89LimitsTest`, `P38MidiImportTest`, `RepPaquet56*`, `P49CutAskTest`, `HumanRemixJourneyTest`).
> - Mineur (croisement) : le commentaire de C18t85GelTest.kt (« after the beat alone nothing sends the frozen instrument its notes back ») devient faux, car RvmListenChoice.kt:76-78 (`endSongFollow`) les renvoie maintenant. Le test attend toujours 2 notes, ce qui va dans le même sens.
> - Mineur (vient du lot, pas de la fusion) : deux façons de nommer un pad. « pad live N » reste dans RvmStemToLive.kt:38,51, RvmPlaceOnLive.kt:28,36, RvmPlaceOnLivePad.kt:41,54, AppRootLivePage.kt:88, AppRootPadLive.kt:58,60,73 et PadLiveRoute.kt:286 ; StemBoardRouter.kt:324,657,665 dit « pad A1 ». C18t49AllerVoirTest.kt:302,304 attend l'ancien texte et passe par AppRootPadLive.kt:58,60, qui le dit encore : cohérent.
> - Non vérifié : voir la fin.
> - Verdict : 0 bloquant, 0 grave

Ce qu'il dit de commun à tous les relais de son lot de lecture :

> **Non vérifié, pour les cinq**
> - Ni compilation ni test : les accords entre code et tests viennent de la lecture seule.
> - Les diffs C++ du moteur ne sont lus qu'en partie : fin de NoteTrack, Sequencer, SampleInstrument, PlaitsSynth, SoundFontPlayer et StemPlayer non lus en entier. Aucun lot ne touche au moteur ni au JNI.
> - i18n : langues comparées entre elles et à l'intégration, pas chaque `tr(...)` du code aux tables.
> - Fichiers de docs : je n'ai regardé que le côté retenu, pas le contenu.

Verdict : 0 bloquant, 0 grave

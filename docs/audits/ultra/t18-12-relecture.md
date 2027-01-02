# T18-12 : relecture

relu : 62045764b09c09806f9b67f3306fd37557414d70

Relu par deux agents neufs qui n'ont pas écrit le code : le premier sur `2b83647f43`, le second sur `afac23d859`, puis le même second sur la correction de son grave (`afac23d859..2ce2062b03`), enfin sur la dernière preuve et le rapport (`2ce2062b03..0efa58cd3b`). Après `2ce2062b03`, seuls des textes ont changé.
Lecture seule : aucun test, compilation ni capture lancé par la relecture.

## Constats

Première passe, sur `2b83647f43` : 0 bloquant, 0 grave, 5 moyens, 3 mineurs.
- Moyens : V2-112 touchers lents ; V2-113 changement de pad ; V2-113 case vide ; V2-150 « Remplir » du tuto sur un autre pad ; V2-149 contre l'ouverture demandée sur les pads (V2-024). Corrigés, sauf V2-112, corrigé en partie (rapport, « Points laissés », 1).
- Mineurs : V2-017 appui long sur un silence gardé (corrigé ; rien ne dit pourquoi au toucher : laissé, « Points laissés », 3) ; V2-023 distance entre deux touchers et « Densité » (corrigés) ; V2-120 en Simple (laissé, « Points laissés », 2).

Deuxième passe, sur `afac23d859` : 1 grave, 1 mineur.
- Grave, né d'une correction de la première passe : « Force » gardait l'ancien pad. **corrigé** (rouge `7a59cde03b`, vert `2ce2062b03`).
- Mineur : la venue automatique vers les réglages, arrêtée par un doigt, ne revient pas. Laissé (rapport, « À savoir »).

Troisième passe, sur `afac23d859..2ce2062b03` : le grave est réglé, aucun autre geste de la grille ne garde un ancien pad, aucun défaut neuf.

Quatrième passe, sur `2ce2062b03..0efa58cd3b` : des textes seulement ; la dernière preuve montre bien le rouge puis le vert ; deux nuances demandées au rapport, écrites. La ligne « controle: » du tuto manque, le rapport le dit.

## Pas vérifié par la relecture
Les tests, les preuves rouge et vert, les captures et le rendu réel ; les traductions sauf l'anglais ; deux touchers pendant l'enregistrement d'une automation ; la sortie du tuto couché ; V2-100 quand toutes les cases demandées sont déjà posées ; V2-018 pendant le dépliage ; `AllPadsGrid`.

## Rouges constatés
Rejoués par l'équipe du lot, preuves dans `docs/audits/ultra/rouges-constates/`.

rouge constaté : 4481d7e742d74d2225c47f62e840be3897d93c51 : rejoué sur 0897215ff63e394023f3db3f3ca3158d77d51a2f : T1812AcidGridTest#aLockedSilenceTouchedStaysSilent : java.lang.AssertionError: the locked silence plays expected:<AcidStep(note=5, octave=0, accent=false, slide=false, gate=false)> but was:<AcidStep(note=5, octave=0, accent=false, slide=false, ; T1812
rouge constaté : 7fcb0315d0f37ab01df8ca8568bd5575cd8c531e : rejoué sur d0d386d395b4a9eee507b1eef0bb8a00975b64ea : T1812AcidGridTest#onceTheMarksShowTheGridHoldsStillForGood : java.lang.AssertionError: the grid moved after step 10 expected:<892.0> but was:<624.0>; T1812AcidGridTest#theGridHoldsStillBetweenTouches : java.lang.AssertionError: the grid moved after
rouge constaté : cbae0c071ec8e6d0428544e53a476e858e3df484 : rejoué sur 8216fec7d2c2567734d085b1b51ebbf63cab4a4b : T1812StrayCellTest#aStrayTouchedAgainGoesWhereItWas : java.lang.AssertionError: the grid moved expected:<520.0> but was:<552.0>; T1812StrayCellTest#allPadsHoldStillToo : java.lang.AssertionError: the grid moved expected:<28.0> but was:<52.
rouge constaté : c2d0c039732c656ac8ffcdb65b4c5d180b873a54 : rejoué sur 3ceeb76dc69a4ab627c8770b13daaff2464d0b44 : T1812DrumStepsTest#aHitRolledThenPlaceSetsThatHit : java.lang.AssertionError: no slider for the hit touched expected:<1> but was:<0>; T1812DrumStepsTest#aHitTouchedThenPlaceSetsThatHit : java.lang.AssertionError: no slider for the hit touched expec
rouge constaté : 8744626446b625d235af87e9f17354164f6c196b : rejoué sur 0f7c935054a7005e989e92f69e455988b25c0341 : T1812FillTest#theFillSaysItFillsEveryBar : java.lang.AssertionError: « Remplir · 2 mesures » is not said expected:<1> but was:<0>
rouge constaté : 6d392faf6ee9d6f917229632ee90d0a2b3ddd51c : rejoué sur b191a81f3744c6cf8775102da5b14363b618cda0 : T1812AllPadsTest#theChipOpensTheGridBothWays : java.lang.AssertionError: a grid is open expected:<1> but was:<0>; T1812AllPadsTest#allPadsOpenTheFoldedGrid : java.lang.AssertionError: the grid stays folded expected:<1> but was:<0>
rouge constaté : 0613f11626ce40ee9493900224b195a02e78854e : rejoué sur b5fe6a209a40afb3a3ae51e138b4b4d346f3a995 : T1812DrumsLyingTest#phone : java.lang.AssertionError: step_8 is not whole on the screen: Rect.fromLTRB(904.0, 549.0, 972.0, 624.0) (68 x 85); T1812DrumsLyingTest#smallPhoneBigText : java.lang.AssertionError: step_0 is not whole on the screen: Rect.fromLTRB(0.0
rouge constaté : 6fbe210bdf226016304d1fd4170634ebf9e7ffb4 : rejoué sur 83274a1298d571a56edf41b1e64156f1ca1192be : T1812AcidVmTest#aLongerLineSaysTheSongsNewLength : java.lang.AssertionError: expected:<Ton morceau dure maintenant 0:16.> but was:<null>
rouge constaté : bc5dda5745ccfc5d48783ea39cedcb5ccb7719bf : rejoué sur 2f1515c5cf06978db7398dbad31de94c5eef2de8 : T1812AcidVmTest#aRandomSoundIsSaid : java.lang.AssertionError: nothing said: null; T1812AcidVmTest#aReadyMadeSoundIsNamed : java.lang.AssertionError: expected:<Nouveau son : Squelchy> but was:<null>
rouge constaté : 92690b931045c6456ece6b35c4770fc1ce752412 : rejoué sur fb06b5253aa13adbb7163fe56dcdffb63cd881c9 : T1812AcidSlidersTest#twoTouchesPutASliderBack : java.lang.AssertionError: slider 0 did not come back to its starting value expected:<0.35> but was:<0.99701303>
rouge constaté : 3c266ee415a9c83be8a3aa5cd8fea3d3fd9cf24c : rejoué sur 80504b12bd46adf2a0a124cfa12aca2a61493579 : T1812ChokeGroupTest#aPadOnTheKitsSoundSaysWhyItHasNone : java.lang.AssertionError: nothing says why this pad has no choke group expected:<1> but was:<0>
rouge constaté : 2b83647f435ba8fa6102870224d81ad60446520e : rejoué sur fa6fc62bc975d941185b3d2a9e9dc5fcd61c5769 : T1812AcidSmallScreenTest#garderAndGlisseReadWhole : java.lang.AssertionError: expected:<[]> but was:<[Garder: on 4 lines, Glisse: on 6 lines]>; T1812AcidSmallScreenTest#verrouAndSlideReadWhole : java.lang.AssertionError: expected:<[]> but was
rouge constaté : 524350f57eeb8a5de4087c795cd2f92c88d56517 : rejoué sur 4221000027cbdf74c80b571db88f842d1617917e : T1812AcidGridTest#aFingerDownHoldsTheGridStill : java.lang.AssertionError: the grid moved under the finger expected:<1326.0> but was:<624.0>; T1812DrumStepsTest#slowTouchesHoldTheDrumGridStillToo : java.lang.AssertionError: the grid moved after ste
rouge constaté : af83c5b47e9daef3caab85cfd5fbd6fbf1f948e2 : rejoué sur a3ec7d5848e75a6ad68f2c6d0950895bfe476abd : T1812DrumStepsTest#anEmptyCellKeepsTheHitChosen : java.lang.AssertionError: no slider for the hit touched expected:<1> but was:<0>; T1812DrumStepsTest#anotherPadsHitIsNotTheOneTouched : java.lang.AssertionError: a hit never touched on this pad is s
rouge constaté : 1ba7e98a7fe55d49eb50b8554ba0b594a7612715 : rejoué sur 699a9bf34060121fbde00a6aa9e2eca2d57bd03a : T1812FillTest#onAnotherPadTheTutorialsFillSaysEveryBar : java.lang.AssertionError: « Remplir · 2 mesures » is not said expected:<1> but was:<0>
rouge constaté : d3dca3a531fcf7eaff6d0030ff798affe09016b8 : rejoué sur a8e8007382bdf43f9571f53ead4afe09d13a8079 : T1812FillTest#thePadsAskedForWinOverTheGrid : java.lang.AssertionError: the pads are out of sight: Rect.fromLTRB(0.0, 0.0, 0.0, 0.0) of 104 x 56
rouge constaté : a1672e1ed6dbb7200ffd412041d62bcc660ae894 : rejoué sur b7a554e297d2c4252cd76eebd0f885def697d7d5 : T1812AcidGridTest#aLockedSilenceHeldStaysSilent : java.lang.AssertionError: the locked silence plays expected:<AcidStep(note=5, octave=0, accent=false, slide=false, gate=false)> but was:<AcidStep(note=5, octave=0, accent=true, slide=false, gate=true)&
rouge constaté : afac23d859dcd27c37a8a3b5ad60598eaa7cff72 : rejoué sur 580858deed944a2828358d9d30e811b52c46b38c : T1812AcidSlidersTest#twoTouchesPutTheDensityBack : java.lang.AssertionError: it did not come back to its starting value expected:<0.8> but was:<0.99701303>; T1812AcidSlidersTest#twoTouchesSideBySideStillSet : java.lang.AssertionError: two small set
rouge constaté : 2ce2062b0387aafd27164c8a7355b4fcdf6503a0 : rejoué sur 7a59cde03b03a17fe7c55af678dde5cca7354579 : T1812DrumStepsTest#aHitForcedOnAnotherPadIsThatPads : no slider for the hit forced

## Relais du paquet 56 (relecture neuve de la fusion)

Deux sous-agents neufs, en lecture seule. Le premier a relu la fusion ae7ae77970 (`eq/paquet-56` dans ce lot) : les comportements des deux côtés sont gardés. Le second a relu le balayage du tuto et le rapport : comptes recalculés, identiques à la sortie brute, aucune finition neuve ; tests, fichiers et commits cités existent. Mineurs, de papier : le rapport dit encore « pas de ligne controle » plus haut que cette ligne ; ses 411 tests et sa garde datent d'avant la fusion. Joués sur la fusion : 119 tests ciblés, 0 rouge, et le balayage. L'exception du tuto de V2-017 est écrite dans les décisions du lot, pas dans le rapport.

Verdict : 0 bloquant, 0 grave

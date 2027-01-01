# REP-GEL-2 : relecture neuve
relu : dc7701ae57bf56e573ba9cb89ef34e973c676b8b

Un lecteur neuf, qui n'avait pas écrit le lot, sans rien lancer, a lu `5650f648155b8eb50e651e7bc7f1425fbc3d585a` : le diff depuis la base, les tests neufs, le rapport, et par tranches le code autour (lancement Live, prise, écoute seule, mixeur, gel, moteur). Depuis, seul le rapport a changé : il dit maintenant les deux trouvailles (points laissés 4 et 5), et sa ligne « fichiers: » nomme aussi les tests. Cet ajout n'a pas été relu.

## Trouvailles
1. **Moyen, non corrigé.** « Couper » et « Seule » d'une piste gelée ne suivent pas l'instrument hors du morceau (`RvmLiveLaunch.kt` l. 65 à 68 ; cause : `RvmMixerPush.kt` l. 47 et 48, `Freeze.kt` l. 164). Une piste gelée puis coupée se remet à sonner quand on prend la main dans le Live ou qu'on lance une prise : effet neuf de ce lot sur ces deux chemins, déjà présent sur « ⟳ Partie ». « Seule » et la piste coupée avant le gel : anciens. Prouvé par lecture, pas rejoué. Avis du lecteur : ne bloque pas l'entrée, à corriger pour tous les chemins à la fois.
2. **Mineur, ancien.** `RvmLiveDrive.kt` l. 102 à 107 : la mesure de la partie forte se fait sans l'instrument gelé.

## Ce qui se tient à la lecture
- Point 1 : bonne scène, piste coupée dans la partie laissée muette, pas de son doublé pendant une prise, son gelé rallumé au retour au morceau, écoute seule juste.
- Point 2 : neuf clés parties des 14 langues, sans usage restant ; aucune autre valeur changée. Les phrases « pad %s » existent dans les 14 langues.
- Points 3 et 4 : bonne page et bon numéro ; 60 lettres aux trois endroits.
- Aucune affirmation du rapport contredite par le code.

## Pas vérifié
Les chiffres des tests (repris, pas rejoués), l'ancienneté des trois rouges nommés, l'écoute réelle, le téléphone, la qualité des traductions.

## Rouges constatés
rouge constaté : 34bf09e67bf2c59b0c67477bd9b5d6a71490ad8c : rejoué sur 15d6c0ed57d3d4e5c76421a1fda02e15aee28d6b : 7 tests, 3 rouges, java.lang.AssertionError: nothing is heard expected:<2> but was:<0>
rouge constaté : 876b0a6884d1aad70f7795922cfa0a70ae8a9fba : rejoué sur d8dea401680ae1b5654665db03ff4d76d5f7d7e0 : 10 tests, 2 rouges, java.lang.AssertionError: during the take: its frozen sound, not on top of it expected:<false> but was:<true>
rouge constaté : a5db248c55294c71474a2cc41307ae3215517514 : rejoué sur 088733e14bfa40fd75b6aebacd637265fd862f83 : 1 test, 1 rouge, java.lang.AssertionError: expected:<[]> but was:<[en: Mis à jour : pad live %d., …]>, les trois textes dans les 14 langues
rouge constaté : f7f206861596ab0cea656fbc5704d8d25366c4b7 : rejoué sur 76bad87f01a21daeec9beeede643b54f56a180e9 : 31 tests de l'appli, 18 rouges, et 18 tests du modèle, 1 rouge, org.junit.ComparisonFailure: expected:<...e du son sur le pad [A]3…> but was:<...e du son sur le pad [live ]3…>
rouge constaté : c8ace51178b95834b29674a8932c4782821e41e2 : rejoué sur fb7b1f15f9c956518b63f0c2a3bd04cc862e2171 : 12 tests du modèle, 5 rouges, et 4 tests de l'appli, 2 rouges, org.junit.ComparisonFailure: expected:<...rie du dimanche · Ki[ck]> but was:<...rie du dimanche · Ki[]>


Verdict : 0 bloquant, 0 grave

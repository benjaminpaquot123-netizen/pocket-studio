# Lot BENTEST-V17 (2026-12-04)

BenStudio Test v17, over Benjamin's v16 run (« Contrôler puis découvrir », 240 tests, at the 83rd).

| Défaut | Fait | Preuve |
|---|---|---|
| V1 carnet gardé | Rien n'efface le carnet hors « Tout recommencer » (aucun contrôle de version ni de commit) ; l'accueil dit « N tests déjà joués » (`bentest_joues`). | `V17EcranTest.theHomeCountsTheTestsAlreadyPlayed`, `V17PartiesTest.aTestCutByAnUpdateResumesInTheNextPart` |
| V2 envoyer maintenant | Bouton `bentest_envoyer_maintenant` pendant un passage et sur l'accueil (sauf quand un bouton d'envoi de fin de passage ou de partie est déjà là) ; le rapport porte « Rapport : partiel : N sur M » tant que le passage n'est pas fini. | `V17EcranTest.theReportCanBeSentDuringARun`, idem V1 |
| V3 parties de 30 | `Passage(partie = 30)` pour TOUT (« Contrôler puis découvrir » et « Tout tester ») ; lignes `partie debut` / `partie fin k/n` ; écran « Partie k sur n finie », « Envoyer le rapport de cette partie », « Partie suivante ». Un test coupé (mise à jour, plantage) est rejoué une fois dans la partie suivante, la deuxième fois c'est un plantage. | `V17PartiesTest` (3 tests), `V17EcranTest.aPartOverOffersItsReportAndTheNextPart` |
| V4 ligne « Étape » | Cause (tentée) : v16 prenait le dernier début parmi les tests jamais finis ; un test laissé sans fin (processus relancé entre deux tests) revenait comme « interrompu » bien après. Maintenant seul le dernier début compte, s'il n'a pas de fin. | `V17BenTestTest` (2 tests) |
| V5 Tout recommencer | Boîte « Tout effacer ? Les tests déjà joués seront perdus. » Annuler / Effacer. | `V17EcranTest.startingOverAsksFirst` |
| V6 mise à jour | benTest construit en local : versionCode 17 (v16 était à 1) ; l'appli de Benjamin garde son numéro. | `app/build.gradle.kts` |
| V7 changelog | Réécrit, réplique de Bohort. | `changelog.txt` |

État : tenté (constat sur le téléphone de Benjamin à faire).

## Relecture neuve (sous-agent, 2026-12-04) : rien de grave
Corrigé : variable morte dans `Robot.look()`, aide de test inutile. Restes notés, hors fiche :
- Appli tuée entre deux tests (ni début ouvert, ni fin de partie) : l'accueil propose les départs, pas « Reprendre » ; « Tout tester » reprend bien, « Contrôler puis découvrir » recalcule sa liste (ancien, v16).
- « Envoyer le rapport maintenant » pendant un passage ouvre le partage par-dessus le studio : le test en cours peut noter une sortie et un temps faussé (rien n'est perdu).
- Un plantage lu pendant un test ensuite rejoué n'est plus qu'une note.
- versionCode 17 en dur : la prochaine BenStudio Test devra le monter.

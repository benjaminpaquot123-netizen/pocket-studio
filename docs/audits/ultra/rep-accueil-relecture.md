# REP-ACCUEIL : relecture neuve

Relecteur : agent neuf, lecture seule

relu : cfbc3d7324bc33ee44efd8303fd8eaadd94c49ad

| N° | Gravité | Constat | État |
|---|---|---|---|
| 1 | mineur | T17-85 : la ligne « Nom du morceau : celui du style, ou « Mon projet N » » ne dit pas le cas d'une démo, dont le morceau garde le nom de la démo. Le cas se voit surtout quand la page s'ouvre sur les démos (« Écouter une démo »), avec cette ligne plus bas. | ouvert, déclaré dans le rapport (« Ce qui reste ») |
| 2 | mineur | T17-47 : dans la fenêtre du nom d'un son, deux sons réglés à la main (sans nom) partagent le même brouillon ; le nom tapé pour le premier est proposé au second. | ouvert, déclaré dans le rapport ; le nom se voit avant de valider |
| 3 | mineur | T17-23 : le retour du Remix est prouvé par l'accueil et sa porte, pas en passant par `AppRoot.kt`. Les appels d'`AppRoot.kt`, lus, vont dans le bon ordre. | ouvert, déclaré dans le rapport |
| 4 | mineur | T17-47 : aucun test ne joue une reconstruction de l'écran avec un brouillon en cours. Le code le garde (`rememberSaveable`). | ouvert, non déclaré |
| 5 | mineur | SEA-84 : le test ne lit les nouveaux textes du premier lancement qu'en français ; les 14 traductions ne sont vérifiées que par lecture. | ouvert, non déclaré |

## Vérifié (par lecture du code et par git)

- Les 11 défauts de la fiche, chacun avec son code et son test. Aucune phrase d'acceptation trouvée non tenue, sous la réserve du n° 1.
- T17-85 : le rythme de départ, le projet vide et le tuto sont créés sans nom et prennent « Mon projet N », comme la ligne l'annonce ; un style prend le nom du style.
- T17-98 : les démos viennent en tête quand la page s'ouvre depuis l'accueil. Sans aucun projet aussi : la page n'est pas construite sous l'accueil, la demande est donc bien lue à l'ouverture. Aucune demande oubliée trouvée pour une ouverture suivante.
- Hauteur de l'accueil : gardée au retour d'une page, remise à zéro quand un morceau est ouvert ou quand on redemande l'accueil. Aucune fuite trouvée.
- Page « Nouveau morceau » : repart à neuf depuis l'accueil, garde son état si l'écran est reconstruit.
- Brouillons de nom : gardés par Retour, effacés par OK ou Garder et par Annuler (et par « Au hasard » pour un son).
- Les 14 `rep_accueil.json` : 4 clés chacun, `%s` présent, sens juste, « Aide » et « Plus » traduits comme dans le reste du catalogue, « और » en hindi compris. La phrase du Remix réutilisée existe dans les 14 langues.
- Les 4 clés retirées : plus aucun usage à cette tête, apport de l'intégration compris.
- Les 67 fichiers du lot sont tous dans la liste permise. L'intégration 3d7ac8d1 est entièrement fusionnée.
- Rapport : aucune affirmation contredite par le code lu.

## Pas vérifié

- Aucun test rejoué (Gradle interdit) : tests ciblés, rouges d'avant correction, garde transverse et self-test sont repris du rapport.
- Le rapport renvoie au « fini » pour le self-test rejoué sur la tête relue : résultat non vu ici, à contrôler par le chef.
- Aucune capture regardée, aucun essai sur téléphone : la place réelle à l'écran (T12-85, T17-37, SEA-73, T12-16) repose sur les tests.
- Traductions jugées par lecture, sans locuteur natif.

Verdict : 0 bloquant, 0 grave

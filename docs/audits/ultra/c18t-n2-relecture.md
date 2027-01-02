# Relecture neuve : lot C18T-n2

relu : d96a6464fe9c2bab04ff1da360e093808c6a3fce

## Relecture à la porte du paquet 50
Tête d96a6464fe, comparée à l'intégration 61c819afe5, entièrement contenue. Lecture seule : aucun test joué par cette relecture.
- Fusion d'absorption refaite à blanc : identique. Aucun marqueur, 91 zones de textes une fois chacune, 14 catalogues valides, rien de perdu ni en double.
- Lots portés 11 et 55 : tous leurs commits de code et de textes sont là, aucune déclaration doublée. Code Kotlin changé relu, passages en mesures autres que 4/4 compris.
- Gêne la plus sérieuse : import validé pendant « Je cherche les parties… ». La feuille compte sur des briques et n'annonce aucune coupe. S'il n'y a pas assez de briques ou de parties, la chanson entre sans briques ; au-delà de 256 mesures, sa fin est coupée. Rare, annulable, chanson gardée entière, et un message après l'import signale en principe le dépassement : classé gêne, pas grave.
- Incomplet, annoncé par le lot : « coupée » sur un pad du mélange simple est dessiné, mais AppRoot.kt ne le branche pas ; on ne le voit donc pas dans l'appli. Rien ne régresse. AIL-46 n'est pas pris.
- Détail : deux variables du même nom dans la feuille d'import (simple avertissement).
- Détail : la liste des fichiers du rapport oublie ceux des lots portés (InstrumentPanel.kt, GuideActions.kt, c18t_55.json, tests du 11 et du 55).
- Aucun secret, son ni lien symbolique repéré.

## Relecture d'avant l'absorption
relu alors sur 479b21335d3d094ba57cc0af9edde47b9d3f530a

## Relecture à la porte du paquet 50

- Fusion 1eb52f985 (84295aa81 et 1015cfb28) refaite avec `git merge-tree` : un seul conflit, dans `SongImportSheet.kt` ; tout le reste est identique à la fusion automatique. Aucun marqueur, 91 zones c18t une fois chacune, catalogues JSON valides, les phrases de la feuille sont dans les 14 langues.
- « Mettre dans mon projet » : les deux parties vivent ensemble. De 11 : les parties sont attendues, « Annuler » arrête tout, le passage est ramené à ce que la chanson contient. De n2 : l'interrupteur est bloqué et la raison dite, et aucune brique n'est demandée si une partie n'a pas de place, y compris après l'attente.
- Tests de 11 (`C18t11SheetTest`, `C18t11BeatTest`, `C18t11SongEndTest`, `C18t11SectionsTest`) et `C18tN2BricksFullTest` : pour la feuille, rien ne se contredit à la lecture ; `C18t11SheetTest` et `C18tN2BricksFullTest` lus en entier, les trois autres non. Aucun n'a été joué.
- Reste du code propre à n2 (WhatActs, FxPresets, WorkshopPieceSheet, Spectrum, SimpleMix) relu contre la tête du lot 11 : pas de fonction disparue, pas de double ajout, pas de travail du paquet défait. Rien dans le thread audio.
- Gêne, à la rencontre des deux lots : import validé pendant « Je cherche les parties… » avec quelques briques libres mais pas assez. La chanson entre sans briques et sans le dire ; au-delà de 256 mesures sa fin est coupée, alors que la feuille annonçait la durée entière. Cas rare ; n2 écrit le manque de briques, pas la coupe. Hors de ce cas pressé, n2 fait bien annoncer la coupe.
- AIL-51 : dessin seul, `AppRoot.kt` ne passe pas encore `padMutes`. Un pad coupé n'est donc toujours pas signalé dans l'appli. Le rapport le dit et ne le compte pas parmi les corrigés.
- Rapport : « fichiers: » correspond aux 11 fichiers propres au lot (6 de code, 5 classes de test). Détails : il ne parle pas de la fusion avec 11, et ses contrôles s'arrêtent à c2e641286 ; les tests de la feuille sont donc à rejouer sur cette tête. « tests: » ne cite pas `C18tN2ModelTest`, nommé plus bas.
- Détail : dans le clic du bouton, `asked` (le choix) porte le même nom que `asked` (les parties) plus haut ; sans effet, mais trompeur à lire.
- Ni secret repéré, ni audio, ni lien symbolique. Les autres lots portés (75, 66…) n'ont pas été relus ici.

## Relecture d'avant l'absorption
relu alors sur c2e641286f79cbefab92a8343b9942179ae0f563

**Qui relit** : un sous-agent relecteur, qui n'a pas écrit le code, en lecture seule, sans lancer de test. Premier passage sur 062333f1 (tout le code du lot), second sur c2e64128 (la correction 14e9358a, le rapport, la fusion du paquet 49). Aucun code changé depuis ; seul le rapport a été retouché après (0ced0aa1), avec les trois retouches demandées et les contrôles d'après fusion, que le relecteur n'a pas revus.

## Trouvailles
1. Moyen, AIL-36 : seuls les conseils d'effets sont corrigés ; « Basson » reste une basse ailleurs (`TrackRoles.kt:21-26`, `SoundBrowser.kt:128`, `TutoChecks.kt:760`). Fichiers hors liste : « restes » dans le rapport.
2. Moyen, AIL-45 : un ronflement de secteur baissait une note juste d'une octave. Corrigé (14e9358a) jusqu'à 15 % de la note ; à partir de 20 %, elle baisse encore : limite écrite dans le rapport.
3. Mineur, AIL-45 : des notes très riches et aiguës tombaient d'une octave (14 cas simulés sur 8 658). Plus aucune après 14e9358a.
4. Moyen, AIL-51 : la ligne proposée pour `AppRoot.kt` ne compilait pas, faute d'import. Nom complet mis dans le rapport.
5. Mineur, AIL-42 : un import pressé, sans brique libre, n'en disait rien. Corrigé (14e9358a). Reste le cas « quelques briques, mais pas assez », validé pendant la recherche : limite écrite.
6. Mineur, AIL-42 : vider une seule brique ne suffit pas toujours. Limite écrite.
7. Mineur, AIL-34 : sur tout le morceau, la batterie empruntée à une autre partie et la partie plus courte que sa boucle ne sont pas suivies. Restes écrits.
8. Mineur, AIL-43 : un nom vidé puis validé donne toujours le nom automatique. Lecture à confirmer par le chef.

Non vérifié par le relecteur : les comptes de tests, pris dans les journaux de l'équipe ; l'accordeur, simulé sur une copie en Python, jamais au micro ; le contenu de `PadLiveScreen.kt`, venu de l'intégration.

Verdict d'alors : 0 bloquant, 0 grave

Verdict d'alors : 0 bloquant, 0 grave

Verdict : 0 bloquant, 0 grave

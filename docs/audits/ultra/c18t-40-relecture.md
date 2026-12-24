# C18T-40 : relecture neuve

relu : bd689d4c334adbaa08c59275493ac23bc51ec301

## Méthode
Lu, pas joué : la fiche, les décisions, le rapport, les sept commits de code et l'état final des neuf fichiers de l'appli et des cinq classes de test. Aucun Gradle lancé.
- Relu en deux fois : la tête 4b856bce en entier, puis la différence jusqu'à bd689d4c. Celle-ci ne touche que le rapport et les décisions ; le code reste celui de b96f668b.
- Seul essai fait : les expressions de `LogTail.kt` (sauf `namedLines`, `jsonInput` et `packsMissing`), recopiées dans un petit programme Java hors du dépôt. 17 lignes d'exemple et 36 longues lignes de marques répétées y sont passées.
- Résultats présents dans `app/build/test-results` à la première lecture : 48 classes, 754 tests, 0 rouge, 27 sautés. C'est le passage de la garde transverse, et ces chiffres sont ceux du rapport.
- Aucun résultat `C18t40…` n'y restait. Je n'ai donc pas pu vérifier les 293 tests verts, les nombres de rouges ni le self-test (391 verts) : je les reprends du rapport.

## Clavier débranché, apprentissage (C18-notes-13, 17, 18)
- `disconnect` relâche les notes, puis `restControls` lève la pédale et remet les molettes au repos, seulement si ce clavier les avait bougées. Les pads tenus du Pad Live sont relâchés.
- Au relâcher, `noteOff` regarde ce que la touche était quand on l'a pressée. Une note tenue avant « Apprendre » se termine donc bien.
- Les trois tests cités par la fiche existent et vérifient ce que reçoit le moteur. Deux témoins couvrent la touche apprise et le débranchement au repos.
- Phrases tenues.

## Appel (C18-live-80)
- Un refus de `requestAudioFocus` suit le même chemin que l'appel qui arrive pendant la lecture. La demande part après la mise au premier plan du service, donc dans le bon ordre.
- Le test cité et son témoin (son accordé) portent sur l'arrêt. Le petit bout de musique possible avant l'arrêt est écrit comme limite.
- Phrase tenue, avec cette limite.

## Sons (C18-moteur-34, 33)
- Le centre et le grave vont des deux côtés, les gauches à gauche, les droites à droite. Le gain empêche de dépasser le plein niveau. Les formes de 3 à 8 canaux sont testées.
- « Couper » ne fait le fondu que du côté coupé. Le début, la fin et la double coupe sont testés.
- Phrases tenues.

## Rapports de bug (C18-fichiers-10, 11, 12, 13, 29)
- Noms de fichiers et de projets : les formes de la fiche sont cachées et la cause reste lisible. Mes essais n'ont montré aucune fuite hors des limites écrites, et aucune ligne lente (toutes sous 300 ms).
- « Quel que soit le nom » n'est pas tenu à la lettre pour C18-fichiers-10 : les exceptions sont écrites dans les décisions et le rapport.
- Plantage : un rapport ordinaire part sans l'ancien plantage, et la croix « Retirer » l'enlève. Le texte « Retirer » était déjà utilisé ailleurs dans l'appli.
- Projet impossible à joindre : le fichier est fait avant le texte, et le rapport dit qu'il manque.
- Mots tapés pendant la préparation : ils restent dans le champ.
- Les tests cités existent et portent sur le bon comportement.

## Deux titres (C18-langues-14, 21)
- Le nom du clavier n'est plus limité à une ligne.
- Le titre de la page « lecture en arrière-plan » prend toute la largeur, l'état passe dessous, et le titre rapetisse si un mot dépasse. Le test mesure toutes les langues à 100, 115 et 130 %.
- Phrases tenues. Je n'ai pas regardé de captures.

## Règles du lot
- Les commits du lot ne touchent que les fichiers permis.
- Rien ne touche le code du moteur ni le callback audio.
- Je n'ai vu aucun secret, audio, chanson de Benjamin ni nom de modèle dans les changements et les messages du lot.
- Les commits rouges précèdent bien les verts.

## Constats
1. **Mineur, levé** : `docs/decisions/c18t-40.md:4`. La baisse de niveau d'un 5.1 était donnée à environ 2 %. Le texte dit maintenant environ 12 % (1,1 dB), ce qui est juste.
2. **Mineur, levé** : `docs/audits/ultra/c18t-40-rapport.md:3-4`. L'écart avec la ligne « Après : C18T-33 » de la fiche est expliqué : le chef l'a remplacée dans son message d'ouverture, et ce lot part avant 33. Je n'ai pas vu ce message, je le reprends du rapport et de l'équipe. La fusion de l'intégration (790fead7) est citée.
3. **À savoir, levé** : `app/src/main/java/com/pocketstudio/app/midi/MidiViewModel.kt:533-542`. Si l'apprentissage finit avant qu'on lâche, un relâcher part quand même, comme avant le lot, et aucun test ne couvre ce cas. C'est maintenant écrit dans le rapport. La décision C18-notes-18 garde sa phrase générale (« ne joue ni ne relâche rien ») : le rapport en donne l'exception.
4. **À savoir, levé** : `app/src/main/java/com/pocketstudio/app/report/BugReportViewModel.kt`, `request`. Pendant « Prendre une capture » d'un rapport de plantage, rouvrir la fiche par « Signaler un bug » retire le plantage. C'est maintenant écrit dans le rapport.
5. **À savoir** : les limites assumées sont écrites : noms encore visibles en partie, causes parfois perdues, bout de musique avant l'arrêt pendant un appel, pédale apprise comme bouton au débranchement, plantage d'un rapport fermé non reproposé. L'arrêt pendant un vrai appel et l'ordre des canaux d'un Ogg ou d'un Opus restent à constater.

Verdict : 0 bloquant, 0 grave

# Relecture neuve : lot C18T-16

relu : bb66d35e21bab41dc54413b7644a619cb13835c0

## Relecture à la porte du paquet 50

- Fusion : le second parent est bien la tête de l'intégration (78bd264476), rien n'est ajouté après. Refaite à blanc : seuls des fichiers de textes étaient en conflit ; aucune clé perdue, aucun texte vidé ; les 91 zones sont là une fois chacune dans les 14 langues.
- Code relu contre la tête actuelle : l'intégration n'a touché aucun fichier d'appli du lot depuis sa base. Rien de défait, rien en double.
- Depuis l'ancienne relecture (5c392daabf), hors fusion : seul le fichier de relecture a changé. La liste des fichiers correspond au diff pour le code et les tests (I18n.kt y figure mais est déjà identique dans l'intégration).
- Les huit textes neufs existent dans les 14 langues.
- Chaîne pro : les effets sont échangés de place par l'action du Mix, réglages gardés ; rien n'est effacé quand le master est plein, un message le dit.
- Export sans limiteur : un fichier 16 ou 24 bits dont les crêtes dépassent garde son avertissement ; le vert ne vaut que pour le 32 bits, qui les garde.
- Gêne : si les bits ont été choisis à la main, le bilan suit la pastille « Sans limiteur », qui peut avoir été touchée après l'export (écrit dans les décisions).
- Détail : les premières secondes, « fort / pas fort » du Mix simple est une estimation tirée des crêtes.
- Aucun secret, aucun audio, aucun lien symbolique dans le diff. Aucun test joué par cette relecture : tout est jugé à la lecture.

## Relecture d'avant l'absorption
relu alors sur 5c392daabf4c729060c4775eb2861790919f0ab8

Méthode : lecture du diff depuis `ddcdae61`, du code autour, du rapport et de la décision. Aucun test joué, aucun rouge constaté, rien compilé ni essayé sur un téléphone : « tenu » veut dire tenu d'après le code. Les nombres de tests du rapport ne sont pas rejoués ici.

## Points « tentés »

Les douze tiennent d'après le code. Vérifiés de près : l'effet ouvert suit ses réglages, par ses flèches comme par la chaîne pro ; la chaîne pro garde les réglages et les automations des étages qu'elle rallume ou déplace ; le changement d'outil relance aussi le geste, la ligne commencée ne survit pas ; sans limiteur, un fichier qui écrête vraiment (24 bits choisis à la main) reste en orange.

## V1-246

Bien « bloqué » dans le rapport, et classé « ne corrige pas ». C'est exact : `AppRoot.kt:3831` montre `SimpleMixTab` en Simple, donc le texte changé (`mixer/MixerScreen.kt:945-953`) ne s'y voit pas ; le texte visible est `audiotracks/AudioTracksScreen.kt:310`. Défaut ancien, toujours ouvert : il lui faut une fiche. Le code ajouté est sans effet et sans danger.

## Constats, tous mineurs

1. V1-122, `mixer/MixerScreen.kt:480-492` : la place du volume n'est réservée que si elle tient avec les curseurs au plus bas. Estimation, non mesurée : cela tient en 411 × 891 avec les barres de l'appli ; à l'échelle 130 % ou sur petit écran, le volume passe sous le pli. Le rapport le dit.
2. V1-215, `rhythm/RhythmScreen.kt:1899` : « Place du pad » et « Place du coup » n'ont pas le bouton « Centre ». La fiche ne visait que la console ; le rapport ne le signale pas.
3. C18-morceau-17, `mixer/SimpleMix.kt:478` : un son de batterie coupé seul en Pro garde son niveau dans la batterie dépliée du Simple. Dit au rapport.
4. Chaîne pro, `mixer/MasterPro.kt:143-171` : un toucher peut coûter plusieurs « Annuler ». Dit au rapport.
5. Chaîne pro, `mixer/MasterPro.kt:433` : master plein, la ligne orange s'affiche avant même qu'on touche le bouton.
6. V1-146, `mixer/MasterLoudness.kt:353` : bits choisis à la main, toucher la pastille après l'export change le verdict. Dit au rapport.
7. C18-morceau-34, `synth/PlayPanel.kt:103` et `105` : tronqué au lieu d'arrondi, hors liste. Dit au rapport.

## Rapport et périmètre

États, limites et liste de fichiers conformes au diff ; les dix-neuf tests des lignes « chemin » existent. Textes : les mêmes huit clés dans les 14 langues, sans doublon avec les autres zones. Aucun code du moteur touché.

Verdict d'alors : 0 bloquant, 0 grave

Verdict : 0 bloquant, 0 grave

# Relecture neuve du lot REP-TUTO-5

Relecteur : sous-agent neuf, lecture seule

relu : 326f9dcc33d23a68cf2fc7d6a7b37e3803eb8924

## Vérifié
- Tête du dépôt égale au sha relu, arbre propre. Les sept commits du lot ont été lus. Le dernier (326f9dcc3) ne porte que le rapport ; le code testé annoncé (b37fee555) est donc bien le code livré.
- Fichiers : tous dans la liste permise de la fiche. Aucun secret, audio ni nom de modèle repéré dans le diff et les messages des commits. Les trois têtes citées en base (127228d80, 52eaa8817, 27794fe57) sont bien dans l'historique.
- T12-15 : le bouton sous la grille porte la même clé que la consigne (« Copier sur les mesures suivantes »). `TutoLineBesideButton` le mesure en premier et le passe sous la phrase quand les deux ne tiennent pas côte à côte. Rien ne coupe son texte, qui peut aller à la ligne.
- T17-77 : seules les familles qui ont un tuto sont proposées, la famille choisie est gardée (`rememberSaveable`), les noms passent par `tutoText`, et le repère « autres » ne compte que les styles.
- T12-63 et TUTOA-59 : déjà faits, sans changement de l'appli, comme annoncé.
- TUTOA-55 : phrase dite par une zone polie de 1 dp, sans toucher ; le nom vient du registre, sinon du bouton de synthé ou de la tranche du mixeur. En arabe, la zone est placée depuis la gauche de la fenêtre, comme l'anneau.
- TUTOB-39 : la feuille défile jusqu'à « Revenir au tuto » dès que la bonne tonalité est choisie, y compris si elle l'était déjà à l'ouverture.
- Traductions : les 14 fichiers `tuto_rep5.json` ont les mêmes 4 clés, avec `%s` partout. Comparés aux phrases voisines dans les 14 langues : pas de contresens vu, registre cohérent (tutoiement, formes polies en coréen).
- Rapport : chaque test annoncé rouge existe dans 04e01f91d, et les noms de tests cités existent.

## Pas vérifié
- Aucun test ni compilation lancé : les rouges, les verts et les nombres du rapport (719, 1666, 551 tests, robot du tuto, self-test) ne sont pas confirmés ici.
- Rien vu sur un téléphone ni sur une capture ; TalkBack non écouté.
- Traductions non relues par un locuteur natif.
- Conformité à `docs/DESIGN.md` : fichier non relu en détail.
- Le caractère hérité des rouges listés par le rapport n'a pas été contrôlé.

## Constats
1. **Gêne** : `app/src/main/java/com/pocketstudio/app/tuto/TutoPanel.kt:2402-2484`. Petit écran, texte à 130 %, cours en route : en ouvrant « J'apprends », aucun style n'est visible ; il faut défiler ou toucher une famille. Déclaré par le rapport.
2. **Gêne** : `app/src/main/java/com/pocketstudio/app/synth/PianoRoll.kt:1948` et `:1966`. Dans le piano roll, la phrase et le bouton disent encore « Copier », alors que l'étape dit « Copier sur les mesures suivantes » : le défaut T12-15 y reste. Fichier hors liste, déclaré par le rapport.
3. **Gêne** : `app/src/main/java/com/pocketstudio/app/tuto/TutoPanel.kt:2573` et suivantes. TUTOB-39 n'est tenu qu'en partie : la phrase d'acceptation parle de l'ouverture de la feuille, or le bouton n'arrive en vue qu'après le choix de la bonne tonalité. Le test utilise une simple boîte qui défile, pas la vraie feuille du bas. Les deux points sont déclarés par le rapport.
4. **Détail** : `app/src/main/java/com/pocketstudio/app/tuto/TutoPanel.kt`, clic sur une famille (`family = f; scope.launch { … scrollTo … }`). Le défilement peut partir avant la mise en page de la nouvelle liste, et donc être borné par l'ancienne. Scénario : une famille courte est affichée, on touche « Tous » ; les familles peuvent s'arrêter plus bas que prévu. Elles restent visibles. Déduit de la lecture, non rejoué ; les tests ne couvrent pas le passage d'une liste courte à une longue.
5. **Détail** : `app/src/main/java/com/pocketstudio/app/learn/Spotlight.kt:629-647`. Si l'anneau passe, sans s'éteindre, d'un contrôle sans nom à un autre contrôle sans nom, la phrase reste « Le contrôle à toucher est entouré. » : la zone ne change pas et TalkBack ne la redirait sans doute pas. Déduit de la lecture.
6. **Détail** : `app/src/test/java/com/pocketstudio/app/tuto/RepTuto5PanelTest.kt:148-178`. Pour TUTOA-38, le test rouge d'origine (`theChaptersLabelKeepsItsSizeInEveryLanguage`) a été renommé et assoupli en 828fc5c3a : 11,4 sp à 100 % sauf en néerlandais, 8,8 sp ailleurs. La fiche laissait ce point à trancher et la décision est écrite, mais le tableau du rapport ne dit pas que le test rouge a été réécrit.
7. **Détail** : `app/src/test/java/com/pocketstudio/app/tuto/RepTuto5BuildUpCounterTest.kt:16`. Le test de TUTOA-59 ne lit que le texte français (« n mesures »), alors que le cas d'origine venait de l'espagnol ; une traduction au mauvais nombre passerait. Les phrases espagnoles de deep house relues ici disent bien 4 compases. Le rapport ne signale pas cette limite.
8. **Détail** : `project-model/src/main/resources/i18n/ja/tuto_rep5.json` et `project-model/src/main/resources/i18n/ko/tuto_rep5.json`. « Famille » y est rendu par ジャンル et 계열, alors que la bibliothèque de sons (`LibraryScreen.kt:383`) dit ファミリー et 종류. Le japonais dit aussi タッチ là où les phrases voisines disent タップ. Compréhensible, mais pas uniforme.

Verdict : 0 bloquant, 0 grave

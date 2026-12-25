# Relecture C18T-53

relu : b76de5ebba26798d92edd19bb03c663ec700f90a

## Méthode

- Lecture seule du diff `f88ce83d..a0b79045` (`app`, `docs`, `project-model`), des six classes de tests `C18t53*`, des décisions, du rapport (lu après avoir jugé le code), et de la résolution de la fusion `f88ce83d`.
- Les 14 catalogues `c18t_53.json` et le remplacement « Fin » par « Intro » ont été passés dans un petit script de contrôle, hors du dépôt.
- Aucun test ni compilation lancé par la relecture ; seuls scripts du dépôt joués, en lecture : `rapport-zone.py` et `relecture-verdict.py`. « Tenu » veut dire « tenu à la lecture du code et de son test », pas « rejoué ».
- Self-test : vert, 401 verts, 0 rouge, 0 en quarantaine, 168 sautés ; joué par l'équipe sur `e444c484` (résumé lu). Depuis, seul le rapport a changé (`git diff e444c484..a0b79045`).

## Défauts

1. **Mineur, pas de second avertissement après une retouche.** « Suivant » trop tôt, l'avertissement s'affiche ; on pose une case, il s'efface et la consigne revient ; l'étape n'est toujours pas bonne ; « Suivant » passe alors sans nouvel avertissement. `skipSaid` n'est remis à zéro qu'au changement d'étape (`TutoController.kt:491` et `:1203`), alors que `:1313` efface le message. L'étape suivante dit que la précédente reste à faire. Déclaré au rapport. Piste : `skipSaid = null` à la ligne 1313.

2. **Mineur, langue changée pendant l'avertissement.** `tooSoon` compare la fin du texte à la phrase dans la langue du moment (`TutoController.kt:201`) : l'avertissement reste dans l'ancienne langue et n'est plus reconnu. Cas rare, déclaré au rapport.

3. **Mineur, partie en trop sans nom.** Une partie en trop au début dont le libellé est vide est écartée (`TutoChecks.kt:1437`) : l'étape se coche sans rien dire. Cas rare, déclaré au rapport.

4. **Mineur, tests un peu courts.** V1-129 n'est pas testé à 200 %, où le code se comporte autrement (`TutoPanel.kt:1109`). V1-258 : la partie « mesure » de la phrase n'est pas prouvée. Ces deux limites sont dites au rapport. V1-255 est testé à 100, 130 et 200 %, mais seulement en français et en allemand, sur la seule étape du kick techno.

5. **Réparé (mineur), rapport peu exact sur V1-114.** La phrase d'acceptation citait le test à 100 %, alors que le défaut n'était rouge qu'à 200 %. Elle cite maintenant `C18t53AddPartsTest#theSecondPartIsWholeOverThePanelAt200`.

6. **Réparé (mineur), rapport refusé par le contrôle du portail.** Trois lignes « chemin » citaient `C18t53TutoChecksTest`, qui est dans `project-model`. Elles sont retirées et les trois tests restent cités ailleurs dans le rapport. `scripts/bench/rapport-zone.py`, rejoué en lecture sur `a0b79045`, accepte le rapport.

## Constats

### Par id

- V1-263 : tenu, panneau déplié et replié ; voir le défaut 3.
- V1-256 : tenu.
- V1-260 : tenu ; seules les cases que le cours veut douces sont vérifiées (`TutoChecks.kt:824, 839`).
- V1-267 : tenu.
- V1-130 : tenu.
- V1-255 : tenu ; voir les défauts 1, 2 et 4.
- V1-199 : tenu, avant comme après `d80d04ed`.
- V1-129 : tenu à 100 et 130 % ; à partir de 150 %, « Lire la suite » reste, choix écrit dans les décisions.
- V1-257 : tenu.
- V1-262 : tenu.
- V1-264 : tenu ; « 0 étape » ne peut pas s'afficher.
- V1-261 : tenu.
- V1-266 : tenu ; la note en pointillé s'écrit au lever du doigt, la grille ne part donc pas pendant l'appui.
- V1-258 : tenu pour la couleur ; voir le défaut 4.
- V1-259 : tenu dans les 14 langues.
- V1-114 : tenu à la lecture.

### Points contrôlés sans défaut trouvé

- **`d80d04ed`.** Le même texte, écrit en toutes lettres aux trois endroits où la constante servait. Aucun usage de la constante ne reste, la clé existe dans les 14 langues, le comportement ne change pas.
- **Fusion `f88ce83d`.** Les fichiers des commits de code et de tests de C18T-70 et C18T-25 comparés sont identiques en tête. Les écrans gardés de notre côté n'avaient aucun commit propre de C18T-70.
- **Fils d'exécution.** Le retrait de l'avertissement vient après le contrôle qui jette une réponse périmée (`TutoController.kt:1310-1313`). Pas de course neuve trouvée.
- **Langues.** Sept textes par langue, pluriels polonais et arabes présents.
- **Rapport.** Tous les tests qu'il cite existent, ses restes déclarés concordent avec le code. Rien n'est contredit par le code ou les tests.

### À traiter par le chef à l'entrée

- Clé orpheline « Presque fini ! » (`tuto.json`, 14 langues), hors de la liste du lot : à retirer. Le rapport la déclare parmi les causes du rouge `I18nCatalogTest#noTranslationIsLeftUnused`.

## Règles

- Fichiers : tous les fichiers du diff sont listés au rapport. `Spotlight.kt` n'est pas dans la fiche, mais la consigne de relecture le donne comme permis.
- Rouge avant vert : présent dans le journal pour chaque série (`db5580ec` puis `f30f7e71` ; `cfa44914` puis `b50c6a62` ; `f783cdf6` puis `ea4a2a5d` ; `fbc16132` puis `356a485f` et `bfbe5fc1` ; `7119e365` puis `cf12c508`).
- Dépôt public : aucun audio, secret ni chanson vu dans le diff.
- Commits et commentaires de code en anglais, interface en français.
- Thread audio : moteur non touché.

## Hors périmètre

Non vérifié :

- l'exécution des tests (self-test compris), de la garde transverse et du balayage du tuto, ainsi que les chiffres donnés par le rapport ;
- que chaque test rouge l'était bien à son commit ;
- les captures d'écran ;
- un vrai téléphone.

## Relecture neuve de la fusion af000d4551 (intégration, paquet 49 entré), 2026-12-24

Relecteur neuf, lecture par git seulement (`git show`, `git diff`, `git merge-tree`). Aucun test, aucune compilation, aucune capture. Parents : 82e012ba8b (lot) et 245d32ff8b (intégration).

- **Résolution à la main** : un seul conflit, dans `PadLiveScreen.kt` : `padWithRoom` et `SOUNDS_LAND_MS`, mêmes déclarations des deux côtés, dans l'ordre inverse. La tête les garde une fois chacune (`:554`, `:557`). Le reste de la tête est identique à la fusion automatique, rejouée à part. Rien de perdu ni d'inventé.
- **Fichiers du lot** : les 29 fichiers de la ligne « fichiers: » sont identiques à la tête du lot avant la fusion, `PianoRoll.kt` et le tuto compris. La fusion ne change aucun Kotlin de production. Hors textes et docs, elle apporte six fichiers (`ScenariosTour10.kt`, `GuideViewModelTest.kt`, `garde-classes.txt`, `garde-integration.sh`, `lots-ouverts.sh` et son test).
- **Catalogues** : 3184 JSON valides, sans doublon ni valeur vide ; 11 clés retirées volontairement d'un côté ou de l'autre (8 par la purge 4662f976fc, 3 par le lot), aucune encore demandée par l'appli ; `I18n.kt` : 227 catalogues, sans doublon ; `c18t_53.json` : 7 clés, les mêmes dans les 14 langues, toutes utilisées.

Constats apportés par la fusion : aucun. Existants avant :
1. **Mineur** : « Presque fini ! » (`en/tuto.json:116` et les 13 autres langues) n'est plus utilisée que dans des commentaires de tests ; `I18nCatalogTest#noTranslationIsLeftUnused` devrait donc rester rouge à la tête (non lancé). À retirer avant la CI du paquet.
2. **Mineur** (texte) : « Rouges hérités » du rapport compte 14 clés orphelines et deux rouges d'`Oracles1215Test` ; ce compte date d'avant la fusion, à remesurer.

Non vérifié : compilation, tests, garde transverse et captures sur la tête fusionnée ; le fond des lots empilés (31, 51, 55, 60, 62, 64, 66, 70) et leurs fusions antérieures à a0b79045bf ; le contenu de `lots-ouverts.sh`.

`relu` passe de a0b79045bf à b76de5ebba : code relu à af000d4551 ; ensuite, seuls le rapport et les dossiers des sièges ont changé.

Verdict : 0 bloquant, 0 grave

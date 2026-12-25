# Relecture C18T-53

relu : a0b79045bf09c8f93ce26ddad9deeea1d794424f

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

Verdict : 0 bloquant, 0 grave

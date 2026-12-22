# REP-SYNTHE : relecture neuve
Relu : e24b8fc572cb2ed6ee1ae6d52908799c00062c09

## Vérifié, et comment
**Joué**, une fois, sur cette tête, arbre propre :
- `RepSyntheAcidTest` 4/4, `RepSyntheRollTest` 8/8, `RepSyntheScreenTest` 7/7, `RepSyntheSubTest` 1/1 : verts.
- `Coquille5BackFromNotesTest` : le parcours est vert ; l'autre test, `drive`, se saute (siège, « only with -Phuman.dir »).
- `F58HindiSimpleTest` : rouge sur `rep_coupe` (« म्यूट »). `I18nCatalogTest` : 1 rouge sur 13, la clé de `en/mode.json` « La basse qui couine de l'acid house, case par case ». Aucun des deux ne porte sur un mot de ce lot : le « hérité » du rapport tient.

**Lu** : la fiche, le rapport, les décisions, `git diff 3a76d1ff ea6710f4 -- app project-model`, la fusion de l'intégration.
- Fusion : `git diff ea6710f4 HEAD` est vide sur `synth` ; les fonctions de REP-RVM (`carried`, `laidDown`) sont là. Rien de perdu vu dans `PianoRoll.kt`.
- Pointillés : `dottedLeft` suit la même règle que `TutoChecks.notesLongEnough`.
- Fichiers d'appli, de tests et d'i18n du lot : tous dans la fiche. Shas rouge et vert du rapport : ils existent.
- Interdits : ni secret, ni audio, ni nom de modèle trouvé dans le diff et les messages de commit cherchés.

**Pas vérifié** : aucun rouge rejoué sur un parent ; les 111 tests, `garde-transverse.sh` et `selftest.sh` non rejoués (le rapport dit que ces deux derniers ne l'ont pas été non plus depuis la fusion) ; aucune capture regardée. Les constats ci-dessous viennent de la lecture, aucun n'est rejoué.

## Bloquant
Aucun.

## Grave
Aucun.

## Gêne
1. **T17-33, la grille ne vient que par le bouton « Notes »** (`SynthScreen.kt:214-229`, `355-363`). « Ouvrir dans Notes » sans pointillés, ou un retour sur le synthé resté en Notes, ne descend pas la page : l'enregistrement et les outils restent en haut, la grille dessous. Un commentaire dit que c'est voulu pour « Ouvrir dans Notes » (garder « Enregistrer » en vue) ; le rapport ne le dit pas. Le test ne joue que le bouton, en 392 × 852 dp, sans barre de pistes : petit téléphone et 200 % non prouvés.
2. **T17-04, la page bouge à chaque case touchée** (`AcidScreen.kt:153-159`). Quand « Accent » et « Slide » sont sous le bord, chaque toucher fait défiler 150 ms après ; en posant plusieurs cases de suite, la suivante peut avoir bougé sous le doigt. À 200 % ou sur petit écran, la case touchée peut sortir par le haut. Testé seulement à taille normale (392 × 852 et 360 × 780). La garde du tuto ne vaut que s'il attend des cases (`TutoHints.acid`).

## Détail
3. **CMA-34, touche Do** (`PianoRoll.kt:1754`) : le nom écrit passe toujours par `withOctave`. Dans une gamme où cette note s'appelle Si♯ (Do♯ majeur), la touche montre « Do3 » alors que la grille et la voix (l. 1718) disent « Si♯ ». Antérieur au lot, et hors des gammes à bémols de la phrase, qui est tenue.
4. **SONS-31-SUITE** (`PianoRoll.kt:211-231`) : en déplaçant une sélection pas à pas, une note croisée est réunie puis emportée avec elle. C'est la suite de la phrase demandée ; « Annuler » la rend.
5. **T17-73** : avec un instrument, ou en Mode simple, le bouton mène au haut de la zone Son, pas à des réglages (dit en commentaire, pas dans le rapport). Carte des réglages repliée : non prouvé.
6. **T17-58** (`SynthScreen.kt:570-577`) : le dossier de sons reprend le retour dès 64 dp visibles ; un retour peut donc ne changer qu'un bout de liste en bas d'écran. Le cas de la phrase est tenu et testé.
7. **SONS-39** (`PianoRoll.kt:547-552`) : choisir la longueur déjà en place appelle quand même `setSteps` ; étape d'annulation vide possible, non vérifié.
8. **MISC-12, ACCORDS-DE** : téléphone couché et tablette debout non prouvés à 200 %.
9. **Preuves** : ACCORDS-DE n'a pas de commit rouge, et le vert de T17-04 change aussi son test. Le rapport dit les deux.

## Le test Coquille5BackFromNotesTest
Changement justifié. L'ancien test acceptait deux retours, puis jusqu'à deux autres : il admettait le retour mort que T17-58 demande d'enlever. Le nouveau exige un retour par étape ; il est plus strict et vert. La fiche disait « à garder » : l'écart est écrit dans le rapport et la décision.

Verdict : 0 bloquant, 0 grave

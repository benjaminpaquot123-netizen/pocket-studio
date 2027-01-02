# Relecture neuve : lot C18T-39

relu : 90190dde3ed7c26cd41a0e76f18a101d79809554

## Relecture à la porte du paquet 50

- Fusion d'absorption 90190dde3 (139c323a3 et 47eb06370) : refaite avec `git merge-tree`, arbre identique (05f16c78c), donc propre. Aucun marqueur, 91 zones c18t une fois chacune, la phrase neuve est dans les 14 catalogues.
- Code propre au lot (CutModel, CutScreen, PadPick, StemBoardRouter), relu contre la tête du paquet : pas de fonction disparue, pas de double ajout, pas de travail du paquet défait. Pistes seulement regardées, recherche annulée, ↶ et mise à jour des pads se tiennent. Ces quatre fichiers ne touchent pas au thread audio.
- **À régler avant la CI du paquet, prévu par le lot** : `CutLocalNoteScrollTest#theOldMessageBackUnderTheNoteDoesNotPullTheColumnDown` exige encore le défilement que ce lot supprime. Il est inchangé dans cette tête, donc attendu rouge (lu, pas joué). Sa mise à jour existe seulement dans C18T-46 (71ba23107) : la prendre avec ce lot, ou faire entrer 46 dans le même paquet.
- **Ce lot n'est pas posé que sur 14** : il apporte aussi C18T-19 (551bce716), absent du paquet, soit quatre fichiers du moteur (Engine, NoteTrack, StemPlayer, Synth). Je n'ai pas relu ce code en détail ; une recherche de mots n'y montre ni allocation, ni verrou, ni journal ajoutés. Sa propre relecture disait 0 bloquant, 0 grave. Il doit passer la porte à son nom, avant ou avec 39.
- `CountWordsTest` : EN-COURS dit ses deux rouges hérités de 39. À la lecture, les phrases sans pluriel sont déjà dans la tête du paquet ; ce lot n'en ajoute aucune.
- Depuis 8e0cf4a70, seuls des textes ont changé (rapport, relecture, une décision). La décision ajoutée (« Enlever » prend d'abord le bout coché) est exacte : c'est ce que fait `CutModel.remove()`.
- Rapport : les tests cités existent, les shas aussi ; « fichiers: » correspond au diff, hors fichiers de 14 et 19. Détail : le tableau dit « gêne / détail », les lignes « corrige: » disent « moyen / mineur ». Le rapport nomme sa base 19, mais « fichiers: » ne la rappelle pas.
- Gênes connues, écrites au rapport : mise à jour encore proposée si l'on quitte l'écran avant l'arrivée puis qu'on envoie autre chose ; un message peut couvrir un outil si la courbe est hors de vue.
- Ni secret, ni audio, ni lien symbolique. Aucun test joué, aucune compilation.

## Relecture d'avant l'absorption
relu alors sur 8e0cf4a70bcba093d79550e99782d1083b27fc64

Relu alors sur `git diff 20e2766e 8e0cf4a7`, hors fusion a9f86f5e. Lecture seule : aucun test ni Gradle lancé.
Chemins : `app/src/main/java/com/pocketstudio/app/remix/`.

## Trouvailles
1. **Mineur, défaut 5 (remix-81) : « Enlever » peut enlever un autre bout que celui qu'on entend.**
   `CutScreen.kt:912` pose la ligne au point entendu puis appelle `model.remove()`, qui prend d'abord les bouts cochés (`CutModel.kt:470`, `chosen.ifEmpty { current }`).
   Or toucher le corps de la courbe pose la ligne ET coche le bout (`CutWave.kt:267-268`), et l'écoute va de la ligne jusqu'à la fin de la chanson (`CutScreen.kt:761`).
   Scénario : chanson coupée, toucher le corps du bout 1, « Écouter », laisser filer jusqu'au bout 3, « Enlever » : le bout 1 part, le 3 reste.
   Contrepoids : c'est la règle antérieure (remix-107/64, `docs/decisions/c18t-09.md` : les bouts montrés cochés partent), la coche se voit, ↶ rattrape. Deux phrases d'acceptation se contredisent donc, et `docs/decisions/c18t-39.md` ne le dit pas.
   `C18t39PieceHeardTest` ne le voit pas : il pose `model.cursor = 1_000L` (l. 46) sans toucher la courbe, donc sans coche. À faire : écrire la décision, ou trancher et tester ce geste.
2. **Mineur, défauts 6/7 (remix-62, remix-24) : une mise à jour réussie hors de l'écran peut rester proposée.**
   `CutVisits.arrived` n'est appelé que par l'écran de coupe (`CutScreen.kt:214-215`), et l'état ne garde que la dernière arrivée (`StemBoardRouter.kt:416` et `:547`).
   Scénario : « Mettre à jour aussi », quitter la coupe avant la fin, l'envoi réussit, envoyer autre chose depuis la planche, revenir : « Mettre à jour aussi » est encore là, alors que le pad joue déjà le nouveau son. Le retoucher refait le même son : rien n'est perdu.
3. **Détail, défaut 3 (remix-82) : un seul message à la fois.** Zoomé à la main et coupe arrêtée à la limite de bouts, seul « Coupé jusqu'à… » s'affiche ; « Seule la partie montrée est coupée » n'est pas dit (`CutScreen.kt`, vers 303-305).

## Phrases d'acceptation (à la lecture)
- Tenues, aucun chemin cassant trouvé : 1 (remix-179), 2 (remix-09), 4 (remix-178), 8 (remix-10), 9 (V1-099), 10 (V1-031), 11 (langues-05), 12 (remix-108), 13 (remix-67), 14 (V1-204).
- Tenues avec réserve : 3 (trouvaille 3), 5 (trouvaille 1), 6 et 7 (trouvaille 2).
- Non pris : 15 (V1-248), motivé dans les décisions (`CutSpanJourneyTest` et des décisions antérieures exigent le premier pad libre).

## Sain
- Recherche : une neuve annule l'ancienne ; les coupes d'arrivée ne remplacent pas une coupe déjà faite ; les bouts changés à la main sont gardés.
- Rotation : `StemBoardView.layout` (`StemBoardModel.kt:146-153`) garde l'étendue montrée, donc pas de faux « zoom à la main ».
- `CutModel` : `save`/`kept`/`stamp` n'écrivent que les pistes touchées ; ↶ retrouvé au retour, vidé si l'atelier a changé entre-temps (voulu).
- `cut_span_update` : grisé pendant un envoi ; refus immédiat rendu par `refused` ; une arrivée ancienne n'est pas prise pour la mise à jour (`arrival === before`).
- `SongCutFinder.phrases` avec `Int.MAX_VALUE` : pas de débordement.
- Tests neufs : ils prouvent leur phrase avec leurs témoins, sauf la réserve de la trouvaille 1. Aucun test sauté ajouté.
- Tests anciens changés : `CutCurrentMessageScrollTest` (V1-099), `CutSaysShelvedTest` (V1-204), `RetouchAsksTest` (remix-24) suivent la phrase neuve citée ; pas affaiblis.
- Interdits : fichiers du lot tous dans la liste ; ni audio, ni secret, ni nom de chanson ; aucun nom de modèle dans les commits du lot. Les 14 traductions portent la même clé.

## Pas pu vérifier
- Tests rouges puis verts, non rejoués.
- Rendu réel : 360 dp en allemand, texte ×1,3, couché ; captures non vues.
- `docs/audits/ultra/c18t-39-rapport.md` n'existe pas dans ce commit.

Note du correcteur, ajoutée après la relecture : la contradiction de la trouvaille 1 est écrite dans `docs/decisions/c18t-39.md` (`74d049fa`) ; les trouvailles 2 et 3 sont dans le rapport ; aucun code changé depuis.

Verdict d'alors : 0 bloquant, 0 grave

Verdict : 0 bloquant, 0 grave

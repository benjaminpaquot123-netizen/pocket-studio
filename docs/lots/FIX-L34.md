# FIX-L34 (correcteur, branche eq/fix-l34)

Base : eq/paquet-l34 (d246b3355) + origin/ccr-80af1a1b-mn0wec (fusion aae0e74c).

| # | Défaut | Preuve | sha |
|---|--------|--------|-----|
| 1 | Mix simple, « Tout à zéro » coupé au milieu d'un mot à 200 % | SimpleMixWholeWordsTest rouge puis vert ; « Tout remettre » (FrenchWords), L34WordsTest à jour | e88e9bda (rouge), 8bfce644 (vert) |
| 2 | ProjectsSafetyTest#aCopyOrAZipIsRefusedWhenTheOpenProjectCouldNotBeSaved | Rejoué seul : rouge (le message disait « morceau » depuis L34) ; le test lit le catalogue en français. Puis 20 passages sur 20 verts sous charge (2 processus `yes`) | ddb4b150 |
| 3-4 | REV-23/49 « Une piste muette reste muette quand je modifie ses notes pendant la lecture. » | Rejeu : les retouches directes (notes, pas) sont déjà retenues (grille Live divergente, waitsFor). Chemin restant trouvé : « Refaire » une prise pendant le morceau renvoyait toute la batterie de la scène, coupée dans la partie (kick entendu). MutedPartEditTest rouge (`[[10, 1.0, 0, 65536]]`) puis vert ; garde `!waitsFor(DRUMS)` dans removeTake. Notes et pas : tests de non-régression | af398ac9 (rouge), dbc60eef (vert) |
| 5 | « Un ancien projet vide que j'ai renommé n'est pas remplacé ni effacé. » | OldBlankProjectTest.anOldBlankSongTheUserRenamedIsKept rouge puis vert : blankBeforeTheNewKick tient compte du nom (même règle que ProjectCatalog.isUntouched, corrigé par RESTES-C) | 10f4e3a1 (rouge), 931554f8 (vert) |

Fin : I18nCatalogTest, SimpleMixWholeWordsTest, MutedPartEditTest, OldBlankProjectTest, ProjectsSafetyTest verts ;
`shards.py selftest` et `policy` OK ; liens symboliques : 0.

Relecture neuve (sous-agent, lecture seule) : pas de défaut bloquant.
- Le blanc récent renommé passe par `ProjectCatalog.isUntouched` : sa règle du nom vient du lot RESTES-C (c77724b8, eq/restes-c), pas d'ici (un fichier = un lot) ; commentaire corrigé.
- Anciens noms « Mon morceau », « Mon premier rythme » : un blanc ainsi nommé va désormais à la corbeille (sans perte).
- La garde de removeTake s'appuie sur la grille Live divergente, comme `pushDrumPattern`.

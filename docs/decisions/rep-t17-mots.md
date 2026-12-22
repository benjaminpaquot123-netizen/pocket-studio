# Décisions du lot REP-T17-MOTS (2026-12-22)

- **T17-89** : « Refaire » (jeter la prise, en refaire une) prend un mot à lui dans les sept langues où il se lisait « Rétablir » : ar « إعادة التسجيل », en « Retake », es « Regrabar », id « Rekam ulang », ja « 録り直す », nl « Overdoen », pt-BR « Regravar ». Raison : même mot, deux gestes opposés ; les sept autres langues les séparaient déjà. Retour arrière : remettre les sept valeurs de `record.json`.
- **T17-90** : « recommencer » (fin du morceau) devient « くり返す » en japonais et « herhalen » en néerlandais. Raison : la boucle repart, elle ne rétablit rien. Retour arrière : les deux valeurs de `song.json`.
- **T17-114** : « レイヤー（%2$d音中%1$d音） », le total d'abord. Raison : l'ordre naturel du japonais ; « 1/4 音 » se lisait « un quart de son ». Retour arrière : la valeur de `ja/nav.json`.
- **T17-120** : « hi-hat » partout dans `pt-BR/model.json`. Raison : c'est le mot dominant de l'appli. Quatre « chimbal » restent dans des fichiers hors liste. Retour arrière : les quatre valeurs.
- **T17-126** : laissé, en doute. Les trois mots italiens nomment trois endroits différents (pad, Live, morceau) ; aucune contradiction constatée.
- **T17-142** : après le remplacement des mots simples, une parenthèse qui répète le mot juste devant (« Bombo (bombo) », « El bombo (el bombo) ») disparaît, dans toutes les langues ; seulement si c'est un mot simple, jamais un nom écrit par la personne. Raison : une règle répare tous les textes, présents et futurs. Retour arrière : enlever `REPEATED` et `saysEveryday` dans `EverydayWords.kt`.
- **T17-147** : le dossier des vidéos suit ses voisins de phrase : « الأفلام » en arabe, « Film » en indonésien et en italien. Le hindi garde tous les dossiers en lettres latines, comme le téléphone les nomme. Retour arrière : les six valeurs de `learn.json` et `partage.json`.
- **T17-149** : « Industrial techno » et « Retro techno » en arabe. Raison : une seule écriture par nom, comme le guide arabe. Retour arrière : les deux valeurs de `ar/model.json`.
- **T17-138** : le titre du suivi dit « Les essais à faire sur ton téléphone. », sans jalon ni compte. Raison : un compte vieillit. Retour arrière : la ligne 3 de `recette.json`.
- **T17-152** : « 곡을 .zip으로 저장 » partout pour le .zip en coréen. Retour arrière : la valeur de `ko/tour10mots.json`.
- **Test de place de « Refaire »** : il exige un mot jamais coupé pour « Refaire » seulement. En japonais, le bouton voisin « ✓ リズムを整える » était déjà coupé sur deux lignes avant ce lot (vu au rouge) : signalé, non pris.

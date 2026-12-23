# Relecture neuve du lot C18T-08

Relecteur : sous-agent neuf, lecture seule

relu : 278b109c9a37c568b3d7e07344259fd994566e0e

## Vérifié
- Tout le diff `f81283cf4a..HEAD` (24 fichiers, tous permis par la fiche), la fiche et `docs/decisions/c18t-08.md`, contre chaque phrase d'acceptation : code et tests y répondent, aux réserves ci-dessous près.
- Constat 1 d'avant, réglé : sans ligne des sorties, plus de hauteur minimum de carte (`GuidePanel.kt:354`), le panneau de lecture reste à 96 dp ; test `pendantLaLectureLePanneauResteBas`.
- Constat 4 d'avant, réglé : une piste nommée juste « Batterie » est reconnue (`GuideStart.kt:121`) ; test ajouté.
- Constat 6 d'avant, réglé : test à la hauteur du téléphone (264 dp), carte et panneau bornés.
- Un autre son à essayer : jamais proposé deux fois, et présent pour toutes les cartes de son des guides.
- Mesure : pas de faux « Le morceau vient de changer » quand rien ne change.
- Commits rouge puis vert ; aucun nom de modèle dans les messages ; aucun secret ni audio dans le diff.
- 14 langues : mêmes deux clés partout, pas de contresens vu.

## Pas vérifié
- Aucun test ni Gradle lancé (consigne) : verts et captures non constatés par moi ; hauteurs calculées à la main.
- Le nom des clips de batterie d'un morceau séparé quand l'appli n'est pas en français (d'après le code, enregistrés en français).
- L'effet audible de la double touche sur « Écouter » (constat 4).

## Constats
1. gêne, `app/src/main/java/com/pocketstudio/app/guide/GuidePanel.kt:354` : téléphone couché, texte à 200 % : aucun minimum pour la carte. Quand les sorties prennent plusieurs lignes, l'utilisateur lit la carte dans une fente. Reste du constat 2 d'avant : ni traité, ni écrit dans les décisions, ni testé couché.
2. gêne, `GuidePanel.kt:351-354` : écran de 600 dp debout, texte à 200 % : la carte garde 100 dp, donc le panneau dépasse ses 200 dp et la page au-dessus perd autant. La décision dit que le panneau grandit, sans donner cette limite ; aucun test ne borne le panneau dans ce cas. Reste du constat 3 d'avant.
3. détail, `app/src/main/java/com/pocketstudio/app/guide/GuideNav.kt:183` : une mélodie jouée en octaves ou en tierces sur une piste au nom neutre est prise pour des accords ; l'utilisateur ne voit pas le bouton attendu. Limite non écrite. Reste du constat 5 d'avant.
4. détail, `app/src/main/java/com/pocketstudio/app/guide/GuideViewModel.kt:267` : « Écouter » part avant le garde contre la double touche : deux touches rapides demandent la lecture deux fois ; l'écoute pourrait repartir du début (lu dans le code, pas essayé).

Verdict : 0 bloquant, 0 grave

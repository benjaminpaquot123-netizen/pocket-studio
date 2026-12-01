# Correctif P4 (CI 46689808173 rouge, :project-model:test)

Code testé : eq/paquet-p4 4a929aba1.

## Cause
Le lot L6 (commit 349c272e, « shorter techno clap step ») a raccourci le texte Pro de l'étape `clap_do` du tuto techno :
« … puis un fantôme sur la dernière case : appui long, puis « Doux ». »
Deux règles plus anciennes tombaient :
- `Tour6Tuto4TechnoTest.theProSoftHitSaysWhereDouxIs` : le menu « Force » n'était plus nommé avant « Doux » (15 langues) ;
- `Tour6TutoLongPressMenuWordsTest.aLongPressOnTheCellIsTheOneGesture` : « appui long » n'était plus suivi de « sur » la case.

Les deux règles restent justes (L6 visait la longueur, pas ces mots) : le texte est corrigé, aucun test changé.

## Correction
Nouveau texte Pro (même longueur, à 3 caractères près) :
« À toi : sur le pad « Clap », pose les temps 2 et 4, puis un fantôme : appui long sur la dernière case, puis « Force », « Doux ». »
Traduit dans les 13 autres langues avec les mots du menu de chaque catalogue (« Force »/« Doux » traduits comme dans l'appli).

## Fichiers
`project-model/src/main/resources/tutos/techno.json` et `i18n/{ar,de,en,es,hi,id,it,ja,ko,nl,pl,pt-BR,tr,zh-CN}/tuto_techno.json`.

## Tests
- Rejeu avant : les deux tests rouges (messages ci-dessus, l.46 et l.32).
- Après : `./gradlew :project-model:test` entier vert.

## Relecture neuve
Sous-agent neuf : OK, aucun défaut (sens, mots du menu identiques aux clés « Force »/« Doux » de chaque langue, guillemets du fichier, JSON valide, clé unique).

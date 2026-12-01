# Tour 10, lot T10-MOTS (lexique et textes) : rapport du correcteur

Branche `eq/tour-10-mots`. Test ciblé : `app/src/test/java/com/pocketstudio/app/remix/Tour10MotsTest.kt` (rouge 7126933e, puis vert).

## Fait (tenté jusqu'au constat d'un testeur)
- **G-7** : la ligne de tempo de Remix dit « La chanson (120 BPM) se cale sur le tempo de ton morceau (174 BPM), sans changer de hauteur. ». Elle donne les deux nombres justes, sans décimale inutile, et elle est traduite dans les 14 langues (`tour10mots.json`).
- **mo4** : plus de « projet » pour le morceau dans les 8 fichiers de la liste (Remix, Mes exports, sauvegarde .zip, Mes projets, Réglages, guide, Live). Seul « Mes projets » reste.
- **mo5** : « Partager » partout dans ces fichiers, ni « Renvoyer » ni « export ».
- **mo8** : la colonne chanson du Live passe par `tr("Chanson")`, traduite partout.
- **mo9** : « Solo » est en devanagari en hindi. Les noms de pads sont présents dans toutes les langues.
- **mo29** : une piste séparée a la couleur de sa famille (`SoundLooks`) dans Remix comme dans Stems.
- **MISC-06** : la bannière repliée du guide tient sur une ligne.
- **T10 (Remix)** : sur tablette couchée, les deux colonnes de Remix sont centrées en hauteur.
- Ménage i18n : 13 traductions orphelines, remplacées par les nouveaux textes, sont retirées des 14 langues.

## Tenté, non abouti
- **mo9, noms des pads en hindi** : le passage en devanagari casse 6 tests de tuto. Les tutos `tuto_*.json` écrivent « Kick », « Clap », « Rim »… tels quels, et ces fichiers sont interdits (lot L6). Retour en arrière : à faire avec les tutos hindi, dans le lot L6 ou après lui.

## Hors liste (à donner à un autre lot)
- **mo30** : la boîte Remix « La chanson dépasse la fin… » est dans `A/ui/AppRoot.kt` (fichier interdit).
- « l'export » dans le guide : `project-model/.../GuideParcours.kt:230`.
- Il reste « projet » ou « renvoyer » ailleurs :
  - `ModeChoice.kt:285` ;
  - `RenameProjectBar.kt:62` ;
  - `AppSpaces.kt:252,277` ;
  - `NewProjectPage.kt:122,150,328` ;
  - `ShareSheet.kt:586,591` ;
  - `LaunchChoice.kt:316` ;
  - `RemixFromHome.kt:145` ;
  - `PlayedTakeSheet.kt:83` ;
  - `RhythmViewModel.kt:6145`.
- « Solo on Batterie » vient de `PlayStrip.kt` (T10-AIDE).

## Anciens tests ajustés au nouveau texte (hors liste, nécessaire)
Ces tests figeaient l'ancien libellé :
- `Tour6ExportsZipMenuWordTest`, `ZipSavedLinesTest` ;
- `RemixUnderstoodTest`, `Zone3JourneysTest` ;
- `HumanRemixJourneyTest`, `CountWordsTest`.

Côté modèle : `I18n.AREAS` ajoute la zone `tour10mots`.

## Self-test et relecture neuve
- `scripts/bench/selftest.sh` : vert, avec 379 verts, 0 rouge et 163 sautés.
- Relecture par un sous-agent neuf : aucun risque de plantage.
  - Les placeholders sont identiques dans les 14 langues, et chaque clé neuve est présente partout.
  - `stemColor` est sûr, et le défilement de Remix est préservé.
- Reste à faire (hors liste) : `ShareSheet.kt:586,591` dit encore « Partager le projet (.zip) », alors que Mes projets dit « Partager le morceau (.zip) ». Le même geste a donc deux noms (lot L4).
- Mineur, laissé tel quel :
  - en paysage, une carte ouverte dans Remix recentre la colonne (petit saut) ;
  - un tempo de 119,96 s'affiche « 120,0 » ;
  - à 200 % en allemand, la bannière repliée du guide coupe les longues étapes. Le texte entier reste visible une fois ouverte.

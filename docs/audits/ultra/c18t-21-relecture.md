relu : 4ce34d793681510e83285a115352cc4668d8b037

# Relecture neuve du lot C18T-21

## Ce qui a été relu
Trois passes en lecture seule, sans lancer de test ni de compilation :
1. `dcc557e5..a1dabd2b` : tout le code de production du lot, ses tests, les anciens tests changés, les catalogues.
2. `a1dabd2b..abe0f91b` : la phrase du refus d'un second partage, et une attente ajoutée dans un test.
3. `abe0f91b..ac73e078` : le rapport et les décisions, comparés au code et à l'historique. Aucun code n'a changé dans cette passe.

« Tenu » veut dire : tenu à la lecture du code, et le test nommé échouerait sans la correction, à la lecture aussi. Ce n'est pas une mesure ; l'état du lot reste « tenté ».

La première passe avait manqué un défaut : la phrase « Un export est déjà en cours » dans `RhythmViewModel.kt` devait rendre `Tour11NoTechWordTest` rouge. Le lot l'a réparé dans `269d97ef`, relu en deuxième passe.

## Par défaut
`RVM` = `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt`. Les autres fichiers sont nommés seuls.

- C18-moteur-29 : tenu. `PadBounce.kt:67` et `96` et suivantes (chaque son ramené à la cadence du rendu).
- C18-live-01 : tenu. `PadBounce.kt:96` et suivantes. Si le calage est impossible, la prise garde la boucle à son propre tempo ; le code dit que le moteur fait pareil en direct.
- C18-remix-145 : tenu pour la chanson. `RVM:12770` (attente), `RVM:6885` et suivantes (calage, ou arrêt avec un message), `RVM:12961` (vidéo). Réserve : constat 1.
- C18-remix-209 : tenu. `StemExports.kt:85-123`.
- C18-fichiers-01 : tenu. `RVM:8816` et `8832`, `ProjectCatalog.kt:87`. Réserve écrite par le lot : une version renommée ne prévient plus.
- C18-fichiers-34 : tenu. `RVM:12563`, `12951`, `13014-13022`, `PerfShare.kt:184-200`.
- C18-fichiers-36 : tenu, avec la réserve écrite : « gardé » s'affiche d'abord, puis l'échec le remplace. `RVM:10782`.
- C18-remix-146 : tenu. `RVM:6885` et `7065`. Réserve écrite : chanson illisible et ses quatre pistes coupées.
- C18-remix-154 : tenu pour la 808 sur son pad habituel. `RVM:7607` et `7617`. Le test accepte la basse gardée ou un message ; il n'impose pas les deux.
- C18-live-73 : tenu. `RVM:945`. Le test joue les pages A et B, pas C ni D.
- C18-live-133 : tenu. `LivePads.kt:50`, `RVM:1149`, `7953`, `9251`. Réserve écrite : un son de pack posé sur un pad occupé.
- C18-remix-155 : tenu. `RVM:7644`.
- V1-196 : tenu. `RVM:3288`. Les deux bandeaux de `StemBoardRouter.kt` sont hors du lot.
- V1-166 : tenu. `MySounds.kt:88-115`.
- AIL-01 : tenu. `RVM:13434`. Réserve écrite : piste supprimée pendant la lecture du fichier.
- AIL-03 : tenu. `RVM:4521`.
- Liste abîmée (C18T-93) : tenu. `MySounds.kt:219`.

## Les papiers
- Les 17 défauts y sont, et les choix décrits correspondent au code lu.
- Tous les shas cités existent et leur étiquette, rouge ou vert, est juste. `abe0f91b`, qui ne change qu'un test, manque dans la liste du haut mais est nommé dans « Tests joués ».
- La liste des fichiers correspond aux fichiers changés, hors les deux papiers eux-mêmes.
- Les deux renvois à `docs/DECISIONS.md` ont été ouverts : la ligne 515 parle bien de l'attente de 15 secondes du gel et des pads live, la ligne 987 du kit fait avec la batterie et de la basse en notes.
- Les restes mineurs sont décrits à leur juste gravité ; le constat 1 y est repris.
- Aucun lien, nom privé, secret ni nom de pack dans ces deux papiers. Aucun fichier audio dans le lot.

## Constats restants
1. **Mineur** : `RVM:6908-6931`. Si la mémoire manque pour caler une boucle, un pad ou un passage du Remix, le fichier partagé sort sans ce calage et sans un mot, alors que pour la chanson l'export s'arrête et le dit. Vu à la lecture, non reproduit.
2. **Mineur (mots)** : `PerfShare.kt:193` et `195`, `VideoExport.kt:122` disent « Un export est déjà en cours » quand le partage du morceau dit « Un partage est déjà en cours ». Les deux phrases sont justes et traduites dans les 14 langues. Le rapport le signale.

Les autres restes mineurs du rapport restent ouverts ; je n'en juge aucun plus grave que ce qui est écrit.

## Réserves : ce qui n'a pas été vérifié
- Les nombres de tests, leurs résultats et les mesures avant et après : invérifiables en lecture seule, ils viennent du lot.
- Les deux rouges dits hérités (`I18nCatalogTest.noTranslationIsLeftUnused` et `Tour8KeyboardBigFontTest#phone360At200`) : ces tests existent, mais je n'ai pas vérifié qu'ils étaient déjà rouges avant le lot.
- La qualité des traductions : seules la présence des clés et leur égalité entre les 14 langues ont été contrôlées.
- La qualité du calage dans la prise avec la vraie bibliothèque native : sur ordinateur, le test peut passer par un calage de remplacement.
- Rien n'a été écouté ni essayé sur un téléphone.

Mise à jour du 2026-12-24 (PRÉPA-50) : `relu` passe de ac73e0786b à 4ce34d7936. Ce n'est pas une nouvelle lecture du code : `git diff` entre les deux ne montre aucun changement hors `docs/` (seulement : `c18t-21-rapport.md`).

Verdict : 0 bloquant, 0 grave

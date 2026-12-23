# Relecture neuve du lot REP-V1-GRAVES

relu : eaed022c5fd88f64746359eef5b476e8c2c4e344

Relecteur neuf (sous-agent, lecture seule, aucun test lancé par lui), sur tout le lot depuis `0b6cea0e`, priorité à V1-004. Ses trouvailles sont recopiées par l'équipe, sans changer leur gravité ni le verdict. La relecture de `15d209e1` gardait un grave (V1-004) : corrigé en `db28304` et `eaed022c`, relu ici.

## Vérifié (par lecture)

- V1-001, V1-002, V1-003 et V1-004 : les quatre phrases d'acceptation sont tenues. Une brique de fin vraiment vide, sans nom ni passage, est toujours rangée.
- `moveScene` et `removeEmptyScene` du ViewModel, une seule brique, brique ouverte, limite `Scene.MAX`, chanson retirée, version restaurée, export MIDI : aucun défaut trouvé.

## Trouvailles

1. Mineur, antérieur au lot : `Scenes.kt:438` (`firstEmptyScene`) et `PartIntents.kt:122` (`freeSceneSlot`) ne tiennent pas compte des passages Remix. « Dupliquer » A peut se poser dans une brique qui n'a qu'un passage : sa case joue ce passage au lieu de celui de A ou de la chanson. Rien n'est perdu, ↶ revient en arrière.
2. Mineur, de ce lot : `aBrickWithOnlyAPassageKeepsItWhenMoved` refait à la main le déplacement des cases ; aucun test lu ne déplace une brique « passage seul » par le vrai ViewModel.

Mineurs de la relecture précédente, non repris par celle-ci et toujours ouverts :

3. Une brique vide nommée exactement comme le passage prend le nom de la chanson ; nom de brique périmé après un second passage ou une chanson renommée ; « Chanson » enregistré dans la langue du moment.
4. Commentaires périmés dans `LiveScreen.kt` (431, 1279, 1282), fichier interdit.
5. `VideoSheet.kt:113-118`, retour par geste (Android 14 et plus) : le panneau pourrait rester légèrement rétréci. À voir sur téléphone.
6. Variante de l'ancien grave : « Toute la chanson ici » sur une brique sans nom, puis ses notes vidées, la ligne redit « vide ». La brique n'a alors plus rien ; la fiche demande qu'elle soit rangée. Le relecteur neuf n'en parle pas.

## Pas pu vérifier

Les résultats de tests annoncés, le code interne de Material 3, le chemin audio et vidéo de l'export jusqu'au bout, le téléphone.

Verdict : 0 bloquant, 0 grave

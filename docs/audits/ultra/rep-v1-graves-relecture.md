# Relecture neuve du lot REP-V1-GRAVES

relu : 2a62c4572adf1150922a98fe21a728318cff6fd9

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

## Mise à jour du 2026-12-23 : ce qui a bougé depuis `eaed022c`

Autre relecteur neuf, par lecture ; aucun test lancé. Deux commits (`e2264b4d`, `2a62c457`), qui ne changent que le rapport et cette relecture : aucun fichier de code ni de test n'a bougé. Les constats ci-dessus restent valables tels quels.

Vérifié dans le rapport, contre le code et les tests de la branche :

- V1-004 : `scenesInUse` compte bien les passages Remix et `syncScenes` rend sa brique à un passage qui n'en a plus. Le « Reste » (brique sans nom, « Toute la chanson ici », puis notes vidées : rangée) est exact ; c'est le point 6 ci-dessus.
- Test remplacé : l'ancien n'existe plus, les deux tests qui le remplacent disent ce que le rapport annonce ; l'accord du chef est noté dans `EN-COURS.md` (23:15Z).
- Les 14 lignes « chemin: » et tous les tests du tableau existent, avec @Test et sans @Ignore. `rapport-zone.py` accepte le rapport, avec et sans `--corrections`.
- « fichiers: » : les 11 fichiers hors `docs/` des commits propres au lot y sont, `Scenes.kt` compris, et rien de trop. Les fichiers de REP-MORCEAU, venus par la fusion du relais, n'y sont pas, à raison.
- Nombres recoupés : 1655 puis 1662 tests du modèle (7 @Test ajoutés entre les deux) ; 8 tests dans `RepV1WholeSongCellTest` ; 14 classes dans la garde ; un seul fichier de test changé entre `db28304` et `eaed022c`.

Aucun constat neuf. Pas vérifié : les résultats de tests annoncés, repris de l'équipe.

Verdict : 0 bloquant, 0 grave

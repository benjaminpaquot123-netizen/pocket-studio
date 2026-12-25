# Relecture neuve : lot C18T-43

relu : 3c9347c7826cfb739dbf110df92ac8b130ea7900

## Relecture à la porte du paquet 50

- Tête lue : 3f37c93171, contre 61c819afe5. Lecture seule, aucun test joué.
- **Le lot 74 n'est pas dans cette branche**, contrairement à la consigne : 30 commits manquent, dont tous ceux de son code. Sa réunion avec le 43 n'est donc pas jugée ; un essai de fusion à blanc ne donne aucun conflit de texte, rien de plus.
- Fusion d'absorption et fusion du 78 refaites à blanc : aucun conflit, résultats identiques. Depuis l'ancienne relecture : son compte rendu et ces deux fusions.
- Lots portés : 68, 69, 70, 80, 31, 60, 62, 75 entiers ; code du 66, du 78 et du 26 présent, sans leurs dernières fusions (ni la relecture du 26). `ci.yml` est identique à la tête du paquet.
- `PadLiveScreen.kt` : `padWithRoom` et `SOUNDS_LAND_MS` une seule fois ; écarts avec la tête : ces deux déclarations inversées et le travail du 26. Trois lignes diffèrent de la branche du 26, non examinées.
- Textes : catalogues valides, 91 zones une fois chacune, aucune phrase perdue ni vide ; les textes ajoutés trouvés dans le code sont dans toutes les langues.
- Code propre au lot relu (Guide, Voix, « Plus », pads MIDI, noms de pistes) : aucun bloquant ni grave trouvé.
- Lot 78 porté : différence de `RhythmViewModel.kt` et `Scenes.kt` lue une fois ; rien de perdu ni de doublé vu. Le C++ apporté par le lot 37 n'a pas été relu en détail.
- Gêne : la bulle du Guide reste affichée pendant une prise.
- Gêne : depuis Clavier, un son qui n'a pas pu se poser par la fiche de pad du Guide échoue sans message.
- Gêne : batterie coupée, le pad écouté seul n'est pas nommé (AppSpaces.kt:816).
- « fichiers: » correspond aux fichiers propres au lot. Aucun secret, audio, nom interdit ni lien symbolique trouvé.

## Relecture d'avant l'absorption
relu alors sur 98d96b5e01d7c1aaaa9fdc70ea3ca9fbe9555d3a

## Relecture à la porte du paquet 50

Tête relue : 98d96b5e01d7c1aaaa9fdc70ea3ca9fbe9555d3a. Lecture seule : aucun test, aucune compilation.

- Fusions : les cinq (tête du paquet, puis lots 60, 62, 68 et 69) ont été refaites et comparées. Quatre sont exactement la fusion propre des deux côtés. Celle de la tête du paquet a un seul conflit, `PadLiveScreen.kt` : deux déclarations interverties. `padWithRoom` et `SOUNDS_LAND_MS` y sont une seule fois chacune, avec le texte du paquet.
- Textes : tous les catalogues sont des JSON lisibles, 91 zones c18t une fois chacune, aucun marqueur de conflit. Les 11 phrases du lot sont remplies dans les 14 langues ; les 21 phrases des lignes ajoutées par le lot existent partout.
- Code : dans les cinq fichiers de l'appli, l'écart avec le paquet contient les mêmes lignes qu'avant les fusions ; aucun travail d'un autre lot n'y est défait. Les fonctions appelées par la fiche de pad du Guide existent toujours, avec les mêmes paramètres. Rien dans le callback audio.
- Rapport : inchangé depuis la dernière relecture ; « fichiers: » correspond aux fichiers du lot (textes notés à part). Ses résultats de tests datent d'avant les fusions : ils ne prouvent rien sur cette tête.
- Les trois constats mineurs de la première relecture restent vrais dans le code : la bulle du Guide reste pendant une prise ; depuis le Clavier, l'échec de la pose d'un son par la fiche du Guide n'est pas dit ; un tambour écouté seul n'est pas nommé si la batterie est coupée (`AppSpaces.kt:816`).
- Dépôt public : aucun secret, audio, lien symbolique, nom de chanson, de pack ou de vendeur trouvé dans les fichiers du lot.

## Relecture d'avant l'absorption
relu alors sur 6ef1d8255bef72de303921cc1668e118226bd913

## Constats

- MINEUR, app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt:4826 (avec 2832, 2914 et 313-316) : la bulle du Guide reste pendant toute une prise. Scénario : le Guide montre le bouton d'enregistrement, je le touche sans faire « Compris ». Démarrer une prise ne change aucune des trois valeurs surveillées (page, Guide ouvert, pads live) : la bulle reste, garde sa place au-dessus des barres et dit « Le Guide t'attend dans sa barre, en bas », alors que cette barre est cachée pendant la prise. Avant le lot, elle partait seule après 8 s. « Compris » ou Retour la ferment. Le rapport ne le signale pas.
- MINEUR, app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt:376-382 : l'échec de la pose d'un son n'est pas dit hors de Rythme. Scénario : depuis le Clavier, le Guide ouvre la feuille d'un pad, je choisis un son et sa préparation échoue (mémoire, fichier illisible). L'échec va dans `sampleTask`, que RhythmScreen.kt:1777 affiche, mais ni la feuille ni la page Clavier. Avant le lot, le Guide menait à Rythme, où le message se voyait. Une pose réussie, elle, est bien annoncée. Le rapport ne le signale pas.
- MINEUR, app/src/main/java/com/pocketstudio/app/ui/AppSpaces.kt:816 : V1-164 n'est pas tenue si la batterie est coupée. Scénario : la piste Batterie est coupée et j'écoute un seul tambour. La ligne teste « coupée » en premier : elle affiche « coupée » et ne dit pas quel tambour est écouté seul. Le test theListSaysWhichDrumIsHeardAlone ne couvre pas ce cas.

## Pas vérifié

- Rien n'a été lancé (ni test, ni Gradle, ni appli) : tout vient de la lecture du code. Je n'ai donc pas vu les tests rouges avant puis verts après.
- Téléphone couché, grande police et TalkBack : lus dans le code seulement, pas vus à l'écran.
- Le vrai clavier du téléphone, un vrai clavier MIDI et le vrai refus du micro par Android.
- Le son réellement entendu quand on écoute seul un tambour d'une batterie coupée : seul le texte de la ligne a été vérifié.
- Les traductions : les 11 clés sont présentes dans les 14 langues, rien de faux ne saute aux yeux, mais aucun locuteur natif ne les a relues.
- Les limites déjà écrites dans le rapport (onglet touché dans les 600 ms, message par-dessus la bulle, 303 sans pas, V1-235 dans TrackBar.kt, limites des tests) ne sont pas recomptées comme constats.

Verdict d'alors : 0 bloquant, 0 grave

Verdict d'alors : 0 bloquant, 0 grave

## Relecture neuve pour le paquet 52 (2026-12-25)
La relecture précédente porte sur `3f37c931711f0287c2aad153101e6dedd0bc8eeb`. Un autre relecteur neuf a lu ce qui a changé depuis, par git seul, sans test.
- La fusion d'`eq/c18t-22` (`c9d12513c0`) est propre ; hors `docs/`, la tête est identique à `c9d12513c0`, qui portait déjà le code du 43.
- `AppSpaces.kt`, `NameField.kt` et les huit tests `C18t43*` sont inchangés. D'autres lots ont remplacé quelques lignes du 43 : `releaseHeld` (`MidiViewModel.kt`), `toVoice` (`AppRoot.kt:4989`) et l'attente de 600 ms de la bulle du Guide (`AppRoot.kt:315`), qui se ferme maintenant au premier changement de page. À la lecture le Guide ne la ferme pas lui-même ; `C18t43GuideTest` le contrôle.
- Détail : le commentaire `AppRoot.kt:312-313` parle encore de cette attente.
- Gêne déjà connue, inchangée : batterie coupée avec un pad seul (`AppSpaces.kt:816`).
- Pas vérifié par ce relecteur : le détail de `PadLiveScreen.kt`, la fin du diff d'`AppRoot.kt`, la bulle pendant une prise.
- Tests joués par la discussion du paquet 52 sur cette tête : `C18t43*`, `C18t22*` et `PadLive*`, 559 joués, 0 rouge, 278 sautés (sièges, hors d'un tour).

Verdict : 0 bloquant, 0 grave

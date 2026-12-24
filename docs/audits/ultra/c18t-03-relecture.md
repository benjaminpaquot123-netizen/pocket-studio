# Relecture neuve : lot C18T-03

relu : 67c62952d8c65074c4e19cb8d4f1ab17e039c47c

## Relecture à la porte du paquet 50

Lecture seule, tête 67c62952d8 contre 78bd264476. Aucun test joué.

- Fusion : refaite à blanc ; seuls des marqueurs de conflit et un bloc de zones en double ont été retirés, rien d'ajouté à la main. Aucune phrase perdue, clés neuves présentes dans les 14 langues.
- Code : aucune fonction disparue ni en double. L'extrait passé d'une à dix minutes se lit hors du thread audio ; le tableau des pistes dit « Pas assez de mémoire » si elle manque.
- Depuis la relecture précédente : la relecture, puis la ligne « mesure avant ». Elle colle au code (plafond de 60 s avant, 600 s après, tailles justes) et dit être faite après coup, sur Linux, sans téléphone.
- La liste « fichiers » couvre tout le lot, mais nomme encore I18n.kt et des catalogues qui ne diffèrent plus de la branche (détail).
- Dépôt public : ni secret, ni audio, ni nom de chanson, de pack ou de vendeur, ni lien symbolique.
- Gêne : si la mémoire manque en lisant la copie au tempo, `RhythmViewModel.kt:7602` relit la chanson non étirée sans le dire : le bout serait hors tempo. Repli ancien, mais les extraits longs le rendent plus probable. Lu dans le code, non reproduit.
- Détail, dit par le lot : une ancienne case coupée en 3/4 compte quatre temps pour l'anneau et la durée d'enregistrement d'un pad (`Live.kt:255`).

## Relecture d'avant l'absorption
relu alors sur 037c57c92c20f53a50d35133d589c674849368c9

Lecture seule, par des lecteurs neufs ; aucun test rejoué par eux. Une première lecture, à `a9fe88c1`, a trouvé 1 grave (un bout écouté sonnait encore, page Remix quittée), tenté depuis (`8c43d17e` puis `3da48ea3`). Un second lecteur a lu tout l'écart à `c0b3b619`, puis les écarts jusqu'à `037c57c9` (rapport, décisions, un nom neutre dans un test).

Rien trouvé sur : l'enchaînement des écoutes, le thread audio (rien d'ajouté dans le callback), les anciens projets, la liste des fichiers, les 14 langues, les secrets. Le blocage de C18-remix-35 est vrai : `StemSelection` ne porte aucun identifiant de bout.

## Constats restants (mineurs, non pris)
1. C18-remix-11, `holds()` dans `StemBoardRouter.kt` : si le fichier posé est inconnu (bout d'avant ce lot, ou posé par la bibliothèque), un autre son du même nom est remplacé sans demander. Reste d'avant le lot, retour possible.
2. C18-remix-11, sens inverse : un bout reposé par la bibliothèque, ou une mise à jour annulée, et le pad n'est plus reconnu : l'appli demande. Neuf, rien n'est perdu.
3. C18-remix-204 : environ 23 Mo par minute ; si la mémoire manque, la chanson non étirée pourrait être relue (`RhythmViewModel.kt`, interdit). Lu dans le code, non reproduit.
4. C18-remix-204 : le test passe par un moteur simulé ; ni l'extrait réel par JNI, ni un passage long et étiré.
5. C18-remix-208 : sans morceau, les pistes muettes comptent encore tant qu'une piste s'entend (`RhythmViewModel.kt:6929`, interdit). Ancien.
6. C18-live-110 : pour une ancienne case coupée en 3/4, `slotLoopSteps` (`Live.kt:255`) compte quatre temps pour l'anneau et l'enregistrement. Ancien.

## Limites
- Sur la parole de l'équipe : les 8 captures rouges identiques à celles de la base, les 3 sièges et les 23 tests du lot.
- Non contrôlés : `host-tests.sh`, `live-bench.sh`, `selftest.sh`, `garde-transverse.sh`. Traductions non jugées par un natif ; rien vu ni entendu sur un téléphone.

Verdict d'alors : 0 bloquant, 0 grave

Verdict : 0 bloquant, 0 grave

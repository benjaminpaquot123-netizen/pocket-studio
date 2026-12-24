# Relecture neuve : lot C18T-50

relu : 9a8dbf90ef32f41491992edb889c2df325f9fa9e

## Relecture à la porte du paquet 50
Tête 9a8dbf90ef, comparée à l'intégration 61c819afe5, entièrement contenue. Lecture seule : aucun test joué par cette relecture.
- Fusion d'absorption refaite à blanc : identique. Aucun marqueur, 91 zones de textes une fois chacune, 14 catalogues valides, rien de perdu ni en double.
- Lots portés 26, 34, 37, 51, 55, 66, 80 : tous leurs commits de code et de textes sont là, aucune déclaration doublée. Le 27 n'a plus de branche ici : seulement retrouvé dans l'historique, pas comparé. Le Kotlin des lots portés n'est pas relu ligne à ligne.
- Code propre au lot (aide, Défi, pages du Pad Live, prise jouée) relu en entier : cohérent, aucune fonction perdue vue.
- Moteur (lot 37) relu : ni allocation, ni verrou, ni journal, ni appel Kotlin vu dans le fil audio.
- Gêne : en « Gros pads », téléphone droit, deux rangées prennent de la hauteur aux pads (déjà noté avant).
- Détail : la dernière prise annoncée garde un projet entier en mémoire.
- Détail : une variable en cache une autre du même nom (simple avertissement).
- Détail : la liste des fichiers du rapport oublie des fichiers des lots portés (ProjectOpening.kt, SampleInstrument.cpp, tests des lots 66 et 80).
- Aucun secret, son ni lien symbolique repéré.

## Relecture d'avant l'absorption
relu alors sur e28b7b3bb299c30c99ae343b621326b92e2033c8

## Relecture à la porte du paquet 50

- Fusion (e28b7b3bb2, avec a521e8e0d1) : refaite à blanc, un seul conflit, `PadLiveScreen.kt` : l'ordre de deux déclarations (`padWithRoom`, `SOUNDS_LAND_MS`), même contenu des deux côtés. La version gardée est celle du lot, rien du paquet n'y manque. Tous les autres fichiers sont identiques à la fusion automatique.
- Textes : JSON valides, aucune phrase perdue ni vidée, 91 zones distinctes dans `I18n.kt`, aucun marqueur de conflit. `c18t_50.json` : une phrase, remplie dans les 14 langues, identique à celle de `ScreenHelp.kt`.
- Code du lot (Pad Live, défis, « Gros pads », prise jouée) : la fusion ne le change pas, et aucune fonction disparue n'est encore appelée.
- « Écouter » d'un défi pendant une prise : la prise est finie et ses mesures entières gardées avant l'exemple ; le tampon n'est libéré qu'une fois.
- Callback audio : les commits propres au lot ne touchent pas le moteur ; le changement du moteur visible contre le paquet vient du lot 37.
- Gêne, déjà dite au rapport : dans « Gros pads », téléphone debout, les deux rangées prennent environ 68 dp aux pads.
- Détail : la différence avec le paquet contient aussi le code des lots posés dessous (26, 27, 34, 37, 48, 51, 55, 66, 68, 75, 80), non relu ligne à ligne ici.
- Depuis l'ancienne relecture : textes seulement, d'après les titres des commits (différence non rejouée). Les lignes « fichiers: » correspondent aux fichiers du lot.
- Aucun secret (recherche par motifs), fichier audio ni lien symbolique. Noms de chansons, de packs ou de vendeurs : rien vu dans le code lu, sans recherche dédiée.
- Lecture seule : aucun test joué.

## Relecture d'avant l'absorption
relu alors sur 594e14535a2ef4078c10ff5bbd85632b5bc9d824

## Méthode

Lecture seule, par un relecteur qui n'a pas écrit le lot. Rien n'a été rejoué : ni test, ni compilation, ni script. Aucun écran n'a été vu, aucun son entendu. « Réglé » et « tenu » veulent dire : le code et les tests lus y répondent.

Lu : la fiche, `docs/decisions/c18t-50.md`, tout le diff du lot depuis 08b94393, les tests neufs, les traductions, et par tranches les appelants et le moteur (`ClipLauncher.cpp`, `Engine.cpp`). Au quatrième passage : le rapport du lot et les journaux laissés par l'équipe.

- « Sûr » : établi par la lecture du code.
- « Sûr au calcul » : largeurs calculées hors Android avec la police du dépôt, à 1 dp près environ.
- « Supposé » : scénario plausible, non établi.

Sauf mention contraire, les fichiers de code sont dans `app/src/main/java/com/pocketstudio/app/padlive/`. Les lignes sont celles de la version relue au moment de la trouvaille.

## Défauts

Trouvés au premier passage (1 à 7), sur e9a502be, puis au second (8 à 11), sur cd8705bc.

1. **Grave**, sûr, régression du lot : deux doigts sur un pad « Coup » pendant la lecture peuvent donner un silence. `PadLiveScreen.kt:999`, `PartyMode.kt:324`, avec `ClipLauncher.cpp:124-155`. Depuis : **corrigé** par cd8705bc (rouge e9349d44).
   - Scénario : ▶ tourne. Le premier doigt tape un pad Coup, qui attend son temps. Le second se pose avant ce temps, le premier encore appuyé : le coup en attente est annulé. Avant le lot, ce second doigt était ignoré et le coup sortait.
2. **Moyen**, calcul sûr, cadre supposé (la prise reste finie quand on sort de l'écran) : la durée du morceau entier est dite au lieu de celle de la perf. `PadLivePages.kt:503`.
   - Scénario : une seconde perf est gardée, on quitte Pad Live, on y revient : « Annuler » annonce la durée totale.
   - Suite : **réglé** par cd8705bc.
3. **Mineur**, sûr : « Perf gardée » recouvre de nouveau les effets. `PadLiveScreen.kt:338` et `MoreRow`, vers la ligne 1429.
   - Scénario : petit écran debout, une perf vient d'être gardée, on ouvre « Gros pads » puis on revient : les effets sont cachés 12 s de plus. Une fois la bande partie, « Plus » propose « Partager », mais pas « Écouter ».
   - Suite : le recouvrement est **réglé** par cd8705bc ; « Écouter » absent de « Plus » : reste, déclaré au rapport.
4. **Mineur**, supposé : boutons sous le pli. `PadLiveScreen.kt:440-475`.
   - Scénario : téléphone couché, écran bas, « Plus » ouvert sans défi : la rangée « Annuler / Briques / Gros pads / Partager » peut rester plus bas que l'écran. On l'atteint en faisant défiler.
   - Suite : reste, déclaré au rapport.
5. **Mineur**, sûr : une prise armée est désarmée sans un mot. `PlayedTake.kt:225`.
   - Scénario : « Enregistrer ce que je joue » attend le premier coup, on touche « Écouter » dans le défi : la prise n'est plus armée et rien ne le dit.
   - Suite : reste, déclaré au rapport.
6. **Mineur**, sûr : la durée de la perf peut être fausse d'une seconde. `PadLivePages.kt:503`.
   - Scénario : une perf est ajoutée après une autre ; sa durée est la différence de deux durées déjà arrondies.
   - Suite : reste, déclaré au rapport.
7. **Mineur**, sûr, sans effet pour l'utilisateur : un commentaire détaché de sa fonction dans `PartyMode.kt`, et l'ancienne phrase d'aide restée, inutilisée, ligne 24 de `restes.json` dans les 14 langues.
   - Suite : le commentaire est **réglé** par cd8705bc ; la phrase est à retirer par le chef : reste, déclaré au rapport.
8. **Moyen**, sûr au calcul : dans « Gros pads », la seconde ligne des boutons d'effet est coupée par « … ». `PartyMode.kt:217-255`.
   - Scénario : appli en allemand, anglais ou néerlandais, téléphone debout de 360 à 448 dp de large. REC, venu sur la rangée des effets, leur prend de 13 à 21 dp chacun : à 412 dp il reste 68 dp, le texte allemand en demande 75,8 en écriture la plus petite. L'indonésien est touché jusqu'à 393 dp, le polonais et l'espagnol à 360. Avant le lot, rien n'était coupé à partir de 412 dp.
   - Suite : **réglé** en texte normal par da67aaad (rouge 245606ab). En grand texte (130 %), l'allemand, l'anglais et le néerlandais restent coupés à 360 dp, comme avant le lot, et de 500 à 525 dp environ : reste, déclaré au rapport.
9. **Mineur**, supposé : une note longue peut être rognée sans « … ». `PadLiveScreen.kt:419-428` et `685-693`, `PlayedTakeSheet.kt:140`.
   - Scénario : grand texte, ou allemand ; une phrase de trois lignes ou plus s'affiche sur la rangée couverte, dont la hauteur est bornée.
   - Suite : reste, déclaré au rapport.
10. **Mineur**, supposé : pads très bas. `PadLiveScreen.kt` et `PartyMode.kt`.
    - Scénario : téléphone couché de 640 × 360 dp, texte à 200 % : les barres passent sur deux rangées et laissent peu de hauteur aux pads.
    - Suite : reste, déclaré au rapport depuis b63d9226.
11. **Mineur**, supposé, rare : le défaut 1 peut revenir quand la lecture démarre sous le doigt. `PadLiveScreen.kt:957`, `PartyMode.kt:303`.
    - Scénario : un doigt tient déjà un pad Coup, la lecture démarre, un second doigt se pose : le coup en attente pourrait être annulé.
    - Suite : reste, déclaré au rapport.

## Constats

État du code final, da67aaad. Aucun de ces points n'a été constaté sur un téléphone : ils restent « tentés » jusqu'au passage d'un testeur neuf.

- V1-094 : tenu. Couché, la rangée rouge reste en vue quand « Plus » est ouvert. Restes : les défauts 4 et 10, et des pads bas (31 dp) à 360 × 640 avec « Plus » ouvert.
- V1-075 : tenu. La note se pose sur la rangée des effets ou des pages, les pads ne bougent plus. Restes : « Écouter » (défaut 3) et le défaut 9.
- V1-062 : tenu. REC est dans « Gros pads », les effets se lisent en entier en texte normal. Restes : le grand texte (défaut 8) et le défaut 10.
- V1-056 : tenu. L'aide dit où garder un effet allumé : « Plus », puis « Effets ».
- C18-live-126 : tenu, lecture arrêtée et aucun autre pad allumé, comme le dit la phrase d'acceptation. En lecture, un seul doigt compte, comme avant le lot. Reste : le défaut 11.
- C18-live-53 : tenu. La prise est finie et gardée avant que l'exemple du défi se fasse entendre. Reste : le défaut 5.
- V1-124 : tenu. Le nom du pad rétrécit jusqu'à 9 sp, avec sa marge.
- V1-190 : déjà fait avant le lot, test vert d'emblée.
- V1-178 : tenu. L'aide dit dans quel sens glisser : à gauche grave, à droite aigu.
- C18-live-120 : tenu. La durée dite est celle de la perf seule, même en revenant dans Pad Live, mais pas après un redémarrage de l'appli. Reste : le défaut 6.
- C18-live-52 : tenu. Un pad du défi vidé pendant l'essai fait refaire le défi avec les pads restants.

## Second passage : corrections e9349d44 (rouge) et cd8705bc (vert)

- Défauts 1 et 2 : **réglés**. Deux tests en lecture comptent un seul coup ; un test couvre le retour dans Pad Live.
- Défauts 3 et 7 : réglés en partie. Défauts 4, 5 et 6 : inchangés, déclarés.
- Rien de cassé par la correction. La durée gardée n'est reprise que si le nom, le morceau et les pistes sont les mêmes : pas de mélange vu entre deux projets. Après « Annuler », rien de cassé.
- Neufs : défauts 8, 9, 10 et 11.

Bilan de ce passage : 0 bloquant, 0 grave.

## Troisième passage : corrections 245606ab (rouge) et da67aaad (vert)

- Défaut 8 : **réglé** en texte normal. Les effets ont leur propre rangée sous 480 dp : le texte a 82,7 dp à 320, 88 à 360 et 99 à 393, pour un besoin de 75,8 au plus dans les langues à alphabet latin.
- Le prix : cette rangée prend environ 68 dp aux pads. À 360 × 640, ils passent d'environ 114 à 97 dp de haut et restent grands.
- Couché, la disposition ne change pas. Sur tablette debout (600 dp), une seule rangée suffit jusqu'à 160 % environ.
- Le test mesure bien chaque langue, à 320, 360, 393, 412, 430 et couché 800 × 360. Ses limites : texte normal seulement, ni 384 dp ni tablette ; en arabe, hindi, japonais, coréen et chinois, la mesure dépend des polices du poste de test.

Bilan de ce passage : 0 bloquant, 0 grave.

## Quatrième passage : le rapport, 4ce038da

Ce commit n'ajoute que `docs/audits/ultra/c18t-50-rapport.md`. Rien de faux trouvé.

Justes : les tests cités existent, aucun test du lot n'est oublié ; les sha et les paires rouge puis vert ; le titre faux de 5a16d3b9, signalé ; la base ; les 13 phrases du rouge hérité d'I18nCatalogTest. Les journaux de l'équipe confirment 1577 tests sans rouge, la garde transverse (48 classes, 757 tests, 0 rouge, langues rouge pour le seul rouge hérité) et le self-test (401 verts, 0 rouge, 168 sautés).

Points mineurs relevés :

1. Des tests verts d'emblée n'étaient pas dits tels.
2. Le contrôle des mots des effets, écrit après la correction, vaut pour les quatre tests `#theBigPadsHaveTheRecordButton*`, pas pour un seul.
3. 5a16d3b9 change aussi la phrase que cherche `#theHelpSaysWhereAnEffectStaysOn` : non dit.
4. Deux restes manquaient : le défaut 10 et la limite des polices.
5. La ligne « fichiers: » ne cite pas le rapport lui-même. L'usage varie d'un lot à l'autre.

Non vérifiés, faute de sortie retrouvée : « 1991 tests, 1 rouge » sur 5a16d3b9 et « 5 rouges joués » sur 245606ab. Le second colle au calcul.

Bilan de ce passage : 0 bloquant, 0 grave.

## Cinquième passage : le rapport corrigé, b63d9226

Ce commit ne change que le rapport ; le code est celui de da67aaad.

- Points 1 à 4 : **tenus**. Pour `#withMoreOpenStopAllAndRecordStayInView_upright`, le rapport dit bien « sans doute » et « non rejoué sur l'ancien code ».
- Point 5 : laissé tel quel, sans conséquence.
- Aucun défaut neuf. Tous les restes des défauts 3 à 11 sont maintenant déclarés au rapport.

Mise à jour du 2026-12-24 (PRÉPA-50) : `relu` passe de b63d92263b à 594e14535a. Ce n'est pas une nouvelle lecture du code : `git diff` entre les deux ne montre aucun changement hors `docs/` (seulement : `c18t-50-rapport.md`).

Verdict d'alors : 0 bloquant, 0 grave

Verdict d'alors : 0 bloquant, 0 grave

Verdict : 0 bloquant, 0 grave

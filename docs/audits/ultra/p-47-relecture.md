# P-47 : relecture neuve

relu : 5de064de5a5d19c3eae2d17999182c7873c60c03
Faite par des lecteurs neufs, en lecture seule : un premier sur le lot, un second sur `90d3ae4a67` (lot entier), puis les corrections jusqu'à `8de3382504`, puis `475d176501`, le dernier code. Après ce commit, seuls des textes et des preuves ont changé, relus par le correcteur et non par le lecteur neuf. Les rouges ont été rejoués par le correcteur, sur le parent de chaque vert, dans un arbre à part.

## Trouvailles
1. Grave, **corrigé** (54b9169c85). S-13-4 : une prise allant au bout de ses mesures perdait jusqu'à une seconde (né du lot). Rejeu : `P47DecompteRalentiTest#theLastBarIsRecordedToItsEnd`.
2. S-17-2 : un toucher très court allumait et éteignait d'un coup, peut-être muet : corrigé, `8de3382504`.
3. S-17-2, « Répéter » : le second doigt posé juste après un toucher court était perdu (né de la correction 2) : corrigé, `475d176501`.
4. S-80-2, deux touches MIDI ou sous la pédale : corrigé, `79840fde0b`.
5. S-17-2, défilement parti de « Répéter » : corrigé, `959f514a30`.
6. S-03-1, vieille case à quatre temps changée à tort : corrigé, `250dee936b`.
7. Mineur, S-17-2 : doigt resté plus de 90 ms avant de défiler, l'effet s'allume jusqu'au défilement : laissé, dit dans le rapport.
8. Mineur, S-67-1 : mémoire d'un micro oublié 5 min : laissé, dit dans le rapport.

## Vérifié
14 phrases relues ; 2 « déjà fait » prouvés ; 3 partiels et 1 non pris déclarés. 14 langues, fichiers de la fiche, anciens tests changés avec leur phrase, aucun lien symbolique, son ni secret.

## Rouges constatés
rouge constaté : 91a4fd2b5f38896d2684ee67d39d9a34040ca69c : rejoué sur e7ca42cf71d0a773eb28cebd33cae54dc7c54f54 : 1 test, 1 rouge, « no take placed »
rouge constaté : dfda28c578de1f329869cc87fc060c1dd0d83310 : rejoué sur 91a4fd2b5f38896d2684ee67d39d9a34040ca69c : 3 tests, 2 rouges, attendu [3, 5], trouvé [4, 4]
rouge constaté : d65887360456f4df1f8d2c599b1c3f415374eb1d : rejoué sur dfda28c578de1f329869cc87fc060c1dd0d83310 : 1 test, 1 rouge, message « Cette case ne peut pas garder ce son : il est dans la colonne « Audio 2 ». » attendu, null trouvé
rouge constaté : d4b13a398291196a7b4cbb6a04bcf5cd05ba3eb6 : rejoué sur d65887360456f4df1f8d2c599b1c3f415374eb1d : 2 tests, 1 rouge, « the take ended too early »
rouge constaté : fc26f5e48ca36a5103b8ffcd92c7c28a395d2743 : rejoué sur d4b13a398291196a7b4cbb6a04bcf5cd05ba3eb6 : 6 tests, 5 rouges, l'effet s'allume au défilement ou le verrou part (« still locked »)
rouge constaté : 296c92881655bd7a18112264c2839486a907a2fd : rejoué sur fc26f5e48ca36a5103b8ffcd92c7c28a395d2743 : 1 test, 1 rouge, « the setting 2 » a changé
rouge constaté : 39cd1410ef8004853d0a73e188a489cd24b7e793 : rejoué sur 296c92881655bd7a18112264c2839486a907a2fd : 1 test, 1 rouge, message « La brique B est vide… » attendu, null trouvé
rouge constaté : 5c40131cf1a78aa7fc77ef55e3b106bc0ce06176 : rejoué sur 39cd1410ef8004853d0a73e188a489cd24b7e793 : 2 tests, 1 rouge, place attendue 0, trouvée null
rouge constaté : 173116d36398c79573a06bcee8d58f1b1dbee559 : rejoué sur 5c40131cf1a78aa7fc77ef55e3b106bc0ce06176 : 2 tests, 2 rouges, attendu [48, 144], trouvé [48] et [192, 48]
rouge constaté : 51b77469ee2c5b6b78c2e91e14f481d6b6c4a6a0 : rejoué sur 173116d36398c79573a06bcee8d58f1b1dbee559 : 1 test, 1 rouge, grille attendue 8, trouvée 12
rouge constaté : 06078cec378cad1f8d5ccc80962268078dae16d5 : rejoué sur 51b77469ee2c5b6b78c2e91e14f481d6b6c4a6a0 : 2 tests, 1 rouge, attendu 24, trouvé 32
rouge constaté : c0e703c3af086f7e2940840a24ef2e32215cd6b6 : rejoué sur 06078cec378cad1f8d5ccc80962268078dae16d5 : 1 test, 1 rouge, même message S-13-3 attendu, null trouvé
rouge constaté : 79840fde0b56bb321cfc7659b226512ce6d8b214 : rejoué sur 63c7333090c3b5fd2e4363f6875d9279823f4088 : 4 tests, 2 rouges, [48, 192, 24] attendu, [48, 240, 72] trouvé ; [48, 144] attendu, [48, 48] trouvé
rouge constaté : 959f514a30eb1a8b2501788681106bb3f9b5af18 : rejoué sur 79840fde0b56bb321cfc7659b226512ce6d8b214 : 8 tests, 1 rouge, la répétition s'allume au défilement
rouge constaté : 250dee936bedc7cc7177b665f9233a9024045284 : rejoué sur 959f514a30eb1a8b2501788681106bb3f9b5af18 : 3 tests, 1 rouge, attendu 0, trouvé 4
rouge constaté : 54b9169c851cdccad2a75c214fc0de8ecaf3e017 : rejoué sur 0c3d1ac243ae0d044c3557a1b8df2383614f7a73 : 3 tests, 1 rouge, « the end of the last bar is cut »
rouge constaté : 8de338250410d1ea80d635a127ffecec9ff735cb : rejoué sur 54b9169c851cdccad2a75c214fc0de8ecaf3e017 : 10 tests, 2 rouges, « an effect » et « the repeat » : rien ne reste allumé après un toucher court
rouge constaté : 475d176501347a34a729a552a6a36f13ff6ae7d5 : rejoué sur a84c4476382581a770bcf37593eef6a8665348b6 : 12 tests, 1 rouge, « the second finger repeats »

Verdict : 0 bloquant, 0 grave

## Relais du paquet 57 (relecture neuve de la fusion)

Fusion lue : `65a8ce4bbe5900fafaa0656623639c55a1b621d5`. Relecteur neuf, en lecture seule, sans rejouer de test. Son texte, tel quel (les sha courts d'avant la réfection des messages sont dans `docs/lots/PAQUET-57.md`, à contenu identique) :

> **P-47**
> - Parents 0d5abb492a (= origin/eq/p-47) et c62f115a16 ; fusion 65a8ce4bbe.
> - Vérifié : aucun fichier touché des deux côtés ; résultat identique à la fusion automatique, sans conflit. `garde-classes.txt` intact, i18n sans doublon ni manque nouveau.
> - Constats : aucun.
> - Non vérifié : voir la fin.
> - Verdict : 0 bloquant, 0 grave

Ce qu'il dit de commun à tous les relais de son lot de lecture :

> **Non vérifié, pour les cinq**
> - Ni compilation ni test : les accords entre code et tests viennent de la lecture seule.
> - Les diffs C++ du moteur ne sont lus qu'en partie : fin de NoteTrack, Sequencer, SampleInstrument, PlaitsSynth, SoundFontPlayer et StemPlayer non lus en entier. Aucun lot ne touche au moteur ni au JNI.
> - i18n : langues comparées entre elles et à l'intégration, pas chaque `tr(...)` du code aux tables.
> - Fichiers de docs : je n'ai regardé que le côté retenu, pas le contenu.

Verdict : 0 bloquant, 0 grave

relu : cda66a05d5b4eb29e45a6a2381b8c20dc4d577e0

# Relecture neuve du lot C18T-75

Relecteur neuf (sous-agent), sur le lot entier (`e0247e180~1..8ca9ad550`) ; les commits suivants n'ajoutent que des textes. Lecture seule : aucun test rejoué, aucune capture ni téléphone. « Tenu » veut dire « tenu à la lecture ». Une première relecture (ab77bd367) avait trouvé un moyen, réparé depuis (« Arpège » invisible dans « Notes » en Mode simple).

Constats, tous mineurs, laissés tels quels et transmis au chef :

1. Mineur, `SynthScreen.kt` (`modulates`) et `InstrumentTrack.h` (`noteOn`) : vrai instrument choisi dont le pack n'est pas encore chargé : le synthé de secours joue et suivrait la modulation, mais « Modul. » est déjà enlevé.
2. Mineur, `SampledPanel.kt:90-91` : le temps de glisse vit avec l'écran, pas dans le projet : appli fermée pour de bon, il repart à la valeur d'usine ; une glisse coupée par « Annuler » n'est pas retenue ; la clé « piste|fichier » ignore le projet.
3. Mineur, `AcidScreen.kt:492` : `steadyFamily` est un simple `remember` : après un changement d'onglet, un son réglé à la main rouvre le premier dossier ; projet changé sans quitter l'onglet, la liste peut rester sur le dossier d'avant.
4. Mineur, `C18t75AcidFolderTest` : ne joue que des sons d'usine ; partir d'un favori gardé n'est pas testé côté Acid (tenu à la lecture). Le bouton « Déjà dans tes favoris » redevient « Garder ce son » : un changement de hauteur possible, non mesuré.

Vérifié sans défaut trouvé : appelants de `SynthScreen` et de l'écran Acid, `trackKey` aux trois zones de son, état Compose sauvegardable, règle « Modul. » contre le moteur, bornes et pas verrouillés du générateur, autres appelants, accord avec `docs/decisions/c18t-75.md`.

Non vérifié : le rendu réel à l'écran ; une couche en solo ou à volume zéro pour « Modul. ».

Par défaut : C18-rythme-53, 54, 218, 179, 345, 426 tenus ; 229 tenu tant que l'écran vit ; 381 tenu ; AIL-48 « déjà fait » confirmé.

Mise à jour du 2026-12-24 (PRÉPA-50) : `relu` passe de 61e1921ffc à cda66a05d5. Ce n'est pas une nouvelle lecture du code : `git diff` entre les deux ne montre aucun changement hors `docs/` (seulement : `c18t-75-rapport.md`).

Verdict : 0 bloquant, 0 grave

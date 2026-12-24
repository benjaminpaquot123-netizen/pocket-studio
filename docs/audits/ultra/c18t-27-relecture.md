relu : 712e6ec9aeaca7291e43b923301e28edf15caa0a

# Relecture neuve : lot C18T-27 (Export et partage)

Faite par un relecteur neuf, en lecture seule, en quatre passages : le lot à 41f7ebde, la correction `41f7ebde..841687dc`, les textes `841687dc..b4fd8674`, puis les gravités du rapport dans les mots du portail (21f4e249). « Réglé » veut dire : tenu à la lecture du code et des tests, pas constaté sur un téléphone.

## Trouvé au premier passage, réglé en d1cf37e21
1. Le champ proposait « House » pour « House 2 » : « Mes fichiers » prenait deux morceaux pour deux versions du même. C'était le seul constat grave ; le champ garde « House 2 ».
2. L'interrupteur pouvait donner le même nom à deux projets : réglé par le 1.
3. « Techno 2024 », choisi à la main, perdait son nombre : réglé pour le nom du fichier.
4. Après une copie ratée, la fenêtre conseillait le menu de partage sans y mener : elle porte un bouton « Partager ».

## Reste, accepté ou à prendre plus tard
- Moyen, accepté dans `docs/decisions/c18t-27.md` : pour un projet nommé « Techno 2024 », l'interrupteur « Renommer aussi le morceau » s'allume dès qu'un autre nom est tapé. L'écran l'annonce, un toucher l'éteint.
- Mineur, accepté au même endroit : la partie d'une vidéo est notée par la feuille, dans la langue du moment ; les notes ne sont pas purgées ; une vidéo d'avant le lot n'est plus regroupée avec une nouvelle de la même partie.
- Mineur : aucun test ne couvre le branchement du bouton « Partager » dans `ShareSongProgress` ; seule la fenêtre est testée. Le branchement est juste à la lecture.
- Mineur, ancien : `ShareSongUi.kt:59`, « Refaire l'export » perd le nom tapé pour le fichier ; le nouveau bouton y mène aussi si le fichier a été effacé.

## Vérifié sans autre constat
Second partage, fichier effacé, rotation, message de fin, verrou de la vidéo, nom de la partie, fréquence annoncée, disposition couchée, traductions (le turc en partie), phrases du rapport.

## Self-test et garde transverse (joués par l'équipe, journaux lus par le relecteur)
- `scripts/bench/selftest.sh` sur 841687dc : 401 verts, 0 rouge, 168 sautés. Depuis, seuls des textes ont changé.
- `scripts/bench/garde-transverse.sh`, mêmes sources : 48 classes, 757 tests, verts ; sa partie « langues » est rouge (code 1) à cause du seul `I18nCatalogTest.noTranslationIsLeftUnused` : 18 clés, dont 17 héritées et 1 née de ce lot, dans un fichier hors de sa liste (`tour10mots.json`). À régler avant l'entrée.

Mise à jour du 2026-12-24 (PRÉPA-50) : `relu` passe de 21f4e249f9 à 712e6ec9ae. Ce n'est pas une nouvelle lecture du code : `git diff` entre les deux ne montre aucun changement hors `docs/` (seulement : `c18t-27-rapport.md`).

Verdict : 0 bloquant, 0 grave

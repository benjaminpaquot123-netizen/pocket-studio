# RESTES-D (correcteur, branche eq/restes-d, base 7fecc358)

| Défaut | État | Commits (rouge / vert) | Phrase d'acceptation / preuve |
|---|---|---|---|
| REV-23 (piste coupée qui se remet à sonner) | déjà fait (garde ajoutée) | 5927c3ca (test, vert sur la tête) | Morceau de 3 parties lancé, batterie coupée dans les parties : aucun coup joué ; tranche coupée dans Mix : jamais rallumée, toujours coupée à la fin (MutedSongPlayTest, 2 tests). Aucun code moteur touché. |
| REV-49 (piste muette éditée pendant la lecture) | déjà fait ailleurs | FIX-L34 af398ac9 / dbc60eef (branche eq/fix-l34, paquet l34) | MutedPartEditTest ; garde dans removeTake de RhythmViewModel.kt. Pas refait ici pour ne pas toucher le même fichier deux fois. |
| REV-275 (accord mixte : sélectionner avant « Force ») | tenté | e755f8db / 5ffff9c0 (+ traductions dans ab8478e8) | Accord visé qui mêle notes douces et fortes au même départ : « Passe en « ⬚ Sélectionner », touche la note douce, puis glisse vers le bas sous elle dans le couloir « Force » » ; sinon l'ancien message ; traduit dans les 14 langues (RestesDMixedChordHintTest, I18nCatalogTest) |
| « Nom du morceau » (NewProjectPage.kt:221) | déjà fait | e555b6fd (RESTES-B) | `tr("Nom du morceau : %s", name)`, une seule phrase dans les 15 langues (NewSongWordsTest) |
| « Bravo » à 130 % (TutoPanel.kt:1346) | déjà fait (garde ajoutée) | 69030a6a (test, vert sur la tête) | Défaut d'origine (L34 reste 12) : police à 130 %, pas une progression. « Bravo, chapitre fini ! » entier à 130 % et 200 %, 15 langues, grille visible ou non (RestesDBravoBigFontTest) |
| « projet » dans TutoPanel.kt | tenté | 365de7cf / ab8478e8 | « Recommencer le tuto (nouveau morceau vide) », 15 langues ; plus aucun « projet » dans les textes du panneau (RestesDTutoSongWordTest) |

Notes
- La fiche parlait d'une progression à 130 % pour le point 5 ; le défaut d'origine (docs/lots/L34.md, 32a6f450) est la police à 130 %.
- Sous Robolectric, `hasVisualOverflow` ment pour un texte court (il déborde « en largeur ») : le test regarde la hauteur et les « … ».
- ab8478e8 porte aussi les 14 traductions du message REV-275 (fichiers tuto.json communs).
- Aucun siège HumanTester ajouté : rien à mettre dans KNOWN_SKIPS.

## Fin de lot
- Self-test : vert (382 verts, 0 rouges, 0 en quarantaine, 166 sautés).
- Balayage du tuto (`scripts/bench/tuto-sweep.sh`) :
  - 0 chapitre bloqué (validation.tsv vide) ;
  - 0 grave ;
  - 25 lignes d'écran, toutes mineures : 16 « finition texte-coupe » et 9 « banc amenee-ratee ».
- Relecture neuve : rien de grave. Suite donnée :
  - MutedSongPlayTest vérifie maintenant qu'un changement de partie envoie bien la batterie (cb73a413).
  - Restent mineurs :
    - mixedChord groupe les notes par départ exact, alors que le couloir les groupe par seizième.
    - Le seuil vient des mesures montrées.
  - REV-23 et le point 5 : « déjà fait, garde ajoutée » (aucun code de l'appli changé pour eux).

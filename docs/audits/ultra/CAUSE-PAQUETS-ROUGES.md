# Cause des paquets rouges (analyse du 2026-12-08)

Branche d'analyse : `eq/fable-cause-1` (= tête du paquet cœur `cec7adb1`). Rien de l'appli n'a été modifié.
Tout ce qui suit est prouvé par un test ciblé rejoué en local ou par une bissection par commits ; ce qui ne l'est pas est dit « non prouvé ».

## 1. Les rouges, un par ligne

| Rouge | Cause | Preuve | Commit fautif | Correction proposée | À qui |
|---|---|---|---|---|---|
| `Tour3StudioRenameIdleTest#aProjectRenamedInSimpleModeKeepsItsNewName` (paquets l33h et cœur) | Test fragile, pas une régression. L'attente de 20 s n'est pas une lenteur : `top_projects` n'apparaît jamais, parce que la page de bienvenue est encore au-dessus du studio et que le test n'a regardé `welcome_later` qu'une fois, avant qu'elle soit là ; l'attente de 20 s est hors de la boucle des 3 essais, donc personne ne retouche « Plus tard ». | CI 1069 : rouge au 1er passage, vert au 2e sur le même sha `caa0c866`. Journal CI : « launched in 42 ms », aucune ligne « touched again », durée du test 20,09 s (la variante Night : 0,22 s). En local à `cec7adb1` : vert seul, vert avec ses classes d'avant (HumanRemixJourney, BenchShare, HumanTesterPermissionLanguage). Variante temporaire non commitée qui ne touche jamais `welcome_later` : même `ComposeTimeoutException`, même ligne, à tous les coups. Non prouvé : l'instant exact où la bienvenue arrive après le regard en CI (pas de liste des balises dans l'artefact). | Aucun commit des paquets. Défaut du test lui-même. | `app/src/test/java/com/pocketstudio/app/human/Tour3RenameIdleTest.kt:110-112` : attendre d'abord `shown("welcome_later") \|\| shown("top_projects")` (20 s), toucher « Plus tard » s'il est là, puis attendre `top_projects` ; et, à l'échec de l'attente, écrire les balises présentes (comme le fait déjà la ligne 121). | Un lot banc (zone `human/`), pas un lot de l'appli. |
| `OpenOnPadsTest#continuerFromHomeOpensAnEmptyProjectOnItsPadsAgain` | Vraie contradiction entre deux phrases d'acceptation. SEA-80 fait revenir « Continuer » sur l'onglet quitté ; l'ancien test exige que « Continuer » rouvre un projet vide sur ses pads. | Bissection : vert à `6e9430b9` (le « rouge » de SEA-80), rouge à `2afd945c` (son « vert »). Rien d'autre ne change entre les deux. | `2afd945c` (lot C04, SEA-80) | Soit réécrire le test `app/src/test/java/com/pocketstudio/app/nav/OpenOnPadsTest.kt:83-94` sur la phrase de SEA-80 (retour sur l'onglet quitté), soit restreindre `continueTab` (`app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt:255-256`) aux projets non vides. Le chef tranche laquelle des deux phrases gagne. | C04 (le rapport du lot notait déjà : « pas de test du trajet Accueil → Continuer »). |
| `Tour11NoTechWordTest#theseScreensSayMorceauAndPartager` | Un texte neuf dit « projet » : `tr("le nom du projet")`. | Bissection : vert à `a9a847c5`, rouge à `187cf460` ; `git blame` de la ligne = `ee194ac0`. | `ee194ac0` (lot C04, CMA-45) | `app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt:12624` : « le nom du morceau », avec ses 14 traductions. | C04 |
| `LanguagesScanTest#screenReadsWhole[simple_keys_de_2.0]` (« Akkord-Pads » coupé en deux lignes) | La deuxième place de la barre d'enregistrement devient un carré de 48 dp dans la rangée sur les écrans étroits : la rangée perd 48 dp + 8 dp de largeur, ce qui ne tient plus en allemand ni en arabe à 200 %. | Bissection : vert à `187cf460` (tête C04), rouge dès `7be5fb57`, premier commit de C02-R ; les deux commits suivants ne changent rien au résultat. | `7be5fb57` (lot C02-R) | `app/src/main/java/com/pocketstudio/app/record/RecordBar.kt:129-145` : ne garder le carré (ou sa place vide) dans la rangée que si la rangée tient encore sans couper un mot ; sinon la deuxième place repasse sur sa ligne. | C02-R (ou son successeur sur la zone `record/`) |
| `RhythmHeadTutoTest#cellsInSightAt200[ar]` | Même cause. | Même bissection, même commit. | `7be5fb57` | Même correction. | idem |
| `T14Tuto4GridTextsWholeTest#noTextOfTheGridIsCut[ar phone360 pro 200]` | Même cause. | Même bissection, même commit. | `7be5fb57` | Même correction. | idem |

Ce qui est écarté, avec preuve :
- **La base et la fusion** : l'intégration `3605b747` est verte sur ces cinq classes ; le paquet avant sa fusion (`1294e51f`) a déjà les cinq rouges.
- **Une fuite d'état entre classes** : les cinq rouges tombent à l'identique rejoués seuls, dans un autre ordre, en local.
- **Les lots C02 et C03** : têtes `fa06539b` et `3d1466b9` vertes sur les cinq classes.

## 2. La cause commune

Tous les rouges d'appli des paquets sont des **tests transverses** : ils balayent toute l'appli (mots interdits, langues à 200 %, recensement, textes du tuto en arabe, trajets d'une phrase d'acceptation plus ancienne). Aucun n'est dans la liste « tests de fin » d'un lot, donc aucun lot ne les lance, et ils ne tournent qu'à la CI du paquet, trois lots plus tard.

La même forme se retrouve sur les paquets d'avant :

| CI | Paquet | Rouges | Famille |
|---|---|---|---|
| 1055 | l33a | 3 × `Tour9TutoChordLineArrowTest` | mise en page du tuto |
| 1058 | l33c | `F02ShowMeFingerPlaceTest` | mise en page du tuto |
| 1059 | l33d | 2 × `ScreenScanTest` (contraste) | recensement |
| 1067 | l33g | 13 (barre d'enregistrement étroite, plafonds du recensement) | langues, recensement |
| 1068 | l33h | `BenchSelfTest#everyIconOfTheAppHasItsShape` | recensement |
| 1070 | cœur | les 5 ci-dessus | mots, langues, tuto, trajet |
| 1071 | l33i | 6 (« export » dans la feuille de partage, mots latins en hi et zh-CN, `PlayingRecomposeTest`) | mots, langues (rapporté par le chef, non rejoué ici) |

Deux choses aggravent :
- **Les lots s'empilent sur un lot dont la CI n'a jamais été verte.** C03, C04 et C02-R sont posés sur C02 : une seule CI rouge pour quatre lots, et il faut une bissection pour savoir qui a cassé quoi.
- **Un lot de correction ne rejoue que ses propres rouges.** C02-R a réparé 13 rouges de la barre d'enregistrement et en a créé 3 de la même famille, dans des langues et des tailles de texte qu'il n'a pas relancées.

Le rouge de `Tour3StudioRenameIdleTest` est d'une autre nature (test fragile) ; il s'ajoute aux autres et brouille la lecture.

## 3. La règle proposée

1. **Une « garde transverse » obligatoire avant chaque « fini »** pour tout lot qui touche un fichier d'interface ou un texte : une liste courte et fixe, lancée en une commande (par exemple `scripts/bench/garde-transverse.sh`), à savoir `Tour11NoTechWordTest`, `LanguagesScanTest`, `ScreenScanTest`, `BenchSelfTest`, `L17ShellScanTest`, `RhythmHeadTutoTest`, `T14Tuto4GridTextsWholeTest`, `OpenOnPadsTest`. Mesuré ici : les cinq classes rouges tournent en 4 minutes environ. La liste s'allonge d'une classe chaque fois qu'un paquet rougit sur un test transverse qui n'y était pas.
2. **Un lot de correction rejoue la garde entière**, jamais seulement les rouges qu'il répare.
3. **Un lot ne se pose pas sur un lot du même paquet tant que la garde de celui-ci n'est pas verte** ; à défaut, la fiche du lot suivant cite le sha vert de la garde du lot d'en dessous.
4. **Une phrase d'acceptation qui change un comportement existant cite le test ancien qu'elle remplace** (cas SEA-80 contre `OpenOnPadsTest`) ; sinon c'est « bloqué », pas « fini ».
5. **`Tour3StudioRenameIdleTest`** : corriger l'attente (ligne 1 du tableau) dans un lot banc, pour qu'un rouge de paquet soit toujours un vrai rouge.

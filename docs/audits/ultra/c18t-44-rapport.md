# C18T-44 : rapport (noms des espaces, pastille du mode, tempo, accueil, nouveautés)

Branche `eq/c18t-44`, posée sur la tête finie de `eq/c18t-34` (3d5611fe4), avec les têtes finies de `eq/c18t-30`, `31`, `51`, `55`, `60`, `62`, `65`, `66`, `70`, `80`, `eq/base-c18t` et l'intégration 245d32ff8 fusionnées. Code `4129de49e`.
État : huit points tentés, V1-268 tenté en partie, V1-126 non pris, aucun « déjà fait ».

## Phrases d'acceptation et état
| Défaut | Phrase | État |
|---|---|---|
| V1-087 | Appli en arabe, j'ouvre « Quoi de neuf » : le texte est en arabe, ponctuation du bon côté. | tenté, dans les 14 langues |
| C18-langues-01 | Téléphone couché, je lis le nom de chaque espace sous son icône, sans loupe, dans les deux modes. | tenté |
| V1-198 | Sur tablette, la pastille du mode montre son mot en entier. | tenté |
| V1-250 | En néerlandais à 130 %, le bouton du mode Simple se lit en entier. | tenté |
| V1-126 | Le décompte démarre : le mot « Décompte » accompagne le chiffre. | non pris (fichier hors liste) |
| V1-224 | En arabe, j'ouvre le tempo : la première rangée du pavé se lit 1 2 3 de gauche à droite. | tenté, debout et couché |
| V1-236 | J'ouvre l'accueil avec un cours commencé : la carte pour le reprendre est visible sans défiler. | tenté, debout et couché |
| V1-268 | Le numéro de version est le même partout, et le compte des restants correspond au « 1/11 ». | partiel : un seul numéro dans mes fichiers ; quatre endroits hors liste et le compte des restants non pris |
| V1-088 | Lettres à 200 % : je lis le nom de chaque onglet du bas. | tenté |
| V1-211 | En grand texte, l'onglet « Mon morceau » garde un écart avec le bord. | tenté |

## Rouge puis vert
- `9b54bc6cc` rouge, `0a3eb9b17` vert : les neuf points pris. Vus rouges avant : noms du rail à moins de 1 dp par lettre ; onglets coupés en mode complet à 200 % et écart au bord de 1,3 à 3,7 dp ; « Eenvoudig » coupé ou trop petit ; pavé 3 2 1 ; carte du cours hors de l'écran ; nouveautés en français partout ; deux numéros différents.
- Un seuil a changé après ce commit rouge : `C18t44ModeChipTest` demande 9 sp quand la police du téléphone est agrandie, soit 11,7 dp vus. Il jugeait la taille écrite, pas la taille vue.
- `C18t44BarTutoTest` était vert d'emblée : c'est un contrôle de la barre du tuto, pas une preuve.
- `9418fd656` : la purge des traductions inutiles ne lit pas `changelog.txt` et aurait effacé les cinq lignes traduites. Elles sont aussi écrites dans `RecetteModel.kt`, avec un test.
- `0f6f1c829` rouge, `4129de49e` vert : manques trouvés par la relecture neuve. Police du téléphone à 115 % et plus : « Mon morceau », « Compartilhar » et d'autres étaient coupés dans le rail. Et un recul de mon lot : police à 200 % sur un écran de 393 dp, mode complet, le nom du morceau disparaissait de la barre du haut dans 12 langues avec une partie affichée, 13 sans partie.

## Choix
Les choix et retours arrière sont dans `docs/decisions/c18t-44.md`.

## À savoir
- Règle à proposer au chef : « À chaque version, `changelog.txt`, la liste TRANSLATED_NEWS de `RecetteModel.kt` et les 14 catalogues changent ensemble. » Sinon la nouveauté s'affiche en français, et `C18t44NewsTest#theNewsIsInEveryLanguage` est rouge.
- Un très long nom de morceau, dans la rangée du haut, peut perdre jusqu'à une vingtaine de dp au profit du mot du mode : il rapetisse, passe sur deux ou trois lignes, puis disparaît et laisse le dossier seul. Il faut un seul mot d'une vingtaine de lettres ou plus. Trouvé par calcul, aucun test ne le couvre.
- Entre 504 et 519 dp de rangée utile (appareil pliable, petite tablette debout), une fenêtre d'environ 2 dp peut faire passer la puce « A · Couplet » à « A ». Trouvé par calcul, pas vu à l'écran ; aucun bouton ne se perd.
- Avec un cours commencé, sur un écran de 360x780, le choix Remix passe en partie sous le bord bas : la carte du cours est passée devant.
- Police à 200 % : dans le rail, « Mix » est écrit plus gros que « Mon morceau », chaque nom prenant la taille qui tient.
- `C18t44RailLangTest` joue sept noms, sans « Structure » ni « Live », et des cases de 51 dp : la case la plus basse (40 à 44 dp) n'est jouée qu'en français.
- Vu en passant, hors lot : dans la barre du tuto, « Chapitres » est écrasé en « C/h » et le « ? » est mal centré ; à 200 %, son titre est coupé (« premiè/re »).
- Aucune capture n'a été refaite après `4129de49e` ; rien n'a été essayé sur un vrai téléphone.

## Non pris (hors liste)
- V1-126 : le chiffre du décompte est dessiné dans `record/RecordBar.kt` (l. 328 et 452). Proposition : l'étiquette « Décompte » aux deux endroits.
- V1-268, numéros : `ui/AppRoot.kt:4782` (« Nouvelle version »), `app/build.gradle.kts:103`, le workflow `ci.yml` et `BenTestActivity.kt:173` gardent leur propre numéro ; `changelog.hi.txt` en est resté à une version ancienne.
- V1-268, compte des restants : « 10 restants » n'existe nulle part dans le code ; le plus proche est « ↓ %d autres » (`ScrollHint.kt:156`).
- `LiveScreen.kt:780` : la pastille du mode y garde sa largeur d'avant.
- Clés orphelines à cause de ce lot : aucune.

## Vérifications sur `4129de49e`
- `*C18t44*` (9 classes) et les anciens tests des fichiers touchés : 488 tests, 0 rouge.
- `scripts/bench/garde-transverse.sh` entière : 48 classes, 757 tests de l'appli verts. Sa partie langues sort en rouge, sur le seul `I18nCatalogTest#noTranslationIsLeftUnused`, hérité.
- `:project-model:test` en entier, joué sur `5ffd23972` : 2029 tests, 1 sauté, 1 rouge, le même test, sur 14 clés : cinq venaient de ce lot, neuf sont héritées d'autres zones. `9418fd656` a réglé les cinq ; la partie langues, rejouée dessus, n'est plus rouge que sur les neuf. Rien n'a changé dans ce module depuis.
- `scripts/bench/selftest.sh` : 401 verts, 0 rouge, 0 en quarantaine, 168 sautés (sièges hors d'un tour).

## Tests
tests: *C18t44*, *ModeChoiceTest, *TopBar*Test, *ThumbBarBigTextTest, *SpacesTest, *TempoSheet*Test, *HomeScreensSay*Test, *VersionUniqueTest, *MenuTest1215Test
fichiers: app/src/main/java/com/pocketstudio/app/AppInfo.kt, app/src/main/java/com/pocketstudio/app/onboarding/LaunchChoice.kt, app/src/main/java/com/pocketstudio/app/recette/RecetteModel.kt, app/src/main/java/com/pocketstudio/app/recette/RecetteScreen.kt, app/src/main/java/com/pocketstudio/app/ui/ModeChoice.kt, app/src/main/java/com/pocketstudio/app/ui/Spaces.kt, app/src/main/java/com/pocketstudio/app/ui/TempoSheet.kt, app/src/main/java/com/pocketstudio/app/ui/TopBar.kt, app/src/benTest/java/com/pocketstudio/bentest/Recette.kt, app/src/test/java/com/pocketstudio/bentest/VersionUniqueTest.kt, app/src/test/java/com/pocketstudio/app/, project-model/src/main/resources/i18n/, docs/decisions/c18t-44.md, docs/audits/ultra/c18t-44-rapport.md, docs/audits/ultra/c18t-44-relecture.md
chemin: Menu, Quoi de neuf, en arabe | test: C18t44NewsTest#theNewsIsInArabic
chemin: Menu, Quoi de neuf, dans chaque langue | test: C18t44NewsTest#theNewsIsInEveryLanguage
chemin: Menu, Quoi de neuf, sens de lecture en arabe | test: C18t44NewsTest#arabicNewsReadsRightToLeft
chemin: Rail des espaces, téléphone couché, mode complet | test: C18t44RailTest#theSpacesKeepReadableNames_fullMode
chemin: Rail des espaces, téléphone couché, mode Simple | test: C18t44RailTest#theSpacesKeepReadableNames_simpleMode
chemin: Rail des espaces, chaque langue, police agrandie | test: C18t44RailLangTest#everyNameIsWhole_phone
chemin: Barre du haut, tablette, pastille du mode | test: C18t44ModeChipTest#tablet_everyLanguage_simple
chemin: Barre du haut, néerlandais à 130 % | test: C18t44ModeChipTest#dutch130_phone
chemin: Barre du haut, nom du morceau à 200 % | test: C18t44BarNameTest#theSongsNameStaysWithTheChipsWholeWord
chemin: Tempo, pavé en arabe, debout | test: C18t44TempoTest#theKeypadReadsLeftToRightInArabic
chemin: Tempo, pavé en arabe, couché | test: C18t44TempoTest#theKeypadReadsLeftToRightInArabic_lyingDown
chemin: Accueil, cours commencé, debout | test: C18t44HomeTest#theCourseUnderWayIsSeenAtOnce
chemin: Accueil, cours commencé, couché | test: C18t44HomeTest#theCourseUnderWayIsSeenAtOnce_lyingDown
chemin: Barre du bas, police à 200 %, noms des onglets | test: C18t44BarTest#namesRead_pro_phoneFont200
chemin: Barre du bas, texte à 200 %, noms des onglets | test: C18t44BarTest#namesRead_pro_appSize200
chemin: Barre du bas, grand texte, écart au bord | test: C18t44BarTest#edge_simple_phoneFont200
chemin: Numéro de version de l'appli de test | test: C18t44NewsTest#theVersionIsTheSameEverywhere
corrige: V1-087 | gravité: moyen
corrige: C18-langues-01 | gravité: moyen
corrige: V1-198 | gravité: mineur
corrige: V1-250 | gravité: mineur
corrige: V1-224 | gravité: mineur
corrige: V1-236 | gravité: mineur
corrige: V1-088 | gravité: moyen
corrige: V1-211 | gravité: mineur

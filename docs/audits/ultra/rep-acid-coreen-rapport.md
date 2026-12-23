# REP-ACID-COREEN : rapport

Branche `eq/rep-acid-coreen`, code `b5ae2f16`, intégration `2ddcf969` fusionnée (`e4610225`). État : tenté.

## Le défaut
`Tour11SAcidHeaderTest#wholeWithThePhonesFontAt200` rouge : en coréen, police du téléphone à 200 %, « 베이스 라인 · 루트 도 » passe sur deux lignes. Rouge rejoué seul sur l'intégration `e8eed07a`, code intact.

## La cause
LP-74 a élargi le titre, mais l'erreur était dans l'en-tête d'Acid. L'écran compte la place prise à côté du titre pour choisir entre une ligne et la base dessous ; il comptait 56 dp, il en faut 59, et le rond du « ? » grandit avec la police du téléphone. Un titre un peu trop long était donc cru assez court.

## La correction
- `AcidScreen.kt` : la place est comptée juste (60 dp, plus ce dont le « ? » grandit). Quand le titre entier ne tient pas, la base passe dessous, comme avant.
- LP-74 gardé : `NoteNames.kt` et les catalogues ne sont pas touchés, aucun test modifié, aucun mot coupé.
- `garde-classes.txt` : `Tour11SAcidHeaderTest` ajouté.

## Rouge puis vert
- Rouge : le test existant, sur `e8eed07a` ; `468ec395` l'ajoute aux classes de garde.
- Vert : `b5ae2f16`.

## Mesures
- Balayage jetable (non commité) : 12 bases, toutes les langues, largeurs 320, 360 et 411 dp, police 100, 130, 150 et 200 %. Une ligne partout, sauf le cas ci-dessous. Avec une correction partielle (le « ? » seul), il trouvait encore des titres sur deux lignes dès 100 %, en turc et en anglais à 360 dp par exemple.
- Tests Acid (`*Acid*`, 206 tests, captures hors tour sautées) : verts, après la fusion. `RepAssistantTextsTest` : vert. `garde-transverse.sh` : 14 classes, 551 tests, vert, avant la fusion (qui n'apporte que des textes).
- `:project-model:test` entier : non joué, aucun catalogue touché.
- Écran entier regardé en coréen à 200 % et en français à 100 % : titre sur une ligne, bouton des notes et voisins en place.

## Ce qui n'est pas vert
- À 320 dp et 200 % seulement : « LIGNE DE BASSE » (fr), « LÍNEA DE BAJO » (es), « LINHA DE BAIXO » (pt-BR) et « LINEA DI BASSO » (it) restent sur deux lignes, même sans la base. Aucun mot coupé d'après le code. Ce cas ne dépend pas de la place comptée : d'après le code, il existait avant ce lot ; l'ancien code n'a pas été balayé. Le régler demande de toucher `SectionLabel`, hors liste.

tests: Tour11SAcidHeaderTest, *Acid*, RepAssistantTextsTest, scripts/bench/garde-transverse.sh
fichiers: app/src/main/java/com/pocketstudio/app/acid/AcidScreen.kt, scripts/bench/garde-classes.txt
chemin: Acid 303 | test: Tour11SAcidHeaderTest#wholeWithThePhonesFontAt200

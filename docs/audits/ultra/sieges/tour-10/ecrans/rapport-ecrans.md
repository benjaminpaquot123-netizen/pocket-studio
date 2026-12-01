# Tour 10 : revue des écrans (testeur écrans, sans siège IA)

**Code testé : `origin/ccr-80af1a1b-mn0wec`, sha `59b13ad4f32746ddb57375f2f50609c64d92e92d`.**

## Méthode

- Captures produites en local par `./gradlew :app:recordRoborazziDebug -Pshard.classes=<138 classes de captures>`. Aucune référence de `app/screenshots` n'est commitée : le dossier a été remis à l'identique après la revue.
- 942 captures relues en planches de 4, en six paquets. Chaque paquet a été relu par un lecteur séparé, avec la grille « œil neuf » (§12.11) et `docs/DESIGN.md` : principe 11 (voisins), raccord entre écrans, texte coupé, contraste, français, clair/sombre, petit et grand téléphone, langues longues.
  - racine A : 140 ;
  - racine B : 106 ;
  - langues + tailles : 97 ;
  - police à 130 % : 167 ;
  - tablettes : 228 ;
  - divers (nav, partage, tour6/7/9, brand, remix…) : 204.
- Tuto non noté (consigne).
- Langues présentes : ar, de, en, hi, ja, nl, pseudo, pseudo-rtl, tr, pt-BR. **Aucune capture en russe** : cette langue n'est pas couverte par le banc.
- Thème : l'appli n'a qu'un thème sombre (`Palettes.Studio`). Le « clair/sombre » se juge donc sur le contraste dans le sombre.
- Les rapports bruts des six lecteurs sont dans `annexes/` (chaque défaut y a sa capture et sa phrase d'acceptation). Ce fichier en est la synthèse : doublons fusionnés, trois faux défauts retirés après la critique à l'aveugle.
- Captures jointes : 12 PNG dans ce dossier, sans la pastille de retours.

## Critique à l'aveugle (5 défauts les plus graves au départ)

Un sous-agent neuf a repris les cinq défauts, rouvert les captures et le code des tests :

1. Bienvenue « blanc sur blanc » : **faux pour l'appli**. Le test (`BrandTest.kt:368`) ne pose aucun fond, donc le transparent est rendu en blanc. C'est un défaut du banc.
2. Mix simple tout blanc : **faux**, même cause (`Tour9MixCapturesTest.kt:62`). Défaut du banc.
3. Noms de packs « INSTRUMENT_BOIS » : **faux**, donnée de test (`ScreenshotTest.kt:1223` fait `id.uppercase()`). Défaut du banc.
4. Session à 130 % (« Cou… », « Ref… ») : **confirmé**, gravité ramenée à moyen (on devine encore la partie par sa couleur et sa position).
5. Partager, tablette A11 à 130 %, bouton « Modifier le morceau » coupé : **exagéré**. C'est le fondu de défilement voulu (`ShareSheet.kt`, `fadingVerticalEdges`). Mais rien ne dit qu'il y a un bouton plus bas : gardé en léger.

## Graves (7)

| # | Écran et capture | Ce qui cloche (écart avec le voisin) | Phrase d'acceptation |
|---|---|---|---|
| G-1 | Piste audio à 130 % (fr, nl) : `scale130_fr_audio_tracks.png` | « −50 / −5 / +5 / +50 » s'écrivent un caractère par ligne dans des boutons ronds déformés. Les deux du milieu n'ont pas la même hauteur que ceux des bords. | « En grande police, sous "Décaler la prise", je lis −50, −5, +5, +50 sur une ligne, dans quatre boutons de même taille. » |
| G-2 | Accueil en paysage (téléphone, tablette A11, A11 à 130 %) : `nav_land_launch.png` | La grande carte orange « Continuer » est vide : ni titre, ni nom du morceau, ni bouton. Ses voisines « Nouveau morceau » et « Mes projets » ont titre, texte et flèche. | « En paysage, la grande carte de l'accueil me dit quel morceau je reprends et je peux le rouvrir d'une touche. » |
| G-3 | Barre d'enregistrement à 130 % (fr, nl) : `scale130_fr_record_bar.png` | On lit « Enregist… » et « Garder ce que je vi… » : le bouton principal ne dit plus ce qu'il fait. | « En grande police, je lis en entier le bouton qui lance l'enregistrement et celui qui garde la prise. » |
| G-4 | Pads du Live à 130 % (fr, nl) : `scale130_fr_live_pads.png` | Mots cassés au milieu dans les boutons : « Génére/r », « De/l'appar/eil ». | « En grande police, aucun mot n'est coupé au milieu dans les boutons du Live. » |
| G-5 | Étiquettes d'aide à 130 % (fr, nl, simple et complet) : voir annexe 4 | Les étiquettes se chevauchent et couvrent les boutons qu'elles expliquent : l'aide devient illisible. | « Avec les étiquettes d'aide en grande police, chaque étiquette est lisible et ne couvre ni une autre étiquette ni son bouton. » |
| G-6 | Effets du mixeur : `mixer_effects.png` | Deux curseurs « Temps » sont dessinés l'un sur l'autre (quatre poignées), et la carte est coupée en bas. Les autres cartes d'effets n'ont qu'un curseur par réglage. | « Dans les effets d'une piste, chaque réglage a un seul curseur, et je vois la carte entière. » |
| G-7 | Remix, déposer une voix : `remix_voice_drop.png` | « Le morceau (120 BPM) suit le tempo du projet (174 BPM) » : c'est la voix déposée qui suit le morceau, pas l'inverse. Et « projet » au lieu de « morceau » (lexique). | « Quand je dépose une voix, la phrase me dit que ma voix se cale sur le tempo de mon morceau, avec les deux nombres justes. » |

## Moyens (32)

Une ligne par défaut, doublons regroupés. Le détail (captures, phrases d'acceptation) est dans l'annexe citée.

1. **Session à 130 %** : noms des parties coupés (« Cou… », « Ref… ») sur la liste des parties, la structure, la bande d'accords, le guide (fr, nl). `scale130_fr_session.png`. Acceptation : « En grande police, je lis le nom de chaque partie. » (annexe 4, G1)
2. **Vert utilisé pour « choisi » ou pour une action**, alors que `DESIGN.md` réserve le vert à « ça joue / bon niveau ». Puces choisies, boutons d'action, sur téléphone et tablette. (annexe 1 D03 à D07 ; annexe 2 B05, B13 ; annexe 5 T1, T4 à T7, T18)
3. **Troisième et quatrième accents** (jaune, violet, bleu) sur des boutons, au-delà des deux accents permis. (annexe 1 D08 ; annexe 2 B04, B06, B07 ; annexe 5 T2, T12 ; annexe 6 MISC-18)
4. **Lexique « projet »** au lieu de « morceau » dans des textes visibles. (B02, D14, MISC-08)
5. **Lexique « envoyer / exporter »** mélangé pour la même action. (MISC-09, B22)
6. **Rangées de puces coupées sans fondu ni « → n autres »** (principe 17), en taille normale. (D09, D10, B08, B09, MISC-13, MISC-14, annexe 3 D11)
7. **Rangées de puces coupées sans indice à 130 %** (effets, chance, rythme, MIDI). (annexe 4 L1, regroupé ici car il touche 10 écrans)
8. **« Chanson » non traduit dans le Live** (de, nl, tr…). `i18n_de_live_fx.png`. (annexe 3 D3)
9. **Mots anglais dans l'appli française ou mélangés** : « Solo on Batterie », noms de pads restés en anglais en hindi, « Kick importé ». (annexe 3 D2, D4, D5)
10. **Mot d'état de la liste de Session coupé dans toutes les langues**. `i18n_de_session.png`. (annexe 3 D1)
11. **Petit téléphone, pads du Live** : titre « F… » et « Défi » coupés. (annexe 3 S1)
12. **Très grand téléphone, pads du Live** : grande zone vide, la grille ne remplit pas l'écran. (annexe 3 S2)
13. **padlive_small** : grille serrée, libellés illisibles. (annexe 3 D12)
14. **Barres d'outils du piano roll à 130 %** : boutons coupés ou rétrécis. (annexe 4 M1)
15. **Barre des modes du Live à 130 %** (Effets, Grille, Rec, Notes) mal tenue. (annexe 4 M2)
16. **Mode Pro à 130 %** : badge « En ce mom… ». (annexe 4 M3)
17. **Cartes « Ta prise » à 130 %** : « Remettre en rythme » de tailles différentes d'une carte à l'autre (principe 11). (annexe 4 M4)
18. **Barre du bas en néerlandais à 130 %** : « Ongedaan maken » minuscule à côté de ses voisins. (annexe 4 M5)
19. **Écrans MIDI à 130 %** : « Réson… », « Envel… ». (annexe 4 M6)
20. **Acid 303 à 130 %** : en-tête sur trois lignes, rangées coupées sans indice. (annexe 4 M7)
21. **Bibliothèque des sons (nl) à 130 %** : mot cassé « Ingebouwd/e », dossier tronqué. (annexe 4 M8)
22. **Mixeur (nl) à 130 %** : « Automatiseren » rétréci à côté de « Wat speelt ». (annexe 4 M9)
23. **Prise de voix (nl) à 130 %** : « Geluidsbestand » minuscule à côté de « Nieuwe opname ». (annexe 4 M10)
24. **Live, pads avec tous les effets** : panneau trop chargé, curseurs serrés. (annexe 1 D11)
25. **Noms de morceaux et de sons tronqués** sans moyen de lire le nom entier. (annexe 1 D13)
26. **Anglais et jargon en mode Simple** (Hz, dB, « mes. », Acid 303 / « Acide »). (D15, D16, D17, D18, B14, B15, MISC-15)
27. **Liens nus** (adresse web brute) dans des textes. (D19, B16)
28. **Écran de coupe** (`cut_screen`) : poignées et texte serrés. (annexe 1 D20)
29. **Couleurs de piste incohérentes** entre la liste et l'éditeur. (annexe 2 B03)
30. **Feuilles et curseurs** : menu des triolets qui ne descend pas jusqu'en bas, curseur Plaits à trois poignées, boîte Remix sans marge. `live_remix_menu.png`. (annexe 2 B10, B11, B12)
31. **Divers « divers »** : MISC-04 (rétrogradé), MISC-05 à MISC-07, MISC-10 à MISC-12, MISC-16. (annexe 6)
32. **Tablettes** : T3, T8, T9 (place mal utilisée, cartes étirées). `tablet8_mixer.png`. (annexe 5)

## Légers (27)

1. Partager (tablette A11, 130 %, Pro) : le bouton « Modifier le morceau » est sous le fondu, sans indice qu'il y a plus bas. `partage_tabA11_130_loop_pro.png`.
2. à 11. Police à 130 % : L2 (« 50 % » sur deux lignes), L3 (texte sur un curseur), L4 (versions sur 4 à 5 lignes), L5 (sous-titres tronqués), L6 (« Changer le son » sur deux lignes), L7 (mixage batterie : « Charl »), L8 (« Trommelrand » rétréci), L9 (titre sur trois lignes en nl), L10 (bouton serré en nl). Voir annexe 4. (9 lignes)
12. à 21. Langues et tailles : S3, D6, D7, D8, D9, D10, D12, D13, R1, P1. Voir annexe 3. (10 lignes)
22. Racine A : D21 à D25 regroupés (alignements, marges). Annexe 1.
23. Racine B : B17 à B21 regroupés. Annexe 2.
24. Divers : MISC-17 et MISC-19 à MISC-24 regroupés. Annexe 6.
25. Tablettes : T10, T11, T13 à T17 regroupés. Annexe 5.
25. à 27. **Défauts du banc**, qui trompent la revue (à corriger dans les tests, pas dans l'appli) :
    - `BrandTest.kt:368` et `Tour9MixCapturesTest.kt:62` : captures sans fond, rendues en blanc ;
    - `ScreenshotTest.kt:1223` : noms de packs factices (« INSTRUMENT_BOIS ») ;
    - aucune capture en russe.

## Compteur

- Graves : **7**
- Moyens : **32**
- Légers : **27** (dont 3 défauts du banc)

## Ce qui n'est pas vert

- Le grand texte (130 %) casse encore de nombreux écrans : 5 graves sur 7 en viennent.
- L'accueil en paysage montre une carte vide.
- Le banc dessine trois écrans faux (fond blanc, noms factices) et n'a pas de russe : ces trous peuvent cacher de vrais défauts.

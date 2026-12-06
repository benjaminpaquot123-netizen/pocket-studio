# L30-TUTO-3 (correcteur) : rapport

Branche `eq/l30-tuto-3`, base `1bb7744e` (L30-TUTO-2).

## Corrigés (« tenté » jusqu'au constat d'un testeur)
- **SONS-63 (de)** : le tuto allemand dit « Akkordspur », « in enger Lage », plus de « Blatt » ni de « Tabelle », et les boutons sont cités avec leur verbe. Rouge `640b2ad3`, vert `d4c3715a` (7 fichiers `i18n/de/tuto*.json` ; `retro_techno/ref` raccourci pour tenir le budget Facile).
- **TUTOB-33 reste B (hi, t9-30 #20)** : le message « Partie « Intro » créée (copie du Groove) : sans … » ajoute « Dedans : … », la liste des instruments qui jouent vraiment dans l'Intro (phrase `Dedans : %s.` déjà traduite). Rouge `f526051c`, vert `c46cd5ab` (`TutoController.partMade`) ; `Tour6TutoPanelPartMadeTest` lit désormais la seule phrase « sans … ». Capture 360 dp à 100 % regardée en entier : message lu en entier, rien de coupé.

## Pas reproduits (test de rejeu gardé, vert)
- **SEA-44** : le « Bravo » de fin de chapitre se lit en entier (`L30Tuto3BravoItalianTest`, `0e042a03`).
- **TUTOB-37** : quitter le tuto au chapitre 7 le laisse « à reprendre », donc le Guide reste caché (réglé au tour 6, T13, dans AppRoot). Rejeu `L30Tuto3QuitKeepsOneGuideTest` (`f5b05e01`).

## Laissés (hors des fichiers du lot)
- **CMA-40 (tr)** : le Guide dit « Bir Acid 303 çizgisi üret » (`i18n/tr/guide.json`, carte Acid 303) alors que le bouton s'appelle « Bana bir çizgi yaz » (`i18n/tr/mode.json`, « Écris-moi une ligne »). Le texte n'est pas dans `tr/tuto*.json` : à corriger dans `tr/guide.json` (ou `mode.json`) par le lot qui tient ces fichiers.
- **TUTOB-33 reste A (pt-BR, t9-17 #170)** : « cordas que cantam » vient de l'étape `groove_hear` de `tutos/detroit.json` (texte fixe). Il faut soit modifier ce cours, soit une phrase neuve traduite dans les 14 langues (par exemple une `note` quand un rôle écouté manque dans la boucle). Les deux sont hors lot.

## Tests joués
- Ciblés, verts : L30Tuto3IntroSaysWhatPlaysTest, L30Tuto3QuitKeepsOneGuideTest, L30Tuto3BravoItalianTest, L30Tuto3GermanWordsTest, Tour6TutoPanelPartMadeTest, Tour7TutoPartMadeTest, Tour7TutoPartMadeSourceTest, Tour9L5bTutoWordsTest, Tour9L14TutoPanelTest, Tour9TutoPartMadeInItsLanguageTest, L30TutoPartSaysWhatPlaysTest, L29Tuto1TwoBassesTest, Tour6TutoOrderRaceTest, TutoLot5ControllerTest, Tour6TutoLooksTest, L30Tuto2DemoEndTest.
- TutoReadabilityBudgetTest et TutoLot4Test verts (aucune exception Facile à retirer, cliquet Pro inchangé).
- `:project-model:test` complet vert ; `scripts/bench/selftest.sh --cas` vert.

## Relecture neuve (sous-agent)
Rien de grave. partMade : « Dedans » liste bien le contenu de la nouvelle partie, jamais vide, phrase présente dans les 14 langues. JSON allemands : clés et marqueurs intacts. Mineurs notés : un même nom affiché pourrait sortir dans « sans » et « Dedans » (cas limite déjà là) ; la vérification du Clap du test Intro est faible. SEA-44 et TUTOB-37 restent « pas reproduits », pas « corrigés ».

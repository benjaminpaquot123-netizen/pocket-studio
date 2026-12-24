# Relecture neuve : lot C18T-38

relu : 7b89925f85bb534c705fc060ab3d92a6631268e8

## Relecture à la porte du paquet 50

Lecture seule, tête 7b89925f85, contre la tête du paquet 78bd264476. Aucun test ni compilation joué, aucune capture regardée.

- Fusion : refaite à blanc ; seule différence, le retrait des marqueurs de conflit. Les 14 langues ont les mêmes 2 clés du lot, JSON valides, aucune clé perdue ni en double.
- Code : le paquet n'a touché ni `LiveScreen.kt` ni `LiveAcid.kt` ; les fonctions et imports appelés existent. Rien dans le thread audio.
- Depuis l'ancienne relecture (e5ec6229), hors fusion : seul son texte a été ajouté. « fichiers » est exact pour le code et les tests ; les docs n'y sont pas citées.
- Dépôt public : ni secret, ni audio, ni nom interdit, ni lien symbolique.
- À corriger au paquet : la clé « Basse arrêtée : relance-la depuis la colonne Acide. » reste dans `song.json` (14 langues) sans plus servir, à cause de ce lot ; elle compte dans le rouge connu `I18nCatalogTest#noTranslationIsLeftUnused`.
- Gêne : panneau ouvert, « Cases » et « Lancer à » se cachent quand la hauteur manque, et « Cases » à tort sur un écran large et bas ; replier les rend.
- Gêne : changer de mode depuis le Live ne vide pas le fil du Retour (limite déclarée au rapport).
- Détail : Retour pendant l'enregistrement d'une case quitte le Live (ancien, prise gardée) ; fondu de défilement plus discret.

## Relecture d'avant l'absorption
relu alors sur e5ec6229c0ff71f0a72396b47c5a0e43f5110734

Lecture seule : je n'ai lancé ni test ni Gradle. Les hauteurs citées sont calculées à partir du code, sauf mention « mesuré par l'équipe ».

## Ce qui a été relu

- Base : `eq/base-c18t` = `ddcdae6119ab8c917058e1a718a624fdfd34ed0f`. Le lot lui-même va de `37ee4550` à `e5ec6229`, relu en sept passes (têtes `380741885`, `9e9fc29e`, `ffe807f1`, `815c2cd1`, `5d2a53aa`, `5acc5cb7`, `e5ec6229`).
- Code : `LiveScreen.kt` et `LiveAcid.kt` (dossier `app/src/main/java/com/pocketstudio/app/live/`), sur leurs différences et le code voisin utile.
- Tests : les sept classes `C18t38…Test` et le test remplacé de `LiveScreenTest`.
- Textes : `c18t_38.json` dans les 14 langues, `docs/decisions/c18t-38.md`, `docs/audits/ultra/c18t-38-rapport.md`.
- Dernier passage, `5acc5cb7..e5ec6229` : un test, la note et le rapport ; aucun code de l'appli.
- Non relu ici, car venu d'ailleurs entre la base et `37ee4550` : `d35ef710` (zones de textes vides) et la fusion de `ccr-80af1a1b-mn0wec` (`PadLiveScreen.kt`, `CLAUDE.md`, `docs/REGLES-CHEF.md`, documents). `PadLiveScreen.kt` a sa propre relecture : `rep-t17-padlive-2-relecture.md`.

## Les treize défauts

À la lecture, le code tient les treize phrases d'acceptation : C18-live-36, 37, 40, 41, 44, 45, 46, 113, V1-009, V1-100, V1-136, V1-189 et V1-227. Leur état reste « tenté » tant qu'un testeur neuf ne les a pas constatés.

Aucun fichier hors sujet dans le lot. Le seul test ancien changé, `fullScreenFoldsThePanelAndATabOpensItAgain`, est remplacé en citant la phrase de V1-227.

## Constats des passes précédentes, réglés

- V1-136, clavier 303 muet sans piste : constat faux de ma part, retiré. Un projet a toujours sa piste 0 (`Tracks.kt:87`).
- V1-009 : la bulle poussait des rangées hors de l'écran à 360 × 780. Corrigé, avec un test.
- V1-100 : la rangée F disparaissait dans les langues où la ligne du haut prend deux lignes, puis aussi avec un morceau. Corrigé, avec des tests dans les 14 langues.
- « Lancer à » disparaissait sous le doigt en passant de 1 à 2 mesures (mesuré par l'équipe). Corrigé à la taille normale, avec `launchAtStaysWhateverItsValue`. Ce test fixe maintenant les quatre langues où la ligne attend, et exige que « Cases » soit cachée à 360 × 780 avec un morceau.

## Constats restants

1. Mineur, `LiveScreen.kt:548` : sur un écran large et bas (600 × 800 avec un morceau), « Cases » se cache alors qu'elle tiendrait. Écrit dans la note. Replier le panneau la rend.
2. Mineur, `LiveScreen.kt:547` : en gros caractères, un réglage de « Lancer à » aux mots plus longs peut encore cacher la ligne. Écrit dans la note. Replier le panneau la rend.
3. Mineur, `LiveScreen.kt:554` : à la taille normale sans morceau, passer de 1 à 2 mesures peut envoyer « Cases » à la ligne ; la grille et le panneau bougent d'environ 50 dp. Rien ne disparaît.
4. Mineur, supposé, `LiveScreen.kt:548` : si les barres du téléphone prennent environ 48 dp, « Cases » se cacherait aussi en français sans morceau vers 360 × 800.
5. Mineur, `LiveScreen.kt`, geste Retour : pendant qu'une case enregistre, Retour quitte le Live. Comportement ancien ; ce qui a été joué est gardé. Écrit au rapport.
6. Mineur, `AppRoot.kt` (hors du lot) : changer de mode depuis le Live ne vide pas le fil du Retour. Écrit dans la note et au rapport.
7. Mineur, `song.json` dans les 14 langues (hors de la liste du lot) : la clé « Basse arrêtée : relance-la depuis la colonne Acide. » n'est plus utilisée, à cause de ce lot. Elle fait partie des 8 qui laissent `I18nCatalogTest#noTranslationIsLeftUnused` rouge ; à retirer par qui tient ce fichier.
8. Mineur, `LiveAcid.kt:86` : le fondu de 6 dp rend le signe « ça défile » plus discret. Écrit au rapport.
9. Mineur, tests manquants : le retour de « Cases » quand on replie à 360 × 780 avec un morceau (seul 360 × 640 est joué), l'écran large du constat 1, un défilement parti d'un bouton de rangée ou d'un ■, et V1-136 en mode Simple.
10. Mineur, `c18t-38-rapport.md` : il ne cite ni les 45 tests C18t38 rejoués sur le dernier test, ni les captures françaises refaites sur le code final.

## Ce que je n'ai pas pu vérifier

- Les résultats des tests, que je tiens de l'équipe. Sur `5acc5cb7` : garde transverse, 754 tests, rouges seulement pour les clés orphelines et `Tour8KeyboardBigFontTest#phone360At200` (donné comme hérité) ; 1714 tests Live et CaptureMatrix, 0 rouge. Avec le dernier test : 45 tests C18t38, 0 rouge.
- Le self-test, encore en cours au moment de cette relecture.
- Le rendu réel : je n'ai regardé aucune capture. L'équipe dit avoir refait et regardé les françaises à 360 × 780 sur le code final ; tablette, couché et autres langues ne sont pas cités.
- La liste des quatre langues où « La prise » prend deux lignes, établie par le test de l'équipe.
- L'effet des barres du téléphone sur un vrai appareil (constat 4).
- Retour pendant l'édition d'un pad.

Verdict d'alors : 0 bloquant, 0 grave

Verdict : 0 bloquant, 0 grave

relu : 17b4f16eb3d739e6068db63c4a1e14ca6d0ef18b

Avant le relais du paquet 54, le lot seul avait été relu sur 44e579d2a7a3bbcb7c7dfd5e1ca691ffc0b36868.

# Relecture neuve du lot T18-13

Trois passes, code lu sans lancer aucun test : 43f875a16c, 86c47ddae9, puis 44e579d2a7. Après 43f875a16c, seuls `docs/decisions/t18-13.md` et `docs/audits/ultra/t18-13-rapport.md` ont changé.
Chemins abrégés : `ui/`, `padlive/`, `live/`, `rhythm/`, `session/` sont sous `app/src/main/java/com/pocketstudio/app/`.

## Ce qui tient
- V2-093 : fermer, retour système, bouton Défi, ←, « Briques », voix et « Découper » rendent tous le tempo ; un tempo changé ailleurs entre-temps est gardé. Test probant.
- V1-049 et V2-022, dits déjà faits : les tests existent et suivent les phrases, y compris « pendant la préparation ». Leur couleur vient du rapport.
- V2-144 : `onPadOf` garde le volume et le « Coup » pour un son choisi, un pad de batterie et une pièce de l'atelier. Test probant ; `aLoopPadStillTakesALoop` est une simple non-régression.
- V2-091 : le pad de retour est posé dans le même geste que l'ouverture du choix ; un pad vide n'ouvre pas de feuille (testé).
- V2-047 : quitter le Live par un onglet ou par retour ferme le panneau. Les deux sorties sont testées.
- V2-118 : lever du doigt, double toucher, « Tout remettre » sous le doigt et page quittée doigt posé sont corrects. Test probant.
- V2-117 : la portée est écrite au-dessus des deux pavés et dite par TalkBack. Test probant.
- Fusion : aucun fichier commun aux deux côtés. Les 13 commits propres du lot touchent 15 fichiers, tous dans la liste du rapport ; aucun ne touche `CutScreen.kt` ni `engine/`.
- Rapport contre code : 13 tests T1813 existent bien ; `MacroKnobs` n'a pas de paramètre `defaults` ; les 14 `t18_13.json` sont vides ; le rouge L22PadLiveTempoTest figure déjà au rapport du lot C18T-57B. Les nombres de tests, les captures et le pré-vol n'ont pas été rejoués ni regardés.

## Constats
1. Retiré (était moyen), `ui/AppRootLiveOpen.kt:59`, passage Morceau → Live. Le rapport a raison, aucun geste trouvé n'y mène :
   - `SessionScreen.kt:289` ne montre la carte des pads que si `!arrangeOnly && !simple`. Son seul appel (`ui/AppRootTabMorceau.kt:153-157`) passe `arrangeOnly = !simpleView` et `simple = simpleView` : l'un des deux est toujours vrai, y compris à côté de la découpe dans Remix.
   - Le plein écran des pads ne s'ouvre que depuis la carte du Live ; « Régler » y ouvre donc le panneau dans le Live, et le quitter le ferme.
   - `padToSee()` (`ui/AppRootTabMorceau.kt:243`, `ui/AppRootTabRemix.kt:189`) pose le panneau et ouvre le Live dans le même geste, une seule fois ; rendu null, il ne trouve pas d'ancien panneau.
2. Réglé (était mineur), `docs/decisions/t18-13.md:6` et limites du rapport : les textes disent maintenant qu'une pièce posée se sert du panneau pour amener la page des pads ; le rapport ajoute que la page le referme aussitôt et laisse le pad choisi. Conforme à `session/LivePadsCard.kt:140-147`.
3. Mineur, `padlive/PadLiveScreen.kt:988` et 795. Défi ralenti de 113 à 103, puis − du tempo général : le morceau reste à 102 après la fermeture. Conforme à la décision, écrit dans les limites.
4. Mineur, accès non confirmé, `ui/AppRootProjects.kt:107-131`. Changer de projet enregistre sans rendre le tempo du défi. Aucun geste trouvé qui y mène depuis Pad Live sans passer par ←, qui rend le tempo. Écrit dans les limites, conséquence comprise.
5. Mineur, `rhythm/RvmStemBoard.kt:175`. Une boucle de l'atelier posée sur un pad en « Coup » devient un « Coup », sans un mot. Conforme à la phrase ; l'absence de test sur ce chemin est maintenant écrite dans les limites.
6. Mineur, `live/LiveFx.kt:388`. Cadenas ouvert, « Deux touchers : comme au mix » ne s'affiche plus alors que le geste marche encore ; un réglage posé cadenas fermé reste après l'avoir rouvert. Tout est maintenant écrit dans les limites.
7. Réglé : la phrase du rapport sur `t18_13.json` est maintenant exacte.

Non vérifié : si la feuille rouverte par V2-091 couvre le message qui dit sur quel pad le son est posé. Écrit dans les limites du rapport.

## Fusion de relais du paquet 54, relue par un relecteur neuf

### t18-13 (contient c18t-57b) : relecture de la fusion posée sur rep-restes-fil

Tête lue : `17b4f16eb3` (parents `eda73f2c51`, `e15cff8aee`).

Lu et vu :
- Fusion sans conflit résolu à la main (remerge-diff vide). Tous les fichiers de code changés des deux côtés sont identiques au lot, sauf `journey/C18t24ParcoursTest.kt`, identique à la pile : aucun fichier mélangé.
- Après la relecture d'origine (`44e579d2a7`), un seul commit de texte.
- Code du lot lu en entier : LiveFx, Challenge, PadLiveScreen, PadModes, AppRoot* du Live, LivePads, GenerateViewModel, RemixScreen et les Rvm* de c18t-57b.
- Toutes les sorties de Pad Live rendent le tempo du défi : `AppRootNotices.kt:532`, `AppRootPadLiveOpen.kt:55`, `AppRootPadLivePage.kt:52` et `:65`.
- Interaction avec `RvmStemSolo.kt:16` de la pile : `remixPastEnd` et `sayRemixPastEnd` (`RvmRemixPastEnd.kt:22` et `:31`) gardent la même forme ; le message part tout seul quand la chanson finit à temps.
- `LivePads.onPadOf` garde « Coup » ; son appel de `RvmStemBoard.kt:175` reste juste.
- JSON valides, les 9 textes ajoutés présents dans les 14 langues ; aucun lien symbolique, audio, secret ni titre de chanson.
- Lignes « fichiers: » des deux rapports (c18t-57b et t18-13) comparées à l’apport net : vraies pour le code.

Constats :
- mineur, à confirmer, déjà sur l'origine : `C18t91bLimitsTest.kt:188` place le départ à la mesure 500 ; `RvmRemixPastEnd.kt:44` le ramène à la dernière mesure si durée et tempo sont connus. Le test resterait vert sans plus tester « après la fin ».
- mineur, déjà sur l'origine : le tempo d'un défi est écrit dans le projet (`Challenge.kt`) ; si l'appli est tuée pendant le défi, le morceau pourrait garder ce tempo.
- mineur, texte seul : tous les fichiers de code et de test sont déclarés (les 14 JSON par leur dossier) ; seuls manquent des textes, dont `docs/decisions/c18t-57b.md`.

Pas vérifié : aucun test joué par moi, aucune compilation, rien vu sur un écran.

Verdict : 0 bloquant, 0 grave

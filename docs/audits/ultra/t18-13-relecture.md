relu : 44e579d2a7a3bbcb7c7dfd5e1ca691ffc0b36868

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

Verdict : 0 bloquant, 0 grave

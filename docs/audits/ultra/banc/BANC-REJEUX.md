# BANC-REJEUX : 8 rejeux rouges sur 13 (2026-12-14)

Base : `d7cd66670` (intégration `ccr-80af1a1b-mn0wec`). L'appli n'a pas bougé depuis le paquet 19 (`42bf42ab`).

## Rouge (rejeu des 8 sur la base)

`scripts/bench/rejeu-defauts.sh` sur les 8 ids : les 8 échouent.

| id | où ça casse |
|---|---|
| t4-26-prise-clavier | pas 23 : `wizard_create` introuvable, l'écran dit « Étape 10 sur 11 » |
| t6-ec17-un-bout-courbe | pas 17 : `cut_song_*` refusé, « aucun point visible » (carte au-dessus de la zone vue) |
| t6-ga14-phrases-batterie | oracle « (Davul · 16 pad) » absent après « Vokali cümlelere böl » |
| t6-ha19-cases-panneau | pas 6 : `tuto_next_big` introuvable, l'écran montre « Suivant → » (`tuto_next`) |
| t9-75-kit | pas 4 : `tuto_next_big` introuvable, même écran |
| t9-d13-volume-cible-id | oracle « Klub · −8 LUFS » absent ; l'écran dit « Klub · −7 LUFS » |
| t9-d13-volume-cible-nl | oracle « Auto (stijl) · −9 LUFS » absent ; l'écran dit « Auto (Boom bap) · −10 LUFS » |
| t9-s17-glisse-pointille | le glissé 145,584 → 200,584 ne touche plus la grille ; le bouton dit « Faltam tocar 10 notas pontilhadas » |

## Causes et actions

| id | cause | commit | action |
|---|---|---|---|
| t4-26-prise-clavier | rejeu périmé : le pas 14 (« retour ») ferme désormais l'assistant (DIALOG-114) ; au pas 27, la liste des sons s'ouvre sur la famille de la piste (SONS-47), le son visé est `plaits_sounds_5` | `44488e404`, `a1594e2f0` | cmd-14 → `attends 1` (le chemin change : plus de « retour », l'assistant se ferme seul), cmd-27 → `touche plaits_sounds_5` ; oracle inchangé |
| t6-ec17-un-bout-courbe | **défaut de l'appli** : après la séparation, la carte de la chanson cache son « Découper ce que je veux » (le bouton va à la rangée du pouce, `cutAtThumb`), mais la rangée du pouce n'est pas à l'écran : ni « Cortar o que eu quiser » ni « Escolher uma música », ni en haut de la page (écran 16) ni après un défilement jusqu'au bout (écran 18, glissé 294,850 → 294,250) ; `touche cut_song_*` ne trouve que le texte d'aide `cut_song_hint_*` (REFUS « aucun point touchable ») | `03c680ad0`/`ebcd1fa2c` (DIALOG-57, pas 9 périmé), puis F53-C/SONS-60 (`RemixScreen.kt:305-330`) | cmd-9 → `attends 1` (le téléchargement ouvre seul le choix du morceau) ; le geste couper reste celui d'origine ; rejeu **rouge**, défaut à trier (pt-BR, police 130 %, phone360) |
| t6-ga14-phrases-batterie | rejeu périmé : le téléchargement ouvre seul le choix du morceau (DIALOG-57) ; le message de fin dit « Sesler › Davul'da çal. » (SONS-57) | `03c680ad0`/`ebcd1fa2c`, `cbcd24247` | cmd-5 → `attends 1`, cmd-16..18 attendent puis font défiler ; oracle sur le nouveau message, même promesse (les phrases vont à la batterie) |
| t6-ha19-cases-panneau | rejeu périmé : le gros « Suivant » du tuto a pour tag `tuto_next` (TUTOA-32) | `62f5c9a23` | cmd-6 → `touche tuto_next` |
| t9-75-kit | rejeu périmé : même renommage ; puis **défaut du banc** : `PackStore` copie les sons par défaut des styles une fois par JVM (drapeau statique `defaultsChecked`), seul le premier siège de chaque JVM de test les a (un siège = une classe, jusqu'à 4 JVM par lot : `maxParallelForks = 4`) ; premier de sa JVM, le kit UK Garage se met tout seul et la carte « tuto_kit_download » n'est jamais là (rouge : rejoué seul, divergé au pas 3) | `62f5c9a23`, `d79007d81` (SONS-D-OFFICE) | cmd-4 → `touche tuto_next` ; `rejeu-defauts.sh` joue les rejeux avec `-Pdefault.sounds=0` (tous les sièges pareils) : vert seul et dans les 13 |
| t9-d13-volume-cible-id | rejeu périmé : la sonie cible dépend du style (Klub −7 LUFS) | `a13659ecf` | oracle « Klub · −7 LUFS » (même promesse : la cible s'affiche, traduite) |
| t9-d13-volume-cible-nl | rejeu périmé : même changement, « Auto (Boom bap) · −10 LUFS » | `a13659ecf` | oracle mis à jour |
| t9-s17-glisse-pointille | **défaut de l'appli** : au chapitre 5 (detroit, étape `lead_do`, pt-BR, Pro, police 130 %, phone360), le rouleau ne montre que Fá4 à Sol♯3 (rangées de ~9 px, y 578-655) ; les notes en pointillé (La4, Do5, Mi5) restent au-dessus, hors de vue ; toucher la ligne `tuto_notes_left` ne les amène pas (écrans 4 et 5 identiques, empreinte `6ae1e03f88`), contrairement à `PianoRoll.kt:991-1043` (TutoRollHint.brought) ; un glissé vertical pose une note au lieu de défiler | `ebf1729c1` (SYNTH-1), `256c3d3c8` (TUTOB-47), `826144c60` (TUTOB-25) | rejeu inchangé (identique à `d7cd66670`) ; **rouge**, défaut à trier |

Un défaut du banc corrigé (t9-75-kit, ci-dessus). Limite connue, provisoire (2026-12-14) : `-Pdefault.sounds=0` joue les 13 rejeux sans les sons par défaut, un état qu'aucun téléphone n'a depuis `d79007d81`. Avant, jusqu'à 4 sièges sur 6 les avaient (le premier de chaque JVM), selon l'ordre des JVM : la correction rend l'état stable et égal pour tous, mais plus loin du téléphone pour les écrans qui dépendent des sons offerts. Elle tombe quand `HumanTester.kt` remet les sons à chaque siège (ci-dessous) ; t9-75-kit devra alors partir d'un style sans kit offert ou viser la carte « kit offert ». À proposer au chef : la vraie racine est dans `HumanTester.kt` (remettre `PackStore.resetDefaults` à chaque siège, pour jouer les sièges avec les sons par défaut comme un téléphone). Une autre faiblesse vue, hors de ce lot (`HumanTester.kt`, interdit) : `touche préfixe*` prend le premier nœud du préfixe même s'il ne se touche pas (ec17 : le texte d'aide avant le bouton) ; à proposer au chef.

Vert final : `rejeu-defauts.sh` sur les 13 dossiers (la fiche disait 15 ; le dossier en compte 13) : 11 oracles tenus.

Ce qui n'est pas vert : ec17 et s17 (défauts de l'appli, prouvés ci-dessus).

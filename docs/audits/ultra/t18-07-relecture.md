# Relecture neuve : lot T18-07

relu : 737416a10bb28e868fdd57d77710e968ae394cb3

Avant le relais du paquet 54, le lot seul avait été relu sur d52b1f520aa5fbd257b4cdf005e2d3fb51b5b2a0.

Relu en trois passes par un agent neuf qui n'a pas écrit le code : `416929e213..1ec360fa85`, puis les réparations `1ec360fa85..ac98b21158`, puis les textes `ac98b21158..d52b1f520a`, et le code autour.
Lecture seule : aucun test, compilation ni capture lancé. Les « vert » du rapport ne sont pas rejoués ici.

Abréviation : `app/…` = `app/src/main/java/com/pocketstudio/app/…`.

## Constats

1. **Grave (V2-011)**, **corrigé** : une prise de pads mise « dans une brique » recevait « Cette case ne peut pas garder ce son… » alors qu'aucune case n'était touchée (`app/rhythm/RvmLiveCells.kt`, clé factice `audio(-1)` de `app/padlive/PlayedTake.kt:476`). Rouge `039dc5f512`, vert `3de4736f71`.
2. **Moyen, ouvert, limite écrite (V2-036)** : l'écran ne nomme pas la partie que ● va jouer quand le panneau est ouvert avec un morceau vide ou téléphone couché, sur un petit écran à grandes lettres (morceau vide ou couché), ou tant que la ligne « Morceau écrit » est là (TalkBack se tait aussi dans ce dernier cas, `app/live/LiveScreen.kt:936-941`). Le rapport dit « en partie » ; son « outils repliés seulement » est approximatif : debout, panneau ouvert et morceau écrit, la ligne s'affiche.
3. **Mineur, réparé (V2-049)** : des réglages de pad repliés mangeaient un retour sans rien montrer. Rouge `e8de155179`, vert `8ee0b3261d`. Le cas de l'autre onglet tient à la même condition, sans test.
4. **Mineur, réparé (V2-080)** : « Le morceau est fini » se disait sans morceau. Rouge `d8b495a636`, vert `5929cadc27`. Reste : une boucle qui attend encore sa ligne compte comme sonnante.
5. **Mineur, limite écrite (V2-083)** : annulée pendant que la piste des pads s'écrit, la prise ne nomme pas ses pads.
6. **Mineur, limite écrite (V2-005)** : pas de ligne « Annuler » pendant une prise ; le test lit le modèle de l'écran, pas la ligne dessinée.
7. **Mineur, limite écrite (V2-011)** : deux colonnes de même nom ne se distinguent pas dans le mot.
8. **Mineur, limite écrite** : l'allemand « ● ab %s » veut dire « à partir de A », faute de largeur (non vérifié par la relecture).
9. **Mineur, réglé** : quatre phrases inexactes des décisions et du rapport, corrigées dans `d52b1f520a`.

Déjà là avant le lot, non compté : quitter le Live avec des réglages de pad repliés les rouvre au retour (`app/ui/AppRoot.kt:1980`, `closeLive`).

## Vérifié sans constat

- V2-080 : l'état des boucles est encore lisible quand `songEnded()` le lit ; elles s'arrêtent bien ensuite.
- V2-083 : une prise en « Nouvelle version » n'annonce jamais d'anciens pads comme effacés.
- V2-035 : l'attente se voit jusqu'à l'arrêt, le ■ d'une seule piste ne l'allume pas.
- V2-012 : le défilement se refait quand la taille change. V2-037 : le nom tient sur deux lignes, d'après les calculs de place.
- V2-049 : ordre des retours (menus, copie, panneau) ; tablette cohérente.
- Lot 89 : `restoreSongVersion` n'est appelé que par `restoreSongVersionOrSay`.
- Textes : 8 phrases dans 14 langues, `%s` gardés, rien en dur. Aucun ancien test modifié.
- Dépôt public : aucun secret, nom de pack ni nom de modèle dans les commits.

## Fusion de relais du paquet 54, relue par un relecteur neuf

### Relecture d'empilement t18-07, tête 737416a10b (fusion 02d6b3f3f1 = d035aae3b6 + 85df435fd8)
Lu et vu :
- `git show --remerge-diff 02d6b3f3f1` : vide, fusion automatique sans retouche à la main.
- Aucun fichier de code du lot changé aussi par le dessous ; aucun fichier commun avec p-04 ni p-01 hors catalogues.
- `LiveScreen.kt:917` `RecordButton(take, record)` garde sa signature : l'appel d'`AppRootPadLive.kt` reste juste ; la version à trois paramètres (`:928`) est privée et ne se confond pas.
- `LiveScreen.kt:436-456` Retour (menu, copie, réglages du pad, panneau), `:920` `recordPlays`, `:1024` `takeUndoWords`, `:1424` et `:2259` hauteur couchée, `:1972` `stopsAll` : lus, cohérents.
- `RvmLiveCells.kt:139` `sayWhereItLanded`, appelé en `:133`, `:245`, `:304` ; `clearCellBody` dit « Fait : case vidée » par `sayDone` (`RvmUndoDone.kt:14`), avec l'étape d'annulation lue avant l'édition.
- `RvmStage.kt:249` `songEnded` : lit les boucles des pads avant l'arrêt et ne remplace pas un message que l'arrêt vient de poser. Appelé en `RvmStage.kt:214` et `RvmWholeSong.kt:70`.
- Autres tests qui appellent `clearCell` : `C18t13LiveNoteTenueTest.kt`, `C18t22LiveGridTest.kt:56`, `RepV1WholeSongCellTest.kt:343`, `DeleteEverywhereTest.kt:176` (repérés, leurs attentes non relues).
- i18n : +8 clés / -1 dans les 14 langues, JSON valides, aucun doublon ; la phrase retirée n'est plus appelée.
- Commit docs 737416a10b : 4 lignes du rapport, aucun code ; la liste « fichiers: » est juste. Ni lien symbolique ni audio ajouté.
Constats : aucun.
Pas vérifié : aucun test joué par moi, aucune compilation ; écran couché et grande police non regardés.

Verdict : 0 bloquant, 0 grave

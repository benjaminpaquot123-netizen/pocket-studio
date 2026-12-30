# Relecture neuve : lot T18-07

relu : d52b1f520aa5fbd257b4cdf005e2d3fb51b5b2a0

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

Verdict : 0 bloquant, 0 grave

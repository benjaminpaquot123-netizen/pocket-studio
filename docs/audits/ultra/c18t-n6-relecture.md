# C18T-N6 : relecture neuve

relu : 014f530ac5e8dca70c78fe02bde1924a2545e390

Code : identique à 5e4309a7c (seul le rapport est ajouté depuis). La fusion de relais de 68 et 69 est relue ci-dessous ; le reste l'a été sur 95921bbd6 (code 09b741f6, base 7052ecbb).

## Fusion de relais (68, 69), deux relecteurs neufs

Lecture seule, rien joué par eux. Vérifié : les corrections des trois lots sont gardées, aucun ancien test affaibli, les tests neufs prouvent ce qu'ils annoncent.
- Premier passage, sur bb25a5b9e : 0 bloquant, 0 grave, 2 moyens nés de la rencontre. Le premier (partie déplacée ensuite) est corrigé dans 5e4309a7c, avec un test rouge avant.
- Second passage, sur 5e4309a7c : 0 bloquant, 0 grave, 1 moyen, 1 mineur, tous deux seulement lus et écrits dans le rapport.
- Moyen, `PartIntents.kt:465` : la copie posée dans une brique vide placée avant l'original n'est pas reconnue (ancienne case Remix encore jouée, ou second fill proposé).
- Mineur, même ligne : « Drop » nommée à la main après « Drop 2 », avec un son identique, passe pour sa variante.

## Méthode

Lecture seule du diff complet (hors docs/, sauf docs/decisions/c18t-46.md) et des appelants. Rien compilé, aucun test ni script joué : « le test prouve » veut dire « le code du test, à la lecture, vérifie ».

## Phrases d'acceptation

1. V1-147, « Dans le morceau » demande où : tenue. Découpe (`CutScreen.kt:1259`) et planche (`StemBoardScreen.kt:836`) ouvrent `SongPlaceDialog` avant tout envoi ; « Annuler » n'envoie rien. L'atelier choisissait déjà une partie (`WorkshopDock.kt:153`). Tous les scénarios du banc qui touchent `cut_to_track` font le geste de plus.
2. Aucune ancienne case marquée en lecture : tenue pour le changement (`LiveRemixCells.kt:192`, `songHearing`), avec la limite du constat 1. Pour l'arrêt : tenue à la lecture (`LiveScreen.kt:1525` exige `ui.playing`), sans test neuf.
3. Message d'échec lu par TalkBack : tenue dans le code (zones toujours composées, 1 px mesuré). La voix réelle n'est pas prouvée : à écouter sur téléphone.
4. « Fill à la fin » : tenue dans les cas écrits et testés ; limites au constat 2.
5. Fermeture de la bibliothèque : tenue pour les cas testés ; écriture sur Dispatchers.IO. Le trou vu sur f7753f93 (« Ce changement n'a pas pu être gardé » effacé sans être vu) est réglé dans 09b741f6, avec un test. Limite au constat 3.
6. Accord de la recherche : tenue. Les 14 traductions relues à côté de « ouvert » et « fermé » ; polonais « Pole … otwarte / zamknięte » accordé.

## Fichiers et secrets

Vérifié : aucun fichier interdit touché, pas de moteur C++, aucun audio, secret, nom de vendeur ni nom de version de modèle d'IA. Les commits portent « Co-Authored-By: Claude » et le lien de session. Aucun `@Ignore` ajouté, aucun test affaibli vu. 14 fichiers c18t_46.json : 6 clés chacun, paramètres présents.

## Vérifications du rapport

Relu une fois commité.
- Vérifié dans git et le code : branches et fusions citées présentes, aucun commit manquant de `eq/base-c18t` ni de l'intégration (références locales), `C18t46SongPlaceTest` identique à la version retirée, 15 cas d'appli et 5 du modèle au commit rouge, 4 témoins et 1, zones `c18t_01` à `c18t_91` une fois chacune, aucun ancien test modifié.
- Les 13 lignes « chemin » nomment des méthodes qui existent. Aucun secret. La liste « fichiers » couvre tout le diff hors docs/ (exempté par `pre-vol.sh:431`).
- Les erreurs signalées avant le commit sont corrigées : « seule `troubleRead` change », et les limites des constats 1 et 2 sont dans « À savoir ».
- Garde transverse, recoupée avec son journal : 48 classes, 757 tests, verte ; le script sort pourtant en code 1 à cause de sa part langues. Le résultat JUnit de la copie de travail (09b741f6) le confirme : seul `I18nCatalogTest` a un rouge (10 clés, 1 échec sur 13), `KoreanRegisterTest` est vert.
- Self-test, recoupé avec son journal et son résumé : 401 verts, 0 rouge, 0 en quarantaine, 168 sautés, sortie 0 ; copie de travail à 09b741f6.
- Non vérifié : les autres résultats de tests, l'origine héritée des rouges et les captures. Je n'ai rien joué.

## Constats

Tous vus dans le code, aucun rejoué.

1. Moyen. `live/LiveRemixCells.kt:227` : `songHearing` ne corrige rien si la brique a déjà une case. Scénario : un projet enregistré avant ce lot, « Drop 2 » a sa case mais le morceau joue encore celle de « Drop » ; changer la case de « Drop 2 » laisse l'ancienne jouer et marquée. Le test `controlAnotherPassageInTheSameCellMovesNothing` impose ce choix. Limite telle que je la vois : le lot empêche l'état fautif de naître à la première case, il ne répare pas les projets qui l'ont déjà ; le rapport le dit. À l'inverse, un passage de « Drop » lancé exprès sur « Drop 2 » dans une prise est remplacé à la première case.
2. Mineur. `PartIntents.kt:251-266` : la parenté se devine par le nom et un son commun. Scénario : le fill resté est celui de « Drop 1 », « Drop 2 » partage un pad avec lui : bouton encore grisé. Variation renommée ou toute réécrite : second fill proposé.
3. Mineur. `library/MySoundLibrary.kt:179`, `troubleNotice` : `shown` est posé pendant la composition, donc avant l'affichage réel ; effet de bord dans une fonction de texte.
4. Mineur. `remix/PadPick.kt:280-282` : « Là où joue le morceau » est figé à l'ouverture. Scénario : ouvrir, écouter quatre mesures, toucher : le bout se pose quatre mesures plus tôt. Le choix en attente est un `remember` : il se perd si Android recrée l'écran (taille de texte du système changée), pas à la rotation (`AndroidManifest.xml:54`).
5. Mineur. `remix/PadPick.kt:285` : « Où le poser ? » au singulier avec plusieurs bouts cochés.
6. Mineur (preuve). `C18t46SongPlaceTest` emploie une fausse planche avec parties. Pas de test neuf pour le vrai routeur derrière la question, le morceau sans partie, « Là où joue le morceau », ni plusieurs bouts posés à une partie (`StemBoardRouter.kt:830`). Des tests anciens couvrent `atStep` pour un seul bout (`StemBoardRouterTest`, `TrackSendSaysWhereTest`).

## Supposé ou non vérifié

- Voix réelle de TalkBack.
- Résultats des tests ciblés cités par le rapport.

Bilan : 1 moyen et 5 mineurs, aucun ne bloque l'entrée du lot.

Verdict : 0 bloquant, 0 grave

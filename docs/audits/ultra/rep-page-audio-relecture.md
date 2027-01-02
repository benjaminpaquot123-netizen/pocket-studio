# REP-PAGE-AUDIO : relecture neuve

relu : 765d85d1dcbd2e6eb15eb45507522bdda8cb6b8d

Première relecture faite sur 240d2813d481bba8f747d04ac0a6901b04df4fbe ; tout ce qui suit jusqu'au premier verdict en vient, sauf la note de l'équipe. La ligne ci-dessus nomme la tête relue ensuite par un autre relecteur neuf : les deux ajouts du rapport et la fusion avec le paquet 55 (dernière section).

rouge constaté : 10e2372b08889d4bf2119f0d5526055b661d59be : rejoué sur 1ff82bcb017eb9965e340c98635e31d992dfa82a : RepPageAudioWaitingTest, 5 tests, 3 échecs ; « Enregistrer » est poussé quand une autre partie attend (lettres 150 % : 593 → 705 px ; 200 % : 704 → 844 px), et la page défilée bouge
rouge constaté : f67513a8efed67cc53d63eee44d195e10ba216a9 : rejoué sur 0d5aa709d381d6a10a72453f69523fb342e92394 : RepPageAudioReachTest, 7 tests, 6 échecs (« audio_track_0 is not displayed », « audio_record_0 is not displayed », bouton coupé : 9 px vus sur 107) ; RepPageAudioRemixHeadTest copié sur ce parent, 4 tests, 1 échec (« the title is broken »)
rouge constaté : 52fa2cbc953bd948455e4470edb7c4db939c86b7 : rejoué sur ef60410f1d9cc4129239c4636d82f0505124970e : RepPageAudioReachTest, 13 tests, 3 échecs (« audio_record_0 is not displayed », interface 130 %, message ouvert, en français, allemand et néerlandais)
rouge constaté : da1fa0e7134581cfae140deec97567202e30bd4f : rejoué sur c56ea7629a7bcce3d30a64ca3f4c34b26e7cbf45 : RepPageAudioWaitingTest, 9 tests, 1 échec (recordStaysWithASmallInterfaceAndTheTextAt150 : « Enregistrer » moved as another part was picked, expected 504.0 but was 552.0)

## Rejoué

Première relecture :
- Verts : 10e2372b08 Waiting 5/5 ; f67513a8ef Reach 7/7 et RemixHead 4/4 ; 52fa2cbc95 Reach 13/13.
- Sur a73767046b, verts, aucun sauté : C18t92SongTabNameTest 8/8, RepEtage1bRetourOuvertureTest 4/4, RythmeHeaderBigTextTest 1/1. Pas rejoués sur la tête actuelle.

Cette suite (a73767046b..240d2813d4) :
- Vert : da1fa0e713, RepPageAudioWaitingTest 9/9. La preuve rangée dit la même chose que mon rejeu (même test, mêmes chiffres).
- Sur la tête 240d2813d4 : Reach 13/13, Waiting 9/9, RemixHead 4/4, Cma89RecordStaysPutTest 1/1, RepEtage1cAudioBigTextTest 5/5. Aucun sauté.
- Sonde jetable, en français, sur la tête, sur a73767046b et sur la base a3c3aae48c : 22 cas (Modes simple et complet ; interface 85 % avec lettres 100, 130, 135, 150, 180 et 200 % ; interface 100 % avec lettres 130, 150 et 200 % ; couché et tablette à 85 % × 150 %). Chaque cas : repos, lecture, attente, arrivée, puis appui sur « Enregistrer » avec et sans message.
- Code changé dans cette suite : `AppRootTabVoice.kt` (le seuil) et `RepPageAudioWaitingTest.kt` seulement.

## Nouveau seuil : ce qu'il casse

Rien trouvé. Entre a73767046b et la tête, seuls six relevés changent, tous à l'attente, tous en mieux :

| Interface 85 % | « Enregistrer » au repos | À l'attente, avant | À l'attente, après |
|---|---|---|---|
| Simple, téléphone, lettres 135 % | 497 px | 540 | 497 |
| Simple, téléphone, lettres 150 % | 504 | 552 | 504 |
| Simple, tablette, lettres 150 % | 504 | 552 | 504 |
| Complet, téléphone, lettres 135 % | 683 | 726 | 683 |
| Complet, téléphone, lettres 150 % | 725 | 773 | 725 |
| Complet, tablette, lettres 150 % | 677 | 725 | 677 |

- Au repos, rien ne bouge. À 85 %, tenu droit, l'appui est pris avec et sans message, et « Retour au morceau » quitte la page (Mode simple).
- Captures entières regardées à 85 % × 150 %, Modes simple et complet : la phrase d'attente tient sur une ligne et se lit, le reste de la page est en place.

## Constats

1. **Moyen. Mode complet, téléphone droit, interface 130 %. État : non réparé, désormais écrit au rapport.** Mesuré sur a73767046b ; le nouveau seuil ne change rien à cette taille d'interface. Message ouvert : 2 px d'« Enregistrer » sur 112 à lettres 130 % (l'appui passe), 0 px à 150 % (appui perdu) et à 200 %. Message fermé, 200 % : 120 px vus sur 139, appui pris. Quand « Sauvegardé » s'affiche, il reste environ 15 dp de page et la phrase d'attente les remplit sans se lire. La base montrait 0 px : pas de recul. Les tests du lot ne jouent que le Mode simple, et le rapport le dit.
2. **Moyen. Interface 85 %, lettres 150 % : « Enregistrer » descendait de 48 px (24 dp) à l'attente. État : réparé par da1fa0e713**, vu en Mode simple et en Mode complet. Le test ajouté couvre le Mode simple ; le Mode complet n'est vu que par ma sonde.
3. **Mineur, hérité. Couché, « Enregistrer » bouge à l'attente (464 → 556 px à 100 %). État : non réparé, écrit au rapport.** Le rapport ne dit pas qu'à lettres 200 % il sort de l'écran. Vu en plus : couché, Mode complet, 85 % × 150 %, il sort aussi de l'écran à l'attente, et message ouvert il est à 0 px, appui perdu. C'est identique sur la base.
4. **Mineur, hérité. Partie « Crash », lettres 200 % : « Enregistrer » poussé de 280 px (140 dp) à l'arrivée. État : non réparé, écrit au rapport.** « Fill » passe par le même code (lu, pas joué).
5. **Mineur, voulu. La phrase d'attente couvre le haut de la page, dont « Retour au morceau » et « Ma voix ». État : inchangé, écrit au rapport.** Même chose à 85 % × 150 %, où elle les cache en entier.
6. **Mineur, nouveau, reste d'un défaut de la base. Mode complet, interface 100 %, à l'attente : « Enregistrer » descend encore de 23 px (lettres 150 %) et de 49 px (200 %). État : non réparé, absent du rapport.** La base le poussait de 135 et 189 px : c'est donc bien mieux qu'avant. Sur les captures, le reste vient de « Sauvegardé », qui agrandit la barre du haut, et non de la phrase d'attente. Le bouton (95 et 107 px de haut) reste entier. À lettres 130 %, il descend de 6 px, comme sur la base.

## Phrases changées du rapport et des décisions

- Justes, vérifiées par mesure ou dans le code : le point 2 et son « reste rouge » ; le seuil, écrit pareil dans les deux fichiers ; « descendait encore de 24 dp » ; « 1 rouge sur 9 » ; « 13 + 9 + 4 » ; « ne change ensuite que les lettres au-dessus de 130 % avec une interface sous 100 % » ; le Mode complet à 130 % ; « 464 → 556 px » ; « 140 dp ».
- Juste : « un siège du banc n'a pas de réglage Taille de l'interface ». `SeatOptions.kt` n'a que la taille des lettres (`font=`).
- Juste maintenant : « À l'interface 100 % et 85 %, lettres jusqu'à 130 %, et couché : rien ne change ». Mes relevés à 85 % × 100 et 130 % sont les mêmes sur a73767046b et sur la tête.
- **À compléter :** le point 3 (« “Enregistrer” reste sous mon doigt … vert après ») est prouvé en Mode simple. En Mode complet à 100 %, il reste le petit déplacement du constat 6. Une ligne dans « Ce qui n'est pas vert » suffit.

## Cherché, rien trouvé (première relecture)

- « Enregistrer » au départ de la musique, à 100 et 130 % d'interface, en Mode simple droit : 0 px.
- Remix à 100 % ; Rythme, Notes et Acide (code lu, plus RythmeHeaderBigTextTest).
- Couché : identique à la base. Tablette : identique ou mieux.
- Aucun ancien test changé, moteur non touché, aucune donnée privée ni audio vus (revérifié pour cette suite : aucun fichier audio ajouté).

## Pas vérifié

- Vrai téléphone, vrai moteur : l'attente est mise en scène.
- `garde-transverse.sh` (48 classes, 757 tests), `selftest.sh` (401 verts), « 129 classes, 5900 tests » et les rejeux de RemixFindableTest, RemixBothWaysTest et SimpleModeAuditTest : chiffres du rapport, non rejoués.
- La comparaison au pixel du Remix, l'essai de la carte à 48 dp et le tableau des hauteurs de liste.
- « Écrans entiers regardés » par l'équipe : je ne peux pas le constater.
- Les langues autres que français, allemand et néerlandais ; à 85 %, français seulement.

Copie jetable supprimée ; rien modifié dans le dépôt.

Note de l'équipe, après la relecture : les deux compléments demandés (constat 6 ; constat 3, sortie de l'écran à 200 %) sont ajoutés au rapport dans le commit qui suit 240d2813d4. Textes seuls, aucun code changé.

Verdict : 0 bloquant, 0 grave

## Relecture neuve de la fusion avec le paquet 55 (2026-12-31)

Commit relu : celui de la ligne 3.

Parents : c943e4e567 (lot, qui porte aussi REP-RESTES-MIX) et 45b6c90208 (paquet 55). Quatre bases de fusion (f7a7d3c917, eda73f2c51, ef2081d167, 01dd4a9c06) : j'ai donc comparé le résultat à chacun des deux parents plutôt qu'à une seule base. Lecture seule, rien lancé avec Gradle.

Contrôlé :

- Conflit de `scripts/bench/garde-classes.txt` : 38 et 39 lignes chez les parents, 42 dans le résultat ; aucune ligne d'un parent perdue, aucune ajoutée, ni marqueur ni doublon, aucune classe à la fois écrite et étiquetée. C'est le seul conflit et la seule retouche à la main (`git show --remerge-diff`).
- Seuls trois autres fichiers diffèrent des deux parents : `MixerScreen.kt` (mots du niveau d'un côté, carte d'export de l'autre), `AppSpaces.kt` (courbe du volume ; suite de la page « Plus »), `StarterWizard.kt` (marque des effets de l'assistant ; rôles et pistes ajoutées). Morceaux éloignés, tous présents une fois.
- Croisements de sens lus : l'empreinte d'une piste gelée (`Freeze.signature`, texte de `Channel` et `Insert`) ignore toujours les nouvelles marques, et le nouveau `Freeze.context` du paquet ne les lit pas ; plus aucun appel à `sweptFilters` ; un seul appel de `SimpleAudioHead` hors de la page, un dedans, chacun gardé par `voicePageScrollsWhole`.
- i18n : 340 JSON modifiés, tous valides, aucune clé en double dans un fichier ; aucune clé du paquet perdue ; les 12 clés du lot absentes du résultat ont été retirées par le paquet et ne sont plus citées dans le code ; aucune langue n'a moins de clés que l'anglais ; « %s, plus fort » et « %s, moins fort » une fois dans chacune des 14 langues.
- Tests : aucun retiré, aucun `@Ignore` ni `assume` ajouté. Aucun test du paquet trouvé qui attende l'ancien texte du niveau (« +3 » seul), ni les tags de la page audio changés.
- Aucun lien symbolique, aucun fichier audio ajouté, aucun secret reconnu par motif. `shards.py policy` : OK.

Les deux ajouts du rapport (`git diff 240d2813d4 c943e4e567` : trois lignes du rapport et cette relecture, aucun code ; rapport identique dans la fusion) :

- Point 3 en Mode complet, interface 100 % : 23 et 49 px, contre 135 et 189 px sur la base. Ce sont les chiffres du constat 6. Un peu trop ferme : « Le reste vient de « Sauvegardé » » est lu sur les captures du premier relecteur, aucun test ne le prouve. Non repris : 6 px à lettres 130 %, comme sur la base.
- Couché : à 200 %, « Enregistrer » sort de l'écran, comme avant. Accord avec le constat 3, et avec le code (couché, l'ancien chemin de l'en-tête reste en place). Non repris : la même sortie en Mode complet à 85 % × 150 %, elle aussi comme sur la base.
- Aucun test du lot ne couvre ces deux ajouts : RepPageAudioWaitingTest et RepPageAudioReachTest ne jouent que le Mode simple, téléphone droit. Ils reposent sur la sonde jetable du premier relecteur, que je n'ai pas rejouée.
- Rien de faux trouvé. Les constats 3 et 6 sont maintenant écrits au rapport, toujours non réparés.

Tests joués depuis par le coordinateur sur 765d85d1dc (résultats XML lus par moi ; ils ne nomment pas le commit, le sha est celui qu'il m'a donné) : 13 classes, 76 tests, 0 rouge, 1 sauté (`L31GuideMelodyInReachTest#drive`).

- Les cinq classes que je demandais, vertes, aucun sauté : RepPageAudioReachTest 13, RepPageAudioWaitingTest 9, RepPageAudioRemixHeadTest 4, RepEtage1cAudioBigTextTest 5, Cma89RecordStaysPutTest 1.
- Les huit autres : CountWordsTest 2, C18t92SongTabNameTest 8, L31GuideMelodyInReachTest 2 (dont le sauté), RepEtage1bRetourOuvertureTest 4, RemixBothWaysTest 11, RemixFindableTest 6, SimpleModeAuditTest 10, RythmeHeaderBigTextTest 1.

Pas contrôlé :

- Les autres tests, la CI et la garde transverse sur cette tête : aucun résultat vu.
- Le Mode complet et le téléphone couché après le paquet 55 : il change la barre du haut, la bande de lecture et la barre du pouce (`UnderTopBar.kt`, `PlayStrip.kt`, `ThumbBar.kt`), que les seuils de `voicePageScrollsWhole` (`AppRootTabVoice.kt:169`) supposent. En Mode simple, droit, les cinq classes ci-dessus sont vertes. Ailleurs, les chiffres en px du rapport datent de 240d2813d4 et n'ont pas été remesurés.
- Le contenu propre du paquet 55 (relu lot par lot ailleurs), les captures d'écran, la justesse des traductions.

Constats :

- Bloquant : aucun.
- Grave : aucun.
- Mineur, texte : la cause « Sauvegardé » est écrite au rapport comme prouvée, elle est seulement vue sur captures. Rien à corriger avant l'entrée.

Verdict : 0 bloquant, 0 grave

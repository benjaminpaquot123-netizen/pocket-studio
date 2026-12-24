# Relecture C18T-29

relu : c545b9b11ac6e85fee14a9d37f79f019780765e3

## Méthode
- À ad3a57116, lu par tranches : fiche, rapport, décisions, commits du lot depuis 586cf72fbe, code changé (tuto, 303, rythme, projets), sept classes C18t29* et 14 `c18t_29.json`. Les cinq fusions d'alors ne touchent aucun fichier du lot.
- À c545b9b11, relu la différence depuis ad3a57116 : la fusion 134fa6a96, comparée à ses deux parents et à la fusion automatique, le code de l'appli et du modèle qu'elle apporte, puis la correction du rapport. Les documents et les tests du lot 15 n'ont pas été relus.
- Le code de `tuto`, `acid`, `rhythm`, `projects`, le tuto du modèle et toutes les ressources sont identiques entre les deux commits : la première lecture vaut encore.
- Aucun test rejoué par moi, aucun essai sur téléphone : les résultats cités viennent du rapport ou de la lecture.

## Défauts
1. **Moyen (reste déclaré, V1-117)** : coche fausse. Congas d'une mesure sur le pad 10, étape passée sans la finir, puis boucle doublée à une autre étape : les cases deviennent celles du bois, dont l'étape se coche sans que l'utilisateur l'ait posé. Rare.
2. **Moyen (reste déclaré, V1-117)** : bois validé sur un pad de secours, puis shaker ou congas vidés ou déplacés : le bois, toujours là, n'est plus reconnu. Rare.
3. **Moyen (reste déclaré, V1-117)** : pointillés non redessinés à chaque coup (`AppRoot.kt`, vers 2559, interdit au lot). Charley commencé sur le pad 13 : l'écran garde le pad 5 jusqu'à la validation. La ligne finie sur 13 est bien validée.
4. **Mineur (désormais déclaré, V1-021)** : « Tous doux » peut ne rien valider à l'étape Pro `velocity:hat` (deep_house, jump_up, synthwave). `TutoChecks.kt:1242` exige que le temps le plus fort + 0,15 ne dépasse pas le contretemps le plus faible ; le bouton pose 0,2 (l.997). Si un contretemps est déjà sur « Doux » (0,2), l'étape reste à faire et `loudToSoften` (l.1007-1011) redemande les mêmes coups : le bouton reste, sans effet. Sortie : remettre ce contretemps en « Fort ».
5. **Mineur (tests, déclaré)** : trois phrases ne sont pas prouvées de bout en bout.
   - V1-118 : `C18t29RetourTest` contrôle la partie ouverte, pas « avec le Charley visible ».
   - V1-119 : `C18t29AcidTest` pose `TutoHints` à la main, sans le contrôleur ni le vrai bouton « Y aller ».
   - V1-115 et V1-024 : prouvés dans le modèle seulement ; « je l'entends » n'est pas écouté.
6. **Mineur (hors fiche, déclaré)** : les 14 `i18n/*/tuto.json` perdent « Presque fini ! », alors que la fiche ne donne que `c18t_29.json`. Le rapport cite l'accord du chef, que je n'ai pas pu vérifier. `StyleRecipes.kt` est listé aussi, mais sa différence finale est nulle.
7. **Mineurs (restes déclarés)** :
   - bois effacé, puis pointillés passés au pad 14 ;
   - shaker à demi effacé, barré par l'étape suivante ;
   - ligne incomplète comptée comme le début de la suivante ;
   - morceau vide partagé, puis un seul coup posé : le partage se coche.

Corrigé depuis ad3a57116 : l'ancien défaut 5 (« Tout le reste était rouge »).

## Constats
- **Fusion 134fa6a96 : juste.** Un seul conflit, dans `PadLiveScreen.kt` : `SOUNDS_LAND_MS` et `padWithRoom`, mêmes textes dans un autre ordre. Le fichier rendu est celui de la branche 26 ; face au lot 29, seul l'ordre change. Chaque déclaration y est une seule fois (l.557 et 560), rien n'est perdu.
- **Lot 15 : ne casse rien du lot 29.** Hors tests et documents, il ne change que `Challenge.kt`, `PartyMode.kt` et `PadChallenge.kt` ; le code du tuto ne s'en sert pas.
- **Correction du rapport : vraie sur mes anciens défauts 4, 5 et 6.** Le cas de « Tous doux » est bien décrit ; `#unTutoCommenceNaRienDeFait` est dit « couverture », avec la bonne preuve de V1-008 ; les trajets non testés de V1-118 et V1-119 sont écrits. Ce qu'il dit de la fusion est exact aussi.
- Non vérifié par moi : les 2950 tests et 3 rouges annoncés sur 134fa6a96. Le rapport dit que garde-transverse, balayage du tuto et self-test n'ont pas été rejoués après cette fusion.
- Deux tests anciens restent rouges, et le rapport le dit : `TutoLot4Test#noStepIsTickedOnTheUsersWordWhenItCanBeChecked` et `Tour9TutoFinishedOpensTest#theShareThatFinishesTheCourseOpensTheEndCard`. Ils partagent un morceau vide et contredisent V1-115, hors de la fiche : **le chef doit les changer avant la CI du paquet, sinon elle sera rouge.** `I18nCatalogTest#noTranslationIsLeftUnused` est annoncé rouge pour 12 clés d'autres lots.
- Langues : 14 fichiers complets, `%s` gardé, français correct. Accès concurrents : ni coche perdue ni boucle trouvée.

### Par id
- C18-tuto-01 : tenu.
- C18-tuto-02 : tenu.
- C18-tuto-03 : tenu, sauf le cas rare du défaut 1.
- V1-008 : tenu (preuve : C18t29ListeTest).
- V1-115 : tenu dans le modèle (défaut 7 pour le coup unique).
- V1-117 : tenu pour shaker, bois et congas, avec les restes 1, 2, 3 et 7.
- V1-118 : tenu à la lecture ; « Charley visible » non testé.
- V1-119 : tenu à la lecture ; trajet complet du bouton non testé.
- V1-021 : tenu, une seule annulation ; sauf le cas du défaut 4.
- V1-024 : tenu pour house et pop (« Piano électrique ») ; non écouté.
- C18-tuto-09 : tenu.

Verdict : 0 bloquant, 0 grave

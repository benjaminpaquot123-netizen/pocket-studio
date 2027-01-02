# Relecture C18T-29

relu : 127e7ba3aeec08c2359ef62064887f263a5c4364

## Méthode
- Lu en entier : la différence c545b9b11..127e7ba3a, soit quatre fichiers (deux tests, le rapport, la relecture précédente).
- Lu dans le code, pour juger les deux tests : `Shared`, `Loudness` et `Changed` (`TutoKind.kt`), `done`, `show`, `blank` et `song` (`TutoChecks.kt`), `resume`, `goTo`, `doIt`, `save`, `tick` et `check` (`TutoController.kt`).
- Défauts précédents : 1 à 5 et 7 revérifiés à la lecture (`TutoChecks.kt`, `AppRoot.kt`, tests C18t29Retour, Acid et Modele). Le 6 est revérifié par recherche et statistiques.
- Repris de la relecture de c545b9b11 sans le refaire : la fusion 134fa6a96, les 14 langues, les accès concurrents, le détail de chaque id. Le code de l'appli n'a pas bougé depuis.
- Aucun test rejoué par moi, aucun essai sur téléphone : les résultats de tests viennent du rapport.

## Défauts
Aucun défaut nouveau. Restent vrais, tous déclarés dans le rapport :
1. **Moyen (V1-117)**, `TutoChecks.kt:667-686` : coche fausse. Congas d'une mesure sur le pad 10, étape passée sans la finir, boucle doublée à une autre étape : ce sont les cases du bois, son étape se coche sans lui. Rare.
2. **Moyen (V1-117)**, `TutoChecks.kt:710-711` : bois validé sur un pad de secours, puis shaker ou congas vidés ou déplacés : les pads de secours ne sont plus regardés, le bois n'est plus reconnu. Rare.
3. **Moyen (V1-117)**, `app/ui/AppRoot.kt`, vers 2559 (interdit au lot) : les pointillés ne sont pas recalculés à chaque coup posé. Charley commencé sur 13 : l'écran garde 5 jusqu'à la validation.
4. **Mineur (V1-021)**, `TutoChecks.kt:1003-1011` et 1242 : à l'étape Pro `velocity:hat`, un contretemps déjà sur « Doux » (0,2) laisse « Tous doux » affiché et sans effet. Sortie : remettre ce contretemps en « Fort ».
5. **Mineur (tests)** : V1-118 prouve la partie ouverte, pas « le Charley visible » (`C18t29RetourTest.kt`) ; V1-119 pose `TutoHints` à la main (`C18t29AcidTest.kt`) ; le refus du morceau vide (V1-115) et le piano (V1-024) ne sont prouvés que dans le modèle.
6. **Mineur (hors fiche)** : une ligne retirée dans chacun des 14 `i18n/*/tuto.json` (« Presque fini ! », que plus aucun code n'affiche). L'accord du chef est cité, je ne peux pas le vérifier. `StyleRecipes.kt` est listé, mais sa différence finale est nulle.
7. **Mineurs** : bois effacé puis pointillés au pad 14 ; shaker à demi effacé, barré par l'étape suivante ; ligne incomplète comptée comme début de la suivante ; morceau vide partagé puis un seul coup posé : le partage se coche (`TutoKind.kt:285-288`).

## Constats
- **TutoLot4Test, ligne 118 : aucune assertion vide ni affaiblie.**
  - Partage : avant, « pas fait » ; après la carte de partage, « fait ». Avec un vrai morceau, le premier refus ne tient plus qu'à la carte absente : la preuve est plus nette qu'avec un morceau vide. `show` rend toujours null.
  - Volume : le morceau de l'assistant part sur AUTO (`StarterWizard.kt:790`), pas sur CLUB. Le refus de départ, le refus de STREAMING, l'accord de CLUB et « Montre-moi » gardent donc leur sens.
  - Variation : elle part de `upTo(...)`, pas de ce morceau ; inchangée.
- **Tour9TutoFinishedOpensTest, ligne 65 : prouve toujours sa phrase.** L'étape du partage est la seule restante et la carte n'est pas posée : rien ne peut finir avant le partage. Si le cours finissait avant, le panneau replié par « Je le fais » ne se rouvrirait pas et la dernière assertion serait rouge.
- **V1-115 reste prouvé** par `C18t29ModeleTest#unMorceauVideNeFinitPasLePartage`, sur tous les styles : morceau vide partagé refusé, un coup posé accepté. Sans `holdsMusic`, il serait rouge.
- **Rien d'autre n'a changé** : une ligne par test, plus les deux documents. Aucun code de l'appli, du modèle ou du moteur, aucune ressource.
- **Rapport : exact sur ce qui se vérifie en lisant.** Lignes 118 et 65, textes cités, sha 65a0b76b2 et « aucun code de l'appli changé » sont justes. Les « 67 tests » correspondent au nombre de tests des classes citées (les deux TutoLot4Test, appli et modèle, compris). Non vérifiés par moi : leur couleur verte et le balayage rejoué (0 bloqué, 0 grave).
- Toujours dit par le rapport : garde-transverse et self-test non rejoués depuis la fusion 134fa6a96 ; `I18nCatalogTest#noTranslationIsLeftUnused` rouge pour 12 clés d'autres lots, et des rouges hérités. À régler ou à connaître avant la CI du paquet.

### Par id
(jugements repris de la relecture précédente ; V1-115 rejugé ici, réserves revérifiées dans le code)
- C18-tuto-01 : tenu.
- C18-tuto-02 : tenu.
- C18-tuto-03 : tenu, sauf le cas rare du défaut 1.
- C18-tuto-09 : tenu.
- V1-008 : tenu.
- V1-021 : tenu, sauf le cas du défaut 4.
- V1-024 : tenu dans le modèle (house et pop) ; non écouté.
- V1-115 : tenu dans le modèle ; réserve du coup unique (défaut 7).
- V1-117 : tenu, avec les restes 1, 2, 3 et 7.
- V1-118 : tenu à la lecture ; « Charley visible » non testé.
- V1-119 : tenu à la lecture ; trajet complet du bouton non testé.

Verdict : 0 bloquant, 0 grave

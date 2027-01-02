# Relecture neuve du lot REP-APPROOT

Relu : 0a4987a0edce68991deb7a36af784525ef7ed0a6

Relecture neuve par un sous-agent, en lecture seule (aucun test lancé par lui). Cinq passages :

1. `acad9445`, le lot entier : 0 bloquant, 0 grave, 7 mineurs. Deux corrigés, rouge puis vert (`RepApprootKeptPlaitsTest`) : un son Plaits gardé ne remplaçait pas l'instrument de la piste ; un son refusé changeait quand même le moteur.
2. `e0869771`, après la fusion de l'intégration (3412c571) : les deux mineurs sont fermés, aucun conflit de sens avec le code entré, fichiers conformes à la fiche.
3. `feae537e9`, T12-35 et les fusions de eq/rep-accueil et de l'intégration : 0 bloquant, 0 grave, 8 mineurs. Un corrigé, rouge puis vert (`RepApprootPresetStarsTest#aStarredSoundTouchedStaysInFavoris`) : toucher un son étoilé faisait sortir de « Favoris ».
4. `bdda7d3a`, cette correction, l'étoile dans HelpAbout et la fusion du paquet 45 : 0 bloquant, 0 grave, 4 mineurs, aucun conflit de sens.
5. `0a4987a0`, ce qui a bougé depuis `bdda7d3a` (relecteur neuf) : 0 bloquant, 0 grave, aucun mineur neuf. Seuls la fusion `5ec4546a` et ce fichier ont bougé. La fusion est exactement la fusion automatique de ses deux parents (même arbre avec `git merge-tree`, `git show --cc` vide) et n'apporte que cinq textes de l'intégration sous `docs/` (DECISIONS, REGLES-CHEF, EN-COURS, ERREURS-PASSEES, TOUR-18-300) ; aucun code. Les 16 lignes « chemin: » du rapport pointent chacune un `@Test` existant, sans `@Ignore`. « fichiers: » couvre tous les fichiers hors `docs/` des commits propres au lot ; les autres écarts avec l'intégration viennent des lots fusionnés dessous (MOTS, ACCUEIL et leurs bases). Aucun test joué à ce passage.

Mineurs restants, laissés tels quels :

- T17-75 : si le réglage Plaits dormant de la piste est déjà celui du son touché et que ses effets sont refusés, le moteur change quand même (le bon son, sans ses effets, avec l'avis de limite).
- T17-75 : poser un son Plaits sur un autre moteur fait deux modifications, et la question « réglages non gardés » est sautée.
- T17-66 : le choix « une partie / tout le morceau » manque avant la première prise.
- T17-50 : page Remix de l'accueil après un sauvetage au premier lancement (soupçonné) ; notification touchée pendant Pad Live (antérieur au lot).
- T17-49 : TalkBack n'annonce plus la moitié grisée comme désactivée.
- T17-21 : Retour remonte d'un cran si le dossier de départ disparaît pendant la lecture (soupçonné).
- T12-35 : retirer l'étoile du son qu'on vient de choisir dans « Favoris » fait sauter dans sa famille ; la remettre y ramène.
- T12-35 : après un premier favori touché, le Retour du téléphone quitte la page au lieu de remonter d'un dossier (la flèche « ‹ » marche).
- T12-35 : une autre piste qui joue le même son étoilé s'ouvre sur « Favoris » ; un son gardé refusé pour ses effets fait sortir de « Favoris » (rare).
- T12-35 : pas de ☆ dans l'assistant (`library/WizardScreen.kt`, hors liste) ; « Sons de synthé gardés » de Ma bibliothèque ne liste pas les sons étoilés ; un son étoilé puis gardé est deux fois dans « Favoris » ; les 200 étoiles sont partagées avec les autres sons.
- `Biblio2StarHintTest#dialog84NoStarHintWhereTheTilesHaveNoStar` teste un cas qu'aucun écran n'a plus ; l'indice `starsToCome` n'a pas de test.
- Liste des sons gardés pas rafraîchie quand le mode Simple change (soupçonné, antérieur au lot).
- `AppRoot()` compile à 64 479 octets pour 65 535 : le prochain lot qui y ajoute doit d'abord en sortir un morceau.

Joué sur `bdda7d3a` par l'équipe, pas par le relecteur :

- Self-test : 391 verts, 0 rouge, 168 sautés.
- `:project-model:test` en entier (1650 tests, 2 sautés) et 1026 tests ciblés de l'appli (23 sautés). Trois rouges : `SimpleModeAuditTest#theVoiceHasItsWayIn` (dû à T17-66, fichier hors liste, ligne 56 à passer de 1 à 0), `F58HindiSimpleTest` et `I18nCatalogTest.noTranslationIsLeftUnused` (hérités).

Verdict : 0 bloquant, 0 grave

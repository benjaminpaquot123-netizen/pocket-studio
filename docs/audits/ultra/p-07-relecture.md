# Relecture neuve : lot P-07

relu : 96db8c8723d8fec2083325a7bbc2890df9019d06

Avant le relais du paquet 54, le lot seul avait été relu sur 054ac63d865e8363a8b6fae1d02dc5f11351a6c1.

Relu : `git diff 416929e213 4b23e78207`, `git diff 372dda3483 70ebe0a24d`, `git diff 70ebe0a24d ae8f679f19` puis les corrections `git diff ae8f679f19 86db3516e4`, `git diff 86db3516e4 6276fd7d42`, `git diff 6276fd7d42 b46abf3acd`, enfin `git diff b46abf3acd 2aad5eb101` et `git diff 2aad5eb101 852ab18665` (le rapport seul), et `git diff 852ab18665 054ac63d86` (le rapport et cette relecture), le code autour et les appelants, `docs/decisions/p-07.md` et le rapport du lot. Les guides JSON sont contrôlés par échantillon et contre `scripts/guides/make_guides.py`. Lecture seule : aucun test, compilation, capture ni moteur lancé ; les journaux des tests du lot sont lus, pas rejoués. Les constats viennent de la lecture du code, pas d'un essai.

## Constats

Constats restants : aucun. Les constats 1 à 6 sont réparés.

Les scénarios des constats 1 à 4 décrivent le code d'avant les corrections (`ae8f679f19`). L'état est celui de la tête relue, constaté par lecture du code.

1. Grave, **corrigé** (b46abf3acd). V2-386, « Ça sonne déjà juste » ne fait rien quand l'étape des volumes s'est rouverte.
   - Code : `project-model/src/main/kotlin/com/pocketstudio/model/guide/GuideAnalyzer.kt:197` (l'étape redevient « à faire » à l'affichage, mais reste « faite » dans le projet) ; `GuideActions.kt:138` (un choix qui ne modifie rien est ignoré si l'étape est « faite » dans le projet) ; `app/src/main/java/com/pocketstudio/app/guide/GuideViewModel.kt:503` (projet inchangé : sortie sans message).
   - Scénario : une piste mesurée est à plus de 9 dB de sa place. Je touche « Placer chaque piste pour moi » : elle bouge de 6 dB, l'étape reste à faire. Je touche « Ça sonne déjà juste » : aucun message, l'étape reste là et « Pas à leur place » aussi. Même effet si une mesure plus tardive rouvre une étape faite par ce bouton.
   - **État : réparé.** `GuideActions.kt`, hors des fichiers permis, est rendu à l'identique de `416929e213`. Le choix est maintenant fait sur le morceau tel que l'écran le montre : `GuideAnalyzer.asShown` enlève l'état « faite » d'une étape rouverte, et `GuideViewModel.write` applique le choix dessus. « Ça sonne déjà juste » ferme l'étape, les volumes ne bougent pas, « Pas à leur place » disparaît. Un second « Ça sonne déjà juste » ne change rien : l'étape est alors gardée à l'oreille, donc plus rouverte. Les autres cartes gardent leur règle.
   - Tests : `P07GuideSaidTest#placingThatLeavesATrackAwayAsksForOneMoreTouch` joue l'enchaînement par le vrai chemin de l'appli ; par lecture, rouge si `write` n'appelle pas `asShown`. `P07GuideCardsTest#keepingTheVolumesEndsTheStepStillOpenAfterPlacing` appelle `asShown` lui-même : il prouve la règle, pas son branchement.

2. Mineur, **corrigé** (15c8ddfd7e, puis b46abf3acd). V2-386, le message dit « C'est fait » alors que l'étape reste à faire.
   - Code : `GuideViewModel.kt`, `doneWords`.
   - Scénario : même piste. Après « Placer chaque piste pour moi », l'appli dit « C'est fait : Placer chaque piste pour moi. », et la même étape reste affichée. Rien ne dit qu'il faut toucher encore une fois.
   - **État : réparé.** L'appli dit « Les pistes se rapprochent de leur place. Touche encore « Placer chaque piste pour moi » pour finir. » (`openedWords`). « C'est fait » reste dit quand l'étape est vraiment faite. La seconde touche est bien prise.

3. Mineur, **corrigé** (15c8ddfd7e, puis 6276fd7d42 pour le kick). V2-419, la phrase promise peut être remplacée par un autre conseil.
   - Code : `project-model/src/main/kotlin/com/pocketstudio/model/guide/MixTips.kt`, conseil `level:` avant `low:`, puis `distinctBy` par piste ; un seul conseil s'affiche (`app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt`, `SimpleMixTab`, `firstOrNull()`).
   - Scénario : la piste est à −50 et le Guide a mesuré le morceau depuis. Si cette piste a un niveau mesuré, l'onglet Mix dit qu'elle se perd dans le mix et propose de la monter de 6 dB au plus, au lieu de « On n'entend presque plus » et « Lui rendre son volume ». Il faut alors plusieurs touches.
   - Même défaut pour le kick, vu à la relecture précédente : il est la référence des mesures (`GuideMoves.kt:48-53`). Le kick à −50 puis mesuré, les autres pistes passaient pour trop fortes, et l'appli proposait de les baisser.
   - **État : réparé, kick compris.** « On n'entend presque plus » passe maintenant après « Ça sature » et le solo oublié, mais avant les conseils tirés des mesures et des volumes. « Lui rendre son volume » remet le volume de départ. La ligne « Batterie » baissée en entier a aussi ce conseil.
   - Test : `P07GuideCardsTest#aTrackLoweredToMinusFiftyIsSaidNearlySilentOnceMeasuredToo` joue la nappe et le kick ; par lecture, le cas du kick est rouge sans la correction.
   - Conséquence assumée, pas un défaut : tant qu'une piste reste baissée exprès à −30 dB ou moins (et 15 dB sous son départ), son conseil cache ceux des mesures et des volumes. La décision écrite annonce cet ordre pour les mesures.

4. Mineur, **corrigé** (15c8ddfd7e). V2-387, une phrase Simple fausse quand le Drop n'est pas plus fort que le Break.
   - Code : `GuideAnalyzer.kt:475`, un seul texte pour tout écart sous 4 dB.
   - Scénario : le Drop est aussi fort que la partie calme, ou moins fort. La carte dit quand même « à peine plus fort que la partie calme. ». Le Mode pro montre le vrai chiffre.
   - **État : réparé.** Sous 0,5 dB d'écart, la carte dit « pas plus fort que la partie calme. » ; de 0,5 à 4 dB, « à peine plus fort ». Test : `P07GuideCardsTest#aDropNoLouderThanTheCalmPartIsSaidSo`.

5. Mineur, **corrigé** (2aad5eb101). Le rapport du lot ne suivait pas les corrections.
   - À `b46abf3acd`, `docs/audits/ultra/p-07-rapport.md` disait 22 clés par langue (il y en a 24), donnait l'ancien ordre des conseils et ne citait ni les commits des corrections ni leurs tests.
   - **État : réparé** en `2aad5eb101`. Les 24 clés, l'ordre des conseils, les commits des corrections et leurs tests y sont, et l'écart sur `GuideActions.kt` est dit.

6. Mineur, **corrigé** (852ab18665). La liste des commits du rapport n'était pas tout à fait celle de l'historique.
   - À `2aad5eb101`, dans « Rouge puis vert », la ligne de `372dda3483` recopiait l'adresse du dépôt, avec un nom de compte. Cinq lignes, de `5b879c98dc` à `b46abf3acd`, portaient des noms de tests absents des vrais titres des commits.
   - **État : réparé** en `852ab18665`. La ligne dit seulement « Merge », et une phrase annonce que ces noms de tests sont ajoutés dans le rapport.

## Vérifié sans constat

- V2-190 : `{bpm}` est remplacé sur les cartes, dans le plan et dans la réponse.
- V2-191 : « Plus tard » dit « Mis de côté : tu y reviendras plus tard. », la même phrase que `later()`, traduite dans les 14 langues.
- V2-281 : « Placer pour moi » est le premier choix de `mix.pans` dans tous les guides, comme dans le script.
- V2-390 : les 38 guides de style ont le nouveau texte de « Ta touche à toi », identique au script. Le mot choisi pour « fill » est le même que sur le bouton « Un fill à moi » dans les 14 langues.
- V2-387 : la carte Simple du mono garde le mot « mono », mais l'explique (« Comme sur une seule enceinte »). La valeur « ± 3 dB » ne s'affiche pas en Simple.
- V2-256 : l'en-tête de « Ce qui joue » est juste pour le vrai appelant en Simple et pour une liste vide.
- V2-386 : pas de boucle sans fin. Chaque touche sur « Placer » rapproche la piste ; un volume au bout ferme l'étape ; sans mesure à jour, l'étape reste faite.
- V2-419 : aucun conseil « presque plus » pour une piste à zéro, coupée ou qui ne joue pas.
- Traductions : 14 fichiers `p_07.json`, les 24 mêmes clés, dont les deux phrases des corrections, aucun `%s` perdu, aucun texte vide, zone déclarée dans `I18n.kt`. La clé retirée n'est plus utilisée nulle part.
- Zones de textes (`70ebe0a24d` à `ae8f679f19`) : `I18n.kt` liste `p_01` à `p_40`, chacune une fois ; les 560 fichiers existent (40 par langue, 14 langues). Les 14 `p_07.json` y étaient identiques à ceux du lot ; les 546 autres sont neufs, valides et vides.
- Corrections : la phrase est maintenant choisie après l'écriture dans le morceau, par un court calcul. Rien trouvé qui avale la touche suivante ni qui la compte deux fois. Le commit rouge ne contient que des tests, le vert que le code et les textes.
- Dernière correction (`86db3516e4` à `6276fd7d42`) : trois fichiers, aucun texte affiché ni traduction changé. Le commit rouge précède le vert. Les tests existants de `MixTips` dans `project-model` ne baissent aucune piste : par lecture, le nouvel ordre ne les touche pas.
- Correction `b46abf3acd`, annulation et historique : l'état « faite » n'est enlevé que sur la copie de travail. Si le choix ne change rien, le morceau d'origine est rendu, donc aucun pas d'annulation. Sinon il y a un seul pas, qui ramène aussi l'ancien état de l'étape. L'historique des volumes déjà placés n'est pas touché : « Annuler mon choix » les ramène encore.
- Même correction, deux touches : la même touche deux fois reste ignorée (`pending`, `doneOn`). Si le morceau change pendant le calcul, le choix et sa phrase sont refaits ensemble sur le morceau du moment ; dépassé par un autre changement, rien n'est écrit et l'appli demande de toucher encore.
- Même correction, message : il est calculé avec le choix, sur le morceau obtenu, et dit seulement une fois ce morceau écrit. Il n'y a plus d'attente entre les deux.
- Autres appelants de `GuideActions.tryApply` : l'écoute avant-après (`GuideListen.kt`) et le parcours automatique (`GuideFollow.kt`) ne passent pas par `asShown`. Rien trouvé qui bloque ou boucle.
- Fichiers permis : l'ensemble final des fichiers du lot tient dans la fiche. `GuideViewModelTest.kt` est un ancien test modifié en citant la phrase qui le remplace ; les 14 `guide.json` ne perdent que l'ancienne clé. Dans l'historique, deux commits du lot ont touché un fichier hors liste : `15c8ddfd7e` pour `GuideActions.kt` (rendu à l'identique depuis) et `9d061eb6a3` pour `I18n.kt` (la ligne « p_07 », remplacée depuis par le commit commun des zones `da7ddf2d40`). Il n'en reste rien de propre au lot.
- `GuideViewModelTest` : seul le faux mesureur change, aucune assertion. L'ordre rouge puis vert des commits est celui du rapport.

- Rapport contre journaux : la garde transverse est verte (48 classes, 757 tests) ; le self-test est vert (401 verts, 0 rouge, 0 en quarantaine, 168 sautés) ; les tests de l'appli donnent 420 tests, 76 sautés, 1 rouge. `:project-model:test` a bien tourné en entier, sans rouge (2 472 tests, 1 sauté). Les 20 tests `P07` sont verts.
- Le seul rouge, `Tour7MixEntryAboveGuideTest#phoneAt100`, sort aussi dans le journal de la base : même erreur, même ligne (69). Le lot ne touche pas ce test.
- Chemins du rapport (`054ac63d86`) : les 12 tests du modèle sont passés dans une liste à part, avec les mêmes phrases et les mêmes noms ; les 8 lignes « chemin: » restantes nomment des tests de l'appli. Les 20 tests existent.
- Les journaux ne nomment pas le commit joué. Leurs heures tombent après `b46abf3acd` et avant `2aad5eb101`, ce qui va avec le rapport ; depuis, seuls le rapport et cette relecture ont changé.

## Non vérifiable ici

- Les tests, le self-test et la garde transverse : leurs journaux sont lus, rien n'est rejoué. Les captures ne sont pas regardées.
- Le commit exact de la copie qui a servi de base (`416929e213` selon le rapport) : cette copie n'existe plus.
- Que les 168 tests sautés du self-test soient « tous connus du banc » : le journal n'en donne que le nombre. Il annonce aussi 1 202 écarts du « Juge du chantier », sans rendre le self-test rouge ; le rapport n'en parle pas, et leur sens n'est pas vérifié.
- Le rouge réel des tests avant la correction : jugé par lecture seulement.
- Le rendu sur un téléphone.
- Les traductions : sens relu, sans locuteur natif.
- Constat 3 : le niveau réel que le mesureur donne à une piste ou à un kick à −50.

## Fusion de relais du paquet 54, relue par un relecteur neuf

### p-07 : relecture de la fusion

Lu : tête locale 96db8c8723, qui est la fusion (parents c5011ee288 et 2843982948). Aucun commit de rapport.

#### Ce que j'ai lu et vu
- Conflits : seulement des i18n de zone, bien résolus. Chaque fichier est identique à l'un des deux parents ; PROGRESS, DECISIONS, EN-COURS et les règles sont ceux de la pile, rien de perdu.
- i18n : 14 langues, mêmes clés, aucun doublon. « Un détail qui ne vient que de toi. », ôté des 14 `guide.json`, n'est plus cité que dans le rapport du lot (`p-07-rapport.md:48`) : rien ne l'affiche plus.
- Code lu : `GuideViewModel`, `WhatPlays`, `GuideAnalyzer`, `MixTips`, et `GuideViewModelTest`.
- `GuideAnalyzer.kt:217` (`asShown`) n'est appelé que par `GuideViewModel.kt:329`. J'ai cherché un désaccord avec l'écoute avant/après (`GuideListen.kt:231`), qui appelle `tryApply` sans lui : `GuideActions.kt:138` n'arrête une étape déjà faite que pour un choix qui ne modifie rien, et « Placer chaque piste » modifie. L'écoute marche donc aussi sur l'étape rouverte.
- `GuideViewModel.kt:332` : si rien ne change, le projet d'origine est rendu, l'étape « faite » n'est pas effacée.
- Aucun lien symbolique, audio ni secret.

#### Constats
- Aucun.

#### Pas vérifié
- Aucun test joué, rien compilé : lecture seule. Les signatures ont été suivies par `git grep`, pas par un compilateur.
- `guides/*.json` : seul le début de `alerts.json` a été lu. `make_guides.py` n'a pas été lu, ni comparé aux JSON qu'il produit.
- `MixTipsTest` et `GuideAnalyzerTest` n'ont pas été ouverts.

Verdict : 0 bloquant, 0 grave

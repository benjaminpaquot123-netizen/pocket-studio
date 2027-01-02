# Relecture neuve : lot P-39

relu : e8e350014f06bd2bfc63d86ea88226a23122fdca

Avant le relais du paquet 54, le lot seul avait été relu sur 421d6fb2f938ab38e8aa1096fe3a6486581bfb5c.

Depuis `37f5a60475` : **aucun code**. `git diff --stat` ne montre que deux fichiers de texte : `docs/audits/ultra/p-39-rapport.md` (commit `43f76ab6e7`) et une ligne sur T18-15 dans `docs/audits/ultra/EN-COURS.md`, venue de l'intégration (fusion `421d6fb2f9`). Ma lecture du code à `37f5a60475` vaut donc toujours.

## Constats
- **mineur, écrit comme limite, pas corrigé** · S-n6-2, version remise : `restoreVersion` laisse `liveTake` à la dernière prise, et `launchedInTake` (`LiveRemixCells.kt`, vers l. 87) ne retrouve plus le passage lancé. Le tableau et « À savoir » le disent maintenant, exactement. Lu dans le code, pas joué.
- **mineur, écrit comme limite, pas corrigé** · S-n6-2, briques de même nom ou sans nom, déplacées entre elles : elles peuvent être prises l'une pour l'autre. La limite du rapport est exacte. **Reste ouvert** : le commentaire du code sur `Launched` (`LiveRemixCells.kt`, « a brick moved since is not mistaken for another ») dit toujours le contraire dans ce cas. Sans effet pour l'utilisateur ; à retoucher au prochain passage dans ce fichier.
- **mineur théorique, écrit comme limite, pas corrigé** · S-41-4, « ■ Fin » dans le très court instant où la prise commence et où « ■ Tout » arrive sur la même ligne (`RvmPerformance.kt:183`, `RvmLiveLaunch.kt:184`) : la prise peut encore être écrite. La limite du rapport est exacte. Lu dans le code, pas joué.

Aucun constat neuf.

## Vérifié sans défaut
**Self-test, lu dans ses preuves**
- `self2.log` : 401 verts, 0 rouge, 0 en quarantaine, 168 sautés, exit 0. Ce sont les chiffres du rapport.
- `lot2/selftest-empreinte.txt` nomme bien `37f5a60475…`, et `lot2/selftest.ok` porte la même empreinte de code que `lot2/selftest-code.txt`. Il s'est fini à 09:40:32Z, avant le commit du rapport (09:42:25Z). « Code final » est donc exact.
- Le même journal compte 1201 écarts du « juge du chantier ». Le script les dit non bloquants, et aucun ne cite P-39 ni ses fichiers du Live. Le rapport n'en parle pas ; je n'ai pas comparé ce nombre à celui de la base.

**Code, par lecture à `37f5a60475`, inchangé depuis**
- `followTakes` : les états sautés par le flux ne font pas perdre `before` ; prise à la suite, nouvelle version et ↶ suivis correctement.
- S-41-4 : prise armée, ou qui part sur la ligne d'arrêt, annulée ; prise avec de la musique inchangée ; pas de double arrêt.
- S-47b-1 : conseil dit une fois par réglages ; pas de fuite vue.
- S-rvm-1 : attente de la fin de l'autre son, nouvel essai respecté.
- C18-rythme-277 : grille et son dans un seul `session.edit`, donc un seul retour ; un échec laisse la grille.
- S-51-2 : un nom écrit à la main ne bouge pas.
- Tests P39 : ils exercent le vrai code, avec contrôles (fin de `P39NamesTest` lue en partie seulement). Les deux tests F60 ne cèdent que le mot « Snare » et citent la phrase qui les remplace.
- Hindi : « स्नेयर » ne reste que dans les fichiers du tuto et `mots_simples.json`, comme écrit au rapport.

**Dépôt public**
- Aucun audio, aucun secret vu, aucun nom de modèle dans les commits du lot ni dans ses fusions. Des commits venus de l'intégration en portent un (dont `8230cdbdb4`) : ils ne sont pas de ce lot.

**Non vérifié**
- Je n'ai lancé aucun test (consigne). Les autres chiffres du rapport (2463, 757, 582 et 175 tests) n'ont pas changé et je n'en ai pas vu la preuve.

## Fusion de relais du paquet 54, relue par un relecteur neuf

### p-39 : relecture de la fusion posée sur eq/t18-13
Tête lue : `65c0079f142d035a94034942027e8cd1b59dabc4` (parents `9b3133e996` et `994ba92724` (eq/t18-13, 16 lots))

Lu et vu :
- Fusion sans conflit ni retouche à la main (remerge-diff vide). Aucun fichier de code changé des deux côtés par des commits propres ; seul fichier mélangé : hi/model.json, où les apports des deux côtés sont là.
- Parents conformes. Textes : JSON lisibles, aucune clé en double dans un fichier, mêmes clés d'une langue à l'autre dans les fichiers changés, chaque fichier inscrit une fois dans I18n.kt.
- Format de projet `FORMAT_VERSION = 1` des deux côtés ; aucun lien symbolique, aucun fichier audio, aucun marqueur de conflit ; recherche de secrets par motifs (jetons, clés privées, mots de passe) dans les lignes ajoutées : rien.
- Déclarations retirées ou changées d'un côté et noms employés de l'autre (par script, puis relus) : aucun appel cassé vu ; les paramètres ajoutés ont une valeur par défaut.
- L'ancienne clé « La boucle est pleine (%d notes)… » (c18t_91.json, 14 langues) disparaît : le train l'a remplacée par « (%s) » dans c18t_02.json, et le code fusionné n'emploie plus que la nouvelle.
- Dernière relecture du lot : `421d6fb2f9` ; après elle, seul son fichier de relecture est arrivé, aucun code.

Constats :
- bloquant : aucun ; grave : aucun ; mineur : aucun.

À jouer avec attention : « स्नेयर » reste dans plusieurs fichiers hindi (mots_simples, tuto…) ; P39NamesTest, F60HindiWizardWordsTest et RestesAFoldTest en parlent.

Pas vérifié : aucune compilation, aucun test, aucun Gradle ; la recherche d'appels cassés est textuelle, seul le compilateur la prouve ; le rendu des écrans et les captures ; model.json et mots_simples.json donnent des valeurs différentes à une même clé (ar, hi, ko, zh-CN) : probablement ancien, pas comparé à avant la fusion.

## Ligne « fichiers: » complétée pour le paquet 55, relue par un relecteur neuf
Tête lue : `e8e350014f06bd2bfc63d86ea88226a23122fdca`. La relecture précédente valait pour `65c0079f142d035a94034942027e8cd1b59dabc4`.
- Vu : depuis, aucun code changé ; seuls le rapport (sa ligne « fichiers: ») et cette relecture ont bougé.
- Vu : les 7 chemins ajoutés sont des tests ; les 15 de la ligne existent, sans doublon, et chacun a été écrit par un commit propre à P-39 (hors fusions).
- Vu : aucun n'est là par erreur ; les 5 tests P39 sont nés dans ce lot. Les deux tests F60 viennent du lot F60, mais P-39 les a changés (`a7daa2a1d8`) ; le rapport l'explique, avec la phrase qui les remplace, et le code dit la même chose.
- Constats : bloquant : aucun ; grave : aucun ; mineur : `docs/decisions/p-39.md`, écrit par le lot, n'est pas sur la ligne (texte seul, sans effet sur l'appli).
- Pas vérifié : aucun test ni compilation lancés ; je n'ai pas comparé la ligne aux lots encore ouverts sur d'autres branches.

Verdict : 0 bloquant, 0 grave

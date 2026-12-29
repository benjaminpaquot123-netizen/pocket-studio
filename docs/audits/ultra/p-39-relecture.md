# Relecture neuve : lot P-39

relu : 421d6fb2f938ab38e8aa1096fe3a6486581bfb5c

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

Verdict : 0 bloquant, 0 grave

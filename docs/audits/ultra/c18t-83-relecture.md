# Relecture neuve du lot C18T-83 (2026-12-25)

relu : fe943c7355453eb57651dba2d47af8668bb91994

Sous-agent neuf, à l'aveugle, lecture seule : tout le diff depuis `8e26de2cab` (code, tests, rapport, décisions). Il n'a lancé aucun test. C'est la deuxième relecture : la première (e175d06247, « 0 bloquant, 2 grave ») a été corrigée, chaque point avec son rouge puis son vert.

## Constats
Aucun bloquant, aucun grave. Quatre gênes, laissées telles quelles (rien de changé dans le code après la relecture) :
1. **400, une partie du morceau touchée sur la ligne du temps en jouant**, puis ■ avant la barre : l'ancienne partie reste à l'écran, comme avant le lot. La phrase d'acceptation ne tient pas pour ce geste-là ; elle tient pour une partie choisie ou copiée dans la grille (`RvmPlaySong.kt:33`, `RvmTransport.kt:76`).
2. **● au micro et « Refaire mes. »** : la musique s'arrête avant qu'on sache si la prise est possible ; si elle est refusée (pistes pleines), la musique s'est arrêtée pour rien. Vaut aussi quand la partie en attente est la suivante du morceau (`RvmTogglePlay.kt:131`).
3. **« Nouvelle prise » sur la carte d'une piste** appelle `recordAudio` directement (`AppRoot.kt:4535`) : après avoir touché B pendant que A joue, la prise se pose sur B et remplace le clip de A sur cette piste. Rien n'est perdu (« Prise précédente ») et c'est le même résultat musique arrêtée. La phrase du rapport « ne remplace plus celle d'une autre » est donc trop large : elle vaut pour ● du haut et « rechanter des mesures ».
4. **395 au micro** : la prise est finie et gardée, elle ne continue pas (avoué au rapport).

## Contrôlé
- Les douze points suivis dans le code ; ■ coupe toujours net ; aucune prise perdue ; rien trouvé côté Live, export, remix ni autre projet ouvert.
- Fichiers interdits intacts ; aucun texte neuf, aucun test sauté ni ancien test modifié ; aucun secret ni audio.

## Limites des tests
- 395 (notes) se joue sans moteur, sans note tenue ni note jouée après le Départ.
- 401 prouve l'arrêt côté appli, pas l'effet dans le moteur (vérifié par lecture, `Engine.cpp:476`).

## Vérifications du lot sur le code relu
- Self-test : vert, 401 verts, 0 rouge, 168 sautés.
- Garde transverse : 48 classes, 757 tests, verte ; partie « langues » rouge sur `I18nCatalogTest#noTranslationIsLeftUnused` seulement, rouge hérité (trois clés de `tuto_house.json`).
- Pré-vol avant relecture : PRÊT.

Verdict : 0 bloquant, 0 grave

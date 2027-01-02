# REP-BANC-BASES : rapport

Fiche : `docs/lots/REP-BANC-BASES.md`. Branche : `eq/rep-banc-bases`. Rien n'est « corrigé » : tout est « tenté ».

## Défauts

- **BASES-1**, tenté. Rouge puis vert 24c163145 (`SinceTheReview`, 4 tests, vraie porte et vrai pré-vol). Cause : les bases communes réunies en mémoire gardaient leurs marques de conflit. Rejeu réel sur `eq/rep-decoupe-approot` (six bases, HEAD b778fb081) : l'ancienne porte refuse « changed after the review », la nouvelle passe ses contrôles. L'autre moitié de la phrase est tenue par des tests : un fichier vraiment changé, remis ou perdu est dit (seules exceptions connues : voir « Limite de BASES-1 »).
- **BASES-1, trouvé en route**, tenté : le pré-vol taisait un fichier partagé remis à son texte relu après la fusion, alors que la porte le refusait. Il le dit maintenant.
- **BASES-1, relecture 1 (grave)**, tenté. Rouge 5ae90af01, vert c9f77b0d7. Un lot bâti sur deux lots qui se contredisent, puis refusionnés sans conflit après la relecture, était encore dit « changé ». La porte et le pré-vol rejouent maintenant en mémoire, sur le commit relu, les fusions faites depuis : un fichier identique au rejeu n'a pas été écrit par l'équipe. Le rejeu ne sert que si chaque fusion se refait sans conflit et n'apporte que des commits déjà dans l'intégration ; au moindre doute, l'ancienne lecture seule décide. Il règle aussi le fichier renommé par l'intégration, et y dit un travail relu défait, qui passait avant.
- **BASES-1, relecture 2 (grave)**, tenté. Rouge d790009ac, vert 74b70b008. La première réparation ne réunissait que les bases neuves : elle taisait une ligne du registre (ou d'un json) du lot du dessous, défaite à la main après la relecture, que l'ancienne porte refusait. Cette règle est retirée : l'ancienne lecture est revenue, sur toutes les bases (en cas de panne de git : voir « relecture 5 »), et seul un fichier identique au rejeu est innocenté. Rejoué sur `rep decoupe-approot` (c0b2457e2 sur b778fb081), vraie porte : l'ancienne refuse 70 fichiers, la nouvelle passe la relecture et fusionne.
- **BASES-1, relecture 3 (grave, déjà là avant ce lot)**, tenté. Rouge « a reviewed line of the register… », vert 293d5d201. Une ligne du registre relue puis remise à son ancien texte, ou l'ancienne remise en double, passait en silence ; un json réécrit avec les mêmes valeurs aussi. Quand le rejeu réussit, tout fichier qui en diffère est maintenant dit. Une panne de `git rev-list` ouvrait la porte ; elle laisse maintenant l'ancienne lecture décider. Comparé à l'ancienne règle sur les 14 dernières équipes entrées : aucune fausse alerte.
- **BASES-1, relecture 4 (grave, fait par la réparation d'avant)**, tenté. Rouge et vert « a reviewed line of the register is not lost… ». Sans rejeu, une ligne relue pouvait disparaître si l'intégration avait ajouté une autre ligne de mêmes quatre premières cases. Elle ne le peut plus que si l'intégration a changé cette ligne-là aussi (la sienne reste alors seule).
- **BASES-1, relecture 5 (grave)**, tenté. Rouge et vert « ancestors git cannot put together never open the way ». Quand git échouait à réunir plusieurs bases communes, la porte se rabattait sur une seule : le travail venu de l'autre base, défait après la relecture, n'était plus vu. Une panne de `git merge-tree` le faisait déjà avant ce lot ; une panne de `git commit-tree` ou du calcul de la date, depuis ce lot. Maintenant la porte s'arrête et le pré-vol dit RECALÉ. Et une ligne écrite deux fois dans le registre, dont le lot relu avait retiré un exemplaire, n'est plus dite changée à tort.
- **BASES-2, relecture 1 (grave)**, tenté, mêmes commits. Depuis un atelier en retard sur l'intégration, `pre-vol.sh tour a z y` oubliait `a` après `z` et taisait un conflit entre `a` et `y`. Tout ce qui a été essayé reste ; si ce qui est ouvert ne se fusionne pas avec l'intégration, c'est RECALÉ.
- **BASES-2**, tenté. Rouge 1b41d17ae, vert 080412cbc (`AlreadyIn`, 9 tests). Cause : joué depuis l'atelier du lot, le pré-vol prenait la branche ouverte pour l'intégration ; elle se contenait elle-même, et tous les autres contrôles se comparaient à elle-même, donc passaient à vide. Même effet pour un lot donné après un lot bâti sur lui. Rejeu réel, `bentest neuf` depuis son atelier : 37 commits d'intégration manquants, fusion sans conflit.
- **BASES-3**, lots p : tenté. Rouge 9fa6128fc, vert c8c6bf955 (`ControlSeat`, 6 tests). Cause : le siège était cherché dans `sieges/p/`, le banc l'écrit dans `sieges/petites/`. Rejeu réel : `p 01`, siège p01a accepté.
- **BASES-3**, lots t18 : déjà fait, preuve `ControlSeat.test_the_seat_of_a_t18_or_a_tour_lot_is_found`, vert avant la correction.

## À savoir pour le chef

- `eq/t18-10` reste refusé, à raison : son siège t1810c a joué 6dff00539c, avant la dernière retouche du tuto (e6ffffb6). Il faut le rejouer.
- `eq/p-01` a d'autres refus réels au 30/12 : un fichier partagé avec `eq/p-02` (`i18n/ar/p_02.json`) et des fichiers hors de sa liste.
- Un pré-vol joué depuis l'atelier d'un lot disait oui à vide. Il refuse maintenant pour de vrai, y compris « ancienne base » avant la relecture : c'est voulu.
- Il lit l'intégration telle qu'elle est ici : sans `git fetch`, il compare à une intégration plus ancienne (jamais un faux « déjà dans »).

- Limite de BASES-1 : après la relecture, une fusion de l'intégration réglée à la main, ou un lot précédent pas encore entré, sort du rejeu. L'ancienne lecture décide alors, avec ses refus à tort possibles quand les bases se contredisent : gardés exprès, faute de règle sûre. Quand le rejeu ne peut pas servir (ces cas, ou une commande git en panne), un json réécrit avec les mêmes valeurs, ou les lignes du registre remises dans un autre ordre, ne sont pas dits. En mode boost, une capture changée ne l'est jamais (règle d'avant ce lot).
- Lot du tuto bâti sur un autre sans toucher lui-même au tuto : le siège du lot du dessous est accepté pour lui (tuto identique). C'était déjà le cas des lots t18, ça l'est maintenant des lots p.
- Un lot déjà dans un paquet où son conflit a été réglé à la main est dit RECALÉ : il est comparé à l'intégration, où ce conflit existe toujours.
- Trois gardes du rejeu n'ont pas de test à elles (premier parent, fusion à plus de deux parents, fusion en conflit) : retirées une à une, les tests restent verts. Elles ne font que renvoyer à l'ancienne lecture.
- `test_portes_bases.py` (35 tests) joue ses cas à quatre côte à côte : 60 s au lieu de 190. Il est dans la partie 1 des contrôles rapides, la plus courte ; mesuré ici, les deux parties en même temps : 330 s et 287 s, sous les 8 minutes.
- La date fixe des commits faits en mémoire n'a pas de test à elle : retirée, les tests restent verts (le rejeu suffit). Gardée pour l'ancienne lecture.

## Règle proposée (à écrire par le chef)

- « Le pré-vol se joue depuis l'atelier de l'intégration, ou depuis celui du lot pour ce seul lot (les autres y seraient comparés à ce lot, sans avertissement) ; avant, `git fetch origin` de l'intégration. »

## Tests et chemins

tests: aucun : lot du banc seul (scripts et leurs tests Python et shell), aucun code de l'appli ni test Gradle changé

fichiers: scripts/bench/fusion-equipes.sh, scripts/bench/pre-vol.sh, scripts/bench/test_portes_bases.py, scripts/bench/test_pre_vol.sh, scripts/ci/controles-rapides.sh

chemin: Banc, contrôles d'un lot avant sa fusion | test: scripts/bench/test_portes_bases.py

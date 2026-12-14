# Tour 9, lot EC17S17 : relecture neuve

Relu : 3e640f92

Relecteur neuf (sous-agent, à l'aveugle) sur `git diff origin/ccr-80af1a1b-mn0wec...3e640f92` (RemixScreen.kt, Ec17ThumbRowAfterSeparationTest, S17TutoRollBringsDottedTest, rejeu t9-s17, rapport). Passe précédente (sur 62594c7d) : un bloquant, l'oracle t9-s17 touchait la note au lieu de la tirer (le défaut trié S17 est une note longue tirée) ; corrigé en 3e640f92 (glisse 108 648 → 200 648, oracle tenu).

Contrôlé : page Remix normale inchangée (la rangée du pouce porte la chanson) ; page courte, un seul `cut_song_<id>`, celui de la carte, et l'écran de découpe s'ouvre ; l'oracle t9-s17 distingue le défaut (« le rouleau défile, pas de note » laisse 10) ; tous les fichiers du diff sont dans « fichiers: ».

rejeu changé : t9-s17-glisse-pointille : l'oracle venait d'un siège à 2 notes restantes ; depuis l'amenée tuto:detroit:5 il en reste 10 ; gestes tuto_need, tuto_notes_left, glissé sur la première note pointillée ; oracle « Faltam tocar 9 notas pontilhadas », absent « … 10 … »

Mineur : S17TutoRollBringsDottedTest touche la note (le glissé n'est prouvé que par le rejeu) et son KDoc cite l'ancien « Falta tocar 1 ».
Mineur : `tour-9-ec17-s17-rapport.md` (rapport du lot d'origine) dit encore le rejeu s17 non tenu : historique, dépassé par `tour-9-ec17s17-rapport.md`.
Mineur : la seconde moitié de S17 (« Eu faço » reboucle) n'a ni test ni rejeu ; dite dans « Ce qui n'est pas vert ».

Verdict : 0 bloquant, 0 grave

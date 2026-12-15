# Tour 9, lot EC17S17 : relecture neuve

Relu : b9e1545f

Relecteur neuf (sous-agent, à l'aveugle) sur `git diff origin/ccr-80af1a1b-mn0wec...3e640f92` (RemixScreen.kt, Ec17ThumbRowAfterSeparationTest, S17TutoRollBringsDottedTest, rejeu t9-s17, rapport). Passe précédente (sur 62594c7d) : un bloquant, l'oracle t9-s17 touchait la note au lieu de la tirer (le défaut trié S17 est une note longue tirée) ; corrigé en 3e640f92 (glisse 108 648 → 200 648, oracle tenu).

Contrôlé : page Remix normale inchangée (la rangée du pouce porte la chanson) ; page courte, un seul `cut_song_<id>`, celui de la carte, et l'écran de découpe s'ouvre ; l'oracle t9-s17 distingue le défaut (« le rouleau défile, pas de note » laisse 10) ; tous les fichiers du diff sont dans « fichiers: ».

Passe sur 58b1a58e et b9e1545f (sous-agent neuf, à l'aveugle) : les deux entrées KNOWN_SKIPS de `scripts/ci/shards.py` (Benjamin 1A, 2026-12-15) nomment deux sièges HumanTester concrets ; hors siège, seul le `drive()` hérité saute (assumeTrue -Phuman.dir), d'où 1 par classe ; forme et ordre comme les voisines ; `shards.py selftest` et `policy` OK ; « fichiers: » couvre les 26 fichiers du diff, shards.py compris.

Venus de banc-rejeux (mêmes raisons, relecture `tour-9-bancrejeux-relecture.md`) :
rejeu changé : t4-26-prise-clavier : « retour » ferme maintenant l'assistant (44488e404), la liste des sons s'ouvre sur la famille de la piste (a1594e2f0) ; cmd-14 en attente, cmd-27 sur plaits_sounds_5 ; oracle inchangé
rejeu changé : t6-ec17-un-bout-courbe : le téléchargement ouvre seul le choix du morceau (DIALOG-57) ; cmd-9 en attente ; tenu avec le correctif de RemixScreen.kt de ce lot
rejeu changé : t6-ga14-phrases-batterie : DIALOG-57 au cmd-5, défilement aux cmd-16 à 18 ; oracle sur le texte de SONS-57 (cbcd24247), même promesse
rejeu changé : t6-ha19-cases-panneau : tag tuto_next_big renommé tuto_next (62f5c9a23)
rejeu changé : t9-75-kit : même renommage (62f5c9a23) ; stable grâce à -Pdefault.sounds=0
rejeu changé : t9-d13-volume-cible-id : cible propre au style, Klub −7 LUFS (a13659ecf) ; absent « [coupé] » gardé
rejeu changé : t9-d13-volume-cible-nl : même cause, « Auto (Boom bap) · −10 LUFS » (a13659ecf) ; absent « [coupé] » gardé
rejeu changé : t9-s17-glisse-pointille : l'oracle venait d'un siège à 2 notes restantes ; depuis l'amenée tuto:detroit:5 il en reste 10 ; gestes tuto_need, tuto_notes_left, glissé sur la première note pointillée ; oracle « Faltam tocar 9 notas pontilhadas », absent « … 10 … »

Mineur : S17TutoRollBringsDottedTest touche la note (le glissé n'est prouvé que par le rejeu) et son KDoc cite l'ancien « Falta tocar 1 ».
Mineur : `tour-9-ec17-s17-rapport.md` (rapport du lot d'origine) dit encore le rejeu s17 non tenu : historique, dépassé par `tour-9-ec17s17-rapport.md`.
Mineur : la seconde moitié de S17 (« Eu faço » reboucle) n'a ni test ni rejeu ; dite dans « Ce qui n'est pas vert ».

Verdict : 0 bloquant, 0 grave

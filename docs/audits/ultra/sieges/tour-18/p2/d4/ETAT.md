# Tour 18, paquet 2, discussion 4 : état

- Code testé : `308c62f7447d11ffa23755ca7d52f796996da0ff` (figé ; aucune fusion jusqu'au « fini »). Les commits suivants de la branche ne touchent que ce dossier.
- À jouer : rien. Lots G et H finis, 12 sièges sur 12.

## Lot G : fini (2026-12-24)
- Code testé : `b0f115eec75472a1fd74afb7fd573e57f4a5181c` (appli et banc de `308c62f7447d11ffa23755ca7d52f796996da0ff`, seuls des fichiers de sièges en plus).
- Self-test : vert, 369 verts, 0 rouge, 0 en quarantaine, 136 sautés. Le même a servi aux six sièges : d, e, f n'ont pas été refusés.
- Sièges finis : 6 (a à f). Coupés par le banc : 0. À rejouer : 0.

| Siège | Gestes comptés | Verdict du banc | Création (dite par le siège) | Fonctions notées |
|---|---|---|---|---|
| Ga | 106 | réussie | finie | 6 sur 6 (dont RYT-094 et RYT-095 « pas jugé ») |
| Gb | 81 | réussie | finie | 6 sur 6 (dont RYT-042 « pas jugé ») |
| Gc | 106 | réussie | finie | 6 sur 6 |
| Gd | 94 | réussie | finie | 6 sur 6 (dont SYN-112 « en partie ») |
| Ge | 101 | partielle : un son sur une seule piste avec des notes | finie | 6 sur 6 |
| Gf | 84 | réussie | en partie | 6 sur 6 |

Total : 572 gestes, 36 lignes de fonction sur 36.

### À trancher par le tri (rien n'est tranché ici)
- RYT-079 (mal jugée en vague 1), siège Ga : trouvée seul, marche, facile 5, faite 4, preuve #15.
- Ga : RYT-095 introuvable après environ 40 gestes ; RYT-094, l'annulation n'a jamais été vue agir, le téléchargement étant déjà fini à l'écran suivant.
- Gb : RYT-042, le sélecteur du banc n'offrait aucun fichier ; le but « rythme » était presque déjà posé au départ.
- Gd : le siège dit trois prises, le banc en compte une sur une piste audio.
- Ge : le siège dit avoir vu le réglage changé (écran 77) et le son gardé (écran 84) ; le banc ne voit un son que sur une seule piste.

### Incidents et écarts à la consigne
- Aucun plantage ni gel dans `mesures.json`. Images refusées à Gc et Ge (plafond atteint), écrans lus alors en texte.
- e et f sont partis avant d ; jamais plus de trois sièges à la fois.
- Gestes envoyés ensemble, d'après les sièges et ma lecture (`lotG/incidents-lot.tsv` n'en relève aucun) : Ga quelques-uns, Gb #4-5, Gc #77-78, Gd #15-16, Ge #9-10 et #73-74, Gf #58-59. Gb, Gd et Gf ont aussi envoyé une commande ou une demande d'image en même temps qu'un geste.
- Ga a lu une fois son journal ; Gd et Gf ont relu journal et mesures après « fin ». Gf a écrit ses notes à la fin.
- Captures et journaux de compilation hors de git : seul le texte y est.

### Coût
Environ 28 $ depuis l'ouverture, lot G compris. Estimation sur les jetons des journaux de la discussion et des sous-agents, au tarif public. Sous le seuil de 45 $.

## Lot H : fini (2026-12-24)
- Code testé : `6bb1ebf3291fbc38179b85f8c67065a6380053c3` (appli et banc de `308c62f7447d11ffa23755ca7d52f796996da0ff`, seuls des fichiers de sièges en plus).
- Self-test : vert, 369 verts, 0 rouge, 0 en quarantaine, 136 sautés. Le même a servi aux six sièges.
- Sièges finis : 6 (a à f). Coupés par le banc : 0. À rejouer : 0.

| Siège | Gestes comptés | Verdict du banc | Création (dite par le siège) | Fonctions notées |
|---|---|---|---|---|
| Ha | 97 | réussie | finie | 6 sur 6 (dont MOR-011 et MOR-013 « en partie ») |
| Hb | 94 | réussie | finie | 6 sur 6 (dont LIV-095 « en partie ») |
| Hc | 60 | partielle : premier son en 2 gestes, visé 1 | en partie | 6 sur 6 (dont LIV-013 « en partie ») |
| Hd | 80 | partielle : 3 parties et 2 min non atteintes ; fichier partagé | finie | 6 sur 6 (dont ACC-096 « en partie », ACC-098 « pas jugé ») |
| He | 57 | partielle : 3 parties et 2 min non atteintes ; fichier partagé | finie | 6 sur 6 |
| Hf | 54 | partielle : 2 pistes sur 6, 0 partie sur 8 ; export fait | finie | 6 sur 6 (dont MOR-069 « pas jugé ») |

Total : 442 gestes, 36 lignes de fonction sur 36.

### À trancher par le tri (rien n'est tranché ici)
- Hb, LIV-095 : après être sorti et revenu dans Pad Live, « annuler » efface une boucle rangée sans question ni message (geste 39). Le siège avait lu des noms internes dans son journal : sa note « facile » est à prendre avec prudence.
- Ha : `retour` dans « Accords du morceau » efface les changements en attente sans question (geste 28, non rejoué) ; la vue d'une seule piste (MOR-011) n'a pas été trouvée, ce qui ne prouve pas qu'elle n'existe pas.
- Hc : le siège dit que le pad a sonné à son premier toucher (geste 4) ; le banc compte 2 gestes. Prises comparées par l'heure et le nombre de mesures, pas à l'oreille.
- Hd et He : le banc demande 3 parties et 2 min ; leur brief demande un son, une 2e partie et un partage, tous atteints selon les sièges.
- Hf : le banc compte 2 pistes et 0 partie ; l'écran 56 écrit 9 pistes et 11 parties, le morceau venant tout fait de « Make me a song ».
- ACC-098 : la vibration ne se sent pas au banc. MOR-069 : le siège dit que le banc ne sait pas enchaîner appui long puis glissé ; non vérifié.

### Incidents et écarts à la consigne
- Aucun plantage ni gel dans `mesures.json`. Hc : une image refusée (plafond) ; « attends 66 » n'a avancé le compteur que d'environ 35 s. Hf : export resté vers 96-97 % pendant deux gestes lents (30 s et 34 s), puis fini.
- d et f sont partis avant e ; jamais plus de trois sièges à la fois.
- Gestes envoyés ensemble, d'après les sièges (`lotH/incidents-lot.tsv` n'en relève aucun) : Ha #20-21, Hb #42-43, Hc #18-19-20, Hd #10-11, He #31-32, Hf #11-12. Ha, Hb, Hc, Hd et Hf ont aussi envoyé une lecture, une note ou une demande d'image en même temps qu'un geste.
- Hb et He ont lu leur journal pendant le jeu ; Hd et Hf l'ont relu après « fin ». Ha a relu ses écrans et le journal de sa discussion après « fin », avec un brouillon hors de son dossier.

### Coût
Environ 25 $ pour le lot H, même méthode d'estimation que pour le lot G.

## Total de la discussion
12 sièges finis sur 12, 0 coupé, 1 014 gestes, 72 lignes de fonction sur 72 (5 « pas jugé » : RYT-042, RYT-094, RYT-095, ACC-098, MOR-069). Coût : environ 53 $ (28 $ au lot G, 25 $ au lot H).

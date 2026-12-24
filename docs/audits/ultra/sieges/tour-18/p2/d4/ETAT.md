# Tour 18, paquet 2, discussion 4 : état

- Code testé : `308c62f7447d11ffa23755ca7d52f796996da0ff` (figé ; aucune fusion jusqu'au « fini »). Les commits suivants de la branche ne touchent que ce dossier.
- À jouer : lot H (a à f).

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

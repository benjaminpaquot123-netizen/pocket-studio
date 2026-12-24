# Tour 18, P = 2, D = 2 : état

Commit figé de l'appli : `308c62f7447d11ffa23755ca7d52f796996da0ff`.

## Lot C : fini
- Code testé : `bbd5cf7f7017902196c2c5eea5ebde71aae3ffd2` (le commit figé, plus les seuls briefs et dossiers de sièges dans `docs/`).
- Self-test : vert (369 verts, 0 rouge, 0 en quarantaine, 136 sautés).
- Finis : a, b, c, d, e, f. Coupés : aucun. À jouer : aucun.
- Les 6 sièges ont tourné sur un seul self-test avec `--max-workers=3` (d, e, f acceptés sans le refaire) ; banc fini en 12 min 48.
- Gestes (compteur du banc) : a 91, b 75, c 86, d 77, e 111, f 71 = 511.
- Fonctions des briefs : 36 notées sur 36 (28 oui, 6 en partie, 2 pas jugées : ACC-059, MOR-129), plus SYN-092 notée en passant par a et c.
- Coût : environ 25 $, calculé sur les jetons des transcriptions au tarif public ; estimation, pas une facture (`get_session` ne donne plus de coût). La droite de `PRIX.md` donne 30 $.

### Incidents du banc (causes non établies, à trier)
- `incidents-lot.tsv` vide : 0 gel, 0 plantage, 0 moteur absent.
- Verdict de mission du banc en désaccord avec ce que le testeur dit avoir vu : b (« aucune piste de synthé avec des notes », la 303 est faite), d (manque le son, la basse a changé aux écrans 50 et 54), f (« aucun fichier audio exporté », l'écran annonce « Gespeichert » aux écrans 63 et 70). Missions « partielles » aussi chez a, c, e.
- a : `tape` 8 fois donne 300 BPM à 556 comme à 700 ms.
- Sélecteur de fichiers sans fichier audio ; micro non ouvert dans l'accordeur ; f : pas de fichier de référence, spectre vide.
- `regarde image` refusé par le plafond : 3 fois chez d, 3 chez e.
- c : 86 gestes au compteur, 88 au journal.

### Écarts des testeurs
- Quelques gestes envoyés à deux dans un même message : a (7-8), c (3 à 5), d (20-21), e (7-8), f (13-14).
- b, c et d ont relu des fichiers de leur propre siège après `fin`.

## Lot D : à jouer (a, b, c, d, e, f)

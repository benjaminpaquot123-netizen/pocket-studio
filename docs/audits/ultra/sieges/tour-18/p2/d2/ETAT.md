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

## Lot D : fini
- Code testé : `75132bcc9106b5f0918fbc60988e0178810163ba` (le commit figé, plus les seuls briefs et dossiers de sièges dans `docs/`).
- Self-test : vert (369 verts, 0 rouge, 0 en quarantaine, 136 sautés).
- Finis : a, b, c, d, e, f. Coupés : aucun. À jouer : aucun.
- Les 6 sièges ont tourné sur un seul self-test avec `--max-workers=3` ; f a démarré avant e ; banc fini en 14 min 47.
- Gestes (compteur du banc) : a 77, b 102, c 79, d 64, e 116, f 58 = 496.
- Fonctions des briefs : 36 notées sur 36 (31 oui, 4 en partie : MOR-101, MOR-058, MOR-041, TUT-080 ; 1 pas jugée : MOR-098).
- Coût : environ 25 $ pour ce lot, environ 50 $ pour les deux, calculé sur les jetons des transcriptions au tarif public ; estimation, pas une facture.

### Incidents du banc (causes non établies, à trier)
- `incidents-lot.tsv` vide ; `mesures.json` : 0 gel, 0 plantage, 0 moteur absent.
- Verdict de mission du banc en désaccord avec ce que le testeur dit avoir vu : a (« structure » faite et « son » manquant, le testeur a changé les effets et jamais la structure), b (2 pistes et 0 partie comptées, l'écran affiche 6 pistes et 9 parties).
- Missions « partielles » aussi chez d (premier son en 9 gestes, visé 1), e (manque la mélodie, que la création demandait de ne pas mettre), f (morceau choisi court, moins de 2 min). Mission réussie : c.
- f : « L'écoute n'a pas pu démarrer » dans Mes fichiers, deux fois (gestes 32 et 33) ; appli ou banc, non établi.
- Compteurs : b 108 gestes selon le testeur, 102 au banc ; e 118 et 116 ; f 61 et 58.

### Écarts des testeurs
- Quelques appels envoyés à deux dans un même message malgré la consigne, chez les six ; deux gestes ensemble chez b (6-7), d (56-57), e (107-108), f (5-6).
- a et f ont relu des fichiers de leur propre siège après `fin`.

## Bilan des deux lots
- 12 sièges finis sur 12, 0 coupé, 1 007 gestes, 72 fonctions notées sur 72 (59 oui, 10 en partie, 3 pas jugées).

# Lecture : série tuto 0.22.1-2 (lot U, 6 sièges)

- Code de l'appli testé : `ccr-80af1a1b-mn0wec` à `e030357bb` (les rapports nomment `5e6dcaa3`, commit du banc posé dessus : sièges et briefs seuls, aucun code de l'appli).
- Lot : `lotU/` (sièges g à l de la fiche = Ua à Uf ici).
- Banc : selftest vert sur ce code et ces sièges : 357 verts, 0 rouge, 0 en quarantaine, 131 sautés (`lotU/selftest.ok`).
- Sources : `lotU/<x>/rapport.md`, `lotU/<x>/mesures.json`, images revues par chaque siège.

## Résultats par siège

| Siège | Série | Profil | Langue, appareil, police | Bravo | Gestes (banc) | Chapitres hésités | Chapitres bloqués |
|---|---|---|---|---|---|---|---|
| a (g) | simple | curieux | it, phone, 100 % | oui (écran 184) | 168 | 1, 3, 5, 6, 7, 11 | — |
| b (h) | simple | débutant | nl, petit téléphone 360, 130 % | oui (écran 207) | 193 | 2, 3, 5, 7, 11 | — |
| c (i) | simple | curieux | fr, phone, 200 % | oui (écran 219) | 201 | 1, 5, 9, 11 | 3 (débloqué par « Montre-moi ») |
| d (j) | pro | pro | en, phone, 100 % | oui (écran 270) | 251 | 1, 5, 7, 11, 14 | — (« I'll do it » aux ch5, 7, 11) |
| e (k) | pro | pro | es, tablette 8, 100 % | **non** | 257 | 3, 4, 5, 8, 12, 14 | **17/17 Partage** |
| f (l) | pro | confirmé | pt-BR, phone, 130 % | **non** | 238 | 6, 7, 13, 14 | **16/16 Partage** |

- Simple : **Bravo 3/3**. Aucun chapitre resté bloqué ; un blocage passé avec « Montre-moi » (c, ch3).
- Pro : **Bravo 1/3**. Les deux échecs (e, f) tombent sur la **même dernière étape** : « Partage ta musique ». L'export M4A réussit, « Partager » est touché 3 fois, aucun sélecteur d'appli ne s'ouvre, l'écran reste sur « Presque fini ! Il te reste 1 étape ». Chez a, b, c et d le banc a bien reçu la demande de partage (ligne `PARTAGE …m4a` du journal, étape validée) ; chez e et f l'appli n'a envoyé **aucune** demande de partage (`gestes_premier_partage: null`) : c'est l'appli, pas le banc (voir B5).
- L'oracle écrit « reussie » pour e (16/17) et f (15/16) sans Bravo : défaut de banc connu B1, pas touché.
- e a eu le parcours « house » (17 chapitres), les autres « techno » (15 en simple, 16 en pro).

## Défauts uniques

| # | Défaut | Sièges | Gravité max | App / banc | Phrase vue par l'utilisateur | Connu ? |
|---|---|---|---|---|---|---|
| U1 | Dernière étape « Partage ta musique » jamais validée : export fait, « Partager » sans sélecteur d'appli, pas de Bravo | e, f | bloquant | app (aucune demande de partage émise ; e et f avaient eu un export long, 20 à 30 s) | « Je touche Partager, rien ne s'ouvre et le tuto me dit qu'il reste 1 étape. » | déjà connu T19 |
| U2 | Le panneau du tuto cache ce qu'il montre (cases des pas, Kick, carte et courbe, Cutoff, Add, Swing, CURVAS/Grabar, boutons G/H, « Entendi ») | b, c, d, e, f | grave | app | « La consigne me montre un bouton que le panneau cache. » | déjà connu T9 (élargi : nouvelles zones, toutes séries) |
| U3 | Notes visées hors écran ou sous le panneau (ch5, ch7, arpège ch8), défilement sans fin | a, b, d, e, f | grave | app | « On me dit de toucher une note que je ne vois pas. » | déjà connu T4 |
| U4 | Ch11/12 : la liste « + partie » remonte à chaque ajout, le bouton passe sous le panneau ; partie vide « H » créée par erreur | a, b, c, d, e | grave | app | « La liste bouge sous mon doigt, j'ajoute la mauvaise partie. » | déjà connu T3 |
| U5 | « Je le fais » ne fait que naviguer (ch13, 14, 15 pro) ; au ch7 pro il efface les notes déjà posées | e, f | grave | app | « J'appuie sur Je le fais, l'appli ouvre l'écran mais ne fait rien, ou efface mes notes. » | navigation : déjà connu T37 (élargi aux ch13-15) ; effacement des notes : **neuf** |
| U6 | La grille saute après la 1re note (basse ch5, hi-hats ch4 house) ; des notes fausses sont validées quand même | c, e | grave | app | « La grille bouge, mes notes tombent à côté et le tuto les accepte. » | saut : déjà connu T8 ; validation de fausses notes : **neuf** |
| U7 | Accords validés avec des notes seules (ch6 pro) | d | moyen | app | « J'ai posé une seule note et le tuto dit que l'accord est bon. » | **neuf** |
| U8 | Grille invisible à l'ouverture du ch6 pro | f | grave | app | « L'écran des notes s'ouvre vide, je ne vois aucune case. » | déjà connu T38 (ch2 en série 1, ch6 ici) |
| U9 | Notes de basse copiées à retaper (ch5 pro) | d, e | moyen | app | « Le tuto me redemande des notes que j'ai déjà copiées. » | déjà connu T21 |
| U10 | Compteur de notes faux (« Encore 1 » contre 7, « Encore 2 » pour 3) | a, b, c | moyen | app | « Le compteur ne dit pas le même nombre que la consigne. » | déjà connu T5 |
| U11 | « Doux » demandé sans dire « appui long » ; le toucher efface le coup | a, c | grave | app | « Je touche la case pour la rendre douce et elle s'efface. » | déjà connu T6 |
| U12 | Faux « Exemple passé sans l'écouter » | a, c, e | moyen | app | « On me dit que j'ai sauté l'exemple alors que je l'ai écouté. » | déjà connu T1 |
| U13 | Textes coupés à 130 et 200 % (en-têtes, aides, CURVAS, réglages) | b, c, e, f | moyen | app | « Les textes finissent par … et je ne lis pas la fin. » | déjà connu T2 |
| U14 | Petits glissés ignorés : Swing, faders du Mix (moins de 30 px) | d, e | moyen | app | « Je glisse le curseur et rien ne bouge. » | déjà connu T10, T11 |
| U15 | Tempo 120 au lieu de 132 | c, f | moyen | app | « La consigne dit 132, l'écran montre 120. » | déjà connu T29 |
| U16 | Carte « Télécharger le kit » sur chaque étape, coupe la consigne | a, c, d | moyen | app | « Une carte de kit revient et cache la consigne. » | déjà connu T15 |
| U17 | Jargon non expliqué en simple (BPM, kick, Fa phrygien, Plaits, LUFS, Terzina, mes., −∞) | a, c | moyen | app | « Je ne comprends pas ces mots. » | déjà connu T7 |
| U18 | Anglicismes et mots faux dans les langues (rumble, clap, stab, slider, Velocity ; « Fuerza », « Añádelos », « Intensidad » en pt-BR, « Envío eco » contre « Envío de eco ») | a, e, f | mineur | app | « Ce mot n'est pas dans ma langue ou ne dit pas la même chose qu'à l'écran. » | déjà connu T18, T32 (« Intensidad » espagnol en pt-BR : neuf dans la liste mais même famille) |
| U19 | Mots techniques faux en pro (« pump » au lieu de sidechain, ride, off-beat) et renvoi à « Make me a song » | d | mineur | app | « Le terme n'est pas le bon pour un producteur. » | déjà connu T28, T30 |
| U20 | En-tête figé « Intro mes. 1/128 » | f | mineur | app | « L'en-tête reste sur Intro 1/128. » | déjà connu T31 |
| U21 | Ch5 house : « la mesure 4 revient à La » mais les notes partent de Ré, libellé Do2 puis Do3 | e | moyen | app | « La consigne ne correspond pas aux notes demandées. » | **neuf** |
| U22 | Ch11 house : l'Intro doit être sans la boucle mais garde l'Acid 303 | e | moyen | app | « On me dit que l'Intro est sans boucle, je l'entends encore. » | **neuf** (voisin de T17) |
| U23 | Ch14 house : « Accords : règle-le ici » affiché dans la fiche du Clap, le curseur règle le Clap | e | moyen | app | « On me dit de régler les accords ici, mais le curseur règle le Clap. » | **neuf** |
| U24 | Pas de bouton « Aller à Drop 2 » au ch13 | e | mineur | app | « Je ne sais pas comment aller à Drop 2. » | **neuf** |
| U25 | Ch4 : « plus doux » validé à 100 % sans rien adoucir | f | moyen | app | « On me demande plus doux, le tuto valide sans que j'aie rien changé. » | déjà connu T14 |
| U26 | « Chapitre 8/15 » absent, « Bravo, chapit… » coupé (ch12) | c | mineur | app | « Je ne sais pas où j'en suis dans le tuto. » | déjà connu T36 |
| U27 | Consignes de position fausses : « note basse » alors que la note entourée est en haut (a ch6), « 1 mesure » dite contre 4 (d ch13), mesure 2 non annoncée (e ch3) | a, d, e | mineur | app | « La consigne ne dit pas où est la note ou la mesure. » | voisin de T16, **neuf** pour d et e |

## Compte

- 27 défauts uniques : 1 bloquant (U1), 9 graves, 11 moyens, 6 mineurs.
- Déjà connus (série 1) : 21 (dont 4 élargis : U2, U5, U6, U8) ; neufs : U7, U21, U22, U23, U24, U27 (en partie), plus les volets neufs de U5 (« Je le fais » efface les notes) et U6 (fausses notes validées).
- Aucun défaut de la série 1 n'est vu comme corrigé par ces 6 sièges : T1 à T11, T14, T15, T18, T19, T21, T28 à T31, T36, T37 et T38 sont revus.
- Retiré : le changement de titre du projet chez e est voulu et annoncé (« Partager renomme aussi le projet »).

## Incidents du banc

| # | Incident | Sièges | Note |
|---|---|---|---|
| B1 | L'oracle écrit « reussie » sans Bravo (e 16/17, f 15/16) | e, f | défaut connu, non touché (fiche) |
| B2 | Texte différent de l'image (« Chapitre suivant » absent du texte, gestes 30 et 54) | a | déjà connu B2 |
| B4 | Outils hors human-act (ls, cat) au départ ; lecture du brief après la fin | a, b, c, e | déjà connu B4 |
| B5 | Hypothèse « le banc n'a pas de sélecteur de partage » écartée : il simule le partage (a, b, c, d). e et f ont eu un premier écran très lent (629 et 683 s de JVM, machine chargée) et un export de 20 à 30 s | e, f | piste pour U1 : un export long fait sauter la demande de partage ; à prouver par un test sans banc |
| B6 | Gestes 115-116 mal écrits dans le journal | c | mineur |

## Relecture à l'aveugle

Sous-agent neuf : tableau vérifié contre mesures.json et rapports (une correction : d ch13 compris) ; images revues : e 270 et f 260 sans Bravo, d 270 Bravo, e 90 (U21, confirmé en partie : « revient à La » coupé à l'écran) ; U23 appuyé seulement par le texte (écran 232 sans image). Il a réfuté l'hypothèse banc de B5 (journaux : PARTAGE absent chez e et f), ajouté T14, T36 et U27, retiré le titre changé, élargi U6. Corrections appliquées.

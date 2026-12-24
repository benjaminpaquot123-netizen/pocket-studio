# Tour 18, paquet 3, discussion 5 : état

- Commit testé (figé) : `308c62f7447d11ffa23755ca7d52f796996da0ff` ; seuls des fichiers de sièges s'y ajoutent, aucune fusion.
- Lots : I (a à f) et J (a à f), 12 sièges. À jouer : 0. Finis : 12. Coupés : 0.
- Fonction mal jugée en vague 1 présente ici, à noter en premier : TUT-015 (siège Jd).

## Lot I : fini (2026-12-24)

Code testé : `18777196419e37cf09d6ead906f340878c7a661c` (appli et banc de `308c62f7447d11ffa23755ca7d52f796996da0ff`, seuls des fichiers de sièges en plus).
Self-test : vert, 369 verts, 0 rouge, 0 en quarantaine, 136 sautés ; juge du chantier : 293 écarts (indicatif).
Sièges finis : 6. Coupés : 0. À rejouer : aucun. Ni gel, ni plantage.

| Siège | Gestes comptés | Verdict du banc | Création (dite par le siège) | Fonctions notées |
|---|---|---|---|---|
| Ia | 80 | mon-morceau : réussie | finie | 6 sur 6 |
| Ib | 116 (budget épuisé) | synthe : partielle (un son sur une seule piste avec des notes) | en partie | 6 sur 6 |
| Ic | 80 | exports : partielle (manque club, −9,0 LUFS ±1, crête ≤ −1 dBTP) | finie | 6 sur 6 |
| Id | 107 | remix-voix : réussie | en partie | 6 sur 6 |
| Ie | 56 | simple : réussie | finie | 6 sur 6 |
| If | 71 | projet-vide : partielle (2 pistes sur 6, 0 partie sur 8, export fait) | finie | 6 sur 6 |

Total : 510 gestes, 36 fonctions notées sur 36.

### À trancher par le tri (rien n'est tranché ici)
- Ic, export club : l'appli affiche « niveau atteint (club) » pour la boucle WAV (écran 75), le banc dit que le club manque ; il ne cite que le M4A streaming (−14,0 LUFS, crête −2,1 dBTP).
- Ic, REM-118 : le début de la sélection de mesures semble ignoré. À 126 BPM, 66-72 et 36-72 affichent 2 min 20, 36-42 affiche 1 min 23. Durées lues à l'écran, pas mesurées sur le fichier.
- If, verdict : le banc compte 2 pistes et 0 partie, l'écran 67 montre 7 pistes, 21 sections et 9 parties. Écart non expliqué.
- If, MOR-058 : non vérifiable au doigt, le banc ne sait pas faire « appui long puis glisser ».
- Ia, TUT-077 : « Annuler » non jugeable, le téléchargement finit avant le toucher (gestes 17, 29, 80). ACC-021 non jugé : un projet existait déjà.
- Ib, MOR-105 : introuvable en Mode simple, trouvé en Pro.
- Id, REM-015 « en partie » : suppression de la chanson séparée refusée, quatre morceaux s'en servent (dont un à la corbeille) ; suppression aboutie jamais vue, le sélecteur du banc ne propose que la même chanson (geste 103).

### Incidents et écarts à la consigne
- `incidents-lot.tsv` ne contient que son en-tête : les incidents se lisent dans la section `incidents-banc:` de chaque `rapport.md`. Cause non cherchée.
- Les six sièges ont au moins une fois envoyé deux gestes, ou un geste et une image, sans lire l'écran entre les deux. Le pire : Ia, cinq gestes, écrans 67 à 71 tombés dans Structure, rien d'appliqué.
- Plafond d'images atteint : Ia, If. Ib : une image prise 4 gestes après la précédente ; budget clos au toucher de « ? » (118) sans rendre l'écran.
- Ic : écran presque vide au geste 8, complet après une attente. Id : un glissé sans effet (22, élément posé au-dessus).
- Id : notes prises une seule fois au lieu de toutes les 40 gestes ; contexte résumé vers l'écran 87, les écrans d'avant sont cités d'après ce résumé.

### Coût
Environ 25 $ (estimation : jetons relevés × tarif public ; `get_session` ne donne plus de montant), dont environ 22 $ pour les six sièges. Sous le seuil de 45 $.

## Lot J : fini (2026-12-24)

Code testé : `5f122ea90f82747f333012802c6d3e75de841754` (appli et banc de `308c62f7447d11ffa23755ca7d52f796996da0ff`, seuls des fichiers de sièges en plus).
Self-test : vert, 377 verts, 0 rouge, 0 en quarantaine, 144 sautés ; juge du chantier : 293 écarts (indicatif).
Sièges finis : 6. Coupés : 0. À rejouer : aucun. Ni gel, ni plantage compté par le banc.

| Siège | Gestes comptés | Verdict du banc | Création (dite par le siège) | Fonctions notées |
|---|---|---|---|---|
| Ja | 106 | tuto-facile (amapiano, fr) : partielle, 3 chapitres sur 12, sans Bravo (le brief demandait d'arrêter puis de recommencer) | finie | 6 sur 6 |
| Jb | 191 | tuto-facile (pop, fr) : réussie, 15 chapitres sur 15, Bravo | finie | 5 sur 5 |
| Jc | 161 | tuto-pro (techno, zh-CN) : réussie, 16 chapitres sur 16, Bravo | finie | 5 sur 5 |
| Jd | 183 | tuto-facile (acid techno, tr) : partielle, 6 chapitres sur 11, sans Bravo | en partie | 6 sur 6 |
| Je | 126 | tuto-facile (house, en) : partielle, 11 chapitres sur 15, sans Bravo | finie | 5 sur 5 |
| Jf | 174 | tuto-facile (dubstep, nl) : réussie, 15 chapitres sur 15, Bravo | finie | 6 sur 6 |

Total : 941 gestes, 33 fonctions notées sur 33.

### À trancher par le tri (rien n'est tranché ici)
- TUT-015 (mal jugée en vague 1), Jd : « marche en partie ». Toute la batterie se monte en un chapitre (chapitre 2, acid techno, écrans 19 à 50) ; aucun chapitre qui monte tout le beat dans les deux tutos ouverts (acid techno, boom bap, ce dernier presque tout sauté).
- TUT-045, « Montre-moi » : Jc (zh-CN, Pro) « en partie », le doigt passe sur un titre ou entre deux onglets, la cible est sous le panneau (114). Jd et Jf : rien n'est expliqué dans la feuille du tempo, puis la valeur revient à l'ancienne (Jd 59, Jf 11 et 175). Jf la note « oui » grâce au chapitre 3.
- Je, TUT-029 : le texte dit de regarder la carte des parties, jamais visible à l'image (25, 28).
- Je, TUT-031 : « 1 · pads » refusé avec « no room for another part (24 at most…) » alors que le siège compte 7 parties (110, 112, 131) ; le bandeau couvre les onglets, « Got it » ne répond pas (112 à 118), appli ou banc : doute écrit par le siège.
- Je : « Not in order: the song starts with "Intro" » à côté du « Well done », l'Intro étant la première (116, 133).
- TUT-033, ranger les parties : marche chez Jc et Je, mais un ou deux glissements avant presque chaque ajout.
- Ja : la consigne parle du pad du shaker, la grille ouverte est celle du Charley (110). Ja aussi : un « Mon premier rythme » dans la corbeille, que le siège dit n'avoir pas jeté (102).
- Jf : la grille descend de 48 px quand une phrase apparaît, le second toucher tombe sur une autre case (28) ; tuto fini, toucher un chapitre ne le rouvre pas (170).
- Jd : au chapitre 3, « Montre-moi » promet une écriture pour de bon qui ne reste pas (71, 77) ; après une étape sautée, le Bravo est suivi de « encore à faire » (186).
- Je, TUT-027 : seulement nommer et vérifier ont été jugés, le chapitre 8 était déjà fait à l'arrivée.

### Incidents et écarts à la consigne
- `incidents-lot.tsv` ne contient encore que son en-tête : lire la section `incidents-banc:` des rapports.
- Les six sièges ont au moins une fois envoyé deux actions ensemble (gestes, ou geste et image). Le plus gros : Jd, gestes 13 à 15 d'un seul coup. Je, 110 : second toucher de « 1 · pads » sans avoir regardé l'image, ce doublon a pu ajouter un bandeau.
- Jb : une image refusée (une pour 5 gestes). Jc : 31 s pour préparer le fichier à partager (106).
- Des lectures et notes ont été faites hors `human-act.py` (brief, consignes, captures et rapport du siège), ce que la consigne attend.

### Coût
Environ 39 $ pour ce lot (estimation, même calcul que le lot I).

## Total de la discussion

12 sièges finis, 0 coupé, 0 rejeu ; 1 451 gestes ; 69 fonctions notées sur 69. Coût : environ 64 $ (sièges 60 $, coordination 4 $), estimation.

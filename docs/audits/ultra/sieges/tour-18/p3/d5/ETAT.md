# Tour 18, paquet 3, discussion 5 : état

- Commit testé (figé) : `308c62f7447d11ffa23755ca7d52f796996da0ff` ; seuls des fichiers de sièges s'y ajoutent, aucune fusion.
- Lots : I (a à f) et J (a à f), 12 sièges. À jouer : 6 (lot J). Finis : 6 (lot I). Coupés : 0.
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

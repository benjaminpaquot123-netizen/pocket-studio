# Tour 11 : sièges (code testé 25e225dfd)

Code testé 25e225dfd (ccr-80af1a1b-mn0wec). Les têtes de banc notées dans les dossiers (87ab9bec, dee2a89e, 9fb1f862, 77a9fcb4) n'ajoutent que `docs/` à 25e225dfd : l'appli jouée est bien 25e225dfd.
Selftest vert avant chaque lot (A, B, C : 338 verts, 0 rouge). 12 sièges, seuls sur la machine. Dossiers : `docs/audits/ultra/sieges/tour-11-sieges/lot{A,B,C}/`.

## Oracle par niveau

| Niveau | Sièges | Oracle |
|---|---|---|
| 0 curieux | Aa (fr), Cd (fr, police 200, d&b) | atteint (Aa 3 buts ; Cd bravo écran 207) |
| 1 débutant motivé | Ab (nl), Bb (tablette), Bc (synthwave), Bd (pt-BR, house), Cc (it, lo-fi) | atteint sauf Bd : pas de bravo, abandon écran 236 (« Faltam 3 etapas ») |
| 2 moyen | Ac (en, boucle), Ca (en, trap pro) | atteint pour Ac ; Ca arrêté au chap. 4/16 (gestes répétés du testeur, pas l'appli) |
| 3 confirmé | Ad (de), Cb (ja, techno pro) | atteint (Cb : 16 chapitres en 216 gestes) |
| 4 pro | Ba (es, pistes séparées) | atteint (3 buts, P100 tenue) |

Synthwave : le Couplet de l'exemple ne joue aucun tom (Bc, écrans 143 à 146, 0 case de tom) : t11-Bc-1 tenue.

## Défauts neufs

### Bloquants (2)
1. Bd chap. 5 (basse) : « Quand toutes les notes pointillées sont posées, l'étape est validée. » Aujourd'hui l'éditeur dit « Todas as notas pontilhadas estão no lugar » et le tuto reste bloqué (revu écran 236).
2. Bd « ir até lá » : « Toucher une étape non faite m'emmène sur sa piste, sa partie et sa mesure. » Aujourd'hui : reste sur Partager, puis Mélodie · Drop 2 · mesure 2 au lieu de Basse · mesure 1 (revu écran 235).

### Graves (7)
1. Bd chap. 6 (phone360, 130 %) : « Les accords à toucher restent visibles au-dessus de la carte du tuto. » Cachés dessous, étape jamais faite (non revu).
2. Écrans qui bougent sous le doigt (Bd, Cb, Cd) : « La grille et les boutons ne bougent pas pendant que je touche. » Sauts de 41 à 134 px, notes et parties posées par erreur.
3. Ad « Build-up davor » : « Après Erledigt, une partie Build-up de 4 mesures existe avant B. » Rien n'est ajouté.
4. Ad parties après la fin : « Une partie ajoutée se place avant la Fin et s'entend. » Elle va après Ende et le master tombe à 0.
5. Ba FLAC « sin limitador » : « Le texte sous FLAC dit la même chose que la puce choisie. » Il dit que le limiteur reste actif (P101 non tenue).
6. Bb tablette : « Enregistrer ma mélodie change la piste Mélodie et chaque piste du morceau est dans MES PISTES et le Mix. » Une nouvelle piste est créée ; Acid 303 absente des deux listes.
7. Robot, tuto techno chap. 3, à 200 % (et 130 % en fr/ja Pro), phone360 et pliable : « En arrivant sur l'étape, je vois au moins une rangée de la grille. » Aucune case visible, panneau replié (16 cas sur ar, hi, fr, ja, de).

### Mineurs (rangés pour le tri)
- Texte coupé : tablette (Sortie du Mix), 130 % (Compartilhar, pads), 200 % (consignes, boutons ; t11-Cd-1 non tenue), « Écouter mon morceau » (Bc).
- Kit : le tuto dit le kit du style chargé, l'écran dit « Perso » / « Estúdio » / « スタジオ » (P055 non tenue, Bc, Bd, Cb).
- Validation qui demande un geste non dit (Bd : « Copiar » pour les 8 notes) ; « Montre-moi » allume 4 cases au lieu de 3 (Bc chap. 12) ; « Show me » dit « Done! » puis défait (Ca).
- Ab : le Gids cache les pistes ; « Dupliceren » lié ; l'éditeur saute de partie pendant la lecture.
- Ac : boucle 1 → 4 mesures sans prévenir ; note hors gamme gardée (P028) ; appui long (P026).
- Aa : vérifications cachées sous « ↓ La suite » (P039) ; pas d'onglet Partager visible (P027).
- Ba : format qui revient à M4A, FLAC figé à 93 %, noms de fichiers en français, « Más archivos » sous le pied.
- Cb / Cc : fader et curseur swing trop sensibles ou qui ne glissent pas ; en-tête « Passo 1/6 » figé ; chapitres sans « Bravo » ; export qui renomme ; F♯ pour G♭ ; tempo 120 en lo-fi ; masculin pour une utilisatrice.
- Cd : barre pliée avec une consigne périmée ; téléchargement du kit sans « kit prêt ».

## « Tentés » constatés corrigés
- Synthwave sans tom au Couplet (t11-Bc-1).
- P059, P061, P062 tenues dans 4 tutos (Bc, Cb, Cc, Cd) ; P020, P030, P034, P038, P100, P105 tenues.

## Robot et écoute
- `scripts/bench/tuto-sweep.sh` : 0 chapitre bloqué (validation 0 ligne, texte 0 ligne) ; écran : 16 graves (techno chap. 3, grille cachée, ci-dessus), 10 textes coupés, 9 « amenée ratée » du banc. Détail : `docs/audits/ultra/sieges/tour-11-sieges/robot/`.
- `scripts/live-bench.sh` synthwave : 0 alerte, niveau −18,4 à −9,2 dBFS, courbe min 0,54.

## Verdict
BenStudio Test : NON GO : 2 bloquants (tuto Facile house, chap. 5), 7 graves.

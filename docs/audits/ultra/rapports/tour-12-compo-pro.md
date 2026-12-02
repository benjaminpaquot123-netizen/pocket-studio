code testé : 547302ee9 (le banc écrit 42e05e43, qui n'ajoute que de la documentation au-dessus de 547302ee9)

# Tour 12 : compositeur pro, Retro techno de 3 minutes

Siège : producteur pro, mode Pro, interface en français. Deux lots sur le même projet : lotA (composition), lotB (structure, mixage, sauvegarde, export). Self-test du banc vert avant chaque lot (320 verts, 0 rouge).

## Résultat

- Durée de l'export : **3:00.92** (l'appli dit « 3 min 1 s ») : dans 3 min ± 10 s. ✓
- Projet rouvert : volumes, automation, ordre des parties conservés. ✓
- Rendu par le vrai moteur (`scripts/real-projects.sh`, ps_render) : 180,9 s, −8,1 LUFS, −1,19 dBTP, aucun NaN, crête 0,87.
- Écoute en direct (ps_live, vrai moteur) : 0 alerte sur 60 s, 0 allocation dans le rappel audio, CPU moyen 4,7 %, p99 7,8 %, 0 décrochage. Au-delà de 60 s (le script ne joue que 60 s) : analyse hors ligne du rendu complet, aucun silence sauf le break prévu (59–73 s), aucun saut, aucune saturation.
- Pistes séparées : 6 fichiers (batterie, acide, synthé, accords, basse, arpège).
- Mission du banc : « partielle » (4 parties au lieu de 8).
- MP3 du morceau (hors dépôt) : `/tmp/claude-0/-home-user-pocket-studio/fb816f90-dd5e-5a2e-bffb-b5aae2d4dd6b/scratchpad/retro-techno.mp3`

Le morceau : 4 parties (A–D), ordre A×8, B×8, D×4 (break, tout coupé sauf le synthé), C×4, B×8, D×4, C×4, B×8, A×1. Pistes : batterie, acide, accords (Do-Mi-Sol), basse (Do en contretemps), arpège (Mib-Sol-Sib, montée-descente). Une automation de volume. Aucun effet d'insert.

## Défauts neufs

Gravité, phrase d'acceptation vue de l'utilisateur, étapes pour rejouer, fichier probable.

### Graves

1. **Automation impossible à dessiner** (grave). « Je trace une courbe d'automation au doigt et elle apparaît. » Rejouer : mode Pro, piste, Automation, « Ligne », glisser sur le graphe (lotA #127–132) : « Ligne » n'insère qu'un texte d'aide, les glissés ne font rien ; le siège s'arrête sur 5 écrans identiques. Fichier : `A/session/TimelineScreen.kt` ou l'éditeur d'automation (voir `docs/CARTE-CODE.md`, `A/mixer/`).
2. **« Montée avant · 8 mes. » ne crée pas de montée** (grave). « Le choix "Montée avant" ajoute une montée de 8 mesures avant la partie. » Rejouer : Structure, feuille d'une partie, « Montée avant · 8 mes. » (lotA #93) : une partie « C · B+ » apparaît, sans montée. Fichier : `A/session/PartSheet.kt`, `SessionScreen.kt`.
3. **Énergie des parties sans effet audible** (grave, à confirmer). « L'intro et l'outro sont plus calmes que les drops. » Le rendu reste à −8 dB de la première seconde à la fin ; seul le break coupé fait varier le niveau. Fichier : `A/session/PartSheet.kt`, `StyleRecipes` (`M/`).
4. **Mixage tout en mono** (grave). « Mes pistes s'entendent à gauche et à droite. » Rendu : corrélation 1,000 sur tout le morceau. Fichier : `A/mixer/MixerScreen.kt`, `C/Mixer.cpp`.

### Gênes

5. Nouvelle piste « Basse » ouverte en mode Accords, à Do4. « Une piste Basse s'ouvre en notes seules, dans le grave. » (lotA, ajout de piste). `A/synth/PianoRoll.kt`, `A/synth/SynthScreen.kt`.
6. Touchers à vide dans le piano roll (lotA #47–54, #59–63, #68–72). « Chaque toucher dans la grille pose ou enlève une note. » `A/synth/PianoRoll.kt`.
7. La feuille de partie se ferme après chaque choix. « Je règle plusieurs choses d'une partie sans rouvrir sa feuille. » `A/session/PartSheet.kt`.
8. Toucher l'en-tête d'une partie lance la lecture (lotA #82). « Toucher un en-tête sélectionne la partie, sans jouer. » `A/session/SessionScreen.kt`.
9. Zoom « ajuster » sans effet (lotA #94). « Ajuster montre tout le morceau à l'écran. » `A/session/TimelineScreen.kt`.
10. Pas de « Renommer » dans la feuille de la partie B. « Chaque partie se renomme depuis sa feuille. » `A/session/PartSheet.kt`.
11. Mixeur : « 2 réglages bougent tout seuls » pour une seule courbe (lotB, écrans 132–141). « Le compte des réglages automatisés est juste. » `A/mixer/MixerScreen.kt`.
12. Le projet reste « Mon projet 1 » jusqu'au partage (lotB #129). « Je nomme mon projet quand je l'enregistre. » `M/ProjectStore.kt`, écran de sauvegarde.
13. Le nom du fichier exporté ignore le nom tapé « Retro techno ». « Le fichier porte le nom que j'ai tapé. » `A/export/ExportService.kt`.
14. « Mes fichiers » affiche le WAV de 69 Mo comme « 1 Ko ». « La taille affichée est la vraie. » `A/export/` (liste des fichiers).
15. Choisir « Club » cache l'option « Désactivée » du limiteur. « Je peux couper le limiteur quel que soit le préréglage. » `A/mixer/MasterLoudness.kt`, `A/export/ExportOptions.kt`.
16. Pistes séparées aux noms techniques (« piste2-accords », « piste4-arp-ge » tronqué). « Chaque fichier porte le nom de sa piste, accents compris. » `A/rhythm/StemExports.kt`.
17. Export lent, arrêté un moment à 62 % (peut-être le banc). « La barre d'export avance jusqu'au bout. » `A/export/ExportService.kt`.
18. Aucun effet d'insert proposé au fil du chemin pro (le siège n'en a posé aucun). « Je pose un effet sur une piste depuis le mixeur en deux touchers. » `A/mixer/EffectsPanel.kt`.

## Défauts connus (tour 11, lots T11-TUTO, T11-APP, CRAQ)

- Écrans qui bougent sous le doigt : revu, toujours là (touchers à vide du piano roll, points 6).
- Export qui renomme : revu, toujours là (point 13).
- Craquements (CRAQ) : revu, non entendu sur ce morceau (0 alerte en direct sur 60 s).

## Incidents du banc

- L'export du banc est un son fixe de 277 Hz (moteur factice) : inécoutable, l'écoute passe par `scripts/real-projects.sh`.
- `scripts/real-projects.sh` ne joue que 60 s en direct et exige un chemin `TOOLS` absolu (un chemin relatif échoue).
- `scripts/human-replay.sh` inutilisable ici (refuse `PS_SKIP_SELFTEST`) ; un rejeu diverge au geste #36 (contenu acide aléatoire).
- Arrêt automatique sur 5 écrans identiques en plein dessin d'automation.
- L'en-tête « code testé » du banc dit 42e05e43, pas 547302ee9 (écart de documentation seule).

Captures : non jointes (les écrans en défaut sont dans `lotA/a/screen-N.txt` et `lotB/a/screen-N.txt` ; aucun PNG commité, comme au tour 11).

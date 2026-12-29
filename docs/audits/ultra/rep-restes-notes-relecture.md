# Relecture REP-RESTES-NOTES
relu : 6ca710530dba753ba043c59fcaaf3f237dcdf50e

Méthode : lu, non joué. Lus : la fiche du lot, ses décisions, son rapport, le rapport du siège de contrôle, et tout
`git diff 3c3d2f7a70 HEAD -- app project-model`. Les tests nommés dans les lignes « chemin: » existent tous et vérifient
ce qu'ils annoncent. Une vingtaine d'affirmations du siège et de la note du correcteur comparées à `a/screen-N.txt` et
`a/cmd-N.txt` : toutes exactes. Le code de l'appli, du modèle, du moteur et des scripts n'a pas changé depuis le commit
testé (4eb72bc08c). Aucun fichier interdit touché ; ni audio, ni secret, ni lien privé, ni nom de modèle trouvé.
Les 14 langues ont les mêmes 6 clés neuves. Je n'ai lancé ni test ni appli.
Second passage : relu `git diff 7ba1efb534 HEAD`. Seule la ligne « S-18-2, limites laissées » du rapport a changé (plus
l'ajout de cette relecture) ; aucun code. Je l'ai comparée au code : voir constats 1 et 4.

« PianoRoll » = `app/src/main/java/com/pocketstudio/app/synth/PianoRoll.kt`.

## Constats

1. **Moyen** (S-18-2, dit dans le rapport depuis le second passage), PianoRoll:1800-1808. Très dézoomé, le doigt se
   pose juste après la fin d'une note et tire d'un ou deux pas. Ce chemin attend encore les 8 dp habituels, sans la règle
   du doigt tenu : le geste reste une touche. L'utilisateur voit une petite note neuve à côté, au lieu d'une note
   rallongée. « Annuler » la retire. Le texte ajouté dit vrai pour 128 pas, mais reste incomplet (mineur) : d'après le
   code, c'est pareil à 256 pas, et à 64 pas pour un seul pas (environ 5 dp ; deux pas n'y changent rien du tout).
2. **Moyen** (S-18-2, dit dans les restes ; règle d'avant le lot), PianoRoll:252. Très dézoomé, une note prise par sa
   moitié droite s'allonge au lieu de se déplacer (siège, écrans 78 à 80). La phrase ne tient que par la moitié gauche.
3. **Moyen** (S-18-2, dit dans le rapport), PianoRoll:1676-1683. Boucle de 256 pas, tout dézoomé : un glissement direct
   d'un seul pas reste une touche, et la note touchée s'efface. « Annuler » la rend.
4. **Mineur** (dit dans le rapport, corrigé au second passage), même endroit. Un appui long dont le doigt roule de plus
   de 2 dp entraîne la note et le menu ne s'ouvre pas : à 128 et 256 pas tout dézoomé et, avec un doigt qui roule un peu
   plus, à 64 pas ou sur des lignes très basses. Le texte du rapport est maintenant exact.
5. **Mineur**, PianoRoll:1757. Groupe choisi, doigt tenu qui roule puis revient à zéro pas : la boucle est réécrite à
   l'identique. Ni menu ni choix ; peut-être un « Annuler » pour rien (non vérifié).
6. **Mineur**, `project-model/src/main/kotlin/com/pocketstudio/model/NoteEdits.kt` (humanize). Une note décalée peut
   tomber exactement sur une autre de même hauteur et se fondre avec elle. Très rare, « Annuler » la rend.
7. **Mineur** (S-61-1, dit dans le rapport), PianoRoll:241. Une note tenue depuis avant l'endroit du collage reste ; une
   note collée de même hauteur la chevauche.
8. **Mineur** (S-18-3), PianoRoll:825. Les outils ordinaires sont posés une image avant ceux du choix : un bref
   clignotement est possible à l'ouverture. Plausible, non constaté.
9. **Mineur**, PianoRoll:1666. Les gestes ne sont pas relancés quand seule la piste change. Entre deux pistes au contenu
   identique, « Rien à poser ici » ou « Dupliquer » pourrait garder l'état de l'ancienne. Plausible, non prouvé ;
   `theFirstTouchOnAnotherEmptyTrackIsAnswered` couvre le message de la gamme, pas ces deux-là.

## Phrases d'acceptation

- S-61-1 : tenue (limite dite, constat 7).
- p01a-D1 : tenue.
- p01a-D2 : tenue (déjà fait, test en preuve).
- p01a-D3 : tenue.
- p01a-D5 : tenue.
- S-18-1 : tenue (déjà fait, test en preuve).
- S-18-2 : tenue pour une note prise par sa moitié gauche, son bord pris de l'intérieur et un groupe ; limites : constats 1 à 3.
- S-18-3 : tenue par test à l'ouverture ; non vérifiable pour « je tourne » (aucun test, dit dans le rapport).
- S-18-4 : tenue par test.
- S-61-5 : tenue (testée avec une seule note choisie, dit dans le rapport).
- N-48-1 : tenue.
- p01a-D6 : tenue, la vue ne bouge plus ; le panneau du tuto, plus haut, cache encore des lignes (siège, D6, hors du lot).
- p01a-D11 : laissée exprès ; la décision citée (`docs/DECISIONS.md:484`) est exacte.
- p01a-D13 : non prise, fichier interdit au lot, dit dans le rapport.

Verdict : 0 bloquant, 0 grave

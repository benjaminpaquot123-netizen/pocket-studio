# Lot REP-RESTES-NOTES : la fiche du chef (recopiée)

Tu es une équipe CORRECTEUR de Pocket Studio, lot REP-RESTES-NOTES (piano roll et modification des notes, 14 défauts). Ton chef est la discussion session_01NqonxZBBysqqWBbnsC2VTP. Ta branche : eq/rep-restes-notes, partie de dd0573e0486699721a60c29436e915b310329999 (découpe d'AppRoot, avec T18-06, 03, 02, 10 et C18T-54).
Fusion à faire en premier : origin/eq/p-01 à 070aef8484f22b6e95f045eb6de8d5fb50a34fd8 (lot fini, même zone). Seuls conflits attendus : les I/*/p_01.json (vides d'un côté) : garde ceux de P-01.

Première lecture après CLAUDE.md : `git fetch origin ccr-80af1a1b-mn0wec eq/consignes-c18t eq/tri-petites eq/p-01`, puis
- `git show 98e7d8c2955f418f2568d4220f1ca7673a5c68f2:docs/audits/ultra/CONSIGNES-REPRISE-29-12.md`
- `git show c53b7dabda2dddf6ef1db8d580fbc62ddbd62d97:docs/audits/ultra/CONSIGNES-C18T.md`
- dans l'arbre après la fusion : docs/audits/ultra/p-01-rapport.md (Restes), docs/decisions/p-01.md, docs/audits/ultra/sieges/petites/controle/p01a/rapport.md (D1 à D14, par recherche).
Ce message est ta fiche. A/ = app/src/main/java/com/pocketstudio/app/, PM/ = project-model/src/main/kotlin/com/pocketstudio/model/, I/ = project-model/src/main/resources/i18n/.

Défauts (test rouge d'abord pour chacun ; vert d'emblée = « déjà fait », le test en preuve). Les moyens d'abord, 1 à 5 :
1. S-61-1 « Je colle une mesure sur la suivante : une note tenue de la première qui déborde reste entière. » pasteReplacing (PianoRoll.kt).
2. p01a-D1 « Gamme verrouillée, je touche une case hors gamme : la note se pose là où je touche, ou l'appli me dit où elle l'a mise et pourquoi. »
3. p01a-D2 « « Effacer » ne vide pas toutes mes notes sans que je le sache : une question, ou un message avec « Annuler » bien visible. » (choisis selon docs/DECISIONS.md et ce que fait le reste de l'appli, écris le choix)
4. p01a-D3 « « Dupliquer » sur une mesure déjà remplie : la copie ne s'empile pas en silence. » (même règle que « Coller », ou un message)
5. p01a-D5 « Pendant le chapitre 5 du tuto, je touche à côté de la case demandée : j'ai une réponse. » (seulement si elle tient dans PianoRoll.kt ; sinon « non pris », avec la ligne voulue)
6. S-18-1 « Je copie des notes qui se fondent dans d'autres déjà là : l'appli ne me dit pas « Plus de place ». » NoteEdits.kt. Source c18t-18-relecture.md:46.
7. S-18-2 « Piano roll très dézoomé : je peux glisser une note d'un ou deux pas. » PianoRoll.kt, seuil du doigt.
8. S-18-3 « J'ouvre ou je tourne le piano roll avec « Sélectionner » actif : la grille ne saute pas quand je quitte le choix. » PianoRoll.kt, hauteurs gardées à 0.
9. S-18-4 « Je passe à une autre piste du même nom : la mesure touchée n'est pas celle de la piste d'avant. » PianoRoll.kt targetBar.
10. S-61-5 « « Humaniser » décale un accord d'un bloc : ses notes restent ensemble. » NoteEdits.kt. Source c18t-61-rapport.md:18.
11. N-48-1 « J'ai choisi plusieurs notes et j'ouvre le menu de l'une : « Force » les règle toutes, ou dit qu'elle ne règle que celle-ci. » PianoRoll.kt.
12. p01a-D6 « La vue ne descend pas vers des notes très graves en laissant sortir celles que je regarde. »
13. p01a-D11 « Une note est choisie : ma première touche ailleurs fait quelque chose de clair. » (si une décision dit que c'est voulu, cite-la et passe)
14. p01a-D13 « La ligne « Mesure » se lit en entier. »
Objectif : 100 %, détails compris ; un point laissé se dit avec sa raison.

Fichiers permis : A/synth/PianoRoll.kt ; PM/NoteEdits.kt ; tests neufs RepRestesNotes*Test ; textes neufs dans I/*/p_01.json (14 langues ; ne touche pas I18n.kt) ; docs/decisions/rep-restes-notes.md ; docs/audits/ultra/rep-restes-notes-{rapport,relecture}.md ; docs/lots/REP-RESTES-NOTES.md (recopie cette fiche dedans au premier commit, le pré-vol la lit). Un ancien test ne change qu'en citant la phrase qui le remplace.
Interdits : tout autre fichier, d'abord AppRoot*.kt, RhythmViewModel.kt, tuto/, learn/, tuto_house.json, scripts/ (d'autres discussions y travaillent) : hors liste = « non pris », avec la ligne voulue au rapport. Rien sur main ni sur l'intégration, pas de PR, pas d'APK, `git add` par chemin, pas de force-push ; ni audio, ni chanson, ni secret ; aucun nom de modèle dans les commits (hors ligne Co-Authored-By demandée par l'outil).

Zone tuto : PianoRoll.kt en fait partie ; tu es le seul lot du tuto au travail. Avant ton « fini », joue le balayage complet `scripts/bench/tuto-sweep.sh` (0 chapitre bloqué, 0 grave neuf) et écris son résultat dans ton rapport ; ligne « controle: » et siège de contrôle neuf sur le modèle de p01a.

Rouges hérités, pas à toi : I18nCatalogTest#noTranslationIsLeftUnused (3 clés tuto_house.json) ; Cma89RecordStaysPutTest#recordStaysUnderTheFingerAsTheMusicStarts ; C18t20LiveRetourTest#noAudioTrackLeftWhenThePadsAreWrittenIsSaid ; L22PadLiveTempoTest#theFirstLoopOnAPadSaysItsTempoInPadLiveAndTheBarMovesIt ; C18t24ParcoursTest#aZipMadeFromShareSaysTheSoundItLacks ; Tour7MixEntryAboveGuideTest#phoneAt100. Instables : C18t07CreationsTest, C18t20LivePriseTest, C18t13RemixSonSurPisteTest, C18t49AllerVoirTest#theCutLeftForgetsTheDrumPad.

Fin : commit « rouge: sujet » puis « vert: même sujet » mot pour mot, poussés à chaque morceau vert ; tests RepRestesNotes*, P01* et anciens tests des deux fichiers ; :project-model:test entier ; scripts/bench/garde-transverse.sh ; scripts/bench/selftest.sh ; rapport ; relecture neuve en dernier commit ; `ANDROID_HOME=/opt/android-sdk scripts/bench/pre-vol.sh rep restes-notes` (PRÊT, ou RECALÉ seulement pour les fichiers des bases, dis-le au rapport).
Un seul message au chef par l'outil send_message (serveur claude-code-remote) : « fini <sha> » avec les points laissés, ou « bloqué : … ». Fins de tour : « ok ».

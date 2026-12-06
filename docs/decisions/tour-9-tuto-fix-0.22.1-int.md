# Tour 9 — lot tuto-fix-0.22.1-int : décisions

Une ligne par choix : quoi, pourquoi, retour arrière.

- T13/T14 (es) : le mode des mots de tous les jours espagnol a sa table `es/mots_simples.json` (bombo, palmada, bucle) ; sans elle il gardait les mots français. Retour : supprimer le fichier.
- EverydayWords garde la majuscule du mot remplacé (début de phrase) ; sans ça « Kick » devenait « bombo » en tête de phrase. Retour : revenir au remplacement brut dans EverydayWords.kt.
- de : « Roll » comme sur le pad (au lieu de l'ancienne traduction) ; le tuto doit dire le mot qu'on voit à l'écran. Retour : rétablir les anciennes clés de/*.json.
- T28/T32 : la basse mesure 4 sur Ré dite « Ré » et le Fa# écrit comme sur le clavier de l'appli ; même raison (mots de l'écran). Retour : textes des tutos techno/house (eee41fc35).
- Intro vérifiée sans mélodie (« nolead ») : l'étape ne demande plus une piste que le style n'a pas à ce moment. Retour : eee41fc35 (vérification de l'intro).
- Étapes de partage : elles citent la feuille « Partager » (Volume, Tout est prêt) et expliquent le solo ; tr « Ses » pour Volume, mot de la feuille turque. Retour : textes tuto_* et tr/*.json.
- Les anciens tests du tuto lisent maintenant les mots actuels de la feuille de partage (ils citaient des libellés disparus). Retour : git revert des tests de eee41fc35.
- U23 : la note d'envoi dit « à régler ici » seulement dans la boîte où elle s'affiche (TutoHints.send). Retour : TutoController.kt, 0bcbe46fb.
- T15 : la carte du kit seulement sur la première étape qui la demande, pas sur les suivantes. Retour : 79fbc5078.
- T36 : le compteur court du chapitre seulement quand le titre tient en entier ; sinon le numéro reste et le titre est plié (200 %). Retour : 855fb63ab, cf073dc62.
- T29 : annulé sur décision du propriétaire (le cours qui démarre à 120 BPM est voulu et expliqué) ; la carte garde « N BPM ». Retour : refaire d66010179.
- T31c : le partage qui finit le cours coche l'étape et ouvre la carte de fin (atEnd). Retour : 32a8511e5.
- T24 : le panneau ouvert ne monte jamais au-dessus de la puce du tempo (`room` comme plafond) ; exemptés : le « Pourquoi ? », les étapes avec la carte du morceau et « Lire la suite » (le texte entier reste lisible). Retour : 15472ad68.
- T34 : la carte des parties est mesurée en entier ; si elle ne tient pas avec une ligne et demie de texte et le bouton « Pourquoi ? », elle est retirée (pas coupée) pour cette étape à cette taille. Retour : 43b13d19a. (Annulé ensuite : son verrou « carte absente » se posait dès une première mesure étroite et retirait la carte partout, ce qui cassait Tour9TutoMapInSightTest (T9) ; T34 reste à refaire.)
- T7 : quatre mots du métier ont leur ligne simple (kit, vélocité, LUFS, streaming), traduits en 13 langues par l'agent (à relire par un traducteur) ; les lignes simples pliées faute de place reviennent avec « Lire la suite ». Retour : daf2a0831.
- T35 : quand le Mix amène la carte « Autres fichiers » (« Autres exports » ou fichier tout juste créé) et que le titre « Avancé » reste coupé en haut, il est amené en entier (quelques pixels de défilement en plus). Retour : f13bf965e (classe WholeTitle dans MixerScreen.kt).
- T7 (suite) : les lignes de mots simples ne reviennent pas avec « Lire la suite » quand la carte du kit est épinglée dessous (sinon elles poussent la carte dehors, TutoBigFontTest rouge) ; le test T7 tourne sans carte du kit, réaliste depuis T15. Retour : rendre (readAll && kit == null) à readAll.

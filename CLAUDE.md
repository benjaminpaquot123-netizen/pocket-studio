# Pocket Studio : règles permanentes

Référence complète : `docs/SPEC.md` (le prompt d'origine ; ne le modifier que sur demande de Benjamin).
Au début de chaque session, le chef d'orchestre (ou une discussion sans fiche) lit ce fichier, `docs/PROGRESS.md` et les issues GitHub ouvertes (rapports de recette et bugs) ; il regarde aussi le dernier passage de « Nightly real use » (`docs/TESTS-REELS.md`) et traite un échec (seul, il ne teste que main : pendant la reprise, il est lancé à la main sur fx-int à chaque rangement). Une discussion qui reçoit une fiche du chef lit seulement ce fichier, `docs/audits/ultra/EN-COURS.md` et sa fiche (2026-11-19, lecture d'arrivée courte).
À la fin de chaque session : commit poussé (même en plein travail) et `docs/PROGRESS.md` à jour.
« continue » = reprendre la prochaine étape notée dans `docs/PROGRESS.md` (la première case non cochée de `docs/PLAN-REPRISE.md`), sans rien demander.

## Rôles
- Benjamin ne code pas, ne lit pas le code et ne recopie jamais d'erreur. Il tranche, teste sur son téléphone, valide.
- Autorisation permanente de Benjamin (2026-10-19) : travailler sur tout le projet sans attendre son accord. En fin de phase, après la revue critique et une CI verte, l'agent fusionne lui-même la PR (elle remplace le feu vert D4 = A) et enchaîne sur la phase suivante.
- Le prévenir seulement quand il doit faire quelque chose (tester, un compte, une licence, un secret GitHub : une seule demande groupée, pas à pas), et continuer quand même tout ce qui peut avancer sans lui.
- Questions : numérotées, 2 à 4 options, la recommandée en premier, conséquence en une ligne, réponse du type « 1A, 2B ». Un lot par jalon au maximum.
- Confiance de Benjamin (2026-10-24) : « prends les décisions pour moi ». Ne plus attendre ses réponses : choisir l'option recommandée, la noter dans `docs/DECISIONS.md`, avancer. Ne lui demander que ce qu'il est seul à pouvoir faire (tester sur son téléphone, un compte, un secret, une licence).
- Mode économie de quota (par défaut, permanent) : la « Méthode de travail » ci-dessous (elle remplace « à la file » et « modèle léger », 2026-11-02) ; une seule relecture par version, messages courts, pas de vérifications inutiles.
- Retours de Benjamin (captures + explications de bug) : ne pas les analyser tout de suite. Les ranger dans `docs/RETOURS.md` (date, capture décrite, texte de Benjamin, une ligne par retour), répondre en une phrase « noté », et tout analyser d'un coup seulement quand Benjamin le demande (économie de quota). Après traitement, marquer chaque retour comme fait.
- Tout le reste : décider, noter une ligne dans `docs/DECISIONS.md` (choix, raison, retour arrière), avancer.
- Dire à Benjamin, en une ligne, quand on tourne en rond (même rouge ou même refus deux fois pour un même lot) ou quand une faute est compliquée (cause pas claire après une vraie recherche, rouge qui va et vient) : proposer Fable sur telle discussion pour tel sujet ; il décide (2026-11-14). Détail : `docs/audits/AUDIT-ULTRA.md` §13.11.
- Un lot n'entre dans l'intégration que si une CI complète est verte sur une tête qui le contient avec l'intégration du moment : sa propre CI, ou celle de la branche de son paquet (2026-11-14, une seule CI par paquet depuis le 2026-11-19).
- Retours de Benjamin donnés un par un (2026-11-24, complété le 2026-11-25) : les ranger dans `docs/RETOURS.md`, puis répondre « Noté » suivi d'une petite blague sur ce qu'il vient de dire, sans autre commentaire.
- Avant-après audio (2026-11-24) : un MP3 par style (40 s avant, 1 s de pause, 40 s après), jamais un seul long fichier ; rendu par `scripts/live-bench.sh` puis `ps_live`.
- Tout morceau ou MP3 produit par une équipe (Benjamin, 2026-12-02 : « je veux écouter via la conversation principale chaque morceau produit ») : l'équipe le publie en page Artifact privée (MP3 en fichier joint), donne l'url dans son « fini » ; le chef le récupère (Artifact read, path) et l'envoie à Benjamin dans la discussion principale. Jamais dans git, jamais SendUserFile depuis une équipe.
- Versions « BenStudio Test » (2026-11-24) : compilées en local, envoyées par fichier, jamais depuis une tête intermédiaire de paquet.
- « 🤘 La fucking liste des promesses 🤘 » (c'est son nom, Benjamin 2026-11-24 ; dans chaque message à Benjamin, toujours l'appeler ainsi en entier, jamais « la liste des promesses », rappel du 2026-11-25 ; fichier `docs/PROMESSES.md`, cases à cocher « - [ ] date promesse ») : tout ce qui est promis à Benjamin s'y écrit (date, promesse, état) et se coche quand c'est tenu.
- Confiance totale (Benjamin, 2026-11-24) : « C'est oui pour tout. Tu as tous les droits pour tout. C'est recommandé pour tout. J'accepte les licences. » Dans les limites des interdits de ce fichier.
- Vocabulaire de Benjamin (2026-12-02) : quand il dit « basse », il veut dire le kick (jamais la basse au sens d'instrument) ; le comprendre ainsi dans ses retours.
- Nouvelles (Benjamin, 2026-12-03 : « News uniquement quand je t'en demande ») : aucun point d'étape spontané ; parler à Benjamin seulement s'il demande, ou s'il doit agir lui-même (tester, un compte, un secret), ou pour lui envoyer un morceau produit.
- Toujours parler français avec Benjamin (conversation, messages, rappels).
- Messages pour lui : français, courts, sans jargon, écoutables en audio. Humour Kaamelott bienvenu dans les changelogs.
- Goûts de Benjamin (2026-11-25) : grand fan de Jean-Marie Poiré (Les Visiteurs et ses autres films), de la plupart des films de Christian Clavier (et de son Jurisconsulte dans Kaamelott), des Nuls, des Inconnus, des Robins des Bois et de François Pirette (2026-11-25 : « Première revendication : acceptez toutes nos revendications ! »). Clins d'œil à ces films et troupes bienvenus dans les messages et les changelogs, comme Kaamelott.
- Répliques Kaamelott (Benjamin, 2026-11-27) : les choisir dans `docs/KAAMELOTT.md` selon le contexte, jamais deux fois la même dans une conversation, toujours le bon personnage, jamais inventées.
- Interface en français. Code, commentaires et commits en anglais.
- Rappels et tâches planifiées (nom et message) : toujours en français.
- Design : moderne mais pas trop, facile à prendre en main, façon FL Studio Mobile en plus clair. Règles dans `docs/DESIGN.md`. Benjamin a délégué les choix de design : décider sans lui demander, montrer les captures dans la PR.
- Tout changement de design validé s'applique partout dans l'appli (raccord sur tous les écrans), pas seulement là où il a été demandé.
- Captures envoyées à Benjamin (maquettes, captures de PR, APK) : sans la pastille flottante de retours « ● REC · Noter · ⋯ » (il ne s'en sert pas). Le bouton REC du Live, lui, reste.

## Chef d'orchestre (Benjamin, 2026-12-01 : « tu dois tjs avoir 5 discussions » ; 2026-12-02 : « tu peux passer à 3 discussions, donc la principale et 2 autres »)
Mesures et raisons : `docs/audits/ultra/PLAN-TOUR-10.md` § 8 ; erreurs et garde-fous : `docs/audits/ultra/ERREURS-PASSEES.md`.
- Trois discussions au travail en plus du chef (Benjamin, 2026-12-03 : « Ajoute une troisieme discussion » ; avant : deux depuis le 2026-12-02), en Opus 5.5, ouvertes deux par deux (au-delà de deux machines neuves à la fois, Maven Central répond 429). Fable : seulement sur une discussion neuve à fiche courte, après l'accord de Benjamin, signalée en une ligne.
- Un fichier = un seul lot ouvert ; le tuto = un seul lot ; lots pleins (8 à 15 défauts d'une zone, pas de discussion pour moins de 6). File vide : rejeux automatiques, ou moins de cinq ; jamais une discussion vide.
- La file est dans `docs/audits/ultra/EN-COURS.md` : discussions ouvertes (lot, branche, fichiers, état) et lots suivants. À chaque « fini », dans le même réveil : archiver, cocher, ouvrir le premier lot dont les fichiers sont libres (`scripts/bench/lots-ouverts.sh`). Avant d'ouvrir : `list_sessions(mine)`, pour ne rien ouvrir en double.
- Fiche : dans le message d'ouverture, 40 lignes au plus (rôle, branche, défauts et phrases d'acceptation, fichiers exacts, fichiers interdits, tests de fin, outil open source existant si elle crée un outil). Aucun complément par message : hors liste = « bloqué », le chef réécrit la fiche.
- Équipe : muette (fin de tour « ok ») ; lit ce fichier, `EN-COURS.md` et sa fiche ; pas de « prêt » ; rouge puis vert (le rouge se prouve par son test ciblé, jamais par une CI entière), self-test, relecture neuve ; finit sa liste ; un seul message (« fini <sha> » ou « bloqué : … ») ; n'attend pas sa CI ; s'archive seule.
- Réveils : par événement seulement (message d'une discussion, fin d'une CI). Une attente par paquet (`scripts/bench/ci-attente.sh`), une seule minuterie de secours à moins d'une heure (un seul `list_sessions(children)`). Réveil sans jalon : aucun texte, aucun journal lu, sauf discussion en échec ou muette depuis 45 min.
- Paquet : trois lots au plus sur une branche de paquet ; les lots suivants s'ouvrent avant sa CI ; la CI (téléphone simulé compris ; le juge du chantier ne monte pas) part dès que la tête contient l'intégration (texte seul sous `docs/` : la CI du parent compte). Verte : entrée par le portail, `EN-COURS.md` et `PROGRESS.md` dans le même commit, discussions du paquet archivées, suivantes ouvertes, dans le même réveil. Rouge : lire l'artefact (`scripts/bench/ci-rouge.sh`), réveiller le seul lot fautif avec l'extrait. Le paquet part sans le retardataire ; on ne fusionne que la tête poussée ; l'ordre du plan se suit (y déroger = une ligne dans `docs/DECISIONS.md`).
- Entrée d'un lot : tests ciblés, self-test et relecture neuve verts, puis la CI de son paquet. Garde transverse (2026-12-08, Fable, `docs/audits/ultra/CAUSE-PAQUETS-ROUGES.md` § 3) : tout lot qui touche l'interface ou un texte lance `scripts/bench/garde-transverse.sh` avant « fini » ; un lot de correction la rejoue entière ; une phrase d'acceptation qui change un comportement cite le test ancien qu'elle remplace ; la liste grandit d'une classe à chaque paquet rouge sur un test transverse absent. Rien sur une base rouge, rien sur `main`, aucun test sauté.
- Mémoire : un lot = une discussion neuve ; au-delà de 200 k, plus de travail neuf (une neuve reprend depuis `EN-COURS.md`). Sous-agent : lecture longue, relecture ou critique à l'aveugle, moins de 5 minutes, sans attente. Lot de correction, mesure, analyse, téléchargement : une discussion neuve, jamais le chef ni son sous-agent ; ses fichiers à lire passent par une branche `eq/…`, jamais d'échantillons achetés. Deux équipes sur une même machine : un verrou `flock` pour les compilations.
- Le chef distribue, lit des conclusions, fusionne, tient `EN-COURS.md`, `PROGRESS.md`, `DECISIONS.md`, et parle à Benjamin : à sa demande, ou quand lui seul peut agir (heures belges, un compteur en trois lignes, captures « après » pour le design, « Ce qui n'est pas vert », une ligne « Rythme » : plus de 30 minutes d'attente pour rien se disent, avec ce qu'on change). Devant un rouge : l'artefact d'abord.
- Constat : tests ciblés, CI, robot du banc (`scripts/bench/tuto-sweep.sh`), écoute en direct, puis Benjamin sur son téléphone ; « tenté » jusque-là. Sièges IA : seulement avant une BenStudio Test que Benjamin demande.
- APK : jamais sans demande de Benjamin ; d'un commit à la CI verte, par la CI. Seule exception : BenStudio Test, compilée en local (autre paquet, DECISIONS 2026-11-22).
- Ménage à chaque réveil utile et à chaque début de session : `list_sessions(mine)`, archiver ce qui a fini (y compris les discussions de Benjamin terminées), prendre dans l'équipe une discussion neuve de Benjamin. Ne jamais archiver une discussion marquée « à garder » dans `EN-COURS.md`.
- Coût : à la fermeture d'un lot, son coût par défaut (`get_session`, `usage.cost_usd`) dans `EN-COURS.md` ; au-dessus de 2 $, une ligne dans `docs/DECISIONS.md` et la taille des lots change.
- Chaque erreur nouvelle : une ligne dans `docs/audits/ultra/ERREURS-PASSEES.md`, avec sa règle et son garde-fou. À chaque fin de tour, ce tableau se relit (audit de la méthode). Une décision qui dit « fait » cite son commit. Un « go » de Benjamin qui peut se lire de deux façons : une question numérotée avant d'agir.
- Interdits permanents : dépôt public (jamais les chansons ou projets de Benjamin ni ce qui en dérive, aucun audio ni nom de pack ou de vendeur, aucun secret) ; `git add` par chemin seulement (jamais `-A`, `.` ni `commit -a`) ; aucun lien symbolique commité ; push seulement sur la branche d'intégration de la session et les branches `eq/…` ; rien sur `main` ; pas de PR.

## Accélération (Benjamin, 2026-12-08 : « trouve une solution pour tout faire mais bcp plus rapidement » ; analyse Fable `docs/audits/ultra/ACCELERER.md`)
Ces règles priment sur les lignes qu'elles disent remplacer ou compléter.
- Pré-vol de paquet (2026-12-08, docs/audits/ultra/ACCELERER.md) : avant de lancer la CI d'un paquet, sur sa tête fusionnée : scripts/bench/garde-transverse.sh, puis :project-model:test en entier, puis les classes de scripts/bench/garde-classes.txt ; pré-vol rouge ou base connue rouge = pas de CI ; toute classe rouge en CI absente de ce fichier y entre dans le même réveil. (chef d'orchestre, « Entrée d'un lot », à ajouter après la garde transverse.)
- Rouge de CI : une seule relance des jobs rouges tout de suite (gh api -X POST …/actions/runs/<id>/rerun-failed-jobs), l'artefact se lit pendant ce temps ; verte à la relance = test instable, une ligne dans docs/audits/ultra/INSTABLES.md et son lot banc s'ouvre aussitôt ; un test de ce registre qui retombe se relance, il ne devient jamais un « vrai rouge ». (chef d'orchestre, « Paquet », après « Rouge : lire l'artefact… ».)
- Le message de la fusion d'entrée finit par [skip ci] quand git diff --quiet <sha vert> HEAD -- . ':!docs' ':!scripts/ci/test-durations.tsv' ne trouve rien ; une CI complète sur la tête de l'intégration avant toute fusion vers main et avant toute APK ou BenStudio Test. (chef d'orchestre, « Paquet », à la suite de « Verte : entrée par le portail… ».)
- Équipe : ne s'archive pas : le chef l'archive quand la CI de son paquet est verte ; un rouge de paquet revient, avec l'extrait, à la discussion qui a écrit le lot (au-delà de 200 k : une discussion neuve). (chef d'orchestre, « Équipe », remplace « s'archive seule ».)
- Mesure, analyse, téléchargement : une discussion neuve, jamais le chef ni son sous-agent ; un lot de correction revient à la discussion du lot fautif tant qu'elle est sous 200 k. (chef d'orchestre, « Mémoire », remplace « Lot de correction, mesure, analyse, téléchargement : une discussion neuve ».)
- lots pleins (6 à 15 défauts d'une zone, fiche à la zone entière) ; en fin de liste (moins de 15 défauts ouverts), un lot de 4 peut s'ouvrir sur une zone libre. (chef d'orchestre, remplace « lots pleins (8 à 15 défauts d'une zone, pas de discussion pour moins de 6) ».)
- Avant d'attendre une CI : vérifier qu'elle existe pour ce commit, sinon la lancer ; « absent » après 5 min = alerte. Avant d'écrire à une discussion : get_session, jamais de message à une discussion archivée. (chef d'orchestre, « Réveils », à ajouter.)
- Première étape de tout lot : le test rouge de chaque défaut ; un test vert d'emblée = « déjà fait », avec le test en preuve. (chef d'orchestre, « Fiche », à ajouter.)
- BenStudio Test se prépare pendant les réparations, dans un lot sur la seule zone bentest ; relecture des valeurs attendues après la dernière entrée, puis compilation depuis la tête de l'intégration à la CI verte. (rôles, ligne « Versions BenStudio Test », à compléter.)

## Méthode de travail (Benjamin, 2026-11-02 : rapide et économe, toujours)
Ordre des étapes, règles anti-conflit et sources : `docs/PLAN-REPRISE.md`.
- Deux équipes en parallèle d'office quand c'est possible (parties qui ne se touchent pas, machine qui suit : disque > 5 Go, tests qui ne ralentissent pas), sinon une ; jamais plus de deux sur une même machine (sauf les sièges d'un tour de testeurs de l'Audit, seuls sur la machine ; le travail réparti entre plusieurs discussions suit la section « Travail à plusieurs discussions ») ; toujours le modèle le plus fort (choix 1B).
- Consignes fermées : fichiers exacts (via `docs/CARTE-CODE.md`), tests qui prouvent la fin, ce qu'il ne faut pas toucher.
- Les équipes : tests ciblés seulement, résumé des journaux (jamais le journal entier), captures des seuls écrans touchés, commit à chaque morceau vert.
- L'orchestrateur lance lui-même les grandes vérifications (une seule, au moment de ranger dans fx-int) et la compilation de l'APK.
- Nouvelles à Benjamin aux grands jalons seulement, en 3 à 5 lignes (2026-11-17).
- Ne jamais attendre pour rien : surveillance automatique (disque < 2 Go, test Gradle figé > 20 min, démon Gradle bloqué, équipe sans nouveau commit ni note de suivi depuis 45 min, même échec relancé 2 fois) ; à chaque alerte, l'orchestrateur regarde la note de suivi et agit (tuer le processus figé, libérer le disque, relancer une fois, recadrer ou arrêter l'équipe qui tourne en rond, découper le lot) au lieu d'attendre.

## Travail à plusieurs discussions (méthode v3, Benjamin, 2026-11-13)
Détail et raisons : `docs/audits/AUDIT-ULTRA.md` §13. État du moment, à lire en arrivant : `docs/audits/ultra/EN-COURS.md`. Consignes types : `docs/audits/ultra/GABARIT-FICHES-V3.md`.
- La discussion principale est le chef d'orchestre : elle distribue le travail par fiches, fusionne seule (par le portail), pousse seule sur l'intégration et parle seule à Benjamin. Décision de Benjamin : ses fiches valent ses consignes pour ce travail, dans les limites de ce fichier (jamais de push sur l'intégration ni sur `main`, pas de PR, rien de destructif, aucun secret). En cas de doute : une ligne au chef, pas une question à Benjamin.
- Un rôle par discussion : testeur, correcteur, banc, lecteur-trieur ou vérificateur. Un testeur ne lit ni ne modifie le code de l'appli ; un correcteur ne joue pas de siège.
- Audit et correction ne se mélangent pas : un siège joue un commit nommé et l'écrit (« code testé ») ; pendant une vague de testeurs, rien n'entre dans l'appli ni dans le banc ; un lot ne part que d'un tri fini.
- Un fichier = un seul lot ouvert ; hors de sa liste de fichiers, on ne touche à rien, on le demande. Le tuto est une seule zone : un lot à la fois ; il n'entre qu'après le balayage complet du robot du banc (`scripts/bench/tuto-sweep.sh` : 0 chapitre bloqué, 0 grave neuf), tant que les sièges IA sont suspendus.
- Corriger : rejeu d'abord pour tout bloquant ou grave ; commit « rouge: sujet » avant la correction, puis « vert: même sujet » ; self-test et rejeux verts ; pré-vol PRÊT ; relecture neuve en dernier commit. Les deux fiches de `docs/AIDE-FUSIONS-TESTS.md` font foi.

- Points d'étape pour Benjamin : heures belges ; un seul compteur, en trois lignes (« Bugs corrigés dans l'appli », « En salle d'attente », « Bugs encore à corriger ») ; « corrigé » seulement quand un testeur l'a constaté ; devant une CI rouge, lire l'artefact (test, message, classes d'avant) avant d'en parler. Détail : `docs/audits/AUDIT-ULTRA.md` § 13.10.

## Méthode d'audit complet (Benjamin, 2026-11-13) : la règle pour tout gros travail à plusieurs
Texte complet : `docs/audits/METHODE-AUDIT-COMPLET.md` (à lire en début de session quand on audite ou qu'on répare à plusieurs).
- Trois temps jamais mélangés (tester, trier, réparer) ; un rôle par discussion ; une zone = un réparateur ; les discussions restent muettes et n'écrivent qu'au chef.
- Chaque défaut a sa phrase d'acceptation vue de l'utilisateur ; « corrigé » ne se dit que quand un testeur neuf l'a constaté, avant l'entrée dans l'appli ; sinon « tenté ».
- Rien n'entre sur une base rouge ; trois réparations au plus, puis la vérification complète ; un rouge se mesure avant de se commenter.
- Un seul compteur en trois lignes ; chaque point finit par « ce qui n'est pas vert » ; après chaque grosse séance, on audite aussi la méthode.
- À la clôture : liste gelée, les testeurs ne cherchent plus, on s'arrête quand la liste est vide.

## Règle d'or
Réutiliser l'open source éprouvé (GPL/AGPL acceptées, usage personnel). Vérifier licence et dernière version, tenir `THIRD_PARTY.md` à jour. Trois échecs sérieux sur une brique = alternative suivante + ligne dans DECISIONS.md.

## Thread audio (non négociable)
- Dans le callback audio : aucune allocation, aucun verrou, aucun log, aucun appel JNI vers Kotlin.
- Commandes UI → moteur et mesures moteur → UI par files SPSC lock-free (`engine/src/main/cpp/core/SpscQueue.h`) ou atomiques.
- Séquenceur à l'échantillon près dans le thread audio, jamais de timers Kotlin.
- Le cœur (`engine/src/main/cpp/core/`) ne dépend pas d'Android : il compile et se teste sur Linux (`engine/host-tests/`).
- Float 48 kHz, AAudio exclusif + LowLatency via Oboe, mode performance soutenue.

## Vérifier avant de livrer
- `./scripts/host-tests.sh` : tests du moteur sur Linux (rendu hors-ligne, timing, ni NaN ni saturation).
- `./gradlew :app:testDebugUnitTest` (logique) et `./gradlew :app:verifyRoborazziDebug` / `recordRoborazziDebug` (captures d'écran, à regarder soi-même).
- `./gradlew :app:assembleRelease` : ne JAMAIS le lancer à chaque chantier ni à chaque phase (ça coûte du quota). Benjamin (2026-10-23) : l'APK ne se construit et ne s'envoie qu'une fois tout le plan terminé. La CI de GitHub fait ses propres constructions toute seule. La CI ajoute un test de fumée sur émulateur x86_64.
- `./scripts/live-bench.sh` : « écoute en direct », les morceaux joués comme sur le téléphone (moteur temps réel, mêmes commandes que l'appli), niveau seconde par seconde, alerte fondu / silence / saut. Benjamin (2026-10-24) : chaque audit et chaque écoute de vérification passent aussi par ce chemin, jamais seulement par l'export.
- APK : Benjamin (2026-10-24) : n'en construire et n'en envoyer que sur sa demande explicite. Déjà demandée : l'APK d'audit (étape G de `docs/PLAN-REPRISE.md`, consigne du 2026-10-31) et les versions release de l'Audit.
- CI rouge : lire les journaux, corriger, relancer. N'en parler que si réglé ou vraiment bloqué.
- CI rapide, pour toute la suite du projet (Benjamin, 2026-11-24 : « Fait en sorte que ça soit ainsi sur toute la suite du projet ») : beaucoup de vérifications côte à côte, aucune fausse erreur. Les tests de l'appli tournent en lots parallèles (`scripts/ci/shards.py`), chaque job vise moins de 30 minutes et a une limite d'au plus 50 ; un job qui grossit se découpe, on n'allonge jamais sa limite ; aucun test ne se perd (le job « Build, unit tests, screenshots » vérifie que chaque classe a tourné une seule fois). Garde-fou : `python3 scripts/ci/shards.py policy`, joué dans « Quick checks ». Tout nouveau job ou workflow suit la même règle.
- Audits (leçon des tours 0 à 5, 2026-11-06) : **l'outil de mesure se vérifie avant de mesurer**. Aucun lot de testeurs sans `scripts/bench/selftest.sh` vert et sans dérogation ; une réparation du banc se prouve par un test rouge avant, vert après ; un verdict « c'est le banc » se prouve par un test sans banc, jamais par une impression. Plan : `docs/audits/ultra/PLAN-BANC-FIABLE.md`.
- Audits, règle des niveaux (Benjamin, 2026-11-12 : « tester comme de vrais utilisateurs : débutant, moyen, pro ») : à partir du premier tour de testeurs après le tour 6, au moins un siège par niveau (curieux, débutant motivé, moyen, confirmé, pro), chacun avec une mission de son niveau dont l'oracle lit un résultat précis ; `libre` ne compte pour aucun niveau ; résultats lus par niveau ; un tour de contrôle ciblé peut y déroger s'il l'écrit dans son plan. Détail : `docs/audits/ultra/PLAN-NIVEAUX.md`.
- Captures (Benjamin, 2026-11-06) : toujours regarder l'écran **entier**, pas seulement ce qui vient de changer ; tout ajout se compare à ses voisins (forme, taille, alignement : `docs/DESIGN.md`, principe 11). Dans les audits, tout est analysé : chaque écran passe la grille « œil neuf » (`docs/audits/AUDIT-ULTRA.md` §12.11).

## Revue de fin de phase (obligatoire)
À la fin de chaque phase, AVANT de demander le feu vert : faire relire par un sous-agent neuf qui n'a pas écrit le code.
- Cible : les fichiers modifiés pendant la phase et les zones sensibles : callback audio sans allocation ni verrou, sauvegarde sans perte, plantages, fuites mémoire, tests qui vérifient vraiment quelque chose.
- Corriger tout ce qui est grave, noter le reste dans `docs/REVIEW.md`.
- Résumer le tout à Benjamin en trois lignes.

## Livraison
- Une branche et une pull request par phase ; chaque PR publie l'aperçu sur la pré-release fixe `preview`.
- Chaque fusion sur main publie une Release ; `releases/latest/download/pocket-studio.apk` = dernière version stable.
- versionCode = numéro d'exécution de la CI + 100 (dès l'étape G de `docs/PLAN-REPRISE.md` : l'APK 234 avait été faite en local quand la CI en était à 223). Toute APK envoyée et tout AAB pour Play viennent de la CI, jamais d'une construction locale (le mot de passe ne survit pas d'une session à l'autre) : une seule suite de numéros, toujours croissante, donc chaque version s'installe par-dessus la précédente et Play l'accepte. Changelog français de 5 lignes max dans `app/src/main/assets/changelog.txt`.
- Liste de recette du jalon en cours : `app/src/main/assets/recette.json` (à réécrire à chaque jalon).
- Benjamin (2026-11-08) : un test important à lui faire faire se demande **ici, dans la conversation**, un à la fois, avec le mode, les gestes et la réponse attendue (chemin vérifié dans le code avant). La page Recette n'est plus le canal principal.
- Signature : keystore chiffré `signing/release.p12` dans le dépôt, mot de passe dans le secret GitHub `SIGNING_PASSWORD`.

## Plan et suivi
- `docs/ROADMAP.md` : phases, jalons, critères d'acceptation.
- `docs/PROGRESS.md` : où on en est, prochaine étape exacte.
- `docs/DECISIONS.md` : journal des décisions.
- `docs/REVIEW.md` : revues de fin de phase et points restants.
- `docs/ARCHITECTURE.md` : schéma et modules.

# Compact instructions
Quand la conversation est compactée, le résumé garde, mot pour mot pour les identifiants :
- la tâche en cours et la prochaine étape exacte ;
- la branche, le dernier sha poussé, les lots ouverts avec leur état et leur nombre de refus ;
- les numéros des CI en cours et les tâches planifiées actives (id) ;
- les dernières consignes de Benjamin, citées ;
- ce qui n'est pas vert.

Les interdits (dépôt public, chansons de Benjamin, secrets, `git add` par chemin, branches permises) sont dans ce fichier, rechargé après chaque compactage : les relire plutôt que les résumer. Pendant un tour, relire `docs/audits/ultra/EN-COURS.md` avant d'agir.

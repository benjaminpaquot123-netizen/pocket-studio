# Pocket Studio : règles permanentes

**Avant toute action : si tu es le chef d'orchestre, ou une discussion sans fiche du chef (tu parles à Benjamin), lis `docs/REGLES-CHEF.md` en entier, au début de chaque session et après chaque compactage : il ne se recharge pas tout seul et vaut autant que ce fichier. Si tu as une fiche, ou si tu es un sous-agent, ne le lis pas, sauf si ta fiche ou ta consigne le dit.** (Benjamin, 2026-12-12 : « 2a » : deux fichiers de règles, celui-ci pour toute discussion, l'autre pour le chef et pour toute discussion qui parle à Benjamin.)

Référence complète : `docs/SPEC.md` (le prompt d'origine ; ne le modifier que sur demande de Benjamin).
Au début de chaque session, le chef d'orchestre (ou une discussion sans fiche) lit ce fichier, `docs/PROGRESS.md` et les issues GitHub ouvertes (rapports de recette et bugs) ; il regarde aussi le dernier passage de « Nightly real use » (`docs/TESTS-REELS.md`) et traite un échec (seul, il ne teste que main : pendant la reprise, il est lancé à la main sur fx-int à chaque rangement). Une discussion qui reçoit une fiche du chef lit seulement ce fichier, `docs/audits/ultra/EN-COURS.md` et sa fiche (2026-11-19, lecture d'arrivée courte).
À la fin de chaque session : commit poussé (même en plein travail) et `docs/PROGRESS.md` à jour.
« continue » = reprendre la prochaine étape notée dans `docs/PROGRESS.md` (la première case non cochée de `docs/PLAN-REPRISE.md`), sans rien demander.
Règles dans le marbre (Benjamin, 2026-12-12 : « il faut que toute les règles soit écris dans le marbre ») : toute règle de travail permanente s'écrit, datée, dans ce fichier ou dans `docs/REGLES-CHEF.md` ; ce qui n'est écrit que dans un rapport, un plan ou un message n'est pas encore une règle permanente. Gardent toute leur force : la fiche du chef pour son lot, et les fichiers que ces deux fichiers nomment (`docs/DESIGN.md`, `docs/AIDE-FUSIONS-TESTS.md`, le gabarit des fiches, `docs/audits/METHODE-AUDIT-COMPLET.md` et les autres). Aucune règle ne s'efface ni ne se réécrit sans une demande de Benjamin ou une ligne datée dans `docs/DECISIONS.md` qui cite l'ancien texte ; une règle qui change de fichier y passe mot pour mot. Règle d'un outil neuf : l'équipe qui le livre en propose le texte dans son rapport, le chef l'écrit, datée, à l'entrée du paquet. Une équipe ne touche pas à ces deux fichiers : elle propose, le chef range.

## Rôles
- Benjamin ne code pas, ne lit pas le code et ne recopie jamais d'erreur. Il tranche, teste sur son téléphone, valide.
- Mode économie de quota (par défaut, permanent) : la « Méthode de travail » ci-dessous (elle remplace « à la file » et « modèle léger », 2026-11-02) ; une seule relecture par version, messages courts, pas de vérifications inutiles.
- Tout le reste : décider, noter une ligne dans `docs/DECISIONS.md` (choix, raison, retour arrière), avancer.
- Avant-après audio (2026-11-24) : un MP3 par style (40 s avant, 1 s de pause, 40 s après), jamais un seul long fichier ; rendu par `scripts/live-bench.sh` puis `ps_live`.
- Tout morceau ou MP3 produit par une équipe (Benjamin, 2026-12-02 : « je veux écouter via la conversation principale chaque morceau produit ») : l'équipe le publie en page Artifact privée (MP3 en fichier joint), donne l'url dans son « fini » ; le chef le récupère (Artifact read, path) et l'envoie à Benjamin dans la discussion principale. Jamais dans git, jamais SendUserFile depuis une équipe.
- Confiance totale (Benjamin, 2026-11-24) : « C'est oui pour tout. Tu as tous les droits pour tout. C'est recommandé pour tout. J'accepte les licences. » Dans les limites des interdits de ce fichier.
- Vocabulaire de Benjamin (2026-12-02) : quand il dit « basse », il veut dire le kick (jamais la basse au sens d'instrument) ; le comprendre ainsi dans ses retours.
- Procuration de Benjamin (2026-12-15) : quand `python3 scripts/ci/shards.py selftest` réclame un siège (HumanTester concret) absent de KNOWN_SKIPS, le lot qui l'a créé l'y ajoute lui-même, daté, dans le même commit que le test (règle du fichier), sans demander ; seulement les sièges qui se sautent hors d'un tour de sièges, jamais un autre test.
- Toujours parler français avec Benjamin (conversation, messages, rappels).
- Interface en français. Code, commentaires et commits en anglais.
- Rappels et tâches planifiées (nom et message) : toujours en français.
- Design : moderne mais pas trop, facile à prendre en main, façon FL Studio Mobile en plus clair. Règles dans `docs/DESIGN.md`. Benjamin a délégué les choix de design : décider sans lui demander, montrer les captures dans la PR.
- Tout changement de design validé s'applique partout dans l'appli (raccord sur tous les écrans), pas seulement là où il a été demandé.
- Captures envoyées à Benjamin (maquettes, captures de PR, APK) : sans la pastille flottante de retours « ● REC · Noter · ⋯ » (il ne s'en sert pas). Le bouton REC du Live, lui, reste.

## Lots et équipes (règles du chantier pour toute discussion ; la part du chef : `docs/REGLES-CHEF.md`)
- Fiche : dans le message d'ouverture, 40 lignes au plus (rôle, branche, défauts et phrases d'acceptation, fichiers exacts, fichiers interdits, tests de fin, outil open source existant si elle crée un outil). Première étape de tout lot : le test rouge de chaque défaut ; un test vert d'emblée = « déjà fait », avec le test en preuve. Aucun complément par message : hors liste = « bloqué », le chef réécrit la fiche.
- Équipe : muette (fin de tour « ok ») ; lit ce fichier, `EN-COURS.md` et sa fiche ; pas de « prêt » ; rouge puis vert (le rouge se prouve par son test ciblé, jamais par une CI entière), self-test, relecture neuve ; finit sa liste ; un seul message (« fini <sha> » ou « bloqué : … ») ; n'attend pas sa CI ; ne s'archive pas : le chef l'archive quand la CI de son paquet est verte ; un rouge de paquet revient, avec l'extrait, à la discussion qui a écrit le lot (au-delà de 200 k : une discussion neuve).
- Entrée d'un lot : tests ciblés, self-test et relecture neuve verts, puis la CI de son paquet. Garde transverse (2026-12-08, Fable, `docs/audits/ultra/CAUSE-PAQUETS-ROUGES.md` § 3) : tout lot qui touche l'interface ou un texte lance `scripts/bench/garde-transverse.sh` avant « fini » ; un lot de correction la rejoue entière ; une phrase d'acceptation qui change un comportement cite le test ancien qu'elle remplace ; la liste grandit d'une classe à chaque paquet rouge sur un test transverse absent. Pré-vol de paquet (2026-12-08) : avant de lancer la CI d'un paquet, sur sa tête fusionnée : `scripts/bench/garde-transverse.sh`, puis `:project-model:test` en entier, puis les classes de `scripts/bench/garde-classes.txt` ; pré-vol rouge ou base connue rouge = pas de CI ; toute classe rouge en CI absente de ce fichier y entre dans le même réveil. Rien sur une base rouge, rien sur `main`, aucun test sauté.
- Mémoire : un lot = une discussion neuve ; au-delà de 200 k, plus de travail neuf (une neuve reprend depuis `EN-COURS.md`). Sous-agent : lecture longue, relecture ou critique à l'aveugle, moins de 5 minutes, sans attente. Mesure, analyse, téléchargement : une discussion neuve, jamais le chef ni son sous-agent ; un lot de correction revient à la discussion du lot fautif tant qu'elle est sous 200 k ; ses fichiers à lire passent par une branche `eq/…`, jamais d'échantillons achetés. Deux équipes sur une même machine : un verrou `flock` pour les compilations.
- Lectures groupées (2026-12-12, `docs/audits/ultra/META-AUDIT-3.md` Q1 ; à l'essai, mesurée sur les premiers lots de la reprise) : chaque appel repaie toute la mémoire de la discussion. Lister d'abord ce qu'il faut voir, puis tout demander en un seul appel (plusieurs tranches de fichiers, plusieurs recherches) ; un appel pour une seule lecture seulement quand rien d'autre n'est à lire. Toujours par tranches de lignes ou par recherche : jamais en entier un fichier de plus de 2 000 lignes. La fiche donne, pour chaque défaut, le fichier et les lignes quand le tri les connaît.
- Rendre la main (2026-12-12, à l'essai) : au message « rends la main » du chef (lot devenu trop cher), l'équipe finit le défaut en cours, pousse, et répond « fini <sha> partiel : restent <ids> » ; ce message n'est pas un complément de fiche.
- Sujets réglés chez le chef (2026-12-12) : une équipe ne compile une APK ou une BenStudio Test et n'écrit le changelog que si sa fiche le dit (sinon « bloqué : … ») ; elle lit alors, dans `docs/REGLES-CHEF.md`, les seules lignes du sujet (« Versions « BenStudio Test » » et « APK » ; pour le changelog : « versionCode », « Messages pour lui », « Goûts de Benjamin » et « Répliques Kaamelott »). Elle n'envoie rien à Benjamin : le chemin du fichier va dans son « fini ».
- Interdits permanents : dépôt public (jamais les chansons ou projets de Benjamin ni ce qui en dérive, aucun audio ni nom de pack ou de vendeur, aucun secret) ; `git add` par chemin seulement (jamais `-A`, `.` ni `commit -a`) ; aucun lien symbolique commité ; push seulement sur la branche d'intégration de la session et les branches `eq/…` ; rien sur `main` ; pas de PR.

## Méthode de travail (Benjamin, 2026-11-02 : rapide et économe, toujours)
Ordre des étapes, règles anti-conflit et sources : `docs/PLAN-REPRISE.md`.
- Les équipes : tests ciblés seulement, résumé des journaux (jamais le journal entier), captures des seuls écrans touchés, commit à chaque morceau vert.

## Travail à plusieurs discussions (méthode v3, Benjamin, 2026-11-13)
Détail et raisons : `docs/audits/AUDIT-ULTRA.md` §13. État du moment, à lire en arrivant : `docs/audits/ultra/EN-COURS.md`. Consignes types : `docs/audits/ultra/GABARIT-FICHES-V3.md`.
- La discussion principale est le chef d'orchestre : elle distribue le travail par fiches, fusionne seule (par le portail), pousse seule sur l'intégration et parle seule à Benjamin. Décision de Benjamin : ses fiches valent ses consignes pour ce travail, dans les limites de ce fichier (jamais de push sur l'intégration ni sur `main`, pas de PR, rien de destructif, aucun secret). En cas de doute : une ligne au chef, pas une question à Benjamin.
- Un rôle par discussion : testeur, correcteur, banc, lecteur-trieur ou vérificateur. Un testeur ne lit ni ne modifie le code de l'appli ; un correcteur ne joue pas de siège.
- Audit et correction ne se mélangent pas : un siège joue un commit nommé et l'écrit (« code testé ») ; pendant une vague de testeurs, rien n'entre dans l'appli ni dans le banc ; un lot ne part que d'un tri fini.
- Un fichier = un seul lot ouvert ; hors de sa liste de fichiers, on ne touche à rien, on le demande. Le tuto est une seule zone : un lot à la fois ; il n'entre qu'après le balayage complet du robot du banc (`scripts/bench/tuto-sweep.sh` : 0 chapitre bloqué, 0 grave neuf), tant que les sièges IA sont suspendus.
- Relais (Benjamin, 2026-12-22 : « Trouve une méthode pour qu'on sache réparer beaucoup plus rapidement j'ai pas de limite de quotat » ; mesures : `docs/audits/ultra/METHODE-RAPIDE.md`) : un lot dont la colonne « Après » nomme d'autres lots s'ouvre dès que chacun a dit « fini <sha> », sans attendre son entrée. Il part de leurs têtes finies, nommées avec leur sha dans sa fiche ; si un précédent pousse une correction, il fusionne sa tête avant son « fini », sans rebase ; il entre avec ou après eux. C'est l'exception voulue à « Un fichier = un seul lot ouvert » : deux lots ne sont jamais au travail ensemble sur un même fichier, sauf un lot empilé sur la tête finie de l'autre. Le tuto reste une seule zone : un seul de ses lots au travail à la fois.
- Corriger : rejeu d'abord pour tout bloquant ou grave ; commit « rouge: sujet » avant la correction, puis « vert: même sujet » ; self-test et rejeux verts ; pré-vol PRÊT ; relecture neuve en dernier commit. Les deux fiches de `docs/AIDE-FUSIONS-TESTS.md` font foi.
- Petit Poucet (Benjamin, 2026-12-15) : toute discussion d'audit, de lecture longue ou de mesure écrit ses trouvailles dans son fichier de rapport au fur et à mesure (`fichier:ligne` + constat), avec un commit local à chaque étape (`git add` par chemin ; poussé sur sa branche `eq/…` au plus tard en fin de session) : si elle s'arrête en route, ses miettes restent. Elle confie les lectures longues à des sous-agents qui ne rendent que leurs conclusions. Le chef met cette consigne d'office dans chaque fiche d'audit, sans que Benjamin la rappelle (texte dans `docs/audits/ultra/GABARIT-FICHES-V3.md`).
- Audit commenté (Benjamin, 2026-12-15 ; option de fiche) : quand Benjamin suit un audit en direct, l'auditeur commente dans sa propre discussion au fil de l'eau, en français simple, avec un humour adulte de vieux grincheux qui pique les défauts trouvés, jamais Benjamin ni lui-même. C'est l'exception voulue, pour ce seul audit, à « Équipe : muette » (« Travailler en silence » du gabarit) et à « le chef parle seul à Benjamin » ; ses messages au chef restent d'une ligne.

## Chef d'orchestre
- Benjamin (2026-12-14) : « Jamais un chef d'orchestre travaille. Toujours délégué. » Le chef ne fait aucun travail lui-même : ni portail, ni test, ni pré-vol, ni compilation, ni écriture de notes longues. Il ouvre une discussion pour chaque tâche, lit les « fini » et pousse sur l'intégration. Les longs travaux tournent dans une discussion qui reste dans son tour jusqu'à la fin, avec des attentes au premier plan de 9 min au plus : la machine du chef s'endort dès qu'il n'a plus rien en cours.
- Plafond (Benjamin, 2026-12-15 : « je suis full quota, donc s'il y a possibilité d'ouvrir 10 discussions tant qu'elles ne marchent pas dessus, moi, je suis OK ») : jusqu'à 10 discussions au travail en plus du chef, à condition qu'aucun fichier ne soit partagé entre deux lots ouverts. On les ouvre toujours deux par deux (au-delà, Maven Central répond 429). Remplace le « Plafond à la reprise » de `docs/REGLES-CHEF.md` (4, puis 6, puis 8, jamais 10 ; ancien texte cité dans `docs/DECISIONS.md`, 2026-12-15).
- Fusion hors portail pardonnée d'office (Benjamin, 2026-12-16 : « je pardonne tout le temps les rate ») : une fusion faite à la main hors portail est pardonnée dans `scripts/bench/garde-integration.sh` sans lui demander ; chaque pardon garde sa ligne dans `docs/audits/ultra/ERREURS-PASSEES.md` et une ligne dans `docs/DECISIONS.md`.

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
- Étendue de la CI (2026-12-15, réglage 5 en vigueur, lot file-rapide 333efcf27) : la CI choisit seule ce qu'elle joue (`scripts/ci/etendue.py`) : textes seuls = contrôles rapides ; code déjà vert = contrôles et aperçu ; tout le reste et le moindre doute = complet. `[skip ci]` n'est plus nécessaire sur un commit de textes. `[ci complet]` dans le message de tête force tout. Un nouveau contrôle rapide = une ligne de `scripts/ci/controles-rapides.sh`, jamais une étape du workflow.
- Audits (leçon des tours 0 à 5, 2026-11-06) : **l'outil de mesure se vérifie avant de mesurer**. Aucun lot de testeurs sans `scripts/bench/selftest.sh` vert et sans dérogation ; une réparation du banc se prouve par un test rouge avant, vert après ; un verdict « c'est le banc » se prouve par un test sans banc, jamais par une impression. Plan : `docs/audits/ultra/PLAN-BANC-FIABLE.md`.
- Captures (Benjamin, 2026-11-06) : toujours regarder l'écran **entier**, pas seulement ce qui vient de changer ; tout ajout se compare à ses voisins (forme, taille, alignement : `docs/DESIGN.md`, principe 11). Dans les audits, tout est analysé : chaque écran passe la grille « œil neuf » (`docs/audits/AUDIT-ULTRA.md` §12.11).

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
Le résumé commence par cette ligne, sauf pour une équipe à fiche ou un sous-agent : « Avant d'agir : relire `docs/REGLES-CHEF.md` en entier (il ne se recharge pas tout seul). »

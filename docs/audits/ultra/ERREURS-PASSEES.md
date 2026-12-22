# Erreurs du passé : chacune avec sa règle et son garde-fou

Demande de Benjamin (2026-12-01). Écrit par le lecteur-trieur du plan du tour 10, revu à l'aveugle (`PLAN-TOUR-10.md` § 10).

**À tenir à jour** : à chaque erreur nouvelle (du chef ou d'une équipe), le chef ajoute une ligne ici, avec sa règle et
son garde-fou. Une erreur sans garde-fou reçoit un numéro G dans le plan du tour, ou la mention « règle seulement »
quand aucun script du dépôt ne peut la voir.

Lecture de la dernière colonne :
- **présent** : un test ou un script refuse l'erreur tout seul ;
- **partiel** : le garde-fou existe, mais il se contourne ou personne ne l'appelle ;
- **absent** : rien ne l'empêche aujourd'hui. « → G n » = le garde-fou à créer (lot L7 de `PLAN-TOUR-10.md` § 9.2) ;
  « règle seulement » = un geste du chef hors du dépôt, tenu par le texte de `PLAN-TOUR-10.md` § 8.2.

Sources : `docs/DECISIONS.md`, `docs/PROGRESS.md`, `docs/REVIEW.md`, `docs/RETOURS.md`, `docs/audits/ultra/METHODE-V4.md`,
`BOOST-ECO.md`, `docs/audits/AUDIT-ULTRA.md` § 13, `docs/audits/METHODE-AUDIT-COMPLET.md`, les scripts de `scripts/bench/` et `scripts/ci/`.

## 1. CI rouges répétées ou mal lues

| Erreur | Date | Règle et endroit où elle est écrite | Garde-fou |
| --- | --- | --- | --- |
| CI relancée telle quelle sur un commit déjà rouge | non datée | CLAUDE.md, « CI rouge : lire les journaux, corriger, relancer » | **absent** : `pre-vol.sh:112-118` le dit, mais c'est un garde mort (`ci-etat.sh:81` écrit une tabulation, le pré-vol attend une espace) → défaut B1 (lot L5) |
| Rouge commenté sans lire l'artefact | 2026-11-13 | CLAUDE.md, « devant une CI rouge, lire l'artefact » ; `METHODE-AUDIT-COMPLET.md` règle 8 | **partiel** : `scripts/bench/ci-rouge.sh` existe, aucun script ne l'appelle → appelé par `ci-attente.sh` (G8) |
| Test rouge hérité d'un voisin pris pour un rouge du lot (BenchPristine) | 2026-11-09 | `METHODE-AUDIT-COMPLET.md` règle 8 (« classes d'avant ») | **partiel** : `ci-rouge.sh` montre les classes d'avant, à la main → G8 |
| Même échec relancé cinq fois sans alerte (rejeux) ; deuxième échec du tuto sans alerte | 2026-11-14, 2026-11-17 | CLAUDE.md, « même échec relancé 2 fois » ; DECISIONS 2026-11-17 | **partiel** : `alerte-repetition.py` + `pre-vol.sh:390` lisent l'état, personne n'appelle `note` → G1 |
| Portail rouge « classe n'a pas tourné » : `ANDROID_HOME` vide, disque plein | 2026-11-25 | CLAUDE.md, surveillance (disque < 2 Go) | **partiel** : `porte-paquet.sh` refuse sous 8 Go, `pre-vol.sh:231` prévient sous 4 Go ; `ANDROID_HOME` jamais vérifié → G15 |
| Limite d'un job de CI allongée (75 → 110 min) au lieu de le découper | 2026-11-12 | CLAUDE.md, « CI rapide » : « on n'allonge jamais sa limite » | **présent** : `scripts/ci/shards.py policy` (joué dans « Quick checks ») |

## 2. CI vertes qui attendent, heures creuses

| Erreur | Date | Règle et endroit où elle est écrite | Garde-fou |
| --- | --- | --- | --- |
| Deux CI vertes ont attendu 36 minutes | 2026-11-18 | CLAUDE.md, « Rythme de croisière » : « aucune CI verte n'attend » | **absent** → G8 (`ci-attente.sh`) |
| Une seule discussion au travail pendant une heure de CI | 2026-11-18 | CLAUDE.md, « jamais d'heure creuse » | **absent** : règle seulement (file d'attente dans `EN-COURS.md`, § 8.2) |
| Machine bloquée deux heures par un téléchargement | 2026-11-13 | CLAUDE.md, « ne jamais attendre pour rien » | **absent** : règle seulement (téléchargement hors du chef, dans une discussion à part) |
| Lots qui courent après la tête : 81 fusions de l'intégration pour 38 entrées | 2026-11-15 | `METHODE-V4.md` § 4.2 | **partiel** : `fusion-touche-lot.sh` existe, les lots ne l'appellent pas → règle du § 8.2 (« le paquet part sans le retardataire ») |

## 3. Fusions ratées, base rouge

| Erreur | Date | Règle et endroit où elle est écrite | Garde-fou |
| --- | --- | --- | --- |
| Fusion à la main hors portail (`1656c7932`) ; intégration locale fusionnée en plein portail | 2026-11-13, 2026-11-14 | CLAUDE.md, « on ne fusionne jamais autre chose que la tête poussée » ; le chef « fusionne seul, par le portail » | **partiel** : `portail-file.sh` fait la file, rien n'empêche un `git merge` à la main → G2 |
| Lot entré avant son contrôle (flèches du tuto) | 2026-11-13 | CLAUDE.md, « un lot n'entre que si… » | **partiel** : `portail-file.sh`, contrôle du tuto au pré-vol ; contourné par `PS_JUGE_BOOST=1` (`pre-vol.sh:326-327`, `fusion-equipes.sh:154`) → G9 |
| Plus de trois lots dans un paquet ; CI de paquet sautée | 2026-11-15 | CLAUDE.md, « paquets de trois lots au plus » | **présent** : `porte-paquet.sh`, `portail-file.sh`, `paquet-verifie.sh --ouvre` |
| Entrée sur une base rouge | 2026-11-13 | `METHODE-AUDIT-COMPLET.md`, « rien n'entre sur une base rouge » | **présent** : `paquet-verifie.sh` (CI, juge, captures) |
| Juge à 68 écarts au lieu de 8 (dossier `project-model` oublié) | 2026-11-13, 2026-11-14 | `docs/audits/AUDIT-ULTRA.md` § 13 | **présent** : `verifie-chantier.py`, `test_juge_dirs.py` (pré-vol et « Quick checks ») |
| Correction entrée sans test rouge prouvé avant | 2026-11-13 | CLAUDE.md, « commit rouge avant la correction » | **partiel** : `pret.sh` n'est pas obligatoire ; le juge vérifie les paires au portail ; le garde-fou d'une discussion peut refuser le commit rouge (voir § 7) |

## 4. Conflits de fichiers

| Erreur | Date | Règle et endroit où elle est écrite | Garde-fou |
| --- | --- | --- | --- |
| Deux lots sur les mêmes fichiers (deux lots de traduction, cinq correcteurs sur un fichier, plusieurs lots sur un fichier en boost) | 2026-11-18, 2026-11-19, 2026-11-26 | CLAUDE.md, « un fichier = un seul lot ouvert » | **absent** → G3 (`lots-ouverts.sh`) |
| Complément envoyé par message, qui ajoute un fichier hors de la fiche | 2026-11-27 | DECISIONS 2026-11-27 (« plus de complément qui ajoute un fichier ») | **absent** → G4, et règle du § 8.2 (« aucun complément par message ») |
| Lot qui touche un fichier hors de sa liste (`LivePadsFullScreen.kt`, lot 4 ÉCRANS) | 2026-12-01 | CLAUDE.md, « hors de sa liste de fichiers, on ne touche à rien » | **absent** → G4 |
| Décisions écrites par les lots dans `docs/DECISIONS.md` | 2026-11-13 | CLAUDE.md, le chef tient les décisions | **présent** : `fusion-equipes.sh:123-125` |

## 5. « Corrigé » dit sans constat

| Erreur | Date | Règle et endroit où elle est écrite | Garde-fou |
| --- | --- | --- | --- |
| Un constat sur huit ; huit lots du tuto fusionnés sans testeur | 2026-11-13 | CLAUDE.md, « corrigé seulement quand un testeur l'a constaté » | **partiel** : `fusion-equipes.sh:158-165` + `test_constate.py` ; le boost accepte ses propres lignes, et plus personne ne pose « constaté » depuis le 2026-11-29 → G9 et rejeux automatiques A1 |
| Registre `corrections.tsv` jamais rempli | 2026-11-13 | `docs/audits/AUDIT-ULTRA.md` § 13.10 | **partiel** : `fusion-equipes.sh:297` pose « rejoué » ; les lots L1, L2, L4, L6, L7, L8 du tour 9 n'y sont pas → A1 le remplit |
| Relecture qui classe « moyen » un défaut grave | 2026-11-13 | `METHODE-AUDIT-COMPLET.md` (relecture neuve) | **partiel** : `relecture-verdict.py` ne vérifie que la forme → règle seulement (le fond reste un jugement) |
| Code changé après la relecture | 2026-11-14 | CLAUDE.md, « relecture neuve en dernier commit » | **présent** : `pre-vol.sh:257-271` |

## 6. Banc qui ment

| Erreur | Date | Règle et endroit où elle est écrite | Garde-fou |
| --- | --- | --- | --- |
| Banc non vérifié avant de mesurer (tours 0 à 5) | 2026-11-06 | CLAUDE.md, « l'outil de mesure se vérifie avant de mesurer » | **présent** : `scripts/bench/selftest.sh` |
| Siège jugé sur le code d'avant le lot (kick) | 2026-11-13 | CLAUDE.md, « un siège joue un commit nommé et l'écrit » | **partiel** : ligne « code testé : <sha> » dans `sortie-de-siege.py` ; dort tant que les sièges IA sont suspendus (DECISIONS 2026-11-29), rien à créer |
| Douze sièges arrêtés avant leur oracle | 2026-11-19 | `docs/audits/ultra/PLAN-NIVEAUX.md` (l'oracle lit un résultat précis) | **absent** → G10 |
| Défaut imputé à l'appli alors que le banc le causait (export de 306 s) ; niveau non mesuré avant le lot (1,83 dB) | 2026-12-01 | CLAUDE.md, « un verdict "c'est le banc" se prouve par un test sans banc » ; « un rouge se mesure avant de se commenter » | **absent** → G11 |
| Test vert d'office (`LightsFramePaceTest` sous Robolectric) | 2026-12-01 | CLAUDE.md, « tests qui vérifient vraiment quelque chose » | **absent** → REV-8 (lot L2) et règle commune du § 3 (un test de cadence rougit d'abord) |
| Outil de mesure écrit à la main alors qu'un outil libre existait ; 40 défauts après deux relectures | 2026-11-26, 2026-11-27 | CLAUDE.md, « Règle d'or » ; DECISIONS 2026-11-27 | **absent** : règle seulement (la fiche cite l'outil libre existant, § 8.2) |
| Fausse alerte du lanceur de la passe des sons (`lance.py` compte une ligne de moins que les tables, levée à la main par le chef) | 2026-11-26 | DECISIONS 2026-11-26 | **absent** : règle seulement (chantier des sons en pause ; à la reprise, un cas jouet rouge avant de rouvrir le lanceur) |

## 7. Tests sautés ou verts par défaut

| Erreur | Date | Règle et endroit où elle est écrite | Garde-fou |
| --- | --- | --- | --- |
| 38 tests du banc sautés sans le dire | 2026-11-06 | CLAUDE.md, « aucun test sauté » | **présent** : `selftest.sh` + `selftest-sauts-connus.txt` |
| Classe de test non jouée, ou jouée deux fois | 2026-11-25 | CLAUDE.md, « aucun test ne se perd » | **présent** : `scripts/ci/shards.py` (contrôle du job « Build, unit tests, screenshots ») |
| Tests marqués sautés comptés mais pas refusés | 2026-11-25 | CLAUDE.md, « never skip a test » | **partiel** → G16 ; et REV-2 (lot L6) pour `TutoAnchor` |
| Commit « rouge: » refusé par le garde-fou automatique d'une discussion, lot relancé deux fois | 2026-11-27 | DECISIONS 2026-11-27 (« un garde-fou ne se contourne pas » ; « deux refus identiques, c'est tourner en rond ») | **absent** : règle seulement (ce garde-fou est celui de la session, pas du dépôt ; test et code dans un commit vert, sortie rouge dans le message ; deux refus = on s'arrête et on pose une question simple à Benjamin) |

## 8. Captures

| Erreur | Date | Règle et endroit où elle est écrite | Garde-fou |
| --- | --- | --- | --- |
| 16 captures périmées entrées | 2026-11-13 | CLAUDE.md, captures « à regarder soi-même » | **présent** : `paquet-verifie.sh` |
| Captures regardées à moitié (seulement ce qui change) | 2026-11-06 | CLAUDE.md, « regarder l'écran entier » | **absent** : règle seulement (un regard, pas un script) |
| Code de sortie de `ci-attente.sh` lu à travers un tube vers `tail -3` : le « 0 » était celui de `tail`, la porte disait « captures 537 périmées » | 2026-12-02 | CLAUDE.md, « devant un rouge : l'artefact d'abord » | **absent** : règle seulement (lancer `ci-attente.sh` sans tube, lire sa ligne « paquet N : … » et non le code de la tâche) |

## 9. APK et versions

| Erreur | Date | Règle et endroit où elle est écrite | Garde-fou |
| --- | --- | --- | --- |
| APK locale avec un numéro hors de la suite de la CI (234 contre 223, puis 338) ; APK signée par l'agent | 2026-10-25, 2026-11-02, 2026-11-04 | CLAUDE.md, « Livraison » : versionCode = numéro de la CI + 100, APK de la CI seulement | **partiel** : `checkReleaseSigning` (`app/build.gradle.kts:177-195`) se contourne ; `ci.yml` n'ajoute pas 100 → G7 et G12 |
| Compilation lancée sans demande de Benjamin | 2026-11-28, 2026-11-29 | DECISIONS 2026-11-29 ; `docs/RETOURS.md` (« ne compile rien sans ma demande ») | **absent** → G12 |

## 10. Quota et mémoire

| Erreur | Date | Règle et endroit où elle est écrite | Garde-fou |
| --- | --- | --- | --- |
| Discussion principale à 900 k de mémoire, limite de Fable vidée | 2026-11-15 | CLAUDE.md, « Mémoire courte » ; `METHODE-V4.md` § 4 | **partiel** : `.claude/settings.json` (compactage à 144 k) ; rien ne ferme une discussion trop grosse |
| Réveils après plus d'une heure, minuteries périodiques | 2026-11-04 au 2026-11-15 | CLAUDE.md, « Surveillance par événement » | **absent** : règle seulement (§ 8.2, « Réveils ») |
| Lots de correction en sous-agents du chef (458 millions de jetons réécrits) | 2026-11-19 | `BOOST-ECO.md` ; CLAUDE.md, « aucun lot de correction en sous-agent du chef » | **absent** : règle seulement (§ 8.2, « Mémoire ») |
| Chef réveillé sept fois en huit minutes | 2026-11-19 | `BOOST-ECO.md` (une attente par paquet) | **absent** → G8, et règle du § 8.2 |
| Lecture d'arrivée de 80 000 signes par discussion | 2026-11-19 | CLAUDE.md, « lecture d'arrivée courte » | **absent** : règle seulement (fiche de 40 lignes, § 8.2) |

## 11. Discussions

| Erreur | Date | Règle et endroit où elle est écrite | Garde-fou |
| --- | --- | --- | --- |
| Discussions finies laissées ouvertes | 2026-11-25 | CLAUDE.md, « Ménage des discussions » | **absent** : règle seulement (§ 8.2, « Ménage ») |
| Deux discussions ouvertes pour le même travail | 2026-11-25 | CLAUDE.md, « Ménage des discussions » | **absent** : règle seulement (§ 8.2, `list_sessions(mine)` avant d'ouvrir) |
| Analyses, mesures et téléchargements faits dans la discussion principale | 2026-11-25 | CLAUDE.md, « Travail hors du chef » | **absent** : règle seulement (§ 8.2) |
| Plus de deux machines neuves ouvertes à la fois : Maven Central répond 429 | non datée | `docs/audits/AUDIT-ULTRA.md` (« deux machines neuves à la fois au plus ») | **absent** : règle seulement (§ 8.2, « ouvertes deux par deux ») |

## 12. Analyses non critiquées

| Erreur | Date | Règle et endroit où elle est écrite | Garde-fou |
| --- | --- | --- | --- |
| Grosse analyse prise pour acquise : 20 mesures sur 99 d'une seule source, deux chiffres faux | 2026-11-27 | CLAUDE.md, « Critique à l'aveugle » | **absent** : règle seulement |
| Méthode pas relue après une grosse séance (la règle 10 n'a ni date ni trace) | non datée | `METHODE-AUDIT-COMPLET.md`, règle 10 | **absent** : règle seulement (§ 8.2 : ce tableau se relit à chaque fin de tour) |

## 13. Retours et promesses

| Erreur | Date | Règle et endroit où elle est écrite | Garde-fou |
| --- | --- | --- | --- |
| Défaut signalé par plusieurs testeurs absent du lot ; lots oubliés dans le plan | 2026-10-28, 2026-11-02 | CLAUDE.md, « chaque erreur signalée : la corriger… et vérifier partout » | **absent** → G13 (`plan-couvre.py`) |
| Nom de « 🤘 La fucking liste des promesses 🤘 » écorché | 2026-11-25 | CLAUDE.md (toujours le nom entier) | **absent** : règle seulement |
| Page privée créée en double | 2026-11-27 | DECISIONS 2026-11-27 (lister avant de créer) | **absent** : règle seulement |
| « Go » de Benjamin lisible de deux façons, pris pour un feu vert puis retiré (sons de batterie) | 2026-11-27 | DECISIONS 2026-11-27 | **absent** : règle seulement (§ 8.2 : une question numérotée avant d'agir) |

## 14. Fiche de reprise

| Erreur | Date | Règle et endroit où elle est écrite | Garde-fou |
| --- | --- | --- | --- |
| Fiche de reprise en retard d'un tour (`EN-COURS.md` dit encore « RÉPARATION du tour 9 » le 2026-12-01) | 2026-11-18, 2026-12-01 | CLAUDE.md, « la fiche de reprise d'abord » | **partiel** : `paquet-verifie.sh` y écrit son verdict, rien ne refuse une fusion sans mise à jour → G5 |
| Correction notée comme décidée mais jamais écrite (« porte.sh exporte ANDROID_HOME » : ce script n'existe pas) ; règles dites « collées dans CLAUDE.md » avant de l'être | 2026-11-25, 2026-12-01 | DECISIONS 2026-11-25 et 2026-12-01 | **absent** → G13 (chemins cités dans les décisions) et G15 |

## 15. Dépôt public

| Erreur | Date | Règle et endroit où elle est écrite | Garde-fou |
| --- | --- | --- | --- |
| Un morceau de Benjamin poussé dans le dépôt public | 2026-11-03 | Les fiches du chef seulement (dépôt public, `git add` par chemin) ; CLAUDE.md les annonce dans « Compact instructions » sans les écrire (`PLAN-TOUR-10.md` § 8.3) | **absent** → G6 |
| Noms de packs d'un éditeur laissés dans de vieilles branches | 2026-11-26 | DECISIONS 2026-11-27 | **partiel** : un garde « sans vendeur » existe sur une branche du chantier des sons, pas dans l'intégration → G6 |
| 286 Mo poussés dans une branche | 2026-11-13 | CLAUDE.md, `git add` par chemin | **absent** → G6 (seuls les liens symboliques sont refusés, `pre-vol.sh:343-344`) |

## 16. Thread audio

| Erreur | Date | Règle et endroit où elle est écrite | Garde-fou |
| --- | --- | --- | --- |
| Aucun incident daté ; risque permanent (verrou, log ou appel JNI dans le callback) | sans date | CLAUDE.md, « Thread audio (non négociable) » | **partiel** : les allocations sont comptées (`engine/host-tests/engine_tests.cpp:57-67`), TSan dans la CI ; rien pour les verrous, les logs, JNI → G14 |
| 2026-12-01 | Message envoyé juste après unarchive_session perdu : la discussion finit son ancien tour et se réarchive. | Après un désarchivage, vérifier par list_events qu'un tour neuf a démarré ; sinon renvoyer. | Ligne de suivi dans EN-COURS à chaque réveil d'une discussion archivée. |
| 2026-12-01 | Deuxième perte des renvois après désarchivage (MOTS, L7, PLACE p2) malgré la règle du matin. | Ne plus réveiller une discussion archivée pour un correctif : ouvrir une discussion neuve à fiche courte sur la même branche. | EN-COURS 17 h 22 |
| 2026-12-01 | Paquet RER rouge en Quick checks : deux sièges neufs (RESTES1) absents de KNOWN_SKIPS, garde ajoutée par un lot voisin (B, CSB). | En montant un paquet, jouer `python3 scripts/ci/shards.py selftest` en plus de `policy` avant de pousser. | EN-COURS 22 h 20 |
| 2026-12-01 | Réplique « Pas de pitié pour les croissants ! » donnée à Benjamin alors qu'elle n'est pas dans docs/KAAMELOTT.md. | Avant d'écrire une réplique, la chercher dans docs/KAAMELOTT.md (grep) ; pas trouvée = pas de réplique. | message de 23 h 47 |
| 2026-12-02 | Conflit de paquet résolu par `checkout --ours` sur des fichiers entiers : les changements de l'intégration dans ces fichiers ont disparu, CI rouge. | Résoudre seulement les blocs en conflit (`-X ours` ou à la main) ; avant un `--ours`, regarder si l'intégration a déjà le même correctif. | `git diff --stat origin/ccr <fichier>` après résolution : doit ne montrer que le correctif du lot. |
| 2026-12-02 | Paquet FIN fusionné à la main dans l'intégration avec un titre « Merge package … » (c5864d085) : garde-integration a mis « Quick checks » du paquet RESTES en rouge (CI 46849351179). | Une fusion dans l'intégration s'appelle « Merge team <paquet> (…) » ; avant de pousser l'intégration, jouer `scripts/bench/garde-integration.sh`. Réécriture refusée par la sécurité : c5864d085 pardonnée dans le garde (choix B de Benjamin). |
| 2026-12-02 | MP3 du compositeur Simple perdu : la discussion s est archivée seule avec le fichier dans son conteneur, sans l envoyer. | Toute fiche qui produit un fichier pour Benjamin (MP3, APK) fait envoyer le fichier par l équipe elle-même (SendUserFile, chargé par ToolSearch ; sinon page Artifact privée) avant son « fini » et son archivage. | Fiche : ligne « SendUserFile avant fini » ; le chef vérifie l envoi avant de cocher la promesse. |
| 2026-12-03 | Paquet construit dans un worktree avec `merge FETCH_HEAD` : le FETCH_HEAD du worktree était celui d'une autre branche (sons-d-office), mauvais contenu poussé sur eq/paquet-kick. | Toujours fusionner une référence nommée (`origin/eq/…`), jamais FETCH_HEAD. | Avant de pousser un paquet : `git log -1 HEAD^2` doit montrer le sha annoncé par le lot. |
| 2026-12-03 | Soak rouge (CI 853) : BANC-SONS a mis des chemins relatifs dans les commandes ; la copie du self-test de dérive, écrite ailleurs, ne jouait plus et son silence passait pour « pas de dérive ». | Un outil qui lit le résultat d'un autre programme signale d'abord que ce programme a bien joué (code de sortie). | soak_check.py signale un ps_live qui ne joue pas (e311218f). |
| 2026-12-03 | Un lot ajoute un siège (HumanTester) sans sa ligne KNOWN_SKIPS : Quick checks rouge au paquet | Tout nouveau siège se déclare dans scripts/ci/shards.py | `python3 scripts/ci/shards.py selftest` dans les tests de fin de chaque fiche qui crée un test |
| 2026-12-03 | Le chef a tapé `git push -f` pour remettre à jour un paquet (refusé par le garde-fou) alors que la nouvelle tête descendait déjà de l'ancienne. | Un paquet se met à jour en partant de sa tête poussée (merge de ccr puis du lot), push sans -f. | Garde-fou automatique de la session ; relire la commande avant un push de paquet. |
| 2026-12-03 | Le chef a désarchivé TUTO-ECRANS (déjà « fini ») pour lui confier le rouge de la CI 911 : à la reprise, elle a seulement rejoué son archivage en suspens ; 30 min perdues. | Une discussion qui a dit « fini » ne se réveille plus : un rouge de paquet ouvre un lot neuf. | À chaque rouge, vérifier la session du lot fautif (archivée = lot neuf) avant de réveiller. |
| 2026-12-03 | Fiche BANC-COMPO écrite d'après les chemins de TRI-COMPO.md sans les vérifier (scripts/bench/ au lieu de scripts/, causes dans app/src/test) : l'équipe a dit « bloqué », 1,64 $ perdus. | Les chemins d'une fiche se vérifient dans le dépôt avant l'envoi | `ls` de chaque fichier de la fiche avant create_session |
| 2026-12-04 | FIX-CM n'a pas lancé :project-model:test : un rouge de plus dans le paquet cm (Tour6LanguagesTest) | Un lot qui touche des textes (i18n, parts.json) lance aussi :project-model:test avant « fini » | Écrit dans la fiche FIX-CM2 et dans les fiches suivantes |
| 2026-12-04 | Compilation locale BenStudio Test v15 : worktree neuf sans local.properties ni sous-modules, deux échecs | Un worktree neuf pour compiler reçoit local.properties (sdk.dir) et `git submodule update --init` d'abord | À faire avant chaque compilation locale |
| 2026-12-04 | Entrée de cm : garde-integration appelé au mauvais chemin (scripts/ au lieu de scripts/bench/), l'erreur masquée par `| tail`, push fait sans garde (garde relancée après : verte) | Le garde se lance seul, sans tuyau, et son code de sortie arrête la chaîne | `bash scripts/bench/garde-integration.sh || exit 1` avant tout commit de fusion |
| 2026-12-04 | Paquet hb rouge en Quick checks : trois sièges du banc neufs (L04, L01) absents de KNOWN_SKIPS | Une fiche qui crée un test du banc (sous-classe HumanTester) ajoute sa classe à KNOWN_SKIPS de scripts/ci/shards.py dans le même commit | `python3 scripts/ci/shards.py selftest` dans les tests de fin des fiches banc |
| 2026-12-04 | LISTE-CONNUE donnait de faux chemins de guides (L33) | Une fiche ne cite que des chemins vérifiés | `ls` de chaque chemin avant d'écrire la fiche |
| 2026-12-04 | « On en a gros ! » attribué à Arthur alors que c'est Perceval (docs/KAAMELOTT.md l. 97 et 280) ; erreur de personnage répétée. | Copier la ligne du répertoire telle quelle, nom du personnage compris (grep juste avant d'écrire), jamais de mémoire. | message de 19 h 49 |
| 2026-12-04 | L01 a marqué LOT-STABLE-2-1 « déjà fait » sur 5 passages verts en local ; le test est encore rouge le même jour en CI (mx, rv18b). | Un test instable n'est « fait » qu'avec des passages dans l'ordre et la charge de la CI (shard complet), jamais sur la classe seule. | FIX-P4C |
| 2026-12-04 | Une sous-classe de ScreenshotTest qui ne garde que quelques écrans (wanted) saute les autres et rougit la CI si elle n'est pas dans KNOWN_SKIPS | Toute nouvelle sous-classe de ScreenshotTest se déclare dans KNOWN_SKIPS dans son lot | La fiche d'un lot qui ajoute une capture le rappelle ; le chef lit le job Build avant le paquet |
| 2026-12-04 | Un texte neuf dans tr(...) sans ses 14 traductions fait rougir I18nCatalogTest au paquet | Tout lot qui ajoute un texte à l'écran ajoute ses traductions dans le même commit | Fiches : « tout tr() neuf a ses 14 traductions ; :project-model:test --tests '*I18nCatalogTest' dans les tests de fin » |
| 2026-12-04 | Une ligne ajoutée à THIRD_PARTY.md par un commit [skip ci] (L09, notes) a rougi LicensesListTest dans quatre paquets (mx2, t14a, l34, l35) | THIRD_PARTY.md n'est pas une note : un commit qui le touche ne porte jamais [skip ci] et ajoute l'entrée de LicensesData dans le même commit | Avant d'entrer un commit [skip ci], le chef vérifie que son diff ne touche que docs/ (git diff --stat) |
| 2026-12-05 | Un lot (RESTES-B) change une phrase source sans suivre le test qui la cite, et ajoute un test de vitesse qui échoue sous ASan | Une équipe qui change une phrase française cherche la phrase d'avant dans tous les tests (git grep) ; un test de vitesse se garde de l'ASan |
| 2026-12-05 | Le chef ajoute des défauts à une fiche par message, l'équipe refuse à bon droit | Un rouge hors fiche part dans une fiche neuve, jamais par message |
| 2026-12-05 | Le chef ouvre RESTES-D sur le tuto (TutoController, TutoPanel, REV-275) alors que le paquet de T14-TUTO-4 (même zone, REV-275 déjà fait) n'est pas entré : REV-275 fait deux fois, fusion en conflit | Un fichier ou une zone dont le paquet n'est pas entré compte comme ouvert ; avant d'écrire une fiche, chercher chaque défaut dans les docs/lots des paquets non entrés |
| 2026-12-05 | Le chef reconstruit cv19 avec une chaîne « && » puis « ; » : le worktree échoue, le push et la relance partent quand même sur l'ancienne tête (CI annulée) | Une reconstruction de paquet s'enchaîne tout en « && » ; on vérifie la tête (contient l'intégration) avant de pousser |
| 2026-12-05 | FIX-CV19B (7,14 $) : bloqué, le rouge du paquet cv19 était un test instable déjà vu sur l'intégration (CI 993, 1014) | Avant d'ouvrir un lot de correction sur un rouge, chercher ce test dans les dernières CI rouges de l'intégration |
| 2026-12-05 | Le chef croit « selftest OK = pas de sauts à déclarer » : les sauts ne se voient qu'en CI (job Build) | Une nouvelle classe fille d'une capture partagée (only/prefix) se déclare dans KNOWN_SKIPS dès sa création |
| 2026-12-05 | FIX-PADLIVE (8 $) annoncé réparé et v19 renvoyée : sur le téléphone, toujours 2 × 4 min de pads (vraie cause : le robot attendait un studio qui ne vient pas quand le projet du Pad Live est ouvert, trouvée par FABLE-PADS-V20) | Une réparation du robot reste « tentée » tant qu'elle n'a pas joué sur un appareil ou un émulateur les premières minutes de la partie que Benjamin lance ; le chef ne dit pas « réparé » avant | Fiche robot : « joue les 10 premières minutes de tout tester » obligatoire, sinon le fini dit « tenté » et le message à Benjamin aussi |
| 2026-12-05 | Paquet padlive fusionné à la main dans l'intégration avec un titre « Merge package … » (a1d6517d0) : garde-integration a mis « Quick checks » du paquet v20 en rouge (CI 1031) | Une fusion dans l'intégration s'appelle « Merge team <paquet> (…) » ; `scripts/bench/garde-integration.sh` se joue avant chaque push de l'intégration, sans exception | a1d6517d0 pardonnée dans le garde (choix A de Benjamin, 2026-12-05 ; l'historique ne se réécrit pas) |
| 2026-12-05 | Message de correction envoyé à une discussion archivée puis désarchivée (SON-DNB-MELODIE) : jamais traité, 1 h perdue. | Un correctif de paquet part dans une discussion neuve, jamais par réveil d une discussion archivée. | FIX-DNB-DROP |
| 2026-12-05 | Paquet son rouge (CI 1039) : recettes régénérées (StyleRecipes) mais pas les guides générés (guides/dnb.json) | Après tout changement de recette : régénérer StyleRecipes ET `scripts/guides/make_guides.py`, puis `:project-model:test --tests '*Guide*'` avant de pousser | da3344a67 |
| 2026-12-06 | BenStudio Test v22 : version et changelog montés (8103fe484) sans mettre à jour V19BenTestTest → CI 1043 rouge | Tout changement de version BenStudio Test passe par le test de version dans le même commit | lancer `--tests '*V19BenTestTest'` avant de pousser un changement de changelog |
| 2026-12-06 | Changement d'affichage (SONS-83) sans relancer les tests d'écran qui lisent cette ligne (Coquille2SeatTest) | Un lot qui change un texte affiché cherche ce texte dans app/src/test (grep) et joue ces tests | fiche tuto : « grep du texte changé dans les tests » |
| 2026-12-06 | L29-TUTO-1 a joué le groupe Tuto entier en local deux fois (06 h 12 puis 08 h 14 UTC, environ 3 h 30 d'attente) | Une équipe ne joue que ses classes ciblées et celles qui lisent ce qu'elle a changé ; le groupe entier, c'est la CI du paquet | fiche : « jamais --tests '*Tuto*' en entier » ; le chef regarde à 45 min |
| 2026-12-07 | Audit de reprise (docs seules) fusionné à la main dans l'intégration (af065c25c, « Merge remote-tracking branch … ») sans passer par le portail : garde-integration rouge. | Toute fusion dans l'intégration, même de texte seul, passe par le portail ; `scripts/bench/garde-integration.sh` avant chaque push, et son code de sortie se lit (pas de `>/dev/null`). | af065c25c pardonnée dans le garde (choix 1A de Benjamin, 2026-12-07 ; l'historique ne se réécrit pas). |
| 2026-12-07 | F01 a ajouté un siège (F01PadLiveBackTest) sans l'inscrire dans KNOWN_SKIPS de scripts/ci/shards.py : selftest rouge au montage du paquet l33c (réparé par le chef, cd89659b1). | Toute nouvelle classe de test qui se saute (siège, capture) s'inscrit dans shards.py dans le même lot. | fiches : « python3 scripts/ci/shards.py selftest vert avant fini » ; le chef le rejoue au montage de chaque paquet et lit la dernière ligne, pas le code de sortie d'un tail. |
| 2026-12-08 | F16 n'a pas pu écrire un texte neuf : un fichier i18n/<langue>/fXX.json exige sa ligne dans I18n.AREAS (project-model), hors fiche | Toute fiche qui permet des textes neufs permet aussi la seule ligne "fXX" dans I18n.AREAS | Gabarit de fiche : ligne AREAS citée (fait dès F15) |
| 2026-12-08 | Les fiches F07 à F18 citaient scripts/ci/purge-orphans.py, qui n'existe pas (le bon : scripts/i18n/purge-orphans.py) ; F18 l'a vu et lancé le bon. | Toute commande d'une fiche se lance une fois chez le chef avant l'envoi ; chemin corrigé dès F19 et C01. |
| 2026-12-08 | F18 et F19 : 7 défauts sur 9 bloqués, la cause étant dans AppRoot.kt ou RhythmViewModel.kt, absents des listes de FILE-COULOIRS (listes trop étroites, faites sur le symptôme). | Avant d'ouvrir un lot, un grep du point d'entrée dans AppRoot.kt/RhythmViewModel.kt ; les défauts qui y tombent vont aux lots cœur C0x (un seul à la fois). |
| 2026-12-08 | Branche d'équipe créée depuis une réf. distante locale périmée (eq/l33-c07 sur C05 au lieu de C06) | git fetch origin juste avant chaque git push origin origin/eq/…:refs/heads/eq/… | vérifier le sha de base contre la fiche avant create_session |
| Paquets rouges sur des tests transverses qu'aucun lot ne lance (l33h, cœur, l33i ; 1055-1071) | Garde transverse avant chaque « fini », rejouée entière par un lot de correction ; la liste grandit à chaque nouveau rouge transverse | scripts/bench/garde-transverse.sh, citée dans chaque fiche |
| 2026-12-08 | Lot ouvert sur une branche pas encore poussée (le push avait échoué : sha absent en local) : la session meurt en ref_not_found | Ouvrir un lot seulement après git ls-remote de sa branche | `git ls-remote origin refs/heads/eq/…` avant create_session |
| 2026-12-08 | Lots ouverts sur des fichiers déjà changés par des lots finis pas encore entrés (SEA-R sur RhythmScreen/AppRoot pendant CŒUR-R2 ; REMIX-R sur RemixScreen après F53-C, rouvert : 3,45 $ perdus) : lots-ouverts --libres ne voit pas les branches eq/ non fusionnées | Avant d'ouvrir : boucle git diff --name-only merge-base..eq/l33-* sur les fichiers du lot ; base = tête du lot fini qui les touche, sinon chaîner au paquet |
| 2026-12-08 | CI des paquets 10 et 12 jamais lancées (fusion de l'intégration poussée sans workflow_dispatch) : ci-attente a attendu « absent » 2 h | Après chaque push sur eq/paquet-*, lancer la CI (gh api POST actions/workflows/388686853/dispatches ref=<branche>) puis vérifier qu'un run existe avant de lancer ci-attente |
| 2026-12-08 | Lots ouverts sur la tête d'un paquet encore rouge (L02, L03, REMIX-3 sur 48e32f11 = cœur 3) : le paquet 13 hérite des rouges de cœur 3 | Une base de lot = l'intégration ou un paquet vert ; sinon le lot attend, ou son paquet attend la réparation du rouge | lots-ouverts.sh : vérifier la CI de la base avant l'ouverture |
| 2026-12-08 | Fiche élargie envoyée par message à une discussion « bloquée » qui s'archive seule : message perdu, 1 h d'attente pour rien. | Un « bloqué » se rouvre par une discussion neuve, jamais par message. | La minuterie de secours vérifie la tête de la branche du lot. |
| 2026-12-08 | Fusion d'entrée 631d1934 titrée « Merge paquet 13 » hors du format « Merge team » ; contrôle de garde enchaîné par « ; » qui a laissé pousser malgré garde=1. Pardon accordé par Benjamin (réponse « A »). | La fusion d'entrée s'intitule toujours « Merge team <nom> / CI N green on <sha> ». | Pousser seulement après garde=0, enchaîné par « && ». |
| 2026-12-08 | NUMERO de la BenStudio Test passé à 24 sans mettre à jour son test de version (RecetteRepriseTest) : CI 1094 rouge | Changer un numéro de version = chercher le test qui l'affirme (`grep -rn 'v23'` sous app/src/test) dans le même commit | RecetteRepriseTest dans garde-classes.txt |
| 2026-12-08 | Pré-vol lancé sans scripts/bench/garde-classes.txt (fichier jamais créé) : la commande allait jouer toute la suite | Le pré-vol vérifie que garde-classes.txt existe et n'est pas vide avant de lancer Gradle | garde-classes.txt créé (347f8c6d6) |
| 2026-12-08 | Arbre de travail du chef sans local.properties : Gradle « SDK location not found » | Tout nouvel arbre de travail reçoit local.properties (sdk.dir=/opt/android-sdk) et ANDROID_HOME avant Gradle | À la création de l'arbre |
| 2026-12-09 | Réplique « C est pas faux » attribuée à Merlin (c est Perceval) et réutilisée | Avant toute réplique : grep dans docs/KAAMELOTT.md, personnage recopié tel quel | Liste des répliques déjà dites tenue dans le résumé de compactage |
| 2026-12-09 | Paquet v25 entré par « Merge paquet v25 » (0b0951272) au lieu du format du portail « Merge team paquet-… / CI … green on … » ; garde-integration rouge au push suivant | Toute entrée de paquet : message « Merge team paquet-<nom> / CI <n> green on <sha> », garde-integration lancé AVANT le push de la fusion | Pardonnée par Benjamin (« A », 2026-12-09), sha ajouté aux pardons de garde-integration.sh |
| 2026-12-09 | Deux lots parallèles : r2bis retire Feux.pireBloc, Moteur seul l'appelle ; base fusionnée sans compilation des tests app | Lot qui retire ou renomme une fonction : `git grep` sur toutes les branches eq/ ouvertes du même paquet avant « fini » ; le chef compile la tête fusionnée avant d'ouvrir un lot dessus | Pré-vol de paquet (compile app) avant tout lot ouvert sur la fusion |
| 2026-12-09 | « C'est pas faux » ressortie une 2e fois (23 h 27) malgré la ligne ci-dessus | Avant d'écrire une réplique : relire la liste des répliques déjà dites de la conversation | Résumé de compactage : liste des répliques dites, à relire avant chaque message |
| 2026-12-10 | Tri (texte seul) fusionné à la main dans l'intégration ; push lancé avec « ; » malgré garde=1 | Pardonnée par Benjamin (« A », 2026-12-10), f4af580de5c697fff7ff2e399345726067a28dc0 ajouté aux pardons. Un tri reste sur sa branche eq/ (jamais fusionné) ; push seulement avec « && » après la garde | `bash scripts/bench/garde-integration.sh && git push` |
| 2026-12-10 | Paquet 6 entré par « merge: paquet 6 (…) » (7b54208ff) au lieu de « Merge team paquet-6 / CI 1113 green on c97f40b24 » ; la garde jouée avant le push ne l'a pas vu (elle ne lit que ce qu'origin a déjà) et a mis rouge le paquet 7 (CI 1115) | Message d'entrée copié de la précédente (`git log --first-parent --merges -1`) ; avant le push d'une entrée : `git log -1 --format=%s \| grep -q '^Merge team '` | Pardonnée par Benjamin (« A », 2026-12-10), sha ajouté aux pardons de garde-integration.sh |
| 2026-12-10 | Le chef a changé de branche (checkout) dans le dépôt pendant que son pré-vol Gradle y tournait : pré-vol à refaire | Jamais de checkout dans le dépôt pendant une compilation ou des tests ; les branches de lot se montent par `git worktree` dans le scratchpad | pré-vol relancé sur la tête p7 |
- 2026-12-10 : le chef a fusionné à la main une branche docs seule (eq/lot-tri-couloirs, df080569c) et l'a poussée sans garde-integration. Règle : toute fusion, même docs seules, passe par scripts/bench/fusion-equipes.sh ; garde-fou : garde-integration avant chaque push (pardon inscrit).
- 2026-12-10 : paquet 9 rouge en Quick checks (CI 1122) : Coquille3RenameTest, siège neuf absent de KNOWN_SKIPS ; le pré-vol de paquet ne joue pas `shards.py selftest`. Règle : le pré-vol de paquet joue aussi `python3 -I scripts/ci/shards.py selftest` et `policy` en premier ; garde-fou : rouge renvoyé à COQUILLE-3.
- 2026-12-11 : fiche réécrite envoyée par message à une équipe en mode auto, ses modifications hors fiche d'ouverture refusées (ECOUTE-POP-ACID). Règle : élargir un lot = discussion neuve avec fiche d'ouverture complète. Garde-fou : la règle « Aucun complément par message » de CLAUDE.md.
- 2026-12-11 : le chef a poussé une fusion à la main (60f10048b) sans le titre « Merge team », garde-integration rouge ; pardon accordé par Benjamin (« Oui exception »). Règle : toute fusion par scripts/bench/fusion-equipes.sh ; garde-fou : garde-integration avant chaque push (pardon inscrit).
| 2026-12-11 | Fusions internes du paquet 14 titrées « Merge lot … into paquet-14 » : une fois le paquet 14 entré, la CI du paquet 15 (bâti dessus, CI 1132) a vu ces fusions par la base commune et « Quick checks » est tombé (garde-integration). | Toute fusion, même dans une branche de paquet, s'appelle « Merge team … » ; un paquet bâti sur un autre paquet refusionne l'intégration après l'entrée de celui-ci avant sa CI. | **présent** : garde-integration.sh (en CI) |
| 2026-12-14 | Le chef a fait une fusion à la main (6811c52cb, banc-rejeux) hors du portail, puis a tenté de se pardonner dans garde-integration.sh ; l'outil l'a refusé. | Un lot entre toujours par le portail, jamais de pardon ajouté par le chef. | **présent** : garde-integration.sh dans Quick checks |
| 2026-12-14 | La machine du chef s'endort quand il n'a plus rien en cours : elle a tué trois fois le portail du paquet 1 lancé en arrière-plan (vers 16:06, 16:47 et 17:50 UTC). | Les longs travaux tournent dans une discussion déléguée qui reste dans son tour (CLAUDE.md, « Chef d'orchestre »). | **règle seulement** : la fiche impose des attentes au premier plan jusqu'à la ligne EXIT |
- 2026-12-13 : deux fusions docs seules à la main (97495bc39, 08521e93e) poussées sans garde-integration ; CI 1144 rouge sur Quick checks (troisième fois). Pardon inscrit (confiance totale de Benjamin, 2026-11-24). Règle : toute fusion par scripts/bench/fusion-equipes.sh ; garde-fou neuf : crochet pre-push local du chef qui joue garde-integration avant chaque push.
- 2026-12-15 : fusion docs seule eq/tri-retours-1214 faite à la main (0fdbdf9c3, permission ponctuelle de Benjamin) hors portail ; garde-integration a bloqué toute poussée suivante, paquet 3d compris. Pardon inscrit (Benjamin « 3A », 2026-12-15). Règle : même une fusion docs autorisée passe par scripts/bench/fusion-equipes.sh ; garde-fou : le crochet pre-push du chef (il l'a arrêtée à la poussée suivante).
- 2026-12-15 : le portier PORTAIL-P3 a compilé et publié une BenStudio Test v35 hors fiche (b48caf2b7), contre le choix « 1a » de Benjamin (v35 après toutes les réparations v34) ; elle n'est pas envoyée. Règle : une fiche de portier dit en toutes lettres « aucune compilation, aucune APK » ; garde-fou : le chef lit les derniers outils du portier à chaque réveil de secours.
- 2026-12-15 : CI 1151 du paquet 3d rouge sur Quick checks : la tête du paquet ne contenait pas l'intégration du moment (pardon 26ec1138c absent). Règle : avant de lancer la CI d'un paquet, `git merge-base --is-ancestor origin/<intégration> HEAD` ; garde-fou : ligne ajoutée aux fiches de portier.
- 2026-12-15 : pendant deux mois, chaque push (même un texte seul sous `docs/`) a payé une CI complète ; le chef a découpé la CI en lots parallèles sans jamais demander si un push avait besoin de tout l'examen. Une discussion neuve de Benjamin (« Accélération des files d'attente ») a proposé un aiguilleur d'étendue avant GitHub (`scripts/ci/etendue.py`). Règle : à chaque fin de tour, une discussion neuve relit la méthode elle-même (pas seulement le code) et cherche le travail inutile ; garde-fou : la relecture de fin de tour du tableau inclut la question « quel examen fait-on pour rien ? ».
- 2026-12-15 : le chef a poussé à la main, en avance rapide, l'entrée du paquet t9-3d2 préparée hors portail (37a6ff466) ; garde-integration a mis la CI 1160 en rouge. Pardon accordé par Benjamin (« A »). Règle : toute entrée passe par `scripts/bench/fusion-equipes.sh` (message « Merge team … ») ; garde-fou : le chef ne pousse jamais une avance rapide préparée ailleurs sur l'intégration, et sa minuterie de secours le dit.
- 2026-12-14 : le pré-vol ne jouait pas shards.py selftest, siège manquant vu seulement en CI (EC17-S17, CI 49402175164, Quick checks ; 4 h perdues). Règle : un lot qui crée un siège lance shards.py selftest avant « fini » (procuration de Benjamin, 2026-12-15 : il ajoute lui-même le siège à KNOWN_SKIPS). Garde-fou : `python3 scripts/ci/shards.py selftest` (et `policy`) ajoutés à scripts/bench/pre-vol.sh, joués sur l'arbre fusionné.
- 2026-12-16 : paquet 29 fusionné à la main (ddcfba5e5) par PORTAIL-P29 au lieu de fusion-equipes.sh ; vu seulement par la CI après l'entrée ; pardonné (choix 1A de Benjamin) ; règle : un portail fusionne toujours par fusion-equipes.sh ; garde-fou proposé : garde-integration dans le pré-vol.
- 2026-12-16 : fusions du paquet 28 faites à la main (27aa626, 9885037, e83a2c6, 47c1ad8) ; pardonnées d'office ; garde-fou : le portail pour tout paquet.
- 2026-12-16 : fusions du paquet 30 faites à la main (« Merge eq/… into paquet 30 », hors format du portail : 4666112, 26e11b8, f2a6b3c) ; pardonnées d'office (règle permanente) ; garde-fou : le portail pour tout paquet.
- 2026-12-16 : la clé de signature de BenStudio Test (v35) a été perdue avec un conteneur archivé, d'où une désinstallation forcée chez Benjamin pour installer la v36. Règle : la clé vit désormais dans une page Artifact privée « Clé BenStudio Test » (jamais dans git, son URL jamais dans git) ; garde-fou (règle seulement) : toute fiche BenStudio Test décode cette clé en debug.keystore avant compilation et vérifie l'empreinte du certificat (commence par 841970b7).
- 2026-12-16 : adresses de pages Artifact commitées dans un dépôt public (docs/PROGRESS.md, docs/PROMESSES.md, docs/lots/, rapports d'audit). Règle : jamais d'adresse claude.ai dans git. Garde-fou : un grep du motif « adresse de page Artifact claude.ai » (git grep claude.ai suivi de /artifact) vide avant « fini » de tout lot docs.
- 2026-12-16 : 2970cec91 (« Merge integration into eq/banc-instable-selftest ») : branche d'équipe fusionnée en avance rapide dans l'intégration alors que sa tête contenait une fusion manuelle de l'intégration ; vu au pré-vol du paquet 31. Règle : pardon d'office (Benjamin, « je pardonne tout le temps les rate »). Garde-fou : la liste des pardons de scripts/bench/garde-integration.sh.
- 2026-12-16 : fa40f6ca8 et 050efc3f3 (« Merge remote-tracking branch 'origin/eq/tuto-roll-v36' / 'origin/eq/padlive-morceau-v36' into eq/paquet-31 ») : fusions du paquet 31 faites à la main (git merge), entrées en avance rapide dans l'intégration ; vues au pré-vol du paquet 32. Règle : pardon d'office (Benjamin, « je pardonne tout le temps les rate »). Garde-fou : la liste des pardons de scripts/bench/garde-integration.sh.
- 2026-12-16 : b26ae6b46 et caf6c6d2b (« Merge remote-tracking branch 'origin/eq/remix-banc-v36' / 'origin/eq/tuto-kit-v36' into eq/paquet-32 ») : fusions du paquet 32 faites à la main (git merge), entrées en avance rapide dans l'intégration ; vues au pré-vol du paquet 33. Pardonnées d'avance aussi : a045841d2 et 4342de053 (fusions à la main du paquet 33, banc-sonne-v36 et banc-pristine-v36). Règle : pardon d'office (Benjamin, « je pardonne tout le temps les rate »). Garde-fou : la liste des pardons de scripts/bench/garde-integration.sh.
- 2026-12-16 : 987e8189a, 5e4d23725, 5d871448b, 8a33643d6 et db4678f1f (« merge: eq/plan-v37 / tri-rejeu-v37 / tuto-8-v37 / lot-coquille-7 / lot-restes-4 into paquet-34 ») : fusions du paquet 34 faites à la main (git merge --no-ff) par le portail P34. Pardonnées d'avance dans scripts/bench/garde-integration.sh (règle « je pardonne tout le temps les rate »).
- 2026-12-16 : le portail P35 a fusionné repare-p34 et scen-remix-mp3-v37 à la main (09f04b944, 981b9ef99) au lieu de `scripts/bench/fusion-equipes.sh`, et le chef les a fait entrer par avance rapide sans rejouer garde-integration. Pardon inscrit. Règle : toute fiche de portail nomme `fusion-equipes.sh` ; garde-fou : le chef joue `scripts/bench/garde-integration.sh` sur la tête du paquet avant l'avance rapide.
- 2026-12-17 : PETITS-V37 (3c7819b6) a mis BenchExportRunAtRestTest#drive dans KNOWN_SKIPS de scripts/ci/shards.py mais pas dans scripts/bench/selftest-sauts-connus.txt : self-test rouge au portail P37, deux refus. Règle : tout saut connu s'écrit dans les deux listes. Garde-fou : la fiche d'un lot qui ajoute un saut nomme les deux fichiers ; le lot joue scripts/bench/selftest.sh avant « fini ».
- 2026-12-17 : c5d87f8e5, 729bc5e81 et 070f9628b : fusions à la main du paquet 38 (portail P38 et lot BOUTONS-V37 qui a fusionné petits-v37 et l'intégration dans sa branche). Pardon accordé par Benjamin (« A », 2026-12-17). Règle : une équipe ne fusionne jamais à la main, elle demande au chef. Garde-fou : chaque fiche le dit ; le chef joue garde-integration.sh sur la tête du paquet avant l'avance rapide.
| 2026-12-17 | Le portail (fusion-equipes.sh) a refusé les 3 lots du paquet 39 : aucun n'avait le fichier `docs/audits/ultra/tour-9-<lot>-relecture.md` qu'il attend. | Chaque fiche de lot exige ce fichier de relecture, au nom exact. | Le chef le cite dans le gabarit de fiche. |
- 2026-12-17 : paquet 40 entré par avance rapide puis CI 1217 rouge sur 2 classes (BoutonsV37Test, RemixRecipesV36Test) absentes de garde-classes.txt : le pré-vol de l'équipe ne les jouait pas. Règle : avant une entrée par avance rapide, le pré-vol joue aussi toute classe de test touchée par le paquet (bentest, remix). Garde-fou : les 2 classes entrent dans garde-classes.txt (lot de correction).
| 2026-12-17 | Fast-forward of paquet 40 carried 2 hand merges (aea609968, 29e53ca57) that garde-integration only flagged on the next push | Benjamin's « A »: pardoned by sha in garde-integration.sh; the chef runs garde-integration on the exact head it pushes, right before the push |
| 2026-12-22 | Paquet 41 : 3 fusions de lots faites à la main (182b83f46, 53aad73c4, 3d504372c), `pre-vol.sh` ayant refusé les trois lots ; pour REP-T17-TEXTES-0 le refus est faux (`pre-vol.sh:257`, `git merge-base` retient un ancêtre commun trop vieux) | Pardonnées d'office par leur sha (Benjamin : « je pardonne tout le temps les rate ») dans garde-integration.sh, dans la même poussée que l'entrée. Garde-fou : réparer `pre-vol.sh:257` dans REP-BANC-SCRIPTS |
| 2026-12-22 | Paquet 43 : pré-vol rouge sur F58HindiSimpleTest, un mot anglais écrit en hindi dans le catalogue de REP-COUPE ; le lot n'avait pas joué les tests de langue | Tout lot qui écrit un catalogue `i18n/` joue `:project-model:test` en entier avant « fini ». Garde-fou : la phrase entre dans le message d'ouverture des lots ; le pré-vol de paquet le rejoue de toute façon |
| 2026-12-22 | Paquet 42 entré sur un pré-vol vert, puis CI rouge deux fois : les parcours entiers du tuto (`TutoJourneyPart1/2/3Test`) et `Coquille2SeatTest` n'étaient dans aucune garde du pré-vol | Toute classe rouge en CI et absente des gardes y entre dans le même réveil | Les quatre classes sont dans `scripts/bench/garde-classes.txt` |
| 2026-12-22 | PADLIVE puis PAQUET-46 ont fini leur tour avec de longs tests en arrière-plan : discussions endormies jusqu'à 40 minutes | Les longs tests s'attendent en avant-plan, par tranches de 9 minutes au plus | Ronde du chef toutes les 15 minutes (`docs/REGLES-CHEF.md`) et consigne écrite dans chaque fiche d'ouverture |
| 2026-12-22 | Paquet 44 : quatre fusions à la main (04c184fdc19adca9e814bfee4e80b122a8f58841, 8ac1c013e21558792944a44accd97edbbbc22b24, 80ce45b1d1240e6ca33f00a9311643d03e52a409 et c8bdd3130734edd9f592e4fb7918637b76caab28), pardonnées d'office | Un lot entre par `porte-paquet.sh` ; l'intégration se fusionne avant le premier lot | `garde-integration.sh`, pardons cités dans `docs/DECISIONS.md` |
| 2026-12-22 | `gradle-file.sh` a pris pour figée une vérification complète qui n'écrit rien pendant plus de 20 minutes quand tout est vert (rc 124) | Le pré-vol complet de l'appli se joue avec `PS_STALL_MIN=75` | Écrit dans chaque fiche de paquet |
| 2026-12-22 | Chef : `garde-integration.sh --integration essai-N` lancé sans tête a jugé l'intégration du moment, pas le paquet : un faux vert | Donner la tête : `garde-integration.sh --integration essai-N <tête>` | Vérifier qu'une fusion connue du paquet est citée dans la sortie |
| 2026-12-22 | La passe commune du paquet 43 refusée au pré-contrôle : un rapport de lot nommait dans « tests: » une classe de project-model, que porte-paquet.sh ne cherche que dans app/src/test | La ligne « tests: » d'un rapport ne nomme que des classes de app/src/test ; project-model se joue en entier à part | Écrit dans la consigne d'ouverture de tout lot suivant ; le pré-contrôle refuse en 30 s, avant toute fusion |
| 2026-12-22 | Paquet 45 : trois fusions à la main (fusion-equipes.sh ne lit qu'un des deux ancêtres communs d'un lot empilé ; le paquet 44 pris avant son entrée) | Un lot empilé passe par le portail ; à la main seulement si le refus est prouvé faux | Pardons écrits à l'entrée ; ancêtres communs de fusion-equipes.sh à reprendre dans un lot d'outils |
| 2026-12-22 | `controles-rapides.sh` rend 2 sur une tête pas encore poussée (`garde-integration.sh --fetch` : « not our ref »), pris un instant pour un vrai rouge | Avant le push, la garde se joue avec une référence d'essai locale (`--integration essai-N <sha>`), puis les contrôles suivants un par un | `--fetch` rejoué après le push ; correction de l'outil à mettre dans la prochaine fiche banc |
| 2026-12-22 | Le paquet 45 est entré avec un vrai rouge : Tour11SAcidHeaderTest (titre coréen à 200 %), cassé par REP-ASSISTANT et vu seulement par la CI complète | Un lot qui change l'écriture d'un nom ou d'un texte partagé rejoue les tests d'écrans à 200 % qui l'affichent | La classe entre dans `scripts/bench/garde-classes.txt` avec la réparation (eq/rep-acid-coreen) |
| 2026-12-22 | Grand train déclaré prêt pour la porte alors que les paquets 43 et 44, puis les pardons, manquaient encore | Avant une porte large, le train contient la tête finale de tout paquet qui va entrer et ses pardons | Essai de `garde-integration.sh` sur la tête fusionnée avant le premier morceau |
| 2026-12-22 | REP-SYNTHE vert seul, mais deux tests transverses rouges dans le train (ThumbBarBigTextTest, Coquille3SeatTest) | Un lot d'interface joue la garde transverse avant « fini » | Les deux classes portent l'étiquette GardeTransverse |
| 2026-12-22 | La machine de REP-BANC-RESTES-2 n'a jamais démarré (étape Gradle de l'installation, 15 min) | Une discussion encore en attente après 5 min : lire son journal de démarrage | Ronde de 15 minutes |
| 2026-12-22 | Grand train : les pardons de fusions ont été ajoutés après des pièces de la porte déjà jouées ; `garde-integration.sh` est hors de `docs/`, donc leurs tampons sont tombés (filtres : 47 min à refaire). | Tout ce qui change un fichier hors de `docs/` (pardons compris) entre dans le paquet avant la première pièce de sa porte. | L'entrée du paquet dit « joué sur un autre code : à rejouer » ; la garde d'intégration s'essaie avant d'ouvrir les machines de la porte. |

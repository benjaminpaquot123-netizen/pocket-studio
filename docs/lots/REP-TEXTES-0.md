# REP-TEXTES-0 : préparer le terrain commun des lots REP

Rôle : CORRECTEUR, lot minuscule, seul, avant la vague 1 (« vague 0 »). Branche `eq/rep-textes-0`, partie de l'intégration `ccr-80af1a1b-mn0wec` du moment. Durée prévue 25 min, prix prévu 4 $. Règles : `CLAUDE.md`, puis `docs/audits/ultra/EN-COURS.md`.

## Travail
1. Dans `I18n.AREAS`, juste avant `"plurals"` ou à défaut en fin de liste, ajouter `"rep_planche"`, `"rep_coupe"`, `"rep_mix"`, `"rep_partage"`, `"rep_padlive"`, `"rep_rvm"`, `"rep_guide"`, `"rep_synthe"`, `"rep_morceau"`, `"rep_assistant"`, `"rep_aide"`, `"rep_mots"`, `"tuto_rep1"`, `"tuto_rep2"`, `"tuto_rep3"`, `"tuto_rep4"`, `"rep_approot"`, `"rep_barres"`, `"rep_accueil"`, `"tuto_rep5"`. Créer aussi, pour ces 20 zones et les 14 dossiers de langue, un fichier `{}` (280 fichiers) : `LangTest#everyLanguageHasItsCatalogAndANativeName` exige un fichier par zone et par langue ; le test ne change pas. But : chaque lot écrit ses textes dans son propre fichier, sans jamais toucher `I18n.kt`.
2. Passer le fil de « Voir » après « → Pad » (T12-51), sans rien montrer : dans `StemBoardScreen.kt`, ajouter à `StemBoard(...)` un paramètre facultatif `onLive: (() -> Unit)? = null`, après `onSee`, non utilisé ; dans `RemixScreen.kt` (vers la ligne 381), le passer à l'appel : `onLive = actions.openLive` (`RemixActions.openLive` existe et est déjà branché dans `AppRoot.kt`). But : REP-PLANCHE s'en sert sans toucher `RemixScreen.kt`, qui est à REP-COUPE dans la même vague.
3. Phrase d'acceptation : l'appli affiche et fait exactement la même chose qu'avant, dans les 14 langues.

## Fichiers permis
`project-model/src/main/kotlin/com/pocketstudio/model/i18n/I18n.kt` ; `app/src/main/java/com/pocketstudio/app/remix/{StemBoardScreen,RemixScreen}.kt`
Neufs : `project-model/src/main/resources/i18n/*/{rep_*,tuto_rep*}.json` (les 280 fichiers `{}`, ajoutés par chemin) ; `docs/audits/ultra/rep-textes-0-rapport.md` et `docs/audits/ultra/rep-textes-0-relecture.md`.
## Interdits
Tout autre fichier. Pas de PR, rien sur l'intégration ni `main`, `git add` par chemin, aucun test sauté.

## Tests de fin
`scripts/bench/gradle-file.sh :project-model:test` en entier ; `scripts/bench/gradle-file.sh :app:testDebugUnitTest --tests '*StemBoardScreenTest'` ; `scripts/bench/garde-transverse.sh` ; relecture neuve du diff (`rep-textes-0-rapport.md` : « tests: <filtres> », « fichiers: <les 3> », « chemin: <écran> | test: Classe#méthode » ; `rep-textes-0-relecture.md` : « relu : <sha> », dernière ligne « Verdict : 0 bloquant, 0 grave ») ; `PS_JUGE_BOOST=1 ANDROID_HOME=/opt/android-sdk scripts/bench/pre-vol.sh rep textes-0` dit PRÊT, lancé depuis une copie à jour de l'intégration. Entre avec le premier paquet.

**Demander au chef.** Un fichier hors de ta liste, un doute sur la phrase d'acceptation, un conflit avec un autre lot, un test qui casse hors de ta zone : tu laisses ce point, tu finis le reste, et tu le dis dans ton seul message. Aucun complément n'arrive par message : le chef réécrit la fiche. Jamais de question à Benjamin, jamais de décision hors de ta fiche.
**Travailler en silence.** Aucun récit, aucun résumé, aucun texte pour Benjamin dans ta discussion. Un seul message au chef (`send_message`), à la fin, une ligne : « fini <sha> », suivi des points laissés et des clés orphelines, ou « bloqué : … » si rien n'avance. Pas de « prêt ». Sorties de commandes filtrées (`tail`, `grep`).
**Regrouper ses lectures.** Chaque appel repaie toute ta mémoire. Liste d'abord ce qu'il te faut voir, puis demande tout en un seul appel (plusieurs tranches de fichiers, plusieurs recherches) ; un appel pour une seule lecture seulement quand rien d'autre n'est à lire. Toujours par tranches de lignes ou par recherche : jamais en entier un fichier de plus de 2 000 lignes.

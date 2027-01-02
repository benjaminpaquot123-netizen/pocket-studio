# REP-T17-TEXTES-0 : déclarer les fichiers de textes des lots du tour 17

Rôle : CORRECTEUR, lot minuscule, après REP-TEXTES-0. Vague 1. Branche `eq/rep-t17-textes-0`, partie de l'intégration `ccr-80af1a1b-mn0wec` du moment. Durée prévue 20 min, prix prévu 3 $. Règles : `CLAUDE.md`, puis `docs/audits/ultra/EN-COURS.md`.

## Travail
1. Dans `I18n.AREAS`, à la suite des zones `rep_…` posées par REP-TEXTES-0, ajouter `"rep_t17_prises"`, `"rep_t17_petits"`, `"rep_t17_remix"`, `"rep_t17_live"`, `"rep_t17_padlive"`, `"rep_t17_partage"`, `"rep_t17_sons"`, `"rep_t17_mix"`, `"rep_t17_retour"`, `"rep_t17_mots"`, `"rep_t17_annuler"`, `"rep_t17_feuilles"`. Créer aussi, pour ces 12 zones et les 14 dossiers de langue, un fichier `{}` (168 fichiers) : `LangTest#everyLanguageHasItsCatalogAndANativeName` exige un fichier par zone et par langue ; le test ne change pas. But : chaque lot du tour 17 écrit ses textes dans son propre fichier, sans jamais toucher `I18n.kt`.
2. Phrase d'acceptation : l'appli affiche et fait exactement la même chose qu'avant, dans les 14 langues.
Aucun lot `REP-T17-…` ne s'ouvre avant l'entrée de celui-ci, sauf REP-T17-REPRISE, qui n'a aucun texte neuf.

## Fichiers permis
`project-model/src/main/kotlin/com/pocketstudio/model/i18n/I18n.kt`
Neufs : `project-model/src/main/resources/i18n/*/rep_t17_*.json` (les 168 fichiers `{}`, ajoutés par chemin) ; `docs/audits/ultra/rep-t17-textes-0-rapport.md` et `docs/audits/ultra/rep-t17-textes-0-relecture.md`.
## Interdits
Tout autre fichier. Pas de PR, rien sur l'intégration ni `main`, `git add` par chemin, aucun test sauté.

## Tests de fin
`scripts/bench/gradle-file.sh :project-model:test` en entier ; `scripts/bench/garde-transverse.sh` ; relecture neuve du diff (`rep-t17-textes-0-rapport.md` : « tests: <filtres> », « fichiers: <celui de la fiche> », « chemin: <écran> | test: Classe#méthode » ; `rep-t17-textes-0-relecture.md` : « relu : <sha> », dernière ligne « Verdict : 0 bloquant, 0 grave ») ; `ANDROID_HOME=/opt/android-sdk scripts/bench/pre-vol.sh rep t17-textes-0` dit PRÊT, lancé depuis une copie à jour de l'intégration.

**Demander au chef.** Un fichier hors de ta liste, un doute sur la phrase d'acceptation, un conflit avec un autre lot, un test qui casse hors de ta zone : tu laisses ce point, tu finis le reste, et tu le dis dans ton seul message. Aucun complément n'arrive par message : le chef réécrit la fiche. Jamais de question à Benjamin, jamais de décision hors de ta fiche.
**Travailler en silence.** Aucun récit, aucun résumé, aucun texte pour Benjamin dans ta discussion. Un seul message au chef (`send_message`), à la fin, une ligne : « fini <sha> », suivi des points laissés et des clés orphelines, ou « bloqué : … » si rien n'avance. Pas de « prêt ». Sorties de commandes filtrées (`tail`, `grep`).
**Regrouper ses lectures.** Chaque appel repaie toute ta mémoire. Liste d'abord ce qu'il te faut voir, puis demande tout en un seul appel (plusieurs tranches de fichiers, plusieurs recherches) ; un appel pour une seule lecture seulement quand rien d'autre n'est à lire. Toujours par tranches de lignes ou par recherche : jamais en entier un fichier de plus de 2 000 lignes.

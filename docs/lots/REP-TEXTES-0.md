# REP-TEXTES-0 : déclarer les fichiers de textes des lots REP

Rôle : CORRECTEUR, lot minuscule, seul, avant la vague 1. Branche `eq/rep-textes-0`, partie de l'intégration `ccr-80af1a1b-mn0wec` du moment. Durée prévue 15 min, prix prévu 2 $. Règles : `CLAUDE.md`, puis `docs/audits/ultra/EN-COURS.md`.

## Travail
1. Dans `I18n.AREAS`, juste avant `"plurals"` ou à défaut en fin de liste, ajouter `"rep_planche"`, `"rep_coupe"`, `"rep_mix"`, `"rep_partage"`, `"rep_padlive"`, `"rep_rvm"`, `"rep_guide"`, `"rep_synthe"`, `"rep_morceau"`, `"rep_assistant"`, `"rep_aide"`, `"rep_mots"`, `"tuto_rep1"`, `"tuto_rep2"`, `"tuto_rep3"`, `"tuto_rep4"`, `"rep_approot"`, `"rep_barres"`, `"rep_accueil"`, `"tuto_rep5"`. Un fichier absent vaut une table vide (précédent : cdaf9a8ff). But : chaque lot écrit ses textes dans son propre fichier, sans jamais toucher `I18n.kt`.
2. Phrase d'acceptation : l'appli affiche les mêmes textes qu'avant, dans les 14 langues.

## Fichiers permis
`project-model/src/main/kotlin/com/pocketstudio/model/i18n/I18n.kt`
## Interdits
Tout autre fichier. Pas de PR, rien sur l'intégration ni `main`, `git add` par chemin, aucun test sauté.

## Tests de fin
`scripts/bench/gradle-file.sh :project-model:test` en entier ; relecture d'un coup d'œil du diff ; « fini <sha> ». Entre avec le premier paquet, ou seul sur une CI déjà verte.

**Demander au chef.** Un fichier hors de ta liste, un doute sur la phrase d'acceptation, un conflit avec un autre lot, un test qui casse hors de ta zone : une ligne au chef (`send_message`), puis tu continues le reste de ta fiche en attendant sa réponse. Jamais de question à Benjamin, jamais de décision hors de ta fiche.
**Travailler en silence.** Aucun récit, aucun résumé, aucun texte pour Benjamin dans ta discussion. Tu n'écris qu'au chef, une ligne, à trois moments : « prêt », « demande / bloqué », « fini ». Sorties de commandes filtrées (`tail`, `grep`). (Aujourd'hui, `CLAUDE.md` : pas de « prêt ».)
**Regrouper ses lectures.** Chaque appel repaie toute ta mémoire. Liste d'abord ce qu'il te faut voir, puis demande tout en un seul appel (plusieurs tranches de fichiers, plusieurs recherches) ; un appel pour une seule lecture seulement quand rien d'autre n'est à lire. Toujours par tranches de lignes ou par recherche : jamais en entier un fichier de plus de 2 000 lignes.

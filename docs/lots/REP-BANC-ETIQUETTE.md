# REP-BANC-ETIQUETTE : la garde transverse par étiquette (réglage 4)

Rôle : CORRECTEUR (banc). Branche `eq/rep-banc-etiquette`. Base : intégration du moment.
Règles : `CLAUDE.md`, `docs/audits/ultra/EN-COURS.md` ; dans `docs/REGLES-CHEF.md`, la seule ligne « Réglage 4 » ; raison et mesures : `docs/audits/ultra/METHODE-RAPIDE.md` (R4, miette 1.3 : 17 rouges de paquet sur 33 venaient d'un test transverse que le lot n'avait pas joué).

## Défaut
`scripts/bench/garde-transverse.sh` tient à la main une liste de 14 classes, et `scripts/bench/garde-classes.txt` 40 lignes : un test transverse neuf n'y entre qu'après avoir rougi un paquet.

## Phrases d'acceptation
1. Un test qui porte l'étiquette est joué par `garde-transverse.sh`, sans liste à tenir ; `--list` le nomme.
2. Étiqueter un test = une ligne dans son fichier ; la garde le trouve sans rien changer d'autre.
3. Une classe étiquetée sort de la liste écrite (celle du script ou `garde-classes.txt`) dans le même commit : aucune classe n'est jouée deux fois par le pré-vol, aucune n'est perdue (un test compare avant et après : les mêmes classes sont jouées).
4. Une classe dont le fichier est tenu par un lot ouvert (`scripts/bench/lots-ouverts.sh rep --libres <fichier>`) garde sa ligne dans la liste ; ton « fini » les nomme, pour que le chef les étiquette à la fin de leur lot.
5. `:project-model:test` (`KoreanRegisterTest`, `I18nCatalogTest`) reste joué.
6. Quand `garde-classes.txt` se vide, le pré-vol de paquet ne joue pas toute l'appli à la place : le prouver sur `entree-paquet.sh` sans le changer ; s'il faut le changer, « bloqué ».

## Fichiers permis
`scripts/bench/garde-transverse.sh`, `scripts/bench/garde-classes.txt`, un fichier neuf pour l'étiquette sous `app/src/test/java/com/pocketstudio/app/`, un test neuf `scripts/bench/test_garde_transverse.sh`, et la seule ligne d'étiquette dans les classes de test dont le fichier est libre. Interdits : `entree-paquet.sh`, `porte-paquet.sh` (REP-BANC-PORTE-LARGE), `app/build.gradle.kts`, `ci.yml` (REP-BANC-RELANCE), le corps de tout test. Hors liste = « bloqué ».

## Outil existant
Aucun outil neuf, aucun changement Gradle : une annotation Kotlin ordinaire (ou `org.junit.experimental.categories.Category` de JUnit 4, déjà au dépôt), que le script cherche dans les sources.

## Preuves
Commit « rouge: … » puis « vert: … ». `scripts/bench/garde-transverse.sh` joué en entier, vert, avec sa durée avant et après dans le « fini » ; `scripts/ci/controles-rapides.sh` vert. Relecture neuve en dernier, qui cherche une classe perdue en route. Ton « fini » propose le texte de la règle d'usage (« un rouge de CI sur un test sans étiquette la lui met dans le même réveil »).

Demander au chef, travailler en silence, regrouper ses lectures : comme dans `docs/audits/ultra/GABARIT-FICHES-V3.md`.

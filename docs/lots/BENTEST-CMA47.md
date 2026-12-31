# Lot BENTEST-CMA47 · la consigne de CMA-47 et le signe « la suite »

Branche `eq/bentest-cma47`, base 7d06064b64d6bddf672262f3fb15aa5024fafd8e (tête d'`eq/bentest-simu`, qui contient `eq/bentest-neuf` 35ee03cf86).

## La fiche, mot pour mot

> Tu es une équipe de réparation (correcteur), avec cette fiche. Dépôt PUBLIC.
> Branche : eq/bentest-cma47, base 7d06064b64d6bddf672262f3fb15aa5024fafd8e (tête d'eq/bentest-simu, qui contient eq/bentest-neuf 35ee03cf86).
> Pourquoi toi : la consigne du contrôle CMA-47 de BenStudio Test (« Le geste du filtre ») a été rouge deux fois à la simulation (phase C, réécrite, puis phase D). Benjamin doit réussir du premier coup.
> À lire, par tranches : CLAUDE.md ; docs/audits/ultra/bentest-simu-rapport.md (phase D l. 1-60, R1 l. 66-72) ; docs/audits/ultra/bentest-neuf-rapport.md (recherche « CMA-47 ») ; les lignes CMA-47 de app/src/benTest/java/com/pocketstudio/bentest/ (RecetteReprise.kt, RecetteRobot.kt) et de SimuConsignesTest.kt.
> Défauts :
> 1. (grave) CMA-47, tuto déjà avancé (chapitres 1 à 8 faits) : morceau de 128 mesures, graphe ouvert sur « mes. 1 à 64 », sans nom de partie. Rien ne dit que le Drop est aux mesures 33 à 64 ; une courbe sur tout le graphe est refusée sans explication, d'où un faux ❌. Test rouge déjà là : SimuConsignesTest.cma47_fromHomeAcrossTheGraph (constate-le rouge d'abord).
>    Acceptation : « Quand je suis la consigne avec un tuto déjà avancé, je sais sur quelles mesures dessiner, sans chercher. » Et le cas du morceau vide reste vert, avec la même consigne, sans que Benjamin ait à savoir dans quel cas il est.
>    Cherche la cause de fond avant d'écrire : une consigne qui marche quel que soit l'état de départ (par exemple partir toujours du même état) vaut mieux qu'un cas de plus. Le robot de CMA-47 doit suivre la même consigne que l'homme.
> 2. (gêne) Écran d'une question, barre ✅ ❌ « Passer » fixe : le texte finit souvent sous le pli sans signe qu'il faut défiler (392×852 à 200 % : 110 consignes sur 126). Acceptation : « Quand il reste du texte plus bas, je le vois tout de suite, et le signe disparaît quand je suis en bas. » Test rouge à écrire ; ✅ ❌ « Passer » restent entiers à 360×640 et 392×852, 100 et 200 %.
> Permis : app/src/benTest/**, app/src/test/java/com/pocketstudio/bentest/**, docs/audits/ultra/bentest-cma47-{rapport,relecture}.md, docs/decisions/bentest-cma47.md, docs/lots/BENTEST-CMA47.md, et la ligne CMA-47 de docs/audits/ultra/CONTROLES-V37.tsv si elle porte le même texte.
> Interdit : tout app/src/main, project-model, engine, i18n (d'autres équipes y travaillent, dont le tuto). Si la vraie réparation est dans l'appli, corrige ce que la consigne peut corriger et écris dans le rapport le fichier, la ligne et la phrase d'acceptation. Aucun test affaibli, sauté ni retiré.
> Méthode : commit « rouge: sujet » puis « vert: même sujet », mot pour mot ; commit et push à chaque morceau vert. Fins : toute la famille com.pocketstudio.bentest (689 tests environ), scripts/bench/garde-transverse.sh, scripts/bench/selftest.sh, relecture neuve par un sous-agent en dernier commit (ligne « relu : <sha complet> », 0 bloquant, 0 grave), puis `ANDROID_HOME=/opt/android-sdk scripts/bench/pre-vol.sh bentest cma47` qui finit PRÊT (un « déjà dans l'intégration » faux est un défaut connu de l'outil : le dire dans le rapport).
> Rapport en français simple : ce qui est tenté, ce qui n'est pas vert, ce qui n'a pas été joué. Ne dis jamais « corrigé » : « tenté ».
> Interdits permanents : rien sur main ni sur l'intégration, pas de PR, pas d'APK, pas de force-push ni d'amend, `git add` par chemin seulement, aucun audio, chanson ni secret, aucun lien symbolique, aucun nom de modèle dans les commits ni les fichiers.
> Muette : fins de tour « ok ». Un seul message au chef : « fini <sha complet> » ou « bloqué : … ». N'attends aucune CI, ne t'archive pas.

Rapport : `docs/audits/ultra/bentest-cma47-rapport.md`. Décisions : `docs/decisions/bentest-cma47.md`.

# Lot BENTEST-SIMU2 · BenStudio Test simulé une seconde fois

Branche `eq/bentest-simu2`, base b31bed85e7a23e69080682028918eb2f23b5c109 (code testé).

## La fiche, mot pour mot

> Fiche BENTEST-SIMU2. Rôle : vérificateur. Tu simules BenStudio Test comme Benjamin s'en servira, pour dire si ça marche du premier coup. Tu ne répares rien.
> Branche : eq/bentest-simu2, partie de b31bed85e7a23e69080682028918eb2f23b5c109 (tête finie d'eq/bentest-cma47, qui contient BENTEST-SIMU et BENTEST-NEUF). Code à tester : ce sha, à écrire « code testé » dans le rapport.
> Lis : CLAUDE.md ; docs/lots/BENTEST-SIMU.md ; docs/audits/ultra/bentest-simu-rapport.md (phase D, l.7-28) ; docs/audits/ultra/bentest-cma47-rapport.md et bentest-cma47-relecture.md. Tu ne lis pas docs/REGLES-CHEF.md.
>
> À jouer, dans cet ordre :
> 1. CMA-47 : la même consigne suivie mot à mot depuis un morceau vide et depuis un tuto déjà avancé (chapitres 1 à 8 faits). Puis le signe « ↓ La suite » aux quatre tailles.
> 2. Les classes Simu* en entier.
> 3. La famille com.pocketstudio.bentest.* en entier (≈693 tests, ≈1 h 06). Au tour précédent, Gradle a planté en écrivant ses résultats (NoSuchFileException in-progress-results-generic.bin) et la famille n'a pas été rejouée après le dernier commit de code : il faut cette fois un résumé XML complet et lisible. Une seule compilation Gradle à la fois sur la machine ; coupe en parties si c'est plus rapide, mais chaque classe doit tourner et tu donnes le compte.
> 4. Ce que le lot précédent dit ne pas avoir joué, si le simulateur le permet (sinon « pas joué », avec la raison) : la carte du kit de sons (« Télécharger » / « Plus tard ») après « Recommencer le tuto » gêne-t-elle « Créer la partie « Drop » » ; « Chapitres » reste-t-il visible en très grande police ; consigne faisable avec un cours fini, un cours quitté, un autre cours en route ; l'ancien morceau du cours reste-t-il dans « Mes projets » après « Recommencer ».
> 5. Le parcours entier : paquets de 50, vert quand c'est fait, « Générer rapport » ne prend que les verts.
> Phrases d'acceptation : « Quand je suis la consigne avec un tuto déjà avancé, je sais sur quelles mesures dessiner, sans chercher. » ; « Quand il reste du texte plus bas, je le vois tout de suite, et le signe disparaît quand je suis en bas. »
>
> Fichiers permis : app/src/test/java/com/pocketstudio/bentest/Simu*.kt (ajouts seulement : n'affaiblis, ne saute et ne retire aucun test), docs/audits/ultra/bentest-simu2-rapport.md, docs/audits/ultra/bentest-simu2-relecture.md, docs/lots/BENTEST-SIMU2.md. Tout le reste est interdit, surtout app/src/main, app/src/benTest, project-model, engine, i18n.
> Un défaut trouvé : son test rouge, une ligne dans le rapport (fichier:ligne, ce que Benjamin verrait, gravité, phrase d'acceptation), et tu continues la liste. Un rouge se rejoue seul avant d'être accusé ; « instable » ne se dit que mesuré.
> Rapport écrit au fur et à mesure, commit et push à chaque morceau. Il finit par : verdict (verte ou rouge), comptes joués, sautés et rouges, « ce qui n'est pas vert », « ce qui n'a pas été joué ». Jamais « corrigé » : « constaté en simulation », le vrai téléphone n'a pas été joué.
> Ensuite une relecture neuve par un sous-agent (de tes tests ajoutés et du rapport, contre les résultats bruts), écrite dans bentest-simu2-relecture.md en dernier commit (« relu : <sha complet> », « Verdict : N bloquant, N grave »).
>
> Interdits : rien sur main ni sur l'intégration, pas de PR, pas d'APK, pas de force-push, git add par chemin seulement, aucun lien symbolique ; dépôt public : ni audio, ni chanson ou projet de Benjamin, ni secret ; aucun nom de modèle dans un commit ou un fichier.
> Un seul message au chef : « fini <sha complet> : verte » ou « fini <sha complet> : rouge : <ids> », ou « bloqué : … ». Fins de tour : « ok ». Pendant les longs tests, reste dans ton tour avec des attentes au premier plan de 9 min au plus.

(Les identifiants de session ne sont pas recopiés : dépôt public.)

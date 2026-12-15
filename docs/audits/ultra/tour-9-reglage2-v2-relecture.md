# Tour 9, lot RÉGLAGE 2 (v2) : relecture neuve

Relu : 23bc85a9d

Relecteur neuf (sous-agent, à l'aveugle) sur `git diff debdd395 23bc85a9d`. Il a joué pytest scripts/ci (25 verts) et shards.py policy (OK).

Contrôlé : phrase 1 tenue (maxRetries 1, failOnPassedAfterRetry false, mergeReruns ; un test vert à sa relance n'a que `<flakyFailure>`, donc il n'est pas rouge pour read_suites ; deux fois rouge, il reste rouge ; le contrôle « une seule fois par classe » tient ; artefact tests-relances ; la CI ne pousse rien). Phrase 2 tenue (ajout pur passe ; citation de 30 signes passe, 29 refusée ; ligne « -- » couverte). Aucune limite de job allongée, rien dans app/src ni engine/.

Mineurs (notés, non corrigés) : maxFailures 10 coupe la relance au-delà de 10 rouges dans un lot ; :project-model:test n'est pas relancé ; 30 signes de n'importe quelle ligne ajoutée de DECISIONS suffisent ; repli head^1..head si event.before est absent ; une ligne retirée et réajoutée à l'identique ailleurs passe ; version 1.6.6 confirmée seulement par la résolution Gradle faite pendant le lot.

Verdict : 0 bloquant, 0 grave

# Tour 9, lot RÉGLAGE 2 (v2) : relecture neuve

Relu : dc1bce276

Relecteur neuf (sous-agent, à l'aveugle) sur `git diff debdd395 23bc85a9d`. Il a joué pytest scripts/ci (25 verts) et shards.py policy (OK).

Contrôlé : phrase 1 tenue (maxRetries 1, failOnPassedAfterRetry false, mergeReruns ; un test vert à sa relance n'a que `<flakyFailure>`, donc il n'est pas rouge pour read_suites ; deux fois rouge, il reste rouge ; le contrôle « une seule fois par classe » tient ; artefact tests-relances ; la CI ne pousse rien). Phrase 2 tenue (ajout pur passe ; citation de 30 signes passe, 29 refusée ; ligne « -- » couverte). Aucune limite de job allongée, rien dans app/src ni engine/.

Mineurs (notés, non corrigés) : maxFailures 10 coupe la relance au-delà de 10 rouges dans un lot ; :project-model:test n'est pas relancé ; 30 signes de n'importe quelle ligne ajoutée de DECISIONS suffisent ; repli head^1..head si event.before est absent ; une ligne retirée et réajoutée à l'identique ailleurs passe ; version 1.6.6 confirmée seulement par la résolution Gradle faite pendant le lot.

Rouge de paquet CI 1162 (2026-12-15), `git diff bed397852 dc1bce276` : trois relectures neuves (sous-agents). Première : 2 graves (classe déclarée dans un fichier d'un autre nom ; `@Test @Ignore` sur une ligne, import aliasé), corrigés (rouge 70371fa1b, vert b301ce5fb). Deuxième : 1 grave (@Ignore de classe au-dessus d'un KDoc ou d'une annotation multiligne), corrigé (rouge 92d92169f, vert dc1bce276). Troisième : 0 grave ; selftest OK ; source_ignores sur les clés de KNOWN_SKIPS = KNOWN_IGNORED (pas de faux refus) ; @Ignore de méthode et de classe, Kotlin et Java, vus ; sans l'option, rien ne change.

Mineurs (notés, non corrigés) : @Ignore hérité d'une base d'un autre fichier ; test paramétré (1 dans la source, N dans le XML) ; « /* » dans une chaîne ; `@Ignore class X` sur une ligne repasse par le XML (refus, côté sûr) ; project-model hors des racines (pas sous -Ptest.retry).

Verdict : 0 bloquant, 0 grave

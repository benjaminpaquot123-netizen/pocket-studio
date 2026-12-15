# Tour 9, lot BANC-INST-7 : relecture neuve

Relu : 08a57c9b (même code que 0209d7e1, relu à l'aveugle ; depuis, seules les lignes « fichiers: » et « tests: » du rapport)

Relecteur neuf (sous-agent, à l'aveugle) sur `git diff 0fdbdf9c3 0209d7e1` (test, INSTABLES.md, rapport).

Contrôlé : le catalogue fixé est la copie mot pour mot du remède de RhythmHeadTutoTest (lignes 54 à 59, mêmes imports) ; il rend le catalogue prêt, il n'installe pas les packs : la carte du kit apparaît toujours (dès la première visée), le comportement testé n'est pas masqué ; `@After` remet `TutoTestHooks.packs` à `null` (BenchPristine le vérifie aussi) ; aucun fichier de `app/src/main` touché, seulement les trois fichiers permis ; les notes disent ce que fait le code.

Mineur : les numéros de ligne des mutations ne sont cités que dans les notes (vérifiés à la main : mutations jouées, trois rouges).

Verdict : 0 bloquant, 0 grave

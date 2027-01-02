# REP-MOTS : relecture

relu : 7015aced5ff95ccaea9f5a8e8392f0330ad37134

Relecteurs : deux sous-agents neufs, qui n'ont pas écrit le code, en lecture seule. Le premier a lu `9403774a..c42a4e54` ; le second `90fd0841..9d973377`, puis `5d564e0d`, le rapport et les décisions à `7015aced`. Ce qui serait entré ensuite ne vient que de l'intégration.

| N° | Gravité | Constat | État |
|---|---|---|---|
| 1 | grave | L'onglet Mix arabe renommé « المزج » alors que le tuto envoie vers « المكس ». | corrigé en 18251c9a (mot d'origine remis ; `Tour9L5bTutoWordsTest` et `T11T2TextsTest` verts) ; le changement de mot revient à REP-TUTO-3 |
| 2 | moyen | `LexiconWordsTest` et `Tour9L5bTutoCapturesTest` attendent « المكس ». | noté dans les décisions, pour REP-TUTO-3 |
| 3 | moyen | Lignes « tests », « fichiers », « chemin » absentes du rapport. | ajoutées, `7015aced` |
| 4 | mineur | Nappe encore « باد » en arabe hors des textes repris. | non pris, hors fiche |
| 5 | mineur | Le test des mots entiers de la Découpe ne couvre que « Un bout ». | ouvert |
| 6 | mineur | Le titre du volet des pas reste coupé à 130 % (ja, zh). | non pris, hors fiche |
| 7 | mineur | Commentaire de `TargetCard` détaché. | tenté, `18251c9a` |
| 8 | mineur | La basse dite « البيس » au lieu de « الباص ». | tenté, `482f72e9`, `5d564e0d` |
| 9 | mineur | Guillemets coréens différents du reste de l'appli. | tenté, `5d564e0d` |
| 10 | mineur | L'aide dit « Enregistrer » ; sur une piste qui a une prise, le bouton dit « Nouvelle prise ». | ouvert |
| 11 | mineur | Le test de l'aide ne prouvait presque rien pour « Enregistrer ». | tenté, `5d564e0d` ; il cherche le mot dans toute la phrase, pas entre ses guillemets |
| 12 | mineur | Clé orpheline « …, case par case » non citée. | citée dans le rapport |
| 13 | mineur | Preuves étroites : quelques textes par langue, colonne du Live en paysage seulement. | ouvert |

Verdict : 0 bloquant, 0 grave

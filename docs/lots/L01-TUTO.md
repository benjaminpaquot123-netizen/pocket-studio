# Lot L01-TUTO (tuto 1/6)

Branche `eq/l01-tuto`, partie de `ccr-80af1a1b-mn0wec`. Décision du chef gardée : F024 option A (le tuto s'adapte, jamais le Mix).

| id | état | test | commit rouge | commit vert |
|---|---|---|---|---|
| TUTOA-29 | corrigé | app `L01MixDoItShowsWhereTest` | dd42e7a9 | 7bc1e3e7 |
| TUTOA-25 | tenté (garde : déjà tenu sur la base) | app `L01SwingAboveThePanelTest` | — | 493150b7 |
| SEA-06 | tenté (garde : déjà tenu sur la base) | model `L01KeyStepNotDoneBeforeTest` | — | 80fd2ad9 |
| SONS-05 | corrigé | app `L01AcidLineSaysWhatIsWrongTest` | 6268f1a8 | dfa914ab |
| SONS-49 | tenté (le reste demande `TutoKind.kt`) | model `L01AfroAm7Test` | 701c8c59 | f64b8b10 |
| TUTOA-09 | tenté (consigne = geste de la démo ; texte raccourci au budget de lignes) | model `L01FillSaysTheDemoGestureTest`, app `TutoReadabilityBudgetTest` | e9d629c8 | 6cdbc7d0, 952821e6 |
| TUTOA-26 | corrigé | app `L01DoItOpensTheNamedPadTest` | 098ba2e7 | c4009756 |
| TUTOB-24 | corrigé (flèche → / ← vers la note en pointillé hors de vue) | model `L01NotesLeftOutOfSightPointedTest` | 13d334ef | f10256c0 |
| TUTOA-27 | tenté (aucun cas de note déjà posée trouvé : `aimedNotes` vise la note manquante) | gardes existantes `Tour9RollFinishTest` | — | — |
| CMA-32 | tenté (déjà couvert par F113 : `aimedNotes`, `Tour9RollFinishTest`, `Tour10EditionLitTest`) | — | — | — |
| CMA-36 | tenté (garde : déjà tenu sur la base) | app `L01HelpLabelsLanguagesTest` (nl, pl, 360 dp) | — | 58102aa2 |
| CMA-41 | tenté (aucun changement : la consigne dit déjà la recopie ; nommer le bouton « Copier… » casse la règle « un moment », `TutoOneMomentTest`) | — | — | — |
| TUTOA-14 | tenté (aucun changement ; robot : 0 chapitre bloqué) | `tuto-sweep.sh` | — | — |
| TUTOB-22 | laissé : `AppRoot.kt`, `GuideNav.kt` | — | — | — |
| SEA-72 | laissé : `guides/common.json`, `GuideNav.kt`, `AppRoot.kt` | — | — | — |
| CMA-44 | laissé : `PianoRoll.kt` demande un cadrage notes posées + suivante, qui casse `Tour8TutoTouchInSightTest` (aller-retour de la vue) ; à reprendre avec ce test dans la fiche | — | — | — |

Restes vus autour de TUTOB-24 (hors lot) : le compteur qui saute, le nom de la piste 808, les lettres des touches qui se chevauchent.


Tests de fin :
- tests ciblés verts (app : `TutoReadabilityBudgetTest`, `L01*`, `NotesLeft*`, `Tour7Tuto*`, `Tour8TutoTouch*`, `HelpLabels*` ; modèle : `*tuto*`, `*Guide*`) ;
- `selftest.sh --cas` : cas des scripts verts (le mode « dossier de lot » demande un dossier de sièges, sans objet ici) ;
- `tuto-sweep.sh` : 0 chapitre bloqué ; 3 graves `velocite-non-verifiee` (afro_house, disco, liquid_dnb), famille connue (DECISIONS 2026-12-01), aucun grave neuf ;
- `shards.py policy` OK ; 0 lien symbolique ;
- relecture neuve : 1 défaut corrigé dans le dernier commit (le message 303 comptait accents et slides sur les cases vides) ; 2 points mineurs laissés : la ligne repliée du panneau peut montrer le texte de « Suivant » au lieu de la consigne (`TutoPanel.kt`), et trois tests L01 du modèle n'exigent pas un nombre minimal d'étapes vues.

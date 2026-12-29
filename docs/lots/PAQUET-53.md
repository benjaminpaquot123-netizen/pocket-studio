# Paquet 53, étage 1 : les bases communes (journal, tenu au fil de l'eau)

Branche `eq/paquet-53`, partie de l'intégration `c1b5e25a8541bc42ae8d284720e69534a653366b`, avancée sur `e3a0b195541d936dfb33b037d683653df4d03d3c`
(un commit de textes). Modèle suivi : `docs/audits/ultra/PAQUET-52.md` (la fiche disait `docs/lots/`, le fichier est là-bas).
Aucune branche de lot ne bouge. Jamais fusionnés : `9617ed5d66` (absent du dépôt cloné en entier), `4b11f8c02d` (présent, contenu ni dans
REP-DECOUPE-APPROOT ni dans REP-RESTES-PLANCHE).

## 1. Les têtes (sha relus sur origin, tous identiques à la fiche)
| Zone de la porte | Tête |
|---|---|
| `c18t 86` | `478972006a355827a8e956e46f727a147a7a84f6` |
| `c18t 41` | `6248806098f89812b96b6c4e05e066e38dd9dba7` |
| `c18t 28b` | `f217b1ab565e2eebfbc4b3f12ef23cf950825108` |
| `c18t 88` | `3b102432fa8ea0a314f8e5ed2f9331a5b6c6cc26` |
| `c18t 91b` | `36199937ce83ba0c0be4282c6d70b58988c8b568` |
| `c18t 89` | `8b1f09e8799a24547bc49b81a05cfb044aa939db` |
| `c18t 83` | `ef619d13b24eda33562d970ebd47809a971752ee` |
| `t18 04` | `cc4fc393d753ed2d51c6969d630d5cec8027e0d8` |
| `c18t 24` | `77cb1adb0bd520dffe1931dcb781866412efb63a` |
| `c18t 49` | `e7846a9319999acbc35ded039f623bc0fd9533f4` |
| `c18t 84` | `c3a37826532f83ec32e727528da2dc5abcbe4de9` |
| `c18t 54` | `82767c22caa0d9733afdf2710a37ebb233017c3b` |
| `t18 03` | `737f119eb2739bc675b2e8f72bf8f5861430a7d1` |
| `t18 05` | `4852fe96fb1a7e71e9791fef85ad00d48f7966bb` |
| `t18 06` | `416929e213668b13ae5b532a9c678155c65207dd` |
| `t18 02` | `e77317e08a4fb2fc1c93a6ecabd64c0bc44a9701` |
| `t18 10` | `70d285cd38c405dfdddffb82ff3feeba5243354e` |
| `rep decoupe-approot` | `dd0573e0486699721a60c29436e915b310329999` |
| `rep restes-planche` | `1391ddccc0324c2b59f75c9c263867b32120327a` |

`c18t 24` porte 24 et 76b.

## 2. Combien de fusions
- Au sens de git, deux suffisent : REP-DECOUPE-APPROOT contient les 17 autres têtes, sauf REP-RESTES-PLANCHE. Vérifié par `git merge-base --is-ancestor`.
- La porte, elle, veut chaque lot porté déclaré sous son nom (déjà vu au paquet 52) : présentée seule, REP-DECOUPE-APPROOT est RECALÉE, « fichier(s)
  hors de la liste », ces fichiers étant ceux des lots qu'elle contient. REP-RESTES-PLANCHE n'a que des « À VOIR ».
- Donc les lots entrent un par un, dans l'ordre du tableau (bases d'abord).

## 3. Conflits prévus (`git merge-tree`)
- Intégration + REP-DECOUPE-APPROOT, puis + REP-RESTES-PLANCHE : aucun conflit.
- La chaîne du tableau donne le même arbre final, octet pour octet : `74ec7ca8d1dcebac2de077372ebc8d214e9e4b95`.
- Dans cette chaîne, trois têtes sont en conflit prises seules : T18-05, T18-02, T18-10. Seuls des fichiers `i18n/<langue>/t18_NN.json` : créés vides
  par tous, remplis chacun par son lot (add/add). Aucun ordre essayé (4) ne les évite. REP-DECOUPE-APPROOT porte déjà chaque fichier rempli.
- Conflit de sens cherché : REP-RESTES-PLANCHE ne touche pas elle-même `ui/AppRoot.kt`, que REP-DECOUPE-APPROOT découpe.

## 4. `garde-classes.txt`
Rapports des 19 lots cherchés : aucun ne note de classe « à ajouter ». Rien ajouté.

## 5. Assemblé hors de la porte large, et pourquoi
Répétition des portes dans un clone jetable, arrêtée après deux refus sur deux. `c18t 86` et `c18t 41` se bloquent l'un l'autre (deux lots ouverts sur
`rhythm/RhythmViewModel.kt`) et 86 touche `engine/` sans ligne « mesure avant: ». En sortir demande de bouger des branches de lots, ce que la
fiche interdit. Donc deux fusions git ordinaires, le « moins de têtes possible » de la fiche :
- `1c736c3d75` : REP-DECOUPE-APPROOT ; `df090a5f7e` : REP-RESTES-PLANCHE. Aucun conflit. Les 19 têtes sont ancêtres de la tête ; `4b11f8c02d` ne l'est pas.
- Code identique à l'arbre prévu `74ec7ca8d1` (seul ce document diffère).
- **Ce que cela n'apporte pas** : pas de fiche de porte, pas de traces du portail pour ces lots, pas de rejeux joués par la porte. Le pré-vol est
  donc celui de la fiche (garde transverse, `:project-model:test`, classes de `garde-classes.txt`, contrôles rapides).

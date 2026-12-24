relu : 6b553774db2d287ac4d453a8723f9806680be469

**Qui relit** : un sous-agent relecteur, qui n'a pas écrit le code, en lecture seule. Septième passage sur ce lot ; plusieurs réparations suivent ses propositions.

**Lu** : `git diff c66da073 HEAD` (une seule ligne, dans `docs/audits/ultra/c18t-59-rapport.md`) ; depuis c4c66723, seuls des textes de `docs/` ont changé. Le code du lot entier, les tests, la fiche, la décision et le reste du rapport ont été lus aux passages précédents.

**Ligne changée (« corrige: C18-rythme-348 »)** : exacte.
- La forme « rejeu impossible : <raison> » est prévue par `scripts/bench/pre-vol.sh` et `scripts/bench/rapport-zone.py`.
- Le test cité existe dès le commit rouge 57b512b0, et la réparation arrive en 3baeff07. Le dossier des rejeux est bien hors des fichiers permis par la fiche.
- Le rouge puis le vert n'ont pas été rejoués par le relecteur.

**Rapport du lot** : rien de faux trouvé. Deux oublis mineurs demeurent : la limite 2 ne cite pas la « Basse 2 » montée en entier puis laissée hors de plusieurs changements (la décision la cite) ; la limite 3 (303 de « retro techno », Epic puis House) manque dans la décision et n'a pas de test.

**Constats restants, tous mineurs**
- D1 et D2 (« Basse 2 » montée d'une octave sur quelques mesures ; plus de deux octaves d'écart) : limites écrites dans la décision.
- R4 : une copie de crash ou de roulement partagée par deux scènes ne suit que la première. Écrit dans le rapport, non constaté sur un morceau réel.
- P1 : réglé, recopie des zones demandée par le chef.

**Lot entier** : les 10 défauts (348, 349, 119, 203, 329, 352, 412, 351, 353, 15) sont réparés à la lecture, état « tenté ». Aucun plantage ni perte de notes trouvé.

**Limites** : aucun test joué par le relecteur ; 1756 tests modèle, 225 tests ciblés et chiffres du self-test non vérifiables en lecture ; rien écouté ni vu à l'écran ; D1, D2 et R4 sont déduits du code.

## Relecture neuve de la fusion de C18T-01 et C18T-10 (2026-12-24)

Relu : tête c7a3dfb2cc du lot C18T-59, comparée à l'ancienne relecture deccc704a3, à la tête du lot juste avant les fusions (7992f782fa), à C18T-01 (2050821089) et à C18T-10 (8069dbc63a). Lecture seule.

Constats : aucun défaut trouvé (bloquant 0, grave 0, moyen 0, mineur 0).

- Fusions rejouées. 3c30dbc1a0 (entrée de 01) : 28 fichiers résolus à la main, tous des catalogues de textes (`c18t_01.json` et `c18t_18.json`, 14 langues), où une zone vide `{}` rencontrait une zone remplie. La résolution garde la zone remplie ; seuls les marqueurs et le `{}` partent. c7a3dfb2cc (entrée de 10) : identique à la fusion automatique, rien de résolu à la main.
- Code : aucun fichier de code n'a été changé à la fois par le lot et par 01 ou 10. Les fichiers du lot (ChordTrack.kt, Harmony.kt, Notes.kt, NoteEdits.kt, Demos.kt, SoundGlossary.kt, PianoRoll.kt et ses tests) sont identiques, à l'octet près, à leur version d'avant les fusions ; tout le reste du code est identique à la tête de 10, qui contient tout le code de 01 (seul le dernier commit de 01, la relecture `c18t-01-relecture.md`, manque à 10 ; la tête du lot a bien cette dernière version).
- Catalogues : les 14 langues ont des JSON valides, sans clé répétée dans un même fichier. Aucune clé ni aucun fichier perdu par rapport au lot, à 01 et à 10. Zones remplies, mêmes clés partout : c18t_01 : 17, c18t_10 : 4, c18t_18 : 9. Elles sont identiques à celles de leur lot d'origine, sans clé commune entre elles. Aucune de leurs clés n'existe dans une autre zone (vérifié en anglais, arabe et polonais).
- `I18n.kt` : identique à celui de 01 et de 10 ; toutes les zones présentes sont déclarées (91 zones c18t pour 91 fichiers).
- Usages croisés : les fonctions du piano roll et de la ligne d'accords que le lot change (`SelectionBar`, `PasteRow`, `songScenes`, `withFollow`, `acidPlays`) n'ont plus d'appel à l'ancienne façon. `RepTuto4GuidePanelTest.kt`, `HumanTester.kt` (:1471) et le tuto lisent `SoundGlossary` par ses noms et ses textes, que le lot ne change pas (il change l'octave des notes d'exemple).
- Anciens textes : plus aucun « %3$d pistes » ni « les 20 règles de mélodie » dans le code Kotlin.
- Propreté : aucun marqueur de conflit, lien symbolique, fichier audio ou fichier de clé ; aucun secret repéré par recherche de motifs dans les lignes ajoutées.

Pas vérifié : aucune compilation ni aucun test lancé (la compatibilité est établie par lecture et recherche, pas prouvée par une CI) ; aucun écran regardé, rien écouté ; qualité des traductions de 01 et de 10 ; le fond de 01 et de 10, qui ont leur propre relecture ; les scripts de banc et le détail du tuto (`TutoController.kt`, `TutoPanel.kt`), parcourus seulement ; les tests rouges hérités cités dans le rapport du lot, non rejoués.

`relu` passe de deccc704a3 à 6b553774db (relecteur neuf sur c7a3dfb2cc ; seul le rapport a changé ensuite, complété par PRÉPA-50).

Verdict : 0 bloquant, 0 grave

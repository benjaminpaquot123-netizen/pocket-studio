# BALAYAGE-P7 : mesure des 37 tutos sur la tête du paquet 7

- Code mesuré : `659118b87` (eq/balayage-p7 = paquet 7), 2026-12-10.
- Self-test du banc : vert, 384 verts, 0 rouge, 0 quarantaine, 166 sautés (tous connus).
- Outil : `scripts/bench/tuto-sweep.sh build/tuto-sweep` (BUILD SUCCESSFUL, 3 min) ; 1 927 étapes, 6 429 textes, 15 langues.
- Sources : `validation.tsv` (15 lignes), `text.tsv` (5), `screen.tsv` (19), `comptes.txt`.

## Compteurs

| Mesure | Nombre |
| --- | --- |
| Chapitres bloqués | **0** |
| Graves | **3** (une seule famille : `velocite-non-verifiee`, cours Pro) |
| Gênes (finitions) | **36** lignes : 15 validation, 5 texte, 19 écran (sans compter les 3 graves) |

Aucun grave neuf : les trois graves étaient déjà là aux balayages d'avant (voir « Déjà connu »).

## Graves

| Id | Tuto, niveau | Chapitre, étape | Langue | Appareil | Police | Ce que voit l'utilisateur |
| --- | --- | --- | --- | --- | --- | --- |
| BAL7-01 | afro_house, Pro | 2 drums, étape 2 `kick_do` (check `lane:kick`) | fr (texte source, toutes langues) | sans objet (test de validation) | sans objet | Consigne « le kick sur les 4 temps, doux et sans clic » ; « Montre-moi » ne change aucune force et l'étape est cochée. |
| BAL7-02 | disco, Pro | 5 lead, étape 1 `lead_do` (check `notes:lead`) | fr | sans objet | sans objet | Consigne « une ligne qui descend doucement » ; étape cochée avec les forces remises à leur valeur d'avant. |
| BAL7-03 | liquid_dnb, Pro | 5 bass, étape 2 `bass_do` (check `notes:bass`) | fr | sans objet | sans objet | Consigne « Basse ronde, pompe douce » ; étape cochée avec les forces remises à leur valeur d'avant. |

Phrases d'acceptation :
- BAL7-01 : « Quand je lis la consigne du kick d'afro house en Pro, je ne vois parler de force de note que si l'étape la vérifie. »
- BAL7-02 : « Quand je fais la mélodie de disco en Pro, la consigne ne me demande pas une nuance que l'étape ne regarde pas. »
- BAL7-03 : « Quand je fais la basse de liquid dnb en Pro, la consigne ne me demande pas une nuance que l'étape ne regarde pas. »

Lecture : les trois textes décrivent le son (« doux et sans clic », « descend doucement », « pompe douce »), pas la force des notes. La règle du banc (`Tour9TutoSweepValidationTest.kt:84`, regex `vélocité|doux|douce|plus fort|accent|nuance`) les prend pour une demande de nuance. Deux voies : reformuler les trois consignes, ou resserrer la règle du banc (preuve rouge puis vert exigée, règle « l'outil de mesure se vérifie »).

Fichier probable (`docs/CARTE-CODE.md`, `M/` = project-model) :
- textes : `project-model/src/main/resources/tutos/afro_house.json` (l. 66), `tutos/disco.json` (vers l. 208), `tutos/liquid_dnb.json` (vers l. 187) ;
- ou banc : `app/src/test/java/com/pocketstudio/app/tuto/Tour9TutoSweepValidationTest.kt` (l. 84, 160-161).

### Déjà connu ?

- `docs/audits/ultra/INSTABLES.md` : absents.
- `docs/audits/ultra/FILE-COULOIRS.md` : absents.
- Connus ailleurs : `EN-COURS.md` l. 465 (« 3 graves velocite-non-verifiee déjà connus », lot F06) et l. 528 (lot T01 : VELO-3 disco et liquid_dnb bloqués, « faux positifs de la regex du balayage » ; afro_house noté fait mais toujours signalé) ; `docs/DECISIONS.md` du 2026-12-01 (lot 5 et L6).
- Verdict : **connus, mais hors registre**. Aucun des deux fichiers ne les porte : ils ne sont donc pas « déjà connus » au sens de la fiche. Il faut les mettre en file (lot A ci-dessous).

## Gênes par famille

| Famille | Lignes | Défauts distincts | Exemple |
| --- | --- | --- | --- |
| `texte-coupe` (écran) | 19 | 3 | techno Pro ch. 3, fr, phone360, police 100 : consigne « À toi : sur le pad « Clap », pose les temps 2 et 4, puis un fantôme… » coupée @ 270,576 |
| `deja-fait-faux` (validation) | 8 | 4 | acid_techno Facile ch. 6 `make_drop` : travail repris (14 changements défaits), le panneau dit « rien à toucher » alors que l'étape n'est plus faite |
| `nom-cite-absent` (texte) | 5 | 2 | techno ch. 15 `share`, tr : « Volume » (à l'écran « Seviye ») absent de la consigne |
| `validee-1-sur-n` (validation) | 3 | 2 | deep_house Facile et Pro ch. 10 `toms` : cochée avec 1 des 2 coups que pose « Montre-moi » |
| `velocite-non-verifiee` (validation, finition) | 1 | 1 | deep_house Pro ch. 2 `hat_do` : « fort ou doux, ce sera juste après » ; aucune force changée, étape cochée |

### Détail des gênes (identifiants pour les lots)

| Id | Famille | Tuto, niveau, chapitre, étape | Langue / appareil / police | Phrase d'acceptation | Fichier probable |
| --- | --- | --- | --- | --- | --- |
| BAL7-04 | velocite-non-verifiee | deep_house Pro, 2 drums, `hat_do` | fr / — / — | « Quand je pose les charleys de deep house en Pro, la consigne ne parle de nuance que si l'étape la regarde ou si elle l'annonce pour plus tard. » (texte annonce l'étape suivante : sans doute faux positif du banc) | `tutos/deep_house.json` ou `Tour9TutoSweepValidationTest.kt:84` |
| BAL7-05 | validee-1-sur-n | deep_house Facile et Pro, 10 transitions, `toms` (check `fill`) | — | « Quand je fais le roulement de toms, l'étape ne se coche qu'avec les 2 coups demandés. » | `project-model/src/main/kotlin/com/pocketstudio/model/tuto/TutoChecks.kt` (check `fill`), `tutos/deep_house.json` |
| BAL7-06 | validee-1-sur-n | reggaeton Pro, 12 transitions, `fill` | — | « Quand je fais le fill de reggaeton, l'étape ne se coche qu'avec tous les coups demandés. » | `TutoChecks.kt`, `tutos/reggaeton.json` |
| BAL7-07 | deja-fait-faux | acid_techno Facile et Pro, 6 parts, `make_drop` (`part:Drop:full`) | — | « Quand je reprends un travail défait, le panneau ne me dit pas « rien à toucher » sur une étape qui n'est plus faite. » | `A/tuto/TutoPanel.kt`, `M/tuto/TutoPlay.kt` (texte « rien à toucher »), `TutoChecks.kt` (`part:…:full`) |
| BAL7-08 | deja-fait-faux | acidcore Facile et Pro, 6 parts, `make_drop` | — | même phrase que BAL7-07 | idem |
| BAL7-09 | deja-fait-faux | jump_up Facile, 10 parts, `make_drop2`, `make_drop2_2`, `make_drop2_3` (`part:Drop 2:differs`) | — | même phrase, pour « Drop 2 » | idem (`part:…:differs`) |
| BAL7-10 | deja-fait-faux | jump_up Pro, 11 parts, `make_drop2` | — | même phrase, pour « Drop 2 » | idem |
| BAL7-11 | texte-coupe | techno Pro, ch. 3, consigne du Clap (fantôme) | fr, de, hi, ja / foldable 200 et 130, phone360 100 | « Quand je lis la consigne du Clap en Pro, je la lis en entier (ou « Lire la suite » me la montre en entier). » | `A/tuto/TutoPanel.kt`, `A/tuto/TutoReadability.kt` |
| BAL7-12 | texte-coupe | techno Facile, ch. 3, consigne du Clap | fr, de, hi, ja / foldable 200 | « Quand je lis la consigne du Clap en Facile sur un pliable en grande police, je la lis en entier. » | `TutoPanel.kt`, `TutoReadability.kt` |
| BAL7-13 | texte-coupe | techno Pro, ch. 3, étiquette « Clap · Encore 3 cases en pointillé ici » | fr, de / foldable 130 | « Quand je regarde l'étiquette du pad sur un pliable, je lis le nombre de cases en entier. » | `TutoPanel.kt` (étiquette « Encore … cases ») |
| BAL7-14 | nom-cite-absent | techno Facile, 15 export, `share` | tr | « Quand je lis la consigne du partage en turc, le nom du bouton cité est celui que je vois (« Seviye »). » | `project-model/src/main/resources/i18n/tr/tuto_techno.json` (et `tr/tuto_moments.json`, même texte) |
| BAL7-15 | nom-cite-absent | techno Facile et Pro, 10 parts, `make_fin` (consigne et pourquoi) | ja | « Quand je crée la partie Fin en japonais, le texte et le bouton disent le même mot. » ; à vérifier d'abord : DECISIONS 2026-10-31 (étape 7h) fixe « Fin (partie) » = エンディング, le banc compare à 終了 : sans doute faux positif du banc | `Tour9TutoSweepTextTest.kt` (banc), sinon `i18n/ja/tuto_techno.json` |

Les 19 lignes `texte-coupe` sont toutes dans techno chapitre 3 (seul chapitre mesuré à l'écran par le balayage) : 6 Pro phone360 100 (de ×2, fr ×2, ja ×2), 5 Pro foldable 200 (de ×2, fr, hi, ja), 4 Pro foldable 130 (deux étiquettes fr et de, consigne de et ja), 4 Facile foldable 200 (de, fr, hi, ja). Aucune ligne dans les autres langues.

## Lots proposés

Le tuto est une seule zone (un lot à la fois) ; ces lots passent donc l'un après l'autre, dans l'ordre.

1. **TUTO-NUANCE** (6 défauts : BAL7-01, 02, 03, 04, 05, 06), zone validation du tuto.
   - Fichiers : `project-model/src/main/resources/tutos/afro_house.json`, `disco.json`, `liquid_dnb.json`, `deep_house.json`, `reggaeton.json`, `project-model/src/main/kotlin/com/pocketstudio/model/tuto/TutoChecks.kt` ; banc si la voie « règle » est prise : `app/src/test/java/com/pocketstudio/app/tuto/Tour9TutoSweepValidationTest.kt`.
   - Fin : balayage relancé, 0 grave ; `:project-model:test` vert ; garde transverse.
2. **TUTO-REPRISE** (4 défauts : BAL7-07, 08, 09, 10), « rien à toucher » après un travail défait.
   - Fichiers : `app/src/main/java/com/pocketstudio/app/tuto/TutoPanel.kt`, `project-model/src/main/kotlin/com/pocketstudio/model/tuto/TutoPlay.kt`, `TutoChecks.kt` (checks `part:…:full` et `part:…:differs`).
   - Fin : `deja-fait-faux` à 0 au balayage ; garde transverse.
3. **TUTO-TEXTE** (5 défauts : BAL7-11, 12, 13, 14, 15), textes coupés et noms cités.
   - Fichiers : `app/src/main/java/com/pocketstudio/app/tuto/TutoPanel.kt`, `TutoReadability.kt`, `project-model/src/main/resources/i18n/tr/tuto_techno.json`, `tr/tuto_moments.json`, `project-model/src/main/resources/i18n/ja/tuto_techno.json` ; banc pour BAL7-15 : `app/src/test/java/com/pocketstudio/app/tuto/Tour9TutoSweepTextTest.kt`.
   - Fin : `texte-coupe` et `nom-cite-absent` à 0 ; garde transverse (lot qui touche l'interface et des textes).

Si le chef préfère moins de lots : TUTO-REPRISE et TUTO-TEXTE partagent `TutoPanel.kt` et peuvent se fondre en un lot de 9 défauts.

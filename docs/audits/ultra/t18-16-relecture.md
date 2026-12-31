relu : d3dfb3b90c857c87bd5e8b93b9636808e248f962

Avant le relais du paquet 54, le lot seul avait été relu sur ce686d4bcb47412d2dc6ca53f45f1c9c7cb0df17.

Relecture neuve du lot T18-16 par un sous-agent qui n'a pas écrit le code, en lecture seule, en trois passes : `81168aafe7`, `823453d106`, `55f16323ec`. Après `55f16323ec`, seul le rapport a changé (complété comme la relecture le demandait, non relu par elle).

## Ce qui tient
- V2-119, V2-096, V2-114 : le code fait ce que dit la phrase ; pas de perte de données.
- V1-050, V1-066 : déjà faits ; leurs tests sont des gardes, pas des preuves d'une correction.
- V2-138 : tenu après les deux corrections ci-dessous.

## Constats et suite
1. Moyen, V2-138, prise audio posée sur le morceau : le lien promettait à tort. Corrigé (`14b53c386c`).
2. Moyen, V2-138, fiche d'un pad : le motif pouvait venir d'une partie où ce pad ne joue pas. Corrigé (`14b53c386c`).
3. Mineur, un passage qui jouait déjà le motif repartait du début. Corrigé (`14b53c386c`).
4. Mineur, la liste et le message ne donnaient pas le même nom de partie. Corrigé (`14b53c386c`).
5. Mineur, deux parties du même nom sans leur lettre quand l'une joue déjà le motif. Corrigé (`55f16323ec`).
6. Moyen (preuve), garde transverse à rejouer sur le code corrigé. Rejouée sur `55f16323ec` : VERT.
7. Mineur, textes : « rejoue dans » dit aussi quand la piste y jouait autre chose ; la partie d'où vient le motif n'est pas dite. Laissés, écrits au rapport.

## Réserves
- V2-096 à essayer sur un vrai téléphone ; V2-138 s'entend au prochain passage de la partie ; V2-114 si les accords ou la vue Notes étaient restés ouverts.

## Fusion de relais du paquet 54, relue par un relecteur neuf

### t18-16 : relecture de la fusion de relais

Tête lue : d3dfb3b90c (compte rendu), sur la fusion b3cd34b5af (parents d8ff217d95 = origin/eq/t18-16, et e65629bf09).

#### Lu et vu
- Aucun conflit ; hors i18n, aucun fichier ne diffère des deux parents à la fois. Le lot n'ajoute aucun JSON.
- Diff de l'appli lu en entier : `GuidePanel.kt:95,978`, `AppRootGuide.kt:176`, `AppRootGuideGo.kt:101,116-123`, `TrackSheet.kt:153,390,409-420,500-611`.
- `TrackSheetActions` : `reuse` reçoit maintenant deux arguments ; le seul appelant de l'appli (`AppRootTrackSheet.kt:37`) est à jour, les tests existants restent compatibles.
- Fonctions appelées, toujours là : `saidDone` (`RvmKeptNames.kt:23`), `stageSongPart` (`RvmStage.kt:161`).
- Croisement avec p-07 (Guide) : `GuideViewModel.apply` (`:258`) garde sa signature. L'écriture passe par `asShown` (`:329`), qui ne change que la carte `mix.balance` (`GuideAnalyzer.kt:213-220`) : les bascules d'effet de t18-16 n'en sont pas touchées.
- `GuideStagesPanelTest:107-112` et `GuideAuditTest` (bascule d'effet) restent cohérents, à la lecture : la carte reste choisie.
- Le commit de compte rendu ne touche que le rapport ; ligne « fichiers: » vraie.
- Aucun lien symbolique ; kt et md seulement ; ni audio, ni secret vu.

#### Constats
- Bloquant : aucun. Grave : aucun.
- Mineur (empilement) : d3dfb3b90c n'est pas dans t18-08 ; faire entrer la seule tête du haut perdrait cette ligne « fichiers: ».

#### Non vérifié
- Aucun test joué, rien compilé, aucune capture regardée. Le code des tests n'a pas été relu ligne à ligne.

Verdict : 0 bloquant, 0 grave

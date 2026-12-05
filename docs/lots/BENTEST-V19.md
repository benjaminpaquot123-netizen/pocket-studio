# BENTEST-V19 : BenStudio Test v19

Source : demande de Benjamin (2026-12-04) : « Vérifie que la v19 tous les tests sont bien avec les derniers sons et derniers réglages ».
Branche `eq/bentest-v19`, base 6ea2fec35. Rouge : 864f7a42.

| Défaut | Fait | Preuve |
|---|---|---|
| V1 : chaque style, effet ou repère d'écran cité par un test existe dans l'appli du moment | Contrôle croisé des scénarios (lignes, recettes, listes de styles du robot) avec `StarterWizard.STYLES`, `EffectType` et les sources de l'appli | `V19BenTestTest.everyStyleAScenarioNamesIsInTodaysCatalogue`, `everyEffectAScenarioNamesIsInTodaysCatalogue`, `everyScreenTagARecipeTouchesOrLooksForIsInTodaysApp`, `everyTagTheRobotsCodeTouchesIsInTodaysApp` ; rouge sur un nom disparu : `aGoneStyleIsCaught` |
| V2 : écoute refaite au banc avec les sons du moment | `scripts/live-bench.sh` puis `ps_live` sur la base : 5 styles sur 5 sans alerte (dnb, house, jump_up, techno, trap), ni fondu, ni silence, ni saut | Les seuils du robot sont relatifs (aucune valeur absolue enregistrée) : rien à recopier |
| V3 : un contrôle `v19_fix_…` par correctif visible depuis la v18, joué en premier | `ScenariosV19` (6 contrôles : REV-73, LOT-AIDE-2, L22, FIX-ER2, N29, T14-N30) ; en tête de « À contrôler » (`Retest.CONTROLES`) et juste après l'ouverture dans « Tout tester » (`Retest.v19EnTete`, `Robot`) | `theV19ChecksAreWiredEverywhere`, `toutTesterPlaysTheV19ChecksFirst` |
| V4 : scénarios suivis sur les écrans changés | Un seul repère renommé depuis la v18 : le clavier flottant passe à `float_chord_pads` (`_title`, `_pad_<degré>`) ; aucun test ne le touchait, le clavier principal garde `chord_pads`. T14 (« + Piste » en grande police) a son contrôle ; REV-128 ne change aucun écran. Aucun scénario retiré | test des repères V1 vert |
| V5 : versionCode benTest 19, changelog 5 lignes, réplique neuve | `app/build.gradle.kts`, `changelog.txt` (Perceval, « il fait beau, mais encore frais ») ; test v18 de version retiré (remplacé) | `V19BenTestTest.versionAndChangelog` ; `scripts/bentest/check-apk.sh` joué par le chef sur l'APK qu'il compile |

## Constat sur les sons (à ne pas corriger ici)

Banc d'écoute, « basse au téléphone » (vers 300 Hz) sous la cible de −14 dB : dnb −15,7 dB, techno −16,8 dB. Les morceaux restent propres ; à regarder dans un lot de son.

## Correctifs que le robot ne peut pas rejouer (pour l'œil de Benjamin)

- LOT-AIDE-1 et LOT-COMPO-SORTIE-3 : le texte court du partage et sa dernière ligne (il faut un export).
- N26 : la grille en arabe.
- LOT-D-5 : passer d'un stem du Remix au pad.
- REV-39 : les pads d'accords du clavier flottant.
- REV-68 : l'assistant replié.
- LOT-CAPTURES-4 : le nom de la partie dans les accords du morceau.
- N34 : « Y aller » vers le master.
- Les couches du pad à la limite de l'écran.
- Le tuto (N7, N8, N9, N11, N32), le Golpe (N4, N25), « Tout à zéro » à 200 %, le projet vide renommé.

Vert : ff291f81 (282 tests `com.pocketstudio.bentest.*` verts, `-PbenTest :app:compileReleaseKotlin` compile).

## Relecture neuve (sous-agent, après le vert)

| Point | Gravité | Suite |
|---|---|---|
| FIX-ER2 touchait « Mes projets » sans être sur l'onglet Structure (faux rouge possible) | mineur | corrigé : `tapsi=tab_Structure` avant, comme le reste du robot |
| REV-73 dépend du projet ouvert (toutes les parties prises : pas de partie neuve) | mineur | `tapsi=tab_Structure` ajouté ; un gris ici veut dire « tenté », à revoir à l'œil |
| Le test des repères laissait passer un onglet ou une aide inventés (`tab_Bidule`) et ne lisait pas `vuexp` | mineur | corrigé : le dernier mot d'un repère à gabarit doit exister dans l'appli ; `vuexp`/`pasvuexp` lus ; rouge prouvé par `aGoneStyleIsCaught` (`tab_Bidule`, `help_zz gone`) |
| LOT-AIDE-2 gris sur un téléphone pas en français | mineur | laissé (garde `fr` voulue) |
| `assertFalse` inutilisé dans V18BenTestTest | — | faux : encore utilisé |

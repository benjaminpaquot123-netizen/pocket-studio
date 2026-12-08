# Lot L33I-R (branche eq/l33-l33ir, base bd2d8101 = paquet l33i)

But : les 6 rouges de la CI 1071, sans toucher aux tests.

| Test rouge (CI 1071) | Cause | Correction | Commit |
|---|---|---|---|
| Tour11NoTechWordTest#theseScreensSayMorceauAndPartager | F30 : « Un export est déjà en cours… » (ShareSheet.kt:707, :1137) | « Un partage est déjà en cours : attends qu'il finisse. », clé de f30.json renommée dans les 14 langues | a924371c |
| LanguagesScanTest#screenReadsWhole[simple_rhythm hi 1.0/2.0, zh-CN 1.0/2.0] | I18R (CMA-99) : le Mode simple ne renomme plus les pads, « Rim », « Cowbell », « Zap » restaient en lettres latines | mots_simples.json : hi Rim/Cowbell/Zap, zh-CN Zap écrits dans l'écriture de la langue, comme Kick, Clap, Snare | 2e355600 |
| PlayingRecomposeTest#mixComposesLittleWhilePlaying | F31 (SEA-67) : la ligne « Visé : … ton morceau … » lisait la sonie à chaque lecture au niveau du panneau | ligne dans son propre composable, nombre changé 4 fois par seconde au plus (rememberChangesEvery, comme la pastille) | 7182a666 |

Rouge prouvé avant correction (6 rouges, tests ciblés sur bd2d8101), vert après.
Note : la chaîne « Un partage est déjà en cours : attends qu'il finisse. » n'existait pas encore (la fiche la croyait existante) : créée ici.
tour11e.json hi/zh-CN : la ligne en moins vient de I18N-01 (clé orpheline retirée dans les 14 langues), voulu.

## Vérifs
- Ciblés : `:project-model:test` + Tour11NoTechWordTest, LanguagesScanTest, PlayingRecomposeTest, F30*, F31*, I18n*, Hindi*, EverydayPad* : 2752 tests, 0 rouge.
- `shards.py selftest` et `policy` OK ; `scripts/bench/selftest.sh --cas` vert.
- Relecture neuve (sous-agent, à l'aveugle sur bd2d8101..7182a666) : aucun défaut. Clé f30 identique dans les 14 langues, JSON valides, ancienne clé plus utilisée nulle part ; mots_simples sans effet en Mode pro ; TargetVsHeardLine garde les mêmes conditions et le même texte (F31TargetTest inchangé).

## Hors lot, à signaler au chef
- « Un export est déjà en cours : attends qu'il finisse. » s'affiche encore dans `padlive/PerfShare.kt:141` (partage des pistes du Pad Live) et `export/video/VideoExport.kt:122`. Ce n'est pas une régression et ces fichiers sont interdits à ce lot. Un prochain lot pourrait les corriger si la règle « jamais le mot export » les couvre.

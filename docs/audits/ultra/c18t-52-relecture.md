relu : cc40a70df1a7c46f256607e317aafa1330d1622b

# Relecture neuve du lot C18T-52 (Remix)

Trois relectures par trois sous-agents neufs, en lecture seule (rien n'a été joué par eux).

1. À 5921ad839, le lot entier : 0 bloquant, 0 grave, 4 moyens.
   - Brique déplacée pendant l'analyse jamais retrouvée (les noms suivent la place) : réparé, rouge 5ff9bc8ab, vert e4a1c7b3f.
   - « Couper » et « Seule » d'un instrument gelé perdus quand son son s'en va : réparé, mêmes commits.
   - Un bout posé après la mesure 256 ne sonnait qu'un pas : réparé, mêmes commits.
   - Même chanson choisie à nouveau avec « toute la chanson » : les coupes restent ; comportement gardé, décision réécrite.
2. À 94668576a, le lot entier : 0 bloquant, 0 grave, 1 moyen.
   - Brique déplacée pendant la lecture de la chanson : réparé, rouge cbc601612, vert 8dc2e406c.
3. À 3bcf23d19, la dernière correction et le rapport : 0 bloquant, 0 grave, 2 mineurs laissés (brique déplacée et modifiée,
   brique copiée puis modifiée pendant l'attente) ; le rapport le dit. Depuis, seul le texte du rapport a changé (limites dites ; « gêne » écrit « moyen », le mot du pré-vol).

Non prouvé, écrit par la relecture 2 : en grille Live, des notes posées dans une brique jouée mais pas affichée pourraient
ne s'entendre qu'au prochain lancement de la case.

Trouvé sain : une seule étape d'annulation, moteur renvoyé, message et place d'accord, attente jamais bloquée, tests qui
prouvent bien (témoins).

Self-test sur 3bcf23d19 : vert, 401 verts, 0 rouge, 168 sautés. Garde transverse sur 3bcf23d19 : 48 classes, 757 tests,
verte ; sa partie « langues » est rouge par I18nCatalogTest#noTranslationIsLeftUnused seul (hérité, aucune clé du lot).

Verdict : 0 bloquant, 0 grave

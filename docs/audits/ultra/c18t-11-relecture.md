# Relecture neuve : lot C18T-11

relu : 2682bef087362c152a87b948522f08af81662f3d

## Relecture à la porte du paquet 50

Lecture seule, tête 2682bef087 contre 78bd264476. Aucun test joué.

- Fusion : refaite à blanc ; seuls des marqueurs de conflit et un bloc de zones en double ont été retirés, rien d'ajouté à la main. Aucune phrase perdue dans les 14 langues, catalogues lisibles.
- Code : relu en entier. Le travail récent de la branche sur les scènes est toujours là, aucune fonction disparue ni en double, rien au thread audio.
- Depuis la relecture précédente : seuls le rapport et la relecture ont changé. La liste « fichiers » du rapport est exacte.
- Dépôt public : ni secret, ni audio, ni nom de chanson, de pack ou de vendeur, ni lien symbolique.
- Détail : au-delà de 128 parties, la fin du morceau est coupée.
- Détail, dit par le rapport : hors de la feuille Remix, `useSong` compte encore quatre temps par mesure (C18-remix-187).

## Relecture d'avant l'absorption
relu alors sur fca2602148aa00efdd3cadb632eeb98f8766568f

Relecteurs : deux sous-agents neufs, qui n'ont pas écrit le code ; lecture seule, aucun test lancé par eux. Premier passage sur 9cc1cd9f, second (un autre) sur fca26021. Après ce sha : notes seules, aucun code changé.

Premier passage :
- gêne : beat dans la brique A et chanson de plus de 256 mesures, la fin était coupée parce que les briques n'étaient plus cochées d'avance. Réparé : rouge f162f866, vert 52c9d8b9, relu au second passage.
- gêne : beat dans une autre brique que la A et briques non faites, ▶ ne joue pas le beat (`withRemixPlaced`, hors liste). Dans le rapport.
- détails : prises au micro non copiées ; chanson très longue sans assez de briques libres, coupe non annoncée par la feuille. Dans le rapport. En 3/4, 5/4 et 7/4, les passages vont par quatre mesures : voulu, dans les décisions. `CountWordsTest` garde une exception devenue inutile, sans effet.

Second passage :
- détail, `SongImportSheet.kt`, `PassageBars.stepped` : longueur 8, départ à la mesure 17 d'une chanson de 20, « 4 mesures » affiché ; « − » ne change rien à l'écran, mais la longueur voulue passe à 4. De retour à la mesure 1 : 4 mesures au lieu de 8. Non pris.
- détail, trou de test : aucun test C18t11 ne garde l'annonce d'une vraie coupe (plus de 256 mesures, briques décochées ou aucune partie trouvée) ; le code est juste à la lecture. Non pris.
- détail : le rapport ne disait pas que la reprise des zones de texte touche `I18n.kt`. Ajouté.
- Phrases : 97, 114, 113, 27, 38 et 184 prouvées avec témoins ; 187 prouvée par la feuille à 120 BPM (à d'autres tempos, C18-remix-186) ; 115 prouvée dans le sens « pas de fausse annonce ».
- Limites du rapport : décrites honnêtement.

Verdict d'alors : 0 bloquant, 0 grave

Verdict : 0 bloquant, 0 grave

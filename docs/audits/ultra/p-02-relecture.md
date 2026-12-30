# Relecture neuve : lot P-02

relu : beaa173a683017f1ff7659953fcbd72845147740

Cinq relectures par des lecteurs neufs, l'une après l'autre, en lecture seule (aucun test rejoué par eux). Ce fichier, écrit par l'équipe, résume leurs constats.

1. `416929e213..fa658a1ff1` : tout le lot.
2. `fa658a1ff1..4788a20e53` : première correction du mot « lissée ».
3. `fa658a1ff1..26c4a038c4` : sa correction à la racine.
4. Tête `7ce95af0de` : rapport et décisions face au code et à la fiche.
5. `7ce95af0de..79d9cdb39b` : le voyant dans l'en-tête des fiches. C'est le dernier code.

Venus après la cinquième relecture, non relus par un lecteur neuf :
- `428c4baa30` et `beaa173a68`, textes seuls (rapport et décisions) ;
- `ce9b5489f4`, commit des zones de textes d'un autre lot, repris tel quel : l'équipe a vérifié qu'il n'ajoute que la liste des zones et des fichiers vides.

Abréviation : `mixer/…` = `app/src/main/java/com/pocketstudio/app/mixer/…`.

## Corrigés

1. **Moyen (relecture 2) : le mot « lissée » revenait après deux « Annuler »**, sur une courbe qui ne l'était plus. Rouge `a3f8eefa0c`, vert `f437edacc1`.
2. **Mineur (relecture 4), traité par l'équipe comme un vrai défaut : le voyant d'enregistrement partait avec le défilement (V2-313).** Rouge `dd6c4c7ad5`, vert `79d9cdb39b`, pour les fiches de tranche et de pads.
3. **Mineur (relecture 1) : le mot « lissée » restait après « Vider ».** Rouge `620bf2f09c`, vert `8e815507f6`.
4. **Mineur (relecture 1) : le texte neuf nommait le bouton « Annuler » autrement que lui** en hindi et japonais ; néerlandais revu aussi. `8e815507f6`.
5. **Mineurs (relectures 3, 4 et 5) : inexactitudes du rapport et des décisions.** `428c4baa30`.

## Laissés

1. **Moyen : la fenêtre « Effets · nom » garde un voyant qui défile (V2-313).** `ui/AppRoot.kt`, vers 1306, interdit au lot. Ouverte par « Voir le réglage » ou « Ce qui joue ». Ligne voulue au rapport.
2. **Moyen : dans la page Live, deux touchers rendent encore la valeur de départ (V2-382).** `live/LiveFx.kt:918`, interdit au lot. Ligne voulue au rapport.
3. **Mineur : le repère `auto_mode_song` est posé par chaque courbe**, le dernier placé gagne (`mixer/AutomationCard.kt:604`).
4. **Mineur : le nom d'une ambiance reste tant qu'un seul de ses réglages coïncide** (`mixer/QuickFx.kt:106`).
5. **Mineur : « Lisser » une courbe déjà lisse, plate ou vide ne dit rien** (`mixer/AutomationCard.kt:687`).
6. **Mineur : deux courbes, la première promet encore « Annuler »** alors qu'il défait d'abord la seconde.
7. **Mineur, non vérifié : une partie ajoutée sans courbe à elle** pourrait lire « lissée » sur une grille vide.
8. **Mineur : l'aide voisine, ancienne, nomme « Annuler » autrement que le bouton** en hindi, japonais et néerlandais.
9. **Mineur : l'en-tête des fiches prend une ligne de plus pendant l'enregistrement** ; téléphone couché avec police à 200 % ni mesuré ni testé.
10. **Mineur : limites des tests.** Le test de V2-343 ne dit pas combien de numéros sont omis ; « Annuler » et la prise enregistrée sont simulés dans ceux de V2-342 ; celui du voyant ne couvre ni la liste des sons, ni la grande police, ni l'enregistrement qui commence fiche ouverte.

## Vérifié sans rien trouver

- Les 17 phrases sont celles de la fiche ; tous les fichiers sont permis (avant le commit des zones, demandé par le chef) ; aucun ancien test changé ; les commits « rouge » ne touchent que des tests.
- Les textes neufs existent dans les 14 langues ; la clé retirée n'est plus citée.
- Aucun secret, audio, nom de chanson, lien d'Artifact ni nom de modèle.
- Le voyant n'est jamais doublé dans les deux fiches ; les autres appels d'`EffectsBox` ne changent pas.

Verdict : 0 bloquant, 0 grave

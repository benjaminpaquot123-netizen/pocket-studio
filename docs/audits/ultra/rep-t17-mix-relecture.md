# Relecture neuve : lot REP-T17-MIX
relu : d40c5b41175024f3007a07ffadd7e55cf1aa60a0

Relecteur : sous-agent neuf, n'a pas écrit le code. Lecture seule : aucun test lancé par lui, aucune capture regardée, rien essayé sur un téléphone. Sept passes ; le code final est `ba2eb1cff`, les deux dernières ne portent que sur le rapport et les décisions.

| N° | Gravité | Constat | État |
|---|---|---|---|
| 1 | Grave | « Voir ses sons » (Pro) montrait les noms d'usine des pads, pas ceux du projet. | corrigé en `f7648aca3`, revu : `RepT17MixConsoleTest#aSoundIPutOnAPadIsListedByItsName` |
| 2 | Mineur | Dans la feuille « Automatiser », la grille descendait au premier point. | tenté, `f7648aca3` |
| 3 | Mineur | Une courbe créée par « Automatiser » sur un bouton dit encore « Écrite depuis la page Live ». | limite notée |
| 4 | Mineur | Une prise Live par-dessus une courbe de l'assistant ne dit plus qu'elle vient du Live. | limite notée |
| 5 | Mineur | La barre changeait de hauteur au décompte et à la première note ; elle grandit encore au toucher d'« Enregistrer » (12 à 35 dp). | tenté pour la phrase, `f7648aca3` ; le reste noté en limite |
| 6 | Mineur | « Effets » d'un son n'avait pas de retour vers la liste des sons. | tenté, `f7648aca3` |
| 7 | Mineur | Les résultats des tests manquaient au rapport. | fait, `5526f872c`, mis à jour en `667df2a4c` |
| 8 | Mineur | Une courbe prenant la place d'une courbe vide retirée gardait un blanc sous sa grille. | tenté, `25a9a2335` |
| 9 | Mineur | Téléphone tourné pendant une prise : la barre gardait l'ancienne hauteur. | tenté, `25a9a2335` (largeur simulée, pas une vraie rotation) |
| 10 | Grave | « Garder ce que je viens de jouer » n'était plus qu'une horloge sans mot. | corrigé en `1357a66dd`, revu : `RepT17MixBarHeightTest#theSquareInTheRowSaysItsWord` |
| 11 | Mineur | Le test assoupli de la barre ne protège pas la phrase entière là où elle tient. | tenté pour l'essentiel, `1357a66dd` ; le cas large manque, écrit au rapport |
| 12 | Mineur | À 200 % sur un écran étroit, les mots les plus longs gardent une deuxième ligne au clavier. | tenté en partie, `1357a66dd` ; le reste noté en limite |
| 13 | Mineur | Après une prise vide, il ne restait qu'un ⓘ sans mot. | tenté (« Vide »), `1357a66dd` |
| 14 | Mineur | La décision T17-26 citait une astuce qui n'existe pas. | fait, `667df2a4c` |
| 15 | Mineur | Deux « Garder » de sens différents sur la page de la 303 en mode Simple. | limite notée |
| 16 | Mineur | Le test du mot sous l'horloge laisserait passer un mot coupé à moitié, et ne joue que trois langues. | ouvert, écrit au rapport |
| 17 | Mineur | Commentaire périmé sur `TIGHT_ROOM` dans `RecordBar.kt`. | fait, `ba2eb1cff` |
| 18 | Mineur | Page Mix de moins de 280 dp (Guide ouvert ; sans doute téléphone couché ou écran partagé) : fondu seul, sans puce « ↓ La suite ». | limite notée |
| 19 | Mineur | Le curseur ramené au-dessus du Guide finit dans le fondu du bas. | limite notée |

## Huitième passe : le test de hauteur de la barre (relecteur neuf)

Lu : `d40c5b411` (`RepT17MixBarHeightTest.kt` et une ligne du rapport ; aucun code d'appli). Lecture seule, aucun Gradle.

- Compile à la lecture : `I18n`, `Lang` et `assertEquals` sont importés, `I18n.table(Lang)` est publique et rend une `Map`.
- Pas affaibli : mêmes 4 pages, 3 langues, 4 largeurs, 3 tailles de texte, avec et sans aide (288 cas), même tolérance de 0,5 dp, même contrôle de la place du bouton. En plus, une page non traduite en allemand ou en anglais rend le test rouge.
- Avant le renommage, le test prend « Enregistrer les boutons » (traduit dans `de/record.json` et `en/record.json`). Après, il prend « Enregistrer les mouvements de réglage » (traduit en allemand et en anglais dans `rep_t17_annuler.json`), que l'ancienne clé soit encore là ou non. Si les deux manquent, il échoue.
- `eq/rep-t17-annuler` (`ac83f1c06`) garde l'ancienne version du test, sans l'avoir changée : la fusion à blanc des deux branches passe sans conflit.
- Les 24 « chemin: » pointent un `@Test` existant, sans `@Ignore`. « fichiers: » couvre tous les fichiers propres au lot.

| N° | Gravité | Constat | État |
|---|---|---|---|
| 20 | Mineur | La ligne ajoutée au rapport (« Entrée au paquet 49 ») ne donne aucun résultat pour le test changé, et le nouveau mot, plus long, n'a pas de mesure connue dans la barre. | ouvert : jouer `RepT17MixBarHeightTest` sur la tête fusionnée avec `eq/rep-t17-annuler` |

Non vérifié : le test n'a pas été joué, ni ici ni sur la tête fusionnée.

Verdict : 0 bloquant, 0 grave

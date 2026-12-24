relu : b70069a1c98ca9e88d58e847be243a26eb184ced

# Relecture neuve : lot C18T-14

Par un relecteur qui n'a pas écrit ce code. « Joué » : un test lancé par moi sur cette tête. « Lu » : seulement lu dans le code.

## Ce que j'ai joué
- Sur la tête : les tests du lot et les anciens tests de l'atelier, de l'étagère et du tableau (liste « tests: » du rapport), avec 2 tests jetables : 230 tests, 0 échec.
- Sur le commit rouge `a930ccac`, dans une copie à part : 30 tests, 15 échecs. Chacun des 14 défauts annoncés « tenté » a au moins un test qui échoue sans la correction, pour la bonne raison.
- `:project-model:test`, classes du lot, de l'étagère et des textes : 31 tests, 1 échec, `I18nCatalogTest.noTranslationIsLeftUnused` : hérité, rejoué sur la base `a24df732`, mêmes 7 clés, aucune de ce lot ; le rapport le dit.
- 20 tests jetables (supprimés) : chanson suivante selon le nombre de chansons, écriture encore refusée, 16 pads pris à 200 %, nom tapé puis suppression, avertissement couvert, chanson repliée ou retirée pendant un port, bouts non demandés.
- Non rejoués : self-test du banc, `garde-transverse.sh`, `:project-model:test` entier. Rien vu sur un téléphone.

## Un constat par défaut
1. **C18-remix-25** : tient. Joué : l'atelier le dit, à 200 % aussi, « Réessayer » refusé laisse la phrase et le bouton ; après un envoi, l'avertissement est encore là ; au changement suivant il est redit. Lu : la raison « téléphone plein » n'a aucun test. Voir D3.
2. **V1-035** : ordre bon (joué) ; le reste est bloqué, et c'est honnête. Joué : « Un bout » placé tout seul par l'écran, puis trois phrases demandées, donnent quatre bouts dans l'étagère ; sans ce placement, trois. L'étagère les reçoit ensemble, sans marque : la cause est dans `CutModel.kt:77-85` et `378-385`, hors de la liste.
3. **C18-remix-161** : tient (joué : morceau au-dessus, voile). Lu : rotation, retour, « Retoucher ». Voir D4.
4. **C18-remix-79** : tient (joué) : le bouton n'est plus là.
5. **C18-remix-80** : tient (joué) : la phrase ne promet plus d'effacer. Voir D2.
6. **C18-remix-168** : tient (joué : autre bout, « ⋯ », destination touchée). Joué aussi : la chanson du bout porté repliée ou retirée annule le port, rien ne reste coincé.
7. **C18-remix-160** : tient (joué : pads 1 et 13, demi-feuille et page entière). Lu seulement à grand texte.
8. **C18-remix-159** : tient (joué : arabe et français).
9. **C18-remix-48** : tient (joué : page Remix entière ; à 100 % et 200 %, toucher un pad pris demande s'il faut le remplacer). Voir D5.
10. **C18-remix-162** : tient (joué, dans les deux sens de taille).
11. **C18-remix-194** : tient (joué).
12. **C18-remix-120** : tient avec peu de chansons ; en partie seulement avec beaucoup. Voir D1.
13. **C18-remix-122** : tient (joué).
14. **C18-remix-148** : tient (joué : chanson ouverte et chanson repliée).
15. **C18-remix-153** : tient (joué : nom déjà pris ; champ vidé puis OK, le champ reprend un nom automatique dans l'étagère).

## Défauts trouvés
- **D1, gêne** (C18-remix-120), `WorkshopScreen.kt:151` : la chanson qui s'ouvre est la première de la liste, pas la voisine de la supprimée, et la liste n'y remonte pas. Joué, en ouvrant puis supprimant la dernière chanson de la liste : ses bouts sont entièrement hors de vue avec 8 chansons debout (400 × 890 dp) et 5 chansons couché (800 × 360) ; presque, avec 6 dans « Mes bouts ». Avec 3 à 5 chansons debout, tout se voit. L'utilisateur croit que tout est replié et doit remonter. Pas grave : rien n'est perdu, il faut une longue liste. Le test du lot n'a que 2 chansons.
- **D2, gêne** (C18-remix-80), `WorkshopScreen.kt:563` : « ses pistes séparées restent sur le téléphone » est vrai sur le moment, mais la chanson perd la protection que ses bouts lui donnaient (`StemStore.kt:171`). Si elle n'est pas parmi les 3 dernières et qu'aucun morceau ne s'en sert, la prochaine séparation efface ses pistes sans un mot. Lu, non joué ; le rapport le dit dans « Laissé ». Joué : la même phrase s'affiche pour une chanson dont les pistes ne sont déjà plus là.
- **D3, détail** (C18-remix-25), `StemBoardRouter.kt:220` et `577` : une longue écoute ou « Annuler » remplace l'avertissement sur l'écran de coupe. Joué : il revient au changement suivant, et l'atelier le garde affiché.
- **D4, détail** (C18-remix-161), `WorkshopPieceSheet.kt:268` : nom tapé sans OK, « Supprimer », puis « Annuler » : le bout revient avec son ancien nom. Joué.
- **D5, détail** (C18-remix-48), `WorkshopDock.kt:239` : à 200 %, la ligne « Aucun pad n'est libre » est sous les 16 pads, hors de vue tant qu'on ne défile pas. Joué.

## Rapport, fichiers et textes
- Au commit relu, le rapport annonce 16 rouges sur 30 avant correction ; j'en compte 15 sur `a930ccac`.
- La ligne « chemin » de la fiche d'un bout dit « nom vide puis OK » ; le test cité tape un nom déjà pris. Le geste du nom vide marche (joué), mais aucun test livré ne le garde.
- Fichiers : tous dans la liste de la fiche. Textes : 7 clés, présentes dans les 14 langues, paramètres conservés ; traductions non jugées par un natif.
- Aucun secret, son ni nom de chanson vu dans les ajouts.

Mise à jour du 2026-12-24 (PRÉPA-50) : `relu` passe de 35a6d7b88c à b70069a1c9. Ce n'est pas une nouvelle lecture du code : `git diff` entre les deux ne montre aucun changement hors `docs/` (seulement : `c18t-14-rapport.md`).

Verdict : 0 bloquant, 0 grave

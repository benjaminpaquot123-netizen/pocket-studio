relu : 3904819194b386e0885b607e9ddd942c1b3bdc9c

Relecture neuve de l'écart, paquet 47 (2026-12-22, un autre relecteur) : seule une fusion de l'intégration (textes) est venue depuis 55af6ebb. 0 bloquant, 0 grave. La relecture d'avant suit, inchangée.

relu : 55af6ebbd8f231291a9cb764f67f8d9c9c5a77a8

# Relecture neuve : lot REP-T17-REMIX

Lecture seule par des lecteurs neufs. Le lot entier a été relu à 00d1d299 (0 bloquant, 0 grave, 6 mineurs) ; les corrections de ces mineurs ont été relues ensuite, avec un défaut grave trouvé avant tout commit (envoi perdu quand l'atelier ne connaît pas encore la chanson), tenté depuis. Relecture finale des écarts à 20ef6768, puis du seul rapport (liste des chemins) à 55af6ebb.

## Constats restants (mineurs, non pris)
1. `CutShelfStore.kt:203-215` : chanson encore inconnue de l'atelier, passage de la basse envoyé, écran quitté, puis rouvert : la basse a une liste de coupes vide, ses coupes automatiques ne se refont pas d'elles-mêmes ; « Coupes › Mesures » montre une liste vide au premier choix, le second coupe bien.
2. Même cas, `CutModel.kt` `opened()` : les coupes automatiques gardées par le projet entrent à l'atelier comme bouts libres, et « Un bout » de la voix perd sa place. Aucun son perdu.
3. `CutShelfStore.kt` `unuse` : chanson connue, piste ayant déjà son propre bout, écran quitté, puis « Annuler » : la pastille part, le bout reste à l'atelier. Jamais une perte.
4. `RepT17RemixCutTest.kt` : pas de test pour `migrated` ni les autres chansons après `land`, un envoi attendu périmé, « Annuler » écran fermé, ni la réouverture des constats 1 et 2.
5. À 00d1d299 : une brique jouée seule s'arrête sans un mot à l'écoute d'un bout (`RhythmViewModel.kt`, interdit) ; la page Découper et la planche survivent au changement de morceau (défaut ancien). Les deux sont au rapport.

## Vérifié, sans défaut
- Écran quitté : un seul bout libre avec sa pastille, chanson connue ou non ; chanson retirée entre-temps : elle reste dehors.
- Écran ouvert : pas de doublon, « Annuler » rend le bout à sa piste.
- Les autres chansons et les verrous ; « Coupé à la mesure » dit aussi à la mise à jour des pads.
- Aucun fichier hors de la liste, aucun texte en dur, rien de privé.

## Non vérifié par la relecture
- Tests non joués par les lecteurs ; rien vu sur un téléphone ; traductions non relues par un natif.

Verdict : 0 bloquant, 0 grave

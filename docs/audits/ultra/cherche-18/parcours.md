# CHERCHE-18, zone « parcours » (en cours)

Code figé : `3d7ac8d15d30e19d5bdab0566cf1ba6e2700f160`. Miettes au fil de l'eau ; mise en forme à la fin.

Prouvés en rouge :
- copie d'avant la séance sans ses sons : `ProjectCatalog.kt:80`, `Cherche18ParcoursMesProjetsTest#theCopyFromBeforeTheSessionHasItsSounds`
- nom tapé puis assistant fermé : le nom part sur « Live » : `Cherche18ParcoursDepartsTest#aNameTypedForASongNotMadeNeverNamesPadLive`
- copie ou import de « Live » = deuxième maison Pad Live : `Cherche18ParcoursCatalogueTest`
- noms en double (import, Remix, démo, copies d'avant séance), « Trap 2 » non proposé au partage, mode perdu.
Réfuté : deux touches rapides (90 ms) sur « Je pars de zéro » et sur la carte Pad Live = un seul projet (vert).

## o — téléphone plein : la création ratée ne se dit pas (miettes)
- `ProjectsViewModel.io` pose `state.message`, lu seulement par `ProjectsScreen.kt:237` ; `create` sans `failed` : `AppRoot.kt:1143, 1256, 1257, 1261, 1761, 1890, 2006, 2010, 2021`.
- Rouge : `Cherche18ParcoursStockagePleinTest` (vide, démo, Remix de l'accueil, Pad Live). Vert sans aucun morceau (« Mes projets » est à l'écran et le dit).
- Grave : `AppRoot.kt:1882` ouvre Pad Live avant que « Live » existe ; création ratée = Pad Live ouvert sur le morceau de l'utilisateur, avec le mot « Live a son propre morceau » (`padLiveRefusedNeverOpensOnMySong`).

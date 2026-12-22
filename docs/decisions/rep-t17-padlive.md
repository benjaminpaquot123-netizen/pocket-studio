# Décisions : REP-T17-PADLIVE (2026-12-22)

- **T17-05, les pads d'un défi.** Choix : le kick d'abord, puis les deux rangées du bas, puis celles du haut. Raison : une seule main tient et joue. Retour arrière : le tri dans `PadChallenge.shotsOf`.
- **T17-121, « Bumm ».** Choix : la faute était celle du défi, pas du texte. Le premier coup tombe maintenant sur le kick, dans toutes les langues ; `de/padlive.json` ne change pas. Limite : une page sans pad nommé « kick » ou « grosse caisse » commence sur sa rangée du bas. Retour arrière : le même tri.
- **T17-34, défi ouvert.** Choix : « Écouter » et « À moi ! » passent sous la consigne ; téléphone couché, le défi passe aussi devant les pages A à D. Retour arrière : la rangée de boutons dans `Challenge.kt`, `challenged` dans `PadLiveScreen`.
- **T17-55, les deux boutons rouges.** Choix : une ligne au-dessus du bouton du bas dit ce que garde chacun. Couché, elle défile sous les effets, sinon elle les cachait. Sur un écran court (moins de 700 dp) avec un texte de plus de 115 %, elle ne s'affiche pas : les noms des pads ont besoin de la place ; « Partager ma perf » le dit alors. Retour arrière : `TwoTakesLine`.
- **T17-45, « Vider ».** Choix : dans Pad Live, « Annuler » sous les pads. Dans les deux autres écrans de pads du Live, « Vider » demande « Vider ? » et vide au second toucher. Raison : ces écrans n'ont pas d'annulation, et la leur donner passe par `AppRoot.kt`, hors de ce lot. Retour arrière : `ClearPadButton`, `PackUndo.closing`.
- **T17-87, « vide ».** Choix : une page qui se remplira toute seule n'est plus dite vide, et « Ta prise » cherche d'abord un pad qui restera silencieux. Retour arrière : `reservedPages`.
- **T17-99, tempo.** Choix : un tempo dont le nombre affiché n'a pas changé n'est pas annoncé. Retour arrière : `TempoSet.shows`.
- **T17-29, laissé.** Un test d'un autre lot demande le contraire (voir le rapport). Le verrou posé dans `35aaa9f6` est retiré dans `d15c9247`.

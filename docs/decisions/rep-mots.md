# Décisions du lot REP-MOTS

- 2026-12-22 · DIALOG-97 : dans la barre « Renommer », annuler se dit en toutes lettres (« Annuler ») ; le ✕ du champ, seul restant, efface le nom. Raison : deux ✕ côte à côte se lisaient comme le même bouton. Retour arrière : `RenameProjectBar.kt`.
- 2026-12-22 · T12-27 : un mot ne se coupe plus ; les lettres rapetissent d'abord, et l'interligne rapetisse avec elles (`shrinking()` dans `LiveScreen.kt`). Sur la Découpe, les deux menus passent l'un sous l'autre au-dessus de 115 % ou sous 300 dp de large. Retour arrière : `CutScreen.kt` (`stacked`), `RhythmScreen.kt`, `TrackAdd.kt`.
- 2026-12-22 · CMA-101 : le nom de la chanson peut prendre trois lignes dans sa colonne du Live ; s'il ne tient pas à la taille commune, il rapetisse seul et ne tire plus les autres noms vers le bas. Le panneau « Chanson : … » reste coupé, c'est voulu. Retour arrière : `ColumnHeader`, `sharedNameSize`.
- 2026-12-22 · T12-39 : l'aide de l'écran voix a sa propre phrase, qui nomme les boutons affichés, au lieu de celle du glossaire (hors fiche). Retour arrière : `audioTrackHelp()`.
- 2026-12-22 · T12-24, arabe, hors tuto, relu sur texte, sans locuteur : tenté au mieux. L'onglet Mix garde « المكس » : le tuto le nomme ainsi, et `Tour9L5bTutoWordsTest`, `T11T2TextsTest` et `LexiconWordsTest` tiennent les deux ensemble ; le changer ici aurait envoyé les gens vers un onglet qui n'existe pas. Retour arrière : `ar/{mixer,nav,song,tools,tour11e}.json`.

## Mots arabes à reprendre (REP-TUTO-3)

| Idée | Mot d'avant | Mot proposé | À savoir |
|---|---|---|---|
| Mix (l'onglet, le mélange) | المكس | المزج | pas changé ici : l'onglet, les textes qui y envoient et le tuto changent ensemble, avec `LexiconWordsTest` et `Tour9L5bTutoCapturesTest`, qui attendent « المكس » |
| Mixeur (la table) | المكسر | لوحة المكس, puis لوحة المزج avec l'onglet | « المكسر » se lit aussi « le cassé » ; l'appli dit déjà « لوحة المكس », le tuto pas encore (`tuto_hiphop`, `tuto_techno`) |
| nappe (accords tenus) | باد | خلفية هادئة | fait dans `mixer` et `tools` (`tuto_house` le disait déjà), pas ailleurs ; défini : الخلفية الهادئة |
| pad (la case qu'on tape) | باد | باد (inchangé) | ne garder « باد » que pour la case, jamais pour la nappe |

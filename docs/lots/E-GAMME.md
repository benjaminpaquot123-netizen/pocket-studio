# Lot E — DIALOG-80 (gamme annoncée)

Phrase d'acceptation : « Quand j'ai choisi une ambiance joyeuse, la gamme annoncée et le clavier vont avec. »

- Clavier : suivait déjà l'ambiance (constat du lot A).
- Texte : le mot « Gamme » du glossaire est un texte fixe, le même quel que soit le morceau ; il disait « Ici, La mineur. ».
  Choix le plus simple et juste : ne plus nommer de gamme. Nouveau texte : « … Écoute : une gamme jouée note après note, en montant. »
  (l'exemple sonore joue une gamme qui monte), traduit dans les 14 langues de `learn.json`.
- Test : `project-model/src/test/kotlin/com/pocketstudio/model/learn/ScaleWordTest.kt` (rouge avant, vert après ; FR et EN).
- Vérifs : garde-transverse VERT (14 classes, 550 tests), `:project-model:test` vert, Review3539AppTest, PreviewLightEngineTest, AcidNameTest, Review3539ModelTest verts.

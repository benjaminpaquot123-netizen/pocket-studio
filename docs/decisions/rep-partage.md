# Décisions du lot REP-PARTAGE

- 2026-12-22 · REV-L1153 non pris : aucun bouton « plus fort » n'est ajouté pour la cible Club. Raison : Benjamin a répondu « A » (« laisser tel quel, le message suffit », `docs/RETOURS.md:196-197`) après la mesure ; couper les infra-basses sur `enorme` ne donne pas de volume (−10,57 → −10,66 LUFS, `docs/lots/AIDE.md:49-69`), un tel bouton mentirait. Une touche qui marche demanderait aussi `MixerScreen.kt` et `RhythmViewModel.kt`, hors fiche. Retour arrière : sans objet, rien n'a changé.
- 2026-12-22 · T12-79 : une crête pas encore mesurée se dit en mots, avec le geste qui la mesure (« touche « Écouter » » sur Partager, « touche ▶ » au Mix), jamais par « — » seul. Un tiret de volume (« Volume : — ») reste : il est hors du défaut. Retour arrière : `shareLevelDetails`, `loudnessDetailsText`, `ExportBilan.levelLine`.
- 2026-12-22 · DIALOG-136 : le « ? » de « Mes fichiers » renvoie vers l'appli Fichiers de l'appareil pour supprimer ; l'appli elle-même ne supprime toujours aucun fichier (pas de bouton neuf, donc pas de perte par erreur). Retour arrière : `MyExports.resendOrDelete`.
- 2026-12-22 · REV-L1213, japonais, hors tuto. Retour arrière : les quatre lignes de `ja/{tools,learn,synth,nav}.json`.

## Mots japonais à reprendre (REP-TUTO-3)

| Idée | Mot de l'appli | Comment l'expliquer à la première apparition |
|---|---|---|
| mesure | 小節 | 1小節 = 4拍 (déjà dans le glossaire) |
| caler, quantifier | リズム補正 | 少しずれて弾いたノートを、グリッドにぴったり合わせる（クオンタイズ） |
| basse en fantôme | ベースを薄く表示 | se comprend seul ; ne pas écrire ゴーストベース ni ベースの影 |
| Plaits | シンセ「Plaits」 | dire que c'est un synthé, jamais « Plaits » seul |

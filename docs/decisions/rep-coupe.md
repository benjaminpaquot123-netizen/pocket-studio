# Décisions du lot REP-COUPE (2026-12-22)

- **T12-52** : dans la carte « Chanson : … », les quatre pistes avec leur haut-parleur et leur casque passent en haut ; courbe, volume, « → Pad » et « → Live » restent plus bas, piste par piste. Raison : au texte 130 % sur un petit téléphone, il fallait défiler pour couper une piste. Retour arrière : remettre les deux boutons sur la ligne de chaque courbe.
- **T15-R12** : en « Un bout », changer de piste garde le bout choisi (même début, même fin) . Regarder n'écrit rien : le bout que l'autre piste avait ne bouge pas. Au premier geste ou envoi sur cette piste, le passage devient son bout et l'ancien reste à l'atelier (nom, couleur). À la réouverture, chaque piste retrouve donc son propre bout. Retour arrière : `CutModel.switchStem` redevient `stem = to`.
- **T15-R14** : rien ne joue (jamais écoutée, ou arrêtée) : une piste ne dit jamais « Coupée » mais « À l'arrêt » (TalkBack). Retour arrière : une ligne de `StemCard`.
- **T15-R16** : une ligne nomme les pistes coupées quand certaines le sont, pas toutes, et qu'aucun solo n'est mis. Retour arrière : enlever `remix_some_muted`.
- **CMA-07** : en « Un bout », la ligne orange et son triangle partent sous la règle ; les numéros de mesure s'écartent un peu de leur trait. Retour arrière : `top = 0f` dans `CutWave`.
- **SONS-12** : proposé à l'abandon : Benjamin ne se sert pas de la pastille de retours (CLAUDE.md, Rôles).

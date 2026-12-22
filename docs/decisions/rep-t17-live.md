# Décisions du lot REP-T17-LIVE

- 2026-12-22 · T17-06 : la question « Finir la prise ? » dit que la prise remplace la chanson et que l'ancienne va dans « Versions » ; son bouton se lit « Quitter et garder les deux ». Raison : l'appli gardait déjà l'ancienne, elle ne le disait qu'après. Rien ne change quand la prise s'ajoute au morceau, ou n'a pas commencé. Retour arrière : `LeaveDuringTake` (`replaces`).
- 2026-12-22 · T17-19 : un BackHandler sur la page des réglages d'effet revient à la page du pavé. Retour arrière : `LiveFx.kt`, branche `SETTINGS`.
- 2026-12-22 · T17-67 : « Briques » se lit à côté de la flèche. Sur un écran étroit, le nom passe au-dessus de ▶, toujours contre la flèche : sur la même ligne, il prenait la place des − + du tempo. La barre grandit alors d'environ 20 dp. Un nom de rangée tient sur deux lignes dès 60 dp de haut (64 avant), pour ne rien perdre. Retour arrière : `LiveTopBar`, `SceneButton`.
- 2026-12-22 · T17-69 : les boucles des pads seules se lisent « ♪ Boucles » au compteur (« Des boucles tournent » à TalkBack). Raison : la mesure du morceau, elle, est bien à l'arrêt. Retour arrière : `Counter` (`padsOn`).
- 2026-12-22 · T17-133 : debout, la phrase « Morceau écrit » a sa ligne, les boutons passent dessous. Couché : inchangé (elle défile). Retour arrière : `TakeRow`, `TakeUi.Done`.
- 2026-12-22 · T17-136 : « Pads enregistrés, pas le bouton M (muet). Pour un break : ■. » L'horloge de la prise rapetisse au lieu de se couper. Retour arrière : `TakeRow`, `TakeUi.Recording`.
- 2026-12-22 · T17-145 : la flèche « autres pistes » a sa bande de 24 dp au bout des colonnes, dans toutes les langues ; les colonnes visibles perdent cette largeur quand elles défilent. Retour arrière : `gutter`, `MORE_W`.
- 2026-12-22 · T17-146 : arrêter une prise se dit « Arrêter », en français aussi, où le mot « Fin » servait déjà aux deux. Remplace l'attente « Fin » de `LiveScreenTest` sur `live_record`. Retour arrière : `RecordButton`, `TakeRow`.

# Lot REP-ASSISTANT : décisions

- 2026-12-22 : « Nouveaux sons » et « Les packs de ce style » restent en haut de la bibliothèque si le catalogue est déjà connu à l'ouverture ; s'il arrive après, ils se posent sous la liste des sons, au-dessus des packs. Raison : T15-Hb1, la liste descendait sous le doigt. À la réouverture, ils reviennent en haut. Retour arrière : `newsAtTop` dans `LibraryScreen.kt`.
- 2026-12-22 : au-delà de 115 % de taille de texte, l'assistant met le bouton d'écoute sous le titre de la carte et « Utiliser cette ligne » sous l'interrupteur ; les longueurs de la 303 passent à la ligne entières ; « Complet » et ses voisins rétrécissent un peu plutôt que d'être coupés. Raison : T12-27a. En dessous de 115 %, rien ne bouge. Retour arrière : `bigLetters()` dans `WizardScreen.kt`.
- 2026-12-22 : « Changer », « Quitter » et « Continuer » de l'assistant ont un contour. Raison : DIALOG-112.
- 2026-12-22 : le couplet d'un rap dont les accords jouent se dit « avec les accords ». Raison : DIALOG-117 ; la musique ne change pas, seule la phrase était fausse. Retour arrière : la ligne `VERSE_ROLE_WITH_CHORDS` de `StarterWizard.roleKey`.
- 2026-12-22 : en Mode simple, une ligne de batterie ne définit que son propre instrument : la caisse claire a sa phrase ; « Kick » ne s'explique que sur la ligne du kick, « Charley » que sur celles des charleys. Raison : DIALOG-119. Les autres écrans gardent toutes les définitions. Retour arrière : `PlainWords.ofLine`.
- 2026-12-22 : le ■ de l'assistant dit « Arrêter « nom » », avec le même nom que ▶. Raison : L-C2.
- 2026-12-22 : la phrase des packs dit « chaque pack peut se supprimer pour libérer la place ». Raison : DIALOG-11, une confirmation suit.
- 2026-12-22 : en coréen, le réglage 도레미 écrit 도, 레, 미. Raison : LP-74. Retour arrière : `KOREAN` dans `NoteNames.kt`.
- 2026-12-22 : REV-L1209 et DIALOG-115 étaient déjà faits ; des tests les gardent, le code n'a pas bougé.

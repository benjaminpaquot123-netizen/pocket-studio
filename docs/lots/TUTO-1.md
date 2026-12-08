# Lot TUTO-1 (eq/l33-tuto1, base 2831583b)
- SONS-41 fait : « Motif posé ! « Copier » remplit la suite. » (14 langues, plus de « : » final) ; test Tuto1TextsTest ; remplace F60bTextsTest.thePatternPlacedLineNeverEndsOnAColon (lit la nouvelle clé).
- TUTOB-47 fait : à distance égale, le cadre jaune va sur la note du bas de l'accord (TutoRollHint.next) ; test Tuto1ChordBottomLitTest ; Tour6TutoFlechesTest reste vert (une note plus proche gagne toujours).
- TUTOA-45 bloqué : la phrase fautive « Ici, La mineur » est dans project-model/.../learn/SoundGlossary.kt:85 et ses clés i18n (hors liste).
- TUTOB-54 bloqué : « Break créé (copie du Groove) » après « + Nouvelle partie (copie de D · Drop) » (t9-28 a#11) se calcule dans app/.../tuto/TutoController.kt:626-655 (source de la copie), hors liste.
- Vérifs : tests tuto.* et i18n.* verts, garde transverse, tuto-sweep, shards, selftest --cas (résultats dans le commit final).

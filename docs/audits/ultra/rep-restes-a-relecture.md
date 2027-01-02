# Relecture neuve : lot REP-RESTES-A

relu : bb13b9fb4

Relecteur : sous-agent neuf, n'a pas écrit le code ; lecture seule, aucun test lancé par lui. Lu à 225bbcf80 ; depuis, aucun code du lot n'a changé : seulement son rapport, et l'intégration du moment (paquets 42 et 44) fusionnée sans conflit, que ce relecteur n'a pas relue.

- Mineur : `RecordingSink.kt`, `stemsStretched` calcule la durée de la copie avec le seul rapport demandé ; une copie étirée plusieurs fois de suite serait fausse. Pas atteignable : l'appli n'étire que l'original. Laissé, noté au rapport.
- Mineur : `RecordingSink.kt`, `declaredSongs` n'est pas vidée au début d'un second enregistrement en direct (`declared` avait déjà ce défaut avant le lot) ; `ps_live` dirait « unknown song ». Laissé, noté au rapport.
- Mineur : `GuideNav.kt:92`, première ligne à plusieurs bouts et deuxième seule : c'est la deuxième qui s'allume, comme le demande `RepGuideScreenTest.kt:104`.
- Mineur : le test moteur `remixson_copy_lands_at_the_place_started_from` ne prouve pas la correction, il garde le côté moteur ; la preuve est `RemixVoiceTest#whileItsCopyIsMadeTheSongStartsAtItsOwnPlace`.
- Mineur : sans `-Pbench.render`, `RepRestesASongStemsTest` vérifie les lignes écrites, pas le son (dit au rapport).
- Lu et sain : départ de la chanson juste que la copie arrive avant ou après la lecture, au rapport 1 et hors bornes ; repère du guide présent à l'écran, lignes découpées par la même fonction ; phrase de l'effet ; ordre des lignes du banc et durée de vie des chansons ; japonais et hindi.
- Règles : fichiers de la fiche seulement, rien sous `engine/src/main/cpp`, ni audio, ni secret, ni test sauté.
- Non vérifié par le relecteur : les niveaux mesurés, les résultats des tests, le compte des autres « स्नेयर ».

Verdict : 0 bloquant, 0 grave

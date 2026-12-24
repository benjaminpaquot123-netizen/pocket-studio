relu : 70ae65c4b87889328added84bef8291c6b7d4797

**Qui relit** : un sous-agent relecteur, qui n'a pas écrit le code, en lecture seule, en plusieurs passages ; les réparations suivent ses constats. Le modèle a été compilé à part, sans Gradle.

**Lu** : tout le lot (`git diff 6a6e9bb39 253bcbeef`), puis le rapport commité (70ae65c4b), trouvé exact ; ses chiffres correspondent aux journaux des tests.

**Contrôlé**
- Les trois classes de tests du lot côté modèle : 60 tests verts sur 253bcbeef. Sur le dernier commit rouge de départ (b1b9af837) : 25 rouges sur 49.
- 6000 suites au hasard (mesure, longueur, coup, remplissage, décalage) : fichier relu identique et nettoyage stable après chaque action ; à la fin de chaque suite, 0 écart audible après une autre mesure essayée puis défaite, ni après une boucle agrandie puis raccourcie.
- Copie et déplacement de scène : la mémoire suit. Seules les scènes muettes en fin de liste disparaissent, par un nettoyage que le lot n'a pas créé.
- Dépôt public : aucun secret, chanson ni nom de modèle dans le diff et les messages de commit.

**Constats réparés, vérifiés**
- Grave, **corrigé** (bd1afdc80). Temps travaillé dans la mesure essayée, perdu en essayant une autre mesure.
- Fin de boucle perdue après agrandissement puis raccourcissement.
- Répétition laissée prise pour une deuxième mesure.
- Case de batterie vidée qui rendait d'anciens coups.
- Case copiée qui gardait la mémoire de celle qu'elle remplace : elle joue maintenant comme l'original.
- Prise de batterie enregistrée dans une case : oublie l'ancienne mémoire (lecture seulement).

**Constats restants**
- Moyen, limite acceptée et écrite : boucle agrandie pendant un essai, puis mesure changée sans raccourcir ; les coups laissés de côté, même posés à la main, ne reviennent pas. Les remettre simplement changerait la boucle agrandie (démontré).
- Moyen, en partie (C18-rythme-174) : `LiveRemixCells.kt:271`, hors du lot, peut encore créer une partie de 16 pas hors du 4/4 (déduit).
- Mineur : boucle proche du plafond de 256 pas, retouchée puis passée par une troisième mesure : elle peut perdre des mesures ; les coups au-delà restent enregistrés, mais muets (démontré).
- Mineur, hors du lot : `storedSceneLabel` (`TopBar.kt`) enregistre le nom traduit de « Crash 808 » ou « Drop 2 808 » quand on valide « Renommer » hors du français (déduit).
- Mineur, hors du lot : `TutoChecks.kt:2189` compare la batterie entière, mémoire comprise ; une deuxième scène « Crash » peut être créée (déduit).

**Limites** : tests de l'appli et suite entière du modèle non lancés par cette relecture ; rien regardé à l'écran ni écouté ; triolets, boucles propres à un pad et copies « Fill » / « Crash » couverts par les tests du lot, pas par les suites au hasard ; l'origine des 15 traductions orphelines n'a pas été contrôlée.

Verdict : 0 bloquant, 0 grave

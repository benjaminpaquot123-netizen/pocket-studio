relu : 2c1bca839d48167fb95be0d49259e12877b2dd43

Relecture neuve de `git diff b95e072e..aaef017e`, puis de `git diff aaef017e..2c1bca83`, sans Gradle. L'ancien et le nouveau `score` ont été recopiés en Python et comparés sur des essais simulés.

## Trouvailles
1. **gêne** (project-model/.../PadChallenge.kt, `score`, lignes `kept`/`bounced`) : régression mesurée de l'allure pour une main très irrégulière (±60 ms, 120 BPM, 1 000 essais par cas).
   - Dans le tempo, premier et dernier coups justes, niveau 5 : 3,5 % mal jugés, contre 0 avant (annoncé dans les décisions).
   - Dans le tempo, tous les coups irréguliers : 6,5 % des essais du niveau 5 et 2,7 % du niveau 6 étaient bien jugés et ne le sont plus. En net : 22,1 → 25,1 % et 24,6 → 26,0 % d'erreurs. Le niveau 6 n'est pas annoncé.
   - Trop vite et non dit, cas non annoncé, 0,4 à 0,8 % : niveau 3 joué 20 % trop vite, coup1 à 0, 227, coup2 à 445, coup1 à 856, 944, coup2 à 1200 ms : avant « trop vite », maintenant rien. Le toucher à 944 (88 ms après) est pris pour un rebond.
   - À ±40 ms, l'écart avec l'ancien est faible (0,4 % au plus de jugements perdus).
   État : tient encore, code inchangé sur ce point. La hausse au niveau 5 est maintenant écrite dans les décisions ; celle du niveau 6 et le « trop vite » non dit du niveau 3 ne le sont pas.
2. **réglé** (docs/decisions/c18t-15.md, C18-live-69) : la phrase dit maintenant que la mesure suppose le premier et le dernier coups justes, et donne 22 % avant, 25 % après sinon. Conforme à ma simulation (22,1 et 25,1 %). Le « 1 sur 36 000 » est du même ordre que la mienne (niveau 5 dans le tempo : 12 sur 20 000 ; 0 sur 1 500 pour chaque autre cas).
3. **réglé** (PadChallenge.kt, `bounced`) : `taps.size == total` est vérifié avant `unlikeness`, donc plus de sortie de liste. `bounced` ne sert que dans ce cas : aucun autre résultat ne change. Le test `moreTouchesThanHitsAreScored` (8 touchers, 7 coups, 2 rebonds) atteint bien l'ancien défaut : 6 touchers gardés sur 7 coups.
   Erreur de ma première version : mon exemple à 4 coups (0, 60, 500, 560, 1000 ms) ne plantait pas, car 2 rebonds sur 5 dépassent un sur trois et tous les touchers sont gardés. Le défaut était réel, l'exemple faux.
4. **détail** (app/.../session/LivePadsFullScreen.kt:918) : `livePageColors` n'a plus aucun appelant. Fichier hors de la fiche : à signaler, pas à toucher ici. État : tient encore.

Rien de neuf trouvé dans les deux commits ajoutés.

## Défaut par défaut
- C18-moteur-36 : tenu à la lecture. Son converti, durée et stéréo testées. Interpolation simple, sans filtre : un son à 96 kHz peut se replier un peu dans l'aigu, dans l'exemple seulement.
- C18-live-68 : tenu. Simulé (un coup oublié, écart type 20 ms, page à trois pads) : mauvais coup montré au niveau 5, 38 % → 0,2 % ; « Boum boum » reste indécidable (limite écrite). Effet voulu : premier coup oublié = plus de coups reconnus, donc parfois plus d'étoiles ; aucune étoile perdue dans les essais simulés.
- C18-live-103 : tenu à la lecture (320 dp : pages à 44 dp, ▶/■ à 52 dp).
- C18-live-65 : tenu. Défi ouvert, un bout marqué de même couleur qu'un autre pad en change (limite écrite).
- C18-live-107 : tenu pour la consigne sans pad « coup », seul cas testé. Les autres consignes gardent 2 lignes au plus.
- C18-live-108 : tenu à la lecture (`Neon.RedText`).
- C18-live-69 : tenu pour le rebond simple (simulé, niveau 1, écart type 20 ms : 75 % → 2 % d'erreurs). Sur une page à un seul pad, niveaux 5 et 6, rebonds de 30 à 90 ms : encore environ 30 % d'erreurs (80 % avant), limite écrite. Voir aussi 1.

Fichiers modifiés : tous permis par la fiche. Thread audio : non touché (exemple calculé hors du callback).

## Non vérifié
Aucun test lancé (ni rouge, ni vert), aucune capture regardée, les 14 langues et les très gros caractères, le contraste mesuré, le moteur réel sur téléphone. La copie Python n'a pas été confrontée au Kotlin exécuté.

Verdict : 0 bloquant, 0 grave

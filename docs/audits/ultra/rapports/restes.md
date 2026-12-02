# Lot RESTES : rapport

Base c5864d085, branche eq/lot-restes.

## Défaut 1 (grave) : le Couplet synthwave jouait les toms
- Cause : dans l'exemple d'un morceau chanté, le Couplet garde tout sauf les lignes du Refrain ; le tom n'en faisait pas partie.
- Correction : `StarterWizard.layeredPlan`, les toms d'un morceau chanté ne roulent qu'au Refrain. Seul synthwave a un tom parmi les styles chantés.
- Test : `LotRestesSynthwaveCoupletTest`. Rouge avant la correction (« Couplet toms: [8] »), vert après. Le Refrain garde son roulement, le Pont n'a toujours aucun tom.
- Autres tests synthwave verts : SynthwaveTomTrack, SongShape, Tour6TutoExample, TutoSocle2, Tour6TutoYourTurn, MusicTheory, BassRecipes.
- Hors liste, à noter : le Pré-refrain de l'exemple reprend le contenu du Couplet (`SongShape`, fichier non permis). Il perd donc aussi le tom, alors que l'étape make_pre dit « Il reste les toms ». Il ne suivait déjà pas cette étape avant le lot, puisqu'il garde le kick que make_pre retire. Il faudrait un lot sur SongShape.kt.

## Défaut 2 (instable) : tablette, « aucun autre projet visible »
- La cause n'a pas été cherchée. L'attente n'a pas changé (20 s), et aucun test n'est sauté ni assoupli.
- Le message d'échec contient maintenant ce que le modèle de « Mes projets » contenait :
  - la liste (id:nom) ;
  - loading, busy, message ;
  - le nombre d'opérations de la file, en attente ou en cours ;
  - le drapeau « premier projet en attente ».
- Le nom de l'opération en cours n'est pas lisible : il n'y a pas de champ, seulement un crochet de test. La trace le dit.
- La trace est lue par réflexion, sans jamais créer de modèle, et elle ne fait jamais échouer l'étape autrement.
- Vérifié : le test tablette ciblé est vert. Un essai jetable, non commité, a affiché la trace : « projets=[…:Mon premier rythme, autre_robot:Autre], loading=false, busy=false, … ».
- `shards.py policy` : OK.

## Relecture neuve (sous-agent)
- Verdict : OK, rien de bloquant. Seul synthwave change ; l'Intro, le Pont et le Refrain restent comme avant.
- Remarque, comportement d'avant : la fin de partie du Couplet (`DrumHumanizer.ending`, Ending.Toms) peut encore écrire un petit roulement sur la piste 7 (tom grave). Le test ne lit pas cette piste.
- Remarque : sur le téléphone, le moniteur d'activités et ActivityThread peuvent ne rien rendre. La trace dit alors « modèle introuvable », sans jamais faire échouer le test autrement. Sous Robolectric, elle lit bien la liste (vérifié).

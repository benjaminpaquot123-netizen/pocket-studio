# Audit expert du plan de débogage (mission 1)

Date : 2026-12-09. Branche : `eq/audit-plan-expert`. Rôle : auditeur, lecture seule (aucun code touché, rien compilé, aucun appareil).
Objet : `origin/eq/plan-debogage:docs/audits/ultra/plan-debogage/PLAN.md` (commit 40a054a4) et son `POUR-BENJAMIN.md`.
Lu pour juger : `tri-v26/CLASSEMENT.md` et `BASE.md` (V26-10, 15, 17), `audit-ia-gsm/AUDIT.md`, `EN-COURS.md` (début), `CallbackLoad.h`, `Feux.kt`, `Ecoute.kt` (bilan), `AudioHost.cpp` (ouverture du flux, callback), `Engine.cpp` (lignes de mesure), `ps_live.cpp` (en-tête), `cost_ratio.h`, `KICKS-LIBRES.md` (en bref), `RETOURS.md` (lignes kick et craquements), `ci.yml` (sanitizers), `app/build.gradle.kts` (version bentest).
Non lu : le reste du moteur, le robot en détail, les 37 défauts d'appli un par un. Ce qui est dit « à vérifier » n'a pas été vérifié.

## 0. Verdict en six lignes

1. Le plan est bon dans sa forme : geler, réparer l'outil de mesure, mesurer, puis réparer. **À garder.**
2. Sa faiblesse est au cœur du critère « son » : il ferme sur « pire bloc ≤ 70 % », une grandeur dont le projet a déjà écrit qu'elle ne suit pas ce qu'on entend (`Feux.kt` : « 100-130 % blocks with no dropout heard » ; « 2.3 blocks on nearly every song, even at low load »). **À changer.**
3. Les chiffres de V26-10 se contredisent : un écart de 15,3 ms pour un tampon de 8 ms devrait faire un trou à chaque fois ; or il y a 0 coupure presque partout. Donc soit la sonde, soit le tampon lu, est faux. **À trancher avant de réparer.**
4. v27 est « la version de mesure » mais les sondes qui manquent (répartition des blocs, temps de calcul contre temps d'attente, état du flux) ne sont prévues qu'au lot son, après v27. **À avancer** : sinon il faudra une v27 bis, donc un tour de Benjamin de plus.
5. « Craquement » est traité comme une affaire de charge. Il a quatre causes possibles, dont trois se mesurent sur Linux sans téléphone. **À ajouter.**
6. Le kick, priorité n° 2 de Benjamin (2026-11-30), n'est dans aucune étape ni dans le critère d'arrêt. **À ajouter**, sans allonger le chemin critique.

## 1. L'ordre des étapes

| Point | Verdict | Raison |
|---|---|---|
| Étape 1, geler et couper | **Garder** | La liste gelée est la seule façon de finir. |
| Étape 2, R2 (robot) avant tout | **Garder** | Un robot qui ne juge que 28 % des recettes fait perdre le temps de Benjamin, la ressource la plus rare. |
| Étape 3, « Moteur seul » dans le paquet 1 | **Garder** | C'est le seul test qui sépare le calcul du son de l'écran. Fichiers neufs, zone disjointe. |
| Étape 4, K3 (plus de seuil à l'horloge) | **Garder, compléter** | `cost_ratio.h` est une bonne idée (le rapport à un noyau de référence annule la machine). Ajouter : le rapport de chaque morceau s'écrit dans le fichier de référence, alerte orange à +15 %. Sans ce chiffre gardé, plus rien ne voit une dérive lente du coût sur Linux. |
| Sondes du callback | **Ajouter au paquet 1** (lot « sondes », 2 à 3 h, voir § 2.3) | v27 doit mesurer avec la bonne règle. Aujourd'hui elles ne viendraient qu'en v28. |
| Mesure Linux du lot son « dès le premier jour » | **Garder, élargir** | Y joindre les mesures de qualité (claquements, crête vraie, niveau, kick) du § 4 : même passage `ps_live`, coût presque nul. |
| Étape 5, v27 avant le lot son | **Garder** | La mesure guide la réparation. C'est le bon sens du plan. |
| Étape 6, lot son après v27 | **Garder, borner** | Si v27 dit « Moteur seul vert, Structure rouge », le lot son devient un lot d'écran (`TimelineScreen.kt`) : l'écrire dans la fiche d'avance pour ne pas rouvrir un tri. |
| Étape 7, trois lots d'appli larges (37 défauts) avant v28 | **Changer** | La perte n° 1 du plan lui-même est le paquet rouge. v28 part le matin de J3 avec les lots verts ; un lot en retard attend v29. Ne jamais faire attendre Benjamin pour un lot d'appli. |
| Étape 8, tuto 1 (13 défauts + balayage) avant v28 | **Changer** | Avant v28 : seulement les bloquants et graves. Le reste après la clôture. Le balayage complet coûte cher pour des défauts que Benjamin ne voit pas dans sa demi-heure. (Gravités non relues : à appliquer selon le tri.) |
| Étape 9, question latence à v28 | **Garder** | Conforme à sa consigne (« ça attendra que j'aie fait tous les scénarios »). |
| Étape 10, clôture | **Changer un point** | Voir § 6 (trois CI vertes de suite). |
| Garde-temps à v29 | **Garder** | C'est la meilleure ligne du plan. |
| Paquet 1 = R2 + Moteur seul + K3 | **Changer** | Ajouter un délai : si R2 n'est pas vert le soir de J1, v27 part avec « Moteur seul », les sondes et le robot v26 moins les scénarios supprimés. Le verdict du son ne doit pas dépendre du robot. |

## 2. Le banc « Moteur seul » mesure-t-il ce qui compte ?

Réponse courte : **oui pour une question (le calcul du son tient-il seul ?), non pour trois autres** (la sonde dit-elle vrai ? dans quel état était le téléphone ? le son est-il propre ?).

### 2.1 Ce qui est bon : à garder

- Trois fichiers de commandes figés, au format de `ps_live`, rejoués à l'identique : c'est la bonne base. Deux passages comparables, enfin.
- Sans écran : il dit tout de suite si la faute est dans le moteur ou dans l'interface. C'est sa vraie valeur.
- Version bentest optimisée comme la vraie (`app/build.gradle.kts` : « R8-optimised like the real release ») : les chiffres valent pour l'appli. Vérifié.
- Latence aller-retour **après** les trois morceaux. À garder dans cet ordre et à écrire comme règle : la mesure de latence rouvre les flux et a déjà fait grossir le tampon de 2 à 5 blocs (`AudioHost.cpp`). Avant, elle fausserait tout le reste.

### 2.2 La sonde n'est pas vérifiée : à changer

Règle du projet : « l'outil de mesure se vérifie avant de mesurer ». Ici elle n'est pas tenue.

- **Le « temps du bloc » est un temps d'horloge** (`Engine.cpp`, `steady_clock` au début et à la fin du callback). Si Android met le fil audio en pause 1 ms au milieu d'un bloc de 2 ms, la sonde lit 50 % de plus, alors que le calcul n'a pas coûté plus cher. Un « pire bloc à 98 % » ne dit donc pas « calcul trop lourd ». Il peut dire « fil audio dérangé une fois ».
- **L'« écart » se lit de deux façons.** Sur beaucoup de téléphones, hors du chemin direct (MMAP), Android appelle le callback par paquets : deux ou trois appels collés, puis une pause. Un écart de 2 à 3 blocs est alors normal et sans danger. `Feux.kt` l'a noté lui-même (« 2.3 blocks on nearly every song, even at low load »).
- **La preuve par les chiffres de v26 :** écart 15,3 ms, tampon 8 ms, 0 coupure sur la plupart des lectures. Les trois ne peuvent pas être vrais ensemble.
- **Un maximum n'est pas une mesure.** `CallbackLoad` ne garde que le pire bloc de la fenêtre. Sur 40 s il y a 20 000 blocs : un seul dérangement suffit à rougir. `ps_live` sur Linux donne déjà moyenne, 99e et 99,9e centile ; le téléphone, non.

**Changer :**
1. **Passe « à vide »** : un quatrième fichier de commandes, un métronome seul, 40 s. Il donne le plancher du téléphone (pire bloc, écart, coupures quand le moteur ne fait presque rien). Si le plancher lit déjà 60 % et 2,3 blocs, ce n'est pas l'appli. Coût : 30 min dans le lot « Moteur seul ».
2. **Le juge des trous, c'est le compteur de coupures d'Android** (`getXRunCount`, après la mise en route, déjà fait par `countableXruns`), plus « Écoute au micro ». Le pire bloc et l'écart deviennent des indices (orange au plus), jamais un rouge à eux seuls.

### 2.3 Les sondes qui manquent : à ajouter (lot « sondes », paquet 1)

Toutes sans allocation ni verrou, lues par les atomiques qui existent. Fichiers : `CallbackLoad.h`, les deux lignes de mesure d'`Engine.cpp`, la lecture dans `AudioHost` et le pont JNI. Zone moteur : un seul lot, à ouvrir avant le lot son (mêmes fichiers).

| Sonde | Comment | Ce qu'elle tranche |
|---|---|---|
| Répartition des blocs | 6 compteurs atomiques : part du temps du bloc < 25, < 50, < 70, < 100, < 150, ≥ 150 % | « Un bloc sur 20 000 » contre « un bloc sur dix » : deux maladies différentes. |
| Temps de calcul contre temps d'attente | En plus de l'horloge, le temps processeur du fil (`CLOCK_THREAD_CPUTIME_ID`, comme `cost_ratio.h`). C'est un appel système sans verrou ni allocation, environ 1 µs : seulement en version bentest, ou un bloc sur 16. | Bloc long et calcul long : le moteur est lourd. Bloc long et calcul court : le fil a été dérangé (écran, autre appli, cœur lent). |
| Taille de chaque appel | `numFrames` minimum et maximum vus | Les appels « par paquets » se voient tout de suite. |
| État du flux, au début et à la fin | mode obtenu (exclusif ou partagé), chemin direct ou non (`isMMapUsed`), taille du bloc, **tampon au début et à la fin**, fréquence obtenue, sortie (haut-parleur, fil, Bluetooth), réouvertures | Deux passages ne se comparent que dans le même état. La latence de 92,8 ms de v21 venait d'une sortie partagée. |
| État du téléphone, au début et à la fin | chaleur et marge (`Robot.chaleur()` existe), batterie, en charge ou non, économie d'énergie (`economieEnergie()` existe) | Un téléphone chaud ou en économie d'énergie ralentit ses cœurs : rouge sans faute de l'appli. |

Point à part, **le tampon qui grossit** : après des coupures, `BufferTuner` agrandit le tampon. Les coupures cessent, la latence monte. Un « 0 coupure » obtenu à 5 blocs n'est pas le même succès qu'à 2. **Changer le critère** : « 0 coupure, tampon final égal au tampon de départ ».

### 2.4 Ce que « Moteur seul » ne peut pas voir : à ajouter

| Manque | Verdict | Comment |
|---|---|---|
| **L'écran** : V26-10 tombe sur Structure. Sans écran, on ne reproduit pas la cause probable. | **Ajouter une comparaison juste** | La recette Structure du robot, sur les trois mêmes styles, écrit les mêmes colonnes pendant 40 s. Même morceau, mêmes sondes, écran en plus : la différence est la part de l'écran. Coût faible si `Ecoute.Bilan` est repris. |
| **La chauffe après 10 min** : 3 × 40 s ne chauffent rien. | **Ajouter** | Une passe longue : le morceau le plus lourd en boucle 10 min, téléphone posé, chaleur lue au début et à la fin, répartition des blocs par tranche de 2 min. Zéro attention de Benjamin (il pose déjà le téléphone 20 min pour le robot). |
| **Les événements rares** : 2 coupures en 40 lectures. | **Changer le critère** | « 0 coupure deux fois » = 4 min de son. Un défaut qui craque une fois toutes les deux minutes passe ce test une fois sur sept. Avec la passe longue, deux passages font environ 24 min : assez pour exclure une coupure toutes les 8 min. |
| **Cœur par cœur, gigue du réveil** | **Ajouter en v28, pas en v27** | Ne pas coder de sonde : une trace Perfetto prise pendant la passe longue donne le cœur, sa fréquence et le retard de réveil du fil audio, à la microseconde (`METHODE-ANDROID.md`, pratique 2). Dans le survol, aucune affinité de cœur ni trace système dans le moteur ou l'appli (recherche par mots, dossiers `engine/src/main/cpp`, `app/src/main`, `app/src/benTest`). |
| **La première minute après installation** | **Ajouter une règle** | Chaque BenStudio Test est installée par fichier : Android n'a encore rien optimisé de l'interface, et il compile en tâche de fond pendant les premières minutes. Le moteur C++ n'est pas touché, mais ces tâches prennent du processeur à l'écran. Règle : un tour de chauffe de 10 s non compté avant chaque morceau, et la toute première ouverture d'un écran notée à part. |
| **Le kit** : les trois fichiers utilisent le kit de base (interdit des packs dans le dépôt, à garder). | **Noter la limite** | Si la charge de V26-10 venait d'un son long d'un pack, le fichier figé la sous-estime. Écrire dans le rapport le nombre de voix et d'effets actifs au pire moment, pour comparer avec le morceau du robot. |
| **`ps_live` sur Linux** | **Garder, sans lui en demander trop** | Il compare un coût relatif et un niveau. Il ne dira jamais si le téléphone tient. Le fichier de référence garde : nombre de commandes, niveau, rapport de coût, et les chiffres de qualité du § 4. |

### 2.5 Ce qu'on peut retirer de « Moteur seul »

- L'écran « version d'avant → cette version » sur le téléphone : **couper**. Benjamin regarde des feux ; la comparaison se fait dans le rapport, par le chef. Gain : environ 1 h.
- L'écoute au micro des trous dans « Moteur seul » dès v27 : **reporter à v28**. Elle demande une pièce calme et le compteur de coupures suffit pour la version de mesure. Elle reste à la clôture, comme prévu.

## 3. Les seuils

| Seuil du plan | Verdict | Détail |
|---|---|---|
| Pire bloc ≤ 70 % | **Changer** | Trois seuils existent pour la même grandeur : 50 / 80 % (`Feux.pireBloc`, cité par l'étape 3), 70 / 150 % (`Feux.blocVrai`), 70 % rouge (plan, étapes 6 et § 4). Un seul doit rester. Proposition : **99e centile ≤ 50 %** (marge réelle), **99,9e ≤ 100 %**, pire bloc écrit mais orange au plus. Raison : avec un tampon de 2 blocs, un bloc isolé à 100 % ne s'entend pas ; un 99e centile à 70 % s'entendra dès que le téléphone chauffe. |
| 0 décrochage deux fois | **Changer** | 0 coupure sur deux passages **avec la passe longue** (environ 24 min en tout), tampon final égal au tampon de départ, même état du flux aux deux passages. |
| Non mesurés ≤ 10 % | **Garder** | Bon seuil. Garder aussi « zéro réussi sans mesure ». |
| Valeur non finie : aucune | **Garder** | |
| Latence aller-retour | **Garder la mesure, sans seuil** | Benjamin a arrêté ce chantier. L'écrire avec le mode du flux et le tampon, sinon deux mesures ne se comparent pas. `Feux.latence` (50 / 70 ms) peut rester affiché. |
| Thermique après 10 min | **Ajouter** | Pas de seuil de température. Seuil : la répartition des blocs des deux dernières minutes ne bouge pas de plus d'un tiers par rapport aux deux premières, et le statut thermique d'Android reste sous « modéré ». |
| Processeur par cœur | **Ne pas ajouter en seuil** | Sert au diagnostic (trace), pas à juger. |
| Gigue du callback | **Ne pas ajouter en seuil** | L'« écart » actuel est ambigu (§ 2.2). Le garder en indice, le lire avec la taille des appels. Le vrai chiffre vient de la trace. |
| Images lentes (< 5 % vert, ≤ 15 % orange) | **Garder** | À lire sur Structure avec les mêmes 40 s que le son : c'est le lien entre écran et son. |
| Qualité du son | **Ajouter** (§ 4) | Aucun seuil de qualité dans le critère d'arrêt aujourd'hui : « pas de trou » ne veut pas dire « propre ». |

## 4. Le son : V26-10, les craquements et le kick

### 4.1 V26-10 : garder l'approche, changer la question

L'approche « mesurer d'abord, réparer selon v27 » est la bonne. Mais la question posée (« quelle partie du moteur prend le temps du bloc ? ») suppose que le calcul est trop lourd. Les chiffres disent plutôt l'inverse : charge moyenne basse, quelques blocs très longs, écarts de plusieurs blocs, surtout sur un écran chargé. C'est la signature d'un fil audio **dérangé**, pas d'un moteur trop lent. Alléger `Mixer.cpp` ou `Effects.cpp` ne corrigerait rien.

**Changer** : le lot son commence par ranger v27 dans une de ces quatre cases, chacune avec sa réparation.

| Ce que v27 lit | Cause | Où réparer |
|---|---|---|
| Calcul long, même sans écran | Moteur trop lourd par moments (pic à un changement de partie, rafale de notes, effet cher) | `Engine.cpp`, `Mixer.cpp`, `Effects.cpp` : étaler le travail, plafonner les voix |
| Calcul court, bloc long, seulement avec Structure | L'écran prend le processeur | `TimelineScreen.kt` : moins de redessins pendant la lecture ; moins de commandes par image |
| Calcul court, bloc long, même sans écran | Android place mal le fil audio (cœur lent, fréquence basse) | `AudioHost.cpp` : vérifier que l'aide à la performance (`setPerformanceHintEnabled`, déjà activée) reçoit bien la durée visée ; en second, attacher le fil aux cœurs rapides |
| Appels par paquets, pas de chemin direct | Le flux n'est pas ouvert comme prévu | `AudioHost.cpp` : pourquoi l'exclusif ou le direct est refusé (fréquence, format, sortie) |

Une rafale de commandes est aussi à regarder : le callback vide la file à chaque appel, et un gros envoi poste « des milliers de commandes d'un coup » (`AudioHost.cpp`). Le plafond par bloc existe (`commandsUntil`) ; la répartition des blocs dira s'il suffit.

### 4.2 « Craquement » : quatre causes, pas une : à ajouter

Benjamin : « les craquements, c'est pire que le kick » (2026-11-30) ; « Boom bap : on entend toujours que le son est lancé, comme un léger craquement de fond » (2026-12-05). Ce dernier n'est pas un trou : c'est un défaut dans le son lui-même. Le plan ne mesure que les trous.

| Cause | Où elle se mesure | Outil qui existe déjà |
|---|---|---|
| 1. Trou (le téléphone n'a pas eu son bloc à temps) | Téléphone seulement | compteur de coupures, « Moteur seul » |
| 2. Saut dans le son (voix coupée sans fondu, réglage qui saute, boucle mal raccordée) | **Linux**, même résultat que le téléphone | `ps_live`, alerte CLICK |
| 3. Saturation (crête vraie au-dessus de 0, limiteur qui pompe) | **Linux** | `TruePeak.h`, `Loudness.h` |
| 4. Haut-parleur du téléphone qui sature sur le grave | Téléphone, à l'oreille et au micro | « Écoute au micro », « Questions à l'oreille » |

**Ajouter** au fichier de référence Linux des trois morceaux (aucun son gardé, des chiffres seulement) : nombre d'alertes CLICK, crête vraie, niveau intégré, part de l'énergie sous 60 Hz. Cibles : 0 CLICK, crête vraie ≤ −1 dB. Coût : 1 h, dans la mesure du premier jour.

À savoir pour lire V26-10 : la « crête −1,2 dB » est une crête d'échantillon ; la crête vraie est en général 0,5 à 2 dB plus haut, donc peut-être au-dessus de 0. Et « LUFS −12,5 à −8,7 » est le maximum à court terme (`Ecoute.Bilan.lufsMax`), pas le niveau du morceau : ne pas en tirer de cible. Ce qui compte pour Benjamin est que deux styles sonnent aussi fort l'un que l'autre : écrire le niveau intégré par style et viser un écart de 2 dB au plus.

**Ajouter un pont téléphone-Linux** : « Moteur seul » lit la crête ; le même fichier sur Linux doit donner la même à 0,5 dB près. Si oui, tout ce que Linux trouve (causes 2 et 3) vaut pour le téléphone. Si non, le téléphone ne joue pas ce qu'on croit, et c'est le premier défaut à chercher.

Vérification de l'outil, une fois : comparer `Loudness.h` et `TruePeak.h` à une mesure de référence (libebur128, licence MIT, ou le filtre `ebur128` de FFmpeg) sur un rendu. 30 min, si ce n'est pas déjà fait.

### 4.3 Le kick : à ajouter, hors du chemin critique

État lu : « planche en bois » (2026-11-30), « ne tape pas » (2026-12-02), « salade de kick » en DnB (2026-12-04) ; décision de Benjamin du 2026-11-28 (« on se consacre à ce qu'il y a de mieux de libre de droit ») ; `KICKS-LIBRES.md` : 5 kicks CC0 mesurés, **tenté**, pas encore dans le moteur. Le plan n'en dit rien, et la ligne 5 du critère d'arrêt (« Benjamin dit oui ») butera dessus : il entendra le kick en v28.

Lecture d'ingé son, cohérente avec les mesures du projet :
- « Planche en bois qui rebondit » : c'est le **rebond** déjà mesuré dans `KICKS-LIBRES.md` (3,5 et 4,1 dB en jump up et jungle, ramenés à 0 par les kicks libres). La mesure existe : en faire un chiffre du fichier de référence.
- « Ne tape pas » sur un téléphone : le kick actuel met en médiane 43 % de son énergie sous 60 Hz, là où un haut-parleur de téléphone ne sort rien. Le coup doit vivre entre 60 et 250 Hz, avec un clic vers 2 à 4 kHz. Les kicks libres retenus vont dans ce sens.
- « Salade de kick » : kick et basse au même endroit, sans place faite au kick. À mesurer par le niveau du coup dans le mix (mesure du § 3 de `KICKS-LIBRES.md`).

**Proposition** (ne rallonge pas J1 à J4) :
1. Dans la mesure Linux du premier jour : rebond et niveau du coup dans le mix pour les trois morceaux. Chiffres seulement.
2. En v28, « Questions à l'oreille » : une question kick par style testé (« le kick tape / tape mou / rebondit »).
3. Premier lot après la clôture, ou dans le lot son s'il s'avère petit : mettre les kicks libres dans le moteur, avec un MP3 avant-après par style (règle du 2026-11-24).
4. Dans le critère d'arrêt, une ligne claire : « le kick n'est pas dans cette clôture ; il est le premier chantier d'après ». Sinon la clôture ne se fermera pas.

## 5. Risques oubliés

| Risque | Gravité | Parade |
|---|---|---|
| Le critère du son repose sur une sonde non vérifiée (§ 2.2) | Haute | Passe à vide, sondes, compteur de coupures comme juge |
| v27 mesure sans les bonnes sondes : une version de plus | Haute | Lot « sondes » dans le paquet 1 |
| Tampon qui grossit et cache les trous (§ 2.3) | Haute | Tampon début et fin dans le rapport et dans le critère |
| État du téléphone non noté (chaud, en charge, économie d'énergie, Bluetooth, autre appli qui joue) | Moyenne | Lignes d'état ; passe refusée si économie d'énergie ou sortie autre que le haut-parleur ; conseiller « Ne pas déranger » |
| Mode du flux qui change d'un passage à l'autre | Moyenne | Ligne d'état ; « deux passages » ne comptent que dans le même mode |
| Première minute après installation (§ 2.4) | Moyenne | Tour de chauffe non compté |
| Un seul téléphone (Android 17) : rien n'est prouvé ailleurs | Faible (usage personnel) | L'écrire dans la clôture, sans rien faire |
| K3 retire l'horloge des tests Linux : une dérive lente du coût passe | Moyenne | Rapport de coût gardé, alerte à +15 % |
| Paquet 1 retenu par R2 (le robot a déjà rougi souvent) | Moyenne | Délai du soir de J1 (§ 1) |
| La mesure dérange ce qu'elle mesure (lecture trop fréquente, journal) | Faible | Lire les compteurs au plus quatre fois par seconde, rien dans le callback |
| Le kick et les craquements « dans le son » absents du critère | Haute pour le « oui » final | § 4.2 et 4.3 |
| V26-15 (bibliothèque muette) et V26-17 (Pad Live muet 3 s) rangés « robot ou appli » | Moyenne | Un silence de 3 s sur un pad est un défaut de son grave s'il est vrai : le rejouer sur `ps_live` avant de l'attribuer au robot |
| La boîte noire manque : ce que Benjamin entend en jouant librement (15 min en v28) n'est pas rejouable | Moyenne | `METHODE-ANDROID.md`, pratique 3 ; à défaut, lui demander l'heure et le morceau |

## 6. Ce qu'on peut couper pour gagner du temps

| Coupe | Gain estimé | Risque pris |
|---|---|---|
| V26-04 à V26-09 : supprimer les scénarios au lieu de les trancher, si la réparation dépasse 30 min chacun | 2 à 4 h | Aucun : consigne de Benjamin (« supprime-les, pas besoin de les réparer ») |
| « Version d'avant → cette version » sur l'écran du téléphone | 1 h | Aucun |
| Écoute au micro dans « Moteur seul » dès v27 (reportée à v28) | 1 h | Faible |
| Tuto 1 : bloquants et graves seulement avant v28 | 3 à 6 h et un balayage | Des défauts mineurs du tuto restent une version de plus |
| v28 sans attendre les trois lots d'appli | jusqu'à une demi-journée d'attente | v29 probable pour le lot en retard (déjà prévue par le garde-temps) |
| « Trois CI vertes de suite » : une CI complète verte sur la tête, plus le passage de nuit vert | 1 à 2 h | Faible : les tests instables ont leur registre (`INSTABLES.md`), et ce critère ne touche rien de ce que Benjamin entend ou voit |
| Trace, cœurs, gigue : rien à coder en sonde, la trace suffit | 2 à 3 h évitées | Aucun |

À **ne pas** couper : la passe à vide, la passe longue, les lignes d'état, le garde-temps de v29, « Tout tester » à la clôture (téléphone posé, sans attention).

Bilan de temps : les ajouts (sondes 2 à 3 h, passe à vide et passe longue 1 h, mesures de qualité Linux 1 h) coûtent environ 5 h de travail d'équipe et 10 min de téléphone posé par version. Les coupes en rendent 8 à 14. Le gain principal n'est pas là : c'est d'éviter une version de mesure ratée, donc un aller-retour de Benjamin (une demi-journée).

## 7. Les changements, par ordre d'importance

1. **Le juge du son devient le compteur de coupures sur 24 min, tampon inchangé, plus la répartition des blocs** (99e centile ≤ 50 %) ; « pire bloc ≤ 70 % » sort du critère d'arrêt. Passe à vide pour vérifier la sonde.
2. **Lot « sondes » dans le paquet 1**, avant v27 : répartition des blocs, temps de calcul contre temps d'attente, état du flux et du téléphone au début et à la fin.
3. **Craquements et kick mesurés sur Linux dès le premier jour** (CLICK, crête vraie, niveau, rebond et niveau du kick), pont téléphone-Linux sur la crête, et une ligne sur le kick dans le critère d'arrêt.
4. Passe longue de 10 min dans « Moteur seul » (chauffe, événements rares).
5. Comparaison juste avec Structure : mêmes morceaux, mêmes colonnes, par le robot.
6. v28 et v27 ne dépendent plus d'un lot en retard (R2, lots d'appli, tuto).
7. Coupes du § 6.

## 8. Limites de cet audit

- Aucun passage sur téléphone, aucun test lancé : tout vient de la lecture.
- L'explication « appels par paquets » et « fil dérangé » est une hypothèse forte, pas un constat. La passe à vide et les sondes la confirment ou la tuent en une version.
- Le coût de `CLOCK_THREAD_CPUTIME_ID` sur ce téléphone est une estimation ; d'où « bentest seulement, ou un bloc sur 16 ».
- Les estimations d'heures sont des ordres de grandeur.

# Relecture neuve : lot C18T-02

relu : 8234115ce1b6c9cf9b43ae63260368d90736b157

## Relecture à la porte du paquet 50

Lecture seule, tête 8234115ce1 contre 78bd264476. Aucun test joué.

- Fusion : refaite à blanc ; seuls des marqueurs de conflit et un bloc de zones en double ont été retirés, rien d'ajouté à la main. Aucune phrase perdue, clés neuves présentes dans les 14 langues.
- Code : relu en entier. Les appels suivent les fonctions déplacées, les prises en attente sont écrites d'un bloc et leurs sons échappent au ménage, rien au thread audio.
- Depuis la relecture précédente : seuls le rapport et la relecture ont changé. La liste « fichiers » est exacte pour le code ; les trois documents n'y sont pas (détail).
- Dépôt public : ni secret, ni audio, ni nom de chanson, de pack ou de vendeur, ni lien symbolique.
- Gêne, déjà notée par la relecture du lot : « Refaire la mes. 1 », puis début de la voix changé pendant la prise : le son peut tomber trop tard. Très rare, la voix d'avant reste dans « Prises ».
- Détail : appli fermée entre l'écriture du son recousu et la sauvegarde : il est refait à l'ouverture, le premier fichier reste en trop.
- Détail : une voix inversée pendant qu'on chante reçoit les mesures refaites à l'endroit.

## Relecture d'avant l'absorption
relu alors sur 308496c3eb33b6d7745ef871817b3f12fce77a1c

Lecture seule du code et des tests : je n'ai lancé aucun test. Les scénarios ci-dessous sont déduits du code, aucun n'est rejoué.

## Constats
gêne | project-model/src/main/kotlin/com/pocketstudio/model/Takes.kt:146 et 165 | `isStill` ne regarde pas `start`, et `startedEarlier` bute sur le pas 0. Voix de scène commençant au pas 8 (120 BPM), « Refaire la mes. 1 », et pendant l'enregistrement on touche « Commence à la mesure 1 » (puce non grisée, AudioTracksScreen.kt:720) : le début est déjà à 0, la seconde ajoutée devant ne peut aller que dans le décalage, limité à 300 ms (AudioTracks.kt:165). La voix et la mesure refaite sonnent environ 0,7 s trop tard. Très rare ; la voix d'avant reste dans « Prises », Annuler marche. Effet non prouvé par un test | si le début ne peut pas reculer assez, couper l'excédent en tête du son, ou griser le début pendant une prise.
détail | app/src/main/java/com/pocketstudio/app/rhythm/RhythmViewModel.kt, `recordPunch` | `p` est lu avant `togglePlay()`, qui peut changer de partie (`catchUpMissedSwap`, boucle de 40 ms). Partie B tout juste passée dans le moteur, « Refaire » touché sur la voix de A avant le relevé : `p.scene` vaut encore A, la partie A n'est pas remise, on chante sur B. Fenêtre de quelques dizaines de ms ; non prouvé | comparer avec `project.value.scene` après l'arrêt.
détail | app/src/main/java/com/pocketstudio/app/rhythm/ProjectOpening.kt:75 et Takes.kt:273 | note restée après une sauvegarde ratée (`flush` faux), puis « Normaliser » dans la même séance : le fichier a changé de nom, la prise (ou le passage) est rajoutée à l'ouverture suivante. Une prise en double, rien de perdu ; non prouvé | retirer la note à la sauvegarde réussie suivante.
détail | app/src/main/java/com/pocketstudio/app/rhythm/ProjectOpening.kt:80 | à l'ouverture, une prise en attente sur une piste de huit prises fait sortir la plus ancienne sans le dire (remix-128 ne vaut que pendant la séance) | ajouter le nom à l'avis d'ouverture.
détail | app/src/main/java/com/pocketstudio/app/audiotracks/AudioTracksScreen.kt:538 | `keptTake` n'attend que 2 images entre la fin de l'enregistrement et `saving`. Si `saving` arrivait plus tard, « Ta prise est gardée » ne s'afficherait pas. Le test pose les deux états ensemble : ce passage n'est pas couvert ; non prouvé | n'effacer `awaited` qu'après avoir vu `saving`, ou tester les deux états séparés.
détail | app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt:1990 | Mode simple : la suppression d'une piste qui enregistre ne pose pas la question de morceau-18. Déclaré dans « laissé » ; la prise est écrite avant et Annuler ramène piste et prise | poser la question là dans un autre lot (fichier hors fiche).
détail | project-model/src/main/kotlin/com/pocketstudio/model/Takes.kt:267 | `withTakes` ne sert plus qu'aux tests : TakesTest et TakeVaultTest n'éprouvent plus le chemin exact de l'ouverture (`withWaitingPassage`) ; C18t02PassageFermeTest le fait | la retirer ou la garder comme aide de test.

## Les 15 phrases (la phrase est tenue par le code, le test cité la vise)
- moteur-31, moteur-32 : tenues ; tests sur le son (place à 20 ms près, longueur gardée), plus `theVoiceStaysWhereItWasHeardWhenAnEarlierBarIsSung` pour la place du clip.
- remix-110 : tenue ; prise entière et passage. Le rouge du passage n'a pas été vu sur l'ancien code, le rapport le dit.
- remix-133, remix-134 : tenues ; chantées 0,2 s en avance, avec témoins à l'heure.
- remix-182 : tenue ; partie seule et morceau (`inASongAnEarlierPartIsKeptFromItsFirstBeat` existe).
- morceau-18 : tenue sur la page des pistes, « Continuer » et « Jeter » testés ; Mode simple, voir plus haut.
- remix-129 : tenue ; volume, autre prise choisie et piste vidée sont testés.
- remix-196 : tenue ; voix entière, passage dedans, aucun trou muet, voix d'avant dans « Prises ».
- remix-157, remix-111, remix-112, remix-128 : tenues ; tests par le vrai RhythmViewModel, moteur simulé.
- morceau-21 : tenue ; les autres prises restent affichées sur la piste vidée.
- V1-032 : tenue ; écran 360 dp, réserve sur l'ordre des états plus haut.

## Vérifié et trouvé juste
- `resample` : bornes du noyau, durée et hauteur ; `passage` : null avant la première mesure, l'ancienne voix reprend au dernier mot.
- `placePunch` : ne reboucle que si le fichier de la voix a changé, pas de boucle infinie vue.
- Prise en attente relue deux fois : pas de doublon (`spliced`, `withKeptTake`) ; anciennes notes sans `punch` lues comme avant.
- Nettoyage : `PendingTakes.files` protège la prise, la voix d'avant et le son complété.
- `removeAudioTrack` pendant une prise : arrêt, attente de l'écriture, suppression ; Annuler est refusé pendant l'écriture.
- Numéros après toutes les prises gardées ; une prise entière, un passage ou un son = une étape d'Annuler.
- Décalage au tempo le plus lent (40 BPM) : le reste tient sous 300 ms, sauf butée au pas 0.
- Textes : ceux ajoutés à l'écran passent par `tr`. « Laissé » : honnête sur ce que j'ai pu recouper ; je n'ai pas revérifié les rouges hérités.

Verdict d'alors : 0 bloquant, 0 grave

Verdict : 0 bloquant, 0 grave

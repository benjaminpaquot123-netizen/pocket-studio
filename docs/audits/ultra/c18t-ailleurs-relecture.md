# C18T-AILLEURS : relecture neuve

relu : eb8a5c20a67fac55c0fd02d32e1679825869b497 (d'abord 4a9f3696a35fe49e048fb20f3b7ccdf7131ecc0d)

Base : ddcdae61. « Rejoué » = test lancé par moi ; « lu » = code ou fiche lus, rien de lancé.

## Périmètre et comptes

- 26 fichiers : 23 tests d'appli et 2 de modèle `C18tAilleurs*Test.kt`, plus le rapport. Aucun binaire. Recherche par mots (liens, Artifact, Drive, jetons, noms de modèle, vendeurs) dans les fichiers et les 9 messages de commit : rien.
- 51 + 5 + 68 + 54 = 178 : juste. 4 graves + 24 gênes + 23 détails = 51 : juste. Aucun point en double dans les § 3 et 4. § 5 : 40 + 3 (N1) + 7 (N2) + AIL-14 = 51.

## Rejoué

Tous les tests `*C18tAilleurs*` de l'appli (deux passages) et du modèle : chaque confirmé rouge, chaque témoin vert. Ceux dont j'ai comparé le message d'échec au code :

| Test (point) | Résultat | Raison d'échec vue | Jugement |
|---|---|---|---|
| AIL-01 (R21) | rouge, témoin vert | attendu ([60,62],[72]), eu ([72],[48]) | juste ; `importInto` ne reçoit pas la piste |
| AIL-02 (02a) | rouge, témoin vert | « the running take was thrown away without a question » | juste sur la base ; câblage d'AppRoot recopié (dit au rapport) |
| AIL-03 (Y1) | rouge, témoin vert | attendu 1, eu 0 | juste ; `cellChanged` ne renvoie rien |
| AIL-04 (Y2) | rouge, témoin vert | attendu [], eu [60] | juste, mais cas étroit (voir remarques) |
| R2 (Timeline) | rouge, témoin vert | « Couper is offered, does nothing and says nothing » | juste |
| Y10 (Timeline) | rouge, témoin vert | « Ouvrir dans Batterie » / « Rythme » | juste |
| 09g (Cut) | rouge, témoin vert | [0] / [0,1] | raison conforme |
| Y5 (Library) | rouge, témoin vert | 0 / 1 | juste ; un instrument supprimé joue un son remplaçant |
| Y16 (Library) | rouge, témoin vert | [1] / [0] | juste ; son cherché par son nom |
| L6 (ViewModel) | rouge, témoin vert | 0.01 puis 0.9098125 | raison conforme |
| 02g (ViewModel) | rouge, témoin vert | « Prise numéro 1 went without a word » | raison conforme |
| D3 (modèle) | rouge, témoin vert | 3 / 2 | juste |
| R22 (modèle) | rouge, témoin vert | 40 / 16 | juste |
| 11b (modèle) | rouge, témoin vert | clips audio non copiés | juste ; aucune décision contraire trouvée |
| 58a à 58f (modèle) | rouges, témoins verts | 58b [0,3,8]/[0,4,8] ; 58c 16/32 ; 58d 64/16 ; 58e 16/48 | raisons conformes |
| Écartés 15a, Y4, D4, 03b | verts | aucun échec | écartés à raison |

## Doublons sondés (16, tous justes)

- Fiche et code de base lus : R5, L2, L18, 09a, 18a, 60b.
- Texte de la fiche comparé seulement : R4, R13, R16, R20, R24, L4, Y9, 05a, 14a, 62b.

## Non jouables sondés (12)

- Justes : 08a, 02b, 02f, 07b, 07g, 11d, 14f (code ou phrase absents de la base), L7 (choix écrit), 04a (fragilité sans symptôme). 02e : admissible, fenêtre très courte.
- 02c : à moitié faux (gêne ci-dessous).
- Y3 : défaut réel à la lecture. `CutModel` (l. 646) appelle `Cuts.bars` sans la mesure, donc 4 temps. Pas de test direct possible ; un test par l'écran entier semblait possible, je ne l'ai pas essayé.

## Remarques

Bloquant : aucun. Grave : aucun.

Gêne :
1. AIL-02 : sur `origin/eq/c18t-02`, `removeAudioTrack` garde déjà la prise avant de supprimer. « Grave » ne vaut que sur la base ; il y resterait la question absente. Le test exige un enregistrement encore en cours : il risque de rester rouge alors que la prise est gardée. À adapter. Lu, pas joué.
2. AIL-03 : « même cause que live-124, lui donner ce test » trompe. Sur `origin/eq/c18t-13`, `restageCell` ne regarde que la grille, pas la partie suivante du morceau : AIL-03 y est sans doute encore ouvert et demande sa réparation. Lu, pas joué.
3. AIL-04 : la phrase ne dit pas que seules les touches HORS gamme, ramenées sur une note, sont touchées. Débrancher le clavier ou tout couper rend la note. « Grave » discutable, plutôt « gêne ».
4. 02c : sur la base, une prise en attente dont la piste a changé est oubliée sans un mot (Takes.kt:61, puis `PendingTakes.clear` dans ProjectOpening.kt). C'est un défaut, jouable comme 02g, resté sans numéro ni test. Le rapport dit que le lot 02 le répare : non vérifié.

Détail :
5. AIL-01 : un seul Annuler rend les notes ; « grave » reste défendable.
6. AIL-42 : le test passerait dès que la liste des parties n'apparaît plus exactement une fois, même sans explication à l'écran.
7. AIL-21 : le témoin appelle `padLive.play()`, il ne touche pas le bouton. AIL-45 : signal synthétique, octave cinq fois plus forte que la note.
8. R3 : « figé par StemEditsTest » est inexact ; ce test déplace un bout dans du vide, pas sur un autre. Le choix est bien écrit dans StemEdits.kt:59.
9. Y3 est donné à C18T-39, dont les fichiers permis ne comptent pas SongCuts.kt.
10. Écart à la fiche avoué au § 7 : une fusion d'essai locale. Aucun effet constaté sur la branche.

## Attributions (§ 5)

Justes contre les « Fichiers permis » : AIL-01, 02, 03, 04, 10, 12, 13, 16, 21, 23, 24, 25, 33, 37, 47. Les fichiers de N1 et N2 ne sont que dans des fiches de lots déjà faits, ou dans aucune. À savoir : les lots 10, 11, 12, 14, 16, 19 et 92 ont changé certains d'entre eux ; N1 et N2 partent donc de ces têtes.

## Pas vérifié

- Moteur (AIL-05, 06, 29) : pas rejoué. Y11 : pas rejoué.
- Tests joués mais pas lus : Router, ChallengeRoom, GridLabel, LoopLength, ArpLength, TrackColour.
- Aucun test rejoué sur les têtes des lots finis ; les autres doublons, non jouables et attributions.

## Complément (eb8a5c20, différence avec 4a9f3696 seulement)
Les sections du dessus décrivent 4a9f3696. Le commit ne touche que `C18tAilleursViewModelTest.kt` et le rapport.
- AIL-52 (02c), rejoué : rouge, « the take is neither on the track nor spoken of » ; témoin vert. Raison écrite juste : la prise n'est ni sur la piste, ni dans ses autres prises, ni citée. Le test ouvre un vrai projet et prouve la phrase. « Grave » se défend (son note oubliée, plus rien ne protège le son du nettoyage), mais le cas est étroit : la piste doit changer entre le début de la prise et l'ouverture. Réparation par C18T-02 confirmée à la lecture (`withWaitingTake`, puis `withKeptTake`), pas jouée.
- Corrections exactes : AIL-01 à 04, 21, 42, 45, R3, N1/N2. Comptes recomptés : 52 + 5 + 68 + 53 = 178 ; 4 graves, 25 gênes, 23 détails.
- Détail, Y3 : « sinon tenu par C18T-67 » est faux. Cette fiche ne nomme pas SongCuts.kt ; le mot n'y vient que d'un nom de test (`replacingTheSongCutsTheCurves…`). Aucune fiche 20 à 91 ne le permet : l'ajouter à C18T-39 suffit.

Verdict : 0 bloquant, 0 grave

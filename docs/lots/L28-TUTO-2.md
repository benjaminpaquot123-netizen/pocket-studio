# L28-TUTO-2 : tuto 2/6 (suite)

Branche `eq/l28-tuto-2`, base `89579feb4`.

| Défaut | État | Preuve |
|---|---|---|
| SONS-50 | pas reproduit | `L28Tuto2Test.jumpUpLeadDotsOnlyTheTwoNotesOfBarOne` vert sur la base (2 notes, toutes en mesure 1) |
| SONS-61 | corrigé (rouge `ed16293e`, vert `742c00e0`) | `L28Tuto2Test.swingTicksAtItsValueOnly`, marque « Cible » sur le curseur (RhythmScreen), techno « 7 % pile » en 14 langues |
| SONS-83 | corrigé (rouge `9d1f5164`, vert `32736fc7`) | « il reste N cases » dans la ligne de statut, plus sous le bandeau |
| TUTOA-11 | corrigé (rouge `9c3f0a2c`, vert `c15cf67a`) | liste des chapitres : « En cours · il reste l'étape %d » (14 langues) |
| TUTOA-15 | pas reproduit | `L28Tuto2StepWordsTest` (techno + house, tous niveaux, 392x852) : consigne lisible, jamais de « Lire la suite » |
| TUTOA-23 | corrigé (rouge `538582f8`, vert `776f6730`) | la carte du kit se ferme au premier « Plus tard » |
| TUTOA-24 | laissé (hors fichiers) | modèle entier (`technoKitCoversKickAndEveryPackPad`) ; les 4 pads viennent de `RhythmViewModel.loadTutoKit` / nommage AppRoot |
| TUTOA-33 | corrigé (rouge `42781c82`, vert `a0601e0c`) | `L28Tuto2OneWayOnTest` : un seul bouton pour avancer, « Précédent » écrit sous la flèche (FR, zh-CN) |

Tests de fin : `*Tuto*` (app) et `:project-model:test` verts ; captures `tuto_chapters`, `tuto_listened_next` réenregistrées et regardées en entier ;
`selftest.sh --cas` vert ; `tuto-sweep.sh` : 0 chapitre bloqué, 3 graves `velocite-non-verifiee` déjà connus (afro_house, disco, liquid_dnb), aucun neuf.

Relecture neuve : rien de grave. Corrigés : largeur de « ← Précédent » dans `besideFits`, virgule anglaise (`8f4ae79d`).
Reste (mineur, lot suivant) : la coche du swing est exacte pour tous les styles, mais afrobeats, detroit, dubstep, jungle, liquid_dnb et minimal
disent encore « environ N % » (à réécrire « N % pile » en 14 langues, comme techno) ; le masquage « Plus tard » de la carte du kit vit dans l'état local
(peut revenir à l'étape suivante, AppRoot hors fichiers).

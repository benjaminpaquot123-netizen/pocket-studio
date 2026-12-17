# Tour 9 — lot TUTO-9-V37 : rapport

Branche : `eq/tour-9-tuto9-v37`, base `b40665c46` (origin/ccr-80af1a1b-mn0wec).
Décisions du lot : `docs/decisions/tour-9-tuto9-v37.md`.

## Défauts

| Défaut | Phrase d'acceptation | État | Preuve |
|---|---|---|---|
| 4. share.ready SKIPPED | « Une carte share.ready déjà SKIPPED se coche quand même quand je partage » | corrigé (tenté) | rouge 67ba828a, vert 57f8d87d (`guide/GuideViewModel.kt` markDone) |
| 3. Melodía au Mix | « la tranche Melodía visée par le tuto est amenée à l'écran » | déjà fait | 55900356 (5 tests verts sur le code de base ; 9c430c46 était un faux rouge, expliqué en 55900356) |
| T16-07 (dubstep, chap. 14) | « Je vois et je dessine la courbe demandée (la zone n'est pas sous le panneau du tuto) » | déjà fait pour la zone visible | 9539df24 (téléphone, tablette, FR à 130 %) |
| T16-07, suite | « … et "Je le fais" la dessine » | bloqué : F033 | F033 (DECISIONS.md, 2026-12-16) : « Je le fais » ne fait que naviguer ; c'est au chef de trancher |
| T16-05 (pt-BR, tablette, chap. 7) | « les notes se posent » après « Je le fais » | déjà fait pour les notes pointillées sur la piste lead ; la pose elle-même est bloquée par F033 | d0302ee8 (9 tests : 7 styles en Facile, pop et trap en Pro) |
| T16-05, suite | « une note mal placée s'enlève d'un toucher » | bloqué : `PianoRoll.kt` hors liste | aujourd'hui, un toucher sélectionne la note (PianoRoll.kt:1430) ; l'appui long ouvre « Supprimer » |

corrige: SHARE-READY-SKIPPED | gravité: moyen
ne corrige pas: T16-05 : la pose des notes par « Je le fais » est contraire à F033 et l'effacement d'un toucher demande PianoRoll.kt hors de la liste
ne corrige pas: T16-07 : la zone est déjà visible au-dessus du panneau mais le dessin par « Je le fais » est contraire à F033

## Tests

tests: com.pocketstudio.app.guide.T16ShareReadySkippedTest com.pocketstudio.app.tuto.T16MelodyStripInViewTest com.pocketstudio.app.tuto.T16DubstepCurveAbovePanelTest com.pocketstudio.app.tuto.T16MelodyDottedOnTabletTest

chemin: Guide, carte share.ready passée puis partage | test: T16ShareReadySkippedTest#aSkippedShareReadyCardIsTickedWhenTheSongIsShared
chemin: Guide, carte déjà cochée | test: T16ShareReadySkippedTest#aCardAlreadyDoneKeepsItsFirstTick
chemin: Tuto chapitre Mix, table de mixage Pro, téléphone espagnol | test: T16MelodyStripInViewTest#spanishPhoneProDeskScrollsToMelodia
chemin: Tuto chapitre Mix, mixage simple, téléphone espagnol | test: T16MelodyStripInViewTest#spanishPhoneSimpleMixScrollsToMelodia
chemin: Tuto chapitre Mix, table Pro, tablette espagnole | test: T16MelodyStripInViewTest#spanishTabletProDeskScrollsToMelodia
chemin: Tuto chapitre 14 dubstep, courbe au-dessus du panneau, téléphone | test: T16DubstepCurveAbovePanelTest#theDubstepCurveIsAboveThePanelOnAPhone
chemin: Tuto chapitre 14 dubstep, courbe au-dessus du panneau, tablette | test: T16DubstepCurveAbovePanelTest#theDubstepCurveIsAboveThePanelOnATablet
chemin: Tuto chapitre 7 mélodie, tablette pt-BR, notes pointillées | test: T16MelodyDottedOnTabletTest#popFacile

## Contrôles de fin

Tout joué sur le code d0302ee8 (les commits suivants ne touchent que des textes de docs).

- Tests ciblés (4 classes T16, 19 tests) : verts.
- `scripts/bench/garde-transverse.sh` : VERT (14 classes, 551 tests).
- Robot du tuto `scripts/bench/tuto-sweep.sh` : 0 chapitre bloqué, 0 grave (seulement des finitions : 8 deja-fait-faux, 5 nom-cite-absent, 19 texte-coupe).
- `scripts/bench/selftest.sh` : vert (388 verts, 0 rouge, 0 en quarantaine, 166 sautés).
- `:project-model:test` : non joué, le modèle n'est pas touché.
- Rejeu : aucun grave n'est corrigé par ce lot, donc pas de rejeu.
- Contrôles du portail rejoués à la main : rapport-zone.py (simple, --corrections, --tuto) et reparations.py --lot : 0 refus.

controle: tuto-sweep | code testé: d0302ee8 | bloqués: 0 | graves neufs: 0

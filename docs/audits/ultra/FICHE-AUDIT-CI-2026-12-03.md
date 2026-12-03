# Fiche d'audit CI : rouges à répétition et vérifications annulées (2026-12-03)

De : discussion « Audit et optimisation » (lecture seule, rien modifié). Pour : le chef d'orchestre.
Demande de Benjamin (3 décembre, 20 h 20) : « prépare la fiche et fais-la appliquer directement ».
Mesures : 473 CI du 24 novembre au 3 décembre (n° 436 à 910), intégration lue à `352ad8224`.

## Le constat en quatre chiffres

- CI : 109 vertes, 68 rouges, 294 annulées (environ 49 h de machine).
- Intégration (PR 60, `pull_request`) : 278 annulées, 57 vertes, 26 rouges.
- 36 des 58 rouges lus n'ont qu'un seul test rouge sur 10 500.
- Nightly : 3 rouges sur 9 passages sur le même commit de main (`608b7f7a`).

## A. Les notes seules relancent toute la CI et coupent la précédente

- Cause : `.github/workflows/ci.yml` lignes 3 à 17 (`pull_request` + `cancel-in-progress`). Chaque push sur l'intégration ouvre une CI complète et annule celle en cours.
- Mesure : 158 des 400 derniers commits de l'intégration ne touchent que des notes (`docs/`, `*.md`) ; `EN-COURS.md` seul : 92.
- À ne pas faire : `paths-ignore`. Sur `pull_request`, GitHub compare toute la PR (2 524 commits), le filtre ne sauterait jamais.
- Proposé (aucun fichier touché, retour arrière immédiat) : ajouter `[skip ci]` au message des commits de notes seules. GitHub n'ouvre alors aucune CI, donc n'annule rien.
- Garde-fous : seulement quand tout le push est fait de notes ; jamais pour une note qu'un test lit (`RetoursTest`, `CarteFonctionsTest`, `GuideListenTest`... ; `EN-COURS.md`, `PROGRESS.md`, `DECISIONS.md` sont cités dans `HumanTester.kt`, `TutoDefaultSoundBench.kt`, `I18nCatalogTest.kt`, `Layers.kt` : vérifier s'ils sont lus ou seulement cités) ; la tête n'a alors pas sa propre CI, à trancher avec la règle « on ne fusionne que la tête poussée ».
- Preuve attendue : un push de notes seules n'ouvre aucune CI et n'en annule aucune ; sur 24 h, les annulées de l'intégration passent sous 20 % (aujourd'hui 77 %). Une ligne dans `docs/DECISIONS.md`.

## B. Tests qui vont et viennent, dont deux notés nulle part

| Test | CI rouges | Première → dernière | Message | Suivi |
|---|---|---|---|---|
| `ScenariosVraisEcrans(Tablette)Test#theSongIsLeftWhilePlayingForAnotherProjectThenComesBackIntact` | 10 | 462 → 898 | « aucun autre projet visible dans Mes projets » | connu (lot STABLE) |
| `RemixSongEverywhereTest#fromAProjectTheVoiceHeardAloneComesInAndTheSongIsFoundEverywhere` | 8 | 491 → 653 | « nothing tagged stem_song-everywhere_vocals after 10000 ms » | **nulle part** |
| `ScenariosTest#eachEffectTypeGoesOnAStripIsSavedSoundsAndIsTakenOff` | 5 | 455 → 862 | « effet_chorus : silence avec CHORUS : 0 s » | **nulle part** |
| `ScenariosTest#anEffectWithNoRoomIsNotMeasuredAndOneLeftBehindFails` | 3 | même classe | « silence avec l'effet : 0 s » | **nulle part** |
| `Coquille2SeatTest#p5_theLiveProjectOpensAgainOnPadLive` | 5 | 528 → 740 | « no project_p-… » | connu |

- Dans la plupart des cas, la CI suivante de la même branche est verte sans correction visible : instable probable, non rejoué (déduction, pas preuve).
- Proposé : ajouter les trois lignes « nulle part » au lot STABLE ou au lot suivant, avec la méthode habituelle (rouge avant, vert après).
- Preuve attendue : la classe seule passe 20 fois de suite, et le test ne revient plus rouge sur 50 CI.

## C. Un rouge sans nom dans le résumé

- CI 658, 708, 715, 717, 839 : rouge dans `:project-model:test` (lot 1/6), mais le résumé dit « 0 rouge(s) » et ne nomme aucun test (vus dans les journaux : `SonReelTest#whatEachStylePlays`, `Tour6Tuto4TechnoTest`, `Tour6TutoLongPressMenuWordsTest`).
- Fichier : `scripts/ci/shards.py` (étape « Every class ran once, red tests by name »).
- Preuve attendue : un test rouge de `project-model` sort en ligne « ROUGE … » avec son nom (test du script rouge avant, vert après).

## D. Le Nightly

- Rouge aux passages 13, 15 et 23 sur `608b7f7a`, vert les autres nuits sur ce même commit : c'est la mesure qui bouge.
- Passage 23 (run `47004432254`) : `RealProjectsTest > classMethod FAILED`, puis soak et petit téléphone rouges en 2 à 3 s (cascade probable). Cause précise non lue.
- Il ne teste que main, en retard de 2 524 commits sur l'intégration.
- Proposé : lire l'artefact du passage 23, noter la cause dans `docs/TESTS-REELS.md`, séparer les trois étapes pour qu'une chute n'entraîne pas les autres.

## E. Ménage (ne rien faire sans Benjamin)

- 625 branches sur GitHub (446 `eq/`, 93 `aud/`). Les supprimer est destructif : à lui demander, liste à l'appui.

## Ce qui n'est pas vert dans cet audit

- 10 des 68 rouges non lus en détail ; aucun test rejoué ; cause du Nightly 23 non lue.

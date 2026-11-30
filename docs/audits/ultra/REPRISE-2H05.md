# Reprise de 2 h 05 (1er décembre 2026, heure belge)

Audit court, écrit le 30 novembre vers 22 h 30 (heure belge). Base lue : intégration `28295ce9d` (parent `e42c03a69`, lot R910).
Version raccourcie sur consigne du chef : **pas de critique à l'aveugle, `docs/CARTE-CODE.md` pas relu**. Les fichiers marqués « à confirmer » sont à prendre dans la carte.

## 1. Ce qui reste (tout est « tenté » tant que Benjamin ne l'a pas constaté)

| # | Sujet | État exact | Preuve | Benjamin doit tester ? |
|---|---|---|---|---|
| 1 | Paquet son : fondu 10 ms à l'ouverture et à la fermeture du flux, ligne « Sortie audio » dans le journal | Prêt à entrer. CI 646 verte sur `0d838c69c` (seul « Publish APK » tournait encore à 22 h 18) | `eq/paquet-son-craquements`, commits `cbd1416c`, `957cdfde` | Oui : « plus de craquement quand je sors de l'appli » |
| 2 | Craquements (priorité n° 1, retours 272 à 277) | Pas reproduits au banc (37 styles sur 37 sans alerte). Piste : claquement à l'arrêt du flux (« à la sortie, pas à l'entrée ») | `docs/audits/son/craquements-2026-11-30.md` | Oui, avec le rapport pris au moment du bruit |
| 3 | Kick creux, « planche en bois semi-rigide qui rebondit deux, trois fois » (priorité n° 2, retour 271) | Pas reproduit, aucun lot ouvert | `docs/RETOURS.md` ligne 271 | Oui : quel style, quel moment |
| 4 | Latence 82 ms | Sortie partagée alors qu'on demande l'exclusive (79,8 / 82,2 / 82,9 ms) | rapport 0.22.1-9, `docs/REVIEW.md` (R910) | Oui : « la latence mesurée passe sous 40 ms » |
| 5 | Premier export de 306 s au lieu de 19 s | Tenté (`58ef55db`, `95809d62`), jamais reconstaté. Pendant ce scénario : trou de 13,57 blocs | rapport 0.22.1-7, `mesures.json` | Oui : « trois exports de suite ont la même durée » |
| 6 | Trous de lecture | 5,51 blocs et 1 décrochage sur « lecture longue » | rapport 0.22.1-9 | Oui |
| 7 | Images lentes et lumières | 594 images lentes sur 598 dans le rapport -7 ; 26 sur 384 dans le -9 ; correction R78 jamais reconstatée | rapports -7 et -9, CI 636 | Oui |
| 8 | « Freq shift » : fiche de tranche introuvable après 15 s | Échec du rapport -7, sort non vérifié depuis | rapport 0.22.1-7 | Oui |
| 9 | Retrait de partie, export 3x (R56) | Tenté, cause appli non trouvée | CI 633, `a3fb6819` | Oui |
| 10 | Tuto : restes T24, T26, T38 et 18 mineurs | Pas commencé ; paquet tuto précédent (CI 628) seulement « tenté » | `docs/DECISIONS.md` (29 nov.) | Oui : il rejoue le tuto |
| 11 | BenStudio Test à renvoyer « avec autant de scénarios que nécessaire » (retour 266) | À compiler en local depuis une tête à CI verte, après l'entrée du paquet son | `docs/RETOURS.md` ligne 266 | Oui : l'installer et jouer |
| 12 | Fiches de reprise | `EN-COURS.md` cite encore deux lots ouverts (R910 et son) : à remettre à jour avec la fusion | `docs/audits/ultra/EN-COURS.md` | Non |

**En pause, hors des 5 lots (ne rien relancer sans Benjamin)** : chantier sons (`eq/son-integration` `e12457be2`, acidcore, kicks absents des rendus, packs), tour 9, Grand Remplacement (lots gr-*), catalogue de 400 scénarios, robot A2, `PLAN-REPRISE` E2 à J. Les cases de « 🤘 La fucking liste des promesses 🤘 » non cochées relèvent presque toutes de ces chantiers, sauf la série 2 du tuto (voir § 3).

## 2. Distribution (5 discussions au plus, un fichier = un seul lot)

Avant tout, le chef seul : vérifier la fin de la CI 646, faire entrer le paquet son, mettre à jour `EN-COURS.md` et `PROGRESS.md` dans le même commit.

| Ordre | Lot | Fichiers | Preuve de fin | Ne pas toucher |
|---|---|---|---|---|
| 1 | **Son téléphone** : sortie exclusive, latence, claquement à la sortie (points 2, 4, 6) | `engine/src/main/cpp/android/AudioHost.cpp` et `.h`, `engine/src/main/cpp/core/OutputFade.h`, `app/…/report/EngineHealth.kt` | `./scripts/host-tests.sh` (`outputfade_tests.inc`), `JournalLogicTest`, `./scripts/live-bench.sh` | Le reste du cœur ; règles du thread audio |
| 2 | **Kick** (point 3) | Fichiers du kick dans le cœur (à confirmer) | Un MP3 avant-après par style (40 s, 1 s, 40 s), `live-bench.sh` puis `ps_live` | `eq/son-integration`, les packs, les fichiers du lot 1 |
| 3 | **Export et parties** (points 5, 9) | Écran et code d'export (à confirmer) | Test « rouge: » puis « vert: » sur trois exports de même durée | Le moteur temps réel |
| 4 | **Écrans** : images lentes, lumières, fiche de tranche (points 7, 8) | Écrans Live et Mix (à confirmer) | `LightsFramePaceTest`, captures Roborazzi regardées en entier | Le tuto |
| 5 | **Tuto** (point 10), zone unique, un seul lot | Fichiers du tuto (à confirmer) | `scripts/bench/tuto-sweep.sh`, 0 chapitre bloqué | Tout le reste |

Fusion : lots 1, 3 et 4 dans un premier paquet, puis 2 et 5 ; une CI par paquet. Ensuite BenStudio Test depuis la tête verte (point 11).

## 3. À demander à Benjamin (une seule demande)

1. Installer la nouvelle BenStudio Test et jouer tous les scénarios, **son allumé** (le rapport -7 avait le son coupé, la latence n'a pas pu être mesurée).
2. Dès qu'un craquement s'entend : envoyer le rapport tout de suite, et dire si c'était en sortant de l'appli.
3. Kick creux : sur quel style et à quel moment il l'entend.
4. Deux règles se contredisent, à trancher : « plus aucune compilation de BenStudio Test sans demande explicite » (29 nov.) contre « renvoie BenStudio Test dès que les correctifs sont faits » (retour 266). Recommandé : compiler une seule fois, à la fin.
5. La série 2 du tuto promise avec six testeurs alors qu'il n'y a plus de testeur IA depuis le 29 novembre. Recommandé : le robot du tuto, puis lui.

## 4. Pièges

- Boost éco : pas de discussion pour moins de 6 défauts. Les lots 3 et 4 se regroupent s'ils sont trop petits.
- La CI nocturne « Nightly real use » ne teste que `main` (verte le 30 novembre sur `608b7f7a1`) : elle ne dit rien de l'intégration.
- Captures instables connues (`shell_audio_pages_end_*`, `130_land_nav_sheet_share`, `sons_synth_take`, `share_overrun_*`) et `Coquille2SeatTest.p5` capricieux ; `scripts/bench/ci-etat.sh` ne répond pas.
- Ne jamais archiver `session_014RxrDLNwkGzhCsQ7QUp4SL` (stock de 21 Go) ni `session_014RxrDKjAtmHTw2AUSMaMSB`.
- La PR 60 est une PR de test : ne pas la fusionner.
- Non vérifié dans cet audit : la piste « 48 kHz forcé avec rééchantillonnage » (pas trouvée dans les mesures lues) et le sort de « freq shift ».

## Ce qui n'est pas vert

Rien n'est constaté par Benjamin depuis la v12. Craquements, kick et latence sont ouverts. Cet audit n'a pas eu sa critique à l'aveugle.

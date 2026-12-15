# Audit Remix et atelier de découpe (2026-12-15)

Branche : `eq/audit-remix-1215` (base `origin/ccr-80af1a1b-mn0wec` 3c85b26d). Rôle : auditeur, lecture seule du code.

## Reprise
- Fait : branche créée, rapport ouvert ; deux sous-agents lancés (parcours + sauvegarde des coupes ; ergonomie + apps de référence).
- Reste : § 1 parcours, § 2 coupes, § 3 atelier, § 4 lots, § 5 « Écoute sur vraies chansons » (demande du chef 13 h : liste de ce qu'il faut vérifier à l'oreille ; les deux chansons restent chez le chef, les tests des lots se font sur son synthétique), puis « fini <sha> » au chef (session_01NqonxZBBysqqWBbnsC2VTP).
- Si tu reprends : relis ce fichier, refais seulement les sections vides.

## Commentaires au fil de l'eau
- 13 h : ouverture du dossier Remix. 7 225 lignes dans `remix/`, et le mot « atelier » n'y apparaît nulle part. Ça commence bien.
- 13 h 10 : trois retours de Benjamin en deux jours sur Remix (pistes perdues après Simple ↔ Pro, noms coupés, carte mangée par le Guide). Un écran qui perd ses pistes, c'est un tiroir qui avale les chaussettes.
- 13 h 15 : un lot « remix-1214 » (fiche B de `TRI-RETOURS-1214.md`) attend déjà, jamais ouvert ; son B4 (pistes perdues) recoupe cet audit : à fondre, pas à doublonner (voir § 4).

## 1. Parcours actuel (à remplir)

## 2. Les coupes sont-elles enregistrées ? (à remplir)

## 3. Proposition : l'atelier de découpe (à remplir)

## 4. Lots de réparation (à remplir)

### Fichiers pris aujourd'hui (EN-COURS 2026-12-15 12:50, `TRI-RAPPORT-1215.md`, `TRI-RETOURS-1214.md`)
- ECRANS-LENTS-1215 (ouvert) : `A/library/SoundShelfBrowser.kt`, `A/session/SessionScreen.kt`, `A/session/TimelineScreen.kt`, `A/live/LiveScreen.kt`, `A/projects/ProjectsScreen.kt`.
- MODE-1215 (à ouvrir après cymbale-v2 + ecrans-1214-v2) : `A/ui/AppRoot.kt`, `A/ui/ModeChoice.kt`.
- cymbale-v2 (pas entré) : `A/rhythm/RhythmViewModel.kt`, `A/ui/AppRoot.kt`, `M/MySounds.kt`, `PackKits.kt`, tutos acid/hard/trance.
- ecrans-1214-v2 : `A/mixer/**`.
- MOTEUR-1215 : `engine/src/main/cpp/**`, `engine/host-tests/**`. ROBOT-ORACLES-1215 et robot-r*-v2 : `app/src/benTest/**`.
- remix-1214 (fiche B, prévu, pas ouvert) : `A/remix/RemixMemory.kt`, `SeparationService.kt`, `RemixScreen.kt`, `RemixFromHome.kt`, `StemBoardRouter.kt`, `A/ui/AppRoot.kt`, `A/MainActivity.kt`, `A/onboarding/BrandIntro.kt`, neuf `A/remix/SeparationAnim.kt`.

## 5. Écoute sur vraies chansons (à remplir)

# Lot CŒUR-R3 : réparer la CI 1082 (eq/paquet-coeur3, base bf225fe9)

Coupable : C09 (1b09b406a), « Fait : … · Annuler » posé sur la barre du haut.

| Point | Fait | Commit |
|---|---|---|
| T13DoneBarSparesMenuTest | vérifie « Annuler » hors de tout ⋮ et au-dessus de la page (remplace l'ancien test en x seul, cité en KDoc) | f3e435b6 |
| ScenariosVraisEcransTablette ×2 | sur écran large (≥ 600 dp) la ligne prend la moitié gauche, ↶ ↷ restent touchables ; test rouge C09ShellTabletTest | 8959c7e9, 388a21f8 |
| HomeAndPadsTest | laisse partir « Fait : kit » avant « Mes projets » | 0846fdf9 |
| 192 captures | changements voulus (ligne C09, plan du morceau et « × 2 » de l'intégration, noms de pads CMA-99) ; 2 captures tuto L5a prises du rendu CI (nom de pad dépendant de l'ordre en local) | c911e624 |

Self-test : shards.py selftest et policy OK, selftest.sh --cas vert, garde-transverse VERT (482 tests). Relecture neuve : rien de grave.

Bloqué (hors liste) : I18nCatalogTest ×2 (:project-model:test, venus de C10 SONS-51 / LP-29).
- `project-model/src/test/kotlin/com/pocketstudio/model/i18n/I18nCatalogTest.kt`, CHECKED_SOURCES : ajouter
  `"AppRoot.kt: com.pocketstudio.model.SoundPacks.KIND_LABELS.getValue(k)",` après la ligne SoundLibraryViewModel (KIND_LABELS déjà vérifié par ModelTextsTest:91).
- `project-model/src/main/resources/i18n/*/nav.json` (14 langues) : retirer les deux clés inutilisées « Ta prise peut durer 4 mesures : cette partie s'allonge à 4 mesures dans le morceau aussi. ↶ Annuler la remet à 1 mesure. » et « Ta prise peut durer 4 mesures, elle ne sera pas coupée après la première. ↶ Annuler ».

Limites : sur téléphone sans barre du pouce (timeline, Live), la ligne pleine largeur couvre encore ↶ du haut. Capture c02_voice_row : écrite sous build/outputs, sans référence, hors vérif.

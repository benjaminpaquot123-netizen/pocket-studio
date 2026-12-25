# Lot FIX-CV19 (correcteur, branche eq/fix-cv19, base 2f2b3537a)

## C1 — Partager, boucle en Pro à 130 % (partage/130_loop_pro)
- Cause : la ligne « Volume visé » (deux rangées de puces) comptait pour un seul bloc dans `snapHeight` ; le bord la coupait en haut et laissait une bande vide au-dessus de la rangée épinglée.
- Correction (`ShareSheet.kt`) : `SnapLine.rows` ; une ligne faite de rangées se coupe entre deux rangées, jamais dedans.
- Preuve : `ShareSheetSnapTest` (nouvelle classe, export) rouge puis vert ; capture `partage/130_loop_pro.png` réenregistrée.

## C2 — nav/land_guide_check selon l'ordre des classes
- Cause : pas un état « déjà dit » gardé (l'état statique est remis à zéro après chaque test). C'est une course : Robolectric n'a pas de moteur, la mesure de la carte échoue toujours et le dit, mais sur les workers des coroutines ; sur une JVM chargée, la phrase arrivait après la capture (vu aussi une fois sur scale130/fr_guide_check).
- Correction (côté test, `GuideScreenshotTest.check()`) : attendre la phrase « … pas pu écouter … » avant la capture ; vaut pour toutes les sous-classes.
- Preuve : `GuideCheckBusyScreenshotTest` (nouvelle classe, nav) garde les workers occupés : rouge (bandeau absent) puis vert. Toutes les Guide*/Share*ScreenshotTest + ShareSheetSnapTest vertes ensemble, et la classe paysage seule : même image.

## Nouvelles classes de test (à placer dans scripts/ci/shards.py)
- `com.pocketstudio.app.export.ShareSheetSnapTest`
- `com.pocketstudio.app.nav.GuideCheckBusyScreenshotTest`

## Relecture neuve (sous-agent, lecture seule) : rien de grave
- Mineur, non corrigé : `SnapRows.placed` déduit les rangées des hauts de puces distincts ; une puce plus haute (libellé sur deux lignes à 200 % ou langue longue) pourrait créer une fausse rangée. Prudent sinon (le « ? » non suivi ne fait que garder la coupe plus haut).
- Mineur : la classe « occupée » sature les workers ~5 s sans annulation possible (Thread.sleep) ; elle écrit la même capture que la classe paysage (voulu, même image attendue).

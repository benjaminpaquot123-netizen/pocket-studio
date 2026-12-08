# Lot AIDE-1 (eq/l33-aide, base e340ecdc)

| Defect | State | Red | Green |
|---|---|---|---|
| CMA-97 Session pads card help | done | ae0c9a77 | eab7072e |
| CMA-96 brick help in Mode simple | done | c1de1590 | a4bda931 |
| DIALOG-09 glossary example that cannot play | done | a31b1e7d | 1c237c91 |

Test: `app/src/test/java/com/pocketstudio/app/help/Aide1HelpTest.kt` (3 tests, each red alone before its fix).
No old test replaced (no existing test asserted the old card help, the brick text or a silent failure).
New i18n area `aide1` (14 languages + key French), registered in `I18n.AREAS`.
Captures: none re-recorded; the card and screens look the same (only the help dialog's text changes, plus a new dialog).

## Checks
- I18nCatalogTest: 13/13 green.
- Transverse guard by hand (`garde-transverse.sh` absent): Tour11NoTechWordTest, LanguagesScanTest, ScreenScanTest,
  BenchSelfTest, L17ShellScanTest, RhythmHeadTutoTest, T14Tuto4GridTextsWholeTest, OpenOnPadsTest, plus `app.help.*`
  and `app.learn.*`: 12 classes, 503 tests, all green.
- `shards.py selftest` + `policy`: OK. `bench/selftest.sh --cas`: green.

## Fresh review (sub-agent): nothing grave
1. minor: `Glossary.BRICK` reads `SettingsStore.state.value` (not observed by Compose). Callers in Mode simple: the
   ScenesCard is not drawn there; the wizard and the glossary list rebuild on opening. Cleaner later: pass
   `observedSettings().simpleMode` to `Glossary.brickFor(...)` at the call sites (WizardScreen.kt, SessionScreen.kt:
   outside this lot's files).
2. minor: in Mode simple, « Mon morceau » shows no brick grid; the text names the right path (CMA-96 met), the notion
   comes from the wizard (« Trois/Quatre briques »).
3. no bug: `failed` cleared at each play; a cancelled render never sets it; failures from the glossary page's own ▶
   also show the dialog (consistent with the acceptance phrase).
4. minor: the CMA-96 test checks the getter, not the screen after a mode switch.

# REP-DECOUPE-APPROOT : découper AppRoot.kt à l'identique

Rôle : correcteur (lot technique). Branche : `eq/rep-decoupe-approot`.

- But : les lots en attente (T18-11, T18-13 à T18-18, C18T-57B, P-15, P-26, P-29) travaillent en même temps sur des fichiers différents.
- Phrase d'acceptation : rien ne change à l'écran ni au toucher ; `AppRoot()` descend nettement sous 64 018 octets ; `ArchitectureRulesTest#oneSoundBrowser` est vert sans règle affaiblie.
- Fichiers : `app/src/main/java/com/pocketstudio/app/ui/AppRoot.kt` et les fichiers neufs `AppRoot*.kt` du même dossier ; les tests et scripts qui nomment `AppRoot.kt` ; `docs/audits/ultra/rep-decoupe-approot-rapport.md` ; `docs/audits/ultra/rep-decoupe-approot-relecture.md` ; `docs/decisions/rep-decoupe-approot.md`.
- Interdits : fichiers des lots ouverts (Live, Rvm*, remix, piano, mix, export, projets, guide) ; aucun changement de comportement ni de texte.
